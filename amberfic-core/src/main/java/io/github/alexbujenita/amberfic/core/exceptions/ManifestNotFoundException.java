package io.github.alexbujenita.amberfic.core.exceptions;

import java.nio.file.NoSuchFileException;

/**
 * Thrown when the manifest is not found.
 */
@SuppressWarnings("java:S110")
public class ManifestNotFoundException extends NoSuchFileException {
    public ManifestNotFoundException(String file, NoSuchFileException cause, String reason) {
        super(file, null, reason);
        initCause(cause);
    }
}
