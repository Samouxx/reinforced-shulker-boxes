package atonkish.reinfshulker.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.ShapedRecipePattern;

public class ReinforcedShulkerBoxCraftingRecipe extends ShapedRecipe {
  // Same fields as the vanilla shaped recipe codecs in 26.x, built with this class instead
  public static final MapCodec<ReinforcedShulkerBoxCraftingRecipe> MAP_CODEC =
      RecordCodecBuilder.mapCodec(
          instance ->
              instance
                  .group(
                      Recipe.CommonInfo.MAP_CODEC.forGetter(recipe -> recipe.commonInfo),
                      CraftingRecipe.CraftingBookInfo.MAP_CODEC.forGetter(
                          recipe -> recipe.bookInfo),
                      ShapedRecipePattern.MAP_CODEC.forGetter(recipe -> recipe.raw),
                      ItemStackTemplate.CODEC.fieldOf("result").forGetter(recipe -> recipe.result))
                  .apply(instance, ReinforcedShulkerBoxCraftingRecipe::new));
  public static final StreamCodec<RegistryFriendlyByteBuf, ReinforcedShulkerBoxCraftingRecipe>
      STREAM_CODEC =
          StreamCodec.composite(
              Recipe.CommonInfo.STREAM_CODEC,
              recipe -> recipe.commonInfo,
              CraftingRecipe.CraftingBookInfo.STREAM_CODEC,
              recipe -> recipe.bookInfo,
              ShapedRecipePattern.STREAM_CODEC,
              recipe -> recipe.raw,
              ItemStackTemplate.STREAM_CODEC,
              recipe -> recipe.result,
              ReinforcedShulkerBoxCraftingRecipe::new);
  public static final RecipeSerializer<ReinforcedShulkerBoxCraftingRecipe> SERIALIZER =
      new RecipeSerializer<>(MAP_CODEC, STREAM_CODEC);

  final ShapedRecipePattern raw;
  final ItemStackTemplate result;

  public ReinforcedShulkerBoxCraftingRecipe(
      Recipe.CommonInfo commonInfo,
      CraftingRecipe.CraftingBookInfo bookInfo,
      ShapedRecipePattern raw,
      ItemStackTemplate result) {
    super(commonInfo, bookInfo, raw, result);
    this.raw = raw;
    this.result = result;
  }

  @Override
  @SuppressWarnings("unchecked")
  public RecipeSerializer<ShapedRecipe> getSerializer() {
    // RecipeSerializer is a final record in 26.x: the vanilla return type cannot be narrowed
    return (RecipeSerializer<ShapedRecipe>)
        (RecipeSerializer<?>) ModRecipeSerializer.REINFORCED_SHULKER_BOX;
  }

  @Override
  public ItemStack assemble(CraftingInput craftingRecipeInput) {
    // Keep the shulker box's contents and name: copy the center item into the reinforced box
    ItemStack itemStack = craftingRecipeInput.getItem(4);
    return itemStack.transmuteCopy(this.result.typeHolder().value(), 1);
  }
}
