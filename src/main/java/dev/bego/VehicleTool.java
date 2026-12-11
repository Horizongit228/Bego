package dev.bego;
import java.util.*;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.nbt.*;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
public class VehicleTool extends Item {
 private record Selection(ServerWorld world,BlockPos first,BlockPos second){}
 private static final Map<UUID,Selection> selections=new HashMap<>();
 public VehicleTool(Settings s){super(s);}
 static void init(){ServerPlayConnectionEvents.DISCONNECT.register((h,s)->selections.remove(h.player.getUuid()));}
 private static ActionResult message(PlayerEntity p,String key,Object...args){p.sendMessage(Text.translatable("vehicle.bego."+key,args),true);return ActionResult.SUCCESS;}
 @Override public ActionResult useOnBlock(ItemUsageContext ctx){
  PlayerEntity p=ctx.getPlayer();if(p==null)return ActionResult.FAIL;
  if(ctx.getWorld().isClient)return ActionResult.SUCCESS;
  if(!p.isCreative()||!p.getAbilities().allowModifyWorld)return message(p,"creative");
  ServerWorld world=(ServerWorld)ctx.getWorld();UUID user=p.getUuid();BlockPos pos=ctx.getBlockPos();
  if(p.isSneaking()){selections.remove(user);return message(p,"reset");}
  Selection sel=selections.get(user);
  if(sel==null||sel.world()!=world){selections.put(user,new Selection(world,pos,null));return message(p,"first");}
  if(sel.second()==null){selections.put(user,new Selection(world,sel.first(),pos));return message(p,"second");}
  int x0=Math.min(sel.first().getX(),sel.second().getX()),x1=Math.max(sel.first().getX(),sel.second().getX());
  int y0=Math.min(sel.first().getY(),sel.second().getY()),y1=Math.max(sel.first().getY(),sel.second().getY());
  int z0=Math.min(sel.first().getZ(),sel.second().getZ()),z1=Math.max(sel.first().getZ(),sel.second().getZ());
  if(x1-x0>=12||z1-z0>=12||y1-y0>=6){selections.remove(user);return message(p,"too_large");}
  Map<UUID,BuildEngine.Plan> parts=new LinkedHashMap<>();
  for(BlockPos b:BlockPos.iterate(x0,y0,z0,x1,y1,z1)){
   if(!world.isChunkLoaded(b)||!world.canPlayerModifyAt(p,b))return message(p,"blocked");
   if(world.getBlockEntity(b) instanceof Assembly a){
    for(var piece:a.pieces){
     if(!(piece.state().getBlock() instanceof CatalogBlock))continue;
     parts.putIfAbsent(piece.id(),new BuildEngine.Plan(piece.state(),b.getX()*16+piece.x(),b.getY()*16+piece.y(),b.getZ()*16+piece.z(),piece.w(),piece.h(),piece.d()));
    }
   }else if(world.getBlockState(b).getBlock() instanceof CatalogBlock){
    var piece=BuildEngine.standalone(world.getBlockState(b));
    parts.put(piece.id(),new BuildEngine.Plan(piece.state(),b.getX()*16+piece.x(),b.getY()*16+piece.y(),b.getZ()*16+piece.z(),piece.w(),piece.h(),piece.d()));
   }
   if(parts.size()>2048)return message(p,"too_large");
  }
  if(parts.isEmpty())return message(p,"missing");
  int wheels=0,engines=0,seats=0,minX=Integer.MAX_VALUE,minY=Integer.MAX_VALUE,minZ=Integer.MAX_VALUE,maxX=Integer.MIN_VALUE,maxY=Integer.MIN_VALUE,maxZ=Integer.MIN_VALUE;
  BuildEngine.Plan seat=null;
  for(var part:parts.values()){
   if(part.x()<x0*16||part.y()<y0*16||part.z()<z0*16||part.x()+part.w()>(x1+1)*16||part.y()+part.h()>(y1+1)*16||part.z()+part.d()>(z1+1)*16)return message(p,"cut");
   switch(VehicleParts.kind(part.state())){case "wheel"->wheels++;case "engine"->engines++;case "seat"->{seats++;if(seat==null)seat=part;}}
   minX=Math.min(minX,part.x());minY=Math.min(minY,part.y());minZ=Math.min(minZ,part.z());maxX=Math.max(maxX,part.x()+part.w());maxY=Math.max(maxY,part.y()+part.h());maxZ=Math.max(maxZ,part.z()+part.d());
  }
  if(wheels<4||engines<1||seats<1)return message(p,"missing");
  // Check that all pieces form a single face-connected body (edge/corner alone does not count).
  List<BuildEngine.Plan> list=new ArrayList<>(parts.values());boolean[] seen=new boolean[list.size()];ArrayDeque<Integer> queue=new ArrayDeque<>();seen[0]=true;queue.add(0);int reached=0;
  while(!queue.isEmpty()){var a=list.get(queue.remove());reached++;for(int i=0;i<list.size();i++)if(!seen[i]&&touches(a,list.get(i))){seen[i]=true;queue.add(i);}}
  if(reached!=list.size())return message(p,"disconnected");
  NbtCompound data=new NbtCompound();NbtList entries=new NbtList();
  double cx=(minX+maxX)/2.0,cz=(minZ+maxZ)/2.0;
  for(var part:list){
   NbtCompound entry=new NbtCompound();entry.put("state",NbtHelper.fromBlockState(part.state()));
   entry.putDouble("x",(part.x()-cx-8+part.w()/2.0)/16);entry.putDouble("y",(part.y()-minY)/16.0);entry.putDouble("z",(part.z()-cz-8+part.d()/2.0)/16);
   entries.add(entry);
  }
  data.put("parts",entries);data.putDouble("width",(maxX-minX)/16.0);data.putDouble("height",(maxY-minY)/16.0);data.putDouble("depth",(maxZ-minZ)/16.0);
  data.putDouble("seatX",(seat.x()+seat.w()/2.0-cx)/16);data.putDouble("seatY",(seat.y()+seat.h()-minY)/16.0);data.putDouble("seatZ",(seat.z()+seat.d()/2.0-cz)/16);
  data.putInt("engines",engines);data.putInt("count",list.size());data.putUuid("owner",user);
  VehicleEntity vehicle=new VehicleEntity(Bego.VEHICLE,world);vehicle.setDesign(data);
  BlockPos ground=pos.offset(ctx.getSide());vehicle.setPosition(ground.getX()+.5,ground.getY()+.01,ground.getZ()+.5);
  vehicle.setBoundingBox(vehicle.calculateBoundingBox());
  if(!world.getWorldBorder().contains(ground)||!world.canPlayerModifyAt(p,ground)||!world.isSpaceEmpty(vehicle,vehicle.getBoundingBox())||!world.spawnEntity(vehicle))return message(p,"blocked");
  selections.remove(user);return message(p,"spawned",list.size());
 }
 private static boolean touches(BuildEngine.Plan a,BuildEngine.Plan b){
  int x=Math.min(a.x()+a.w(),b.x()+b.w())-Math.max(a.x(),b.x());
  int y=Math.min(a.y()+a.h(),b.y()+b.h())-Math.max(a.y(),b.y());
  int z=Math.min(a.z()+a.d(),b.z()+b.d())-Math.max(a.z(),b.z());
  return (x==0&&y>0&&z>0)||(y==0&&x>0&&z>0)||(z==0&&x>0&&y>0);
 }
}
