package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTREntities;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.ai.LOTRNearestAttackableTargetGoal;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRHobbitEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRNPCAttributes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRNPCEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.gondor.LOTRGondorSoldierEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.mordor.LOTRMordorOrcEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRPlayerAlignments;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.quest.LOTRMiniQuest;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.quest.LOTRMiniQuestFactory;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.phys.Vec3;

/** The NPCs' game tests (PORT_PLAN, Tracks E12 and E13). */
public class LOTRNPCGameTests {
    private static final int SETTLE_TICKS = 40;

    /** A hobbit spawns with a hobbit's name (LOTRNames) and is still alive two seconds later. */
    @GameTest(maxTicks = SETTLE_TICKS + 20)
    public void hobbitSpawnsNamedAndLives(GameTestHelper helper) {
        LOTRHobbitEntity hobbit = helper.spawn(LOTREntities.HOBBIT, new BlockPos(1, 1, 1));
        String kindName = LOTREntities.HOBBIT.getDescription().getString();
        helper.assertFalse(hobbit.getNPCName().equals(kindName),
                "the hobbit has no name of its own, only \"" + kindName + "\"");
        helper.runAfterDelay(SETTLE_TICKS, () -> {
            helper.assertTrue(hobbit.isAlive(), "the hobbit died within " + SETTLE_TICKS + " ticks");
            helper.succeed();
        });
    }

    /**
     * LOTRNearestAttackableTargetGoal: a Mordor orc takes the nearer of two Gondor soldiers, and a
     * player only while the player stands below zero with Mordor.
     */
    @GameTest(maxTicks = 20)
    public void orcTargetsItsFoes(GameTestHelper helper) {
        LOTRMordorOrcEntity orc = helper.spawn(LOTREntities.MORDOR_ORC, new BlockPos(1, 1, 1));
        LOTRGondorSoldierEntity near = helper.spawn(LOTREntities.GONDOR_SOLDIER, new BlockPos(3, 1, 1));
        helper.spawn(LOTREntities.GONDOR_SOLDIER, new BlockPos(6, 1, 1));
        LOTRNearestAttackableTargetGoal factions = LOTRNearestAttackableTargetGoal.forFactions(orc);
        helper.assertTrue(factions.canUse(), "the orc found no Gondor soldier");
        factions.start();
        helper.assertTrue(orc.getTarget() == near, "the orc took " + orc.getTarget() + ", not the nearer soldier");
        orc.setTarget(null);

        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        Vec3 at = helper.absoluteVec(new Vec3(1.5, 1.0, 3.5));
        player.snapTo(at.x, at.y, at.z, 0.0f, 0.0f);
        LOTRNearestAttackableTargetGoal players = LOTRNearestAttackableTargetGoal.forPlayers(orc);
        LOTRPlayerAlignments.setAlignment(player, LOTRFaction.MORDOR, 50.0f);
        helper.assertFalse(players.canUse(), "the orc went for a player Mordor favours");
        LOTRPlayerAlignments.setAlignment(player, LOTRFaction.MORDOR, -10.0f);
        helper.assertTrue(players.canUse(), "the orc ignored a player Mordor hates");
        helper.succeed();
    }

    /**
     * A sample of the original's applyEntityAttributes figures on spawned NPCs: a plain one, one set
     * by its class, a random one, and the LOTR attributes.
     */
    @GameTest(maxTicks = 20)
    public void npcsKeepTheOriginalsStats(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("NPC stats");
        expect(report, helper.spawn(LOTREntities.MORDOR_ORC, new BlockPos(1, 1, 1)), Attributes.MAX_HEALTH, 20.0);
        expect(report, helper.spawn(LOTREntities.GONDOR_SOLDIER, new BlockPos(2, 1, 1)), LOTRNPCAttributes.NPC_RANGED_ACCURACY, 0.75);
        expect(report, helper.spawn(LOTREntities.MOUNTAIN_TROLL_CHIEFTAIN, new BlockPos(4, 1, 4)),
                LOTRNPCAttributes.THROWN_ROCK_DAMAGE, 8.0);
        for (int i = 0; i < 8; ++i) {
            LOTRNPCEntity warg = helper.spawn(LOTREntities.MORDOR_WARG, new BlockPos(1, 1, 3));
            double health = warg.getAttributeBaseValue(Attributes.MAX_HEALTH);
            report.checked();
            if (health < 20.0 || health > 32.0 || warg.getHealth() != warg.getMaxHealth()) {
                report.problem("a warg's health " + warg.getHealth() + " of " + health + ", not full within 20 to 32");
            }
            warg.discard();
        }
        report.finish(helper);
    }

    /** LOTRMiniQuestFactory.createQuest: a hobbit's quests are valid, its group's, and survive a save and a load. */
    @GameTest(maxTicks = 20)
    public void hobbitsOfferQuestsThatSave(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("hobbit quests");
        LOTRHobbitEntity hobbit = helper.spawn(LOTREntities.HOBBIT, new BlockPos(1, 1, 1));
        HolderLookup.Provider registries = helper.getLevel().registryAccess();
        for (int i = 0; i < 100; ++i) {
            LOTRMiniQuest quest = LOTRMiniQuestFactory.HOBBIT.createQuest(hobbit);
            report.checked();
            if (quest == null || !quest.isValidQuest()) {
                report.problem("no valid quest made: " + quest);
                continue;
            }
            LOTRMiniQuest loaded = LOTRMiniQuest.loadQuest(quest.save(registries), registries, null);
            report.checked();
            if (loaded == null || loaded.getClass() != quest.getClass() || !loaded.questUUID.equals(quest.questUUID)
                    || loaded.rewardFactor != quest.rewardFactor) {
                report.problem(quest.getClass().getSimpleName() + " does not come back from its save");
            }
        }
        report.finish(helper);
    }

    /** onSpawnWithEgg: a warg's rider enters the world once, with the warg, and sits on it. */
    @GameTest
    public void wargRidersSpawnWithTheirWarg(GameTestHelper helper) {
        riderSpawnsWithItsMount(helper, LOTREntities.MORDOR_WARG);
    }

    /** LOTREntityMordorSpider.onSpawnWithEgg: the same with a spider and its orc. */
    @GameTest
    public void spiderRidersSpawnWithTheirSpider(GameTestHelper helper) {
        riderSpawnsWithItsMount(helper, LOTREntities.MORDOR_SPIDER);
    }

    private static void riderSpawnsWithItsMount(GameTestHelper helper, EntityType<? extends LOTRNPCEntity> type) {
        ServerLevel level = helper.getLevel();
        BlockPos pos = helper.absolutePos(new BlockPos(1, 1, 1));
        for (int i = 0; i < 200; ++i) {
            LOTRNPCEntity warg = type.create(level, EntitySpawnReason.NATURAL);
            helper.assertTrue(warg != null, "no warg made");
            warg.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0.0f, 0.0f);
            warg.finalizeSpawn(level, level.getCurrentDifficultyAt(pos), EntitySpawnReason.NATURAL, null);
            if (warg.getPassengers().isEmpty()) {
                warg.discard();
                continue;
            }
            Entity rider = warg.getFirstPassenger();
            helper.assertTrue(level.getEntity(rider.getUUID()) == null, "the rider entered the world before its warg");
            level.addFreshEntityWithPassengers(warg);
            helper.assertTrue(level.getEntity(rider.getUUID()) == rider, "the rider never entered the world");
            helper.assertTrue(rider.getVehicle() == warg, "the rider is not on its warg");
            rider.discard();
            warg.discard();
            helper.succeed();
            return;
        }
        helper.fail("no warg in 200 came with a rider");
    }

    private static void expect(LOTRGameTestReport report, LOTRNPCEntity npc, Holder<Attribute> attribute, double value) {
        report.checked();
        double actual = npc.getAttributeBaseValue(attribute);
        if (actual != value) {
            report.problem(npc.getType().getDescriptionId() + " " + attribute.getRegisteredName() + ": " + actual + ", not " + value);
        }
        npc.discard();
    }
}
