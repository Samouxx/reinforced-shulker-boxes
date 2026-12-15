package atonkish.reinfshulker.client.render.block.entity;

import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.model.Model;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.state.ShulkerBoxRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.MaterialSet;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;

import org.jetbrains.annotations.Nullable;
import org.joml.Vector3fc;

import atonkish.reinfcore.util.ReinforcingMaterial;
import atonkish.reinfshulker.block.ReinforcedShulkerBoxBlock;
import atonkish.reinfshulker.block.entity.ReinforcedShulkerBoxBlockEntity;
import atonkish.reinfshulker.client.render.ModTexturedRenderLayers;

@Environment(EnvType.CLIENT)
public class ReinforcedShulkerBoxBlockEntityRenderer
    implements BlockEntityRenderer<ReinforcedShulkerBoxBlockEntity, ShulkerBoxRenderState> {
  private final MaterialSet spriteHolder;
  private final ShulkerBoxBlockModel model;

  public ReinforcedShulkerBoxBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    this.spriteHolder = context.materials();
    this.model = new ShulkerBoxBlockModel(context.bakeLayer(ModelLayers.SHULKER_BOX));
  }

  public ShulkerBoxRenderState createRenderState() {
    return new ShulkerBoxRenderState();
  }

  @Override
  public void extractRenderState(
      ReinforcedShulkerBoxBlockEntity shulkerBoxBlockEntity,
      ShulkerBoxRenderState shulkerBoxBlockEntityRenderState,
      float tickProgress,
      Vec3 vec3d,
      @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlayCommand) {
    BlockEntityRenderState.extractBase(
        shulkerBoxBlockEntity, shulkerBoxBlockEntityRenderState, crumblingOverlayCommand);
    shulkerBoxBlockEntityRenderState.direction =
        (Direction)
            shulkerBoxBlockEntity
                .getBlockState()
                .getValueOrElse(ShulkerBoxBlock.FACING, Direction.UP);
    shulkerBoxBlockEntityRenderState.color = shulkerBoxBlockEntity.getColor();
    shulkerBoxBlockEntityRenderState.progress = shulkerBoxBlockEntity.getProgress(tickProgress);
  }

  @Override
  public void submit(
      ShulkerBoxRenderState shulkerBoxBlockEntityRenderState,
      PoseStack matrixStack,
      SubmitNodeCollector orderedRenderCommandQueue,
      CameraRenderState cameraRenderState) {
    DyeColor color = shulkerBoxBlockEntityRenderState.color;
    ReinforcingMaterial material =
        ((ReinforcedShulkerBoxBlock) shulkerBoxBlockEntityRenderState.blockState.getBlock())
            .getMaterial();
    Material spriteIdentifier =
        color == null
            ? ModTexturedRenderLayers.REINFORCED_SHULKER_TEXTURE_ID_MAP.get(material)
            : ModTexturedRenderLayers.COLORED_REINFORCED_SHULKER_BOXES_TEXTURES_MAP
                .get(material)
                .get(color.getId());

    this.submit(
        matrixStack,
        orderedRenderCommandQueue,
        shulkerBoxBlockEntityRenderState.lightCoords,
        OverlayTexture.NO_OVERLAY,
        shulkerBoxBlockEntityRenderState.direction,
        shulkerBoxBlockEntityRenderState.progress,
        shulkerBoxBlockEntityRenderState.breakProgress,
        spriteIdentifier,
        0);
  }

  public void submit(
      PoseStack matrixStack,
      SubmitNodeCollector orderedRenderCommandQueue,
      int light,
      int overlay,
      Direction facing,
      float openness,
      @Nullable ModelFeatureRenderer.CrumblingOverlay crumblingOverlayCommand,
      Material spriteIdentifier,
      int i) {
    matrixStack.pushPose();
    this.setTransforms(matrixStack, facing, openness);
    RenderType renderLayer = spriteIdentifier.renderType(this.model::renderType);
    TextureAtlasSprite sprite = this.spriteHolder.get(spriteIdentifier);
    orderedRenderCommandQueue.submitModel(
        this.model,
        openness,
        matrixStack,
        renderLayer,
        light,
        overlay,
        -1,
        sprite,
        i,
        crumblingOverlayCommand);
    matrixStack.popPose();
  }

  private void setTransforms(PoseStack matrixStack, Direction facing, float openness) {
    matrixStack.translate(0.5F, 0.5F, 0.5F);
    float f = 0.9995F;
    matrixStack.scale(f, f, f);
    matrixStack.mulPose(facing.getRotation());
    matrixStack.scale(1.0F, -1.0F, -1.0F);
    matrixStack.translate(0.0F, -1.0F, 0.0F);
    this.model.setupAnim(openness);
  }

  public void collectVertices(Direction facing, float openness, Consumer<Vector3fc> consumer) {
    PoseStack matrixStack = new PoseStack();
    this.setTransforms(matrixStack, facing, openness);
    this.model.root().getExtentsForGui(matrixStack, consumer);
  }

  @Environment(EnvType.CLIENT)
  static class ShulkerBoxBlockModel extends Model<Float> {
    private final ModelPart lid;

    public ShulkerBoxBlockModel(ModelPart root) {
      super(root, RenderTypes::entityCutoutNoCull);
      this.lid = root.getChild("lid");
    }

    @Override
    public void setupAnim(Float openness) {
      super.setupAnim(openness);
      this.lid.setPos(0.0F, 24.0F - openness * 0.5F * 16.0F, 0.0F);
      this.lid.yRot = 270.0F * openness * (float) (Math.PI / 180.0);
    }
  }
}
