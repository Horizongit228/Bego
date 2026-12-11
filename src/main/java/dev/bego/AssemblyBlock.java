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
  VoxelShape shape=VoxelShapes.empty();if(w.getBlockEntity(pos) instanceof Assembly a)for(var p:a.pieces)shape=VoxelShapes.union(shape,BuildEngine.clipped(p));return shape;
 }
 @Override protected ActionResult onUse(BlockState s,World w,BlockPos pos,PlayerEntity player,BlockHitResult hit){
  if(!player.getMainHandStack().isEmpty()||!(w.getBlockEntity(pos) instanceof Assembly a))return ActionResult.PASS;
  if(!w.isClient){Vec3d v=hit.getPos().subtract(Vec3d.of(pos)).subtract(hit.getSide().getOffsetX()*.0001,hit.getSide().getOffsetY()*.0001,hit.getSide().getOffsetZ()*.0001);
   for(var p:java.util.List.copyOf(a.pieces)){
    if(BuildEngine.clipped(p).getBoundingBoxes().stream().anyMatch(b->b.contains(v))){
     BuildEngine.remove(w,pos,p);if(!player.isCreative())player.getInventory().offerOrDrop(new ItemStack(p.state().getBlock()));if(a.pieces.isEmpty())w.removeBlock(pos,false);else a.sync();break;
    }
   }
  }return ActionResult.SUCCESS;
 }
 @Override protected void onStateReplaced(BlockState s,World w,BlockPos pos,BlockState next,boolean moved){
  if(!s.isOf(next.getBlock())&&w.getBlockEntity(pos) instanceof Assembly a&&!w.isClient){
   for(var p:java.util.List.copyOf(a.pieces)){BuildEngine.remove(w,pos,p);Block.dropStack(w,pos,new ItemStack(p.state().getBlock()));}
  }super.onStateReplaced(s,w,pos,next,moved);
 }
}
