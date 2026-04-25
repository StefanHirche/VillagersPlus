package com.lion.villagersplus.blocks;

import com.lion.villagersplus.blockentities.AlchemistTableBlockEntity;
import com.lion.villagersplus.init.VPBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

public class AlchemistTableBlock extends WorkstationBlock {
    public static final MapCodec<AlchemistTableBlock> CODEC = simpleCodec(AlchemistTableBlock::new);

    public static final BooleanProperty[] BOTTLE_PROPERTIES = new BooleanProperty[]{
        BlockStateProperties.HAS_BOTTLE_0, BlockStateProperties.HAS_BOTTLE_1, BlockStateProperties.HAS_BOTTLE_2, BlockStateProperties.EXTENDED
    };
    public static final BooleanProperty HAS_FUEL = BooleanProperty.create("has_fuel");
    public static final BooleanProperty IS_BREWING = BooleanProperty.create("is_brewing");
    public static final EnumProperty<Direction> FACING = HorizontalDirectionalBlock.FACING;
    protected static final VoxelShape SHAPE = Block.box(0.0D, 1.0D, 0.0D, 16.0D, 15.0D, 16.0D);

    public AlchemistTableBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
                .setValue(BOTTLE_PROPERTIES[0], false)
                .setValue(BOTTLE_PROPERTIES[1], false)
                .setValue(BOTTLE_PROPERTIES[2], false)
                .setValue(BOTTLE_PROPERTIES[3], false)
                .setValue(IS_BREWING, false)
                .setValue(HAS_FUEL, false)
                .setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<AlchemistTableBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new AlchemistTableBlockEntity(pos, state);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected float getShadeBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide() ? null : createTickerHelper(type, VPBlockEntities.ALCHEMIST_TABLE_BLOCK_ENTITY.get(), AlchemistTableBlockEntity::tick);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        } else {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof AlchemistTableBlockEntity tableEntity) {
                player.openMenu((MenuProvider) tableEntity);
            }
            return InteractionResult.CONSUME;
        }
    }

    // 26.1.2 port: in modern MC, BaseContainerBlockEntity inherits the CUSTOM_NAME
    // data component automatically via applyImplicitComponents. No manual transfer needed.

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        double d, f;
        double e = (double) pos.getY() + 0.125D + (double) random.nextFloat() * 0.15D;

        switch (state.getValue(FACING)) {
            default -> {
                d = (double) pos.getX() + 0.36D;
                f = (double) pos.getZ() + 0.15D;
            }
            case SOUTH -> {
                d = (double) pos.getX() + 1.0D - 0.36D;
                f = (double) pos.getZ() + 1.0D - 0.15D;
            }
            case EAST -> {
                d = (double) pos.getX() + 1.2D - 0.36D;
                f = (double) pos.getZ() + 0.37D;
            }
            case WEST -> {
                d = (double) pos.getX() + 0.15D;
                f = (double) pos.getZ() + 0.56D;
            }
        }

        if (state.getValue(IS_BREWING) && random.nextInt(3) == 0) {
            level.addParticle(ParticleTypes.FLAME, d, e, f, 0.0D, 0.0D, 0.0D);
        }

        if (state.getValue(HAS_FUEL) || state.getValue(IS_BREWING)) {
            level.addParticle(ParticleTypes.SMOKE, d, e, f, 0.0D, 0.05D, 0.0D);
        }
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, boolean movedByPiston) {
        Containers.updateNeighboursAfterDestroy(state, level, pos);
    }

    @Override
    protected boolean hasAnalogOutputSignal(BlockState state) {
        return true;
    }

    @Override
    protected int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos, Direction direction) {
        return AbstractContainerMenu.getRedstoneSignalFromBlockEntity(level.getBlockEntity(pos));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(BOTTLE_PROPERTIES[0], BOTTLE_PROPERTIES[1], BOTTLE_PROPERTIES[2], BOTTLE_PROPERTIES[3], HAS_FUEL, IS_BREWING, FACING);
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
}
