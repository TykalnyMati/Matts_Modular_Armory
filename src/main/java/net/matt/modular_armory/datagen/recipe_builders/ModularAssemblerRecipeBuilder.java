package net.matt.modular_armory.datagen.recipe_builders;

import net.matt.modular_armory.recipe.ModularAssemblerRecipe;
import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementRequirements;
import net.minecraft.advancements.AdvancementRewards;
import net.minecraft.advancements.Criterion;
import net.minecraft.advancements.critereon.RecipeUnlockedTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.recipes.RecipeBuilder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

public class ModularAssemblerRecipeBuilder implements RecipeBuilder {
    private final ItemStack inputPlate;
    private final List<ItemStack> bonusInputs = new ArrayList<>();
    private final ItemStack result;
    private final Advancement.Builder advancement = Advancement.Builder.recipeAdvancement();

    private ModularAssemblerRecipeBuilder(ItemStack inputPlate, ItemStack result) {
        this.inputPlate = inputPlate;
        this.result = result;
    }

    public static ModularAssemblerRecipeBuilder assembling(ItemLike plate, int plateCount, ItemLike result) {
        return new ModularAssemblerRecipeBuilder(new ItemStack(plate, plateCount), new ItemStack(result, 1));
    }

    public static ModularAssemblerRecipeBuilder assembling(ItemStack plate, ItemStack result) {
        return new ModularAssemblerRecipeBuilder(plate.copy(), result.copy());
    }

    public ModularAssemblerRecipeBuilder bonus(ItemLike item, int count) {
        this.bonusInputs.add(new ItemStack(item, count));
        return this;
    }

    public ModularAssemblerRecipeBuilder bonus(ItemLike item) {
        this.bonusInputs.add(new ItemStack(item, 1));
        return this;
    }

    public ModularAssemblerRecipeBuilder bonus(ItemStack stack) {
        this.bonusInputs.add(stack.copy());
        return this;
    }

    @Override
    public RecipeBuilder unlockedBy(String name, Criterion<?> criterion) {
        this.advancement.addCriterion(name, criterion);
        return this;
    }

    @Override
    public RecipeBuilder group(@Nullable String group) {
        return this;
    }

    @Override
    public Item getResult() {
        return result.getItem();
    }

    @Override
    public void save(RecipeOutput recipeOutput) {
        ResourceLocation itemKey = BuiltInRegistries.ITEM.getKey(this.result.getItem());
        ResourceLocation recipeId = ResourceLocation.fromNamespaceAndPath(
                itemKey.getNamespace(),
                "modular_assembler/" + itemKey.getPath() + "_from_modular_assembler"
        );
        this.save(recipeOutput, recipeId);
    }

    @Override
    public void save(RecipeOutput recipeOutput, ResourceLocation id) {
        Advancement.Builder advancementBuilder = this.advancement
                .addCriterion("has_the_recipe", RecipeUnlockedTrigger.unlocked(id))
                .rewards(AdvancementRewards.Builder.recipe(id))
                .requirements(AdvancementRequirements.Strategy.OR);

        ModularAssemblerRecipe recipe = new ModularAssemblerRecipe(inputPlate, List.copyOf(bonusInputs), result);
        recipeOutput.accept(id, recipe, advancementBuilder.build(ResourceLocation.fromNamespaceAndPath(id.getNamespace(), "recipes/" + id.getPath())));
    }
}
