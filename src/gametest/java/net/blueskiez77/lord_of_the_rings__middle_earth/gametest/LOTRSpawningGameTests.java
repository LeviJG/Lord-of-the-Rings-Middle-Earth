package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRSpawnDamping;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTREntities;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.biome.LOTRBiomes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.spawning.LOTRSpawnEntry;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.MinecraftServer;

/** Spawning and invasions' game tests (PORT_PLAN, Track E16). */
public class LOTRSpawningGameTests {

    /** LOTRBiomeSpawnList.getRandomSpawnEntry: the Shire's lists give an entry each time, hobbits above all. */
    @GameTest
    public void shireSpawnsItsHobbits(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("Shire spawn list");
        int hobbits = 0;
        int draws = 500;
        for (int i = 0; i < draws; ++i) {
            LOTRSpawnEntry.Instance entry = LOTRBiomes.SHIRE.npcSpawnList.getRandomSpawnEntry(helper.getLevel().getRandom(),
                    helper.getLevel(), 0, 64, 0);
            report.checked();
            if (entry == null) {
                report.problem("no entry drawn");
            } else if (entry.spawnEntry().type() == LOTREntities.HOBBIT) {
                ++hobbits;
            }
        }
        report.checked();
        if (hobbits < draws / 2) {
            report.problem("only " + hobbits + " hobbits in " + draws + " draws");
        }
        report.finish(helper);
    }

    /** LOTRSpawnDamping.getSpawnCap: the cap falls per extra player, down to the stationary point, never below one. */
    @GameTest
    public void dampingShrinksTheCap(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("spawn damping");
        MinecraftServer server = helper.getLevel().getServer();
        String type = "lotr_gametest";
        LOTRSpawnDamping.setSpawnDamping(server, type, 0.5f);
        expect(report, LOTRSpawnDamping.getSpawnCap(server, type, 100, 1), 100);
        expect(report, LOTRSpawnDamping.getSpawnCap(server, type, 100, 2), 50);
        expect(report, LOTRSpawnDamping.getSpawnCap(server, type, 100, 3), 25);
        expect(report, LOTRSpawnDamping.getSpawnCap(server, type, 100, 30), 25);
        expect(report, LOTRSpawnDamping.getSpawnCap(server, type, 1, 30), 1);
        LOTRSpawnDamping.setSpawnDamping(server, type, 0.0f);
        report.finish(helper);
    }

    private static void expect(LOTRGameTestReport report, int actual, int cap) {
        report.checked();
        if (actual != cap) {
            report.problem("cap " + actual + ", not " + cap);
        }
    }
}
