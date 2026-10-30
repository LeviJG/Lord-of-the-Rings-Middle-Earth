package net.blueskiez77.lord_of_the_rings__middle_earth.common.config;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRGuiMessageTypes;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.event.player.UseEntityCallback;

import net.minecraft.core.component.DataComponents;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/**
 * The vanilla features LOTREventHandler switched off by config: the
 * enchanting table (onPlayerInteract, with "Enchanting: Vanilla System" off),
 * the brewing stand ("Enable Potion Brewing"), villager trading
 * (onEntityInteract, "Enable Villager trading"), and -- with "Enchanting:
 * Auto-remove vanilla enchants" -- the vanilla enchantments on anything a
 * player carries, stripped every three seconds (autoRemoveVanillaEnchantments;
 * not in creative, and never from a fishing rod).
 *
 * <p>A player is told once why the enchanting table will not open
 * (LOTRGuiMessageTypes.ENCHANTING).
 */
public final class LOTRConfigRules {

    private LOTRConfigRules() {
    }

    public static void init() {
        // Refused on the server only: a client-side FAIL would keep the click from reaching
        // the server at all, and with it the enchanting message.
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            if (level.isClientSide()) {
                return InteractionResult.PASS;
            }
            BlockState state = level.getBlockState(hit.getBlockPos());
            if (state.is(Blocks.ENCHANTING_TABLE) && !LOTRConfig.isEnchantingEnabled(level)) {
                LOTRGuiMessageTypes.sendMessageIfNotReceived(player, LOTRGuiMessageTypes.ENCHANTING);
                return InteractionResult.FAIL;
            }
            if (state.is(Blocks.BREWING_STAND) && !LOTRConfig.enablePotionBrewing) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        UseEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
            if (!level.isClientSide() && entity instanceof AbstractVillager && !LOTRConfig.enableVillagerTrading) {
                return InteractionResult.FAIL;
            }
            return InteractionResult.PASS;
        });
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (!LOTRConfig.enchantingAutoRemoveVanilla) {
                return;
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                if (player.tickCount % 60 == 0) {
                    for (int i = 0; i < player.getInventory().getContainerSize(); ++i) {
                        dechant(player.getInventory().getItem(i), player);
                    }
                }
            }
        });
    }

    /** LOTREventHandler.dechant. */
    public static void dechant(ItemStack stack, Player player) {
        if (!player.isCreative() && stack.isEnchanted() && !(stack.getItem() instanceof FishingRodItem)) {
            stack.set(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY);
        }
    }
}
