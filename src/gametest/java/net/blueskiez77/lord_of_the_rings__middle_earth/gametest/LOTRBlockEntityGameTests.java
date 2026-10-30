package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.block.LOTRUtilityBlocks;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.blockentity.LOTRForgeBlockEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.blockentity.LOTRHobbitOvenBlockEntity;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.item.LOTRMaterialItems;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** The block entities' game tests (PORT_PLAN, Track E5). */
public class LOTRBlockEntityGameTests {
    private static final BlockPos POS = new BlockPos(1, 1, 1);

    /**
     * LOTRTileEntityDwarvenForge: iron over coal in a lane makes dwarven steel, on the forge's
     * one shared 200-tick timer (LOTRTileEntityAlloyForgeBase.getSmeltingDuration).
     */
    @GameTest(maxTicks = LOTRForgeBlockEntity.SMELT_DURATION + 40)
    public void dwarvenForgeMakesDwarvenSteel(GameTestHelper helper) {
        helper.setBlock(POS, LOTRUtilityBlocks.DWARVEN_FORGE);
        LOTRForgeBlockEntity forge = helper.getBlockEntity(POS, LOTRForgeBlockEntity.class);
        forge.setItem(LOTRForgeBlockEntity.ALLOY_START, new ItemStack(Items.COAL));
        forge.setItem(LOTRForgeBlockEntity.INPUT_START, new ItemStack(Items.IRON_INGOT));
        forge.setItem(LOTRForgeBlockEntity.FUEL_SLOT, new ItemStack(Items.COAL));
        helper.succeedWhen(() -> helper.assertTrue(
                forge.getItem(LOTRForgeBlockEntity.OUTPUT_START).is(LOTRMaterialItems.DWARVEN_STEEL_INGOT),
                "no dwarven steel yet"));
    }

    /**
     * LOTRTileEntityHobbitOven.isCookResultAcceptable: the oven cooks what comes out as food
     * (beef, in 400 ticks) and leaves iron ore alone.
     */
    @GameTest(maxTicks = LOTRHobbitOvenBlockEntity.COOK_DURATION + 40)
    public void hobbitOvenCooksOnlyFood(GameTestHelper helper) {
        helper.setBlock(POS, LOTRUtilityBlocks.HOBBIT_OVEN);
        LOTRHobbitOvenBlockEntity oven = helper.getBlockEntity(POS, LOTRHobbitOvenBlockEntity.class);
        oven.setItem(LOTRHobbitOvenBlockEntity.INPUT_START, new ItemStack(Items.BEEF));
        oven.setItem(LOTRHobbitOvenBlockEntity.INPUT_START + 1, new ItemStack(Items.RAW_IRON));
        oven.setItem(LOTRHobbitOvenBlockEntity.FUEL_SLOT, new ItemStack(Items.COAL));
        helper.succeedWhen(() -> {
            helper.assertTrue(oven.getItem(LOTRHobbitOvenBlockEntity.OUTPUT_START).is(Items.COOKED_BEEF), "the beef is not cooked yet");
            helper.assertTrue(oven.getItem(LOTRHobbitOvenBlockEntity.OUTPUT_START + 1).isEmpty(), "the oven smelted iron");
            helper.assertTrue(oven.getItem(LOTRHobbitOvenBlockEntity.INPUT_START + 1).is(Items.RAW_IRON), "the iron went somewhere");
        });
    }
}
