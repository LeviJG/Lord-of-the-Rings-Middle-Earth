package net.blueskiez77.lord_of_the_rings__middle_earth;

import java.time.LocalDate;
import java.time.Month;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRCreativeTabs;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTREffects;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRGreyWandererTracker;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRLevelData;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRLore;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRParticles;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRSounds;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.achievement.LOTRAchievement;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.achievement.LOTRAchievementEvents;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.achievement.LOTRPlayerAchievements;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.banner.LOTRBannerEvents;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.banner.LOTRBannerNetworking;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.banner.LOTRBannerProtection;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRBlockBehaviours;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRCauldronWashing;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRDispenserBehaviours;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRMechanisedRailBlock;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRSaplingGrowth;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.blockentity.LOTRBlockEntities;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.command.LOTRAlignmentCommand;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.command.LOTRConquestCommand;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.command.LOTRFellowshipCommands;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.command.LOTRMiscCommands;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.command.LOTRWaypointCommands;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.config.LOTRConfig;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.config.LOTRConfigRules;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.config.LOTRConfigSync;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.enchant.LOTRModifierSpecials;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.enchant.LOTRModifiers;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTRAttackRules;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTREntities;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTREntityRegistry;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.LOTRInteractEvents;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRDrunkenSpeech;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRNPCAttributes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRNPCKillEvents;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRNames;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRPlayerNPCOptions;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRSpeech;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.dorwinion.LOTRDorwinionGuardEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.ent.LOTRTreeDefence;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.hire.LOTRHiredNetworking;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.trade.LOTRTradeNetworking;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFaction;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRFactionBounties;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fac.LOTRPlayerAlignments;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.fellowship.LOTRFellowships;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.inventory.LOTRMenus;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRAlcoholTolerance;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRArmourSets;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRBrandingIronItem;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRDataComponents;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRItems;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRRangedWeapons;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRVanillaVessels;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.network.LOTRMenuNetworking;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.network.LOTRPackets;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.network.LOTRPouchNetworking;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.network.LOTRTitleShieldNetworking;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.quest.LOTRMiniQuests;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.recipe.LOTRConfigRecipeCondition;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.recipe.LOTRMillstoneRecipes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.recipe.LOTRRecipeTypes;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.title.LOTRTitle;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRPortals;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRUtumno;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.LOTRWorldGen;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRConquestGrid;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.map.LOTRFastTravel;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.spawning.LOTRInvasions;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRLegacyBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRLegacyItems;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRSpawnerChests;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRStructureScan;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRStructureSpawning;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRStructureTimelapse;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.world.structure.LOTRStructures;

import net.fabricmc.api.ModInitializer;


import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class LOTRMod implements ModInitializer {
    /** The logger's name only: the mod id is fabric.mod.json's, ids and keys use NAMESPACE. */
    public static final String MOD_ID = "lord_of_the_rings - middle_earth";

    public static final String NAMESPACE = "lotr";

    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    @Override
    public void onInitialize() {
        LOGGER.info("The Lord of the Rings mod (Fabric 26.2 port) initializing...");

        LOTRConfig.setupAndLoad();
        LOTRConfigSync.init();
        LOTRConfigRules.init();
        LOTRBannerProtection.init();
        LOTRBannerEvents.init();
        LOTRBannerNetworking.init();
        LOTRTradeNetworking.init();
        LOTRHiredNetworking.init();
        LOTRMenuNetworking.init();
        LOTRBrandingIronItem.init();
        LOTRAchievement.createAchievements();
        LOTRFaction.initAllProperties();
        LOTRTitle.createTitles();
        LOTRTitleShieldNetworking.init();
        LOTRFellowships.init();
        LOTRFactionBounties.init();
        LOTRMiniQuests.init();
        LOTRPlayerAchievements.init();
        LOTRAchievementEvents.init();
        LOTRInteractEvents.init();
        LOTRPouchNetworking.init();
        LOTRFellowshipCommands.init();
        LOTRMiscCommands.init();
        LOTRWaypointCommands.init();
        LOTRFastTravel.init();
        LOTRConquestGrid.init();
        LOTRConquestCommand.init();
        LOTRDrunkenSpeech.init();
        LOTREntityRegistry.init();

        LOTRPlayerAlignments.init();
        LOTRLevelData.init();
        // Before LOTRLegacyBlocks and the world gen: the biomes, their decorators and the structures
        // resolve the original's blocks as they are built, and a block not yet registered is air.
        LOTRBlocks.init();
        LOTRLegacyBlocks.init();
        LOTRWorldGen.init();
        LOTRSaplingGrowth.init();
        LOTRLegacyItems.init();
        LOTRInvasions.createMobLists();
        LOTRStructureScan.loadAllScans();
        LOTRStructures.init();
        LOTRStructureSpawning.init();
        LOTRStructureTimelapse.init();
        LOTRSpawnerChests.init();
        LOTRTreeDefence.init();
        LOTRDorwinionGuardEntity.initVineyardDefence();
        LOTRGreyWandererTracker.init();
        LOTRAlcoholTolerance.init();
        LOTRPlayerNPCOptions.init();
        LOTRAttackRules.init();

        LOTRRecipeTypes.init();
        LOTRConfigRecipeCondition.init();
        LOTRMenus.init();
        LOTRSounds.init();
        LOTRParticles.init();
        LOTRBlockEntities.init();
        LOTRBlockBehaviours.init();
        LOTRDataComponents.init();
        LOTREffects.init();
        LOTRItems.init();
        // After the items, as the original built its recipes after registration.
        LOTRMillstoneRecipes.createRecipes();

        LOTRNPCAttributes.init();
        LOTREntities.init();
        LOTRPortals.init();
        LOTRUtumno.init();
        LOTRSpeech.loadAllSpeechBanks();
        LOTRNames.loadAllNameBanks();
        LOTRLore.loadAllLore();
        LOTRNPCKillEvents.init();

        LOTRDispenserBehaviours.init();
        LOTRCauldronWashing.init();
        LOTRVanillaVessels.init();
        LOTRMechanisedRailBlock.init();
        LOTRModifiers.init();
        LOTRModifierSpecials.init();

        LOTRArmourSets.init();
        LOTRRangedWeapons.init();

        LOTRCreativeTabs.init();

        // Payload types must be registered on both sides and before any handler, so this runs here rather than in the client initializer.
        LOTRPackets.init();

        LOTRAlignmentCommand.register();

        LOGGER.info("LOTR factions initialized: {} factions loaded.", LOTRFaction.values().length);
    }

    /** isChristmas: the 24th to the 26th of December, when the elk's nose glows red. */
    public static boolean isChristmas() {
        LocalDate today = LocalDate.now();
        int day = today.getDayOfMonth();
        return today.getMonth() == Month.DECEMBER && (day == 24 || day == 25 || day == 26);
    }

    /** isAprilFools: the first of April, when faction and drink names turn silly. */
    public static boolean isAprilFools() {
        LocalDate today = LocalDate.now();
        return today.getMonth() == Month.APRIL && today.getDayOfMonth() == 1;
    }

    /** isHalloween: the last day of October, when NPCs wear pumpkins. */
    public static boolean isHalloween() {
        LocalDate today = LocalDate.now();
        return today.getMonth() == Month.OCTOBER && today.getDayOfMonth() == 31;
    }

    /** isNewYearsDay: the first of January. */
    public static boolean isNewYearsDay() {
        LocalDate today = LocalDate.now();
        return today.getMonth() == Month.JANUARY && today.getDayOfMonth() == 1;
    }
}
