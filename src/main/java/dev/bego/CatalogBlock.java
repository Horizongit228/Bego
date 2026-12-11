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
 public int[] dimensions(BlockState s){boolean swap=s.get(FACING).getAxis()==Direction.Axis.X;return new int[]{swap?depth:width,height,swap?width:depth};}
 private final VoxelShape[] shapes=new VoxelShape[4];
 public CatalogBlock(Settings settings,int w,int d,int h,String type){
  super(settings);setDefaultState(getStateManager().getDefaultState().with(FACING,Direction.NORTH));
  width=2*w;depth=2*d;height=(type.equals("step")||type.equals("slope"))?3:h;
  int x=8-w,z=8-d;
  VoxelShape base=Block.createCuboidShape(x,0,z,x+2*w,h,z+2*d);
  if(type.equals("step")||type.equals("slope")) for(int j=0;j<d;j++){
   double top=type.equals("step")?(j>=d/2?3:1):1+2.0*j/(d-1);
   base=VoxelShapes.union(base,Block.createCuboidShape(x,0,z+2*j,x+2*w,top,z+2*j+2));
  }
  if(type.equals("brick")||type.equals("plate")) for(int i=0;i<w;i++) for(int j=0;j<d;j++)
   base=VoxelShapes.union(base,Block.createCuboidShape(x+2*i+.3,h,z+2*j+.3,x+2*i+1.7,h+.8,z+2*j+1.7));
  shapes[0]=base;
  for(int i=1;i<4;i++){ VoxelShape prev=shapes[i-1]; VoxelShape[] next={VoxelShapes.empty()};
   prev.forEachBox((a,b,c,e,f,g)->next[0]=VoxelShapes.union(next[0],VoxelShapes.cuboid(1-g,b,a,1-c,f,e))); shapes[i]=next[0]; }
 }
 @Override protected net.minecraft.util.ItemActionResult onUseWithItem(net.minecraft.item.ItemStack stack,BlockState state,net.minecraft.world.World world,BlockPos pos,net.minecraft.entity.player.PlayerEntity player,net.minecraft.util.Hand hand,net.minecraft.util.hit.BlockHitResult hit){
  if(!(stack.getItem() instanceof net.minecraft.item.BlockItem bi)||!(bi.getBlock() instanceof CatalogBlock other))return net.minecraft.util.ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  if(!world.isClient){
   int[] d=dimensions(state);world.setBlockState(pos,Bego.ASSEMBLY.getDefaultState(),Block.NOTIFY_ALL);
   if(world.getBlockEntity(pos) instanceof Assembly a){a.pieces.add(new Assembly.Piece(state,8-d[0]/2,0,8-d[2]/2,d[0],d[1],d[2]));
    BlockState part=other.getDefaultState().with(FACING,player.getHorizontalFacing());
    if(AssemblyBlock.add(a,part,hit,player)||AssemblyBlock.addNeighbor(world,pos,part,hit,player)){if(!player.isCreative())stack.decrement(1);a.sync();}else{a.pieces.clear();world.setBlockState(pos,state,Block.NOTIFY_ALL);player.sendMessage(net.minecraft.text.Text.translatable("message.bego.blocked"),true);}}
  }return net.minecraft.util.ItemActionResult.SUCCESS;
 }
 @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder){builder.add(FACING);}
 @Override public BlockState getPlacementState(ItemPlacementContext ctx){return getDefaultState().with(FACING,ctx.getHorizontalPlayerFacing());}
 @Override protected BlockState rotate(BlockState state,BlockRotation rotation){return state.with(FACING,rotation.rotate(state.get(FACING)));}
 @Override protected BlockState mirror(BlockState state,BlockMirror mirror){return rotate(state,mirror.getRotation(state.get(FACING)));}
 @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context){
  int i=switch(state.get(FACING)){case EAST->1;case SOUTH->2;case WEST->3;default->0;};return shapes[i];
 }
}
