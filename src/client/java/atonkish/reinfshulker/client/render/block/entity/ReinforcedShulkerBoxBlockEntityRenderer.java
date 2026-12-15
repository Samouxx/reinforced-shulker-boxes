package atonkish.reinfshulker.client.render.block.entity;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.ShulkerBoxRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.jetbrains.annotations.Nullable;

import atonkish.reinfcore.util.ReinforcingMaterial;
import atonkish.reinfshulker.block.entity.ReinforcedShulkerBoxBlockEntity;
import atonkish.reinfshulker.client.render.ModTexturedRenderLayers;

@Environment(EnvType.CLIENT)
public class ReinforcedShulkerBoxBlockEntityRenderer
    implements BlockEntityRenderer<
        ReinforcedShulkerBoxBlockEntity,
        ReinforcedShulkerBoxBlockEntityRenderer.ReinforcedShulkerBoxRenderState> {
  /** Since 26.x, the render state hides the block: the box material is kept here instead. */
  public static class ReinforcedShulkerBoxRenderState extends ShulkerBoxRenderState {
    public ReinforcingMaterial reinforcingMaterial;
  }

  // 26.x: the vanilla renderer draws the shulker model with any sprite, so it is reused as is
  private final ShulkerBoxRenderer vanillaRenderer;

  public ReinforcedShulkerBoxBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    this.vanillaRenderer = new ShulkerBoxRenderer(context);
  }

  @Override
  public ReinforcedShulkerBoxRenderState createRenderState() {
    return new ReinforcedShulkerBoxRenderState();
  }

  @Override
  public void extractRenderState(
      ReinforcedShulkerBoxBlockEntity shulkerBoxBlockEntity,
      ReinforcedShulkerBoxRenderState shulkerBoxBlockEntityRenderState,
      float tickProgress,
      Vec3 vec3d,
      @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlayCommand) {
    BlockEntityRenderState.extractBase(
        shulkerBoxBlockEntity, shulkerBoxBlockEntityRenderState, crumblingOverlayCommand);
    shulkerBoxBlockEntityRenderState.direction =
        shulkerBoxBlockEntity.getBlockState().getValueOrElse(ShulkerBoxBlock.FACING, Direction.UP);
    shulkerBoxBlockEntityRenderState.color = shulkerBoxBlockEntity.getColor();
    shulkerBoxBlockEntityRenderState.progress = shulkerBoxBlockEntity.getProgress(tickProgress);
    shulkerBoxBlockEntityRenderState.reinforcingMaterial = shulkerBoxBlockEntity.getMaterial();
  }

  @Override
  public void submit(
      ReinforcedShulkerBoxRenderState shulkerBoxBlockEntityRenderState,
      PoseStack matrixStack,
      SubmitNodeCollector orderedRenderCommandQueue,
      CameraRenderState cameraRenderState) {
    DyeColor color = shulkerBoxBlockEntityRenderState.color;
    ReinforcingMaterial material = shulkerBoxBlockEntityRenderState.reinforcingMaterial;
    SpriteId spriteIdentifier =
        color == null
            ? ModTexturedRenderLayers.REINFORCED_SHULKER_TEXTURE_ID_MAP.get(material)
            : ModTexturedRenderLayers.COLORED_REINFORCED_SHULKER_BOXES_TEXTURES_MAP
                .get(material)
                .get(color.getId());

    // Same steps as the vanilla 26.x ShulkerBoxRenderer, with the reinforced box sprite
    matrixStack.pushPose();
    matrixStack.mulPose(
        ShulkerBoxRenderer.modelTransform(shulkerBoxBlockEntityRenderState.direction));
    this.vanillaRenderer.submit(
        matrixStack,
        orderedRenderCommandQueue,
        shulkerBoxBlockEntityRenderState.lightCoords,
        OverlayTexture.NO_OVERLAY,
        shulkerBoxBlockEntityRenderState.progress,
        shulkerBoxBlockEntityRenderState.breakProgress,
        spriteIdentifier,
        0);
    matrixStack.popPose();
  }
}
