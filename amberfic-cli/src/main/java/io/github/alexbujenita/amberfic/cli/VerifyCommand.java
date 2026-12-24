package io.github.alexbujenita.amberfic.cli;

import io.github.alexbujenita.amberfic.core.Amberfic;
import io.github.alexbujenita.amberfic.core.SummaryOutcome;
import io.github.alexbujenita.amberfic.core.VerificationReport;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine;

@CommandLine.Command(
        name = "verify",
        description =
                "Verifies all files recursively in the provided folder against a manifest and outputs the results.")
public class VerifyCommand implements Callable<Integer> {

    private static final String VERIFY_MESSAGE = "Verified %s. %d %s the manifest.";
    private static final String FAILED_MESSAGE = "%d %s didn't match the manifest:";
    private static final String MISSING_MESSAGE = "%d %s missing:";
    private static final String NEW_MESSAGE = "%d %s not in the manifest:";

    @CommandLine.Parameters(
            paramLabel = "<folder>",
            description = "Folder used as base to start scanning all files and verifying them.")
    private Path folder;

    @CommandLine.Spec
    private CommandLine.Model.CommandSpec spec;

    @Override
    public Integer call() throws IOException {
        final VerificationReport report = Amberfic.verify(folder);

        printOutcome(report);

        return report.hasProblems() ? 1 : 0;
    }

    private void printOutcome(VerificationReport verifyOutcome) {
        final PrintWriter out = spec.commandLine().getOut();
        final long passedCount = verifyOutcome.counts().get(SummaryOutcome.PASSED);
        final String matchLabel = passedCount == 1 ? "file matches" : "files match";
        out.println(VERIFY_MESSAGE.formatted(folder, passedCount, matchLabel));
        if (!verifyOutcome.failedPaths().isEmpty()) {
            final int failedCount = verifyOutcome.failedPaths().size();
            out.println(FAILED_MESSAGE.formatted(failedCount, failedCount == 1 ? "file" : "files"));
            verifyOutcome.failedPaths().forEach(failed -> out.println("- " + failed));
        }
        if (!verifyOutcome.missingPaths().isEmpty()) {
            final int missingCount = verifyOutcome.missingPaths().size();
            out.println(MISSING_MESSAGE.formatted(missingCount, missingCount == 1 ? "file is" : "files are"));
            verifyOutcome.missingPaths().forEach(missing -> out.println("- " + missing));
        }
        if (!verifyOutcome.newPaths().isEmpty()) {
            final int newCount = verifyOutcome.newPaths().size();
            out.println(NEW_MESSAGE.formatted(newCount, newCount == 1 ? "file is" : "files are"));
            verifyOutcome.newPaths().forEach(newPath -> out.println("- " + newPath));
        }
    }
}
