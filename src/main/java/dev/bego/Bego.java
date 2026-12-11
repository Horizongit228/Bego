package dev.bego;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.shape.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;
public class Bego implements ModInitializer {
 public void onInitialize() {
  Identifier id = Identifier.of("bego","brick");
  Block brick = Registry.register(Registries.BLOCK,id,new Block(AbstractBlock.Settings.create().strength(0.5f).nonOpaque()) {
   @Override protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
    return Block.createCuboidShape(4,0,6,12,3,10);
   }
  });
  Item item = Registry.register(Registries.ITEM,id,new BlockItem(brick,new Item.Settings()));
  ItemGroupEvents.modifyEntriesEvent(ItemGroups.BUILDING_BLOCKS).register(entries -> entries.add(item));
 }
}
