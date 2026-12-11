package dev.bego;
import java.util.*;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.*;
import net.minecraft.registry.Registries;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.math.*;
public final class BlueprintItem extends Item {
 private final String name;
 public BlueprintItem(Settings s,String name){super(s);this.name=name;}
 private static void add(List<BuildEngine.Plan> out,String id,int x,int y,int z,Direction dir){
  BlockState state=Registries.BLOCK.get(Identifier.of("bego",id)).getDefaultState().with(CatalogBlock.FACING,dir);
  int[] d=((CatalogBlock)state.getBlock()).dimensions(state);out.add(new BuildEngine.Plan(state,x,y,z,d[0],d[1],d[2]));
 }
 private static void add(List<BuildEngine.Plan> out,String id,int x,int y,int z){add(out,id,x,y,z,Direction.NORTH);}
 public static List<BuildEngine.Plan> layout(String name){
  List<BuildEngine.Plan> a=new ArrayList<>();
  boolean compact=name.equals("compact"),pickup=name.equals("pickup");int radius=compact?3:pickup?4:6;
  String wheel=compact?"wheel_medium":pickup?"wheel":"wheel_large";int thickness=compact||pickup?4:6;
  int wheelZ=compact?5:9,axleY=radius-1,deckY=axleY+2;
  for(int z:new int[]{-wheelZ,wheelZ}){
   add(a,wheel,-6-thickness,0,z-radius);add(a,wheel,6,0,z-radius);
   add(a,"axle",-6,axleY,z-1,Direction.EAST);
  }
  if(compact)add(a,"chassis",-4,deckY,-8);
  else {add(a,"chassis",-4,deckY,-16);add(a,"chassis",-4,deckY,0);}
  int upper=deckY+2;
  if(compact){
   add(a,"engine_electric",-3,upper,0);add(a,"seat",-3,upper,-6,Direction.SOUTH);
   add(a,"brick_1x4_red",-4,upper,-8,Direction.EAST);
  }else if(pickup){
   add(a,"engine_diesel",-4,upper,4);add(a,"seat",-3,upper,-2,Direction.SOUTH);
   add(a,"plate_4x6_blue",-4,upper,-16);
   add(a,"brick_1x6_blue",-4,upper+1,-16);add(a,"brick_1x6_blue",2,upper+1,-16);
   add(a,"brick_1x4_blue",-4,upper+1,-4,Direction.EAST);
  }else{
   add(a,"engine_sport",-4,upper,-16);add(a,"seat",-3,upper,0,Direction.SOUTH);
   add(a,"plate_4x4_yellow",-4,upper,8);
   add(a,"brick_1x4_black",-4,upper+1,14,Direction.EAST);
  }
  return List.copyOf(a);
 }
 public static boolean validLayout(List<BuildEngine.Plan> list){
  if(!VehicleDesign.connected(list))return false;
  for(int i=0;i<list.size();i++)for(int k=i+1;k<list.size();k++)if(VehicleDesign.overlap(list.get(i),list.get(k)))return false;
  return true;
 }
 @Override public ActionResult useOnBlock(ItemUsageContext ctx){
  PlayerEntity p=ctx.getPlayer();if(p==null)return ActionResult.FAIL;if(ctx.getWorld().isClient)return ActionResult.SUCCESS;
  if(!p.isCreative()||!p.getAbilities().allowModifyWorld){p.sendMessage(Text.translatable("vehicle.bego.creative"),true);return ActionResult.FAIL;}
  List<BuildEngine.Plan> list=layout(name);
  if(!validLayout(list)){p.sendMessage(Text.translatable("vehicle.bego.invalid_blueprint"),true);return ActionResult.FAIL;}
  if(!VehicleDesign.spawn((ServerWorld)ctx.getWorld(),p,ctx.getBlockPos().offset(ctx.getSide()),VehicleDesign.encode(list,p.getUuid()))){p.sendMessage(Text.translatable("vehicle.bego.blocked"),true);return ActionResult.FAIL;}
  p.sendMessage(Text.translatable("vehicle.bego.spawned",list.size()),true);return ActionResult.SUCCESS;
 }
}
