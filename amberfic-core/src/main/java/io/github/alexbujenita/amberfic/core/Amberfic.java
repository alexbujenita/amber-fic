package io.github.alexbujenita.amberfic.core;

import io.github.alexbujenita.amberfic.core.exceptions.ManifestAlreadyExistsException;
import io.github.alexbujenita.amberfic.core.exceptions.SourceDirectoryNotFoundException;
import io.github.alexbujenita.amberfic.core.exceptions.SourceNotDirectoryException;
import io.github.alexbujenita.amberfic.core.exceptions.StaleTempFileException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.ArrayList;
import java.util.List;

public final class Amberfic {

    private Amberfic() {}

    public static void create(Path root) throws IOException {
        final Hasher hasher = new Hasher();
        final String manifestFileName = ManifestFiles.fileName(hasher.getAlgorithm());

        // check the source exists and that it is a directory
        try {
            final BasicFileAttributes attrs = Files.readAttributes(root, BasicFileAttributes.class);
            if (!attrs.isDirectory()) {
                throw new SourceNotDirectoryException(root.toString());
            }
        } catch (NoSuchFileException nsfe) {
            throw new SourceDirectoryNotFoundException(root.toString(), nsfe, "Input source not found.");
        }

        // check the manifest, there shouldn't be one
        final Path manifestFilePath = root.resolve(manifestFileName);

        if (Files.exists(manifestFilePath)) {
            throw new ManifestAlreadyExistsException(manifestFilePath.toString());
        }

        // also check the tmp manifest doesn't exist, stop early instead of erroring after a long hashing session
        final Path manifestTmpFilePath = root.resolve(manifestFileName + ManifestFiles.TMP_SUFFIX);

        if (Files.exists(manifestTmpFilePath)) {
            throw new StaleTempFileException(manifestTmpFilePath.toString(), null);
        }

        final Results walkResults = new FileWalker().walk(root);
        final List<ChecksumEntry> entries =
                new ArrayList<>(walkResults.scannedFiles().size());

        for (final ScannedFile scannedFile : walkResults.scannedFiles()) {
            try (InputStream inputStream = Files.newInputStream(scannedFile.path())) {
                entries.add(new ChecksumEntry(hasher.hash(inputStream), scannedFile.relativeName()));
            }
        }

        final ChecksumWriter checksumWriter = new ChecksumWriter(entries);
        checksumWriter.write(manifestFilePath);
    }

    public static VerificationReport verify(Path root) throws IOException {
        final Hasher hasher = new Hasher();
        final String manifestFileName = ManifestFiles.fileName(hasher.getAlgorithm());
        final Path manifestPath = root.resolve(manifestFileName);

        final ChecksumManifest manifest = new ChecksumReader().parseChecksum(manifestPath);
        final Results verifyWalkResults = new FileWalker().walk(root, false, manifestPath);
        final List<IntegrityCheckResult> checkResults =
                new IntegrityChecker(verifyWalkResults.scannedFiles(), manifest).calculateIntegrityResults();

        return new VerificationReport(
                IntegritySummary.of(checkResults).counts(),
                verifyWalkResults.ignored().size(),
                pathsOf(checkResults, IntegrityCheckResult.Failed.class),
                pathsOf(checkResults, IntegrityCheckResult.MissingFromScan.class),
                pathsOf(checkResults, IntegrityCheckResult.MissingFromManifest.class));
    }

    private static <T extends IntegrityCheckResult> List<String> pathsOf(
            List<IntegrityCheckResult> results, Class<T> type) {
        return results.stream()
                .filter(type::isInstance)
                .map(IntegrityCheckResult::filePath)
                .toList();
    }
}
