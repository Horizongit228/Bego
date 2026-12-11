package dev.bego;
import net.minecraft.item.*;
import net.minecraft.util.*;
public class VehicleTool extends Item{
 public VehicleTool(Settings s){super(s);}
 static void init(){}
 @Override public ActionResult useOnBlock(ItemUsageContext ctx){
  var p=ctx.getPlayer();if(p==null)return ActionResult.FAIL;
  return VehicleWorkshop.activate(p,ctx.getWorld(),new net.minecraft.util.hit.BlockHitResult(ctx.getHitPos(),ctx.getSide(),ctx.getBlockPos(),false),p.isSneaking());
 }
}
