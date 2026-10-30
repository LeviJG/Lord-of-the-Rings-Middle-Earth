package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.enchant.LOTRModifier;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.enchant.LOTRModifiers;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRCombatItems;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRStoryItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

/** The modifiers' game tests (PORT_PLAN, Track E8). */
public class LOTRModifierGameTests {

    /** LOTREnchantmentHelper.applyRandomEnchantments: the barrow blade is Wightbane, Sting Spiderbane. */
    @GameTest
    public void banesComeWithTheirBlades(GameTestHelper helper) {
        RandomSource random = RandomSource.create(1L);
        ItemStack barrowBlade = new ItemStack(LOTRCombatItems.BARROW_BLADE);
        LOTRModifiers.applyRandom(barrowBlade, random, false);
        helper.assertTrue(LOTRModifiers.get(barrowBlade).contains(LOTRModifier.BANE_WIGHT), "the barrow blade is no Wightbane");
        ItemStack sting = new ItemStack(LOTRStoryItems.STING);
        LOTRModifiers.applyRandom(sting, random, false);
        helper.assertTrue(LOTRModifiers.get(sting).contains(LOTRModifier.BANE_SPIDER), "Sting is no Spiderbane");
        helper.succeed();
    }

    /** A thousand rolls never give a weight-0 modifier (a bane, a special) or a skilful one unskilled. */
    @GameTest
    public void randomRollsKeepToTheirWeights(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("random rolls");
        RandomSource random = RandomSource.create(2L);
        for (int i = 0; i < 1000; i++) {
            report.checked();
            ItemStack sword = new ItemStack(LOTRCombatItems.GONDOR_SWORD);
            LOTRModifiers.applyRandom(sword, random, false);
            for (LOTRModifier modifier : LOTRModifiers.get(sword)) {
                if (modifier.weight() <= 0 || modifier.isSkilful()) {
                    report.problem("rolled " + modifier.getSerializedName());
                }
            }
        }
        report.finish(helper);
    }
}
