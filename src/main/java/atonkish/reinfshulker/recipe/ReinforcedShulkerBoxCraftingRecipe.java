package atonkish.reinfshulker.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.core.HolderLookup;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingBookCategory;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

public class ReinforcedShulkerBoxCraftingRecipe extends ShapedRecipe {
  final ShapedRecipePattern raw;
  final ItemStack result;

  public ReinforcedShulkerBoxCraftingRecipe(
      String group,
      CraftingBookCategory category,
      ShapedRecipePattern raw,
      ItemStack result,
      boolean showNotification) {
    super(group, category, raw, result, showNotification);
    this.raw = raw;
    this.result = result;
  }

  public ReinforcedShulkerBoxCraftingRecipe(
      String group, CraftingBookCategory category, ShapedRecipePattern raw, ItemStack result) {
    this(group, category, raw, result, true);
  }

  @Override
  public RecipeSerializer<? extends ShapedRecipe> getSerializer() {
    return ModRecipeSerializer.REINFORCED_SHULKER_BOX;
  }

  private ShapedRecipePattern getRaw() {
    return this.raw;
  }

  private ItemStack getResult() {
    return this.result;
  }

  @Override
  public ItemStack assemble(
      CraftingInput craftingRecipeInput, HolderLookup.Provider wrapperLookup) {
    Item item = this.getResult().copy().getItem();
    ItemStack itemStack = craftingRecipeInput.getItem(4);
    return itemStack.transmuteCopy(item, 1);
  }

  public static class Serializer implements RecipeSerializer<ReinforcedShulkerBoxCraftingRecipe> {
    public static final MapCodec<ReinforcedShulkerBoxCraftingRecipe> CODEC =
        RecordCodecBuilder.mapCodec(
            (instance) -> {
              return instance
                  .group(
                      Codec.STRING
                          .optionalFieldOf("group", "")
                          .forGetter(
                              (recipe) -> {
                                return recipe.group();
                              }),
                      CraftingBookCategory.CODEC
                          .fieldOf("category")
                          .orElse(CraftingBookCategory.MISC)
                          .forGetter(
                              (recipe) -> {
                                return recipe.category();
                              }),
                      ShapedRecipePattern.MAP_CODEC.forGetter(
                          (recipe) -> {
                            return recipe.getRaw();
                          }),
                      ItemStack.STRICT_CODEC
                          .fieldOf("result")
                          .forGetter(
                              (recipe) -> {
                                return recipe.getResult();
                              }),
                      Codec.BOOL
                          .optionalFieldOf("show_notification", true)
                          .forGetter(
                              (recipe) -> {
                                return recipe.showNotification();
                              }))
                  .apply(instance, ReinforcedShulkerBoxCraftingRecipe::new);
            });
    public static final StreamCodec<RegistryFriendlyByteBuf, ReinforcedShulkerBoxCraftingRecipe>
        PACKET_CODEC =
            StreamCodec.of(
                atonkish.reinfshulker.recipe.ReinforcedShulkerBoxCraftingRecipe.Serializer::write,
                atonkish.reinfshulker.recipe.ReinforcedShulkerBoxCraftingRecipe.Serializer::read);

    public Serializer() {}

    public MapCodec<ReinforcedShulkerBoxCraftingRecipe> codec() {
      return CODEC;
    }

    public StreamCodec<RegistryFriendlyByteBuf, ReinforcedShulkerBoxCraftingRecipe> streamCodec() {
      return PACKET_CODEC;
    }

    private static ReinforcedShulkerBoxCraftingRecipe read(RegistryFriendlyByteBuf buf) {
      String string = buf.readUtf();
      CraftingBookCategory craftingRecipeCategory =
          (CraftingBookCategory) buf.readEnum(CraftingBookCategory.class);
      ShapedRecipePattern rawShapedRecipe =
          (ShapedRecipePattern) ShapedRecipePattern.STREAM_CODEC.decode(buf);
      ItemStack itemStack = (ItemStack) ItemStack.STREAM_CODEC.decode(buf);
      boolean bl = buf.readBoolean();
      return new ReinforcedShulkerBoxCraftingRecipe(
          string, craftingRecipeCategory, rawShapedRecipe, itemStack, bl);
    }

    private static void write(
        RegistryFriendlyByteBuf buf, ReinforcedShulkerBoxCraftingRecipe recipe) {
      buf.writeUtf(recipe.group());
      buf.writeEnum(recipe.category());
      ShapedRecipePattern.STREAM_CODEC.encode(buf, recipe.getRaw());
      ItemStack.STREAM_CODEC.encode(buf, recipe.getResult());
      buf.writeBoolean(recipe.showNotification());
    }
  }
}
