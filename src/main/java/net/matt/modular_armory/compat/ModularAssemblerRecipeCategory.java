package net.matt.modular_armory.compat;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.IRecipeCategory;
import net.matt.modular_armory.MattsModularArmory;
import net.matt.modular_armory.block.ModBlocks;
import net.matt.modular_armory.recipe.ModularAssemblerRecipe;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class ModularAssemblerRecipeCategory implements IRecipeCategory<ModularAssemblerRecipe> {
    public static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(MattsModularArmory.MOD_ID, "modular_assembler");
    public static final ResourceLocation TEXTURE = ResourceLocation.fromNamespaceAndPath(MattsModularArmory.MOD_ID, "textures/gui/container/modular_assembler/modular_assembler_jei_gui.png");

    public static final RecipeType<ModularAssemblerRecipe> MODULAR_ASSEMBLER_RECIPE_RECIPE_TYPE = new RecipeType<>(UID, ModularAssemblerRecipe.class);

    private static final int TEXTURE_WIDTH = 98;
    private static final int TEXTURE_HEIGHT = 44;

    private final IDrawable background;
    private final IDrawable icon;

    public ModularAssemblerRecipeCategory(IGuiHelper helper) {
        this.background = helper.drawableBuilder(TEXTURE, 0, 0, TEXTURE_WIDTH, TEXTURE_HEIGHT)
                .setTextureSize(TEXTURE_WIDTH, TEXTURE_HEIGHT)
                .build();

        this.icon = helper.createDrawableIngredient(VanillaTypes.ITEM_STACK, new ItemStack(ModBlocks.MODULAR_ASSEMBLER.get()));
    }

    @Override
    public RecipeType<ModularAssemblerRecipe> getRecipeType() {
        return MODULAR_ASSEMBLER_RECIPE_RECIPE_TYPE;
    }

    @Override
    public Component getTitle() {
        return Component.translatable("block.mattsmodulararmory.modular_assembler");
    }

    @Override
    public @Nullable IDrawable getIcon() {
        return icon;
    }

    // Fix for deprecated getBackground()
    @Override
    public int getWidth() {
        return this.background.getWidth();
    }

    @Override
    public int getHeight() {
        return this.background.getHeight();
    }

    @Override
    public void draw(ModularAssemblerRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphics guiGraphics, double mouseX, double mouseY) {
        this.background.draw(guiGraphics, 0, 0);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder iRecipeLayoutBuilder, ModularAssemblerRecipe modularAssemblerRecipe, IFocusGroup iFocusGroup) {
        // Plate input
        iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.INPUT, 14, 5).addItemStack(modularAssemblerRecipe.inputPlate());

        // Left bonus
        IRecipeSlotBuilder bonusSlot1 = iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.INPUT, 5, 23);
        // Right bonus
        IRecipeSlotBuilder bonusSlot2 = iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.INPUT, 23, 23);

        // Adding items to bonus slots
        List<ItemStack> bonusInputs = modularAssemblerRecipe.bonusInputs();
        if (!bonusInputs.isEmpty()) {
            bonusSlot1.addItemStack(bonusInputs.get(0));
        }
        if (bonusInputs.size() > 1) {
            bonusSlot2.addItemStack(bonusInputs.get(1));
        }

        // Result
        iRecipeLayoutBuilder.addSlot(RecipeIngredientRole.OUTPUT, 73, 13).addItemStack(modularAssemblerRecipe.getResultItem(null));
    }
}
