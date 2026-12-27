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

    private static final String LINE_SEPARATOR = System.lineSeparator();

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
        assertThat(outWriter).hasToString("Verified " + dir + ". 3 files match the manifest." + LINE_SEPARATOR);
    }

    @Test
    void verifyListsACorruptedFileAndExitsOne(@TempDir Path dir) throws IOException {
        // given a manifest after create run
        final Path testFolder = Files.createDirectories(dir.resolve("test"));
        final Path file1 = dir.resolve("1.jpg");
        final Path file2 = dir.resolve("2.jpg");
        final Path subFile = testFolder.resolve("a.txt");
        Files.writeString(subFile, "ABC");
        Files.writeString(file1, "something");
        Files.writeString(file2, "something else");

        Amberfic.create(dir);

        // when we modify a file and call the verify command then we get a correct outcome
        Files.writeString(subFile, "abc");
        final String[] argsVerify = {"verify", dir.toString()};
        final int exitCodeVerify = AmberficCLI.run(cmd, argsVerify);

        assertThat(errorWriter.toString()).isEmpty();
        assertThat(exitCodeVerify).isOne();
        assertThat(outWriter)
                .hasToString("Verified " + dir + ". 2 files match the manifest." + LINE_SEPARATOR
                        + "1 file didn't match the manifest:" + LINE_SEPARATOR
                        + "- test/a.txt" + LINE_SEPARATOR);
    }

    @Test
    void verifyListsADeletedFileAndExitsOne(@TempDir Path dir) throws IOException {
        // given a manifest after create run
        final Path testFolder = Files.createDirectories(dir.resolve("test"));
        final Path file1 = dir.resolve("1.jpg");
        final Path file2 = dir.resolve("2.jpg");
        final Path subFile = testFolder.resolve("a.txt");
        Files.writeString(subFile, "ABC");
        Files.writeString(file1, "something");
        Files.writeString(file2, "something else");

        Amberfic.create(dir);

        // when we delete a file and call the verify command then we get a correct outcome
        Files.delete(file2);
        final String[] argsVerify = {"verify", dir.toString()};
        final int exitCodeVerify = AmberficCLI.run(cmd, argsVerify);

        assertThat(errorWriter.toString()).isEmpty();
        assertThat(exitCodeVerify).isOne();
        assertThat(outWriter)
                .hasToString("Verified " + dir + ". 2 files match the manifest." + LINE_SEPARATOR
                        + "1 file is missing:" + LINE_SEPARATOR
                        + "- 2.jpg" + LINE_SEPARATOR);
    }

    @Test
    void verifyListsANewFileAndExitsOne(@TempDir Path dir) throws IOException {
        // given a manifest after create run
        final Path testFolder = Files.createDirectories(dir.resolve("test"));
        final Path file1 = dir.resolve("1.jpg");
        final Path file2 = dir.resolve("2.jpg");
        final Path subFile = testFolder.resolve("a.txt");
        Files.writeString(subFile, "ABC");
        Files.writeString(file1, "something");
        Files.writeString(file2, "something else");

        Amberfic.create(dir);

        // when we add a new file and call the verify command then we get a correct outcome
        final Path newFile = dir.resolve("3.jpg");
        Files.writeString(newFile, "something new");
        final String[] argsVerify = {"verify", dir.toString()};
        final int exitCodeVerify = AmberficCLI.run(cmd, argsVerify);

        assertThat(errorWriter.toString()).isEmpty();
        assertThat(exitCodeVerify).isOne();
        assertThat(outWriter)
                .hasToString("Verified " + dir + ". 3 files match the manifest." + LINE_SEPARATOR
                        + "1 file is not in the manifest:" + LINE_SEPARATOR
                        + "- 3.jpg" + LINE_SEPARATOR);
    }

    @Test
    void verifyListsFailedMissingAndNewFilesAndExitsOne(@TempDir Path dir) throws IOException {
        // given a manifest after create run
        final Path testFolder = Files.createDirectories(dir.resolve("test"));
        final Path file1 = dir.resolve("1.jpg");
        final Path file2 = dir.resolve("2.jpg");
        final Path subFile = testFolder.resolve("a.txt");
        Files.writeString(subFile, "ABC");
        Files.writeString(file1, "something");
        Files.writeString(file2, "something else");

        Amberfic.create(dir);

        // when we add a new file
        final Path newFile = dir.resolve("3.jpg");
        Files.writeString(newFile, "something new");

        // and we "corrupt" one
        Files.writeString(file2, "corrupted...");

        // and we delete one
        Files.delete(subFile);

        // and call the verify command

        final String[] argsVerify = {"verify", dir.toString()};
        final int exitCodeVerify = AmberficCLI.run(cmd, argsVerify);

        // then all those scenarios are reported correctly
        assertThat(errorWriter.toString()).isEmpty();
        assertThat(exitCodeVerify).isOne();
        assertThat(outWriter)
                .hasToString("Verified " + dir + ". 1 file matches the manifest." + LINE_SEPARATOR
                        + "1 file didn't match the manifest:" + LINE_SEPARATOR
                        + "- 2.jpg" + LINE_SEPARATOR
                        + "1 file is missing:" + LINE_SEPARATOR
                        + "- test/a.txt" + LINE_SEPARATOR
                        + "1 file is not in the manifest:" + LINE_SEPARATOR
                        + "- 3.jpg" + LINE_SEPARATOR);
    }

    @Test
    void verifyInformsTheUserIfTheManifestIsMissing(@TempDir Path dir) throws IOException {
        // given a file, but no manifest
        final Path file1 = dir.resolve("1.jpg");
        Files.writeString(file1, "something");

        // when we call the verify command then we get the correct output
        final String[] argsVerify = {"verify", dir.toString()};
        final int exitCodeVerify = AmberficCLI.run(cmd, argsVerify);

        assertThat(errorWriter)
                .hasToString("Manifest file not found, please have a manifest in the root of the folder." + " "
                        + dir.resolve("amberfic_checksum.sha512") + LINE_SEPARATOR);
        assertThat(outWriter.toString()).isEmpty();
        assertThat(exitCodeVerify).isEqualTo(2);
    }
}
