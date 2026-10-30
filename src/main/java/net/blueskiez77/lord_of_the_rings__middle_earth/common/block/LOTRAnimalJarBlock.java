package net.blueskiez77.lord_of_the_rings__middle_earth.common.block;

import java.util.List;

import com.mojang.serialization.MapCodec;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.blockentity.LOTRAnimalJarBlockEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.blockentity.LOTRBlockEntities;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRAnimalJarItem;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.phys.shapes.CollisionContext;

import org.jspecify.annotations.Nullable;

/**
 * A bird cage: LOTRBlockBirdCage, and the LOTRBlockAnimalJar it inherits from.
 *
 * <p>The cage holds a creature as data rather than as a live entity, so what it
 * is holding has to survive being broken and carried around. That is
 * {@link #getDrops}, which stamps the block entity onto the dropped stack, and
 * the BlockItem's own placement, which copies it back. Right-clicking a full
 * cage lets the occupant out, which is the counterpart to catching one with the
 * cage in hand -- see LOTRAnimalJarItem.
 *
 * <p>canBlockStay: the cage wants a solid top face beneath it and drops if that
 * goes, which is why this is not a plain Block.
 */
public class LOTRAnimalJarBlock extends BaseEntityBlock {
    public static final MapCodec<LOTRAnimalJarBlock> CODEC =
            simpleCodec(props -> new LOTRAnimalJarBlock(Shapes.block(), props));
    /** getLightValue: 7 while a Lórien butterfly is inside (set by the block entity). */
    public static final BooleanProperty LIT = BlockStateProperties.LIT;
    private final VoxelShape shape;

    public LOTRAnimalJarBlock(Properties properties) {
        this(Shapes.block(), properties);
    }

    public LOTRAnimalJarBlock(VoxelShape shape, Properties properties) {
        super(properties.lightLevel(state -> state.getValue(LIT) ? 7 : 0));
        this.shape = shape;
        registerDefaultState(defaultBlockState().setValue(LIT, false));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIT);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(Level level, BlockState state,
                                                                          BlockEntityType<T> type) {
        return createTickerHelper(type, LOTRBlockEntities.ANIMAL_JAR, LOTRAnimalJarBlockEntity::tick);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos,
            CollisionContext context) {
        return shape;
    }

    @Override
    protected MapCodec<LOTRAnimalJarBlock> codec() {
        return CODEC;
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new LOTRAnimalJarBlockEntity(pos, state);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    /**
     * LOTRBlockAnimalJar.canBlockStay: a solid top below. LOTRBlockBirdCage
     * overrode it to true, so a cage hangs anywhere.
     */
    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return LOTRBlocks.ALL_BIRD_CAGES.contains(this) || canSupportCenter(level, pos.below(), Direction.UP);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level,
            ScheduledTickAccess ticks, BlockPos pos, Direction direction,
            BlockPos neighbourPos, BlockState neighbourState, RandomSource random) {
        return canSurvive(state, level, pos) ? state
                : Blocks.AIR.defaultBlockState();
    }

    /**
     * LOTRBlockAnimalJar.getJarDrop: the cage comes back carrying whatever was
     * inside it, so breaking and replacing one does not set the bird free.
     *
     * <p>The occupant travels in the stack's block_entity_data, which is how
     * vanilla moves a spawner's or a shulker box's contents. The BlockItem
     * copies it straight back onto the block entity when the cage is placed
     * again, so nothing else has to be written for the round trip.
     */
    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder params) {
        List<ItemStack> drops = super.getDrops(state, params);
        if (params.getOptionalParameter(LootContextParams.BLOCK_ENTITY)
                instanceof LOTRAnimalJarBlockEntity jar && !jar.isEmpty()) {
            drops.forEach(stack -> {
                if (stack.getItem() instanceof BlockItem) {
                    LOTRAnimalJarItem.setJarEntity(stack, jar.getEntityData());
                }
            });
        }
        return drops;
    }
}
