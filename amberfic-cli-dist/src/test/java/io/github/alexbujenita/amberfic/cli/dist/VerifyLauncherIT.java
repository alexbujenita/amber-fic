package io.github.alexbujenita.amberfic.cli.dist;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.fail;

import io.github.alexbujenita.amberfic.core.Amberfic;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.OS;
import org.junit.jupiter.api.io.TempDir;

class VerifyLauncherIT {

    private static final String LINE_SEPARATOR = System.lineSeparator();

    @Test
    void jlinkLauncherReportsACorruptedFileAndExitsOne(@TempDir Path tmp) throws IOException, InterruptedException {
        // given a manifest for photos/1.jpg, then 1.jpg changes
        final Path photos = Files.createDirectories(tmp.resolve("photos"));
        final Path photo = photos.resolve("1.jpg");
        Files.writeString(photo, "original");
        Amberfic.create(photos);
        Files.writeString(photo, "corrupted");

        // the jlink launcher script starts the image's own java with the CLI as a named module
        // jlink writes a .bat next to the shell script on Windows
        final boolean isWindows = OS.WINDOWS.isCurrentOs();
        final Path jlinkAmberfic =
                Path.of("target", "maven-jlink", "default", "bin", isWindows ? "amberfic.bat" : "amberfic");

        // stdout/stderr go to files outside photos, so verify does not see them as new files
        final Path stdout = tmp.resolve("stdout.txt");
        final Path stderr = tmp.resolve("stderr.txt");
        final Process process = new ProcessBuilder(jlinkAmberfic.toString(), "verify", photos.toString())
                .redirectOutput(stdout.toFile())
                .redirectError(stderr.toFile())
                .start();

        if (!process.waitFor(Duration.ofSeconds(30))) {
            process.destroyForcibly();
            fail("amberfic did not finish within 30 seconds");
        }

        // then the OS sees exit 1 and the failed file is listed
        assertThat(process.exitValue()).isOne();
        assertThat(Files.readString(stdout))
                .contains("1 file didn't match the manifest:" + LINE_SEPARATOR + "- 1.jpg" + LINE_SEPARATOR);
        assertThat(Files.readString(stderr)).isEmpty();
    }
}
