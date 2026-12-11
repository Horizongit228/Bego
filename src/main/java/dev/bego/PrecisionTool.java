package dev.bego;
import net.minecraft.item.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.world.World;
public final class PrecisionTool extends Item {
 public PrecisionTool(Settings settings){super(settings);}
 public static ActionResult use(PlayerEntity player,World world,Hand hand,BlockHitResult hit){
  if(!(player.getStackInHand(hand).getItem() instanceof PrecisionTool))return ActionResult.PASS;
  if(player.isSpectator()||!player.getAbilities().allowModifyWorld)return ActionResult.FAIL;
  if(!world.isClient){
   var move=BuildEngine.movePlan(world,hit,player.isSneaking());
   boolean ok=BuildEngine.relocate(world,player,move);
   player.sendMessage(Text.translatable(ok?"message.bego.moved_pixel":"message.bego.move_blocked"),true);
  }
  return ActionResult.SUCCESS;
 }
}
