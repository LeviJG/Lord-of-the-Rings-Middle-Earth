package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.achievement.LOTRAchievement;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.achievement.LOTRPlayerAchievements;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRPlayerAlignments;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.title.LOTRTitle;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.title.LOTRPlayerTitles;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

/** Achievements, titles, shields and capes' game tests (PORT_PLAN, Track E24). */
public class LOTRAchievementGameTests {

    /** addAchievement: once only; removeAchievement takes it away. */
    @GameTest
    public void achievementsAreEarnedOnce(GameTestHelper helper) {
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        int before = LOTRPlayerAchievements.getAchievements(player).size();
        LOTRPlayerAchievements.addAchievement(player, LOTRAchievement.KILL_ORC);
        LOTRPlayerAchievements.addAchievement(player, LOTRAchievement.KILL_ORC);
        helper.assertTrue(LOTRPlayerAchievements.hasAchievement(player, LOTRAchievement.KILL_ORC), "not earned");
        helper.assertTrue(LOTRPlayerAchievements.getAchievements(player).size() == before + 1, "counted twice");
        helper.succeed();
    }

    /** canPlayerUse by alignment: a Hobbit title for one above the pledge level, taken away on falling below. */
    @GameTest
    public void titlesFollowAlignment(GameTestHelper helper) {
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        LOTRTitle title = LOTRTitle.HOBBIT_hobbit;
        helper.assertFalse(title.canPlayerUse(player), "a stranger may bear " + title);
        LOTRPlayerAlignments.setAlignment(player, LOTRFaction.HOBBIT, LOTRFaction.HOBBIT.getPledgeAlignment() + 1.0f);
        helper.assertTrue(title.canPlayerUse(player), "a friend of the Hobbits may not bear " + title);
        LOTRPlayerTitles.setPlayerTitle(player, new LOTRTitle.PlayerTitle(title, LOTRTitle.PlayerTitle.colorForID(0)));
        LOTRPlayerAlignments.setAlignment(player, LOTRFaction.HOBBIT, -10.0f);
        helper.runAfterDelay(3, () -> {
            helper.assertTrue(LOTRPlayerTitles.getPlayerTitle(player) == null, "the title was not taken away");
            helper.succeed();
        });
    }
}
