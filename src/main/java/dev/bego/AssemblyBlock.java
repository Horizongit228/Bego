package dev.bego;
import com.mojang.serialization.MapCodec;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.*;
import net.minecraft.world.*;
public class AssemblyBlock extends BlockWithEntity {
 public AssemblyBlock(Settings s){super(s);}
 @Override protected MapCodec<? extends BlockWithEntity> getCodec(){return createCodec(AssemblyBlock::new);}
 @Override public BlockEntity createBlockEntity(BlockPos p,BlockState s){return new Assembly(p,s);}
 @Override protected BlockRenderType getRenderType(BlockState s){return BlockRenderType.INVISIBLE;}
 @Override protected VoxelShape getOutlineShape(BlockState s,BlockView w,BlockPos pos,ShapeContext c){
  VoxelShape shape=VoxelShapes.empty();if(w.getBlockEntity(pos) instanceof Assembly a)for(var p:a.pieces)shape=VoxelShapes.union(shape,Block.createCuboidShape(p.x(),p.y(),p.z(),p.x()+p.w(),p.y()+p.h(),p.z()+p.d()));return shape.isEmpty()?VoxelShapes.fullCube():shape;
 }
 @Override protected ItemActionResult onUseWithItem(ItemStack stack,BlockState s,World w,BlockPos pos,PlayerEntity player,Hand hand,BlockHitResult hit){
  if(!(stack.getItem() instanceof BlockItem bi)||!(bi.getBlock() instanceof CatalogBlock cb)||!(w.getBlockEntity(pos) instanceof Assembly a))return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  BlockState part=cb.getDefaultState().with(CatalogBlock.FACING,player.getHorizontalFacing());
  if(!w.isClient && add(a,part,hit,player)){if(!player.isCreative())stack.decrement(1);}
  return ItemActionResult.SUCCESS;
 }
 static boolean add(Assembly a,BlockState part,BlockHitResult hit,PlayerEntity player){
  CatalogBlock cb=(CatalogBlock)part.getBlock();int[] dims=cb.dimensions(part);int w=dims[0],h=dims[1],d=dims[2];Vec3d v=hit.getPos().subtract(Vec3d.of(a.getPos()));Direction side=hit.getSide();
  int x=(int)Math.floor(v.x*8)*2-w/2,z=(int)Math.floor(v.z*8)*2-d/2,y=(int)Math.floor(v.y*16+.01);
  x=Math.floorDiv(x,2)*2;z=Math.floorDiv(z,2)*2;
  if(side==Direction.EAST)x=(int)Math.round(v.x*16);if(side==Direction.WEST)x=(int)Math.round(v.x*16)-w;
  if(side==Direction.SOUTH)z=(int)Math.round(v.z*16);if(side==Direction.NORTH)z=(int)Math.round(v.z*16)-d;
  if(side==Direction.DOWN)y=(int)Math.round(v.y*16)-h;
  x=Math.max(0,Math.min(16-w,x));z=Math.max(0,Math.min(16-d,z));if(y<0||y+h>16)return false;
  for(var p:a.pieces)if(x<p.x()+p.w()&&x+w>p.x()&&y<p.y()+p.h()&&y+h>p.y()&&z<p.z()+p.d()&&z+d>p.z())return false;
  a.pieces.add(new Assembly.Piece(part,x,y,z,w,h,d));a.sync();return true;
 }
 @Override protected ActionResult onUse(BlockState s,World w,BlockPos pos,PlayerEntity player,BlockHitResult hit){
  if(!player.getMainHandStack().isEmpty()||!(w.getBlockEntity(pos) instanceof Assembly a))return ActionResult.PASS;
  if(!w.isClient){Vec3d v=hit.getPos().subtract(Vec3d.of(pos)).subtract(hit.getSide().getOffsetX()*.001,hit.getSide().getOffsetY()*.001,hit.getSide().getOffsetZ()*.001).multiply(16);
   for(var p:ListCopy.copy(a.pieces))if(v.x>=p.x()&&v.x<p.x()+p.w()&&v.y>=p.y()&&v.y<p.y()+p.h()&&v.z>=p.z()&&v.z<p.z()+p.d()){a.pieces.remove(p);if(!player.isCreative())player.getInventory().offerOrDrop(new ItemStack(p.state().getBlock()));if(a.pieces.isEmpty())w.removeBlock(pos,false);else a.sync();break;}
  }return ActionResult.SUCCESS;
 }
 private static class ListCopy{static <T> java.util.List<T> copy(java.util.List<T> l){return java.util.List.copyOf(l);}}
 @Override protected void onStateReplaced(BlockState s,World w,BlockPos pos,BlockState next,boolean moved){if(!s.isOf(next.getBlock())&&w.getBlockEntity(pos) instanceof Assembly a&&!w.isClient){for(var p:a.pieces)Block.dropStack(w,pos,new ItemStack(p.state().getBlock()));}super.onStateReplaced(s,w,pos,next,moved);}
}
