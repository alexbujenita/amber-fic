package io.github.alexbujenita.amberfic.cli;

import io.github.alexbujenita.amberfic.core.Amberfic;
import io.github.alexbujenita.amberfic.core.SummaryOutcome;
import io.github.alexbujenita.amberfic.core.VerificationReport;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.List;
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

        printFileList(out, FAILED_MESSAGE, "file", "files", verifyOutcome.failedPaths());
        printFileList(out, MISSING_MESSAGE, "file is", "files are", verifyOutcome.missingPaths());
        printFileList(out, NEW_MESSAGE, "file is", "files are", verifyOutcome.newPaths());
    }

    private static void printFileList(
            PrintWriter out, String heading, String singular, String plural, List<String> files) {
        if (files.isEmpty()) {
            return;
        }
        out.println(heading.formatted(files.size(), files.size() == 1 ? singular : plural));
        files.forEach(file -> out.println("- " + file));
    }
}
