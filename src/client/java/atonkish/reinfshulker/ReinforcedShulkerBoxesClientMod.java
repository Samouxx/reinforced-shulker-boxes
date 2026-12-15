package atonkish.reinfshulker;

import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.loader.api.FabricLoader;

import atonkish.reinfcore.api.ReinforcedCoreClientModInitializer;
import atonkish.reinfcore.api.ReinforcedCoreClientRegistry;
import atonkish.reinfcore.util.ReinforcingMaterial;
import atonkish.reinfshulker.api.ReinforcedShulkerBoxesClientModInitializer;
import atonkish.reinfshulker.api.ReinforcedShulkerBoxesClientRegistry;
import atonkish.reinfshulker.block.entity.ModBlockEntityType;
import atonkish.reinfshulker.block.entity.ReinforcedShulkerBoxBlockEntity;
import atonkish.reinfshulker.client.render.block.entity.ReinforcedShulkerBoxBlockEntityRenderer;
import atonkish.reinfshulker.util.ReinforcingMaterialSettings;

@Environment(EnvType.CLIENT)
public class ReinforcedShulkerBoxesClientMod implements ReinforcedCoreClientModInitializer {
  @Override
  public void onInitializeReinforcedCoreClient() {
    // init Reinforced Core
    initializeReinforcedCoreClient();

    // init Reinforced Shulker Boxes
    initializeReinforcedShulkerBoxesClient();

    // entrypoint: "reinfshulker-client"
    FabricLoader.getInstance()
        .getEntrypoints(
            String.format("%s-client", ReinforcedShulkerBoxesMod.MOD_ID),
            ReinforcedShulkerBoxesClientModInitializer.class)
        .forEach(
            ReinforcedShulkerBoxesClientModInitializer::onInitializeReinforcedShulkerBoxesClient);
  }

  private static void initializeReinforcedCoreClient() {
    for (ReinforcingMaterialSettings materialSettings : ReinforcingMaterialSettings.values()) {
      ReinforcingMaterial material = materialSettings.getMaterial();

      // Reinforced Storage Screen
      ReinforcedCoreClientRegistry.registerMaterialShulkerBoxScreen(material);
    }
  }

  private static void initializeReinforcedShulkerBoxesClient() {
    for (ReinforcingMaterialSettings materialSettings : ReinforcingMaterialSettings.values()) {
      ReinforcingMaterial material = materialSettings.getMaterial();

      // Textured Render Layers
      ReinforcedShulkerBoxesClientRegistry.registerMaterialDefaultSprite(
          ReinforcedShulkerBoxesMod.MOD_ID, material);
      ReinforcedShulkerBoxesClientRegistry.registerMaterialColoringSprites(
          ReinforcedShulkerBoxesMod.MOD_ID, material);

      // Block Entity Renderer
      // Block Entity Renderer: 26.4 replaced BlockEntityRenderers.register with a client registry,
      // keyed by the block entity type's id. Anonymous class, not a method reference: the registry
      // refuses the same object twice.
      BlockEntityType<ReinforcedShulkerBoxBlockEntity> type =
          ModBlockEntityType.REINFORCED_SHULKER_BOX_MAP.get(material);
      BlockEntityRendererProvider<
              ReinforcedShulkerBoxBlockEntity,
              ReinforcedShulkerBoxBlockEntityRenderer.ReinforcedShulkerBoxRenderState>
          provider =
              new BlockEntityRendererProvider<>() {
                @Override
                public ReinforcedShulkerBoxBlockEntityRenderer create(
                    BlockEntityRendererProvider.Context context) {
                  return new ReinforcedShulkerBoxBlockEntityRenderer(context);
                }
              };
      Registry.register(
          BuiltInClientRegistries.BLOCK_ENTITY_RENDERER,
          BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type),
          provider);
    }
  }
}
