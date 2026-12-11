package dev.bego;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
public class Bego implements ModInitializer {
 public static Block ASSEMBLY;
 public static net.minecraft.block.entity.BlockEntityType<Assembly> ASSEMBLY_TYPE;
 public void onInitialize() {
  ASSEMBLY=Registry.register(Registries.BLOCK,Identifier.of("bego","assembly"),new AssemblyBlock(AbstractBlock.Settings.create().strength(.5f).nonOpaque().dynamicBounds()));
  ASSEMBLY_TYPE=Registry.register(Registries.BLOCK_ENTITY_TYPE,Identifier.of("bego","assembly"),net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(Assembly::new,ASSEMBLY).build());
  RotationControl.init();
  net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register(BuildEngine::use);
  net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register(PartRemoval::attack);
  Parts.register();
  Identifier id = Identifier.of("bego","brick");
  Block brick = Registry.register(Registries.BLOCK,id,new ConstructionBlock(AbstractBlock.Settings.create().strength(0.5f).nonOpaque()));
  Item item = Registry.register(Registries.ITEM,id,new BlockItem(brick,new Item.Settings()));
  BegoGroups.add("brick", item);
  BegoGroups.register();
 }
}
