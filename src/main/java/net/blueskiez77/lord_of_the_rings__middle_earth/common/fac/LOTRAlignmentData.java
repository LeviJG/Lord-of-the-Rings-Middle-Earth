package net.blueskiez77.lord_of_the_rings__middle_earth.common.fac;

import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import com.mojang.datafixers.util.Pair;
import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.Decoder;
import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public record LOTRAlignmentData(Map<LOTRFaction, Float> alignments,
                                LOTRFaction pledgeFaction,
                                boolean hideAlignment) {
    public static final LOTRAlignmentData EMPTY = new LOTRAlignmentData(Map.of(), null, false);

    /** One of LOTRPlayerData's "AlignmentMap" entries. */
    private record AlignmentEntry(LOTRFaction faction, float alignment) {
        static final Codec<AlignmentEntry> CODEC = RecordCodecBuilder.create(i -> i.group(
                LOTRFaction.CODEC.fieldOf("Faction").forGetter(AlignmentEntry::faction),
                Codec.FLOAT.fieldOf("AlignF").forGetter(AlignmentEntry::alignment)).apply(i, AlignmentEntry::new));
    }

    /** LOTRPlayerData's own keys: "AlignmentMap" (Faction, AlignF), "PledgeFac", "HideAlignment". */
    private static final Codec<LOTRAlignmentData> ORIGINAL_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    AlignmentEntry.CODEC.listOf().optionalFieldOf("AlignmentMap", List.of())
                            .forGetter(data -> data.alignments().entrySet().stream()
                                    .map(e -> new AlignmentEntry(e.getKey(), e.getValue())).toList()),
                    LOTRFaction.CODEC.optionalFieldOf("PledgeFac")
                            .forGetter(data -> Optional.ofNullable(data.pledgeFaction())),
                    Codec.BOOL.optionalFieldOf("HideAlignment", false)
                            .forGetter(LOTRAlignmentData::hideAlignment))
            .apply(instance, (entries, pledge, hide) -> {
                Map<LOTRFaction, Float> alignments = new EnumMap<>(LOTRFaction.class);
                entries.forEach(e -> alignments.put(e.faction(), e.alignment()));
                return new LOTRAlignmentData(alignments, pledge.orElse(null), hide);
            }));

    /** The port's earlier layout, still read. */
    private static final Codec<LOTRAlignmentData> PORT_CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    Codec.unboundedMap(LOTRFaction.CODEC, Codec.FLOAT)
                            .optionalFieldOf("alignments", Map.of())
                            .forGetter(LOTRAlignmentData::alignments),
                    LOTRFaction.CODEC
                            .optionalFieldOf("pledgeFaction")
                            .forGetter(data -> Optional.ofNullable(data.pledgeFaction())),
                    Codec.BOOL
                            .optionalFieldOf("hideAlignment", false)
                            .forGetter(LOTRAlignmentData::hideAlignment))
            .apply(instance, (alignments, pledge, hide) ->
                    new LOTRAlignmentData(alignments, pledge.orElse(null), hide)));

    // TODO(release): remove the fallback to the port's earlier saves (PORT_PLAN E32).
    /** Saved in the original's keys; a save holding the port's earlier keys is read by those. */
    public static final Codec<LOTRAlignmentData> CODEC = Codec.of(ORIGINAL_CODEC, new Decoder<>() {
        @Override
        public <T> DataResult<Pair<LOTRAlignmentData, T>> decode(DynamicOps<T> ops, T input) {
            boolean earlier = ops.getMap(input).result().filter(map -> map.get("alignments") != null
                    || map.get("pledgeFaction") != null || map.get("hideAlignment") != null).isPresent();
            return (earlier ? PORT_CODEC : ORIGINAL_CODEC).decode(ops, input);
        }
    });

    public static final StreamCodec<RegistryFriendlyByteBuf, LOTRAlignmentData> STREAM_CODEC =
            StreamCodec.of(LOTRAlignmentData::encode, LOTRAlignmentData::decode);

    private static void encode(RegistryFriendlyByteBuf buf, LOTRAlignmentData data) {
        buf.writeVarInt(data.alignments.size());
        for (Map.Entry<LOTRFaction, Float> entry : data.alignments.entrySet()) {
            buf.writeUtf(entry.getKey().codeName());
            buf.writeFloat(entry.getValue());
        }
        buf.writeBoolean(data.pledgeFaction != null);
        if (data.pledgeFaction != null) {
            buf.writeUtf(data.pledgeFaction.codeName());
        }
        buf.writeBoolean(data.hideAlignment);
    }

    private static LOTRAlignmentData decode(RegistryFriendlyByteBuf buf) {
        int size = buf.readVarInt();
        Map<LOTRFaction, Float> map = new HashMap<>();
        for (int i = 0; i < size; i++) {
            LOTRFaction fac = LOTRFaction.forName(buf.readUtf());
            float value = buf.readFloat();
            if (fac != null) {
                map.put(fac, value);
            }
        }
        LOTRFaction pledge = buf.readBoolean() ? LOTRFaction.forName(buf.readUtf()) : null;
        boolean hide = buf.readBoolean();
        return new LOTRAlignmentData(map, pledge, hide);
    }

    public float getAlignment(LOTRFaction faction) {
        if (faction.hasFixedAlignment) {
            return faction.fixedAlignment;
        }
        return alignments.getOrDefault(faction, 0.0f);
    }

    public boolean isPledgedTo(LOTRFaction faction) {
        return pledgeFaction == faction;
    }

    public LOTRAlignmentData withAlignment(LOTRFaction faction, float value) {
        Map<LOTRFaction, Float> newMap = new HashMap<>(alignments);
        newMap.put(faction, value);
        return new LOTRAlignmentData(newMap, pledgeFaction, hideAlignment);
    }

    public LOTRAlignmentData withPledgeFaction(LOTRFaction faction) {
        return new LOTRAlignmentData(alignments, faction, hideAlignment);
    }

    public LOTRAlignmentData withHideAlignment(boolean hide) {
        return new LOTRAlignmentData(alignments, pledgeFaction, hide);
    }
}