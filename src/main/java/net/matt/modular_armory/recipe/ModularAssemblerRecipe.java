package net.matt.modular_armory.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

import java.util.List;

public record ModularAssemblerRecipe(ItemStack inputPlate, List<ItemStack> bonusInputs, ItemStack output) implements Recipe<ModularAssemblerRecipeInput> {
    @Override
    public NonNullList<Ingredient> getIngredients() {
        NonNullList<Ingredient> list = NonNullList.create();
        list.add(Ingredient.of(inputPlate));
        for (ItemStack bonus : bonusInputs) {
            list.add(Ingredient.of(bonus));
        }
        return list;
    }

    @Override
    public boolean matches(ModularAssemblerRecipeInput pInput, Level pLevel) {
        if(pLevel.isClientSide()) {
            return false;
        }

        return Ingredient.of(inputPlate).test(pInput.getItem(0));
    }

    @Override
    public ItemStack assemble(ModularAssemblerRecipeInput modularAssemblerRecipeInput, HolderLookup.Provider provider) {
        return output.copy();
    }

    @Override
    public boolean canCraftInDimensions(int i, int i1) {
        return true;
    }

    @Override
    public ItemStack getResultItem(HolderLookup.Provider provider) {
        return output;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ModRecipes.MODULAR_ASSEMBLER_SERIALIZER.get();
    }

    @Override
    public RecipeType<?> getType() {
        return ModRecipes.MODULAR_ASSEMBLER_TYPE.get();
    }

    public static class Serializer implements RecipeSerializer<ModularAssemblerRecipe> {
        public static final MapCodec<ModularAssemblerRecipe> CODEC = RecordCodecBuilder.mapCodec(inst -> inst.group(
                ItemStack.CODEC.fieldOf("plate").forGetter(ModularAssemblerRecipe::inputPlate),
                ItemStack.CODEC.listOf().optionalFieldOf("bonusItems", List.of()).forGetter(ModularAssemblerRecipe::bonusInputs),
                ItemStack.CODEC.fieldOf("result").forGetter(ModularAssemblerRecipe::output)
        ).apply(inst, ModularAssemblerRecipe::new));

        public static final StreamCodec<RegistryFriendlyByteBuf, ModularAssemblerRecipe> STREAM_CODEC = StreamCodec.composite(
                ItemStack.STREAM_CODEC, ModularAssemblerRecipe::inputPlate,
                ItemStack.STREAM_CODEC.apply(ByteBufCodecs.list()), ModularAssemblerRecipe::bonusInputs,
                ItemStack.STREAM_CODEC, ModularAssemblerRecipe::output,
                ModularAssemblerRecipe::new
        );

        @Override
        public MapCodec<ModularAssemblerRecipe> codec() {
            return CODEC;
        }

        @Override
        public StreamCodec<RegistryFriendlyByteBuf, ModularAssemblerRecipe> streamCodec() {
            return STREAM_CODEC;
        }
    }
}
