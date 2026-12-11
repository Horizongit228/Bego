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
 private static final TrackedData<Float> TRAVEL=DataTracker.registerData(VehicleEntity.class,TrackedDataHandlerRegistry.FLOAT);
 private static final TrackedData<Float> STEER=DataTracker.registerData(VehicleEntity.class,TrackedDataHandlerRegistry.FLOAT);
 private static final TrackedData<Float> RPM=DataTracker.registerData(VehicleEntity.class,TrackedDataHandlerRegistry.FLOAT);
 private static final TrackedData<Float> SPEED=DataTracker.registerData(VehicleEntity.class,TrackedDataHandlerRegistry.FLOAT);
 public float speedKmh(){return Math.abs(getDataTracker().get(SPEED))*72f;}
 private int input;private long inputTime=-100;
 private float speed,steering;
 private float maxSpeed=.12f,acceleration=.004f;
 private double radius=.35,bodyHeight=1.8,seatX,seatY,seatZ;
 private void cacheDesign(){
  NbtCompound n=design();frontQuarter=VehicleDesign.frontQuarter(n);
  radius=Math.max(.35,Math.hypot(n.getDouble("width"),n.getDouble("depth"))/2);
  seatX=n.getDouble("seatX");seatY=n.getDouble("seatY");seatZ=n.getDouble("seatZ");bodyHeight=Math.max(.4,Math.max(n.getDouble("height"),seatY+1.8));
  double power=n.contains("power")?n.getDouble("power"):Math.max(1,n.getInt("engines"));
  double torque=n.contains("torque")?n.getDouble("torque"):power;
  double mass=n.contains("mass")?n.getDouble("mass"):Math.max(1,n.getInt("count"));
  maxSpeed=(float)MathHelper.clamp(.12+.14*Math.sqrt(power)/(1+mass/120),.12,.65);
  acceleration=(float)MathHelper.clamp(.012*torque/(1+mass/45),.004,.055);
 }
 private int frontQuarter;
 private double targetX,targetY,targetZ;
 private float targetYaw,targetPitch;
 private int lerpSteps;
 private boolean animationReady;
 public int frontQuarter(){return frontQuarter;}
 public float bodyYaw(float yaw){return yaw-frontQuarter*90f;}
 private float oldTravel,visualTravel,oldSteer,visualSteer,oldRpm,visualRpm;
 public float travel(float delta){return MathHelper.lerp(delta,oldTravel,visualTravel);}
 public float steer(float delta){return MathHelper.lerp(delta,oldSteer,visualSteer);}
 public float rpm(float delta){return MathHelper.lerp(delta,oldRpm,visualRpm);}

 public VehicleEntity(EntityType<? extends VehicleEntity> type,World world){super(type,world);}
 @Override protected void initDataTracker(DataTracker.Builder b){b.add(DESIGN,new NbtCompound());b.add(TRAVEL,0f);b.add(STEER,0f);b.add(RPM,0f);b.add(SPEED,0f);}
 public NbtCompound design(){return getDataTracker().get(DESIGN);}
 public void setDesign(NbtCompound n){getDataTracker().set(DESIGN,n);cacheDesign();setBoundingBox(calculateBoundingBox());}
 @Override public void onTrackedDataSet(TrackedData<?> data){super.onTrackedDataSet(data);if(DESIGN.equals(data)){cacheDesign();setBoundingBox(calculateBoundingBox());}}
 @Override public Box calculateBoundingBox(){
  // A conservative yaw-independent footprint prevents the body passing through obstacles.
  if(getDataTracker()==null)return super.calculateBoundingBox();
  return new Box(getX()-radius,getY(),getZ()-radius,getX()+radius,getY()+bodyHeight,getZ()+radius);
 }
 @Override protected void readCustomDataFromNbt(NbtCompound n){setDesign(n.getCompound("design"));}
 @Override protected void writeCustomDataToNbt(NbtCompound n){n.put("design",design());}
 @Override public boolean isCollidable(){return true;}
 @Override public boolean canHit(){return !isRemoved();}
 @Override protected boolean canAddPassenger(Entity p){return !hasPassengers()&&p instanceof PlayerEntity;}
 @Override public ActionResult interact(PlayerEntity p,Hand hand){
  if(getWorld().isClient)return ActionResult.SUCCESS;
  if(p.getStackInHand(hand).getItem() instanceof VehicleTool||p.isSneaking()){
   boolean ok=VehicleWorkshop.park(this,p);
   p.sendMessage(net.minecraft.text.Text.translatable(ok?"workshop.bego.parked":"workshop.bego.park_failed"),true);return ActionResult.SUCCESS;
  }
  if(!hasPassengers())p.startRiding(this);return ActionResult.SUCCESS;
 }
 public void input(PlayerEntity p,int bits){if(getFirstPassenger()==p){input=bits&31;inputTime=getWorld().getTime();}}
 @Override public void updateTrackedPositionAndAngles(double x,double y,double z,float yaw,float pitch,int steps){
  if(!getWorld().isClient||getPos().squaredDistanceTo(x,y,z)>64){super.updateTrackedPositionAndAngles(x,y,z,yaw,pitch,steps);lerpSteps=0;return;}
  targetX=x;targetY=y;targetZ=z;targetYaw=yaw;targetPitch=pitch;lerpSteps=3;
 }
 @Override public void tick(){
  super.tick();
  if(getWorld().isClient){
   if(lerpSteps>0){
    setPosition(getX()+(targetX-getX())/lerpSteps,getY()+(targetY-getY())/lerpSteps,getZ()+(targetZ-getZ())/lerpSteps);
    setYaw(getYaw()+MathHelper.wrapDegrees(targetYaw-getYaw())/lerpSteps);setPitch(getPitch()+(targetPitch-getPitch())/lerpSteps);lerpSteps--;
   }
   if(!animationReady){visualTravel=getDataTracker().get(TRAVEL);animationReady=true;}
   oldTravel=visualTravel;visualTravel+=(getDataTracker().get(TRAVEL)-visualTravel)*.60f;
   oldSteer=visualSteer;visualSteer+=(getDataTracker().get(STEER)-visualSteer)*.32f;
   oldRpm=visualRpm;visualRpm+=(getDataTracker().get(RPM)-visualRpm)*.25f;return;
  }
  boolean driven=getFirstPassenger() instanceof PlayerEntity&&getWorld().getTime()-inputTime<=8;
  int keys=driven?input:0;int turn=((keys&8)!=0?1:0)-((keys&4)!=0?1:0);
  int drive=((keys&1)!=0?1:0)-((keys&2)!=0?1:0);boolean brake=(keys&16)!=0;
  float limit=maxSpeed,accel=acceleration;
  float desired=brake?0:drive*limit*(drive<0?.45f:1f);
  float rate=brake?.055f:drive==0?.007f:Math.signum(desired)!=Math.signum(speed)&&speed!=0?.03f:accel*.8f;
  speed+=MathHelper.clamp(desired-speed,-rate,rate);
  steering+=((float)turn-steering)*.16f;
  if(Math.abs(speed)>.004f)setYaw(getYaw()+steering*3.8f*MathHelper.clamp(Math.abs(speed)/.16f,.2f,1f)*Math.signum(speed));
  if(age%5!=0&&!driven&&Math.abs(speed)<.00001f&&isOnGround()&&getVelocity().lengthSquared()<.000001&&Math.abs(steering)<.0001f){speed=0;steering=0;getDataTracker().set(SPEED,0f);getDataTracker().set(STEER,0f);getDataTracker().set(RPM,0f);return;}
  double yaw=Math.toRadians(getYaw());Vec3d before=getPos(),vel=getVelocity();
  setVelocity(-Math.sin(yaw)*speed,Math.max(-.8,vel.y-.08),Math.cos(yaw)*speed);move(MovementType.SELF,getVelocity());
  if(isOnGround())setVelocity(getVelocity().x,0,getVelocity().z);
  Vec3d moved=getPos().subtract(before);float traveled=(float)(-Math.sin(yaw)*moved.x+Math.cos(yaw)*moved.z);
  if(horizontalCollision){speed=0;setVelocity(0,getVelocity().y,0);}
  getDataTracker().set(SPEED,traveled);getDataTracker().set(TRAVEL,getDataTracker().get(TRAVEL)+traveled);
  getDataTracker().set(STEER,steering*28f);
  getDataTracker().set(RPM,driven?(float)MathHelper.clamp(.15+Math.abs(speed)/limit*.85,0,1):0f);
 }
 @Override protected void updatePassengerPosition(Entity passenger,Entity.PositionUpdater updater){
  if(!getPassengerList().contains(passenger))return;
  double yaw=Math.toRadians(bodyYaw(getYaw())),x=seatX,z=seatZ;
  updater.accept(passenger,getX()+x*Math.cos(yaw)-z*Math.sin(yaw),getY()+seatY,getZ()+x*Math.sin(yaw)+z*Math.cos(yaw));
 }
}
