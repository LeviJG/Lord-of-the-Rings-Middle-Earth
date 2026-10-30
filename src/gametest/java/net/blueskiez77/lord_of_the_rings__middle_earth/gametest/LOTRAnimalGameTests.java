package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTREntities;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** Animals and mounts' game tests (PORT_PLAN, Track E14). */
public class LOTRAnimalGameTests {

    /**
     * The hostile mounts' applyEntityAttributes: a horse's 20 health, the boar's and elk's 3 attack
     * damage and the rhino's 4.
     */
    @GameTest(maxTicks = 20)
    public void animalsKeepTheOriginalsStats(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("animal stats");
        expect(report, helper.spawn(LOTREntities.HORSE, new BlockPos(1, 1, 1)), Attributes.MAX_HEALTH, 20.0);
        expect(report, helper.spawn(LOTREntities.WILD_BOAR, new BlockPos(3, 1, 1)), Attributes.ATTACK_DAMAGE, 3.0);
        expect(report, helper.spawn(LOTREntities.ELK, new BlockPos(1, 1, 3)), Attributes.ATTACK_DAMAGE, 3.0);
        expect(report, helper.spawn(LOTREntities.RHINO, new BlockPos(4, 1, 4)), Attributes.ATTACK_DAMAGE, 4.0);
        report.finish(helper);
    }

    private static void expect(LOTRGameTestReport report, LivingEntity animal, Holder<Attribute> attribute, double value) {
        report.checked();
        double actual = animal.getAttributeBaseValue(attribute);
        if (actual != value) {
            report.problem(animal.getType().getDescriptionId() + " " + attribute.getRegisteredName() + ": " + actual
                    + ", not " + value);
        }
        animal.discard();
    }
}
