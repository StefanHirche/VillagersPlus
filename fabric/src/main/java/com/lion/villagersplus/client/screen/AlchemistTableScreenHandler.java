package com.lion.villagersplus.client.screen;

import com.lion.villagersplus.init.VPScreens;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.potion.PotionUtil;
import net.minecraft.potion.Potions;
import net.minecraft.world.inventory.*;
import net.minecraft.world.inventory.Slot;

public class AlchemistTableScreenHandler extends AbstractContainerMenu {
    private final Inventory inventory;
    private final ContainerData propertyDelegate;
    private final Slot ingredientSlot;

    public AlchemistTableScreenHandler(int syncId, Inventory playerInventory) {
        this(syncId, playerInventory, new SimpleContainer(5), new ArrayPropertyDelegate(2));
    }

    public AlchemistTableScreenHandler(int syncId, Inventory playerInventory, Inventory inventory, ContainerData propertyDelegate) {
        super(VPScreens.ALCHEMIST_TABLE_SCREEN_HANDLER, syncId);
        checkSize(inventory, 5);
        checkDataCount(propertyDelegate, 2);
        this.inventory = inventory;
        this.propertyDelegate = propertyDelegate;
        this.addSlot(new AlchemistTableScreenHandler.PotionSlot(inventory, 0, 56, 51));
        this.addSlot(new AlchemistTableScreenHandler.PotionSlot(inventory, 1, 79, 58));
        this.addSlot(new AlchemistTableScreenHandler.PotionSlot(inventory, 2, 102, 51));
        this.ingredientSlot = this.addSlot(new AlchemistTableScreenHandler.IngredientSlot(inventory, 3, 79, 17));
        this.addSlot(new AlchemistTableScreenHandler.FuelSlot(inventory, 4, 17, 17));
        this.addProperties(propertyDelegate);

        int i;
        for(i = 0; i < 3; ++i) {
            for(int j = 0; j < 9; ++j) {
                this.addSlot(new Slot(playerInventory, j + i * 9 + 9, 8 + j * 18, 84 + i * 18));
            }
        }

        for(i = 0; i < 9; ++i) {
            this.addSlot(new Slot(playerInventory, i, 8 + i * 18, 142));
        }

    }

    public boolean canUse(Player player) {
        return this.inventory.canPlayerUse(player);
    }

    public ItemStack quickMove(Player player, int index) {
        ItemStack itemStack = ItemStack.EMPTY;
        Slot slot = (Slot)this.slots.get(index);
        if (slot != null && slot.hasStack()) {
            ItemStack itemStack2 = slot.getStack();
            itemStack = itemStack2.copy();
            if ((index < 0 || index > 2) && index != 3 && index != 4) {
                if (AlchemistTableScreenHandler.FuelSlot.matches(itemStack)) {
                    if (this.insertItem(itemStack2, 4, 5, false) || this.ingredientSlot.canInsert(itemStack2) && !this.insertItem(itemStack2, 3, 4, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.ingredientSlot.canInsert(itemStack2)) {
                    if (!this.insertItem(itemStack2, 3, 4, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (AlchemistTableScreenHandler.PotionSlot.matches(itemStack) && itemStack.getCount() == 1) {
                    if (!this.insertItem(itemStack2, 0, 3, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 5 && index < 32) {
                    if (!this.insertItem(itemStack2, 32, 41, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 32 && index < 41) {
                    if (!this.insertItem(itemStack2, 5, 32, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.insertItem(itemStack2, 5, 41, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.insertItem(itemStack2, 5, 41, true)) {
                    return ItemStack.EMPTY;
                }

                slot.onQuickTransfer(itemStack2, itemStack);
            }

            if (itemStack2.isEmpty()) {
                slot.setStack(ItemStack.EMPTY);
            } else {
                slot.markDirty();
            }

            if (itemStack2.getCount() == itemStack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTakeItem(player, itemStack2);
        }

        return itemStack;
    }

    public int getFuel() {
        return this.propertyDelegate.get(1);
    }

    public int getBrewTime() {
        return this.propertyDelegate.get(0);
    }

    static class PotionSlot extends Slot {
        public PotionSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        public boolean canInsert(ItemStack stack) {
            return matches(stack);
        }

        public int getMaxItemCount() {
            return 1;
        }

        /*
        public void onTakeItem(Player player, ItemStack stack) {
            Potion potion = PotionUtil.getPotion(stack);
            if (player instanceof ServerPlayer) {
                Criteria.BREWED_POTION.trigger((ServerPlayer)player, potion);
            }

            super.onTakeItem(player, stack);
        }
         */

        public static boolean matches(ItemStack stack) {
            return stack.isOf(Items.GLASS_BOTTLE) || stack.isOf(PotionUtil.setPotion(new ItemStack(Items.POTION), Potions.WATER).getItem());
        }
    }

    private static class IngredientSlot extends Slot {
        public IngredientSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        public boolean canInsert(ItemStack stack) {
            return matches(stack);
        }

        public int getMaxItemCount() {
            return 1;
        }

        public static boolean matches(ItemStack stack) {
            if (PotionUtil.getPotion(stack) == PotionUtil.getPotion(PotionUtil.setPotion(new ItemStack(Items.POTION), Potions.WATER))) {
                return false;
            }
            return stack.isOf(Items.POTION) || stack.isOf(Items.SPLASH_POTION) || stack.isOf(Items.LINGERING_POTION);
        }
    }

    private static class FuelSlot extends Slot {
        public FuelSlot(Inventory inventory, int i, int j, int k) {
            super(inventory, i, j, k);
        }

        public boolean canInsert(ItemStack stack) {
            return matches(stack);
        }

        public static boolean matches(ItemStack stack) {
            return stack.isOf(Items.GUNPOWDER);
        }

        public int getMaxItemCount() {
            return 64;
        }
    }
}

