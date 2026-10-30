package net.blueskiez77.lord_of_the_rings__middle_earth.gametest;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.gametest.framework.GameTestHelper;

/**
 * Collects the problems an invariant test finds over a whole registry, so one run reports
 * every one of them rather than stopping at the first.
 */
public final class LOTRGameTestReport {
    /** How many problems the failure message lists; the rest are only counted. */
    private static final int LISTED = 25;

    private final String checked;
    private final List<String> problems = new ArrayList<>();
    private int count;

    /** @param checked what the test went through, e.g. "blocks with a loot table" */
    public LOTRGameTestReport(String checked) {
        this.checked = checked;
    }

    public void problem(String problem) {
        this.problems.add(problem);
    }

    /** Counts one thing checked, for the summary. */
    public void checked() {
        this.count++;
    }

    /** Fails the test with every problem found, or succeeds if there was none. */
    public void finish(GameTestHelper helper) {
        if (this.problems.isEmpty()) {
            helper.succeed();
            return;
        }
        StringBuilder message = new StringBuilder()
                .append(this.problems.size()).append(" of ").append(this.count).append(' ')
                .append(this.checked).append(" failed:");
        this.problems.stream().limit(LISTED).forEach(problem -> message.append("\n  ").append(problem));
        if (this.problems.size() > LISTED) {
            message.append("\n  ... and ").append(this.problems.size() - LISTED).append(" more");
        }
        helper.fail(message.toString());
    }
}
