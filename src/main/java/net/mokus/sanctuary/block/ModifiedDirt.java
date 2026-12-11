package net.mokus.sanctuary.block;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.mokus.sanctuary.cardinalComponents.PrisonComponent;
import net.mokus.sanctuary.cardinalComponents.SanctuaryCComponents;

public class ModifiedDirt extends Block {
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    public static final BooleanProperty HELD = BooleanProperty.create("held");
    public static final BooleanProperty SPREAD = BooleanProperty.create("spread");
    public static final IntegerProperty WAVE = IntegerProperty.create("wave", 0, 4);

    public ModifiedDirt(Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(LIT, false).setValue(HELD, false).setValue(SPREAD, true).setValue(WAVE, 0));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT, HELD, SPREAD, WAVE);
    }

    private static boolean isNight(Level level) {
        long time = level.getDayTime() % 24000L;
        return time >= 13000L && time < 23000L;
    }

    private static boolean clear(Level level, BlockPos blockPos) {
        BlockState blockState = level.getBlockState(blockPos);
        return blockState.isAir() || !blockState.getFluidState().isEmpty();
    }

    private static boolean open(Level level, BlockPos blockPos) {
        BlockPos above = blockPos.above();
        return !level.getBlockState(above).isFaceSturdy(level, above, Direction.DOWN);
    }

    private static boolean exposed(Level level, BlockPos blockPos) {
        return open(level, blockPos) || open(level, blockPos.north()) || open(level, blockPos.east())
                || open(level, blockPos.south()) || open(level, blockPos.west());
    }

    private static boolean shouldLight(Level level, BlockPos blockPos) {
        return isNight(level) && exposed(level, blockPos);
    }

    private static int strength(Level level, BlockPos blockPos) {
        BlockState blockState = level.getBlockState(blockPos);
        return blockState.getBlock() instanceof ModifiedDirt ? blockState.getValue(WAVE) : 0;
    }

    private static boolean higherAround(Level level, BlockPos blockPos, int wave) {
        return strength(level, blockPos.north()) > wave || strength(level, blockPos.east()) > wave
                || strength(level, blockPos.south()) > wave || strength(level, blockPos.west()) > wave
                || strength(level, blockPos.above()) > wave || strength(level, blockPos.below()) > wave;
    }

    private static boolean air(Level level, BlockPos blockPos) {
        BlockState blockState = level.getBlockState(blockPos);
        return blockState.isAir()
                || blockState.is(SanctuaryBlocks.MODIFIED_BEACON)
                || blockState.is(Blocks.WATER) || blockState.is(Blocks.LAVA)
                || (blockState.getFluidState().isEmpty()
                && !blockState.isCollisionShapeFullBlock(level, blockPos));
    }

    private static boolean touchesAir(Level level, BlockPos blockPos) {
        BlockPos above = blockPos.above();
        BlockPos below = blockPos.below();
        BlockPos north = blockPos.north();
        BlockPos east = blockPos.east();
        BlockPos south = blockPos.south();
        BlockPos west = blockPos.west();

        return air(level, above) || air(level, below)
                || air(level, north) || air(level, east) || air(level, south) || air(level, west)
                || air(level, above.above()) || air(level, above.north()) || air(level, above.east()) || air(level, above.south()) || air(level, above.west())
                || air(level, below.below()) || air(level, below.north()) || air(level, below.east()) || air(level, below.south()) || air(level, below.west())
                || air(level, north.above()) || air(level, north.below()) || air(level, north.north()) || air(level, north.east()) || air(level, north.west())
                || air(level, east.above()) || air(level, east.below()) || air(level, east.north()) || air(level, east.east()) || air(level, east.south())
                || air(level, south.above()) || air(level, south.below()) || air(level, south.east()) || air(level, south.south()) || air(level, south.west())
                || air(level, west.above()) || air(level, west.below()) || air(level, west.north()) || air(level, west.south()) || air(level, west.west());
    }

    public static void convert(Level level, BlockPos blockPos) {
        BlockState blockState = level.getBlockState(blockPos);
        if (blockState.getBlock() instanceof ModifiedDirt) return;
        if (blockState.isAir() || !blockState.getFluidState().isEmpty()) return;
        if (blockState.hasBlockEntity() || blockState.getDestroySpeed(level, blockPos) < 0) return;
        if (!blockState.isCollisionShapeFullBlock(level, blockPos)) return;
        if (!touchesAir(level, blockPos)) return;

        PrisonComponent prison = SanctuaryCComponents.PRISON.get(level);
        if (prison.getRegion() == null || !prison.getRegion().toBox().contains(blockPos.getCenter())) return;

        level.setBlock(blockPos, SanctuaryBlocks.MODIFIED_DIRT.defaultBlockState(), Block.UPDATE_ALL);
    }

    private static void spread(Level level, BlockPos blockPos) {
        convert(level, blockPos.above());
        convert(level, blockPos.below());
        convert(level, blockPos.north());
        convert(level, blockPos.east());
        convert(level, blockPos.south());
        convert(level, blockPos.west());
        convert(level, blockPos.north().above());
        convert(level, blockPos.north().below());
        convert(level, blockPos.east().above());
        convert(level, blockPos.east().below());
        convert(level, blockPos.south().above());
        convert(level, blockPos.south().below());
        convert(level, blockPos.west().above());
        convert(level, blockPos.west().below());
        convert(level, blockPos.north().east());
        convert(level, blockPos.north().west());
        convert(level, blockPos.south().east());
        convert(level, blockPos.south().west());
    }

    @Override
    protected void onPlace(BlockState blockState, Level level, BlockPos blockPos, BlockState oldState, boolean movedByPiston) {
        if (!level.isClientSide() && !oldState.is(this)) level.scheduleTick(blockPos, this, 2);
    }

    @Override
    public void stepOn(Level level, BlockPos blockPos, BlockState blockState, Entity entity) {
        super.stepOn(level, blockPos, blockState, entity);
        if (level.isClientSide() || isNight(level)) return;
        if (!(entity instanceof LivingEntity)) return;

        if (blockState.getValue(WAVE) == 4) {
            if (!blockState.getValue(HELD)) {
                level.setBlock(blockPos, blockState.setValue(HELD, true), Block.UPDATE_KNOWN_SHAPE);
            }
            return;
        }
        if (blockState.getValue(WAVE) == 0 && !exposed(level, blockPos)) return;

        level.setBlock(blockPos, blockState.setValue(WAVE, 4).setValue(HELD, true), Block.UPDATE_ALL);
        level.scheduleTick(blockPos, this, 2);
    }

    @Override
    protected BlockState updateShape(BlockState blockState, LevelReader levelReader, ScheduledTickAccess scheduledTickAccess,
                                     BlockPos blockPos, Direction direction, BlockPos blockPos2,
                                     BlockState blockState2, RandomSource randomSource) {
        if (!(levelReader instanceof Level level) || !blockState2.is(this)) return blockState;

        int wave = blockState.getValue(WAVE);
        int neighborWave = blockState2.getValue(WAVE);

        if (!isNight(level) && neighborWave - 1 > wave && exposed(level, blockPos)) {
            scheduledTickAccess.scheduleTick(blockPos, this, 2);
            return blockState.setValue(WAVE, neighborWave - 1);
        }

        if (wave == 0 && neighborWave == 0 && blockState2.getValue(LIT) != blockState.getValue(LIT)) {
            scheduledTickAccess.scheduleTick(blockPos, this, 2);
        }
        return blockState;
    }

    @Override
    protected void tick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        int wave = blockState.getValue(WAVE);

        if (isNight(serverLevel) || wave == 0) {
            if (blockState.getValue(SPREAD)) spread(serverLevel, blockPos);
            serverLevel.setBlock(blockPos, blockState.setValue(WAVE, 0).setValue(HELD, false).setValue(SPREAD, false)
                    .setValue(LIT, shouldLight(serverLevel, blockPos)), Block.UPDATE_ALL);
            return;
        }

        if (blockState.getValue(HELD)) {
            serverLevel.setBlock(blockPos, blockState.setValue(HELD, false), Block.UPDATE_KNOWN_SHAPE);
            serverLevel.scheduleTick(blockPos, this, 2);
            return;
        }

        if (higherAround(serverLevel, blockPos, wave)) {
            serverLevel.scheduleTick(blockPos, this, 2);
            return;
        }

        int next = wave - 1;
        BlockState result = blockState.setValue(WAVE, next);
        if (next == 0) result = result.setValue(LIT, shouldLight(serverLevel, blockPos));
        serverLevel.setBlock(blockPos, result, Block.UPDATE_ALL);
        if (next > 0) serverLevel.scheduleTick(blockPos, this, 2);
    }

    @Override
    protected void randomTick(BlockState blockState, ServerLevel serverLevel, BlockPos blockPos, RandomSource randomSource) {
        if (isNight(serverLevel) && blockState.getValue(WAVE) > 0) {
            serverLevel.setBlock(blockPos, blockState.setValue(WAVE, 0).setValue(HELD, false)
                    .setValue(LIT, shouldLight(serverLevel, blockPos)), Block.UPDATE_ALL);
            return;
        }
        if (blockState.getValue(WAVE) == 0 && blockState.getValue(LIT) != shouldLight(serverLevel, blockPos)) {
            serverLevel.setBlock(blockPos, blockState.setValue(LIT, shouldLight(serverLevel, blockPos)), Block.UPDATE_ALL);
        }
    }
}