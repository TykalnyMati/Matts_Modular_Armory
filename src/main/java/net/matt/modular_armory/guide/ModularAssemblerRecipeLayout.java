package net.matt.modular_armory.guide;

import guideme.document.block.LytBlock;
import guideme.document.block.recipes.LytStandardRecipeBox;
import net.matt.modular_armory.block.ModBlocks;
import net.matt.modular_armory.recipe.ModularAssemblerRecipe;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.Arrays;

public class ModularAssemblerRecipeLayout {
    public static LytBlock create(RecipeHolder<ModularAssemblerRecipe> holder) {
        ModularAssemblerRecipe recipe = holder.value();

        // TODO change how it looks in the guidebook
        ItemStack copy = recipe.inputPlate().copy();
        copy.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
        Ingredient inputIngredient = Ingredient.of(copy);

        return LytStandardRecipeBox.builder()
                .icon(ModBlocks.MODULAR_ASSEMBLER.get())
                .title(ModBlocks.MODULAR_ASSEMBLER.get().getName().getString())
                .input(inputIngredient)
                .outputFromResultOf(holder)
                .build(holder);
    }
}
