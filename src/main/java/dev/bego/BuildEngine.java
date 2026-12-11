package dev.bego;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.function.BooleanBiFunction;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.*;
import net.minecraft.world.World;
public final class BuildEngine {
 public record Plan(BlockState state,int x,int y,int z,int w,int h,int d,boolean tileFaceBlocked) {
  public Plan(BlockState state,int x,int y,int z,int w,int h,int d){this(state,x,y,z,w,h,d,false);}
  public List<BlockPos> cells(){List<BlockPos> out=new ArrayList<>();for(int a=Math.floorDiv(x,16);a<=Math.floorDiv(x+w-1,16);a++)for(int b=Math.floorDiv(y,16);b<=Math.floorDiv(y+h-1,16);b++)for(int c=Math.floorDiv(z,16);c<=Math.floorDiv(z+d-1,16);c++)out.add(new BlockPos(a,b,c));return out;}
  public Assembly.Piece local(BlockPos p,UUID id){return new Assembly.Piece(id,state,x-p.getX()*16,y-p.getY()*16,z-p.getZ()*16,w,h,d);}
 }
 public static BlockState oriented(CatalogBlock cb,PlayerEntity player,int turns){return cb.getDefaultState().with(CatalogBlock.FACING,BlockRotation.values()[Math.floorMod(turns,4)].rotate(player.getHorizontalFacing()));}
 public static Plan plan(World world,BlockHitResult hit,BlockState part,boolean snap){
  Assembly.Piece target=target(world,hit);
  if(((CatalogBlock)part.getBlock()).isAxle()&&target!=null&&VehicleParts.wheel(target.state()))return AxleFit.plan(world,hit,target,part);
  int[] dims=((CatalogBlock)part.getBlock()).dimensions(part);int w=dims[0],h=dims[1],d=dims[2];Vec3d v=hit.getPos();Direction side=hit.getSide();
  int x=snap?(int)Math.round(v.x*8-w/4.0)*2:(int)Math.round(v.x*16-w/2.0),y=(int)Math.round(v.y*16),z=snap?(int)Math.round(v.z*8-d/4.0)*2:(int)Math.round(v.z*16-d/2.0);
  switch(side){case EAST->x=(int)Math.round(v.x*16);case WEST->x=(int)Math.round(v.x*16)-w;case UP->y=(int)Math.round(v.y*16);case DOWN->y=(int)Math.round(v.y*16)-h;case SOUTH->z=(int)Math.round(v.z*16);case NORTH->z=(int)Math.round(v.z*16)-d;}
  BlockPos pos=hit.getBlockPos();
  if(target!=null){
   int ax=pos.getX()*16+target.x(),ay=pos.getY()*16+target.y(),az=pos.getZ()*16+target.z();
   // Top of the base body, rather than the top of the decorative connector.
   if(side==Direction.UP&&target.state().getBlock() instanceof CatalogBlock){
    double top=shape(target).getBoundingBoxes().stream().filter(b->v.x-pos.getX()>=b.minX-0.0001&&v.x-pos.getX()<=b.maxX+0.0001&&v.z-pos.getZ()>=b.minZ-0.0001&&v.z-pos.getZ()<=b.maxZ+0.0001).mapToDouble(b->b.maxY).max().orElse((target.y()+target.h())/16.0);
    y=pos.getY()*16+(int)Math.ceil(top*16-0.00001);
   }
   if(snap){
    // Align studs to the actual clicked part's grid, not the world origin.
    if(side.getAxis()!=Direction.Axis.X)x=ax+2*(int)Math.round((v.x*16-w/2.0-ax)/2);
    if(side.getAxis()!=Direction.Axis.Z)z=az+2*(int)Math.round((v.z*16-d/2.0-az)/2);
    // Edge magnet: center or align matching edges when the cursor is close.
    if(side.getAxis()!=Direction.Axis.X)x=magnet(x,ax,ax+target.w()-w,ax+2*Math.round((target.w()-w)/4f));
    if(side.getAxis()!=Direction.Axis.Z)z=magnet(z,az,az+target.d()-d,az+2*Math.round((target.d()-d)/4f));
    if(side.getAxis().isHorizontal())y=magnet(y,ay,ay+target.h()-h,ay);
   }
  }
  return new Plan(part,x,y,z,w,h,d,side==Direction.UP&&target!=null&&isTile(target.state()));
 }
 private static int magnet(int value,int start,int end,int center){
  int best=value,dist=2;for(int a:new int[]{start,end,center})if(Math.abs(a-value)<dist){best=a;dist=Math.abs(a-value);}return best;
 }
 public static Assembly.Piece target(World world,BlockHitResult hit){
  BlockPos pos=hit.getBlockPos();BlockState state=world.getBlockState(pos);
  if(state.getBlock() instanceof CatalogBlock)return standalone(state);
  if(world.getBlockEntity(pos) instanceof Assembly a){
   Vec3d v=hit.getPos().subtract(Vec3d.of(pos)).subtract(hit.getSide().getOffsetX()*.0001,hit.getSide().getOffsetY()*.0001,hit.getSide().getOffsetZ()*.0001);
   return a.hit(v);
  }return null;
 }
 public static VoxelShape shape(Assembly.Piece p){
  if(!(p.state().getBlock() instanceof CatalogBlock cb))return VoxelShapes.empty();
  if(cb.isAxle())return VoxelShapes.cuboid(p.x()/16.0,p.y()/16.0,p.z()/16.0,(p.x()+p.w())/16.0,(p.y()+p.h())/16.0,(p.z()+p.d())/16.0);
  return cb.body(p.state()).offset((p.x()-8+p.w()/2.0)/16.0,p.y()/16.0,(p.z()-8+p.d()/2.0)/16.0);
 }
 // Keyed by the shared geometry identity, not UUID or color. Per-thread bounded cache.
 private record ClipKey(VoxelShape geometry,int x,int y,int z,int w,int h,int d){}
 private static final int CLIP_LIMIT=2048;
 private static final ThreadLocal<LinkedHashMap<ClipKey,VoxelShape>> CLIPS=ThreadLocal.withInitial(()->new LinkedHashMap<>(256,.75f,true){
  @Override protected boolean removeEldestEntry(Map.Entry<ClipKey,VoxelShape> e){return size()>CLIP_LIMIT;}
 });
 public static VoxelShape clipped(Assembly.Piece p){
  if(!(p.state().getBlock() instanceof CatalogBlock cb))return VoxelShapes.empty();
  ClipKey key=new ClipKey(cb.isAxle()?null:cb.body(p.state()),p.x(),p.y(),p.z(),p.w(),p.h(),p.d());
  var cache=CLIPS.get();VoxelShape result=cache.get(key);if(result!=null)return result;
  VoxelShape s=shape(p);
  if(s.isEmpty())result=s;
  else if(p.x()>=0&&p.y()>=0&&p.z()>=0&&p.x()+p.w()<=16&&p.y()+p.h()<=16&&p.z()+p.d()<=16)result=s;
  else result=VoxelShapes.combineAndSimplify(s,VoxelShapes.fullCube(),BooleanBiFunction.AND);
  cache.put(key,result);return result;
 }
 static Assembly.Piece standalone(BlockState s){int[] d=((CatalogBlock)s.getBlock()).dimensions(s);return new Assembly.Piece(s,8-d[0]/2,0,8-d[2]/2,d[0],d[1],d[2]);}
 public static boolean isTile(BlockState state){return state.getBlock() instanceof CatalogBlock cb&&cb.isSmoothTile();}
 private static boolean overlapsTileTop(Plan plan,BlockPos pos,Assembly.Piece tile){
  if(!isTile(tile.state()))return false;
  int x=pos.getX()*16+tile.x(),y=pos.getY()*16+tile.y(),z=pos.getZ()*16+tile.z();
  return plan.y()==y+tile.h()&&plan.x()<x+tile.w()&&plan.x()+plan.w()>x&&plan.z()<z+tile.d()&&plan.z()+plan.d()>z;
 }
 public static boolean blockedByTile(World world,Plan plan){return blockedByTile(world,plan,null,null);}
 private static boolean blockedByTile(World world,Plan plan,UUID ignore,BlockPos standaloneSource){
  if(plan.tileFaceBlocked())return true;
  int row=Math.floorDiv(plan.y()-1,16);
  for(int x=Math.floorDiv(plan.x(),16);x<=Math.floorDiv(plan.x()+plan.w()-1,16);x++)
   for(int z=Math.floorDiv(plan.z(),16);z<=Math.floorDiv(plan.z()+plan.d()-1,16);z++){
    BlockPos pos=new BlockPos(x,row,z);
    if(!world.isChunkLoaded(pos))continue;
    if(world.getBlockEntity(pos) instanceof Assembly a){for(var p:a.pieces)if(!p.id().equals(ignore)&&overlapsTileTop(plan,pos,p))return true;}
    else {BlockState state=world.getBlockState(pos);if(!pos.equals(standaloneSource)&&isTile(state)&&overlapsTileTop(plan,pos,standalone(state)))return true;}
   }
  return false;
 }
 public static boolean valid(World world,PlayerEntity player,Plan plan){return valid(world,player,plan,null,null);}
 private static boolean valid(World world,PlayerEntity player,Plan plan,UUID ignore,BlockPos standaloneSource){
  if(plan==null||blockedByTile(world,plan,ignore,standaloneSource))return false;
  for(BlockPos pos:plan.cells()){
   if(!world.isInBuildLimit(pos)||!world.getWorldBorder().contains(pos)||!world.isChunkLoaded(pos)||!world.canPlayerModifyAt(player,pos))return false;
   BlockState old=world.getBlockState(pos);VoxelShape candidate=clipped(plan.local(pos,new UUID(0,0)));
   if(candidate.isEmpty())continue;
   if(world.getBlockEntity(pos) instanceof Assembly a){if(ignore==null){if(VoxelShapes.matchesAnywhere(candidate,a.outline(),BooleanBiFunction.AND))return false;}else for(var p:a.pieces)if(!p.id().equals(ignore)&&VoxelShapes.matchesAnywhere(candidate,a.clipped(p),BooleanBiFunction.AND))return false;}
   else if(old.getBlock() instanceof CatalogBlock){if(!pos.equals(standaloneSource)&&VoxelShapes.matchesAnywhere(candidate,clipped(standalone(old)),BooleanBiFunction.AND))return false;}
   else if(!old.isAir())return false;
  }return true;
 }
 public static boolean place(World world,PlayerEntity player,Plan plan){
  if(!valid(world,player,plan))return false;UUID id=UUID.randomUUID();
  Map<BlockPos,Assembly.Piece> next=new LinkedHashMap<>();
  for(BlockPos pos:plan.cells()){var piece=plan.local(pos,id);if(!clipped(piece).isEmpty())next.put(pos,piece);}
  Map<BlockPos,BlockState> prepared=new LinkedHashMap<>();
  for(BlockPos pos:next.keySet()){
   if(world.getBlockEntity(pos) instanceof Assembly)continue;
   BlockState old=world.getBlockState(pos);prepared.put(pos,old);
   world.setBlockState(pos,Bego.ASSEMBLY.getDefaultState(),Block.NOTIFY_ALL);
   if(!(world.getBlockEntity(pos) instanceof Assembly)){
    for(var entry:prepared.entrySet())world.setBlockState(entry.getKey(),entry.getValue(),Block.NOTIFY_ALL);
    return false;
   }
  }
  for(var entry:prepared.entrySet())if(entry.getValue().getBlock() instanceof CatalogBlock&&world.getBlockEntity(entry.getKey()) instanceof Assembly assembly)assembly.pieces.add(standalone(entry.getValue()));
  for(var entry:next.entrySet())if(world.getBlockEntity(entry.getKey()) instanceof Assembly assembly){assembly.pieces.add(entry.getValue());assembly.sync();}
  return !next.isEmpty();
 }
 public record Move(Plan source,Plan destination,UUID id,BlockPos standaloneSource){}
 public static Move movePlan(World world,BlockHitResult hit,boolean inward){
  var p=target(world,hit);if(p==null)return null;
  BlockPos pos=hit.getBlockPos();Direction dir=inward?hit.getSide().getOpposite():hit.getSide();
  Plan source=new Plan(p.state(),pos.getX()*16+p.x(),pos.getY()*16+p.y(),pos.getZ()*16+p.z(),p.w(),p.h(),p.d());
  Plan destination=new Plan(p.state(),source.x()+dir.getOffsetX(),source.y()+dir.getOffsetY(),source.z()+dir.getOffsetZ(),p.w(),p.h(),p.d());
  return new Move(source,destination,p.id(),world.getBlockState(pos).getBlock() instanceof CatalogBlock?pos:null);
 }
 public static boolean validMove(World world,PlayerEntity player,Move move){
  if(move==null||player.isSpectator()||!player.getAbilities().allowModifyWorld)return false;
  for(BlockPos pos:move.source().cells()){
   if(!world.isChunkLoaded(pos)||!world.getWorldBorder().contains(pos)||!world.canPlayerModifyAt(player,pos))return false;
   var part=move.source().local(pos,move.id());if(clipped(part).isEmpty())continue;
   if(pos.equals(move.standaloneSource())){if(!world.getBlockState(pos).equals(part.state()))return false;}
   else if(!(world.getBlockEntity(pos) instanceof Assembly a)||!a.pieces.contains(part))return false;
  }
  return valid(world,player,move.destination(),move.id(),move.standaloneSource());
 }
 public static boolean relocate(World world,PlayerEntity player,Move move){
  if(world.isClient||!validMove(world,player,move))return false;
  Map<BlockPos,Assembly.Piece> next=new LinkedHashMap<>();
  for(BlockPos pos:move.destination().cells()){
   var p=move.destination().local(pos,move.id());if(!clipped(p).isEmpty())next.put(pos,p);
  }
  // Prepare all destination cells first; no source piece is removed until preparation succeeds.
  Map<BlockPos,BlockState> prepared=new LinkedHashMap<>();
  for(BlockPos pos:next.keySet()){
   if(world.getBlockEntity(pos) instanceof Assembly)continue;
   BlockState old=world.getBlockState(pos);prepared.put(pos,old);
   world.setBlockState(pos,Bego.ASSEMBLY.getDefaultState(),Block.NOTIFY_ALL);
   if(!(world.getBlockEntity(pos) instanceof Assembly)){
    for(var entry:prepared.entrySet()){
     if(world.getBlockEntity(entry.getKey()) instanceof Assembly a)a.pieces.clear();
     world.setBlockState(entry.getKey(),entry.getValue(),Block.NOTIFY_ALL);
    }
    return false;
   }
  }
  for(var entry:prepared.entrySet())if(entry.getValue().getBlock() instanceof CatalogBlock&&!entry.getKey().equals(move.standaloneSource())&&world.getBlockEntity(entry.getKey()) instanceof Assembly a)a.pieces.add(standalone(entry.getValue()));
  Set<BlockPos> changed=new LinkedHashSet<>(move.source().cells());changed.addAll(next.keySet());
  for(BlockPos pos:changed){
   if(world.getBlockEntity(pos) instanceof Assembly a){
    a.pieces.removeIf(p->p.id().equals(move.id()));
    if(next.containsKey(pos))a.pieces.add(next.get(pos));
    if(a.pieces.isEmpty())world.removeBlock(pos,false);else a.sync();
   }else if(pos.equals(move.standaloneSource()))world.removeBlock(pos,false);
  }
  return true;
 }
 public static boolean canRemove(World world,PlayerEntity player,BlockPos origin,Assembly.Piece piece){
  Plan plan=new Plan(piece.state(),origin.getX()*16+piece.x(),origin.getY()*16+piece.y(),origin.getZ()*16+piece.z(),piece.w(),piece.h(),piece.d());
  for(BlockPos pos:plan.cells()){
   if(!world.isChunkLoaded(pos)||!world.getWorldBorder().contains(pos)||!world.canPlayerModifyAt(player,pos))return false;
  }
  return true;
 }
 public static void remove(World world,BlockPos origin,Assembly.Piece piece){
  Plan plan=new Plan(piece.state(),origin.getX()*16+piece.x(),origin.getY()*16+piece.y(),origin.getZ()*16+piece.z(),piece.w(),piece.h(),piece.d());
  for(BlockPos pos:plan.cells())if(world.getBlockEntity(pos) instanceof Assembly a){
   if(a.pieces.removeIf(p->p.id().equals(piece.id()))){if(a.pieces.isEmpty()&&!pos.equals(origin))world.removeBlock(pos,false);else a.sync();}
  }
 }
 public static ActionResult use(PlayerEntity player,World world,Hand hand,BlockHitResult hit){
  if(player.isSpectator()||!player.getAbilities().allowModifyWorld||!(player.getStackInHand(hand).getItem() instanceof BlockItem bi))return ActionResult.PASS;
  if(!(bi.getBlock() instanceof CatalogBlock cb)){
   if(bi.getBlock() instanceof ConstructionBlock&&hit.getSide()==Direction.UP){var p=target(world,hit);if(p!=null&&isTile(p.state())){if(!world.isClient)player.sendMessage(net.minecraft.text.Text.translatable("message.bego.tile_blocked"),true);return ActionResult.FAIL;}}
   return ActionResult.PASS;
  }
  if(!world.isClient){
   Plan plan=plan(world,hit,oriented(cb,player,RotationControl.turns(player)),!player.isSneaking());
   if(plan==null){player.sendMessage(net.minecraft.text.Text.translatable("message.bego.axle_no_pair"),true);return ActionResult.SUCCESS;}
   if(place(world,player,plan)){if(!player.isCreative())player.getStackInHand(hand).decrement(1);}
   else player.sendMessage(net.minecraft.text.Text.translatable(blockedByTile(world,plan)?"message.bego.tile_blocked":"message.bego.blocked"),true);
  }return ActionResult.SUCCESS;
 }
}
