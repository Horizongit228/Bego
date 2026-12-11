package dev.bego;
import net.minecraft.block.*;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.BooleanProperty;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.util.shape.*;
import net.minecraft.world.*;
public class ConstructionBlock extends Block {
 private static final BooleanProperty[] SLOTS = new BooleanProperty[8];
 static { for(int i=0;i<8;i++) SLOTS[i]=BooleanProperty.of("slot"+i); }
 public ConstructionBlock(Settings settings) {
  super(settings);
  BlockState s=getStateManager().getDefaultState();
  for(var p:SLOTS) s=s.with(p,false);
  setDefaultState(s.with(SLOTS[0],true));
 }
 @Override protected void appendProperties(StateManager.Builder<Block,BlockState> builder) { builder.add(SLOTS); }
 private static int slot(Vec3d hit, BlockPos pos) {
  int x=MathHelper.clamp((int)((hit.x-pos.getX())*2),0,1);
  int z=MathHelper.clamp((int)((hit.z-pos.getZ())*4),0,3);
  return x+z*2;
 }
 @Override public BlockState getPlacementState(ItemPlacementContext ctx) {
  BlockState s=getDefaultState().with(SLOTS[0],false);
  return s.with(SLOTS[slot(ctx.getHitPos(),ctx.getBlockPos())],true);
 }
 @Override protected VoxelShape getOutlineShape(BlockState state,BlockView world,BlockPos pos,ShapeContext context) {
  VoxelShape shape=VoxelShapes.empty();
  for(int i=0;i<8;i++) if(state.get(SLOTS[i])) {
   int x=(i%2)*8,z=(i/2)*4;
   shape=VoxelShapes.union(shape,Block.createCuboidShape(x,0,z,x+8,3,z+4));
   for(int a=0;a<4;a++) for(int b=0;b<2;b++) shape=VoxelShapes.union(shape,Block.createCuboidShape(x+a*2+.35,3,z+b*2+.35,x+a*2+1.65,4,z+b*2+1.65));
  }
  return shape;
 }
 @Override protected ItemActionResult onUseWithItem(ItemStack stack,BlockState state,World world,BlockPos pos,PlayerEntity player,Hand hand,BlockHitResult hit) {
  if(!stack.isOf(asItem())) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  int i=slot(hit.getPos().add(hit.getSide().getOffsetX()*0.001,0,hit.getSide().getOffsetZ()*0.001),pos);
  if(state.get(SLOTS[i])) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  if(hit.getSide().getAxis().isVertical()) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  double lx=hit.getPos().x-pos.getX()+hit.getSide().getOffsetX()*0.001;
  double lz=hit.getPos().z-pos.getZ()+hit.getSide().getOffsetZ()*0.001;
  if(lx<0||lx>=1||lz<0||lz>=1) return ItemActionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
  if(!world.isClient) {
   world.setBlockState(pos,state.with(SLOTS[i],true),Block.NOTIFY_ALL);
   if(!player.isCreative()) stack.decrement(1);
  }
  return ItemActionResult.SUCCESS;
 }
 public static int selectedSlot(BlockHitResult hit,BlockPos pos){
  return slot(hit.getPos().subtract(hit.getSide().getOffsetX()*.001,0,hit.getSide().getOffsetZ()*.001),pos);
 }
 public static VoxelShape selectedShape(BlockState state,BlockPos pos,BlockHitResult hit){
  int i=selectedSlot(hit,pos);if(!state.get(SLOTS[i]))return VoxelShapes.empty();
  int x=(i%2)*8,z=(i/2)*4;
  return Block.createCuboidShape(x,0,z,x+8,4,z+4);
 }
 public boolean removeAt(BlockState state,World world,BlockPos pos,PlayerEntity player,BlockHitResult hit){
  if(!world.canPlayerModifyAt(player,pos))return false;
  int i=selectedSlot(hit,pos);if(!state.get(SLOTS[i]))return false;
  BlockState next=state.with(SLOTS[i],false);
  boolean any=false;for(var p:SLOTS)any|=next.get(p);
  if(any)world.setBlockState(pos,next,Block.NOTIFY_ALL);else world.removeBlock(pos,false);
  if(!player.isCreative())player.getInventory().offerOrDrop(new ItemStack(asItem()));
  return true;
 }
 @Override protected ActionResult onUse(BlockState state,World world,BlockPos pos,PlayerEntity player,BlockHitResult hit){
  if(!player.getMainHandStack().isEmpty())return ActionResult.PASS;
  if(!world.isClient&&player.getAbilities().allowModifyWorld&&!player.isSpectator())removeAt(state,world,pos,player,hit);
  return ActionResult.SUCCESS;
 }
}
