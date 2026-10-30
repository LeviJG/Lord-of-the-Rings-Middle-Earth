package net.blueskiez77.lord_of_the_rings__middle_earth.common.block;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTREntities;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTROrcBombEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRCombatItems;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRMiscItems;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.BlockSource;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.DispenserBlock;

/**
 * The mod's dispenser behaviours (the original's LOTRDispense* classes): the thrown items
 * through vanilla's projectile behaviour, and the orc bombs and Khamûl's fire jar their own.
 */
public final class LOTRDispenserBehaviours {

    private LOTRDispenserBehaviours() {
    }

    public static void init() {
        // The thrown things, each its own ProjectileItem: bolts, pebbles, darts, poisoned
        // arrows, fire pots, conkers, mystery webs, termites, throwing axes and plates.
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.CROSSBOW_BOLT);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.PEBBLE);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.TAURETHRIM_DART);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.POISONED_TAURETHRIM_DART);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.POISONED_ARROW);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.POISONED_CROSSBOW_BOLT);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.RHUNIC_FIRE_POT);
        DispenserBlock.registerProjectileBehavior(LOTRMiscItems.CONKER);
        DispenserBlock.registerProjectileBehavior(LOTRMiscItems.MYSTERY_WEB);
        DispenserBlock.registerProjectileBehavior(LOTRMiscItems.EXPLODING_TERMITE);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.IRON_THROWING_AXE);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.BRONZE_THROWING_AXE);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.DWARVEN_THROWING_AXE);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.BLUE_DWARVEN_THROWING_AXE);
        DispenserBlock.registerProjectileBehavior(LOTRCombatItems.LOSSARNACH_THROWING_AXE);
        LOTRBlocks.ALL_PLATES.forEach(plate -> DispenserBlock.registerProjectileBehavior(plate.asItem()));

        LOTRBlocks.ALL_ORC_BOMBS.forEach(bomb -> DispenserBlock.registerBehavior(bomb.asItem(), ORC_BOMB));
        DispenserBlock.registerBehavior(LOTRCombatBlocks.KHAMULS_FIRE_JAR.asItem(), FIRE_JAR);
    }

    /**
     * LOTRDispenseOrcBomb: a lit bomb in the block in front, burning the usual
     * {@code 40 + strength * 20}. The original also added {@code damage * 10}
     * to EntityTNTPrimed.fuse, but the bomb counts down its own orcBombFuse, so
     * that never changed anything. droppedByPlayer: it breaks terrain, which
     * every bomb in the port does.
     */
    private static final DefaultDispenseItemBehavior ORC_BOMB = new DefaultDispenseItemBehavior() {
        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            ServerLevel level = source.level();
            Direction facing = source.state().getValue(DispenserBlock.FACING);
            BlockPos pos = source.pos().relative(facing);
            if (stack.getItem() instanceof BlockItem blockItem) {
                LOTROrcBombEntity bomb = new LOTROrcBombEntity(LOTREntities.ORC_BOMB, level,
                        pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, null,
                        blockItem.getBlock().defaultBlockState());
                bomb.droppedByPlayer = true;
                level.addFreshEntity(bomb);
                stack.shrink(1);
            }
            return stack;
        }
    };

    /**
     * LOTRDispenseRhunFireJar: set the jar down in front if there is room --
     * without it going off, though a dispenser is powered by definition -- and
     * otherwise spit it out as an item.
     */
    private static final DefaultDispenseItemBehavior FIRE_JAR = new DefaultDispenseItemBehavior() {
        private final DefaultDispenseItemBehavior dropItem = new DefaultDispenseItemBehavior();

        @Override
        protected ItemStack execute(BlockSource source, ItemStack stack) {
            ServerLevel level = source.level();
            Direction facing = source.state().getValue(DispenserBlock.FACING);
            BlockPos pos = source.pos().relative(facing);
            if (level.getBlockState(pos).canBeReplaced()) {
                LOTRKhamulsFireJarBlock.explodeOnPlace = false;
                try {
                    level.setBlockAndUpdate(pos, LOTRCombatBlocks.KHAMULS_FIRE_JAR.defaultBlockState());
                } finally {
                    LOTRKhamulsFireJarBlock.explodeOnPlace = true;
                }
                stack.shrink(1);
                return stack;
            }
            return dropItem.dispense(source, stack);
        }
    };
}
