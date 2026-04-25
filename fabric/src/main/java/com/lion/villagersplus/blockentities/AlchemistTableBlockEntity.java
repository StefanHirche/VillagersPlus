package com.lion.villagersplus.blockentities;

import com.lion.villagersplus.VillagersPlus;
import com.lion.villagersplus.blocks.AlchemistTableBlock;
import com.lion.villagersplus.menu.AlchemistTableMenu;
import com.lion.villagersplus.init.VPBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.WorldlyContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.Potion;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

public class AlchemistTableBlockEntity extends BaseContainerBlockEntity implements WorldlyContainer {
    private static final int[] TOP_SLOTS = new int[]{3};
    private static final int[] BOTTOM_SLOTS = new int[]{0, 1, 2, 3};
    private static final int[] SIDE_SLOTS = new int[]{0, 1, 2, 4};
    private static final Component DEFAULT_NAME = Component.translatable("container.alchemist_table");

    private NonNullList<ItemStack> inventory;
    private boolean[] slotsEmptyLastTick;
    private net.minecraft.world.item.Item itemBrewing;
    int brewTime;
    int fuel;
    protected final ContainerData propertyDelegate;

    public AlchemistTableBlockEntity(BlockPos pos, BlockState state) {
        super(VPBlockEntities.ALCHEMIST_TABLE_BLOCK_ENTITY.get(), pos, state);
        this.inventory = NonNullList.withSize(5, ItemStack.EMPTY);
        this.propertyDelegate = new ContainerData() {
            @Override
            public int get(int index) {
                return switch (index) {
                    case 0 -> AlchemistTableBlockEntity.this.brewTime;
                    case 1 -> AlchemistTableBlockEntity.this.fuel;
                    default -> 0;
                };
            }

            @Override
            public void set(int index, int value) {
                switch (index) {
                    case 0 -> AlchemistTableBlockEntity.this.brewTime = value;
                    case 1 -> AlchemistTableBlockEntity.this.fuel = value;
                }
            }

            @Override
            public int getCount() {
                return 2;
            }
        };
    }

    @Override
    protected Component getDefaultName() {
        return DEFAULT_NAME;
    }

    @Override
    public int getContainerSize() {
        return this.inventory.size();
    }

    @Override
    protected NonNullList<ItemStack> getItems() {
        return this.inventory;
    }

    @Override
    protected void setItems(NonNullList<ItemStack> items) {
        this.inventory = items;
    }

    public static void tick(Level level, BlockPos pos, BlockState state, AlchemistTableBlockEntity blockEntity) {
        ItemStack itemStack = blockEntity.inventory.get(4);
        if (blockEntity.fuel <= 0 && itemStack.is(Items.GUNPOWDER)) {
            blockEntity.fuel = 20;
            itemStack.shrink(1);
            setChanged(level, pos, state);
        }

        if (blockEntity.fuel <= 0) {
            state = state.setValue(AlchemistTableBlock.HAS_FUEL, false);
        } else {
            state = state.setValue(AlchemistTableBlock.HAS_FUEL, true);
        }

        boolean bl = canCraft(blockEntity.inventory);
        boolean bl2 = blockEntity.brewTime > 0;
        ItemStack itemStack2 = blockEntity.inventory.get(3);

        if (!itemStack2.isEmpty()) {
            state = state.setValue(AlchemistTableBlock.BOTTLE_PROPERTIES[3], true);
        } else {
            state = state.setValue(AlchemistTableBlock.BOTTLE_PROPERTIES[3], false);
        }

        if (bl2) {
            --blockEntity.brewTime;
            boolean bl3 = blockEntity.brewTime == 0;
            state = state.setValue(AlchemistTableBlock.IS_BREWING, true);
            if (level.getRandom().nextInt(8) == 0) {
                level.playSound(null, pos, SoundEvents.FIRE_AMBIENT, SoundSource.BLOCKS, 0.5F, 0.5F);
            }

            if (bl3 && bl) {
                craft(level, pos, blockEntity.inventory);
                setChanged(level, pos, state);
            } else if (!bl || !itemStack2.is(blockEntity.itemBrewing)) {
                blockEntity.brewTime = 0;
                setChanged(level, pos, state);
            }
        } else if (bl && blockEntity.fuel > 0) {
            blockEntity.fuel -= 20;
            blockEntity.brewTime = 400;
            blockEntity.itemBrewing = itemStack2.getItem();
            setChanged(level, pos, state);
        }

        if (blockEntity.brewTime <= 0) {
            state = state.setValue(AlchemistTableBlock.IS_BREWING, false);
        }

        level.setBlock(pos, state, 2);

        boolean[] bls = blockEntity.getSlotsEmpty();
        if (!Arrays.equals(bls, blockEntity.slotsEmptyLastTick)) {
            blockEntity.slotsEmptyLastTick = bls;
            BlockState blockState = state;
            if (!(state.getBlock() instanceof AlchemistTableBlock)) {
                return;
            }

            for (int i = 0; i < AlchemistTableBlock.BOTTLE_PROPERTIES.length - 1; ++i) {
                blockState = blockState.setValue(AlchemistTableBlock.BOTTLE_PROPERTIES[i], bls[i]);
            }

            level.setBlock(pos, blockState, 2);
        }
    }

    private boolean[] getSlotsEmpty() {
        boolean[] bls = new boolean[3];
        for (int i = 0; i < 3; ++i) {
            if (!this.inventory.get(i).isEmpty()) {
                bls[i] = true;
            }
        }
        return bls;
    }

    private static boolean canCraft(NonNullList<ItemStack> slots) {
        ItemStack itemStack = slots.get(3);
        if (itemStack.isEmpty()) {
            return false;
        } else if (!(itemStack.is(Items.LINGERING_POTION) || itemStack.is(Items.SPLASH_POTION) || itemStack.is(Items.POTION))) {
            return false;
        } else {
            for (int i = 0; i < 3; ++i) {
                ItemStack itemStack2 = slots.get(i);
                if (!itemStack2.isEmpty() /*&& BrewingRecipeRegistry.hasRecipe(itemStack2, itemStack)*/) {
                    return true;
                }
            }
            return false;
        }
    }

    /**
     * NOTE (26.1.2 port): The 1.20.1 version of this method built random potions via
     * {@code PotionUtil.setPotion(...)}. The Potion API moved to data components in
     * 1.20.5+; building a random potion now requires resolving a {@code Holder<Potion>}
     * and using {@code DataComponents.POTION_CONTENTS}. Reimplementing that is outside
     * the BlockEntity port scope, so for now this method only handles the explosion
     * branch and consumes the ingredient. Random-potion generation needs to be redesigned.
     */
    private static void craft(Level level, BlockPos pos, NonNullList<ItemStack> slots) {
        ItemStack itemStack = slots.get(3);

        int explosionChance = 0;
        if (VillagersPlus.CONFIG.can_explode) {
            explosionChance = level.getRandom().nextInt(VillagersPlus.CONFIG.explosion_chance);
        }

        if (explosionChance == 0) {
            // 26.1.2: typed potions via DataComponents.POTION_CONTENTS.
            // Pick a random Holder<Potion> from the registry on the server side.
            java.util.List<Holder.Reference<Potion>> potions = level.registryAccess()
                    .lookupOrThrow(Registries.POTION)
                    .listElements()
                    .toList();
            for (int i = 0; i < 3; ++i) {
                if (!slots.get(i).isEmpty() && !potions.isEmpty()) {
                    Holder<Potion> randomPotion = potions.get(level.getRandom().nextInt(potions.size()));
                    ItemStack out = new ItemStack(level.getRandom().nextBoolean() ? Items.SPLASH_POTION : Items.POTION);
                    out.set(DataComponents.POTION_CONTENTS, new PotionContents(randomPotion));
                    slots.set(i, out);
                }
            }
        } else {
            level.explode(null, pos.getX(), pos.getY(), pos.getZ(), 3.0F, Level.ExplosionInteraction.NONE);
            slots.set(0, ItemStack.EMPTY);
            slots.set(1, ItemStack.EMPTY);
            slots.set(2, ItemStack.EMPTY);
            slots.set(4, ItemStack.EMPTY);
        }

        itemStack.shrink(1);
        slots.set(3, itemStack);
        level.levelEvent(1035, pos, 0);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        this.inventory = NonNullList.withSize(this.getContainerSize(), ItemStack.EMPTY);
        ContainerHelper.loadAllItems(input, this.inventory);
        this.brewTime = input.getShortOr("BrewTime", (short) 0);
        this.fuel = input.getByteOr("Fuel", (byte) 0);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putShort("BrewTime", (short) this.brewTime);
        ContainerHelper.saveAllItems(output, this.inventory);
        output.putByte("Fuel", (byte) this.fuel);
    }

    @Override
    public boolean canPlaceItem(int slot, ItemStack stack) {
        if (slot == 3) {
            return stack.is(Items.POTION) || stack.is(Items.SPLASH_POTION) || stack.is(Items.LINGERING_POTION) || stack.is(Items.GLASS_BOTTLE);
        } else if (slot == 4) { // fuel
            return stack.is(Items.GUNPOWDER);
        } else {
            return stack.is(Items.GLASS_BOTTLE) && this.getItem(slot).isEmpty();
        }
    }

    @Override
    public int[] getSlotsForFace(Direction side) {
        if (side == Direction.UP) {
            return TOP_SLOTS;
        } else {
            return side == Direction.DOWN ? BOTTOM_SLOTS : SIDE_SLOTS;
        }
    }

    @Override
    public boolean canPlaceItemThroughFace(int slot, ItemStack stack, @Nullable Direction dir) {
        return this.canPlaceItem(slot, stack);
    }

    @Override
    public boolean canTakeItemThroughFace(int slot, ItemStack stack, Direction dir) {
        return slot != 3 || stack.is(Items.GLASS_BOTTLE);
    }

    @Override
    protected AbstractContainerMenu createMenu(int syncId, Inventory playerInventory) {
        return new AlchemistTableMenu(syncId, playerInventory, this, this.propertyDelegate);
    }
}
