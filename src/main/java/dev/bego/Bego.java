package dev.bego;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.minecraft.block.*;
import net.minecraft.item.*;
import net.minecraft.registry.*;
import net.minecraft.util.Identifier;
import net.minecraft.util.ActionResult;
public class Bego implements ModInitializer {
 public static Block ASSEMBLY;
 public static net.minecraft.entity.EntityType<VehicleEntity> VEHICLE;
 public static net.minecraft.block.entity.BlockEntityType<Assembly> ASSEMBLY_TYPE;
 public void onInitialize() {
  ASSEMBLY=Registry.register(Registries.BLOCK,Identifier.of("bego","assembly"),new AssemblyBlock(AbstractBlock.Settings.create().strength(.5f).nonOpaque().dynamicBounds()));
  ASSEMBLY_TYPE=Registry.register(Registries.BLOCK_ENTITY_TYPE,Identifier.of("bego","assembly"),net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityTypeBuilder.create(Assembly::new,ASSEMBLY).build());
  RotationControl.init();PixelKeys.init();
  net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register(BuildEngine::use);
  net.fabricmc.fabric.api.event.player.AttackBlockCallback.EVENT.register(PartRemoval::attack);
  Parts.register();
  VEHICLE=Registry.register(Registries.ENTITY_TYPE,Identifier.of("bego","vehicle"),net.minecraft.entity.EntityType.Builder.create(VehicleEntity::new,net.minecraft.entity.SpawnGroup.MISC).dimensions(1f,1f).maxTrackingRange(16).trackingTickInterval(1).build("bego:vehicle"));
  VehicleNetwork.init();VehicleTool.init();VehicleParts.register();ContentPack.register();
  Identifier id = Identifier.of("bego","brick");
  Block brick = Registry.register(Registries.BLOCK,id,new ConstructionBlock(AbstractBlock.Settings.create().strength(0.5f).nonOpaque()));
  Item item = Registry.register(Registries.ITEM,id,new BlockItem(brick,new Item.Settings()));
  BegoGroups.add("brick", item);
  Item precision=Registry.register(Registries.ITEM,Identifier.of("bego","precision_tool"),new PrecisionTool(new Item.Settings().maxCount(1)));
  // Retain the old item ID for saves; key bindings replace the creative-tab tool.
  net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register(PrecisionTool::use);
  net.fabricmc.fabric.api.event.player.UseBlockCallback.EVENT.register((player,world,hand,hit)->player.getStackInHand(hand).getItem() instanceof VehicleTool?VehicleWorkshop.activate(player,world,hit,player.isSneaking()):ActionResult.PASS);
  BegoGroups.register();
 }
}
