package dev.bego;
import java.util.*;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import net.minecraft.client.render.model.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.random.Random;
public final class FastPartRenderer{
 // Cache only deterministic vanilla baked models. Custom resource-pack renderers keep their normal path.
 private record Entry(BakedModel model,List<BakedQuad> quads,boolean fast){}
 private static final Map<BlockState,Entry> CACHE=new LinkedHashMap<>(256,.75f,true){
  @Override protected boolean removeEldestEntry(Map.Entry<BlockState,Entry> e){return size()>1024;}
 };
 private static final Direction[] DIRECTIONS=Direction.values();
 private static Entry decode(BlockState state,BakedModel model){
  if(!(model instanceof BasicBakedModel))return new Entry(model,List.of(),false);
  List<BakedQuad> quads=new ArrayList<>();Random random=Random.create(42);
  for(Direction dir:DIRECTIONS){random.setSeed(42);quads.addAll(model.getQuads(state,dir,random));}
  random.setSeed(42);quads.addAll(model.getQuads(state,null,random));
  if(quads.stream().anyMatch(BakedQuad::hasColor))return new Entry(model,List.of(),false);
  return new Entry(model,List.copyOf(quads),true);
 }
 public static void clear(){CACHE.clear();}
 public static void render(BlockState state,MatrixStack matrices,VertexConsumerProvider vertices,int light,int overlay){
  var manager=MinecraftClient.getInstance().getBlockRenderManager();var model=manager.getModel(state);var entry=CACHE.get(state);
  if(entry==null||entry.model()!=model){entry=decode(state,model);CACHE.put(state,entry);}
  if(!entry.fast()){manager.renderBlockAsEntity(state,matrices,vertices,light,overlay);return;}
  var consumer=vertices.getBuffer(RenderLayers.getEntityBlockLayer(state,false));var matrix=matrices.peek();
  for(var quad:entry.quads())consumer.quad(matrix,quad,1f,1f,1f,1f,light,overlay);
 }
}
