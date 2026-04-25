package com.lion.villagersplus.menu;

import com.lion.villagersplus.init.VPScreens;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * Menu (formerly {@code AlchemistTableScreenHandler}) for the alchemist table.
 * Server-side authoritative, lives in main source set since it is referenced
 * by the block entity ({@link com.lion.villagersplus.blockentities.AlchemistTableBlockEntity}).
 *
 * <p>Port notes (1.20.1 → 26.1.2):
 * <ul>
 *   <li>{@code ScreenHandler} → {@link AbstractContainerMenu}</li>
 *   <li>Slot inventory parameter type is {@link Container} (was {@code Inventory})</li>
 *   <li>{@code PropertyDelegate} → {@link ContainerData}; {@code ArrayPropertyDelegate} → {@link SimpleContainerData}</li>
 *   <li>{@code checkSize}/{@code checkDataCount} → {@code checkContainerSize}/{@code checkContainerDataCount}</li>
 *   <li>{@code addProperties} → {@code addDataSlots}</li>
 *   <li>{@code canUse}/{@code quickMove} → {@code stillValid}/{@code quickMoveStack}</li>
 *   <li>{@code insertItem}/{@code canInsert} → {@code moveItemStackTo}/{@code mayPlace}</li>
 *   <li>{@code getStack}/{@code setStack}/{@code hasStack} → {@code getItem}/{@code setByPlayer}/{@code hasItem}</li>
 *   <li>{@code markDirty}/{@code onTakeItem}/{@code onQuickTransfer} → {@code setChanged}/{@code onTake}/{@code onQuickCraft}</li>
 *   <li>{@code getMaxItemCount} → {@code getMaxStackSize}</li>
 *   <li>The 1.20.1 player-inventory loops were replaced by
 *       {@link AbstractContainerMenu#addStandardInventorySlots}.</li>
 *   <li>{@code PotionUtil}/{@code Potions} are gone (data-component world). The
 *       Water-potion guard for the potion/ingredient slots has been dropped to
 *       match the simplified {@code AlchemistTableBlockEntity.craft} which also
 *       has TODOs for the new potion data-component API.</li>
 * </ul>
 */
public class AlchemistTableMenu extends AbstractContainerMenu {
    private final Container container;
    private final ContainerData data;
    private final Slot ingredientSlot;

    /** Client-side ctor used by {@code MenuType.create(int, Inventory)}. */
    public AlchemistTableMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(5), new SimpleContainerData(2));
    }

    /** Server-side ctor invoked from {@code AlchemistTableBlockEntity.createMenu}. */
    public AlchemistTableMenu(int containerId, Inventory playerInventory, Container container, ContainerData data) {
        super(VPScreens.ALCHEMIST_TABLE_MENU, containerId);
        checkContainerSize(container, 5);
        checkContainerDataCount(data, 2);
        this.container = container;
        this.data = data;
        this.addSlot(new PotionSlot(container, 0, 56, 51));
        this.addSlot(new PotionSlot(container, 1, 79, 58));
        this.addSlot(new PotionSlot(container, 2, 102, 51));
        this.ingredientSlot = this.addSlot(new IngredientSlot(container, 3, 79, 17));
        this.addSlot(new FuelSlot(container, 4, 17, 17));
        this.addDataSlots(data);
        this.addStandardInventorySlots(playerInventory, 8, 84);
    }

    @Override
    public boolean stillValid(Player player) {
        return this.container.stillValid(player);
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stack = slot.getItem();
            result = stack.copy();
            if ((index < 0 || index > 2) && index != 3 && index != 4) {
                if (FuelSlot.mayPlaceItem(stack)) {
                    if (this.moveItemStackTo(stack, 4, 5, false)
                            || this.ingredientSlot.mayPlace(stack) && !this.moveItemStackTo(stack, 3, 4, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (this.ingredientSlot.mayPlace(stack)) {
                    if (!this.moveItemStackTo(stack, 3, 4, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (PotionSlot.mayPlaceItem(stack) && stack.getCount() == 1) {
                    if (!this.moveItemStackTo(stack, 0, 3, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 5 && index < 32) {
                    if (!this.moveItemStackTo(stack, 32, 41, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (index >= 32 && index < 41) {
                    if (!this.moveItemStackTo(stack, 5, 32, false)) {
                        return ItemStack.EMPTY;
                    }
                } else if (!this.moveItemStackTo(stack, 5, 41, false)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItemStackTo(stack, 5, 41, true)) {
                    return ItemStack.EMPTY;
                }
                slot.onQuickCraft(stack, result);
            }

            if (stack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (stack.getCount() == result.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, stack);
        }

        return result;
    }

    public int getFuel() {
        return this.data.get(1);
    }

    public int getBrewTime() {
        return this.data.get(0);
    }

    static class PotionSlot extends Slot {
        public PotionSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return mayPlaceItem(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        // NOTE: 1.20.1 fired the BREWED_POTION criterion via PotionUtil.getPotion here.
        // That now requires the new Holder<Potion>/PotionContents data component.
        // Skipped during the port — see AlchemistTableBlockEntity.craft TODO.

        public static boolean mayPlaceItem(ItemStack stack) {
            // 1.20.1 also rejected explicit Water potions; PotionUtil is gone in 26.1.2,
            // so we accept any glass bottle or potion item. (Aligned with the simplified
            // BlockEntity.craft, which also no longer inspects potion contents.)
            return stack.is(Items.GLASS_BOTTLE) || stack.is(Items.POTION);
        }
    }

    private static class IngredientSlot extends Slot {
        public IngredientSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return mayPlaceItem(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 1;
        }

        public static boolean mayPlaceItem(ItemStack stack) {
            // 1.20.1 rejected Water-potion specifically via PotionUtil; that data lives
            // in the POTION_CONTENTS data component now. For the port, accept any potion
            // form — matches the placeholder craft() logic in AlchemistTableBlockEntity.
            return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION);
        }
    }

    private static class FuelSlot extends Slot {
        public FuelSlot(Container container, int slot, int x, int y) {
            super(container, slot, x, y);
        }

        @Override
        public boolean mayPlace(ItemStack stack) {
            return mayPlaceItem(stack);
        }

        @Override
        public int getMaxStackSize() {
            return 64;
        }

        public static boolean mayPlaceItem(ItemStack stack) {
            return stack.is(Items.GUNPOWDER);
        }
    }
}
