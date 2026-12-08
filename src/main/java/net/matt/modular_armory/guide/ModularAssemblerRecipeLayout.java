package net.matt.modular_armory.guide;

import guideme.document.LytRect;
import guideme.document.block.LytBlock;
import guideme.document.block.LytHBox;
import guideme.document.block.LytSlot;
import guideme.document.block.recipes.LytStandardRecipeBox;
import guideme.layout.LayoutContext;
import guideme.render.RenderContext;
import net.matt.modular_armory.block.ModBlocks;
import net.matt.modular_armory.compat.ModularAssemblerRecipeCategory;
import net.matt.modular_armory.recipe.ModularAssemblerRecipe;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.util.Unit;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;

import java.util.List;

public class ModularAssemblerRecipeLayout {
    private static final int WIDTH = 98;
    private static final int HEIGHT = 44;

    public static LytBlock create(RecipeHolder<ModularAssemblerRecipe> holder) {
        ModularAssemblerRecipe recipe = holder.value();
        List<ItemStack> bonusInputs = recipe.bonusInputs();
        ItemStack output = recipe.output();

        ItemStack plateCopy = recipe.inputPlate().copy();
        plateCopy.set(DataComponents.HIDE_ADDITIONAL_TOOLTIP, Unit.INSTANCE);
        LytSlot plateSlot = new LytSlot(plateCopy);

        LytSlot bonusSlot1 = new LytSlot(bonusInputs.isEmpty() ? ItemStack.EMPTY : bonusInputs.get(0));
        LytSlot bonusSlot2 = new LytSlot(bonusInputs.size() > 1 ? bonusInputs.get(1) : ItemStack.EMPTY);

        LytSlot outputSlot = new LytSlot(output) {
            // To avoid rendering the slot
            @Override
            public void render(RenderContext context) {
                context.guiGraphics().renderItem(output, bounds.x() + 1, bounds.y() + 1);
                context.guiGraphics().renderItemDecorations(
                        Minecraft.getInstance().font,
                        output,
                        bounds.x() + 1,
                        bounds.y() + 1
                );
            }
        };

        LytHBox customBody = new LytHBox() {
            {
                append(plateSlot);
                append(bonusSlot1);
                append(bonusSlot2);
                append(outputSlot);
            }

            @Override
            protected LytRect computeBoxLayout(LayoutContext context, int x, int y, int availableWidth) {
                plateSlot.layout(context, x + 13, y + 4, availableWidth);
                bonusSlot1.layout(context, x + 4, y + 22, availableWidth);
                bonusSlot2.layout(context, x + 22, y + 22, availableWidth);
                outputSlot.layout(context, x + 72, y + 12, availableWidth);
                return new LytRect(x, y, WIDTH, HEIGHT);
            }

            @Override
            public void render(RenderContext context) {
                context.guiGraphics().blit(
                        ModularAssemblerRecipeCategory.TEXTURE,
                        bounds.x(), bounds.y(),
                        0, 0,
                        WIDTH, HEIGHT,
                        WIDTH, HEIGHT
                );
                super.render(context);
            }
        };

        return LytStandardRecipeBox.builder()
                .icon(ModBlocks.MODULAR_ASSEMBLER.get())
                .title(ModBlocks.MODULAR_ASSEMBLER.get().getName().getString())
                .customBody(customBody)
                .build(holder);
    }
}
