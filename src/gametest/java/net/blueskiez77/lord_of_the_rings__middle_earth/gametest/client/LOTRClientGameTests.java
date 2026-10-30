package net.blueskiez77.lord_of_the_rings__middle_earth.gametest.client;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.function.Supplier;

import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRParticles;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRAchievementsScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRFactionsScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRFellowshipsScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRMainMenuScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRMapScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRMenuScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTROptionsScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRRedBookScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRShieldsScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.client.gui.LOTRTitlesScreen;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.config.LOTRConfig;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRWorldChunkManager;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRWorldGen;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.biome.LOTRBiomes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.biome.variant.LOTRBiomeVariant;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.biome.variant.LOTRBiomeVariantStorage;

import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.core.BlockPos;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.levelgen.presets.WorldPreset;

import org.spongepowered.asm.mixin.MixinEnvironment;

/**
 * The client's game tests (PORT_PLAN, Track E26 onwards). Screenshots land in
 * build/run/clientGameTest/screenshots for the user to look over.
 */
public class LOTRClientGameTests implements FabricClientGameTest {
    /** Long enough for the menu's buttons and logo to finish fading in before the screenshot. */
    private static final int MENU_FADE_TICKS = 40;
    private static final int WORLD_TIMEOUT_TICKS = 6000;
    private static final int ENTITY_ROW = 22;

    @Override
    public void runTest(ClientGameTestContext context) {
        mainMenuOpens(context);
        everyClientMixinApplies(context);
        middleEarthWorldGeneratesAndItsScreensOpen(context);
    }

    /**
     * A real "Middle-earth" world: the player is sent there, the land generates, each chunk keeps the
     * variants the layers give, and every Red Book screen opens and draws there.
     */
    private static void middleEarthWorldGeneratesAndItsScreensOpen(ClientGameTestContext context) {
        ResourceKey<WorldPreset> preset = ResourceKey.create(Registries.WORLD_PRESET,
                Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "middle_earth"));
        try (TestSingleplayerContext world = context.worldBuilder().setUseConsistentSettings(false).adjustSettings(settings -> {
            for (WorldCreationUiState.WorldTypeEntry entry : settings.getNormalPresetList()) {
                if (entry.preset() != null && entry.preset().is(preset)) {
                    settings.setWorldType(entry);
                }
            }
        }).create()) {
            context.waitFor(client -> client.player != null && client.level != null
                    && client.level.dimension() == LOTRWorldGen.MIDDLE_EARTH, WORLD_TIMEOUT_TICKS);
            context.waitTicks(100);
            context.takeScreenshot("lotr_middle_earth_arrival");
            world.getServer().runOnServer(LOTRClientGameTests::variantsMatchTheLayers);
            screen(context, "lotr_menu", LOTRMenuScreen::new);
            screen(context, "lotr_map", LOTRMapScreen::new);
            screen(context, "lotr_factions", LOTRFactionsScreen::new);
            screen(context, "lotr_achievements", LOTRAchievementsScreen::new);
            screen(context, "lotr_red_book", LOTRRedBookScreen::new);
            screen(context, "lotr_fellowships", LOTRFellowshipsScreen::new);
            screen(context, "lotr_titles", LOTRTitlesScreen::new);
            screen(context, "lotr_shields", LOTRShieldsScreen::new);
            screen(context, "lotr_options", LOTROptionsScreen::new);
            context.runOnClient(client -> client.setScreenAndShow(null));
            particlesHaveProviders(context);
            naturalBlocksTurnTheGround(context, world);
            everyEntityDraws(context, world);
        }
    }

    /** Every entity of the mod's, set out before the camera without AI, so that each renderer runs. */
    /** Every particle the mod sends by name has its provider, the glow's tints among them. */
    private static void particlesHaveProviders(ClientGameTestContext context) {
        context.runOnClient(client -> {
            List<ParticleOptions> particles = new ArrayList<>(List.of(LOTRParticles.elvenGlow(), LOTRParticles.elvenGlow(0x5ADCFF)));
            BuiltInRegistries.PARTICLE_TYPE.stream()
                    .filter(type -> type instanceof SimpleParticleType
                            && LOTRMod.NAMESPACE.equals(BuiltInRegistries.PARTICLE_TYPE.getKey(type).getNamespace()))
                    .forEach(type -> particles.add((SimpleParticleType) type));
            for (ParticleOptions particle : particles) {
                if (client.particleEngine.createParticle(particle, client.player.getX(), client.player.getY() + 1.0,
                        client.player.getZ(), 0.0, 0.0, 0.0) == null) {
                    throw new AssertionError("no particle made of " + particle.getType());
                }
            }
        });
    }

    /** Dirt (26.2 turns it itself) beside coarse dirt (it does not), with "Natural blocks" on and off. */
    private static void naturalBlocksTurnTheGround(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            player.setGameMode(GameType.CREATIVE);
            ServerLevel level = player.level();
            BlockPos centre = player.blockPosition().above(60);
            for (int x = -12; x <= 12; ++x) {
                for (int z = -12; z <= 12; ++z) {
                    level.setBlockAndUpdate(centre.offset(x, 0, z), (x < 0 ? Blocks.DIRT : Blocks.COARSE_DIRT).defaultBlockState());
                }
            }
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, centre.getX() + 0.5, centre.getY() + 6.0, centre.getZ() + 0.5, Set.of(), 0.0f, 90.0f, true);
        });
        boolean natural = LOTRConfig.naturalBlocks;
        for (boolean on : new boolean[]{true, false}) {
            LOTRConfig.naturalBlocks = on;
            context.runOnClient(client -> client.levelExtractor.allChanged());
            context.waitTicks(60);
            context.takeScreenshot("lotr_natural_blocks_" + on);
        }
        LOTRConfig.naturalBlocks = natural;
        context.runOnClient(client -> client.levelExtractor.allChanged());
    }

    private static void everyEntityDraws(ClientGameTestContext context, TestSingleplayerContext world) {
        world.getServer().runOnServer(server -> {
            ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
            player.setGameMode(GameType.CREATIVE);
            ServerLevel level = player.level();
            double centreX = player.getX();
            double centreZ = player.getZ();
            double gridY = player.getY() + 4.0;
            int spot = 0;
            for (EntityType<?> type : BuiltInRegistries.ENTITY_TYPE) {
                if (!BuiltInRegistries.ENTITY_TYPE.getKey(type).getNamespace().equals(LOTRMod.NAMESPACE)) {
                    continue;
                }
                Entity entity = type.create(level, EntitySpawnReason.COMMAND);
                if (entity == null) {
                    continue;
                }
                double x = centreX - ENTITY_ROW * 1.5 + (spot / ENTITY_ROW) * 3.0;
                double z = centreZ - ENTITY_ROW * 1.5 + (spot % ENTITY_ROW) * 3.0;
                entity.snapTo(x, gridY, z, 90.0f, 0.0f);
                if (entity instanceof Mob mob) {
                    mob.setNoAi(true);
                }
                level.addFreshEntity(entity);
                ++spot;
            }
            // High over the middle of the grid, flying, looking straight down: all of it in view.
            player.getAbilities().flying = true;
            player.onUpdateAbilities();
            player.teleportTo(level, centreX, gridY + 42.0, centreZ, Set.of(), 0.0f, 90.0f, true);
        });
        context.waitTicks(60);
        context.takeScreenshot("lotr_every_entity");
    }

    private static void screen(ClientGameTestContext context, String name, Supplier<Screen> screen) {
        context.runOnClient(client -> client.setScreenAndShow(screen.get()));
        context.waitTicks(10);
        context.takeScreenshot(name);
    }

    /** What LOTRSpawnerNPCs reads (LOTRBiomeVariantStorage, E17) is what the layers give, and the land is the mod's. */
    private static void variantsMatchTheLayers(MinecraftServer server) {
        ServerLevel level = server.getLevel(LOTRWorldGen.MIDDLE_EARTH);
        ServerPlayer player = server.getPlayerList().getPlayers().getFirst();
        if (LOTRBiomes.of(level.getBiome(player.blockPosition())) == null) {
            throw new AssertionError("the player stands in " + level.getBiome(player.blockPosition()));
        }
        LOTRWorldChunkManager manager = LOTRWorldChunkManager.of(level);
        int x = player.blockPosition().getX() & ~15;
        int z = player.blockPosition().getZ() & ~15;
        for (int i = 0; i < 16; i += 5) {
            for (int k = 0; k < 16; k += 5) {
                LOTRBiomeVariant kept = LOTRBiomeVariantStorage.getBiomeVariantAt(level, x + i, z + k);
                LOTRBiomeVariant worked = manager.getBiomeVariantAt(x + i, z + k);
                if (kept != worked) {
                    throw new AssertionError("at " + (x + i) + ", " + (z + k) + " the chunk keeps " + kept + ", the layers give " + worked);
                }
            }
        }
    }

    /** With "Custom main menu" on, the title screen is the mod's own (LOTRGuiHandler.onGuiOpen). */
    private static void mainMenuOpens(ClientGameTestContext context) {
        context.waitForScreen(LOTRConfig.customMainMenu ? LOTRMainMenuScreen.class : TitleScreen.class);
        context.waitTicks(MENU_FADE_TICKS);
        context.takeScreenshot("lotr_main_menu");
    }

    /** Every mixin, client ones too, applies to its target in 26.2 (PORT_PLAN, Track E3). */
    private static void everyClientMixinApplies(ClientGameTestContext context) {
        context.runOnClient(client -> MixinEnvironment.getCurrentEnvironment().audit());
    }
}
