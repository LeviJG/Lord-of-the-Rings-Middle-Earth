package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.util.Map;
import java.util.Set;
import java.util.UUID;

import com.mojang.serialization.Codec;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRGuiMessageTypes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRAlignmentData;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRDimension;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFactionData;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRRankOptions;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRViewingFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fellowship.LOTRFellowship;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fellowship.LOTRFellowships;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRAlcoholTolerance;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRWorldTypeMiddleEarth;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRConquestGrid;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRStructureSpawning;

import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.nbt.ByteTag;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.level.storage.TagValueOutput;

/** Player data's game tests (PORT_PLAN, Track E9). */
public class LOTRPlayerDataGameTests {

    // TODO(release): drop the earlier-save checks with the fallbacks they test (PORT_PLAN E32).
    /**
     * The attachments save under LOTRPlayerData's own keys, read their own saves back, and still
     * read the bare values the port's earlier saves wrote.
     */
    @GameTest
    public void attachmentsKeepTheOriginalsKeys(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("attachment keys");
        checkBoolean(report, LOTRRankOptions.FEM_RANK_OVERRIDE, "FemRankOverride");
        checkBoolean(report, LOTRConquestGrid.CONQUEST_KILLS, "ConquestKills");
        checkBoolean(report, LOTRWorldTypeMiddleEarth.TELEPORTED_ME, "TeleportedME");
        checkBoolean(report, LOTRStructureSpawning.STRUCTURES_BANNED, "StructuresBanned");
        check(report, LOTRAlcoholTolerance.TOLERANCE, 7, "Alcohol");
        check(report, LOTRGuiMessageTypes.SENT_MESSAGES, Set.of("enchanting"), "SentMessageTypes");
        check(report, LOTRFactionData.FACTION_DATA,
                Map.of(LOTRFaction.GONDOR, new LOTRFactionData(1, 2, 3, 4, 5, 0.5f, true)), "FactionData");
        check(report, LOTRViewingFaction.VIEWING_FACTION,
                new LOTRViewingFaction(LOTRFaction.ROHAN, Map.of(LOTRDimension.DimensionRegion.WEST, LOTRFaction.GONDOR)),
                "PrevRegionFactions");

        report.checked();
        LOTRAlignmentData alignment = new LOTRAlignmentData(Map.of(LOTRFaction.GONDOR, 12.5f), LOTRFaction.GONDOR, true);
        Tag saved = LOTRAlignmentData.CODEC.encodeStart(NbtOps.INSTANCE, alignment).getOrThrow();
        if (!(saved instanceof CompoundTag tag) || !tag.contains("AlignmentMap") || !tag.contains("PledgeFac")
                || !tag.contains("HideAlignment")) {
            report.problem("alignment saved as " + saved);
        } else if (!LOTRAlignmentData.CODEC.parse(NbtOps.INSTANCE, saved).getOrThrow().equals(alignment)) {
            report.problem("alignment does not read back");
        }
        CompoundTag earlier = new CompoundTag();
        CompoundTag alignments = new CompoundTag();
        alignments.putFloat(LOTRFaction.GONDOR.codeName(), 12.5f);
        earlier.put("alignments", alignments);
        LOTRAlignmentData read = LOTRAlignmentData.CODEC.parse(NbtOps.INSTANCE, earlier).result().orElse(null);
        if (read == null || read.alignments().getOrDefault(LOTRFaction.GONDOR, 0.0f) != 12.5f) {
            report.problem("alignment's earlier save not read: " + read);
        }
        report.finish(helper);
    }

    /** A new player saves whole: one attachment failing to encode loses them all ("fabric:attachments"). */
    @GameTest
    public void newPlayerSavesWithoutProblems(GameTestHelper helper) {
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        ProblemReporter.Collector problems = new ProblemReporter.Collector();
        player.saveWithoutId(TagValueOutput.createWithContext(problems, helper.getLevel().registryAccess()));
        helper.assertTrue(problems.isEmpty(), "saving a new player: " + problems.getReport());
        helper.succeed();
    }

    /**
     * The fellowship payloads act only for whoever the original let act: a player outside the
     * fellowship can neither rename, disband, transfer nor change it.
     */
    @GameTest
    public void fellowshipActionsNeedTheOwner(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("fellowship permissions");
        UUID owner = UUID.randomUUID();
        UUID stranger = UUID.randomUUID();
        LOTRFellowships.createFellowship(owner, "E9 Fellowship", false);
        LOTRFellowship fs = LOTRFellowships.getFellowshipByName(owner, "E9 Fellowship");
        report.checked();
        if (fs == null) {
            report.problem("the fellowship was not created");
            report.finish(helper);
            return;
        }
        boolean pvp = fs.getPreventPVP();
        LOTRFellowships.renameFellowship(stranger, fs, "Renamed");
        LOTRFellowships.setFellowshipPreventPVP(stranger, fs, !pvp);
        LOTRFellowships.transferFellowship(stranger, fs, stranger, "stranger");
        LOTRFellowships.disbandFellowship(stranger, fs, "stranger");
        report.checked();
        if (!fs.getName().equals("E9 Fellowship") || fs.getPreventPVP() != pvp || !fs.isOwner(owner) || fs.isDisbanded()) {
            report.problem("a stranger changed it: " + fs.getName() + ", pvp " + fs.getPreventPVP()
                    + ", owner " + fs.isOwner(owner) + ", disbanded " + fs.isDisbanded());
        }
        LOTRFellowships.renameFellowship(owner, fs, "Renamed");
        LOTRFellowships.disbandFellowship(owner, fs, "owner");
        report.checked();
        if (!fs.getName().equals("Renamed") || !fs.isDisbanded()) {
            report.problem("the owner could not rename and disband it");
        }
        report.finish(helper);
    }

    private static void checkBoolean(LOTRGameTestReport report, AttachmentType<Boolean> type, String key) {
        check(report, type, true, key);
        report.checked();
        Boolean bare = type.persistenceCodec().parse(NbtOps.INSTANCE, ByteTag.valueOf(true)).result().orElse(null);
        if (!Boolean.TRUE.equals(bare)) {
            report.problem(type.identifier() + ": the bare earlier save not read");
        }
    }

    private static <T> void check(LOTRGameTestReport report, AttachmentType<T> type, T value, String key) {
        report.checked();
        Codec<T> codec = type.persistenceCodec();
        Tag saved = codec.encodeStart(NbtOps.INSTANCE, value).getOrThrow();
        if (!(saved instanceof CompoundTag tag) || !tag.contains(key)) {
            report.problem(type.identifier() + ": saved as " + saved + ", not under " + key);
            return;
        }
        if (!value.equals(codec.parse(NbtOps.INSTANCE, saved).getOrThrow())) {
            report.problem(type.identifier() + ": does not read back");
        }
    }
}
