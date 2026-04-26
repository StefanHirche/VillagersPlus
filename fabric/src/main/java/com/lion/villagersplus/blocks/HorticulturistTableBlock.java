package com.lion.villagersplus.blocks;

import com.lion.villagersplus.blockentities.HorticulturistTableBlockEntity;
import com.lion.villagersplus.init.VPTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class HorticulturistTableBlock extends WorkstationBlock {
    public static final MapCodec<HorticulturistTableBlock> CODEC = simpleCodec(HorticulturistTableBlock::new);

    public static final IntegerProperty FLOWERS = IntegerProperty.create("flowers", 0, 4);
    public static final BooleanProperty IS_TALL_FLOWER = BooleanProperty.create("is_tall_flower");

    public HorticulturistTableBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any().setValue(FLOWERS, 0).setValue(IS_TALL_FLOWER, false));
    }

    @Override
    protected MapCodec<HorticulturistTableBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new HorticulturistTableBlockEntity(pos, state);
    }

    /**
     * Right-click with empty hand removes the most recently inserted flower (or the tall flower
     * if one is planted). Same UX as vanilla FlowerPotBlock.useWithoutItem.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof HorticulturistTableBlockEntity blockEntity)) {
            return InteractionResult.PASS;
        }
        if (state.getValue(IS_TALL_FLOWER)) {
            ItemStack removed = blockEntity.removeItemNoUpdate(0);
            if (removed.isEmpty()) return InteractionResult.PASS;
            if (!player.addItem(removed)) player.drop(removed, false);
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(FLOWERS, 0).setValue(IS_TALL_FLOWER, false), 3);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.SUCCESS;
        } else if (state.getValue(FLOWERS) > 0) {
            int slot = state.getValue(FLOWERS) - 1;
            ItemStack removed = blockEntity.removeItemNoUpdate(slot);
            if (removed.isEmpty()) return InteractionResult.PASS;
            if (!player.addItem(removed)) player.drop(removed, false);
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(FLOWERS, slot), 3);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof HorticulturistTableBlockEntity blockEntity && state.getValue(FLOWERS) < 4) {
            if (itemStack.is(VPTags.TALL_PLANTABLE_ITEMS) && state.getValue(FLOWERS) == 0) {
                blockEntity.insertFlower(itemStack, state.getValue(FLOWERS));

                if (!level.isClientSide()) {
                    level.setBlock(pos, state.setValue(FLOWERS, 4).setValue(IS_TALL_FLOWER, true), 3);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                }

                if (level.isClientSide()) {
                    level.playLocalSound(pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                }

                return InteractionResult.SUCCESS;
            } else if (itemStack.is(VPTags.SMALL_PLANTABLE_ITEMS)) {
                blockEntity.insertFlower(itemStack, state.getValue(FLOWERS));

                if (!level.isClientSide()) {
                    level.setBlock(pos, state.setValue(FLOWERS, state.getValue(FLOWERS) + 1).setValue(IS_TALL_FLOWER, false), 3);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                }

                if (level.isClientSide()) {
                    level.playLocalSound(pos, SoundEvents.CROP_PLANTED, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                }

                return InteractionResult.SUCCESS;
            }
        }
        // Returning TRY_WITH_EMPTY_HAND lets MC fall through to useWithoutItem so right-click
        // with empty hand can remove the last flower. Returning plain PASS would short-circuit
        // that fallback. Same trick vanilla FlowerPotBlock uses.
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, net.minecraft.core.Direction direction) {
        return state.getValue(FLOWERS);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FLOWERS, IS_TALL_FLOWER);
    }
}
