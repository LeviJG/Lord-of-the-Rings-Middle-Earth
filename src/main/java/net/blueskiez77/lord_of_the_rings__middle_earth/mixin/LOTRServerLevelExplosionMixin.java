package net.blueskiez77.lord_of_the_rings__middle_earth.mixin;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRWorldGen;

import net.minecraft.server.level.ServerLevel;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * LOTREventHandler.onExplosionDetonate: every explosion in Middle-earth and Utumno is cancelled
 * before it starts -- no damage, no broken blocks, no sound. The creeper or TNT that set it off is
 * still gone. Every Level.explode overload ends in this one.
 */
@Mixin(ServerLevel.class)
abstract class LOTRServerLevelExplosionMixin {

    @Inject(method = "explode(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/damagesource/DamageSource;"
            + "Lnet/minecraft/world/level/ExplosionDamageCalculator;DDDFZLnet/minecraft/world/level/Level$ExplosionInteraction;"
            + "Lnet/minecraft/core/particles/ParticleOptions;Lnet/minecraft/core/particles/ParticleOptions;"
            + "Lnet/minecraft/util/random/WeightedList;Lnet/minecraft/core/Holder;)V", at = @At("HEAD"), cancellable = true)
    private void lotr$noExplosions(CallbackInfo ci) {
        ServerLevel level = (ServerLevel) (Object) this;
        if (level.dimension() == LOTRWorldGen.MIDDLE_EARTH || level.dimension() == LOTRWorldGen.UTUMNO) {
            ci.cancel();
        }
    }
}
