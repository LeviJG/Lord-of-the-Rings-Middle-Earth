package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.util.EnumMap;
import java.util.Map;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.recipe.LOTRCraftingTable;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.recipe.LOTRFactionCraftingRecipe;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.recipe.LOTRFactionShapelessRecipe;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeHolder;

/** The recipes' game tests (PORT_PLAN, Track E7). */
public class LOTRRecipeGameTests {

    /**
     * LOTRRecipes: every faction table has its recipes once the data has loaded -- a recipe
     * JSON that fails to parse is dropped with only a log line, so a table could go empty
     * without anything else noticing.
     */
    @GameTest
    public void everyFactionTableHasRecipes(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("faction tables");
        Map<LOTRCraftingTable, Integer> counts = new EnumMap<>(LOTRCraftingTable.class);
        for (RecipeHolder<?> holder : helper.getLevel().getServer().getRecipeManager().getRecipes()) {
            Recipe<?> recipe = holder.value();
            LOTRCraftingTable table = recipe instanceof LOTRFactionCraftingRecipe shaped ? shaped.table()
                    : recipe instanceof LOTRFactionShapelessRecipe shapeless ? shapeless.table() : null;
            if (table != null) {
                counts.merge(table, 1, Integer::sum);
            }
        }
        for (LOTRCraftingTable table : LOTRCraftingTable.values()) {
            report.checked();
            if (counts.getOrDefault(table, 0) == 0) {
                report.problem(table.getSerializedName() + ": no recipes");
            }
        }
        report.finish(helper);
    }
}
