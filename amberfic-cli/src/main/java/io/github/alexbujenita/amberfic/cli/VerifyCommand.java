package io.github.alexbujenita.amberfic.cli;

import io.github.alexbujenita.amberfic.core.Amberfic;
import io.github.alexbujenita.amberfic.core.SummaryOutcome;
import io.github.alexbujenita.amberfic.core.VerificationReport;
import java.io.IOException;
import java.nio.file.Path;
import java.util.concurrent.Callable;
import picocli.CommandLine;

@CommandLine.Command(
        name = "verify",
        description =
                "Verifies all files recursively in the provided folder against a manifest and outputs the results.")
public class VerifyCommand implements Callable<Integer> {

    private static final String SUCCESS_MESSAGE = "Successfully verified %s. %d files match the manifest.";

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

        return 0;
    }

    private void printOutcome(VerificationReport verifyOutcome) {
        final long passedCount = verifyOutcome.counts().get(SummaryOutcome.PASSED);
        spec.commandLine().getOut().println(SUCCESS_MESSAGE.formatted(folder, passedCount));
    }
}
