package io.github.alexbujenita.amberfic.core;

import java.util.List;
import java.util.Map;

public record VerificationReport(
        Map<SummaryOutcome, Long> counts,
        int ignoredCount,
        List<String> failedPaths,
        List<String> missingPaths,
        List<String> newPaths) {
    public boolean hasProblems() {
        final boolean allGood = failedPaths.isEmpty() && missingPaths.isEmpty() && newPaths.isEmpty();
        return !allGood;
    }
}
