package dev.vibeloader.runtime;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.Properties;
import java.util.regex.Pattern;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

public final class ModDescriptorReader {
    private static final String DESCRIPTOR_PATH = "META-INF/vibe.mod.properties";
    private static final Pattern MOD_ID_PATTERN = Pattern.compile("[a-z0-9._-]+");

    public ModMetadata read(Path jarPath) throws ModLoadException {
        try (ZipFile zipFile = new ZipFile(jarPath.toFile())) {
            ZipEntry descriptorEntry = zipFile.getEntry(DESCRIPTOR_PATH);
            if (descriptorEntry == null) {
                throw new ModLoadException("Missing " + DESCRIPTOR_PATH + " in " + jarPath);
            }

            Properties properties = new Properties();
            try (InputStream inputStream = zipFile.getInputStream(descriptorEntry)) {
                properties.load(inputStream);
            }

            String id = required(properties, "id", jarPath);
            if (!MOD_ID_PATTERN.matcher(id).matches()) {
                throw new ModLoadException("Invalid mod id '" + id + "' in " + jarPath);
            }

            String entrypoint = required(properties, "entrypoint", jarPath);
            String name = properties.getProperty("name", id);
            String version = properties.getProperty("version", "0.1.0");
            String description = properties.getProperty("description", "");

            return new ModMetadata(id, name, version, entrypoint, description);
        } catch (IOException exception) {
            throw new ModLoadException("Failed to read mod descriptor from " + jarPath, exception);
        }
    }

    private static String required(Properties properties, String key, Path jarPath) throws ModLoadException {
        String value = properties.getProperty(key);
        if (value == null || value.isBlank()) {
            throw new ModLoadException("Missing '" + key + "' in " + jarPath);
        }
        return value.strip();
    }
}

