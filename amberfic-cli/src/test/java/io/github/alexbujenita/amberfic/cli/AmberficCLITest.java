package io.github.alexbujenita.amberfic.cli;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.PrintWriter;
import java.io.StringWriter;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import picocli.CommandLine;

class AmberficCLITest {

    CommandLine cmd;
    StringWriter outWriter;
    StringWriter errorWriter;

    @BeforeEach
    void init() {
        outWriter = new StringWriter();
        errorWriter = new StringWriter();
        cmd = new CommandLine(new AmberficCLI());
        cmd.setOut(new PrintWriter(outWriter));
        cmd.setErr(new PrintWriter(errorWriter));
    }

    @Test
    void printsCorrectVersion() {
        // given we call the amberfic --version
        final int exitCode = AmberficCLI.run(cmd, "--version");
        final String pomVersion = System.getProperty("amberfic-test-version");

        // then the version is correct and no error is produced
        assertThat(pomVersion)
                .as("system property amberfic-test-version from Surefire")
                .isNotBlank();
        assertThat(exitCode).isZero();
        assertThat(outWriter).hasToString("amberfic " + pomVersion + System.lineSeparator());
        assertThat(errorWriter.toString()).isEmpty();
    }
}
