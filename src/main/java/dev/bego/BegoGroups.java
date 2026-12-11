package dev.bego;
import java.util.*;
import net.fabricmc.fabric.api.itemgroup.v1.FabricItemGroup;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
public final class BegoGroups {
 private static final Map<String,List<Item>> ITEMS=new LinkedHashMap<>();
 public static void add(String type,Item item){ ITEMS.computeIfAbsent(type,k->new ArrayList<>()).add(item); }
 public static void register(){
  for(var entry:ITEMS.entrySet()){
   String type=entry.getKey(); List<Item> items=List.copyOf(entry.getValue());
   Item icon=items.stream().filter(item->Registries.ITEM.getId(item).getPath().equals(type+"_2x4_red")).findFirst().orElse(items.get(0));
   Registry.register(Registries.ITEM_GROUP,Identifier.of("bego",type),
    FabricItemGroup.builder().displayName(Text.translatable("itemGroup.bego."+type))
    .icon(()->new ItemStack(icon)).entries((context,output)->items.forEach(output::add)).build());
  }
  ITEMS.clear();
 }
}
