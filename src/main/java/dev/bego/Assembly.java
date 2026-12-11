package dev.bego;
import java.util.*;
import net.minecraft.block.*;
import net.minecraft.block.entity.*;
import net.minecraft.nbt.*;
import net.minecraft.registry.*;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.math.BlockPos;
public class Assembly extends BlockEntity {
 public record Piece(UUID id,BlockState state,int x,int y,int z,int w,int h,int d){
  public Piece(BlockState state,int x,int y,int z,int w,int h,int d){this(UUID.randomUUID(),state,x,y,z,w,h,d);}
  public boolean owner(){
   // Normally the anchor cell owns the model. Hollow parts may not intersect that cell.
   if(x>=0&&x<16&&y>=0&&y<16&&z>=0&&z<16)return !BuildEngine.clipped(this).isEmpty();
   int ax=Math.floorDiv(x,16),ay=Math.floorDiv(y,16),az=Math.floorDiv(z,16);
   Piece anchor=new Piece(id,state,x-ax*16,y-ay*16,z-az*16,w,h,d);
   if(!BuildEngine.clipped(anchor).isEmpty())return ax==0&&ay==0&&az==0;
   for(int a=ax;a<=Math.floorDiv(x+w-1,16);a++)for(int b=ay;b<=Math.floorDiv(y+h-1,16);b++)for(int c=az;c<=Math.floorDiv(z+d-1,16);c++)
    if(!BuildEngine.clipped(new Piece(id,state,x-a*16,y-b*16,z-c*16,w,h,d)).isEmpty())return a==0&&b==0&&c==0;
   return false;
  }
 }
 public final List<Piece> pieces=new ArrayList<>();
 private record HitPiece(Piece piece,List<net.minecraft.util.math.Box> boxes){}
 private record Geometry(List<Piece> pieces,Map<Piece,net.minecraft.util.shape.VoxelShape> clipped,List<HitPiece> hits,List<Piece> renders,net.minecraft.util.shape.VoxelShape outline){}
 private volatile Geometry geometry;
 private volatile List<Piece> snapshot=List.of();
 private long revision;
 public long revision(){return revision;}
 public List<Piece> snapshot(){return snapshot;}
 private Geometry geometry(){
  Geometry g=geometry;if(g!=null)return g;
  synchronized(this){
   if(geometry!=null)return geometry;
   List<Piece> source=snapshot;Map<Piece,net.minecraft.util.shape.VoxelShape> clips=new HashMap<>();
   List<HitPiece> hits=new ArrayList<>();List<Piece> renders=new ArrayList<>();
   var outline=net.minecraft.util.shape.VoxelShapes.empty();
   for(Piece p:source){
    var s=BuildEngine.clipped(p);clips.put(p,s);hits.add(new HitPiece(p,List.copyOf(s.getBoundingBoxes())));
    outline=net.minecraft.util.shape.VoxelShapes.combine(outline,s,net.minecraft.util.function.BooleanBiFunction.OR);
    if(p.owner())renders.add(p);
   }
   return geometry=new Geometry(source,Map.copyOf(clips),List.copyOf(hits),List.copyOf(renders),outline.simplify());
  }
 }
 public net.minecraft.util.shape.VoxelShape clipped(Piece p){var s=geometry().clipped().get(p);return s!=null?s:BuildEngine.clipped(p);}
 public net.minecraft.util.shape.VoxelShape outline(){return geometry().outline();}
 public List<Piece> renderPieces(){return geometry().renders();}
 public Piece hit(net.minecraft.util.math.Vec3d pos){for(var h:geometry().hits())for(var b:h.boxes())if(b.contains(pos))return h.piece();return null;}
 private synchronized void invalidate(){snapshot=List.copyOf(pieces);geometry=null;revision++;}

 public Assembly(BlockPos pos,BlockState state){super(Bego.ASSEMBLY_TYPE,pos,state);}
 @Override protected void writeNbt(NbtCompound n,RegistryWrapper.WrapperLookup lookup){
  super.writeNbt(n,lookup); NbtList list=new NbtList();
  for(Piece p:pieces){NbtCompound a=new NbtCompound();a.putUuid("id",p.id());a.put("state",NbtHelper.fromBlockState(p.state()));a.putIntArray("box",new int[]{p.x(),p.y(),p.z(),p.w(),p.h(),p.d()});list.add(a);}n.put("pieces",list);
 }
 @Override protected void readNbt(NbtCompound n,RegistryWrapper.WrapperLookup lookup){
  super.readNbt(n,lookup);pieces.clear();NbtList list=n.getList("pieces",10);
  for(int i=0;i<list.size();i++){NbtCompound a=list.getCompound(i);int[] b=a.getIntArray("box");if(b.length==6)pieces.add(new Piece(a.containsUuid("id")?a.getUuid("id"):UUID.randomUUID(),NbtHelper.toBlockState(Registries.BLOCK.getReadOnlyWrapper(),a.getCompound("state")),b[0],b[1],b[2],b[3],b[4],b[5]));}
  invalidate();
 }
 @Override public NbtCompound toInitialChunkDataNbt(RegistryWrapper.WrapperLookup lookup){return createNbt(lookup);}
 @Override public BlockEntityUpdateS2CPacket toUpdatePacket(){return BlockEntityUpdateS2CPacket.create(this);}
 public void sync(){invalidate();markDirty();if(world!=null)world.updateListeners(pos,getCachedState(),getCachedState(),Block.NOTIFY_ALL);}
}
