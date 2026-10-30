package net.blueskiez77.lord_of_the_rings__middle_earth.common.item;

import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;

import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.core.component.DataComponents;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;

/**
 * LOTRWeaponStats.isRangedWeapon, and what LOTREventHandler.onLivingHurt did with it: a player
 * struck in melee while drawing a ranged weapon loses the draw. This was the mod's own rule;
 * neither 1.7.10's nor 26.2's vanilla stops a draw on a hit.
 */
public final class LOTRRangedWeapons {

    private LOTRRangedWeapons() {
    }

    public static void init() {
        PayloadTypeRegistry.clientboundPlay().register(StopItemUsePayload.TYPE, StopItemUsePayload.STREAM_CODEC);
        ServerLivingEntityEvents.AFTER_DAMAGE.register((entity, source, base, taken, blocked) ->
                meleeHitStopsDraw(entity, source));
    }

    /**
     * isRangedWeapon: ItemBow (the crossbows and blowgun with it), LOTRItemSpear and
     * LOTRItemThrowingAxe. The port's crossbows are vanilla crossbows and its spears are the
     * items carrying vanilla's kinetic-weapon component.
     */
    public static boolean isRangedWeapon(ItemStack stack) {
        return stack.getItem() instanceof ProjectileWeaponItem
                || stack.getItem() instanceof LOTRThrowingAxeItem
                || stack.has(DataComponents.KINETIC_WEAPON);
    }

    /** Only a blow struck by the attacker itself counts, not its arrow or other missile. */
    private static void meleeHitStopsDraw(LivingEntity entity, DamageSource source) {
        if (!(entity instanceof ServerPlayer player)
                || !(source.getEntity() instanceof LivingEntity attacker) || source.getDirectEntity() != attacker) {
            return;
        }
        if (player.isUsingItem() && isRangedWeapon(player.getUseItem())) {
            player.stopUsingItem();
            ServerPlayNetworking.send(player, new StopItemUsePayload());
        }
    }

    /** LOTRPacketStopItemUse: the client stops its draw too. */
    public record StopItemUsePayload() implements CustomPacketPayload {
        public static final Type<StopItemUsePayload> TYPE =
                new Type<>(Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "stop_item_use"));
        public static final StreamCodec<RegistryFriendlyByteBuf, StopItemUsePayload> STREAM_CODEC =
                StreamCodec.unit(new StopItemUsePayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
