package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRDimension;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRUtumnoLevel;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRWorldChunkManager;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.biome.LOTRBiome;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.biome.LOTRBiomes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.feature.LOTRTreeType;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRFixedStructures;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRMountains;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRWaypoint;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/** Dimension, terrain and world types' game tests (PORT_PLAN, Track E17). */
public class LOTRWorldGameTests {

    /**
     * The genlayers on the map image, without a Middle-earth level (the test server has none): the
     * map's places in their biomes under any seed, and one seed's biomes and variants the same twice.
     */
    @GameTest
    public void layersFollowTheMap(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("Middle-earth layers");
        for (long seed : new long[]{0L, 12345L}) {
            LOTRWorldChunkManager manager = new LOTRWorldChunkManager(LOTRDimension.MIDDLE_EARTH, seed, false);
            expect(report, manager, LOTRWaypoint.HOBBITON, LOTRBiomes.SHIRE);
        }
        LOTRWorldChunkManager first = new LOTRWorldChunkManager(LOTRDimension.MIDDLE_EARTH, 777L, false);
        LOTRWorldChunkManager second = new LOTRWorldChunkManager(LOTRDimension.MIDDLE_EARTH, 777L, false);
        int x = LOTRWaypoint.HOBBITON.getXCoord();
        int z = LOTRWaypoint.HOBBITON.getZCoord();
        for (int l = 0; l < 16; ++l) {
            report.checked();
            if (first.getBiomeGenAt(x + l * 64, z) != second.getBiomeGenAt(x + l * 64, z)
                    || first.getBiomeVariantAt(x + l * 64, z) != second.getBiomeVariantAt(x + l * 64, z)) {
                report.problem("the same seed differs at " + (x + l * 64) + ", " + z);
            }
        }
        report.finish(helper);
    }

    /** LOTRBiomes.of: each of Middle-earth's biomes from its registry holder; a vanilla biome is none of them. */
    @GameTest
    public void biomesAreFoundByHolder(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("biome lookup");
        HolderLookup.RegistryLookup<Biome> registry = helper.getLevel().registryAccess().lookupOrThrow(Registries.BIOME);
        int found = 0;
        for (LOTRBiome biome : LOTRDimension.MIDDLE_EARTH.biomeList) {
            if (biome != null) {
                ++found;
                report.checked();
                if (LOTRBiomes.of(registry.getOrThrow(biome.key)) != biome) {
                    report.problem(biome.biomeName + " is not found by its holder");
                }
            }
        }
        report.checked();
        if (found < 100) {
            report.problem("only " + found + " biomes listed");
        }
        report.checked();
        if (LOTRBiomes.of(registry.getOrThrow(Biomes.PLAINS)) != null) {
            report.problem("the vanilla plains counted as Middle-earth's");
        }
        report.finish(helper);
    }

    /** Every tree type builds its generator; the map's features are near a waypoint and a mountain, not far out at sea. */
    @GameTest
    public void featuresAnswer(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("features");
        for (LOTRTreeType tree : LOTRTreeType.values()) {
            report.checked();
            if (tree.create(false, helper.getLevel().getRandom()) == null) {
                report.problem(tree + " builds no generator");
            }
        }
        report.checked();
        if (!LOTRFixedStructures.structureNear(LOTRWaypoint.HOBBITON.getXCoord() + 10, LOTRWaypoint.HOBBITON.getZCoord())) {
            report.problem("nothing counted as near Hobbiton");
        }
        report.checked();
        if (LOTRFixedStructures.structureNear(3000000, 3000000)) {
            report.problem("a structure counted as near the far ocean");
        }
        report.checked();
        if (!LOTRMountains.mountainAt(LOTRMountains.MOUNT_DOOM.xCoord, LOTRMountains.MOUNT_DOOM.zCoord)) {
            report.problem("Mount Doom is no mountain");
        }
        report.finish(helper);
    }

    /** LOTRUtumnoLevel.forY: each level from its base up to the next; below them all, fire. */
    @GameTest
    public void utumnoLevelsFollowTheirBases(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("Utumno levels");
        for (LOTRUtumnoLevel level : LOTRUtumnoLevel.values()) {
            report.checked();
            if (LOTRUtumnoLevel.forY(level.baseLevel) != level) {
                report.problem(level + " does not start at its base " + level.baseLevel);
            }
            report.checked();
            if (level != LOTRUtumnoLevel.FIRE && LOTRUtumnoLevel.forY(level.baseLevel - 1) == level) {
                report.problem(level + " reaches below its base");
            }
        }
        report.checked();
        if (LOTRUtumnoLevel.forY(-1000) != LOTRUtumnoLevel.FIRE || LOTRUtumnoLevel.forY(1000) != LOTRUtumnoLevel.ICE) {
            report.problem("the ends of Utumno are " + LOTRUtumnoLevel.forY(-1000) + " and " + LOTRUtumnoLevel.forY(1000));
        }
        report.finish(helper);
    }

    private static void expect(LOTRGameTestReport report, LOTRWorldChunkManager manager, LOTRWaypoint place, LOTRBiome biome) {
        report.checked();
        LOTRBiome actual = manager.getBiomeGenAt(place.getXCoord(), place.getZCoord());
        if (actual != biome) {
            report.problem(place + " is in " + actual + ", not " + biome);
        }
    }
}
