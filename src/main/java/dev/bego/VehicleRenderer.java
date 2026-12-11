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
 private record RenderPiece(BlockState state,double x,double y,double z,boolean wheel,boolean engine,boolean axle,boolean spinning,boolean axisX,double radius,double height,int w,int h,int d){}
 private record Cached(NbtCompound design,List<RenderPiece> pieces){}
 private final Map<VehicleEntity,Cached> cache=new WeakHashMap<>();
 private List<RenderPiece> pieces(VehicleEntity entity){var c=cache.get(entity);var n=entity.design();if(c==null||c.design()!=n){c=new Cached(n,decode(n));cache.put(entity,c);}return c.pieces();}
 public VehicleRenderer(EntityRendererFactory.Context context){super(context);shadowRadius=.5f;}
 private static boolean spinning(BlockState s){String k=VehicleParts.kind(s);return k.startsWith("gear_")||k.startsWith("fan_")||k.startsWith("propeller_");}
 private List<RenderPiece> decode(NbtCompound design){
  List<RenderPiece> out=new ArrayList<>();NbtList list=design.getList("parts",10);
  for(int i=0;i<list.size();i++){NbtCompound n=list.getCompound(i);BlockState state=NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(),n.getCompound("state"));if(!(state.getBlock() instanceof CatalogBlock cb))continue;int[] d=cb.dimensions(state);boolean axisX=state.get(CatalogBlock.FACING).getAxis()==net.minecraft.util.math.Direction.Axis.Z;out.add(new RenderPiece(state,n.getDouble("x"),n.getDouble("y"),n.getDouble("z"),VehicleParts.wheel(state),VehicleParts.engine(state),cb.isAxle(),spinning(state),axisX,d[1]/32.0,d[1]/16.0,n.contains("w")?n.getInt("w"):d[0],n.contains("h")?n.getInt("h"):d[1],n.contains("d")?n.getInt("d"):d[2]));}return List.copyOf(out);
 }
 @Override public void render(VehicleEntity e,float yaw,float tickDelta,MatrixStack m,VertexConsumerProvider v,int light){
  m.push();m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-e.bodyYaw(yaw)));
  float travel=e.travel(tickDelta),steer=e.steer(tickDelta),rpm=e.rpm(tickDelta);int front=e.frontQuarter();
  for(var p:pieces(e)){m.push();m.translate(p.x(),p.y(),p.z());
   if(p.wheel()){
    m.translate(.5,p.radius(),.5);
    // Front wheels steer; roll by actual traveled distance divided by radius.
    double forward=switch(front){case 1->-(p.x()+.5);case 2->-(p.z()+.5);case 3->p.x()+.5;default->p.z()+.5;};
    if(forward>0)m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(-steer));
    float roll=(float)Math.toDegrees(travel/Math.max(.05,p.radius()));
    m.multiply((p.axisX()?RotationAxis.POSITIVE_X:RotationAxis.POSITIVE_Z).rotationDegrees((front>=2?-1:1)*roll));
    m.translate(-.5,-p.radius(),-.5);
   }else if(p.axle()){
    m.translate(.5,p.height()/2,.5);
    m.multiply((p.axisX()?RotationAxis.POSITIVE_Z:RotationAxis.POSITIVE_X).rotationDegrees((front>=2?-1:1)*travel*230f));
    m.translate(-.5,-p.height()/2,-.5);
   }else if(p.spinning()){
    m.translate(.5,p.height()/2,.5);m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(travel*360f));m.translate(-.5,-p.height()/2,-.5);
   }else if(p.engine()){
    m.translate(0,Math.sin((e.age+tickDelta)*1.5)*.0035*rpm,0);
   }
   if(p.axle())PartRenderScale.apply(m,p.state(),p.w(),p.h(),p.d());
   FastPartRenderer.render(p.state(),m,v,light,net.minecraft.client.render.OverlayTexture.DEFAULT_UV);m.pop();}
  m.pop();super.render(e,yaw,tickDelta,m,v,light);
 }
 @Override public Identifier getTexture(VehicleEntity e){return Identifier.ofVanilla("textures/atlas/blocks.png");}
}
