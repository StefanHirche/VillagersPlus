package com.lion.villagersplus.blockentities;

import com.lion.villagersplus.VillagersPlus;
import com.lion.villagersplus.init.VPBlockEntities;
import net.minecraft.world.level.block.state.BlockState;

import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;

public class OccultistTableBlockEntity extends BlockEntity {
    private int levels = 0;
    private final int MAX_EXP_STORAGE = VillagersPlus.CONFIG.max_exp_amount;
    private final int AMOUNT = VillagersPlus.CONFIG.exp_amount;

    public OccultistTableBlockEntity(BlockPos pos, BlockState state) {
        super(VPBlockEntities.OCCULTIST_TABLE_BLOCK_ENTITY.get(), pos, state);
    }

    public int getLevels() {
        return levels;
    }

    public void interact(World world, Player player) {
        if (player.isSneaking()) {
            if (levels <= MAX_EXP_STORAGE - AMOUNT) {
                if (player.totalExperience < AMOUNT) {
                    if (!world.isClient()) {
                        this.levels += player.totalExperience;
                        player.addExperience(-(player.totalExperience));
                    }
                } else {
                    if (!world.isClient()) {
                        player.addExperience(-AMOUNT);
                        this.levels += AMOUNT;
                    }
                }
            }
        } else {
            if (levels > 0) {
                if (levels >= AMOUNT) {
                    if (!world.isClient()) {
                        player.addExperience(AMOUNT);
                        this.levels -= AMOUNT;
                    }
                } else {
                    if (!world.isClient()) {
                        player.addExperience(levels);
                        this.levels = 0;
                    }
                }
            }
        }
    }



    public void readNbt(CompoundTag nbt) {
        super.readNbt(nbt);
        this.levels = nbt.getInt("Levels");
    }

    protected void writeNbt(CompoundTag nbt) {
        super.writeNbt(nbt);
        nbt.putInt("Levels", this.levels);
    }

}
