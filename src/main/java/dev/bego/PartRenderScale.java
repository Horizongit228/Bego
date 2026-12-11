package dev.bego;
import net.minecraft.block.BlockState;
import net.minecraft.client.util.math.MatrixStack;
public final class PartRenderScale{
 public static void apply(MatrixStack m,BlockState state,int w,int h,int d){
  if(!(state.getBlock() instanceof CatalogBlock cb)||!cb.isAxle())return;
  int bw=cb.width(state),bh=cb.height(),bd=cb.depth(state);if(w==bw&&h==bh&&d==bd)return;m.translate(.5,0,.5);m.scale(w/(float)bw,h/(float)bh,d/(float)bd);m.translate(-.5,0,-.5);
 }
}
