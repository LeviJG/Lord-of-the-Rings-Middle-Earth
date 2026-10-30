package net.blueskiez77.lord_of_the_rings__middle_earth.common.item;

import com.mojang.serialization.Codec;

import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.achievement.LOTRAchievement;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.achievement.LOTRPlayerAchievements;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * LOTRPlayerData's alcoholTolerance: every bout of drunkenness adds to it, and it
 * makes the next drink a little less likely to take. Saved with the player under
 * the original's "Alcohol" key and kept through death, as the original's player
 * data was.
 */
public final class LOTRAlcoholTolerance {

    // TODO(release): remove the fallback to the port's earlier saves (PORT_PLAN E32).
    /** "Alcohol"; a bare number is still read, as the port's earlier saves wrote it. */
    private static final Codec<Integer> CODEC = Codec.withAlternative(
            Codec.INT.fieldOf("Alcohol").codec(), Codec.INT);

    public static final AttachmentType<Integer> TOLERANCE = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "alcohol_tolerance"),
            builder -> builder.initializer(() -> 0).persistent(CODEC).copyOnDeath());

    private LOTRAlcoholTolerance() {
    }

    public static int get(Player player) {
        return player.getAttachedOrCreate(TOLERANCE);
    }

    public static void set(Player player, int tolerance) {
        player.setAttached(TOLERANCE, tolerance);
        if (tolerance >= 250 && !player.level().isClientSide()) {
            LOTRPlayerAchievements.addAchievement(player, LOTRAchievement.GAIN_HIGH_ALCOHOL_TOLERANCE);
        }
    }

    /** decreaseAlcoholTolerance: a point less for each day (24000 ticks) the player is online. */
    public static void init() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (server.getTickCount() % 24000 != 0) {
                return;
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                int tolerance = get(player);
                if (tolerance > 0) {
                    set(player, tolerance - 1);
                }
            }
        });
    }
}
