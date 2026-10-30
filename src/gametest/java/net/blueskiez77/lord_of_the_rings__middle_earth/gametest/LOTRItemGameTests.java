package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.util.List;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRCombatItems;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRFoodItems;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRToolMaterials;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;

/** The items' game tests (PORT_PLAN, Track E6). */
public class LOTRItemGameTests {

    private record Expected(Item item, Holder<Attribute> attribute, double value) {
    }

    /**
     * Weapons deal the original's lotrWeaponDamage in all (the player's base 1 included -- one
     * less than 1.7.10, as vanilla's own swords lost one in 1.9), and armour gives
     * LOTRMaterial.toArmorMaterial's points.
     */
    @GameTest
    public void weaponsAndArmourKeepTheOriginalsFigures(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("weapons and armour");
        List<Expected> expected = List.of(
                // swordMithril: 5.0 + 4.
                new Expected(LOTRCombatItems.MITHRIL_SWORD, Attributes.ATTACK_DAMAGE, 9.0),
                // battleaxeMordor: 2.5 + 4 + 2.
                new Expected(LOTRCombatItems.MORDOR_BATTLEAXE, Attributes.ATTACK_DAMAGE, 8.5),
                // daggerMordor: 2.5 + 4 - 3.
                new Expected(LOTRCombatItems.MORDOR_DAGGER, Attributes.ATTACK_DAMAGE, 3.5),
                // MORDOR protection 0.6: chest round(0.4 x 0.6 x 25) = 6.
                new Expected(LOTRCombatItems.MORDOR_CHESTPLATE, Attributes.ARMOR, 6.0),
                new Expected(LOTRCombatItems.MORDOR_HELMET, Attributes.ARMOR, 2.0));
        for (Expected e : expected) {
            report.checked();
            ItemAttributeModifiers modifiers = new ItemStack(e.item()).getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS,
                    ItemAttributeModifiers.EMPTY);
            double total = e.attribute() == Attributes.ATTACK_DAMAGE ? 1.0 : 0.0;
            for (ItemAttributeModifiers.Entry entry : modifiers.modifiers()) {
                if (entry.attribute().equals(e.attribute())) {
                    total += entry.modifier().amount();
                }
            }
            if (Math.abs(total - e.value()) > 0.001) {
                report.problem(BuiltInRegistries.ITEM.getKey(e.item()) + ": " + total + ", not " + e.value());
            }
        }
        report.finish(helper);
    }

    /** LOTRItemFood's heal and saturation: lembas 20 / 2.0, the mallorn nut 4 / 0.4. */
    @GameTest
    public void foodKeepsTheOriginalsFigures(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("foods");
        checkFood(report, LOTRFoodItems.LEMBAS, 20, 2.0f);
        checkFood(report, LOTRFoodItems.MALLORN_NUT, 4, 0.4f);
        report.finish(helper);
    }

    /** The material's tool half: MORDOR 400 uses, speed 6, +2.5. */
    @GameTest
    public void toolMaterialKeepsTheOriginalsFigures(GameTestHelper helper) {
        helper.assertValueEqual(400, LOTRToolMaterials.MORDOR.durability(), "Mordor uses");
        helper.assertTrue(LOTRToolMaterials.MORDOR.speed() == 6.0f, "Mordor speed");
        helper.assertTrue(LOTRToolMaterials.MORDOR.attackDamageBonus() == 2.5f, "Mordor damage");
        helper.succeed();
    }

    private static void checkFood(LOTRGameTestReport report, Item item, int heal, float saturation) {
        report.checked();
        FoodProperties food = new ItemStack(item).get(DataComponents.FOOD);
        String id = BuiltInRegistries.ITEM.getKey(item).toString();
        if (food == null) {
            report.problem(id + ": not food");
            return;
        }
        if (food.nutrition() != heal) {
            report.problem(id + ": heals " + food.nutrition() + ", not " + heal);
        }
        // FoodProperties keeps saturation as nutrition x modifier x 2.
        if (Math.abs(food.saturation() - heal * saturation * 2.0f) > 0.001f) {
            report.problem(id + ": saturation " + food.saturation());
        }
    }
}
