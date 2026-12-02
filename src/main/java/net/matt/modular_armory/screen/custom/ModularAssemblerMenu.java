package net.matt.modular_armory.screen.custom;

import net.matt.modular_armory.block.ModBlocks;
import net.matt.modular_armory.items.ModItems;
import net.matt.modular_armory.recipe.ModRecipes;
import net.matt.modular_armory.recipe.ModularAssemblerRecipe;
import net.matt.modular_armory.recipe.ModularAssemblerRecipeInput;
import net.matt.modular_armory.screen.ModMenuTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.*;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public class ModularAssemblerMenu extends AbstractContainerMenu {
    private final ContainerLevelAccess access;
    private final DataSlot selectedRecipeIndex = DataSlot.standalone();
    private final Level level;

    final Slot plateInputSlot;
    final Slot bonusInputSlot1;
    final Slot bonusInputSlot2;
    final Slot resultSlot;

    private List<RecipeHolder<ModularAssemblerRecipe>> availableRecipes = new ArrayList<>();
    private ItemStack inputStack = ItemStack.EMPTY;
    long lastSoundTime;

    public final Container container = new SimpleContainer(3) {
        @Override
        public void setChanged() {
            super.setChanged();
            ModularAssemblerMenu.this.slotsChanged(this);

            ModularAssemblerMenu.this.slotUpdateListener.run();
        }
    };
    final ResultContainer resultContainer = new ResultContainer();

    public ModularAssemblerMenu(int pContainerId, Inventory pPlayerInventory, final ContainerLevelAccess pAccess) {
        super(ModMenuTypes.MODULAR_ASSEMBLER_MENU.get(), pContainerId);
        this.access = pAccess;
        this.level = pPlayerInventory.player.level();

        // INPUT SLOT
        this.plateInputSlot = this.addSlot(new Slot(this.container, 0, 20, 33));

        this.bonusInputSlot1 = this.addSlot(new Slot(this.container, 1, 20, 53));
        this.bonusInputSlot2 = this.addSlot(new Slot(this.container, 2, 20, 73));

        // RESULT SLOT
        this.resultSlot = this.addSlot(new Slot(this.resultContainer, 3, 143, 33) {
            @Override
            public boolean mayPlace(ItemStack pStack) { return false; }

            @Override
            public void onTake(Player pPlayer, ItemStack pStack) {
                pStack.onCraftedBy(pPlayer.level(), pPlayer, pStack.getCount());

                // Get custom cost
                RecipeHolder<ModularAssemblerRecipe> recipe = getSelectedRecipe();
                if (recipe != null) {
                    ModularAssemblerRecipe recipeVal = recipe.value();

                    // Consume plate
                    ModularAssemblerMenu.this.plateInputSlot.remove(recipeVal.inputPlate().getCount());

                    // Consume bonus items
                    for (ItemStack requiredBonus : recipeVal.bonusInputs()) {
                        consumeBonusInput(requiredBonus);
                    }
                }

                // Refreshing output
                ModularAssemblerMenu.this.setupResultSlot();

                pAccess.execute((level, pos) -> {
                    long time = level.getGameTime();
                    if (ModularAssemblerMenu.this.lastSoundTime != time) {
                        level.playSound(null, pos, SoundEvents.UI_STONECUTTER_TAKE_RESULT, SoundSource.BLOCKS, 1.0F, 1.0F);
                        ModularAssemblerMenu.this.lastSoundTime = time;
                    }
                });
                super.onTake(pPlayer, pStack);
            }
        });

        // Player Inventory Slots
        for(int i = 0; i < 3; ++i) {
            for(int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(pPlayerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }
        for(int k = 0; k < 9; ++k) {
            this.addSlot(new Slot(pPlayerInventory, k, 8 + k * 18, 142));
        }

        this.addDataSlot(this.selectedRecipeIndex);
    }

    public ModularAssemblerMenu(int pContainerId, Inventory pPlayerInventory, FriendlyByteBuf data) {
        this(pContainerId, pPlayerInventory, ContainerLevelAccess.NULL);
    }

    public List<ItemStack> getItemIngredientListAtIndex(int index) {
        if (index >= 0 && index < this.availableRecipes.size()) {
            ModularAssemblerRecipe recipe = this.availableRecipes.get(index).value();
            List<ItemStack> ingredientList = new ArrayList<>(List.of());
            ingredientList.add(recipe.inputPlate());

            if (!recipe.bonusInputs().isEmpty()) {
                ingredientList.addAll(recipe.bonusInputs());
            }

            return ingredientList;
        }
        return List.of();
    }

    @Override
    public void slotsChanged(Container pInventory) {
        ItemStack itemstack = this.plateInputSlot.getItem();
        if (!itemstack.is(this.inputStack.getItem())) {
            this.inputStack = itemstack.copy();
            this.setupRecipeList(itemstack);
        }

        this.setupResultSlot();
    }

    private void setupRecipeList(ItemStack pStack) {
        this.availableRecipes.clear();
        this.selectedRecipeIndex.set(-1);
        this.resultSlot.set(ItemStack.EMPTY);

        if (!pStack.isEmpty()) {
            this.availableRecipes = level.getRecipeManager()
                    .getAllRecipesFor(ModRecipes.MODULAR_ASSEMBLER_TYPE.get())
                    .stream()
                    .filter(recipe -> ItemStack.isSameItem(recipe.value().inputPlate(), pStack))
                    .sorted((a, b) -> Integer.compare(
                            getToolPriority(a.value().output().getItem()),
                            getToolPriority(b.value().output().getItem())
                    ))
                    .collect(Collectors.toList());
        }
    }

    // TODO change ordering to be in line with creative mode display
    private int getToolPriority(Item item) {
        String name = item.toString();
        if (name.contains("sword")) return 0;
        if (name.contains("pickaxe")) return 1;
        if (name.contains("axe") && !name.contains("pickaxe")) return 2; // Avoid "pickaxe" matching "axe"
        if (name.contains("shovel")) return 3;
        if (name.contains("hoe")) return 4;
        if (name.contains("helmet")) return 5;
        if (name.contains("chestplate")) return 6;
        if (name.contains("leggings")) return 7;
        if (name.contains("boots")) return 8;
        return 9; // Everything else
    }

    void setupResultSlot() {
        RecipeHolder<ModularAssemblerRecipe> recipe = getSelectedRecipe();
        if (recipe != null) {
            ModularAssemblerRecipe recipeVal = recipe.value();
            boolean hasEnoughPlates = this.plateInputSlot.getItem().getCount() >= recipeVal.inputPlate().getCount();

            if (hasEnoughPlates && hasMatchingBonusInputs(recipeVal.bonusInputs())) {
                this.resultSlot.set(recipeVal.output().copy());
            } else {
                this.resultSlot.set(ItemStack.EMPTY);
            }
        } else {
            this.resultSlot.set(ItemStack.EMPTY);
        }
        this.broadcastChanges();
    }

    private boolean hasMatchingBonusInputs(List<ItemStack> requiredBonuses) {
        ItemStack bonus1 = this.bonusInputSlot1.getItem();
        ItemStack bonus2 = this.bonusInputSlot2.getItem();

        if (requiredBonuses.isEmpty()) {
            return bonus1.isEmpty() && bonus2.isEmpty();
        }

        if (requiredBonuses.size() == 1) {
            ItemStack required = requiredBonuses.getFirst();
            boolean matchesSlot1 = bonus2.isEmpty()
                    && ItemStack.isSameItem(bonus1, required)
                    && bonus1.getCount() >= required.getCount();
            boolean matchesSlot2 = bonus1.isEmpty()
                    && ItemStack.isSameItem(bonus2, required)
                    && bonus2.getCount() >= required.getCount();
            return matchesSlot1 || matchesSlot2;
        }

        if (requiredBonuses.size() == 2) {
            ItemStack required0 = requiredBonuses.get(0);
            ItemStack required1 = requiredBonuses.get(1);

            boolean directOrder = ItemStack.isSameItem(bonus1, required0)
                    && bonus1.getCount() >= required0.getCount()
                    && ItemStack.isSameItem(bonus2, required1)
                    && bonus2.getCount() >= required1.getCount();

            boolean swappedOrder = ItemStack.isSameItem(bonus1, required1)
                    && bonus1.getCount() >= required1.getCount()
                    && ItemStack.isSameItem(bonus2, required0)
                    && bonus2.getCount() >= required0.getCount();

            return directOrder || swappedOrder;
        }

        return false;
    }

    private void consumeBonusInput(ItemStack required) {
        int remaining = required.getCount();

        ItemStack bonus1 = this.bonusInputSlot1.getItem();
        if (remaining > 0 && !bonus1.isEmpty() && ItemStack.isSameItem(bonus1, required)) {
            int toTake = Math.min(remaining, bonus1.getCount());
            this.bonusInputSlot1.remove(toTake);
            remaining -= toTake;
        }

        ItemStack bonus2 = this.bonusInputSlot2.getItem();
        if (remaining > 0 && !bonus2.isEmpty() && ItemStack.isSameItem(bonus2, required)) {
            int toTake = Math.min(remaining, bonus2.getCount());
            this.bonusInputSlot2.remove(toTake);
        }
    }

    private RecipeHolder<ModularAssemblerRecipe> getSelectedRecipe() {
        int index = this.selectedRecipeIndex.get();
        if (index >= 0 && index < this.availableRecipes.size()) {
            return this.availableRecipes.get(index);
        }
        return null;
    }

    @Override
    public boolean clickMenuButton(Player pPlayer, int pId) {
        if (pId >= 0 && pId < this.availableRecipes.size()) {
            this.selectedRecipeIndex.set(pId);
            this.setupResultSlot();
        }
        return true;
    }

    public int getSelectedRecipeIndex() {
        return this.selectedRecipeIndex.get();
    }

    public List<ItemStack> getAvailableItems() {
        return this.availableRecipes.stream()
                .map(recipe -> recipe.value().output())
                .collect(Collectors.toList());
    }

    public int getNumRecipes() {
        return this.availableRecipes.size();
    }

    public boolean hasInputItem() {
        return this.plateInputSlot.hasItem() && !this.availableRecipes.isEmpty();
    }

    @Override
    public boolean stillValid(Player pPlayer) {
        return stillValid(this.access, pPlayer, ModBlocks.MODULAR_ASSEMBLER.get());
    }

    @Override
    public ItemStack quickMoveStack(Player pPlayer, int pIndex) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(pIndex);
        if (slot != null && slot.hasItem()) {
            ItemStack itemstack1 = slot.getItem();
            Item item = itemstack1.getItem();
            itemstack = itemstack1.copy();

            // Moving from the Result Slot
            if (pIndex == 3) {
                item.onCraftedBy(itemstack1, pPlayer.level(), pPlayer);
                if (!this.moveItemStackTo(itemstack1, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickCraft(itemstack1, itemstack);
            }
            // Moving from the Input Slots
            else if (pIndex >= 0 && pIndex <= 2) {
                if (!this.moveItemStackTo(itemstack1, 4, 40, true)) {
                    return ItemStack.EMPTY;
                }
            }
            // Moving from player inventory
            else {
                // Check if the item is a valid plate for slot 0
                if (this.isValidPlate(itemstack1)) {
                    if (!this.moveItemStackTo(itemstack1, 0, 1, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                if (!this.isValidPlate(itemstack1)) {
                    if (!this.moveItemStackTo(itemstack1, 1, 3, false)) {
                        return ItemStack.EMPTY;
                    }
                }
                // Swap between Inventory and Hotbar
                else if (pIndex >= 4 && pIndex < 31) {
                    if (!this.moveItemStackTo(itemstack1, 31, 40, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (pIndex >= 31 && pIndex < 40 && !this.moveItemStackTo(itemstack1, 4, 31, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (itemstack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            }

            slot.setChanged();
            if (itemstack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(pPlayer, itemstack1);
            this.broadcastChanges();
        }

        return itemstack;
    }

    private Runnable slotUpdateListener = () -> {};

    public void registerUpdateListener(Runnable pListener) {
        this.slotUpdateListener = pListener;
    }

    private boolean isValidPlate(ItemStack itemstack) {
        Item item = itemstack.getItem();

        if (item == ModItems.BASIC_MODULAR_PLATE.get() ||
                item == ModItems.ADVANCED_MODULAR_PLATE.get() ||
                item == ModItems.ADAPTIVE_FLESH_PLATE.get() ||
                item == ModItems.BIORITE_PLATE.get()) {
            return true;
        }
        return false;
    }

    @Override
    public void removed(Player pPlayer) {
        super.removed(pPlayer);
        this.resultContainer.removeItemNoUpdate(1);
        this.access.execute((level, blockPos) -> this.clearContainer(pPlayer, this.container));
    }
}
