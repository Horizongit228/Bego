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
  switch(name){
   case "compact"->{
    add(a,"wheel_large",-18,0,-22,Direction.NORTH);
    add(a,"wheel_large",12,0,-22,Direction.NORTH);
    add(a,"axle",-12,5,-17,Direction.EAST);
    add(a,"axle",0,5,-17,Direction.EAST);
    add(a,"wheel_large",-18,0,10,Direction.NORTH);
    add(a,"wheel_large",12,0,10,Direction.NORTH);
    add(a,"axle",-12,5,15,Direction.EAST);
    add(a,"axle",0,5,15,Direction.EAST);
    add(a,"chassis",-12,7,-24,Direction.NORTH);
    add(a,"chassis",-4,7,-24,Direction.NORTH);
    add(a,"chassis",4,7,-24,Direction.NORTH);
    add(a,"plate_8x8_red",-8,9,-24,Direction.NORTH);
    add(a,"brick_1x8_red",-10,9,-24,Direction.NORTH);
    add(a,"brick_1x8_red",8,9,-24,Direction.NORTH);
    add(a,"chassis",-12,7,-8,Direction.NORTH);
    add(a,"chassis",-4,7,-8,Direction.NORTH);
    add(a,"chassis",4,7,-8,Direction.NORTH);
    add(a,"plate_8x8_red",-8,9,-8,Direction.NORTH);
    add(a,"brick_1x8_red",-10,9,-8,Direction.NORTH);
    add(a,"brick_1x8_red",8,9,-8,Direction.NORTH);
    add(a,"chassis",-12,7,8,Direction.NORTH);
    add(a,"chassis",-4,7,8,Direction.NORTH);
    add(a,"chassis",4,7,8,Direction.NORTH);
    add(a,"plate_8x8_red",-8,9,8,Direction.NORTH);
    add(a,"brick_1x8_red",-10,9,8,Direction.NORTH);
    add(a,"brick_1x8_red",8,9,8,Direction.NORTH);
    add(a,"brick_1x8_red",-8,10,-24,Direction.EAST);
    add(a,"brick_1x8_red",-8,10,22,Direction.EAST);
    add(a,"engine_electric",-3,10,8,Direction.NORTH);
    add(a,"seat",-3,10,-5,Direction.NORTH);
    add(a,"brick_1x4_red",-8,10,8,Direction.NORTH);
    add(a,"brick_1x4_red",6,10,8,Direction.NORTH);
    add(a,"brick_1x8_red",-8,10,18,Direction.EAST);
   }
   case "pickup"->{
    add(a,"wheel_monster",-20,0,-32,Direction.NORTH);
    add(a,"wheel_monster",12,0,-32,Direction.NORTH);
    add(a,"axle",-12,7,-25,Direction.EAST);
    add(a,"axle",0,7,-25,Direction.EAST);
    add(a,"wheel_monster",-20,0,16,Direction.NORTH);
    add(a,"wheel_monster",12,0,16,Direction.NORTH);
    add(a,"axle",-12,7,23,Direction.EAST);
    add(a,"axle",0,7,23,Direction.EAST);
    add(a,"chassis",-12,9,-32,Direction.NORTH);
    add(a,"chassis",-4,9,-32,Direction.NORTH);
    add(a,"chassis",4,9,-32,Direction.NORTH);
    add(a,"plate_8x8_blue",-8,11,-32,Direction.NORTH);
    add(a,"brick_1x8_blue",-10,11,-32,Direction.NORTH);
    add(a,"brick_1x8_blue",8,11,-32,Direction.NORTH);
    add(a,"chassis",-12,9,-16,Direction.NORTH);
    add(a,"chassis",-4,9,-16,Direction.NORTH);
    add(a,"chassis",4,9,-16,Direction.NORTH);
    add(a,"plate_8x8_blue",-8,11,-16,Direction.NORTH);
    add(a,"brick_1x8_blue",-10,11,-16,Direction.NORTH);
    add(a,"brick_1x8_blue",8,11,-16,Direction.NORTH);
    add(a,"chassis",-12,9,0,Direction.NORTH);
    add(a,"chassis",-4,9,0,Direction.NORTH);
    add(a,"chassis",4,9,0,Direction.NORTH);
    add(a,"plate_8x8_blue",-8,11,0,Direction.NORTH);
    add(a,"brick_1x8_blue",-10,11,0,Direction.NORTH);
    add(a,"brick_1x8_blue",8,11,0,Direction.NORTH);
    add(a,"chassis",-12,9,16,Direction.NORTH);
    add(a,"chassis",-4,9,16,Direction.NORTH);
    add(a,"chassis",4,9,16,Direction.NORTH);
    add(a,"plate_8x8_blue",-8,11,16,Direction.NORTH);
    add(a,"brick_1x8_blue",-10,11,16,Direction.NORTH);
    add(a,"brick_1x8_blue",8,11,16,Direction.NORTH);
    add(a,"brick_1x8_blue",-8,12,-32,Direction.EAST);
    add(a,"brick_1x8_blue",-8,12,30,Direction.EAST);
    add(a,"engine_diesel",-4,12,12,Direction.NORTH);
    add(a,"seat",-3,12,0,Direction.NORTH);
    add(a,"brick_1x6_blue",-8,12,12,Direction.NORTH);
    add(a,"brick_1x6_blue",6,12,12,Direction.NORTH);
    add(a,"brick_1x8_blue",-10,14,-32,Direction.NORTH);
    add(a,"brick_1x8_blue",8,14,-32,Direction.NORTH);
    add(a,"brick_1x8_blue",-8,12,-4,Direction.EAST);
   }
   case "buggy"->{
    add(a,"wheel_monster",-20,0,-32,Direction.NORTH);
    add(a,"wheel_monster",12,0,-32,Direction.NORTH);
    add(a,"axle",-12,7,-25,Direction.EAST);
    add(a,"axle",0,7,-25,Direction.EAST);
    add(a,"wheel_monster",-20,0,16,Direction.NORTH);
    add(a,"wheel_monster",12,0,16,Direction.NORTH);
    add(a,"axle",-12,7,23,Direction.EAST);
    add(a,"axle",0,7,23,Direction.EAST);
    add(a,"chassis",-12,9,-32,Direction.NORTH);
    add(a,"chassis",-4,9,-32,Direction.NORTH);
    add(a,"chassis",4,9,-32,Direction.NORTH);
    add(a,"plate_8x8_yellow",-8,11,-32,Direction.NORTH);
    add(a,"brick_1x8_yellow",-10,11,-32,Direction.NORTH);
    add(a,"brick_1x8_yellow",8,11,-32,Direction.NORTH);
    add(a,"chassis",-12,9,-16,Direction.NORTH);
    add(a,"chassis",-4,9,-16,Direction.NORTH);
    add(a,"chassis",4,9,-16,Direction.NORTH);
    add(a,"plate_8x8_yellow",-8,11,-16,Direction.NORTH);
    add(a,"chassis",-12,9,0,Direction.NORTH);
    add(a,"chassis",-4,9,0,Direction.NORTH);
    add(a,"chassis",4,9,0,Direction.NORTH);
    add(a,"plate_8x8_yellow",-8,11,0,Direction.NORTH);
    add(a,"chassis",-12,9,16,Direction.NORTH);
    add(a,"chassis",-4,9,16,Direction.NORTH);
    add(a,"chassis",4,9,16,Direction.NORTH);
    add(a,"plate_8x8_yellow",-8,11,16,Direction.NORTH);
    add(a,"brick_1x8_yellow",-10,11,16,Direction.NORTH);
    add(a,"brick_1x8_yellow",8,11,16,Direction.NORTH);
    add(a,"brick_1x8_yellow",-8,12,-32,Direction.EAST);
    add(a,"brick_1x8_yellow",-8,12,30,Direction.EAST);
    add(a,"engine_sport",-4,12,-20,Direction.NORTH);
    add(a,"seat",-3,12,-2,Direction.NORTH);
    add(a,"brick_1x4_black",-8,12,-20,Direction.NORTH);
    add(a,"brick_1x4_black",-8,12,12,Direction.NORTH);
    add(a,"brick_1x4_black",6,12,-20,Direction.NORTH);
    add(a,"brick_1x4_black",6,12,12,Direction.NORTH);
    add(a,"brick_1x8_yellow",-8,12,22,Direction.EAST);
   }
   default->throw new IllegalArgumentException("Unknown blueprint: "+name);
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
  var data=VehicleDesign.encode(list,p.getUuid());
  var ground=ctx.getBlockPos().offset(ctx.getSide());
  if(p.isSneaking()){
   var plans=VehicleWorkshop.restorePlans(data,ground.getX()+.5,ground.getY(),ground.getZ()+.5,Math.round(p.getYaw()/90f)-VehicleDesign.frontQuarter(data));
   boolean ok=VehicleWorkshop.build(ctx.getWorld(),p,plans);
   p.sendMessage(Text.translatable(ok?"workshop.bego.blueprint_static":"vehicle.bego.blocked"),true);return ok?ActionResult.SUCCESS:ActionResult.FAIL;
  }
  if(!VehicleDesign.spawn((ServerWorld)ctx.getWorld(),p,ground,data)){p.sendMessage(Text.translatable("vehicle.bego.blocked"),true);return ActionResult.FAIL;}
  p.sendMessage(Text.translatable("vehicle.bego.spawned",list.size()),true);return ActionResult.SUCCESS;
 }
}
