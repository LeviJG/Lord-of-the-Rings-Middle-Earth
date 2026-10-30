package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRStructures;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.levelgen.Heightmap;

/** Structures and villages' game tests (PORT_PLAN, Track E20). */
public class LOTRStructureGameTests {

    /**
     * Every structure a spawner builds, villages aside, each in its own far-off spot of the test
     * world: none may throw, and most must stand (some refuse flat grass, as the original's did).
     */
    @GameTest(maxTicks = 200)
    public void everyStructureBuilds(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("structure builds");
        ServerLevel level = helper.getLevel();
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        int spot = 0;
        int built = 0;
        int tried = 0;
        for (LOTRStructures.StructureInfo info : LOTRStructures.all()) {
            if (info.isVillage()) {
                continue;
            }
            int x = 200000 + (spot % 20) * 128;
            int z = 200000 + (spot / 20) * 128;
            ++spot;
            ++tried;
            report.checked();
            try {
                level.getChunk(x >> 4, z >> 4);
                int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
                if (info.provider().generateStructure(level, player, x, y, z)) {
                    ++built;
                }
            } catch (RuntimeException e) {
                report.problem(info.name() + " threw " + e);
            }
        }
        report.checked();
        if (built < tried / 2) {
            report.problem("only " + built + " of " + tried + " stood");
        }
        report.finish(helper);
    }
}
