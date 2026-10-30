package net.blueskiez77.lord_of_the_rings__middle_earth.common.world.feature;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRUtilityBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRYamCropBlock;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.biome.LOTRBiome;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.block.state.BlockState;

public class LOTRWorldGenYams extends LOTRFeature {
    @Override
    protected boolean generateFeature(WorldGenLevel world, RandomSource random, int i, int j, int k) {
        for (int l = 0; l < 64; ++l) {
            int i1 = i + random.nextInt(8) - random.nextInt(8);
            int j1 = j + random.nextInt(4) - random.nextInt(4);
            int k1 = k + random.nextInt(8) - random.nextInt(8);
            if (!canSustainPlant(world, i1, j1 - 1, k1) || !isAirBlock(world, i1, j1, k1)) {
                continue;
            }
            // yamCrop at metadata 8: the wild yam.
            setBlock(world, i1, j1, k1, ((LOTRYamCropBlock) LOTRUtilityBlocks.YAM_CROP).wildState(), 2);
        }
        return true;
    }
}
