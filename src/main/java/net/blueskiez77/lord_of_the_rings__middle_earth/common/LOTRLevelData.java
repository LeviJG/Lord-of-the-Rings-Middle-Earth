package net.blueskiez77.lord_of_the_rings__middle_earth.common;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import net.blueskiez77.lord_of_the_rings__middle_earth.LOTRMod;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFactionRelations;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.network.LOTRAlignmentZonesPayload;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.network.LOTRFactionRelationsPayload;

import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

import org.jspecify.annotations.Nullable;

/**
 * The world-wide state LOTRLevelData and faction_relations.dat kept: whether
 * control zones ("alignment areas of influence") are on, and the relations a
 * /facRelations has overridden, and the Grey Wanderers abroad
 * (LOTRGreyWandererTracker). All stay in the statics the rest of the mod
 * reads, as in the original; this saves them with the world and tells
 * clients -- the whole set on login, again on every change.
 */
public final class LOTRLevelData extends SavedData {

    /** LOTRPacketDate: the Shire Reckoning's day; {@code update} when it has just changed, to be shown. */
    public record LOTRDatePayload(int shireDate, boolean update) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
        public static final Type<LOTRDatePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "date"));
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, LOTRDatePayload> STREAM_CODEC =
                net.minecraft.network.codec.StreamCodec.composite(net.minecraft.network.codec.ByteBufCodecs.VAR_INT,
                        LOTRDatePayload::shireDate, net.minecraft.network.codec.ByteBufCodecs.BOOL, LOTRDatePayload::update,
                        LOTRDatePayload::new);

        @java.lang.Override
        public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** LOTRPacketLogin's commemorateEmpressShamiir. */
    public record ShamiirPayload(boolean commemorate) implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
        public static final Type<ShamiirPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "shamiir"));
        public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ShamiirPayload> STREAM_CODEC =
                net.minecraft.network.codec.StreamCodec.composite(net.minecraft.network.codec.ByteBufCodecs.BOOL, ShamiirPayload::commemorate,
                        ShamiirPayload::new);

        @java.lang.Override
        public Type<? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> type() {
            return TYPE;
        }
    }

    /** enableAlignmentZones: on unless a save says otherwise. */
    public static boolean enableAlignmentZones = true;
    /** gollumSpawned: whether Gollum is abroad in the world, so that LOTRGollumSpawner makes only one. */
    public static boolean gollumSpawned;
    /** structuresBanned: 1 when /banStructures has turned structure spawners off for everyone. */
    public static int structuresBanned;
    /** madePortal ("MadePortal"): 1 once the Ring portal has been made in the overworld. */
    public static int madePortal;
    /** madeMiddleEarthPortal ("MadeMiddlePortal"): 1 once someone has first come to Middle-earth (and its Ring portal stands). */
    public static int madeMiddleEarthPortal;
    /** Where the overworld's Ring portal was made: where one comes out of Middle-earth's ("OverworldX/Y/Z"). */
    public static int overworldPortalX;
    public static int overworldPortalY;
    public static int overworldPortalZ;
    /** The Middle-earth ring portal's spot, which is Middle-earth's spawn point (LOTRWorldProviderMiddleEarth). */
    public static int middleEarthPortalX;
    public static int middleEarthPortalY;
    public static int middleEarthPortalZ;
    /** The waypoints' longest and shortest fast travel wait, in seconds ("WpCdMax", "WpCdMin"). */
    private static int waypointCooldownMax = 1800;
    private static int waypointCooldownMin = 180;
    /** The world's conquest rate, by which every kill's conquest is multiplied ("ConqRate"). */
    private static float conquestRate = 1.0f;
    /**
     * commemorateEmpressShamiir ("CommemorateEmpressShamiir"): set in a world's save by hand, it gives the
     * Fertile Valley waypoint its lore remembering the Empress; the client learns it on joining, and
     * until then assumes it.
     */
    public static boolean commemorateEmpressShamiir;
    public static boolean clientside_thisServer_commemorateEmpressShamiir = true;
    /** Each kind of travelling trader's wait, by its entity id ("TravellingTraders"). */
    private static final Map<String, Integer> travellingTraderTimes = new HashMap<>();

    private static @Nullable LOTRLevelData instance;
    private static @Nullable MinecraftServer server;

    private record Override(LOTRFaction fac1, LOTRFaction fac2, LOTRFactionRelations.Relation relation) {
        static final Codec<Override> CODEC = RecordCodecBuilder.create(i -> i.group(
                LOTRFaction.CODEC.fieldOf("FacPair1").forGetter(Override::fac1),
                LOTRFaction.CODEC.fieldOf("FacPair2").forGetter(Override::fac2),
                Codec.STRING.xmap(LOTRFactionRelations.Relation::forName, LOTRFactionRelations.Relation::codeName)
                        .fieldOf("Rel").forGetter(Override::relation)).apply(i, Override::new));
    }

    /** The portals' places, kept flat beside the rest as LOTR.dat kept them. */
    private record Portals(int made, int madeME, int owX, int owY, int owZ, int meX, int meY, int meZ) {
        static final com.mojang.serialization.MapCodec<Portals> MAP_CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
                Codec.INT.optionalFieldOf("MadePortal", 0).forGetter(Portals::made),
                Codec.INT.optionalFieldOf("MadeMiddlePortal", 0).forGetter(Portals::madeME),
                Codec.INT.optionalFieldOf("OverworldX", 0).forGetter(Portals::owX),
                Codec.INT.optionalFieldOf("OverworldY", 0).forGetter(Portals::owY),
                Codec.INT.optionalFieldOf("OverworldZ", 0).forGetter(Portals::owZ),
                Codec.INT.optionalFieldOf("MiddleEarthX", 0).forGetter(Portals::meX),
                Codec.INT.optionalFieldOf("MiddleEarthY", 0).forGetter(Portals::meY),
                Codec.INT.optionalFieldOf("MiddleEarthZ", 0).forGetter(Portals::meZ)).apply(i, Portals::new));

        static Portals current() {
            return new Portals(madePortal, madeMiddleEarthPortal, overworldPortalX, overworldPortalY, overworldPortalZ,
                    middleEarthPortalX, middleEarthPortalY, middleEarthPortalZ);
        }

        void load() {
            madePortal = made;
            madeMiddleEarthPortal = madeME;
            overworldPortalX = owX;
            overworldPortalY = owY;
            overworldPortalZ = owZ;
            middleEarthPortalX = meX;
            middleEarthPortalY = meY;
            middleEarthPortalZ = meZ;
        }
    }

    private static final Codec<LOTRLevelData> CODEC = RecordCodecBuilder.create(i -> i.group(
            Codec.BOOL.optionalFieldOf("AlignmentZones", true).forGetter(d -> enableAlignmentZones),
            Override.CODEC.listOf().optionalFieldOf("Overrides", List.of()).forGetter(d -> currentOverrides()),
            LOTRGreyWandererTracker.Entry.CODEC.listOf().optionalFieldOf("GreyWanderers", List.of())
                    .forGetter(d -> LOTRGreyWandererTracker.save()),
            Codec.INT.optionalFieldOf("GWSpawnTick", 2400).forGetter(d -> LOTRGreyWandererTracker.spawnCooldown),
            Codec.BOOL.optionalFieldOf("GollumSpawned", false).forGetter(d -> gollumSpawned),
            Codec.INT.optionalFieldOf("StructuresBanned", 0).forGetter(d -> structuresBanned),
            Portals.MAP_CODEC.forGetter(d -> Portals.current()),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("TravellingTraders", Map.of())
                    .forGetter(d -> new HashMap<>(travellingTraderTimes)),
            // LOTRDate.saveDates: {"Dates": {"ShireDate": day}}.
            Codec.INT.fieldOf("ShireDate").codec().optionalFieldOf("Dates", 0)
                    .forGetter(d -> LOTRDate.ShireReckoning.currentDay),
            Codec.INT.optionalFieldOf("WpCdMax", 1800).forGetter(d -> waypointCooldownMax),
            Codec.INT.optionalFieldOf("WpCdMin", 180).forGetter(d -> waypointCooldownMin),
            Codec.BOOL.optionalFieldOf("CommemorateEmpressShamiir", false).forGetter(d -> commemorateEmpressShamiir),
            Codec.FLOAT.optionalFieldOf("ConqRate", 1.0f).forGetter(d -> conquestRate)
    ).apply(i, (zones, overrides, wanderers, gwSpawnTick, gollum, banned, portals, traders, shireDate, wpCdMax, wpCdMin, shamiir,
                conqRate) -> {
        commemorateEmpressShamiir = shamiir;
        conquestRate = conqRate;
        waypointCooldownMax = wpCdMax;
        waypointCooldownMin = wpCdMin;
        travellingTraderTimes.clear();
        travellingTraderTimes.putAll(traders);
        portals.load();
        LOTRDate.ShireReckoning.currentDay = shireDate;
        gollumSpawned = gollum;
        structuresBanned = banned;
        LOTRGreyWandererTracker.load(wanderers, gwSpawnTick);
        enableAlignmentZones = zones;
        Map<LOTRFactionRelations.FactionPair, LOTRFactionRelations.Relation> relations = new HashMap<>();
        for (Override o : overrides) {
            if (o.relation() != null) {
                relations.put(new LOTRFactionRelations.FactionPair(o.fac1(), o.fac2()), o.relation());
            }
        }
        LOTRFactionRelations.setOverrides(relations);
        return new LOTRLevelData();
    }));

    private static final SavedDataType<LOTRLevelData> TYPE = new SavedDataType<>(
            Identifier.fromNamespaceAndPath(LOTRMod.NAMESPACE, "level_data"), LOTRLevelData::fresh, CODEC, null);

    private static LOTRLevelData fresh() {
        enableAlignmentZones = true;
        LOTRFactionRelations.setOverrides(Map.of());
        LOTRGreyWandererTracker.reset();
        gollumSpawned = false;
        structuresBanned = 0;
        new Portals(0, 0, 0, 0, 0, 0, 0, 0).load();
        travellingTraderTimes.clear();
        LOTRDate.ShireReckoning.currentDay = 0;
        waypointCooldownMax = 1800;
        waypointCooldownMin = 180;
        commemorateEmpressShamiir = false;
        conquestRate = 1.0f;
        return new LOTRLevelData();
    }

    private static List<Override> currentOverrides() {
        List<Override> list = new ArrayList<>();
        for (Map.Entry<LOTRFactionRelations.FactionPair, LOTRFactionRelations.Relation> e
                : LOTRFactionRelations.getOverrides().entrySet()) {
            list.add(new Override(e.getKey().getLeft(), e.getKey().getRight(), e.getValue()));
        }
        return list;
    }

    public static void init() {
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(LOTRDatePayload.TYPE,
                LOTRDatePayload.STREAM_CODEC);
        net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry.clientboundPlay().register(ShamiirPayload.TYPE,
                ShamiirPayload.STREAM_CODEC);
        ServerLifecycleEvents.SERVER_STARTED.register(s -> {
            server = s;
            instance = s.getDataStorage().computeIfAbsent(TYPE);
        });
        ServerLifecycleEvents.SERVER_STOPPED.register(s -> {
            server = null;
            instance = null;
        });
        ServerPlayConnectionEvents.JOIN.register((handler, sender, s) -> {
            ServerPlayNetworking.send(handler.player, new LOTRAlignmentZonesPayload(enableAlignmentZones));
            ServerPlayNetworking.send(handler.player, relationsPayload());
            ServerPlayNetworking.send(handler.player, new LOTRDatePayload(LOTRDate.ShireReckoning.currentDay, false));
            ServerPlayNetworking.send(handler.player, new ShamiirPayload(commemorateEmpressShamiir));
        });
    }

    private static LOTRFactionRelationsPayload relationsPayload() {
        return new LOTRFactionRelationsPayload(LOTRFactionRelations.getOverrides());
    }

    static void markDirty() {
        if (instance != null) {
            instance.setDirty();
        }
    }

    /** LOTRDate.setDate: saved, and every player shown the new date. */
    public static void setShireDate(int date) {
        LOTRDate.ShireReckoning.currentDay = date;
        markDirty();
        if (server != null) {
            for (net.minecraft.server.level.ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(player, new LOTRDatePayload(date, true));
            }
        }
    }

    public static int getWaypointCooldownMax() {
        return waypointCooldownMax;
    }

    public static int getWaypointCooldownMin() {
        return waypointCooldownMin;
    }

    /** setWaypointCooldown: neither below nought, the shortest no longer than the longest; every player told. */
    public static void setWaypointCooldown(int max, int min) {
        max = Math.max(0, max);
        min = Math.max(0, min);
        if (min > max) {
            min = max;
        }
        waypointCooldownMax = max;
        waypointCooldownMin = min;
        markDirty();
        if (server != null) {
            for (net.minecraft.server.level.ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(player, new net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRFastTravel
                        .CooldownPayload(waypointCooldownMax, waypointCooldownMin));
            }
        }
    }

    public static float getConquestRate() {
        return conquestRate;
    }

    public static void setConquestRate(float f) {
        conquestRate = f;
        markDirty();
    }

    public static boolean structuresBanned() {
        return structuresBanned == 1;
    }

    public static void setStructuresBanned(boolean banned) {
        structuresBanned = banned ? 1 : 0;
        markDirty();
    }

    /** A travelling trader's saved wait, or the given one if it has none. */
    public static int getTravellingTraderTime(String trader, int fallback) {
        return travellingTraderTimes.getOrDefault(trader, fallback);
    }

    public static void setTravellingTraderTime(String trader, int time) {
        travellingTraderTimes.put(trader, time);
        markDirty();
    }

    /** markMiddleEarthPortalLocation: where the ring portal stands, Middle-earth's spawn point. */
    public static void markMiddleEarthPortalLocation(int i, int j, int k) {
        middleEarthPortalX = i;
        middleEarthPortalY = j;
        middleEarthPortalZ = k;
        markDirty();
    }

    public static void markOverworldPortalLocation(int i, int j, int k) {
        overworldPortalX = i;
        overworldPortalY = j;
        overworldPortalZ = k;
        markDirty();
    }

    public static void setMadePortal(int i) {
        madePortal = i;
        markDirty();
    }

    public static void setMadeMiddleEarthPortal(int i) {
        madeMiddleEarthPortal = i;
        markDirty();
    }

    public static void setGollumSpawned(boolean flag) {
        gollumSpawned = flag;
        markDirty();
    }

    /** setEnableAlignmentZones: saved, and every player told. */
    public static void setEnableAlignmentZones(boolean flag) {
        enableAlignmentZones = flag;
        markDirty();
        if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(player, new LOTRAlignmentZonesPayload(flag));
            }
        }
    }

    /** After an override or reset: saved, and every player sent the new set. */
    public static void onRelationsChanged() {
        markDirty();
        if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                ServerPlayNetworking.send(player, relationsPayload());
            }
        }
    }
}
