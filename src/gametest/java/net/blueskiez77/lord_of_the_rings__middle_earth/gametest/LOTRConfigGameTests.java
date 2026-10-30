package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRGuiMessageTypes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.config.LOTRConfig;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.config.LOTRConfigFile;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/** The config's game tests (PORT_PLAN, Track E2). */
public class LOTRConfigGameTests {

    /**
     * LOTRConfig.load's options, as category|type|name|default: every one the original read
     * but those the port dropped (Divergence register): "Melee attack meter" and "Enable
     * Attack Cooldown?" with the meter, and "Mutton Drops", "Fix render distance", "Fix /msg
     * exploit" and "Playerdata clearing interval".
     */
    private static final List<String> ORIGINAL_OPTIONS = List.of(
            "gameplay|B|Allow Banner Protection|true",
            "gameplay|B|Allow Self-Protecting Banners|true",
            "gameplay|B|NPCs give mini-quests|true",
            "gameplay|B|NPCs give bounty mini-quests|true",
            "gameplay|B|Enable Titles|true",
            "gameplay|B|Enable Fast Travel|true",
            "gameplay|B|Enable Fellowship creation|true",
            "gameplay|I|Fellowship maximum size|-1",
            "gameplay|B|Enable alignment drain|true",
            "gameplay|B|Enable Conquest|true",
            "gameplay|B|Remove Golden Apple recipes|true",
            "gameplay|B|Enable Middle-earth Portals|true",
            "gameplay|B|Enable Orc Skirmishes|true",
            "gameplay|B|Enchanting: Vanilla System|false",
            "gameplay|B|Enchanting: LOTR System|true",
            "gameplay|B|Enchanting: Auto-remove vanilla enchants|false",
            "gameplay|B|Enable Potion Brewing|true",
            "gameplay|I|Protection Warning Cooldown|20",
            "gameplay|B|Enable Drunken Messages|true",
            "gameplay|B|Middle-earth Respawning: Enable|true",
            "gameplay|I|Middle-earth Respawning: Bed Threshold|5000",
            "gameplay|I|Middle-earth Respawning: World Threshold|2000",
            "gameplay|I|Middle-earth Respawning: Min Respawn Range|500",
            "gameplay|I|Middle-earth Respawning: Max Respawn Range|1500",
            "gameplay|B|Generate map features|true",
            "gameplay|B|Generate fixed settlements|true",
            "gameplay|B|Hunger changes|true",
            "gameplay|B|Feast Mode|true",
            "gameplay|I|Force Hide/Show Map Locations|0",
            "gameplay|B|Enable Bandits|true",
            "gameplay|B|Enable Invasions|true",
            "gameplay|B|Enable hired unit levelling|true",
            "gameplay|B|Remove diamond armour recipes|false",
            "gameplay|B|Disable ender chests in Utumno|false",
            "gameplay|I|Prevent trader transport range|0",
            "gameplay|B|Disable lightning grief|false",
            "gameplay|B|Disable fire spread|false",
            "gameplay|B|Enable Villager trading|true",
            "gameplay|B|Strict faction title requirements|false",
            "gameplay|B|Invasion progress reverts|false",
            "gameplay|B|Hired units killed count towards x-bane modifiers|true",
            "gameplay|I|Custom waypoint minimum y-level|-1",
            "gui|B|Always show alignment|false",
            "gui|I|Alignment x-offset|0",
            "gui|I|Alignment y-offset|0",
            "gui|B|Display alignment above head|true",
            "gui|B|Sepia Map|false",
            "gui|B|OSRS Map|false",
            "gui|B|On-screen Compass|true",
            "gui|B|On-screen Compass Extra Info|true",
            "gui|B|Hired NPC Health Bars|true",
            "gui|B|Hired NPC Icons|true",
            "gui|B|Animated Elven blade glow|true",
            "gui|B|Immersive Speech|true",
            "gui|B|Immersive Speech Chat Logs|false",
            "gui|B|Map Labels|true",
            "gui|B|Map Labels - Conquest|true",
            "gui|B|Enable quest tracker|true",
            "gui|B|Flip quest tracker|false",
            "gui|B|Custom main menu|true",
            "gui|B|Fellow Player Health Bars|true",
            "gui|B|Inventory coin counts|true",
            "gui|B|Balrog Wings|true",
            "gui|B|Show permitted banner silhouettes|true",
            "environment|B|Middle-earth sky|true",
            "environment|B|Misty Misty Mountains|true",
            "environment|B|Ambience|true",
            "environment|B|Sun flare|true",
            "environment|I|Cloud range|1024",
            "environment|B|New weather|true",
            "environment|B|Snowy stone|true",
            "environment|B|Aurora|true",
            "environment|B|Natural blocks|true",
            "misc|B|Run language update helper|true",
            "misc|B|Check for updates|true",
            "misc|B|Structure Timelapse|false",
            "misc|I|Structure Timelapse Interval|5",
            "misc|B|Protect Hobbit Killers|false",
            "misc|B|Fix mob spawning lag|true",
            "misc|I|Mob spawn interval|0",
            "misc|I|Music Interval: Min.|30",
            "misc|I|Music Interval: Max.|150",
            "misc|B|Display music track|false",
            "misc|I|Menu Music Interval: Min.|10",
            "misc|I|Menu Music Interval: Max.|20",
            "misc|B|Custom Waypoint logging|false");

    /** Every option of the original is in lotr.cfg, in its category, with its type and default. */
    @GameTest
    public void everyOriginalOptionHasItsDefault(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("original options");
        LOTRConfigFile file = LOTRConfig.file();
        if (file == null) {
            helper.fail("LOTRConfig.setupAndLoad never ran");
            return;
        }
        Map<String, LOTRConfigFile.OptionView> inFile = new HashMap<>();
        for (String category : List.of(LOTRConfig.CATEGORY_GAMEPLAY, LOTRConfig.CATEGORY_GUI,
                LOTRConfig.CATEGORY_ENVIRONMENT, LOTRConfig.CATEGORY_MISC)) {
            file.options(category).forEach(view -> inFile.put(category + "|" + view.name(), view));
        }
        for (String row : ORIGINAL_OPTIONS) {
            report.checked();
            String[] parts = row.split("\\|");
            LOTRConfigFile.OptionView view = inFile.remove(parts[0] + "|" + parts[2]);
            if (view == null) {
                report.problem(parts[0] + "/" + parts[2] + ": missing");
            } else if (view.type() != parts[1].charAt(0)) {
                report.problem(parts[0] + "/" + parts[2] + ": type " + view.type() + ", not " + parts[1]);
            } else if (view.comment() == null || !view.comment().endsWith("default: " + parts[3] + "]")) {
                report.problem(parts[0] + "/" + parts[2] + ": default is not " + parts[3] + " (" + view.comment() + ")");
            }
        }
        // Options the mod asked for this session have a comment; one without was left by an old file.
        inFile.forEach((key, view) -> {
            if (view.comment() != null) {
                report.problem(key + ": not an option of the original");
            }
        });
        report.finish(helper);
    }

    /**
     * LOTRConfigFile reads a Forge 1.7.10 file -- quoted names, comments, an int whose name holds
     * a colon -- keeps what the mod does not ask for, and writes back what it reads.
     */
    @GameTest
    public void configFileKeepsTheOriginalLayout(GameTestHelper helper) throws IOException {
        Path dir = Files.createTempDirectory("lotr-config-test");
        Path path = dir.resolve("lotr.cfg");
        Files.writeString(path, String.join("\n",
                "# Configuration file",
                "",
                "dimension {",
                "    I:\"Middle-earth ID\"=100",
                "}",
                "",
                "gameplay {",
                "    # [default: true]",
                "    B:\"Enable Titles\"=false",
                "    B:\"Enable Conquest\"=12",
                "}",
                "",
                "misc {",
                "    I:\"Music Interval: Min.\"=45",
                "}",
                ""));
        LOTRConfigFile file = new LOTRConfigFile(path);
        file.load();
        helper.assertFalse(file.getBoolean("gameplay", "Enable Titles", true, null), "a saved false was not read");
        helper.assertTrue(file.getBoolean("gameplay", "Enable Conquest", true, null), "a bad value did not give the default");
        helper.assertValueEqual(45, file.getInt("misc", "Music Interval: Min.", 30, null), "a quoted name with a colon");
        helper.assertValueEqual(1024, file.getInt("environment", "Cloud range", 1024, null), "a missing option's default");
        file.save();

        LOTRConfigFile reread = new LOTRConfigFile(path);
        reread.load();
        helper.assertFalse(reread.getBoolean("gameplay", "Enable Titles", true, null), "a value lost on saving");
        helper.assertValueEqual(1024, reread.getInt("environment", "Cloud range", 7, null), "a new option not saved");
        helper.assertValueEqual(100, reread.getInt("dimension", "Middle-earth ID", 0, null), "an unasked option dropped");
        Files.delete(path);
        Files.delete(dir);
        helper.succeed();
    }

    /**
     * LOTREventHandler.onPlayerInteract: with vanilla enchanting off, the enchanting table does not
     * open, and the player is told why once (LOTRGuiMessageTypes.ENCHANTING).
     */
    @GameTest
    public void enchantingTableRefusedWithMessage(GameTestHelper helper) {
        BlockPos tablePos = new BlockPos(1, 1, 1);
        helper.setBlock(tablePos, Blocks.ENCHANTING_TABLE);
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        BlockPos absolute = helper.absolutePos(tablePos);
        player.snapTo(Vec3.atBottomCenterOf(absolute.east()));
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(absolute), Direction.UP, absolute, false);

        boolean enchanting = LOTRConfig.enchantingVanilla;
        LOTRConfig.enchantingVanilla = false;
        try {
            player.gameMode.useItemOn(player, helper.getLevel(), ItemStack.EMPTY, InteractionHand.MAIN_HAND, hit);
        } finally {
            LOTRConfig.enchantingVanilla = enchanting;
        }
        helper.assertTrue(player.containerMenu == player.inventoryMenu, "the enchanting table opened");
        Set<String> sent = player.getAttachedOrCreate(LOTRGuiMessageTypes.SENT_MESSAGES);
        helper.assertTrue(sent.contains("enchanting"), "the enchanting message was not sent");
        helper.succeed();
    }
}
