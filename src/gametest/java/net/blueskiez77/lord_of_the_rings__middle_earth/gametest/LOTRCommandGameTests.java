package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.util.List;

import com.mojang.brigadier.CommandDispatcher;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.commands.CommandSourceStack;
import net.minecraft.gametest.framework.GameTestHelper;

/** Commands' game tests (PORT_PLAN, Track E25). */
public class LOTRCommandGameTests {

    /** Every command is there, the original's three dedicated-server ones too (register, Commands). */
    @GameTest
    public void everyCommandIsRegistered(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("commands");
        CommandDispatcher<CommandSourceStack> dispatcher = helper.getLevel().getServer().getCommands().getDispatcher();
        for (String name : List.of("lotr_time", "alignment", "fastTravelClock", "wpCooldown", "lotrDate", "lotrWaypoints",
                "lotrAchievement", "strTimelapse", "alignmentsee", "fellowship", "fmsg", "fchat", "alignmentZones",
                "lotrEnchant", "spawnDamping", "facRelations", "pledgeCooldown", "conquest", "invasion",
                "banStructures", "allowStructures", "opHideMap")) {
            report.checked();
            if (dispatcher.getRoot().getChild(name) == null) {
                report.problem("no /" + name);
            }
        }
        report.finish(helper);
    }

    /** /fchat is /fmsg by another name. */
    @GameTest
    public void fchatRedirectsToFmsg(GameTestHelper helper) {
        CommandDispatcher<CommandSourceStack> dispatcher = helper.getLevel().getServer().getCommands().getDispatcher();
        helper.assertTrue(dispatcher.getRoot().getChild("fchat").getRedirect() == dispatcher.getRoot().getChild("fmsg"),
                "/fchat does not lead to /fmsg");
        helper.succeed();
    }
}
