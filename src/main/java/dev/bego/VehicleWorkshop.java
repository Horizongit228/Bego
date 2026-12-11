package dev.bego;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.nbt.*;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.world.World;
public final class VehicleWorkshop{
 public static final int MAX_PARTS=2048;
 private record Ref(UUID id,BuildEngine.Plan plan,BlockPos standalone){}
 public record Scan(List<BuildEngine.Plan> parts,int wheels,int engines,int seats,int axles,String error){}
 private record Selection(List<Ref> refs,Scan scan){}
 private static BuildEngine.Plan global(BlockPos pos,Assembly.Piece p){return new BuildEngine.Plan(p.state(),pos.getX()*16+p.x(),pos.getY()*16+p.y(),pos.getZ()*16+p.z(),p.w(),p.h(),p.d());}
 private static Ref ref(BlockPos pos,Assembly.Piece p,boolean standalone){return new Ref(standalone?null:p.id(),global(pos,p),standalone?pos.toImmutable():null);}
 private static Object key(Ref r){return r.standalone()!=null?r.standalone():r.id();}
 private static List<Ref> at(World world,BlockPos pos){
  if(!world.isChunkLoaded(pos))return List.of();
  if(world.getBlockEntity(pos) instanceof Assembly a)return a.snapshot().stream().filter(p->p.state().getBlock() instanceof CatalogBlock).map(p->ref(pos,p,false)).toList();
  var state=world.getBlockState(pos);
  if(state.getBlock() instanceof CatalogBlock)return List.of(ref(pos,BuildEngine.standalone(state),true));
  return List.of();
 }
 private static Selection selection(World world,BlockHitResult hit){
  var p=BuildEngine.target(world,hit);
  if(p==null)return new Selection(List.of(),new Scan(List.of(),0,0,0,0,"target"));
  Ref seed=ref(hit.getBlockPos(),p,world.getBlockState(hit.getBlockPos()).getBlock() instanceof CatalogBlock);
  Map<Object,Ref> found=new LinkedHashMap<>();found.put(key(seed),seed);ArrayDeque<Ref> queue=new ArrayDeque<>();queue.add(seed);
  Map<BlockPos,List<Ref>> cache=new HashMap<>();
  int minX=seed.plan().x(),minY=seed.plan().y(),minZ=seed.plan().z(),maxX=minX+seed.plan().w(),maxY=minY+seed.plan().h(),maxZ=minZ+seed.plan().d();
  String error=null;
  outer:while(!queue.isEmpty()){
   var a=queue.remove().plan();
   for(BlockPos mutable:BlockPos.iterate(Math.floorDiv(a.x()-1,16),Math.floorDiv(a.y()-1,16),Math.floorDiv(a.z()-1,16),Math.floorDiv(a.x()+a.w(),16),Math.floorDiv(a.y()+a.h(),16),Math.floorDiv(a.z()+a.d(),16))){
    BlockPos pos=mutable.toImmutable();
    if(!world.isChunkLoaded(pos))continue;
    for(var b:cache.computeIfAbsent(pos,k->at(world,k))){
     if(found.containsKey(key(b))||!VehicleDesign.touches(a,b.plan()))continue;
     var q=b.plan();minX=Math.min(minX,q.x());minY=Math.min(minY,q.y());minZ=Math.min(minZ,q.z());maxX=Math.max(maxX,q.x()+q.w());maxY=Math.max(maxY,q.y()+q.h());maxZ=Math.max(maxZ,q.z()+q.d());
     if(found.size()>=MAX_PARTS||maxX-minX>384||maxY-minY>192||maxZ-minZ>384){error="limit";break outer;}
     found.put(key(b),b);queue.add(b);
    }
   }
  }
  List<Ref> refs=List.copyOf(found.values());List<BuildEngine.Plan> plans=refs.stream().map(Ref::plan).toList();
  int wheels=0,engines=0,seats=0,axles=0;
  for(var q:plans){if(VehicleParts.wheel(q.state()))wheels++;if(VehicleParts.engine(q.state()))engines++;if(VehicleParts.seat(q.state()))seats++;if(VehicleParts.kind(q.state()).equals("axle"))axles++;}
  return new Selection(refs,new Scan(plans,wheels,engines,seats,axles,error));
 }
 public static Scan scan(World world,BlockHitResult hit){return selection(world,hit).scan();}
 public static String problem(Scan s){
  if(s.error()!=null)return s.error();
  if(s.wheels()<4)return "need_wheels";
  if(s.engines()<1)return "need_engine";
  if(s.seats()<1)return "need_seat";
  return null;
 }
 public static Text status(Scan s){return Text.translatable("workshop.bego.status",s.parts().size(),s.wheels(),s.engines(),s.seats(),s.axles());}
 private static boolean allowed(World world,PlayerEntity player,BlockPos pos){return world.isInBuildLimit(pos)&&world.isChunkLoaded(pos)&&world.getWorldBorder().contains(pos)&&world.canPlayerModifyAt(player,pos);}
 private record Snapshot(BlockState state,List<Assembly.Piece> parts){}
 private static Snapshot snapshot(World world,BlockPos pos){return new Snapshot(world.getBlockState(pos),world.getBlockEntity(pos) instanceof Assembly a?List.copyOf(a.pieces):List.of());}
 private static void rollback(World world,Map<BlockPos,Snapshot> saved){
  for(var e:saved.entrySet()){
   BlockPos pos=e.getKey();Snapshot old=e.getValue();
   if(world.getBlockEntity(pos) instanceof Assembly a)a.pieces.clear();
   world.setBlockState(pos,old.state(),Block.NOTIFY_ALL);
   if(world.getBlockEntity(pos) instanceof Assembly a){a.pieces.clear();a.pieces.addAll(old.parts());a.sync();}
  }
 }
 public static ActionResult activate(PlayerEntity p,World world,BlockHitResult hit,boolean inspect){
  if(world.isClient)return ActionResult.SUCCESS;
  if(!p.isCreative()||!p.getAbilities().allowModifyWorld||p.isSpectator()){p.sendMessage(Text.translatable("vehicle.bego.creative"),true);return ActionResult.FAIL;}
  Selection selection=selection(world,hit);Scan s=selection.scan();String problem=problem(s);
  if(inspect||problem!=null){
   Text message=status(s);if(problem!=null)message=message.copy().append(Text.literal(" | ")).append(Text.translatable(problem.equals("need_wheels")?"vehicle.bego.need_wheels":problem.equals("need_engine")||problem.equals("need_seat")?"vehicle.bego."+problem:"workshop.bego."+problem,Math.max(0,4-s.wheels())));
   p.sendMessage(message,true);return ActionResult.SUCCESS;
  }
  Map<BlockPos,Snapshot> saved=new LinkedHashMap<>();Map<BlockPos,Set<UUID>> remove=new LinkedHashMap<>();Set<BlockPos> standalone=new HashSet<>();
  for(Ref ref:selection.refs()){
   for(BlockPos pos:ref.plan().cells()){
    if(!allowed(world,p,pos)){p.sendMessage(Text.translatable("vehicle.bego.blocked"),true);return ActionResult.FAIL;}
    if(BuildEngine.clipped(ref.plan().local(pos,ref.id()==null?new UUID(0,0):ref.id())).isEmpty())continue;
    if(pos.equals(ref.standalone())){if(!world.getBlockState(pos).equals(ref.plan().state()))return ActionResult.FAIL;standalone.add(pos);}
    else if(world.getBlockEntity(pos) instanceof Assembly a&&a.pieces.contains(ref.plan().local(pos,ref.id())))remove.computeIfAbsent(pos,k->new HashSet<>()).add(ref.id());
    else {p.sendMessage(Text.translatable("vehicle.bego.blocked"),true);return ActionResult.FAIL;}
    saved.putIfAbsent(pos,snapshot(world,pos));
   }
  }
  NbtCompound data=VehicleDesign.encode(s.parts(),p.getUuid());
  int minX=s.parts().stream().mapToInt(BuildEngine.Plan::x).min().orElseThrow(),minY=s.parts().stream().mapToInt(BuildEngine.Plan::y).min().orElseThrow(),minZ=s.parts().stream().mapToInt(BuildEngine.Plan::z).min().orElseThrow();
  VehicleEntity v=new VehicleEntity(Bego.VEHICLE,world);v.setDesign(data);v.setYaw(VehicleDesign.frontQuarter(data)*90f);v.setPosition(minX/16.0+data.getDouble("width")/2,minY/16.0,minZ/16.0+data.getDouble("depth")/2);
  v.setBoundingBox(v.calculateBoundingBox());
  // Remove only selected fragments before deleting empty container blocks.
  for(var entry:remove.entrySet())if(world.getBlockEntity(entry.getKey()) instanceof Assembly a){a.pieces.removeIf(piece->entry.getValue().contains(piece.id()));a.sync();}
  for(BlockPos pos:saved.keySet()){
   if(standalone.contains(pos)||(world.getBlockEntity(pos) instanceof Assembly a&&a.pieces.isEmpty())){
    if(!world.removeBlock(pos,false)){rollback(world,saved);p.sendMessage(Text.translatable("vehicle.bego.blocked"),true);return ActionResult.FAIL;}
   }
  }
  if(!world.isSpaceEmpty(v,v.getBoundingBox())||!((ServerWorld)world).spawnEntity(v)){
   rollback(world,saved);p.sendMessage(Text.translatable("vehicle.bego.blocked"),true);return ActionResult.FAIL;
  }
  p.sendMessage(Text.translatable("workshop.bego.activated",s.parts().size()),true);return ActionResult.SUCCESS;
 }
 public static List<BuildEngine.Plan> restorePlans(NbtCompound data,double x,double y,double z,int quarter){
  List<BuildEngine.Plan> out=new ArrayList<>();NbtList list=data.getList("parts",10);quarter=Math.floorMod(quarter,4);
  for(int i=0;i<list.size();i++){
   var n=list.getCompound(i);BlockState state=NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(),n.getCompound("state"));
   if(!(state.getBlock() instanceof CatalogBlock cb))return List.of();
   int[] dim=cb.dimensions(state);int w=n.contains("w")?n.getInt("w"):dim[0],h=n.contains("h")?n.getInt("h"):dim[1],d=n.contains("d")?n.getInt("d"):dim[2];
   if(w<1||h<1||d<1||w>192||h>16||d>192)return List.of();
   double cx=n.getDouble("x")+.5,cz=n.getDouble("z")+.5;
   double rx=switch(quarter){case 1->-cz;case 2->-cx;case 3->cz;default->cx;};
   double rz=switch(quarter){case 1->cx;case 2->-cz;case 3->-cx;default->cz;};
   if((quarter&1)!=0){int t=w;w=d;d=t;}
   state=state.with(CatalogBlock.FACING,BlockRotation.values()[quarter].rotate(state.get(CatalogBlock.FACING)));
   out.add(new BuildEngine.Plan(state,(int)Math.round((x+rx)*16-w/2.0),(int)Math.round((y+n.getDouble("y"))*16),(int)Math.round((z+rz)*16-d/2.0),w,h,d));
  }
  return out;
 }
 public static boolean build(World world,PlayerEntity p,List<BuildEngine.Plan> plans){
  if(plans.isEmpty()||plans.size()>MAX_PARTS)return false;
  Map<BlockPos,List<Assembly.Piece>> dest=new LinkedHashMap<>();
  Map<BlockPos,net.minecraft.util.shape.VoxelShape> occupied=new HashMap<>();
  for(var plan:plans){
   if(!BuildEngine.valid(world,p,plan))return false;
   UUID id=UUID.randomUUID();
   for(BlockPos pos:plan.cells()){
    var part=plan.local(pos,id);var shape=BuildEngine.clipped(part);if(shape.isEmpty())continue;
    var list=dest.computeIfAbsent(pos,k->new ArrayList<>());
    var existing=occupied.get(pos);if(existing!=null&&VoxelShapes.matchesAnywhere(shape,existing,BooleanBiFunction.AND))return false;
    occupied.put(pos,existing==null?shape:VoxelShapes.union(existing,shape));list.add(part);
   }
  }
  Map<BlockPos,Snapshot> saved=new LinkedHashMap<>();
  for(BlockPos pos:dest.keySet())saved.put(pos,snapshot(world,pos));
  for(BlockPos pos:dest.keySet()){
   if(world.getBlockEntity(pos) instanceof Assembly)continue;
   world.setBlockState(pos,Bego.ASSEMBLY.getDefaultState(),Block.NOTIFY_ALL);
   if(!(world.getBlockEntity(pos) instanceof Assembly)){rollback(world,saved);return false;}
  }
  for(var entry:dest.entrySet())if(world.getBlockEntity(entry.getKey()) instanceof Assembly a){
   var old=saved.get(entry.getKey());if(old.state().getBlock() instanceof CatalogBlock)a.pieces.add(BuildEngine.standalone(old.state()));
   a.pieces.addAll(entry.getValue());a.sync();
  }
  return true;
 }
 public static boolean park(VehicleEntity v,PlayerEntity p){
  if(v.hasPassengers()||!p.isCreative()||!p.getAbilities().allowModifyWorld||!v.design().containsUuid("owner")||!v.design().getUuid("owner").equals(p.getUuid())||v.getVelocity().horizontalLengthSquared()>.0025)return false;
  int quarter=Math.round(v.bodyYaw(v.getYaw())/90f);
  List<BuildEngine.Plan> plans=restorePlans(v.design(),v.getX(),v.getY(),v.getZ(),quarter);
  if(!build(v.getWorld(),p,plans))return false;
  v.discard();return true;
 }
}
