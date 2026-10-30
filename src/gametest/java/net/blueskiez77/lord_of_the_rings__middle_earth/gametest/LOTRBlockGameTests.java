package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.util.List;
import java.util.Map;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRDamageTypes;
import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRBuildingBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRDecorationBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRGateBlock;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRUtilityBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRCombatItems;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRMaterialItems;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRToolItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.tags.DamageTypeTags;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.Identifier;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.phys.Vec3;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.FuelValues;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootTable;

/** The blocks' game tests (PORT_PLAN, Track E4). */
public class LOTRBlockGameTests {

    /** Every LOTR block that names a loot table has one: none silently drops nothing. */
    @GameTest
    public void everyBlockLootTableExists(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("blocks with a loot table");
        var lootTables = helper.getLevel().getServer().reloadableRegistries();
        BuiltInRegistries.BLOCK.entrySet().stream()
                .filter(entry -> entry.getKey().identifier().getNamespace().equals(LOTRMod.NAMESPACE))
                .forEach(entry -> entry.getValue().getLootTable().ifPresent(key -> {
                    report.checked();
                    if (lootTables.getLootTable(key) == LootTable.EMPTY) {
                        report.problem(entry.getKey().identifier() + ": no loot table " + key.identifier());
                    }
                }));
        report.finish(helper);
    }

    /** A block's strength as the original had it, and its light. */
    private record Strength(Block block, float hardness, float resistance, SoundType sound, int light) {
        Strength(Block block, float hardness, float resistance, SoundType sound) {
            this(block, hardness, resistance, sound, 0);
        }
    }

    /**
     * Building blocks keep the original's strength: hardness, and blast resistance as 1.7.10
     * worked it out (setResistance x 3 / 5, or the hardness if higher), with its step sound.
     */
    @GameTest
    public void buildingBlocksKeepTheirStrength(GameTestHelper helper) {
        checkStrengths(helper, "building blocks", List.of(
                new Strength(LOTRBuildingBlocks.ARNOR_BRICK, 1.5f, 6.0f, SoundType.STONE),
                new Strength(LOTRBuildingBlocks.MITHRIL_ORE, 4.0f, 6.0f, SoundType.STONE),
                new Strength(LOTRBuildingBlocks.TIN_ORE, 3.0f, 3.0f, SoundType.STONE),
                new Strength(LOTRBuildingBlocks.MITHRIL_BLOCK, 5.0f, 6.0f, SoundType.METAL),
                new Strength(LOTRBuildingBlocks.CLAY_TILE, 1.25f, 4.2f, SoundType.STONE),
                new Strength(LOTRBuildingBlocks.WHITE_SAND, 0.5f, 0.5f, SoundType.SAND),
                new Strength(LOTRBuildingBlocks.CORAL_REEF, 1.0f, 3.0f, SoundType.STONE),
                new Strength(LOTRBuildingBlocks.MALLORN_PLANKS, 2.0f, 3.0f, SoundType.WOOD),
                new Strength(LOTRBuildingBlocks.GLOWING_DWARVEN_BRICK, 1.5f, 6.0f, SoundType.STONE, 15)));
    }

    /** Decoration blocks likewise; the web takes today's cobweb sound (1.7.10's had none). */
    @GameTest
    public void decorationBlocksKeepTheirStrength(GameTestHelper helper) {
        checkStrengths(helper, "decoration blocks", List.of(
                new Strength(LOTRDecorationBlocks.MALLORN_LEAVES, 0.2f, 0.2f, SoundType.GRASS),
                new Strength(LOTRDecorationBlocks.MALLORN_SAPLING, 0.0f, 0.0f, SoundType.GRASS),
                new Strength(LOTRDecorationBlocks.GRAPEVINE, 2.0f, 3.0f, SoundType.WOOD),
                new Strength(LOTRDecorationBlocks.WEB_UNGOLIANT, 2.0f, 2.0f, SoundType.COBWEB),
                new Strength(LOTRDecorationBlocks.ROPE, 0.4f, 0.4f, SoundType.WOOL)));
    }

    /** Utility blocks likewise: gates, a forge (unlit), a bed, the rail and the elven portal. */
    @GameTest
    public void utilityBlocksKeepTheirStrength(GameTestHelper helper) {
        checkStrengths(helper, "utility blocks", List.of(
                new Strength(LOTRUtilityBlocks.WOODEN_GATE, 4.0f, 3.0f, SoundType.WOOD),
                new Strength(LOTRUtilityBlocks.SILVER_GATE, 4.0f, 6.0f, SoundType.METAL),
                new Strength(LOTRUtilityBlocks.DWARVEN_FORGE, 4.0f, 4.0f, SoundType.STONE),
                new Strength(LOTRUtilityBlocks.GALADHRIM_BED, 0.2f, 0.2f, SoundType.WOOD),
                new Strength(LOTRUtilityBlocks.MECHANISED_RAIL, 0.7f, 0.7f, SoundType.METAL),
                new Strength(LOTRUtilityBlocks.ELVEN_PORTAL, -1.0f, 0.0f, SoundType.GLASS, 13)));
    }

    /**
     * LOTRBlockGate.activateGate: one panel opens the whole gate -- every panel in its plane
     * facing the same way -- and a panel turned the other way stays as it was.
     */
    @GameTest
    public void gateOpensAsOne(GameTestHelper helper) {
        BlockState panel = LOTRUtilityBlocks.WOODEN_GATE.defaultBlockState().setValue(LOTRGateBlock.FACING, Direction.NORTH);
        List<BlockPos> gate = List.of(new BlockPos(1, 1, 1), new BlockPos(2, 1, 1), new BlockPos(1, 2, 1), new BlockPos(2, 2, 1));
        gate.forEach(pos -> helper.setBlock(pos, panel));
        BlockPos turned = new BlockPos(3, 1, 1);
        helper.setBlock(turned, panel.setValue(LOTRGateBlock.FACING, Direction.EAST));
        ((LOTRGateBlock) LOTRUtilityBlocks.WOODEN_GATE).activateGate(helper.getLevel(), helper.absolutePos(gate.get(0)));
        for (BlockPos pos : gate) {
            helper.assertBlockProperty(pos, LOTRGateBlock.OPEN, true);
        }
        helper.assertBlockProperty(turned, LOTRGateBlock.OPEN, false);
        helper.succeed();
    }

    private static void checkStrengths(GameTestHelper helper, String checked, List<Strength> expected) {
        LOTRGameTestReport report = new LOTRGameTestReport(checked);
        for (Strength strength : expected) {
            report.checked();
            BlockState state = strength.block().defaultBlockState();
            String id = BuiltInRegistries.BLOCK.getKey(strength.block()).toString();
            if (state.getDestroySpeed(helper.getLevel(), BlockPos.ZERO) != strength.hardness()) {
                report.problem(id + ": hardness " + state.getDestroySpeed(helper.getLevel(), BlockPos.ZERO));
            }
            if (Math.abs(strength.block().getExplosionResistance() - strength.resistance()) > 0.001f) {
                report.problem(id + ": blast resistance " + strength.block().getExplosionResistance());
            }
            if (state.getSoundType() != strength.sound()) {
                report.problem(id + ": wrong step sound");
            }
            if (state.getLightEmission() != strength.light()) {
                report.problem(id + ": light " + state.getLightEmission());
            }
        }
        report.finish(helper);
    }

    /** LOTREventHandler.getBurnTime: the mod's own fuels burn as long as they did. */
    @GameTest
    public void modFuelsBurn(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("fuels");
        FuelValues fuel = helper.getLevel().fuelValues();
        Map<ItemLike, Integer> burnTimes = Map.of(
                LOTRMaterialItems.DURNOR, 600,
                LOTRBuildingBlocks.NAURITE_BLOCK, 6000,
                LOTRMaterialItems.MALLORN_STICK, 100,
                LOTRToolItems.MALLORN_PICKAXE, 200,
                LOTRCombatItems.MALLORN_SWORD, 200,
                Items.SUGAR_CANE, 100,
                LOTRDecorationBlocks.REEDS, 100,
                LOTRDecorationBlocks.CORN_STALK, 100,
                LOTRDecorationBlocks.MALLORN_SAPLING, 100);
        burnTimes.forEach((item, ticks) -> {
            report.checked();
            int actual = fuel.burnDuration(new ItemStack(item));
            if (actual != ticks) {
                report.problem(BuiltInRegistries.ITEM.getKey(item.asItem()) + ": burns " + actual + ", not " + ticks);
            }
        });
        report.finish(helper);
    }

    /** plant_hurt and poison_drink are in no_knockback: 26.2 pushes at random for damage with no source, as 1.7.10 did not. */
    @GameTest
    public void plantsHurtWithoutKnockback(GameTestHelper helper) {
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        player.setDeltaMovement(Vec3.ZERO);
        float health = player.getHealth();
        player.hurtServer(helper.getLevel(), LOTRDamageTypes.plantHurt(helper.getLevel()), 1.0f);
        helper.assertTrue(player.getHealth() < health, "the plant did no damage");
        helper.assertTrue(player.getDeltaMovement().equals(Vec3.ZERO), "the plant knocked back: " + player.getDeltaMovement());
        helper.assertTrue(helper.getLevel().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE)
                .getOrThrow(ResourceKey.create(Registries.DAMAGE_TYPE, Identifier.fromNamespaceAndPath("lotr", "poison_drink")))
                .is(DamageTypeTags.NO_KNOCKBACK), "poison drink can knock back");
        helper.succeed();
    }
}
