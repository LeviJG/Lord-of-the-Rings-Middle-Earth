package net.blueskiez77.lord_of_the_rings__middle_earth.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

/**
 * LOTRBlockYamCrop. Its metadata 8 was the wild yam that world gen scatters on the savannah: drawn
 * ripe, never growing, and staying on any block that sustains tall grass (canBlockStay). Here that
 * is WILD, at the top age.
 */
public class LOTRYamCropBlock extends LOTRCropBlock {

    public static final BooleanProperty WILD = BooleanProperty.create("wild");

    public LOTRYamCropBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState().setValue(WILD, false));
    }

    /** The wild yam world gen places: metadata 8. */
    public BlockState wildState() {
        return this.defaultBlockState().setValue(BlockStateProperties.AGE_7, getMaxAge()).setValue(WILD, true);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(WILD);
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        if (state.getValue(WILD)) {
            return level.getBlockState(pos.below()).is(BlockTags.SUPPORTS_VEGETATION);
        }
        return super.canSurvive(state, level, pos);
    }

    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return !state.getValue(WILD) && super.isRandomlyTicking(state);
    }

    // Bone meal would have pushed metadata 8 down to 7, a farmland crop on grass, which then broke.
    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return !state.getValue(WILD) && super.isValidBonemealTarget(level, pos, state);
    }
}
