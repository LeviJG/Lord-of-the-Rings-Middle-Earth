package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRDate.ShireReckoning;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRDate.ShireReckoning.Date;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.LOTRDate.ShireReckoning.Month;
import net.blueskiez77.lord_of_the_rings__middle_earth.common.entity.npc.LOTRDrunkenSpeech;

import net.fabricmc.fabric.api.gametest.v1.GameTest;

import net.minecraft.gametest.framework.GameTestHelper;

/** Time, date and environment's game tests (PORT_PLAN, Track E11). */
public class LOTRTimeGameTests {

    /**
     * The Shire Reckoning: day 0 is 22 Halimath 1401, each day is the one before stepped on (and
     * back again), always within its month, and a year has an Overlithe only when it is a leap year.
     */
    @GameTest
    public void shireReckoningCountsTheDays(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("Shire Reckoning");
        expect(report, ShireReckoning.getShireDate(0), 1401, Month.HALIMATH, 22);
        expect(report, ShireReckoning.getShireDate(8), 1401, Month.HALIMATH, 30);
        expect(report, ShireReckoning.getShireDate(9), 1401, Month.WINTERFILTH, 1);
        for (int day = -1500; day <= 1500; day += 7) {
            Date next = ShireReckoning.getShireDate(day).increment();
            Date expected = ShireReckoning.getShireDate(day + 1);
            report.checked();
            if (next.year != expected.year || next.month != expected.month || next.monthDate != expected.monthDate) {
                report.problem("day " + day + ": the next is " + describe(next) + ", not " + describe(expected));
            }
            report.checked();
            if (next.monthDate < 1 || next.monthDate > next.month.days) {
                report.problem("day " + (day + 1) + ": " + describe(next) + " is not in its month");
            }
            Date back = next.decrement();
            Date start = ShireReckoning.getShireDate(day);
            report.checked();
            if (back.year != start.year || back.month != start.month || back.monthDate != start.monthDate) {
                report.problem("day " + day + ": on and back gives " + describe(back) + ", not " + describe(start));
            }
        }
        int overlithes = 0;
        for (int day = 0; day < 365 * 8 + 2; ++day) {
            if (ShireReckoning.getShireDate(day).month == Month.OVERLITHE) {
                ++overlithes;
            }
        }
        report.checked();
        if (overlithes != 2) {
            report.problem(overlithes + " Overlithes in eight years, not 2");
        }
        report.finish(helper);
    }

    /** LOTRDrunkenSpeech: nothing changes at no chance, everything goes at certainty. */
    @GameTest
    public void drunkenSpeechKeepsToItsChance(GameTestHelper helper) {
        LOTRGameTestReport report = new LOTRGameTestReport("drunken speech");
        String said = "Where is the ale?";
        report.checked();
        if (!LOTRDrunkenSpeech.getDrunkenSpeech(said, 0.0f).equals(said)) {
            report.problem("garbled with no chance");
        }
        report.checked();
        if (!LOTRDrunkenSpeech.getDrunkenSpeech(said, 1.0f).isEmpty()) {
            report.problem("letters kept at a chance of 1");
        }
        report.finish(helper);
    }

    private static void expect(LOTRGameTestReport report, Date date, int year, Month month, int monthDate) {
        report.checked();
        if (date.year != year || date.month != month || date.monthDate != monthDate) {
            report.problem(describe(date) + ", not " + monthDate + " " + month + " " + year);
        }
    }

    private static String describe(Date date) {
        return date.monthDate + " " + date.month + " " + date.year;
    }
}
