package io.github.alexbujenita.amberfic.core;

sealed interface IntegrityCheckResult {

    String filePath();

    record Passed(String filePath) implements IntegrityCheckResult {}

    record Failed(String filePath, String newHash) implements IntegrityCheckResult {}

    record MissingFromManifest(String filePath, String hash) implements IntegrityCheckResult {}

    record MissingFromScan(String filePath) implements IntegrityCheckResult {}

    record Unreadable(String filePath) implements IntegrityCheckResult {}
}
