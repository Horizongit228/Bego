package dev.bego;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
public final class PartRenderScale{
 public static void apply(MatrixStack m,BlockState state,int w,int h,int d){
  if(!VehicleParts.kind(state).equals("axle")||!(state.getBlock() instanceof CatalogBlock cb))return;
  int[] base=cb.dimensions(state);m.translate(.5,0,.5);m.scale(w/(float)base[0],h/(float)base[1],d/(float)base[2]);m.translate(-.5,0,-.5);
 }
}
