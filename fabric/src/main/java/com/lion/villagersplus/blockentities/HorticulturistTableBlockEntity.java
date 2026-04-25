package com.lion.villagersplus.blockentities;

import com.lion.villagersplus.init.VPBlockEntities;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Container;
import net.minecraft.world.SidedInventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.packet.s2c.play.BlockEntityUpdateS2CPacket;
import net.minecraft.util.collection.DefaultedList;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.jetbrains.annotations.Nullable;

import java.util.Iterator;

public class HorticulturistTableBlockEntity extends BlockEntity implements Inventory, SidedInventory {
    private DefaultedList<ItemStack> inventory;
    private static final int[] SLOTS = new int[]{0, 1, 2, 3};

    public HorticulturistTableBlockEntity(BlockPos pos, BlockState state) {
        super(VPBlockEntities.HORTICULTURIST_TABLE_BLOCK_ENTITY.get(), pos, state);
        this.inventory = DefaultedList.ofSize(4, ItemStack.EMPTY);
    }

    public int size() {
        return this.inventory.size();
    }

    public CompoundTag toInitialChunkDataNbt() {
        CompoundTag nbtCompound = new CompoundTag();
        ContainerHelper.writeNbt(nbtCompound, this.inventory, true);
        return nbtCompound;
    }

    public boolean insertFlower(ItemStack flower, int slot) {
        ItemStack itemStack = (ItemStack)this.inventory.get(slot);
        if (itemStack.isEmpty()) {
            this.inventory.set(slot, flower.split(1));
            this.updateListeners();
            return true;
        }
        return false;
    }

    public DefaultedList<ItemStack> getInventory() {
        return inventory;
    }

    public boolean isEmpty() {
        Iterator var1 = this.inventory.iterator();

        ItemStack itemStack;
        do {
            if (!var1.hasNext()) {
                return true;
            }

            itemStack = (ItemStack)var1.next();
        } while(itemStack.isEmpty());

        return false;
    }

    private void updateListeners() {
        this.markDirty();
        this.getWorld().updateListeners(this.getPos(), this.getCachedState(), this.getCachedState(), 3);
    }

    public BlockEntityUpdateS2CPacket toUpdatePacket() {
        return BlockEntityUpdateS2CPacket.create(this);
    }

    public void readNbt(CompoundTag nbt) {
        super.readNbt(nbt);
        this.inventory = DefaultedList.ofSize(this.size(), ItemStack.EMPTY);
        ContainerHelper.readNbt(nbt, this.inventory);
    }

    protected void writeNbt(CompoundTag nbt) {
        super.writeNbt(nbt);
        ContainerHelper.writeNbt(nbt, this.inventory);
    }

    public ItemStack getStack(int slot) {
        return slot >= 0 && slot < this.inventory.size() ? (ItemStack)this.inventory.get(slot) : ItemStack.EMPTY;
    }

    public ItemStack removeStack(int slot, int amount) {
        return ContainerHelper.splitStack(this.inventory, slot, amount);
    }

    public ItemStack removeStack(int slot) {
        return ContainerHelper.removeStack(this.inventory, slot);
    }

    public void setStack(int slot, ItemStack stack) {
        if (slot >= 0 && slot < this.inventory.size()) {
            this.inventory.set(slot, stack);
        }
    }

    public boolean canPlayerUse(Player player) {
        if (this.world.getBlockEntity(this.pos) != this) {
            return false;
        } else {
            return !(player.squaredDistanceTo((double)this.pos.getX() + 0.5D, (double)this.pos.getY() + 0.5D, (double)this.pos.getZ() + 0.5D) > 64.0D);
        }
    }

    public void clear() {
        this.inventory.clear();
    }

    public int[] getAvailableSlots(Direction side) {
        return SLOTS;
    }

    public boolean canInsert(int slot, ItemStack stack, @Nullable Direction dir) {
        return this.isValid(slot, stack);
    }

    public boolean canExtract(int slot, ItemStack stack, Direction dir) {
        return false;
    }
}
