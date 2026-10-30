package net.blueskiez77.lord_of_the_rings__middle_earth.mixin.client;

import java.util.List;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;

import org.jspecify.annotations.Nullable;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Adds the mixins for other mods only when that mod is there, so Mixin never goes looking for
 * a missing class (and warns about it): LOTRSodiumColorCacheMixin with Sodium.
 */
public final class LOTRClientMixinPlugin implements IMixinConfigPlugin {

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public @Nullable String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public @Nullable List<String> getMixins() {
        return FabricLoader.getInstance().isModLoaded("sodium") ? List.of("LOTRSodiumColorCacheMixin") : null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
