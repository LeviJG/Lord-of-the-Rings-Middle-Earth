package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRAlignmentValues;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFactionRelations;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFactionRelations.Relation;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRPlayerAlignments;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

/** Factions and alignment's game tests (PORT_PLAN, Track E10). */
public class LOTRFactionGameTests {

    /**
     * The relations LOTRFaction.initAllProperties set, the fixed ones for UNALIGNED, HOSTILE and a
     * faction with itself, and an override taking effect both ways round until it is reset.
     */
    @GameTest
    public void relationsFollowDefaultsAndOverrides(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("faction relations");
        expect(report, LOTRFaction.HOBBIT, LOTRFaction.BREE, Relation.ALLY);
        expect(report, LOTRFaction.MORDOR, LOTRFaction.GONDOR, Relation.MORTAL_ENEMY);
        expect(report, LOTRFaction.HOBBIT, LOTRFaction.HALF_TROLL, Relation.MORTAL_ENEMY);
        expect(report, LOTRFaction.HOBBIT, LOTRFaction.DORWINION, Relation.NEUTRAL);
        expect(report, LOTRFaction.GONDOR, LOTRFaction.GONDOR, Relation.ALLY);
        expect(report, LOTRFaction.GONDOR, LOTRFaction.UNALIGNED, Relation.NEUTRAL);
        expect(report, LOTRFaction.HOSTILE, LOTRFaction.MORDOR, Relation.MORTAL_ENEMY);
        boolean hadOverrides = !LOTRFactionRelations.getOverrides().isEmpty();
        if (!hadOverrides) {
            LOTRFactionRelations.overrideRelations(LOTRFaction.HOBBIT, LOTRFaction.BREE, Relation.ENEMY);
            expect(report, LOTRFaction.BREE, LOTRFaction.HOBBIT, Relation.ENEMY);
            LOTRFactionRelations.resetAllRelations();
            expect(report, LOTRFaction.HOBBIT, LOTRFaction.BREE, Relation.ALLY);
        }
        report.finish(helper);
    }

    /**
     * addAlignment: a bonus is halved once the player stands at the pledge level unpledged, and
     * given whole once pledged; the pledged faction's mortal enemies cannot rise above zero.
     */
    @GameTest
    public void bonusesFollowThePledge(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("alignment bonuses");
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        float pledgeLevel = LOTRFaction.GONDOR.getPledgeAlignment();
        LOTRPlayerAlignments.setAlignment(player, LOTRFaction.GONDOR, pledgeLevel);
        give(player, LOTRFaction.GONDOR, 10.0f);
        expect(report, player, LOTRFaction.GONDOR, pledgeLevel + 5.0f, "unpledged, at the pledge level");

        LOTRPlayerAlignments.handlePledgeRequest(player, LOTRFaction.GONDOR);
        report.checked();
        if (!LOTRPlayerAlignments.isPledgedTo(player, LOTRFaction.GONDOR)) {
            report.problem("the pledge to Gondor was refused");
        }
        give(player, LOTRFaction.GONDOR, 10.0f);
        expect(report, player, LOTRFaction.GONDOR, pledgeLevel + 15.0f, "pledged");
        give(player, LOTRFaction.MORDOR, 10.0f);
        expect(report, player, LOTRFaction.MORDOR, 0.0f, "Mordor, Gondor's mortal enemy");
        report.finish(helper);
    }

    /**
     * revokePledgeFaction: alignment falls to two ranks down (or half the pledge level), and a new
     * pledge waits thirty minutes plus up to 150 by how far above the pledge level the player stood.
     */
    @GameTest
    public void breakingAPledgeCostsAlignment(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("broken pledge");
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        LOTRPlayerAlignments.setAlignment(player, LOTRFaction.GONDOR, 1000.0f);
        LOTRPlayerAlignments.handlePledgeRequest(player, LOTRFaction.GONDOR);
        LOTRPlayerAlignments.handlePledgeRequest(player, null);
        report.checked();
        if (LOTRPlayerAlignments.isPledgedTo(player, LOTRFaction.GONDOR)) {
            report.problem("still pledged after unpledging");
        }
        // Champion (1000) two ranks down is soldier (200), above half the pledge level (50).
        expect(report, player, LOTRFaction.GONDOR, 200.0f, "after the pledge broke");
        report.checked();
        if (LOTRPlayerAlignments.canMakeNewPledge(player)) {
            report.problem("a new pledge is allowed at once");
        }
        LOTRPlayerAlignments.handlePledgeRequest(player, LOTRFaction.GONDOR);
        report.checked();
        if (LOTRPlayerAlignments.isPledgedTo(player, LOTRFaction.GONDOR)) {
            report.problem("pledged again during the cooldown");
        }
        report.finish(helper);
    }

    private static void give(ServerPlayer player, LOTRFaction faction, float bonus) {
        LOTRPlayerAlignments.addAlignment(player, new LOTRAlignmentValues.AlignmentBonus(bonus, "test"), faction,
                player.getX(), player.getY(), player.getZ());
    }

    private static void expect(LOTRGameTestReport report, LOTRFaction f1, LOTRFaction f2, Relation relation) {
        report.checked();
        Relation actual = LOTRFactionRelations.getRelations(f1, f2);
        if (actual != relation) {
            report.problem(f1.codeName() + "-" + f2.codeName() + ": " + actual + ", not " + relation);
        }
    }

    private static void expect(LOTRGameTestReport report, ServerPlayer player, LOTRFaction faction, float alignment,
            String when) {
        report.checked();
        float actual = LOTRPlayerAlignments.getAlignment(player, faction);
        if (Math.abs(actual - alignment) > 0.001f) {
            report.problem(faction.codeName() + " " + when + ": " + actual + ", not " + alignment);
        }
    }
}
