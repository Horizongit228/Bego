package dev.bego;
import java.util.*;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.nbt.*;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;
public class VehicleRenderer extends EntityRenderer<VehicleEntity>{
 private record RenderPiece(BlockState state,double x,double y,double z){}
 private final Map<NbtCompound,List<RenderPiece>> cache=new WeakHashMap<>();
 public VehicleRenderer(EntityRendererFactory.Context context){super(context);shadowRadius=.5f;}
 private List<RenderPiece> decode(NbtCompound design){
  List<RenderPiece> out=new ArrayList<>();NbtList list=design.getList("parts",10);
  for(int i=0;i<list.size();i++){NbtCompound n=list.getCompound(i);out.add(new RenderPiece(NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(),n.getCompound("state")),n.getDouble("x"),n.getDouble("y"),n.getDouble("z")));}return List.copyOf(out);
 }
 @Override public void render(VehicleEntity e,float yaw,float tickDelta,MatrixStack m,VertexConsumerProvider v,int light){
  m.push();m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-yaw));
  for(var p:cache.computeIfAbsent(e.design(),this::decode)){m.push();m.translate(p.x(),p.y(),p.z());MinecraftClient.getInstance().getBlockRenderManager().renderBlockAsEntity(p.state(),m,v,light,net.minecraft.client.render.OverlayTexture.DEFAULT_UV);m.pop();}
  m.pop();super.render(e,yaw,tickDelta,m,v,light);
 }
 @Override public Identifier getTexture(VehicleEntity e){return Identifier.ofVanilla("textures/atlas/blocks.png");}
}
