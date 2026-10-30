package net.blueskiez77.lord_of_the_rings__middle_earth.common.network;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTRNPCRespawnerEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRGuiMessageTypes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRPlayerNPCOptions;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFactionData;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRPlayerAlignments;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRRankOptions;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRConquestGrid;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRViewingFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.quest.LOTRMiniQuestEvent;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.quest.LOTRMiniQuests;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRMapPlayerData;

import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

import net.minecraft.server.level.ServerPlayer;

/**
 * The server's side of the Options screen (LOTRPacketSetOption) and the
 * one-time messages.
 */
public final class LOTRMenuNetworking {

    // LOTROptions: the player options' ids, as the Options screen sends them.
    public static final int FRIENDLY_FIRE = 0;
    public static final int HIRED_DEATH_MESSAGES = 1;
    public static final int SHOW_ALIGNMENT = 2;
    public static final int SHOW_MAP_LOCATION = 3;
    public static final int FEM_RANK = 4;
    public static final int CONQUEST_KILLS = 5;

    private LOTRMenuNetworking() {
    }

    public static void init() {
        LOTRGuiMessageTypes.init();
        LOTRRankOptions.init();
        LOTRFactionData.init();
        LOTRViewingFaction.init();
        PayloadTypeRegistry.serverboundPlay().register(LOTRMenuPayloads.ClientInfo.TYPE, LOTRMenuPayloads.ClientInfo.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LOTRMenuPayloads.AlignmentSee.TYPE, LOTRMenuPayloads.AlignmentSee.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LOTRRespawnerPayloads.Open.TYPE, LOTRRespawnerPayloads.Open.STREAM_CODEC);
        PayloadTypeRegistry.serverboundPlay().register(LOTRRespawnerPayloads.Edit.TYPE, LOTRRespawnerPayloads.Edit.STREAM_CODEC);
        // LOTRPacketEditNPCRespawner, from creative players only: the screen opens only for them, but the
        // original took the destroy from anyone, so any client could break any loaded respawner.
        ServerPlayNetworking.registerGlobalReceiver(LOTRRespawnerPayloads.Edit.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            if (player.getAbilities().instabuild
                    && player.level().getEntity(payload.entityId()) instanceof LOTRNPCRespawnerEntity spawner) {
                spawner.readSpawnerData(payload.data());
                if (payload.destroy()) {
                    spawner.onBreak();
                }
            }
        });
        PayloadTypeRegistry.clientboundPlay().register(LOTRInvasionPayloads.Watch.TYPE, LOTRInvasionPayloads.Watch.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LOTRAlignmentHudPayloads.EnvironmentOverlay.TYPE,
                LOTRAlignmentHudPayloads.EnvironmentOverlay.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LOTRAlignmentHudPayloads.AlignDrain.TYPE,
                LOTRAlignmentHudPayloads.AlignDrain.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LOTRAlignmentHudPayloads.AlignmentBonus.TYPE,
                LOTRAlignmentHudPayloads.AlignmentBonus.STREAM_CODEC);
        // LOTRPacketClientInfo.
        ServerPlayNetworking.registerGlobalReceiver(LOTRMenuPayloads.ClientInfo.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            LOTRFaction prevFac = LOTRViewingFaction.getViewingFaction(player);
            LOTRFaction newFac = payload.viewingFaction();
            LOTRViewingFaction.setViewingFaction(player, newFac);
            LOTRMiniQuests.PlayerQuests quests = LOTRMiniQuests.forPlayer(player.getUUID());
            if (prevFac != newFac && prevFac.factionRegion == newFac.factionRegion) {
                quests.distributeMQEvent(LOTRMiniQuestEvent.CYCLE_ALIGNMENT);
            }
            if (prevFac.factionRegion != newFac.factionRegion) {
                quests.distributeMQEvent(LOTRMiniQuestEvent.CYCLE_ALIGNMENT_REGION);
            }
            payload.changedRegionMap().forEach((region, fac) -> LOTRViewingFaction.setRegionLastViewedFaction(player, region, fac));
        });
        PayloadTypeRegistry.serverboundPlay().register(LOTRMenuPayloads.SetOption.TYPE, LOTRMenuPayloads.SetOption.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(LOTRMenuPayloads.Message.TYPE, LOTRMenuPayloads.Message.STREAM_CODEC);

        ServerPlayNetworking.registerGlobalReceiver(LOTRMenuPayloads.SetOption.TYPE, (payload, context) -> {
            ServerPlayer player = context.player();
            switch (payload.option()) {
                case FRIENDLY_FIRE -> LOTRPlayerNPCOptions.setFriendlyFire(player, !LOTRPlayerNPCOptions.getFriendlyFire(player));
                case HIRED_DEATH_MESSAGES -> LOTRPlayerNPCOptions.setEnableHiredDeathMessages(player,
                        !LOTRPlayerNPCOptions.getEnableHiredDeathMessages(player));
                case SHOW_ALIGNMENT -> LOTRPlayerAlignments.setHideAlignment(player, !LOTRPlayerAlignments.getHideAlignment(player));
                case SHOW_MAP_LOCATION -> LOTRMapPlayerData.setHideMapLocation(player, !LOTRMapPlayerData.getHideMapLocation(player));
                case FEM_RANK -> LOTRRankOptions.setFemRankOverride(player, !LOTRRankOptions.getFemRankOverride(player));
                case CONQUEST_KILLS -> LOTRConquestGrid.setEnableConquestKills(player, !LOTRConquestGrid.getEnableConquestKills(player));
                default -> {
                }
            }
        });
    }
}
