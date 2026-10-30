package net.blueskiez77.lord_of_the_rings__middle_earth.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRBowItem;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRCrossbowItem;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * LOTRTickHandlerClient.onFOVUpdate: the view narrows as a mod bow, blowgun or crossbow is drawn, and stays
 * narrowed while a loaded crossbow is held. Vanilla's own narrowing tests for Items.BOW alone.
 */
@Mixin(AbstractClientPlayer.class)
abstract class LOTRAbstractClientPlayerMixin {

    @ModifyReturnValue(method = "getFieldOfViewModifier", at = @At("RETURN"))
    private float lotr$narrowWhileDrawing(float modifier, boolean firstPerson, float effectScale) {
        AbstractClientPlayer player = (AbstractClientPlayer) (Object) this;
        float usage = -1.0f;
        if (player.isUsingItem()) {
            ItemStack using = player.getUseItem();
            int drawTicks = 0;
            if (using.getItem() instanceof LOTRBowItem bow) {
                drawTicks = bow.getDrawTicks();
            } else if (using.getItem() instanceof LOTRCrossbowItem) {
                drawTicks = CrossbowItem.getChargeDuration(using, player);
            }
            if (drawTicks > 0) {
                usage = (float) player.getTicksUsingItem() / drawTicks;
                usage = usage > 1.0f ? 1.0f : usage * usage;
            }
        }
        ItemStack held = player.getMainHandItem();
        if (held.getItem() instanceof LOTRCrossbowItem && CrossbowItem.isCharged(held)) {
            usage = 1.0f;
        }
        return usage < 0.0f ? modifier : modifier * Mth.lerp(effectScale, 1.0f, 1.0f - usage * 0.15f);
    }
}
