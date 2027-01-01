package com.soloskyblock.util;

import org.bukkit.configuration.InvalidConfigurationException;
import org.bukkit.configuration.file.YamlConfiguration;

import java.io.File;
import java.io.IOException;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Strict YAML loading and replace-safe persistence for player data files.
 *
 * A failed load is fatal to plugin startup: callers must not continue with an
 * empty configuration and later overwrite the original data.
 */
public final class SafeYaml {

    private SafeYaml() {
    }

    public static YamlConfiguration load(File target) {
        YamlConfiguration config = new YamlConfiguration();
        if (target == null || !target.exists()) {
            return config;
        }
        try {
            config.load(target);
            return config;
        } catch (IOException ex) {
            throw loadFailure(target, ex);
        } catch (InvalidConfigurationException ex) {
            throw loadFailure(target, ex);
        }
    }

    private static IllegalStateException loadFailure(File target, Exception cause) {
        return new IllegalStateException(
                "Could not load " + target.getName() + " safely. Do not let the plugin save empty data. "
                        + "Restore " + target.getName() + ".bak (if available) to "
                        + target.getAbsolutePath() + " and restart the server.",
                cause);
    }

    public static void save(YamlConfiguration config, File target) throws IOException {
        if (config == null) {
            throw new IllegalArgumentException("YAML configuration cannot be null");
        }
        if (target == null) {
            throw new IllegalArgumentException("YAML target file cannot be null");
        }

        File parent = target.getAbsoluteFile().getParentFile();
        if (parent == null) {
            throw new IOException("Cannot determine parent directory for " + target.getAbsolutePath());
        }
        if (!parent.isDirectory() && !parent.mkdirs() && !parent.isDirectory()) {
            throw new IOException("Could not create data directory " + parent.getAbsolutePath());
        }

        Path targetPath = target.toPath();
        Path tempPath = new File(parent, target.getName() + ".tmp").toPath();
        Path backupPath = new File(parent, target.getName() + ".bak").toPath();
        Path backupTempPath = new File(parent, target.getName() + ".bak.tmp").toPath();

        try {
            // Write the complete new YAML before touching the current data file.
            config.save(tempPath.toFile());

            // Preserve the previous file as a backup before replacing it.
            if (Files.exists(targetPath)) {
                Files.copy(targetPath, backupTempPath, StandardCopyOption.REPLACE_EXISTING);
                moveReplacing(backupTempPath, backupPath);
            }

            moveReplacing(tempPath, targetPath);
        } finally {
            Files.deleteIfExists(tempPath);
            Files.deleteIfExists(backupTempPath);
        }
    }

    private static void moveReplacing(Path source, Path target) throws IOException {
        try {
            Files.move(source, target,
                    StandardCopyOption.REPLACE_EXISTING,
                    StandardCopyOption.ATOMIC_MOVE);
        } catch (AtomicMoveNotSupportedException ex) {
            // Some filesystems do not implement atomic rename; use a replace move.
            Files.move(source, target, StandardCopyOption.REPLACE_EXISTING);
        }
    }
}
