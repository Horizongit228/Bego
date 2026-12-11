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
  return w.getBlockEntity(pos) instanceof Assembly a?a.outline():VoxelShapes.empty();
 }
 public static boolean removeAt(World w,BlockPos pos,PlayerEntity player,BlockHitResult hit){
  if(!(w.getBlockEntity(pos) instanceof Assembly a))return false;
  var piece=BuildEngine.target(w,hit);
  if(piece==null||!BuildEngine.canRemove(w,player,pos,piece))return false;
  BuildEngine.remove(w,pos,piece);
  if(!player.isCreative())player.getInventory().offerOrDrop(new ItemStack(piece.state().getBlock()));
  if(a.pieces.isEmpty())w.removeBlock(pos,false);
  return true;
 }
 @Override protected ActionResult onUse(BlockState s,World w,BlockPos pos,PlayerEntity player,BlockHitResult hit){
  if(!player.getMainHandStack().isEmpty())return ActionResult.PASS;
  if(!w.isClient&&player.getAbilities().allowModifyWorld&&!player.isSpectator())removeAt(w,pos,player,hit);
  return ActionResult.SUCCESS;
 }
 @Override protected void onStateReplaced(BlockState s,World w,BlockPos pos,BlockState next,boolean moved){
  if(!s.isOf(next.getBlock())&&w.getBlockEntity(pos) instanceof Assembly a&&!w.isClient){
   for(var p:java.util.List.copyOf(a.pieces)){BuildEngine.remove(w,pos,p);Block.dropStack(w,pos,new ItemStack(p.state().getBlock()));}
  }super.onStateReplaced(s,w,pos,next,moved);
 }
}
