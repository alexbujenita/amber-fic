package io.github.alexbujenita.amberfic.core;

import java.util.List;
import java.util.Map;

public record VerificationReport(
        Map<SummaryOutcome, Long> counts, int ignoredCount, List<String> failedPaths, List<String> missingPaths) {
    public boolean hasProblems() {
        final boolean allGood = failedPaths.isEmpty() && missingPaths.isEmpty();
        return !allGood;
    }
}
