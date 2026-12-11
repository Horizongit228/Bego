package dev.bego;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.*;
import net.minecraft.world.BlockView;
public class Parts {
 public static void register() {
 String[] colors={"white","orange","magenta","light_blue","yellow","lime","pink","gray","light_gray","cyan","purple","blue","brown","green","red","black"};
 int[][] sizes={{1,1},{1,2},{1,3},{1,4},{1,6},{1,8},{2,2},{2,3},{2,4},{2,6},{2,8},{3,3},{4,4},{4,6},{4,8},{6,6},{6,8},{8,8}};
 for(String color:colors) for(int[] size:sizes) for(String type:new String[]{"brick","plate","tile","step","slope"}) {
  if((type.equals("step")||type.equals("slope"))&&size[1]<2) continue;
  int w=size[0],d=size[1],h=type.equals("brick")?3:1;
  Identifier id=Identifier.of("bego",type+"_"+w+"x"+d+"_"+color);
  Block b=Registry.register(Registries.BLOCK,id,new CatalogBlock(AbstractBlock.Settings.create().strength(0.5f).nonOpaque(),w,d,h,type));
  Item item=Registry.register(Registries.ITEM,id,new BlockItem(b,new Item.Settings()));
  BegoGroups.add(type,item);
 }
 }
}
