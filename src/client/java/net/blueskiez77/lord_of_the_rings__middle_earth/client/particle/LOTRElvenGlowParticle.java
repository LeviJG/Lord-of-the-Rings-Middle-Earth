package net.blueskiez77.lord_of_the_rings__middle_earth.client.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.RisingParticle;
import net.minecraft.client.particle.SingleQuadParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

/**
 * LOTREntityElvenGlowFX: an EntityFlameFX living three times as long and drawn as the sheet's
 * firework flash, half a block across, tinted and fading out at 0.02 alpha a tick.
 */
public class LOTRElvenGlowParticle extends RisingParticle {

    public LOTRElvenGlowParticle(ClientLevel level, double x, double y, double z, double xd, double yd, double zd,
            ColorParticleOption colour, SpriteSet sprites, RandomSource random) {
        super(level, x, y, z, xd, yd, zd, sprites.get(random));
        setColor(colour.getRed(), colour.getGreen(), colour.getBlue());
        this.lifetime *= 3;
        this.alpha = 0.9f;
    }

    @Override
    public SingleQuadParticle.Layer getLayer() {
        return SingleQuadParticle.Layer.TRANSLUCENT;
    }

    @Override
    public void move(double x, double y, double z) {
        setBoundingBox(getBoundingBox().move(x, y, z));
        setLocationFromBoundingbox();
    }

    @Override
    public void tick() {
        super.tick();
        this.alpha = Math.max(0.0f, 0.9f - (this.age - 1) * 0.02f);
    }

    @Override
    public float getQuadSize(float partialTick) {
        return 0.25f + 0.002f * Mth.sin((this.age + partialTick - 1.0f) * 0.25f * Mth.PI);
    }

    @Override
    public int getLightCoords(float partialTick) {
        return LightCoordsUtil.addSmoothBlockEmission(super.getLightCoords(partialTick),
                (this.age + partialTick) / this.lifetime);
    }
}
