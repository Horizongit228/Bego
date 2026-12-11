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
  if(!w.isClient){if(add(a,part,hit,player)||addNeighbor(w,pos,part,hit,player)){if(!player.isCreative())stack.decrement(1);}else player.sendMessage(net.minecraft.text.Text.translatable("message.bego.blocked"),true);}
  return ItemActionResult.SUCCESS;
 }
 static boolean add(Assembly a,BlockState part,BlockHitResult hit,PlayerEntity player){
  CatalogBlock cb=(CatalogBlock)part.getBlock();int[] dims=cb.dimensions(part);int w=dims[0],h=dims[1],d=dims[2];Vec3d v=hit.getPos().subtract(Vec3d.of(a.getPos()));Direction side=hit.getSide();
  int x=(int)Math.round(v.x*8-w/4.0)*2,z=(int)Math.round(v.z*8-d/4.0)*2,y=(int)Math.round(v.y*16);
  x=Math.floorDiv(x,2)*2;z=Math.floorDiv(z,2)*2;
  if(side==Direction.EAST)x=(int)Math.round(v.x*16);if(side==Direction.WEST)x=(int)Math.round(v.x*16)-w;
  if(side==Direction.SOUTH)z=(int)Math.round(v.z*16);if(side==Direction.NORTH)z=(int)Math.round(v.z*16)-d;
  if(side==Direction.DOWN)y=(int)Math.round(v.y*16)-h;
  if(x<0||z<0||x+w>16||z+d>16||y<0||y+h>16)return false;
  for(var p:a.pieces)if(x<p.x()+p.w()&&x+w>p.x()&&y<p.y()+p.h()&&y+h>p.y()&&z<p.z()+p.d()&&z+d>p.z())return false;
  a.pieces.add(new Assembly.Piece(part,x,y,z,w,h,d));a.sync();return true;
 }
 static boolean addNeighbor(World world,BlockPos origin,BlockState part,BlockHitResult hit,PlayerEntity player){
  Direction side=hit.getSide();BlockPos target=origin.offset(side);
  if(!world.isInBuildLimit(target)||!world.getWorldBorder().contains(target)||!world.canPlayerModifyAt(player,target))return false;
  BlockState old=world.getBlockState(target);
  if(!old.isAir()&&!old.isOf(Bego.ASSEMBLY))return false;
  int[] dims=((CatalogBlock)part.getBlock()).dimensions(part);int w=dims[0],h=dims[1],d=dims[2];
  Vec3d v=hit.getPos().subtract(Vec3d.of(origin));
  double edge=switch(side){case EAST->v.x;case WEST->1-v.x;case UP->v.y;case DOWN->1-v.y;case SOUTH->v.z;case NORTH->1-v.z;};
  // Allow continuation when a piece would overflow the current cell.
  double reach=switch(side.getAxis()){case X->w/16.0;case Y->h/16.0;case Z->d/16.0;};
  if(edge+reach<0.999)return false;
  int x=Math.max(0,Math.min(16-w,(int)Math.round(v.x*8-w/4.0)*2));
  int z=Math.max(0,Math.min(16-d,(int)Math.round(v.z*8-d/4.0)*2));
  int y=Math.max(0,Math.min(16-h,(int)Math.round(v.y*16)));
  switch(side){case EAST->x=0;case WEST->x=16-w;case SOUTH->z=0;case NORTH->z=16-d;case UP->y=0;case DOWN->y=16-h;}
  if(world.getBlockEntity(target) instanceof Assembly existing){
   for(var p:existing.pieces)if(x<p.x()+p.w()&&x+w>p.x()&&y<p.y()+p.h()&&y+h>p.y()&&z<p.z()+p.d()&&z+d>p.z())return false;
  }else if(!world.setBlockState(target,Bego.ASSEMBLY.getDefaultState(),Block.NOTIFY_ALL))return false;
  if(world.getBlockEntity(target) instanceof Assembly next){next.pieces.add(new Assembly.Piece(part,x,y,z,w,h,d));next.sync();return true;}return false;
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
