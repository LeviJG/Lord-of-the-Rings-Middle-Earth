package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRCombatItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.projectile.arrow.Arrow;
import net.minecraft.world.item.ItemStack;

/** Projectiles and the other entities' game tests (PORT_PLAN, Track E15). */
public class LOTREntityGameTests {

    /** onLivingAttacked: a full set of galvorn turns an arrow, and the armour wears instead; less does not. */
    @GameTest
    public void galvornTurnsArrows(GameTestHelper helper) {
        ServerLevel level = helper.getLevel();
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        Arrow arrow = EntityTypes.ARROW.create(level, EntitySpawnReason.TRIGGERED);
        helper.assertTrue(arrow != null, "no arrow made");

        player.setItemSlot(EquipmentSlot.HEAD, new ItemStack(LOTRCombatItems.GALVORN_HELMET));
        player.setItemSlot(EquipmentSlot.CHEST, new ItemStack(LOTRCombatItems.GALVORN_CHESTPLATE));
        player.setItemSlot(EquipmentSlot.LEGS, new ItemStack(LOTRCombatItems.GALVORN_LEGGINGS));
        player.setItemSlot(EquipmentSlot.FEET, new ItemStack(LOTRCombatItems.GALVORN_BOOTS));
        float health = player.getHealth();
        boolean hurt = player.hurtServer(level, level.damageSources().arrow(arrow, null), 8.0f);
        helper.assertFalse(hurt || player.getHealth() < health, "an arrow got through full galvorn");
        helper.assertTrue(player.getItemBySlot(EquipmentSlot.CHEST).getDamageValue() > 0, "the galvorn took no wear");

        player.setItemSlot(EquipmentSlot.HEAD, ItemStack.EMPTY);
        player.invulnerableTime = 0;
        hurt = player.hurtServer(level, level.damageSources().arrow(arrow, null), 8.0f);
        helper.assertTrue(hurt && player.getHealth() < health, "an arrow was turned by three pieces of galvorn");
        helper.succeed();
    }
}
