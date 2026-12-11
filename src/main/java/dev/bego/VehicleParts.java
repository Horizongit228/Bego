package dev.bego;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
public final class VehicleParts {
 public static Item TOOL;
 static void register(){
  part("wheel",2,4,8);part("wheel_small",1,2,4);part("wheel_medium",2,3,6);part("wheel_large",3,6,12);part("wheel_monster",4,8,16);
  part("engine",4,4,5);part("engine_sport",4,4,6);part("engine_diesel",4,6,6);part("engine_electric",3,4,4);part("seat",3,3,4);part("axle",1,6,2);part("chassis",4,8,2);
  TOOL=Registry.register(Registries.ITEM,Identifier.of("bego","vehicle_tool"),new VehicleTool(new Item.Settings().maxCount(1)));
  BegoGroups.add("mechanics",TOOL);
  for(String name:new String[]{"compact","pickup","buggy"}){
   Item item=Registry.register(Registries.ITEM,Identifier.of("bego","blueprint_"+name),new BlueprintItem(new Item.Settings().maxCount(1),name));BegoGroups.add("blueprints",item);
  }
 }
 private static void part(String name,int w,int d,int h){
  Identifier id=Identifier.of("bego",name);
  Block b=Registry.register(Registries.BLOCK,id,new CatalogBlock(AbstractBlock.Settings.create().strength(.5f).nonOpaque(),w,d,h,"mechanical"));
  if(name.equals("axle"))((CatalogBlock)b).markAxle();
  Item i=Registry.register(Registries.ITEM,id,new BlockItem(b,new Item.Settings()));BegoGroups.add("mechanics",i);
 }
 static boolean wheel(BlockState state){String k=kind(state);return k.equals("wheel")||k.startsWith("wheel_");}
 static boolean seat(BlockState state){return kind(state).equals("seat")||ContentPack.SEATS.contains(kind(state));}
 static boolean engine(BlockState state){String k=kind(state);return k.equals("engine")||k.startsWith("engine_");}
 static double power(BlockState state){return switch(kind(state)){case "engine"->1.0;case "engine_sport"->2.4;case "engine_diesel"->1.9;case "engine_electric"->1.5;case "engine_v8"->3.0;case "engine_v12"->4.0;case "engine_hybrid"->2.8;default->0;};}
 static double torque(BlockState state){return switch(kind(state)){case "engine"->1.0;case "engine_sport"->1.5;case "engine_diesel"->3.0;case "engine_electric"->2.5;case "engine_v8"->3.2;case "engine_v12"->4.2;case "engine_hybrid"->3.8;default->0;};}
 static String kind(BlockState state){return Registries.BLOCK.getId(state.getBlock()).getPath();}
}
