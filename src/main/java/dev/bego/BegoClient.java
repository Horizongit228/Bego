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
 private BuildEngine.Plan cachedPlan;
 private net.minecraft.client.world.ClientWorld cachedWorld;
 private long checkedTick=Long.MIN_VALUE;
 private boolean cachedValid;
 private java.util.List<net.minecraft.util.math.Box> previewBoxes=java.util.List.of();
 public void onInitializeClient(){
  net.fabricmc.fabric.api.client.rendering.v1.EntityRendererRegistry.register(Bego.VEHICLE,VehicleRenderer::new);
  ClientTickEvents.END_CLIENT_TICK.register(c->{
   if(c.player!=null&&c.player.getVehicle() instanceof VehicleEntity&&ClientPlayNetworking.canSend(VehicleNetwork.Input.ID)){
    int bits=0;if(c.options.forwardKey.isPressed())bits|=1;if(c.options.backKey.isPressed())bits|=2;if(c.options.leftKey.isPressed())bits|=4;if(c.options.rightKey.isPressed())bits|=8;if(c.options.jumpKey.isPressed())bits|=16;
    ClientPlayNetworking.send(new VehicleNetwork.Input(bits));
   }
  });
  BlockEntityRendererFactories.register(Bego.ASSEMBLY_TYPE,context->(a,t,m,v,light,overlay)->{
   int illumination=light;
   if(a.getWorld()!=null){
    int block=LightmapTextureManager.getBlockLightCoordinates(light),sky=LightmapTextureManager.getSkyLightCoordinates(light);
    for(Direction dir:Direction.values()){
     var pos=a.getPos().offset(dir);
     block=Math.max(block,a.getWorld().getLightLevel(net.minecraft.world.LightType.BLOCK,pos));
     sky=Math.max(sky,a.getWorld().getLightLevel(net.minecraft.world.LightType.SKY,pos));
    }
    illumination=LightmapTextureManager.pack(block,sky);
   }
   for(var p:a.renderPieces()){m.push();m.translate((p.x()-(8-p.w()/2.0))/16.0,p.y()/16.0,(p.z()-(8-p.d()/2.0))/16.0);PartRenderScale.apply(m,p.state(),p.w(),p.h(),p.d());MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(p.state(),m,v,illumination,overlay);m.pop();}
  });
  KeyBinding nudgeOut=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.bego.nudge_out",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_G,"category.bego"));
  KeyBinding nudgeIn=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.bego.nudge_in",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_H,"category.bego"));
  ClientTickEvents.END_CLIENT_TICK.register(client->{
   boolean out=nudgeOut.wasPressed(),in=nudgeIn.wasPressed();
   if(client.player!=null&&client.currentScreen==null&&!client.player.hasVehicle()&&(out||in)&&ClientPlayNetworking.canSend(PixelKeys.Nudge.ID))ClientPlayNetworking.send(new PixelKeys.Nudge(in&&!out));
  });
  KeyBinding rotate=KeyBindingHelper.registerKeyBinding(new KeyBinding("key.bego.rotate",InputUtil.Type.KEYSYM,GLFW.GLFW_KEY_R,"category.bego"));
  ClientTickEvents.END_CLIENT_TICK.register(client->{if(client.player==null){turns=0;cachedWorld=null;cachedPlan=null;previewBoxes=java.util.List.of();return;}while(rotate.wasPressed())if(client.player.getMainHandStack().getItem() instanceof BlockItem bi&&bi.getBlock() instanceof CatalogBlock&&ClientPlayNetworking.canSend(RotationControl.Rotate.ID)){turns=(turns+1)%4;ClientPlayNetworking.send(new RotationControl.Rotate());}});
  WorldRenderEvents.AFTER_ENTITIES.register(ctx->{
   MinecraftClient c=MinecraftClient.getInstance();
   if(c.world==null||c.player==null||!(c.player.getMainHandStack().getItem() instanceof PrecisionTool)||!(c.crosshairTarget instanceof BlockHitResult hit)||hit.getType()!=HitResult.Type.BLOCK||ctx.consumers()==null||ctx.matrixStack()==null)return;
   var move=BuildEngine.movePlan(c.world,hit,c.player.isSneaking());if(move==null)return;
   boolean ok=BuildEngine.validMove(c.world,c.player,move);var plan=move.destination();
   Vec3d cam=ctx.camera().getPos();var m=ctx.matrixStack();m.push();m.translate(-cam.x,-cam.y,-cam.z);
   var lines=ctx.consumers().getBuffer(RenderLayer.getLines());
   for(BlockPos pos:plan.cells())BuildEngine.clipped(plan.local(pos,move.id())).forEachBox((a,b,d,e,f,g)->WorldRenderer.drawBox(m,lines,a+pos.getX(),b+pos.getY(),d+pos.getZ(),e+pos.getX(),f+pos.getY(),g+pos.getZ(),ok?.2f:1f,ok?1f:.15f,.2f,.95f));
   m.pop();
  });
  WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((ctx,hit)->{
   if(hit instanceof BlockHitResult b&&b.getType()==HitResult.Type.BLOCK){
    var state=ctx.world().getBlockState(b.getBlockPos());
    if(state.getBlock() instanceof AssemblyBlock||state.getBlock() instanceof ConstructionBlock)return false;
   }
   return true;
  });
  WorldRenderEvents.AFTER_ENTITIES.register(ctx->{
   MinecraftClient c=MinecraftClient.getInstance();
   if(c.world==null||c.player==null||!(c.crosshairTarget instanceof BlockHitResult hit)||hit.getType()!=HitResult.Type.BLOCK||ctx.consumers()==null||ctx.matrixStack()==null)return;
   BlockPos pos=hit.getBlockPos();var state=c.world.getBlockState(pos);
   net.minecraft.util.shape.VoxelShape shape;
   if(state.getBlock() instanceof AssemblyBlock){
    var p=BuildEngine.target(c.world,hit);if(p==null)return;shape=BuildEngine.shape(p);
   }else if(state.getBlock() instanceof ConstructionBlock)shape=ConstructionBlock.selectedShape(state,pos,hit);
   else return;
   Vec3d cam=ctx.camera().getPos();var m=ctx.matrixStack();m.push();m.translate(pos.getX()-cam.x,pos.getY()-cam.y,pos.getZ()-cam.z);
   var lines=ctx.consumers().getBuffer(RenderLayer.getLines());
   shape.forEachBox((a,b,d,e,f,g)->WorldRenderer.drawBox(m,lines,a,b,d,e,f,g,1f,.75f,.15f,.95f));
   m.pop();
  });
  WorldRenderEvents.AFTER_ENTITIES.register(ctx->{
   MinecraftClient c=MinecraftClient.getInstance();if(c.player==null||c.world==null||!(c.crosshairTarget instanceof BlockHitResult hit)||hit.getType()!=HitResult.Type.BLOCK||!(c.player.getMainHandStack().getItem() instanceof BlockItem bi)||!(bi.getBlock() instanceof CatalogBlock cb)||ctx.consumers()==null||ctx.matrixStack()==null)return;
   var plan=BuildEngine.plan(c.world,hit,BuildEngine.oriented(cb,c.player,turns),!c.player.isSneaking());if(plan==null){cachedPlan=null;previewBoxes=java.util.List.of();return;}if(cachedWorld!=c.world||!plan.equals(cachedPlan)){
    cachedWorld=c.world;cachedPlan=plan;checkedTick=Long.MIN_VALUE;
    java.util.List<net.minecraft.util.math.Box> boxes=new java.util.ArrayList<>();
    for(BlockPos pos:plan.cells())BuildEngine.clipped(plan.local(pos,new java.util.UUID(0,0))).forEachBox((a,b,d,e,f,g)->boxes.add(new net.minecraft.util.math.Box(a+pos.getX(),b+pos.getY(),d+pos.getZ(),e+pos.getX(),f+pos.getY(),g+pos.getZ())));
    previewBoxes=java.util.List.copyOf(boxes);
   }
   if(checkedTick!=c.world.getTime()){cachedValid=BuildEngine.valid(c.world,c.player,plan);checkedTick=c.world.getTime();}
   boolean ok=cachedValid;Vec3d cam=ctx.camera().getPos();var m=ctx.matrixStack();m.push();m.translate(-cam.x,-cam.y,-cam.z);
   var lines=ctx.consumers().getBuffer(RenderLayer.getLines());
   for(var b:previewBoxes)WorldRenderer.drawBox(m,lines,b.minX,b.minY,b.minZ,b.maxX,b.maxY,b.maxZ,ok?.2f:1f,ok?1f:.15f,.2f,.9f);
   m.pop();
  });
 }
}
