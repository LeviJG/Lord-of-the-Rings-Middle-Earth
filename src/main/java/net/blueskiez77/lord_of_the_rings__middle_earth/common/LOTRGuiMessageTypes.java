package net.blueskiez77.lord_of_the_rings__middle_earth.common;

import java.util.HashSet;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.network.LOTRMenuPayloads;

import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/**
 * LOTRGuiMessageTypes: the one-time explanations a player is shown the first
 * time something happens, remembered once sent (LOTRPlayerData's
 * "SentMessageTypes").
 */
public enum LOTRGuiMessageTypes {
    FRIENDLY_FIRE("friendlyFire"), UTUMNO_WARN("utumnoWarn"), ENCHANTING("enchanting"), ALIGN_DRAIN("alignDrain");

    public final String messageName;

    LOTRGuiMessageTypes(String name) {
        this.messageName = name;
    }

    public Component getMessage() {
        return Component.translatable("lotr.gui.message." + this.messageName);
    }

    /** One of LOTRPlayerData's "SentMessageTypes" entries: a message's save name and whether it went out. */
    private record SentEntry(String message, boolean sent) {
        static final Codec<SentEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
                Codec.STRING.fieldOf("Message").forGetter(SentEntry::message),
                Codec.BOOL.fieldOf("Sent").forGetter(SentEntry::sent)).apply(i, SentEntry::new));
    }

    // TODO(release): remove the fallback to the port's earlier saves (PORT_PLAN E32).
    /**
     * LOTRPlayerData's "SentMessageTypes", the sent ones; a bare list of names is still read, as the
     * port's earlier saves wrote it.
     */
    private static final Codec<Set<String>> SENT_CODEC = Codec.withAlternative(
            SentEntry.CODEC.listOf().fieldOf("SentMessageTypes").codec().xmap(
                    entries -> entries.stream().filter(SentEntry::sent).map(SentEntry::message)
                            .collect(java.util.stream.Collectors.toUnmodifiableSet()),
                    names -> names.stream().sorted().map(name -> new SentEntry(name, true)).toList()),
            Codec.STRING.listOf().xmap(Set::copyOf, java.util.List::copyOf));

    /** The save names of the messages sent. */
    public static final AttachmentType<Set<String>> SENT_MESSAGES = AttachmentRegistry.create(
            Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "sent_messages"),
            builder -> builder.initializer(Set::of).persistent(SENT_CODEC).copyOnDeath());

    /** LOTRPlayerData.sendMessageIfNotReceived. */
    public static void sendMessageIfNotReceived(Player player, LOTRGuiMessageTypes message) {
        if (!(player instanceof ServerPlayer serverPlayer)) {
            return;
        }
        Set<String> sent = player.getAttachedOrCreate(SENT_MESSAGES);
        if (!sent.contains(message.messageName)) {
            Set<String> updated = new HashSet<>(sent);
            updated.add(message.messageName);
            player.setAttached(SENT_MESSAGES, Set.copyOf(updated));
            ServerPlayNetworking.send(serverPlayer, new LOTRMenuPayloads.Message(message.ordinal()));
        }
    }

    public static void init() {
    }
}
