package net.blueskiez77.lord_of_the_rings__middle_earth.common.fac;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import net.minecraft.network.chat.Component;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRLevelData;

/**
 * LOTRFactionRelations: the default relation between each pair of factions (set by
 * LOTRFaction.initAllProperties) and the world's overrides (the /factionRelations command, saved in
 * LOTRLevelData and sent to every player).
 */
public class LOTRFactionRelations {
    private static final Map<FactionPair, Relation> defaultMap = new HashMap<>();
    // An immutable snapshot, replaced whole: in singleplayer the client's copy is this same field,
    // set on the render thread while the server thread reads it.
    private static volatile Map<FactionPair, Relation> overrideMap = Map.of();
    // getRelations by ordinals, rebuilt after any change; NPC targeting asks for it constantly.
    private static volatile Relation @Nullable [][] table;

    public static Relation getFromDefaultMap(FactionPair key) {
        return defaultMap.getOrDefault(key, Relation.NEUTRAL);
    }

    public static Relation getRelations(LOTRFaction f1, LOTRFaction f2) {
        Relation[][] t = table;
        if (t == null) {
            t = buildTable();
        }
        return t[f1.ordinal()][f2.ordinal()];
    }

    private static Relation[][] buildTable() {
        LOTRFaction[] factions = LOTRFaction.values();
        Map<FactionPair, Relation> overrides = overrideMap;
        Relation[][] t = new Relation[factions.length][factions.length];
        for (LOTRFaction f1 : factions) {
            for (LOTRFaction f2 : factions) {
                Relation rel;
                if (f1 == LOTRFaction.UNALIGNED || f2 == LOTRFaction.UNALIGNED) {
                    rel = Relation.NEUTRAL;
                } else if (f1 == LOTRFaction.HOSTILE || f2 == LOTRFaction.HOSTILE) {
                    rel = Relation.MORTAL_ENEMY;
                } else if (f1 == f2) {
                    rel = Relation.ALLY;
                } else {
                    FactionPair key = new FactionPair(f1, f2);
                    Relation override = overrides.get(key);
                    rel = override != null ? override : getFromDefaultMap(key);
                }
                t[f1.ordinal()][f2.ordinal()] = rel;
            }
        }
        table = t;
        return t;
    }

    /** The world's overrides, as saved and sent. */
    public static Map<FactionPair, Relation> getOverrides() {
        return overrideMap;
    }

    /** Replaces the overrides: on world load, and on the client when the server sends them. */
    public static void setOverrides(Map<FactionPair, Relation> overrides) {
        overrideMap = Map.copyOf(overrides);
        table = null;
    }

    /** markDirty: saved with the world (LOTRLevelData) and sent to every player. */
    public static void markDirty() {
        LOTRLevelData.onRelationsChanged();
    }

    public static void overrideRelations(LOTRFaction f1, LOTRFaction f2, Relation relation) {
        setRelations(f1, f2, relation, false);
    }

    public static void resetAllRelations() {
        if (!overrideMap.isEmpty()) {
            setOverrides(Map.of());
            markDirty();
        }
    }

    public static void setDefaultRelations(LOTRFaction f1, LOTRFaction f2, Relation relation) {
        setRelations(f1, f2, relation, true);
    }

    public static void setRelations(LOTRFaction f1, LOTRFaction f2, Relation relation, boolean isDefault) {
        if (f1 == LOTRFaction.UNALIGNED || f2 == LOTRFaction.UNALIGNED) {
            throw new IllegalArgumentException("Cannot alter UNALIGNED!");
        }
        if (f1 == LOTRFaction.HOSTILE || f2 == LOTRFaction.HOSTILE) {
            throw new IllegalArgumentException("Cannot alter HOSTILE!");
        }
        if (f1 == f2) {
            throw new IllegalArgumentException("Cannot alter a faction's relations with itself!");
        }
        FactionPair key = new FactionPair(f1, f2);
        if (isDefault) {
            if (relation == Relation.NEUTRAL) {
                defaultMap.remove(key);
            } else {
                defaultMap.put(key, relation);
            }
            table = null;
        } else {
            Map<FactionPair, Relation> overrides = new HashMap<>(overrideMap);
            if (relation == getFromDefaultMap(key)) {
                overrides.remove(key);
            } else {
                overrides.put(key, relation);
            }
            setOverrides(overrides);
            markDirty();
        }
    }

    public enum Relation {
        ALLY, FRIEND, NEUTRAL, ENEMY, MORTAL_ENEMY;

        public static Relation forID(int id) {
            for (Relation rel : values()) {
                if (rel.ordinal() != id) {
                    continue;
                }
                return rel;
            }
            return null;
        }

        public static Relation forName(String name) {
            for (Relation rel : values()) {
                if (!rel.codeName().equals(name)) {
                    continue;
                }
                return rel;
            }
            return null;
        }

        public static List<String> listRelationNames() {
            List<String> names = new ArrayList<>();
            for (Relation rel : values()) {
                names.add(rel.codeName());
            }
            return names;
        }

        public String codeName() {
            return name();
        }

        public Component getDisplayName() {
            return Component.translatable("lotr.faction.rel." + codeName());
        }
    }

    public static class FactionPair {
        public final LOTRFaction fac1;
        public final LOTRFaction fac2;

        public FactionPair(LOTRFaction f1, LOTRFaction f2) {
            fac1 = f1;
            fac2 = f2;
        }

        public LOTRFaction getLeft() {
            return fac1;
        }

        public LOTRFaction getRight() {
            return fac2;
        }

        @Override
        public boolean equals(Object obj) {
            if (obj == this) {
                return true;
            }
            if (obj instanceof FactionPair pair) {
                return fac1 == pair.fac1 && fac2 == pair.fac2 || fac1 == pair.fac2 && fac2 == pair.fac1;
            }
            return false;
        }

        @Override
        public int hashCode() {
            int f1 = fac1.ordinal();
            int f2 = fac2.ordinal();
            int lower = Math.min(f1, f2);
            int upper = Math.max(f1, f2);
            return upper << 16 | lower;
        }
    }
}