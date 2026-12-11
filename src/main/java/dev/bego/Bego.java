package dev.bego;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
public class Bego implements ModInitializer {
 public void onInitialize() {
  Parts.register();
  Identifier id = Identifier.of("bego","brick");
  Block brick = Registry.register(Registries.BLOCK,id,new ConstructionBlock(AbstractBlock.Settings.create().strength(0.5f).nonOpaque()));
  Item item = Registry.register(Registries.ITEM,id,new BlockItem(brick,new Item.Settings()));
  ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> entries.add(item));
 }
}
