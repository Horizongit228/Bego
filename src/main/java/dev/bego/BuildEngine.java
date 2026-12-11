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
 public record Plan(BlockState state,int x,int y,int z,int w,int h,int d) {
  public List<BlockPos> cells(){List<BlockPos> out=new ArrayList<>();for(int a=Math.floorDiv(x,16);a<=Math.floorDiv(x+w-1,16);a++)for(int b=Math.floorDiv(y,16);b<=Math.floorDiv(y+h-1,16);b++)for(int c=Math.floorDiv(z,16);c<=Math.floorDiv(z+d-1,16);c++)out.add(new BlockPos(a,b,c));return out;}
  public Assembly.Piece local(BlockPos p,UUID id){return new Assembly.Piece(id,state,x-p.getX()*16,y-p.getY()*16,z-p.getZ()*16,w,h,d);}
 }
 public static BlockState oriented(CatalogBlock cb,PlayerEntity player,int turns){return cb.getDefaultState().with(CatalogBlock.FACING,BlockRotation.values()[Math.floorMod(turns,4)].rotate(player.getHorizontalFacing()));}
 public static Plan plan(World world,BlockHitResult hit,BlockState part){
  int[] dims=((CatalogBlock)part.getBlock()).dimensions(part);int w=dims[0],h=dims[1],d=dims[2];Vec3d v=hit.getPos();Direction side=hit.getSide();
  int x=(int)Math.round(v.x*8-w/4.0)*2,y=(int)Math.round(v.y*16),z=(int)Math.round(v.z*8-d/4.0)*2;
  switch(side){case EAST->x=(int)Math.round(v.x*16);case WEST->x=(int)Math.round(v.x*16)-w;case UP->y=(int)Math.round(v.y*16);case DOWN->y=(int)Math.round(v.y*16)-h;case SOUTH->z=(int)Math.round(v.z*16);case NORTH->z=(int)Math.round(v.z*16)-d;}
  // Existing standalone catalog studs are cosmetic connectors, not an extra layer.
  if(side==Direction.UP&&world.getBlockState(hit.getBlockPos()).getBlock() instanceof CatalogBlock cb)y=hit.getBlockPos().getY()*16+cb.dimensions(world.getBlockState(hit.getBlockPos()))[1];
  return new Plan(part,x,y,z,w,h,d);
 }
 public static VoxelShape shape(Assembly.Piece p){
  if(!(p.state().getBlock() instanceof CatalogBlock cb))return VoxelShapes.empty();
  return cb.body(p.state()).offset((p.x()-8+p.w()/2.0)/16.0,p.y()/16.0,(p.z()-8+p.d()/2.0)/16.0);
 }
 public static VoxelShape clipped(Assembly.Piece p){
  VoxelShape[] out={VoxelShapes.empty()};shape(p).forEachBox((a,b,c,d,e,f)->{double x=Math.max(0,a),y=Math.max(0,b),z=Math.max(0,c),u=Math.min(1,d),v=Math.min(1,e),w=Math.min(1,f);if(x<u&&y<v&&z<w)out[0]=VoxelShapes.union(out[0],VoxelShapes.cuboid(x,y,z,u,v,w));});return out[0];
 }
 static Assembly.Piece standalone(BlockState s){int[] d=((CatalogBlock)s.getBlock()).dimensions(s);return new Assembly.Piece(s,8-d[0]/2,0,8-d[2]/2,d[0],d[1],d[2]);}
 public static boolean valid(World world,PlayerEntity player,Plan plan){
  for(BlockPos pos:plan.cells()){
   if(!world.isInBuildLimit(pos)||!world.getWorldBorder().contains(pos)||!world.isChunkLoaded(pos)||!world.canPlayerModifyAt(player,pos))return false;
   BlockState old=world.getBlockState(pos);VoxelShape candidate=clipped(plan.local(pos,new UUID(0,0)));
   if(candidate.isEmpty())continue;
   if(world.getBlockEntity(pos) instanceof Assembly a){for(var p:a.pieces)if(VoxelShapes.matchesAnywhere(candidate,clipped(p),BooleanBiFunction.AND))return false;}
   else if(old.getBlock() instanceof CatalogBlock){if(VoxelShapes.matchesAnywhere(candidate,clipped(standalone(old)),BooleanBiFunction.AND))return false;}
   else if(!old.isAir())return false;
  }return true;
 }
 public static boolean place(World world,PlayerEntity player,Plan plan){
  if(!valid(world,player,plan))return false;UUID id=UUID.randomUUID();
  for(BlockPos pos:plan.cells()){
   Assembly.Piece piece=plan.local(pos,id);if(clipped(piece).isEmpty())continue;
   BlockState old=world.getBlockState(pos);
   if(!(world.getBlockEntity(pos) instanceof Assembly)){
    world.setBlockState(pos,Bego.ASSEMBLY.getDefaultState(),Block.NOTIFY_ALL);
    if(world.getBlockEntity(pos) instanceof Assembly a&&old.getBlock() instanceof CatalogBlock)a.pieces.add(standalone(old));
   }
   if(world.getBlockEntity(pos) instanceof Assembly a){a.pieces.add(piece);a.sync();}
  }return true;
 }
 public static void remove(World world,BlockPos origin,Assembly.Piece piece){
  Plan plan=new Plan(piece.state(),origin.getX()*16+piece.x(),origin.getY()*16+piece.y(),origin.getZ()*16+piece.z(),piece.w(),piece.h(),piece.d());
  for(BlockPos pos:plan.cells())if(world.getBlockEntity(pos) instanceof Assembly a){
   if(a.pieces.removeIf(p->p.id().equals(piece.id()))){if(a.pieces.isEmpty()&&!pos.equals(origin))world.removeBlock(pos,false);else a.sync();}
  }
 }
 public static ActionResult use(PlayerEntity player,World world,Hand hand,BlockHitResult hit){
  if(player.isSpectator()||!(player.getStackInHand(hand).getItem() instanceof BlockItem bi)||!(bi.getBlock() instanceof CatalogBlock cb))return ActionResult.PASS;
  if(!world.isClient){
   Plan plan=plan(world,hit,oriented(cb,player,RotationControl.turns(player)));
   if(place(world,player,plan)){if(!player.isCreative())player.getStackInHand(hand).decrement(1);}
   else player.sendMessage(net.minecraft.text.Text.translatable("message.bego.blocked"),true);
  }return ActionResult.SUCCESS;
 }
}
