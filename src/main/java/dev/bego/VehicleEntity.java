package dev.bego;
import net.minecraft.entity.*;
import net.minecraft.entity.data.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
public class VehicleEntity extends Entity {
 private static final TrackedData<NbtCompound> DESIGN=DataTracker.registerData(VehicleEntity.class,TrackedDataHandlerRegistry.NBT_COMPOUND);
 private int input;private long inputTime=-100;
 public VehicleEntity(EntityType<? extends VehicleEntity> type,World world){super(type,world);}
 @Override protected void initDataTracker(DataTracker.Builder b){b.add(DESIGN,new NbtCompound());}
 public NbtCompound design(){return getDataTracker().get(DESIGN);}
 public void setDesign(NbtCompound n){getDataTracker().set(DESIGN,n);setBoundingBox(calculateBoundingBox());}
 @Override public void onTrackedDataSet(TrackedData<?> data){super.onTrackedDataSet(data);if(DESIGN.equals(data))setBoundingBox(calculateBoundingBox());}
 @Override public Box calculateBoundingBox(){
  // A conservative yaw-independent footprint prevents the body passing through obstacles.
  if(getDataTracker()==null)return super.calculateBoundingBox();
  NbtCompound n=design();double radius=Math.max(.35,Math.hypot(n.getDouble("width"),n.getDouble("depth"))/2);
  double h=Math.max(.4,Math.max(n.getDouble("height"),n.getDouble("seatY")+1.8));
  return new Box(getX()-radius,getY(),getZ()-radius,getX()+radius,getY()+h,getZ()+radius);
 }
 @Override protected void readCustomDataFromNbt(NbtCompound n){setDesign(n.getCompound("design"));}
 @Override protected void writeCustomDataToNbt(NbtCompound n){n.put("design",design());}
 @Override public boolean isCollidable(){return true;}
 @Override public boolean canHit(){return !isRemoved();}
 @Override protected boolean canAddPassenger(Entity p){return !hasPassengers()&&p instanceof PlayerEntity;}
 @Override public ActionResult interact(PlayerEntity p,Hand hand){
  if(getWorld().isClient)return ActionResult.SUCCESS;
  if(p.isSneaking()&&p.isCreative()&&!hasPassengers()&&design().containsUuid("owner")&&design().getUuid("owner").equals(p.getUuid())){discard();return ActionResult.SUCCESS;}
  if(!hasPassengers())p.startRiding(this);return ActionResult.SUCCESS;
 }
 public void input(PlayerEntity p,int bits){if(getFirstPassenger()==p){input=bits&15;inputTime=getWorld().getTime();}}
 @Override public void tick(){
  super.tick();if(getWorld().isClient)return;
  boolean driven=getFirstPassenger() instanceof PlayerEntity&&getWorld().getTime()-inputTime<=8;
  int keys=driven?input:0;int turn=((keys&8)!=0?1:0)-((keys&4)!=0?1:0);
  int drive=((keys&1)!=0?1:0)-((keys&2)!=0?1:0);
  if(drive!=0)setYaw(getYaw()+turn*3.5f*(drive<0?-1:1));
  double speed=Math.min(.35,.10+.08*Math.sqrt(Math.max(1,design().getInt("engines")))/(1+design().getInt("count")/350.0));
  double yaw=Math.toRadians(getYaw());Vec3d vel=getVelocity();
  double tx=-Math.sin(yaw)*drive*speed,tz=Math.cos(yaw)*drive*speed;
  vel=new Vec3d(vel.x*.75+tx*.25,Math.max(-.8,vel.y-.08),vel.z*.75+tz*.25);
  setVelocity(vel);move(MovementType.SELF,vel);
  if(isOnGround())setVelocity(getVelocity().x,0,getVelocity().z);
  if(horizontalCollision)setVelocity(0,getVelocity().y,0);
 }
 @Override protected void updatePassengerPosition(Entity passenger,Entity.PositionUpdater updater){
  if(!getPassengerList().contains(passenger))return;NbtCompound n=design();
  double yaw=Math.toRadians(getYaw()),x=n.getDouble("seatX"),z=n.getDouble("seatZ");
  updater.accept(passenger,getX()+x*Math.cos(yaw)-z*Math.sin(yaw),getY()+n.getDouble("seatY"),getZ()+x*Math.sin(yaw)+z*Math.cos(yaw));
 }
}
