package dev.bego;
import java.util.*;
import net.minecraft.block.BlockState;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.World;
public final class AxleFit {
 public static final int MAX_LENGTH=192;
 private record Wheel(int x,int y,int z,int w,int h,int d,Direction.Axis axis){
  int start(){return axis==Direction.Axis.X?x:z;}
  int end(){return start()+(axis==Direction.Axis.X?w:d);}
  int cross(){return axis==Direction.Axis.X?z+d/2:x+w/2;}
  int centerY(){return y+h/2;}
 }
 private static Wheel wheel(BlockPos pos,Assembly.Piece p){
  if(!VehicleParts.wheel(p.state()))return null;
  Direction.Axis axis=p.state().get(CatalogBlock.FACING).getAxis()==Direction.Axis.Z?Direction.Axis.X:Direction.Axis.Z;
  return new Wheel(pos.getX()*16+p.x(),pos.getY()*16+p.y(),pos.getZ()*16+p.z(),p.w(),p.h(),p.d(),axis);
 }
 private static boolean aligned(Wheel a,Wheel b){return b!=null&&a.axis()==b.axis()&&a.cross()==b.cross()&&a.centerY()==b.centerY();}
 public static BuildEngine.Plan plan(World world,BlockHitResult hit,Assembly.Piece selected,BlockState axle){
  Wheel a=wheel(hit.getBlockPos(),selected);if(a==null)return null;
  Direction side=hit.getSide();if(side.getAxis()!=a.axis())return null;
  boolean positive=side.getDirection()==Direction.AxisDirection.POSITIVE;
  int edge=positive?a.end():a.start();int cross=a.cross(),y=a.centerY();
  int first=Math.floorDiv(positive?edge:edge-1,16),last=Math.floorDiv(edge+(positive?MAX_LENGTH:-MAX_LENGTH),16);
  int nearest=MAX_LENGTH+1;
  for(int along=first;positive?along<=last:along>=last;along+=positive?1:-1){
   BlockPos pos=a.axis()==Direction.Axis.X?new BlockPos(along,Math.floorDiv(y,16),Math.floorDiv(cross,16)):new BlockPos(Math.floorDiv(cross,16),Math.floorDiv(y,16),along);
   if(!world.isChunkLoaded(pos))break;
   List<Assembly.Piece> candidates;
   if(world.getBlockEntity(pos) instanceof Assembly assembly)candidates=assembly.pieces;
   else if(world.getBlockState(pos).getBlock() instanceof CatalogBlock)candidates=List.of(BuildEngine.standalone(world.getBlockState(pos)));
   else candidates=List.of();
   for(var p:candidates){
    Wheel b=wheel(pos,p);if(!aligned(a,b)||a.equals(b))continue;
    int gap=positive?b.start()-edge:edge-b.end();
    if(gap>0&&gap<nearest)nearest=gap;
   }
  }
  if(nearest>MAX_LENGTH)return null;
  int start=positive?edge:edge-nearest;
  BlockState state=axle.with(CatalogBlock.FACING,a.axis()==Direction.Axis.X?Direction.EAST:Direction.NORTH);
  return a.axis()==Direction.Axis.X?new BuildEngine.Plan(state,start,y-1,cross-1,nearest,2,2):new BuildEngine.Plan(state,cross-1,y-1,start,2,2,nearest);
 }
}
