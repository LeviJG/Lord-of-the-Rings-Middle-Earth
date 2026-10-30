package net.blueskiez77.lord_of_the_rings__middle_earth.common;

import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;

import net.fabricmc.fabric.api.particle.v1.FabricParticleTypes;

import net.minecraft.core.Registry;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;

/**
 * The mod's own particles: the types LOTRClientProxy.spawnParticle took by name.
 * Their client providers are in LOTRParticleProviders. The elven glow is drawn
 * with vanilla particles instead (LOTRGlowStyle, the elven portal).
 */
public final class LOTRParticles {

    /** LOTREntityMorgulPortalFX: green, full-bright spell particles. */
    public static final SimpleParticleType MORGUL_PORTAL = register("morgul_portal");
    /** LOTREntityRiverWaterFX in the Morgul Vale's water colour ("morgulWater"). */
    public static final SimpleParticleType MORGUL_WATER = register("morgul_water");
    /** LOTREntityRiverWaterFX in corrupted Mirkwood's water colour ("mirkwoodWater"). */
    public static final SimpleParticleType MIRKWOOD_WATER = register("mirkwood_water");
    /** LOTREntityWaveFX ("wave"): a puff of spray riding in on the sea towards the shore. */
    public static final SimpleParticleType WAVE = register("wave");
    /** LOTREntityWhiteSmokeFX. */
    public static final SimpleParticleType WHITE_SMOKE = register("white_smoke");
    /** LOTREntityQuenditeSmokeFX: blue-green smoke off quendite grass. */
    public static final SimpleParticleType QUENDITE_SMOKE = register("quendite_smoke");
    /** LOTREntityChillFX: pale blue smoke that hangs and sinks, off a Chilling blow. */
    public static final SimpleParticleType CHILL = register("chill");
    /** LOTREntityUtumnoKillFX ("utumnoKill"): a dark flame running into an altar of Utumno. */
    public static final SimpleParticleType UTUMNO_KILL = register("utumno_kill");
    /** LOTREntityBlueFlameFX ("blueFlame"): an ordinary flame on the mod's sheet, off Gandalf's staff. */
    public static final SimpleParticleType BLUE_FLAME = register("blue_flame");
    /** LOTREntityElvenGlowFX ("elvenGlow", "elvenGlow_<hex>"): a tinted glow off elven lights and portals. */
    public static final ParticleType<ColorParticleOption> ELVEN_GLOW = Registry.register(BuiltInRegistries.PARTICLE_TYPE,
            Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "elven_glow"),
            FabricParticleTypes.complex(ColorParticleOption::codec, ColorParticleOption::streamCodec));
    /** LOTREntityMarshFlameFX: a long-lived flame, off the marsh lights. */
    public static final SimpleParticleType MARSH_FLAME = register("marsh_flame");
    /** LOTREntityMarshLightFX: a pale grey light, off the marsh lights. */
    public static final SimpleParticleType MARSH_LIGHT = register("marsh_light");
    /** LOTREntityLargeBlockFX of stone ("largeStone"): a stone chip four times the size, off thrown rocks and mountain trolls turned to stone. */
    public static final SimpleParticleType LARGE_STONE = register("large_stone");
    /** LOTREntityBossSpawnFX ("mtcSpawn"): chips of stone, dirt, gravel or sand twice the size, as the chieftain rises. */
    public static final SimpleParticleType MTC_SPAWN = register("mtc_spawn");
    /** LOTREntityLargeBlockFX of iron ("mtcArmor"): the chieftain's armour breaking away. */
    public static final SimpleParticleType MTC_ARMOR = register("mtc_armor");
    /** LOTREntityMTCHealFX ("mtcHeal"): a red wisp drawn from a troll to the chieftain it heals. */
    public static final SimpleParticleType MTC_HEAL = register("mtc_heal");
    /** LOTREntityBossSpawnFX of dirt or mallorn wood ("mEntSpawn"): the Mallorn Ent rising. */
    public static final SimpleParticleType MALLORN_ENT_SPAWN = register("mallorn_ent_spawn");
    /** LOTREntityLargeBlockFX of mallorn wood ("mEntJumpSmash"): the Mallorn Ent landing. */
    public static final SimpleParticleType MALLORN_ENT_JUMP_SMASH = register("mallorn_ent_jump_smash");
    /**
     * LOTREntityMallornEntHealFX ("mEntHeal_block_meta"): a large, weightless
     * fragment of a leaf block, tinted as the block is, drifting through walls --
     * leaves feeding the Mallorn Ent, a summoned tree's burst, the leaf bomb.
     */
    public static final ParticleType<BlockParticleOption> MALLORN_ENT_HEAL = Registry.register(
            BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "mallorn_ent_heal"),
            FabricParticleTypes.complex(BlockParticleOption::codec, BlockParticleOption::streamCodec));

    /**
     * LOTREntityLeafFX by its colour ("leafGold", "leafRed", "leafMirk", "leafGreen"): a falling leaf,
     * turning through six frames of the mod's particle sheet, gone when it lands.
     */
    public static final ParticleType<LOTRLeafParticleOptions> LEAF_GOLD = registerLeaf("leaf_gold");
    public static final ParticleType<LOTRLeafParticleOptions> LEAF_RED = registerLeaf("leaf_red");
    public static final ParticleType<LOTRLeafParticleOptions> LEAF_MIRK = registerLeaf("leaf_mirk");
    public static final ParticleType<LOTRLeafParticleOptions> LEAF_GREEN = registerLeaf("leaf_green");

    /** LOTREntityMusicFX ("music"): a note of a random colour drifting off a jazz elf in a solo. */
    public static final SimpleParticleType MUSIC = register("music");
    /** LOTREntityPickpocketFX ("pickpocket"): a spinning coin that falls and bounces, off a picked pocket. */
    public static final SimpleParticleType PICKPOCKET = register("pickpocket");
    /** LOTREntityPickpocketFailFX ("pickpocketFail"): a scrap of lint, off a pocket missed. */
    public static final SimpleParticleType PICKPOCKET_FAIL = register("pickpocket_fail");
    /** LOTREntityAngryFX ("angry"): a full-bright thundercloud over one who noticed a thief. */
    public static final SimpleParticleType ANGRY = register("angry");

    private LOTRParticles() {
    }

    /** The glow's tint, or LOTREntityElvenGlowFX's own turquoise with no colour named. */
    public static ColorParticleOption elvenGlow() {
        return ColorParticleOption.create(ELVEN_GLOW, 0.15f, 0.9f, 1.0f);
    }

    public static ColorParticleOption elvenGlow(int colour) {
        return ColorParticleOption.create(ELVEN_GLOW, 0xFF000000 | colour);
    }

    private static ParticleType<LOTRLeafParticleOptions> registerLeaf(String name) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE, Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, name),
                FabricParticleTypes.complex(LOTRLeafParticleOptions::codec, LOTRLeafParticleOptions::streamCodec));
    }

    private static SimpleParticleType register(String name) {
        return Registry.register(BuiltInRegistries.PARTICLE_TYPE,
                Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, name), FabricParticleTypes.simple());
    }

    public static void init() {
    }
}
