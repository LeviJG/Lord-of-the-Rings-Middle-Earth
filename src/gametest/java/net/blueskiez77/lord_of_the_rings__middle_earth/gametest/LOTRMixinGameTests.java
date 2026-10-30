package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.WallBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.WallSide;

import org.spongepowered.asm.mixin.MixinEnvironment;

/** The mixins' game tests (PORT_PLAN, Track E3). */
public class LOTRMixinGameTests {

    /**
     * Every common mixin applies to its target in 26.2: the audit loads each target class, and a
     * required injection that finds nothing fails it.
     */
    @GameTest
    public void everyMixinApplies(GameTestHelper helper) {
        try {
            MixinEnvironment.getCurrentEnvironment().audit();
        } catch (Throwable e) {
            helper.fail("mixin audit failed: " + e);
            return;
        }
        helper.succeed();
    }

    /** LOTRReplacedMethods.Fence and Wall: a fence joins any fence and a wall, and a wall a fence. */
    @GameTest
    public void fencesJoinFencesAndWalls(GameTestHelper helper) {
        BlockPos fencePos = new BlockPos(1, 1, 1);
        helper.setBlock(fencePos.east(), Blocks.NETHER_BRICK_FENCE);
        helper.setBlock(fencePos.west(), Blocks.COBBLESTONE_WALL);
        BlockState fence = Block.updateFromNeighbourShapes(Blocks.OAK_FENCE.defaultBlockState(), helper.getLevel(),
                helper.absolutePos(fencePos));
        helper.assertTrue(fence.getValue(FenceBlock.EAST), "a wooden fence does not join a nether brick fence");
        helper.assertTrue(fence.getValue(FenceBlock.WEST), "a fence does not join a wall");
        helper.setBlock(fencePos, fence);
        BlockState wall = Block.updateFromNeighbourShapes(Blocks.COBBLESTONE_WALL.defaultBlockState(), helper.getLevel(),
                helper.absolutePos(fencePos.west()));
        helper.assertTrue(wall.getValue(WallBlock.EAST) != WallSide.NONE, "a wall does not join a fence");
        helper.succeed();
    }
}
