package dev.bego;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.*;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
public final class PartRemoval {
 public static ActionResult attack(PlayerEntity player,World world,Hand hand,BlockPos pos,Direction direction){
  BlockState state=world.getBlockState(pos);
  if(!(state.getBlock() instanceof AssemblyBlock)&&!(state.getBlock() instanceof ConstructionBlock))return ActionResult.PASS;
  if(player.isSpectator()||!player.getAbilities().allowModifyWorld)return ActionResult.FAIL;
  // SUCCESS on the client sends the vanilla attack packet but stops whole-block mining.
  if(world.isClient)return ActionResult.SUCCESS;
  if(!world.canPlayerModifyAt(player,pos))return ActionResult.FAIL;
  // Resolve the clicked micro-part from the server player's own ray, never a client-provided UUID.
  HitResult ray=player.raycast(player.getBlockInteractionRange(),1.0f,false);
  if(ray instanceof BlockHitResult hit&&hit.getType()==HitResult.Type.BLOCK&&hit.getBlockPos().equals(pos)){
   if(state.getBlock() instanceof AssemblyBlock)AssemblyBlock.removeAt(world,pos,player,hit);
   else if(state.getBlock() instanceof ConstructionBlock old)old.removeAt(state,world,pos,player,hit);
  }
  // Cancel vanilla mining on the server even when the ray no longer matches.
  return ActionResult.FAIL;
 }
}
