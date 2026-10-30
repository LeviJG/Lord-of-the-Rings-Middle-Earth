package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.monster.zombie.Zombie;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.phys.Vec3;

/** The ranged weapons' game tests (PORT_PLAN, Track E6d). */
public class LOTRRangedWeaponGameTests {
    private static final BlockPos PLAYER_POS = new BlockPos(1, 1, 1);
    private static final BlockPos ZOMBIE_POS = new BlockPos(2, 1, 1);

    /** LOTREventHandler.onLivingHurt: a melee blow stops a player's bow draw. */
    @GameTest
    public void meleeHitStopsBowDraw(GameTestHelper helper) {
        ServerPlayer player = drawingPlayer(helper);
        Zombie zombie = attacker(helper, player);
        player.hurtServer(helper.getLevel(), helper.getLevel().damageSources().mobAttack(zombie), 1.0f);
        helper.assertFalse(player.isUsingItem(), "the player is still drawing after a melee hit");
        helper.succeed();
    }

    /** Only the attacker's own blow counts: a thrown missile leaves the draw alone. */
    @GameTest
    public void missileHitKeepsBowDraw(GameTestHelper helper) {
        ServerPlayer player = drawingPlayer(helper);
        Zombie zombie = attacker(helper, player);
        var snowball = EntityTypes.SNOWBALL.create(helper.getLevel(), EntitySpawnReason.TRIGGERED);
        DamageSource missile = helper.getLevel().damageSources().thrown(snowball, zombie);
        player.hurtServer(helper.getLevel(), missile, 1.0f);
        helper.assertTrue(player.isUsingItem(), "a missile stopped the player's draw");
        helper.succeed();
    }

    /**
     * A zombie set on the player: LOTRAttackRules (canNPCAttackEntity) lets a creature hurt a
     * player it is not hostile to only once the player is its target.
     */
    private static Zombie attacker(GameTestHelper helper, ServerPlayer player) {
        Zombie zombie = helper.spawn(EntityTypes.ZOMBIE, ZOMBIE_POS);
        zombie.setTarget(player);
        return zombie;
    }

    /** A test player drawing a bow, arrows to hand. */
    private static ServerPlayer drawingPlayer(GameTestHelper helper) {
        ServerPlayer player = LOTRTestPlayers.serverPlayer(helper);
        player.snapTo(helper.absoluteVec(Vec3.atBottomCenterOf(PLAYER_POS)));
        player.setItemInHand(InteractionHand.MAIN_HAND, new ItemStack(Items.BOW));
        player.getInventory().add(new ItemStack(Items.ARROW, 16));
        player.startUsingItem(InteractionHand.MAIN_HAND);
        helper.assertTrue(player.isUsingItem(), "the test player could not start drawing the bow");
        return player;
    }
}
