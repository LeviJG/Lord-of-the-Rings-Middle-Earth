package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.util.HashSet;
import java.util.Set;

import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRDamageTypes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRBuildingBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRDecorationBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRUtilityBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

/** Registration's game tests (PORT_PLAN, Track E1). */
public class LOTRRegistryGameTests {

    /**
     * Every LOTR tab builds (a stack listed twice in one tab throws) and every LOTR item is in
     * one of them, but for those the original kept out of creative: the bone block (a vanilla
     * duplicate), and what it never gave a tab -- the Utumno return portal pieces, the
     * Utumno entrance brick, goran (setCreativeTab(null)), the mechanised rail
     * (setCreativeTab(null)), the dyed feather, and the crops (vanilla BlockCrops, no tab).
     */
    @GameTest
    public void everyItemInACreativeTab(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("LOTR items and tabs");
        var parameters = new CreativeModeTab.ItemDisplayParameters(
                helper.getLevel().enabledFeatures(), true, helper.getLevel().registryAccess());
        Set<Item> listed = new HashSet<>();
        BuiltInRegistries.CREATIVE_MODE_TAB.entrySet().stream()
                .filter(entry -> entry.getKey().identifier().getNamespace().equals(LOTRMod.NAMESPACE))
                .forEach(entry -> {
                    try {
                        entry.getValue().buildContents(parameters);
                        entry.getValue().getDisplayItems().stream().map(ItemStack::getItem).forEach(listed::add);
                    } catch (RuntimeException e) {
                        report.problem("tab " + entry.getKey().identifier() + ": " + e.getMessage());
                    }
                });
        Set<Item> keptOut = Set.of(LOTRBuildingBlocks.BONE_BLOCK.asItem(),
                LOTRUtilityBlocks.UTUMNO_RETURN_PORTAL_BASE.asItem(), LOTRUtilityBlocks.UTUMNO_RETURN_LIGHT.asItem(),
                LOTRUtilityBlocks.UTUMNO_BRICK_ENTRANCE.asItem(),
                LOTRDecorationBlocks.GORAN.asItem(), LOTRDecorationBlocks.GORAN_ROCK.asItem(),
                LOTRUtilityBlocks.MECHANISED_RAIL.asItem(), LOTRItems.FEATHER_DYED,
                cropItem(LOTRUtilityBlocks.FLAX_CROP), cropItem(LOTRUtilityBlocks.LEEK_CROP),
                cropItem(LOTRUtilityBlocks.LETTUCE_CROP), cropItem(LOTRUtilityBlocks.PIPEWEED_CROP),
                cropItem(LOTRUtilityBlocks.TURNIP_CROP), cropItem(LOTRUtilityBlocks.YAM_CROP));
        BuiltInRegistries.ITEM.entrySet().stream()
                .filter(entry -> entry.getKey().identifier().getNamespace().equals(LOTRMod.NAMESPACE))
                .forEach(entry -> {
                    report.checked();
                    if (!listed.contains(entry.getValue()) && !keptOut.contains(entry.getValue())) {
                        report.problem(entry.getKey().identifier() + ": in no creative tab");
                    }
                });
        report.finish(helper);
    }

    /** A crop's own item: asItem() gives its seeds, which are BlockItems of the crop too. */
    private static Item cropItem(Block crop) {
        return BuiltInRegistries.ITEM.getValue(BuiltInRegistries.BLOCK.getKey(crop));
    }

    /** LOTRDamage's sources exist, and bypass armour as setDamageBypassesArmor made them. */
    @GameTest
    public void damageTypesBypassArmour(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("LOTR damage types");
        var damageTypes = helper.getLevel().registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE);
        for (ResourceKey<DamageType> key : Set.of(LOTRDamageTypes.PLANT_HURT, LOTRDamageTypes.POISON_DRINK)) {
            report.checked();
            damageTypes.get(key).ifPresentOrElse(
                    type -> {
                        if (!type.is(DamageTypeTags.BYPASSES_ARMOR)) {
                            report.problem(key.identifier() + ": not in #minecraft:bypasses_armor");
                        }
                    },
                    () -> report.problem(key.identifier() + ": not registered"));
        }
        report.finish(helper);
    }
}
