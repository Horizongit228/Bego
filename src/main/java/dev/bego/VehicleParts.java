package dev.bego;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
public final class VehicleParts {
 public static Item TOOL;
 static void register(){
  part("wheel",2,4,8);part("engine",4,4,5);part("seat",3,3,4);part("axle",1,6,2);part("chassis",4,8,2);
  TOOL=Registry.register(Registries.ITEM,Identifier.of("bego","vehicle_tool"),new VehicleTool(new Item.Settings().maxCount(1)));
  BegoGroups.add("mechanics",TOOL);
 }
 private static void part(String name,int w,int d,int h){
  Identifier id=Identifier.of("bego",name);
  Block b=Registry.register(Registries.BLOCK,id,new CatalogBlock(AbstractBlock.Settings.create().strength(.5f).nonOpaque(),w,d,h,"mechanical"));
  Item i=Registry.register(Registries.ITEM,id,new BlockItem(b,new Item.Settings()));BegoGroups.add("mechanics",i);
 }
 static String kind(BlockState state){return Registries.BLOCK.getId(state.getBlock()).getPath();}
}
