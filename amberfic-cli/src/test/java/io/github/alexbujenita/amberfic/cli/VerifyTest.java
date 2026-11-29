package io.github.alexbujenita.amberfic.cli;

import static org.assertj.core.api.Assertions.assertThat;

import io.github.alexbujenita.amberfic.core.Amberfic;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import picocli.CommandLine;

class VerifyTest {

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
    void successfullyVerifiesAPathAgainstAManifest(@TempDir Path dir) throws IOException {
        // given a manifest after create run
        final Path testFolder = Files.createDirectories(dir.resolve("test"));
        final Path file1 = dir.resolve("1.jpg");
        final Path file2 = dir.resolve("2.jpg");
        final Path subFile = testFolder.resolve("a.txt");
        Files.writeString(subFile, "ABC");
        Files.writeString(file1, "something");
        Files.writeString(file2, "something else");

        Amberfic.create(dir);

        // when we call the verify command then we get a successful result
        final String[] argsVerify = {"verify", dir.toString()};
        final int exitCodeVerify = AmberficCLI.run(cmd, argsVerify);

        assertThat(errorWriter.toString()).isEmpty();
        assertThat(exitCodeVerify).isZero();
        assertThat(outWriter)
                .hasToString("Successfully verified " + dir + ". 3 files match the manifest." + System.lineSeparator());
    }
}
