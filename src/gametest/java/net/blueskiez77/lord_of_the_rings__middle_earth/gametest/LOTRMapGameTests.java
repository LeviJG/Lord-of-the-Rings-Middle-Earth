package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRFastTravel;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRPlayerWaypoints;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRWaypoint;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;

/** The map, waypoints, fast travel and conquest's game tests (PORT_PLAN, Track E22). */
public class LOTRMapGameTests {

    /** fastTravelTo: the player stands at the waypoint, the clock restarts, the journey is counted. */
    @GameTest
    public void fastTravelArrives(GameTestHelper helper) {
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        LOTRWaypoint waypoint = LOTRWaypoint.HOBBITON;
        LOTRFastTravel.setTimeSinceFTWithUpdate(player, 5000);
        LOTRFastTravel.fastTravelTo(player, waypoint);
        helper.assertTrue(Math.abs(player.getX() - (waypoint.getXCoord() + 0.5)) < 0.01
                && Math.abs(player.getZ() - (waypoint.getZCoord() + 0.5)) < 0.01,
                "the player is at " + player.getX() + ", " + player.getZ());
        helper.assertTrue(LOTRFastTravel.getTimeSinceFT(player) == 0, "the clock did not restart");
        helper.assertTrue(LOTRFastTravel.getWPUseCount(player, waypoint) == 1, "the journey was not counted");
        helper.assertTrue(LOTRPlayerWaypoints.getLastKnownWaypoint(player) == waypoint, "the last waypoint was not kept");
        helper.succeed();
    }

    /** getWaypointFTTime: the longest wait at first, shrinking by a tenth of the difference with each journey. */
    @GameTest
    public void waitShrinksWithUse(GameTestHelper helper) {
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        LOTRWaypoint waypoint = LOTRWaypoint.HOBBITON;
        player.snapTo(waypoint.getXCoord(), 80.0, waypoint.getZCoord(), 0.0f, 0.0f);
        int first = LOTRFastTravel.getWaypointFTTime(waypoint, player, 1800, 180);
        helper.assertTrue(first == 1800 * 20, "the first wait is " + first);
        LOTRPlayerWaypoints.setWPUseCount(player, waypoint, 1);
        int second = LOTRFastTravel.getWaypointFTTime(waypoint, player, 1800, 180);
        helper.assertTrue(second == (180 + 1458) * 20, "the wait after one journey is " + second);
        helper.succeed();
    }
}
