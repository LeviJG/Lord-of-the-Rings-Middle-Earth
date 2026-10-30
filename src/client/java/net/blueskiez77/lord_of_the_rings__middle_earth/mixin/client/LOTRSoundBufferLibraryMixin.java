package net.blueskiez77.lord_of_the_rings__middle_earth.mixin.client;

import java.io.IOException;
import java.io.InputStream;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;

import net.blueskiez77.lord_of_the_rings__middle_earth.client.sound.LOTRMusic;

import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** LOTRMusic: a music pack's track streams from its pack, not the resources. */
@Mixin(SoundBufferLibrary.class)
abstract class LOTRSoundBufferLibraryMixin {

    @WrapOperation(method = "lambda$getStream$0", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/packs/resources/ResourceProvider;open(Lnet/minecraft/resources/Identifier;)Ljava/io/InputStream;"))
    private InputStream lotr$openMusicTrack(ResourceProvider provider, Identifier location,
                                            Operation<InputStream> original) throws IOException {
        InputStream track = LOTRMusic.openTrack(location);
        return track != null ? track : original.call(provider, location);
    }
}
