package com.lion.villagersplus.blocks;

import com.lion.villagersplus.blockentities.OceanographerTableBlockEntity;
import com.lion.villagersplus.init.VPParticles;
import com.lion.villagersplus.init.VPTags;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MobBucketItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.BlockHitResult;

public class OceanographerTableBlock extends WorkstationBlock {
    public static final MapCodec<OceanographerTableBlock> CODEC = simpleCodec(OceanographerTableBlock::new);

    public static final IntegerProperty CORALS = IntegerProperty.create("corals", 0, 4);
    public static final IntegerProperty FISH = IntegerProperty.create("fish", 0, 1);
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    public static final BooleanProperty IS_FILLED = BooleanProperty.create("is_filled");

    public OceanographerTableBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(CORALS, 0)
                .setValue(FISH, 0)
                .setValue(IS_FILLED, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<OceanographerTableBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OceanographerTableBlockEntity(pos, state);
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        if (random.nextBoolean()) {
            double x = pos.getX() + 0.1D + (pos.getX() + 0.9D - (pos.getX() + 0.1D)) * random.nextDouble();
            double y = pos.getY() + 0.1D + (pos.getY() + 0.4D - (pos.getY() + 0.1D)) * random.nextDouble();
            double z = pos.getZ() + 0.1D + (pos.getZ() + 0.9D - (pos.getZ() + 0.1D)) * random.nextDouble();

            level.addParticle(VPParticles.BUBBLE_PARTICLE, x, y, z, 0.0D, 0.000001D, 0.0D);
        }
    }

    /**
     * Right-click with empty hand removes the fish bucket if present, otherwise the most recently
     * inserted coral/plant. Same UX as vanilla FlowerPotBlock.useWithoutItem.
     */
    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!(level.getBlockEntity(pos) instanceof OceanographerTableBlockEntity blockEntity)) {
            return InteractionResult.PASS;
        }
        if (state.getValue(FISH) > 0) {
            ItemStack removed = blockEntity.removeItemNoUpdate(4);
            if (removed.isEmpty()) return InteractionResult.PASS;
            if (!player.addItem(removed)) player.drop(removed, false);
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(FISH, 0), 3);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.SUCCESS;
        } else if (state.getValue(CORALS) > 0) {
            int slot = state.getValue(CORALS) - 1;
            ItemStack removed = blockEntity.removeItemNoUpdate(slot);
            if (removed.isEmpty()) return InteractionResult.PASS;
            if (!player.addItem(removed)) player.drop(removed, false);
            if (!level.isClientSide()) {
                level.setBlock(pos, state.setValue(CORALS, slot), 3);
                level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack itemStack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (level.getBlockEntity(pos) instanceof OceanographerTableBlockEntity blockEntity) {
            if (itemStack.is(VPTags.AQUARIUM_PLANTABLE_ITEMS) && state.getValue(CORALS) < 4) {
                blockEntity.insertCoral(itemStack, state.getValue(CORALS));

                if (!level.isClientSide()) {
                    level.setBlock(pos, state.setValue(CORALS, state.getValue(CORALS) + 1), 3);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                }

                if (level.isClientSide()) {
                    level.playLocalSound(pos, SoundEvents.CORAL_BLOCK_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F, false);
                }

                return InteractionResult.SUCCESS;
            } else if (itemStack.getItem() instanceof MobBucketItem && state.getValue(FISH) < 1) {
                blockEntity.insertCoral(itemStack, 4);

                if (!level.isClientSide()) {
                    level.setBlock(pos, state.setValue(FISH, state.getValue(FISH) + 1), 3);
                    level.gameEvent(player, GameEvent.BLOCK_CHANGE, pos);
                }

                if (level.isClientSide()) {
                    player.playSound(SoundEvents.BUCKET_EMPTY, 1.0F, 1.0F);
                }

                return InteractionResult.SUCCESS;
            }
        }
        // TRY_WITH_EMPTY_HAND so useWithoutItem fires for empty-hand right-click → item removal.
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CORALS, FISH, IS_FILLED, FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        return this.defaultBlockState().setValue(FACING, ctx.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return state.getValue(FISH) + state.getValue(CORALS);
    }
}
