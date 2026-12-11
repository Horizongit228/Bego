package dev.bego;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.render.*;
import net.minecraft.client.render.block.entity.BlockEntityRendererFactories;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.BlockItem;
import net.minecraft.util.hit.*;
import net.minecraft.util.math.*;
import org.lwjgl.glfw.GLFW;
public class BegoClient implements ClientModInitializer {
 private int turns=0;
 public void onInitializeClient(){
  BlockEntityRendererFactories.register(Bego.ASSEMBLY_TYPE,context->(a,t,m,v,light,overlay)->{
   for(var p:a.pieces)if(p.owner()){m.push();m.translate((p.x()-(8-p.w()/2.0))/16.0,p.y()/16.0,(p.z()-(8-p.d()/2.0))/16.0);MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(p.state(),m,v,light,overlay);m.pop();}
  });
  KeyBinding rotate=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.bego.rotate",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_R,"category.bego"));
  ClientTickEvents.END_CLIENT_TICK.register(client->{if(client.player==null){turns=0;return;}while(rotate.wasPressed())if(client.player.getMainHandStack().getItem() instanceof BlockItem bi&&bi.getBlock() instanceof CatalogBlock&&ClientPlayNetworking.canSend(RotationControl.Rotate.ID)){turns=(turns+1)%4;ClientPlayNetworking.send(new RotationControl.Rotate());}});
  WorldRenderEvents.AFTER_ENTITIES.register(ctx->{
   MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||!(c.crosshairTarget instanceof BlockHitResult hit)||hit.getType()!=HitResult.Type.BLOCK||!(c.player.getMainHandStack().getItem() instanceof BlockItem bi)||!(bi.getBlock() instanceof CatalogBlock cb)||ctx.consumers()==null||ctx.matrixStack()==null)return;
   var plan=BuildEngine.plan(c.world,hit,BuildEngine.oriented(cb,c.player,turns));boolean ok=BuildEngine.valid(c.world,c.player,plan);Vec3d cam=ctx.camera().getPos();var m=ctx.matrixStack();m.push();m.translate(-cam.x,-cam.y,-cam.z);
   var lines=ctx.consumers().getBuffer(RenderLayer.getLines());
   for(BlockPos pos:plan.cells())BuildEngine.clipped(plan.local(pos,new java.util.UUID(0,0))).forEachBox((a,b,d,e,f,g)->WorldRenderer.drawBox(m,lines,a+pos.getX(),b+pos.getY(),d+pos.getZ(),e+pos.getX(),f+pos.getY(),g+pos.getZ(),ok?.2f:1f,ok?1f:.15f,.2f,.9f));
   m.pop();
  });
 }
}
