package net.blueskiez77.lord_of_the_rings__middle_earth.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.blueskiez77.lord_of_the_rings__middle_earth.client.world.LOTRBiomeColoursClient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.biome.Biome;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;

/**
 * LOTRClientLevelTintMixin's tints under Sodium, whose chunk builder reads each biome colour
 * through its own cache instead of ClientLevel.calculateBlockTint. Added only with Sodium
 * (LOTRClientMixinPlugin).
 */
@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.world.biome.LevelColorCache")
abstract class LOTRSodiumColorCacheMixin {
    @WrapOperation(method = "updateColorBuffers", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/ColorResolver;getColor(Lnet/minecraft/world/level/biome/Biome;DD)I"))
    private int lotr$middleEarthTint(ColorResolver resolver, Biome biome, double x, double z, Operation<Integer> original) {
        ClientLevel level = Minecraft.getInstance().level;
        Integer color = level == null ? null : LOTRBiomeColoursClient.resolve(level, resolver, biome, x, z);
        return color != null ? color : original.call(resolver, biome, x, z);
    }
}
