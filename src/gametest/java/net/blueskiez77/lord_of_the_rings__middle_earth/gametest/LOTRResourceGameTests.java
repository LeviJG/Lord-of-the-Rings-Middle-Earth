package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Set;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.Identifier;

/** Datagen and resources' game tests (PORT_PLAN, Track E32). */
public class LOTRResourceGameTests {

    /** Their block states come from LOTRConnectedBorderPlugin and LOTRGateBorders, not from a file. */
    private static final Set<String> BUILT_BLOCK_STATES = Set.of("daub", "drystone", "dwarven_door", "dwarven_gold_brick",
            "dwarven_mithril_brick", "dwarven_silver_brick", "gate_bronze_bars", "gate_iron_bars", "gate_wooden_cross",
            "ithildin_dwarven_door", "mithril_block");
    /** The original gave these no name either: nothing ever shows one. */
    private static final Set<String> UNNAMED = Set.of("block.lotr.elven_portal", "block.lotr.morgul_portal",
            "block.lotr.utumno_portal", "block.lotr.utumno_return_portal", "entity.lotr.alignment_bonus",
            "entity.lotr.sword_command_marker");

    /** What each of the mod's items, blocks and entities needs to show: its name, its item model, its block states. */
    @GameTest
    public void everythingRegisteredHasItsResources(GameTestHelper helper) throws IOException {
        LOTRGameTestReport report = new LOTRGameTestReport("resources");
        JsonObject lang;
        try (InputStream stream = resource("lang/en_us.json")) {
            lang = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
        }
        for (Identifier id : ours(BuiltInRegistries.ITEM)) {
            // LOTRTrollStatueItem names each outfit; LOTRFallenLeavesBlock names itself after its leaves.
            if (!id.getPath().equals("troll_statue") && !isFallenLeaves(id)) {
                name(report, lang, BuiltInRegistries.ITEM.getValue(id).getDescriptionId());
            }
            exists(report, "items/" + id.getPath() + ".json");
        }
        for (Identifier id : ours(BuiltInRegistries.BLOCK)) {
            if (!isFallenLeaves(id)) {
                name(report, lang, BuiltInRegistries.BLOCK.getValue(id).getDescriptionId());
                if (!BUILT_BLOCK_STATES.contains(id.getPath())) {
                    exists(report, "blockstates/" + id.getPath() + ".json");
                }
            }
        }
        for (Identifier id : ours(BuiltInRegistries.ENTITY_TYPE)) {
            name(report, lang, BuiltInRegistries.ENTITY_TYPE.getValue(id).getDescriptionId());
        }
        report.finish(helper);
    }

    /** Named and modelled by the leaves they fell from (LOTRFallenLeavesPlugin). */
    private static boolean isFallenLeaves(Identifier id) {
        return id.getPath().startsWith("fallen_") && id.getPath().endsWith("_leaves");
    }

    private static <T> Iterable<Identifier> ours(Registry<T> registry) {
        return registry.keySet().stream().filter(id -> id.getNamespace().equals(LOTRMod.NAMESPACE)).sorted().toList();
    }

    private static void name(LOTRGameTestReport report, JsonObject lang, String key) {
        report.checked();
        if (!lang.has(key) && !UNNAMED.contains(key)) {
            report.problem("no name for " + key);
        }
    }

    private static void exists(LOTRGameTestReport report, String path) throws IOException {
        report.checked();
        try (InputStream stream = resource(path)) {
            if (stream == null) {
                report.problem("no " + path);
            }
        }
    }

    private static InputStream resource(String path) {
        return LOTRResourceGameTests.class.getClassLoader().getResourceAsStream("assets/lotr/" + path);
    }
}
