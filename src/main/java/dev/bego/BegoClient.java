package dev.bego;
import net.fabricmc.api.ClientModInitializer;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.MinecraftClient;
public class BegoClient implements ClientModInitializer {
 public void onInitializeClient(){
  BlockEntityRendererFactories.register(Bego.ASSEMBLY_TYPE,context->(a,t,m,v,light,overlay)->{
   for(var p:a.pieces){m.push();m.translate((p.x()-(8-p.w()/2.0))/16.0,p.y()/16.0,(p.z()-(8-p.d()/2.0))/16.0);MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(p.state(),m,v,light,overlay);m.pop();}
  });
 }
}
