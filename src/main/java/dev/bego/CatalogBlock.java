package dev.bego;
import net.minecraft.block.*;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.*;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.BlockMirror;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.*;
import net.minecraft.world.BlockView;
public class CatalogBlock extends Block {
 public static final DirectionProperty FACING=Properties.HORIZONTAL_FACING;
 private int width,depth,height;
 private final boolean smoothTile;
 public boolean isSmoothTile(){return smoothTile;}
 public int[] dimensions(BlockState s){boolean swap=s.get(FACING).getAxis()==Direction.Axis.X;return new int[]{swap?depth:width,height,swap?width:depth};}
 private record GeometryKey(int w,int d,int h,String type){}
 private record Geometry(VoxelShape[] shapes,VoxelShape[] bodies){}
 private static final java.util.Map<GeometryKey,Geometry> GEOMETRY=new java.util.HashMap<>();
 private final VoxelShape[] shapes;
 private final VoxelShape[] bodies;
 private int index(BlockState s){return switch(s.get(FACING)){case EAST->1;case SOUTH->2;case WEST->3;default->0;};}
 public VoxelShape body(BlockState s){return bodies[index(s)];}
 public CatalogBlock(Settings settings,int w,int d,int h,String type){
  super(settings);setDefaultState(getStateManager().getDefaultState().with(FACING,Direction.NORTH));
  smoothTile=type.equals("tile");
  width=2*w;depth=2*d;height=(type.equals("step")||type.equals("slope"))?3:h;
  Geometry geometry=GEOMETRY.computeIfAbsent(new GeometryKey(w,d,h,type),k->buildGeometry(k.w(),k.d(),k.h(),k.type()));
  shapes=geometry.shapes();bodies=geometry.bodies();
 }
 private static Geometry buildGeometry(int w,int d,int h,String type){
  VoxelShape[] shapes=new VoxelShape[4],bodies=new VoxelShape[4];
  int x=8-w,z=8-d;
  VoxelShape base=Block.createCuboidShape(x,0,z,x+2*w,h,z+2*d);
  if(type.equals("step")||type.equals("slope")) for(int j=0;j<d;j++){
   double top=type.equals("step")?(j>=d/2?3:1):1+2.0*j/(d-1);
   base=VoxelShapes.union(base,Block.createCuboidShape(x,0,z+2*j,x+2*w,top,z+2*j+2));
  }
  bodies[0]=base;
  if(type.equals("brick")||type.equals("plate")) for(int i=0;i<w;i++) for(int j=0;j<d;j++)
   base=VoxelShapes.union(base,Block.createCuboidShape(x+2*i+.3,h,z+2*j+.3,x+2*i+1.7,h+.8,z+2*j+1.7));
  shapes[0]=base;
  for(int i=1;i<4;i++){ VoxelShape prev=shapes[i-1]; VoxelShape[] next={VoxelShapes.empty()};
   prev.forEachBox((a,b,c,e,f,g)->next[0]=VoxelShapes.union(next[0],VoxelShapes.cuboid(1-g,b,a,1-c,f,e))); shapes[i]=next[0]; VoxelShape[] body={VoxelShapes.empty()}; bodies[i-1].forEachBox((a,b,c,e,f,g)->body[0]=VoxelShapes.union(body[0],VoxelShapes.cuboid(1-g,b,a,1-c,f,e)));bodies[i]=body[0]; }
  return new Geometry(shapes,bodies);
 }
 @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder){builder.add(FACING);}
 @Override public BlockState getPlacementState(ItemPlacementContext ctx){return getDefaultState().with(FACING,ctx.getHorizontalPlayerFacing());}
 @Override protected BlockState rotate(BlockState state,BlockRotation rotation){return state.with(FACING,rotation.rotate(state.get(FACING)));}
 @Override protected BlockState mirror(BlockState state,BlockMirror mirror){return rotate(state,mirror.getRotation(state.get(FACING)));}
 @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){
  int i=switch(state.get(FACING)){case EAST->1;case SOUTH->2;case WEST->3;default->0;};return shapes[i];
 }
}
