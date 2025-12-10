package io.github.hugo1307.landguard.version;

public interface VersionHandler {

    /**
     * Get the minimum version supported by this handler.
     */
    MinecraftVersion getFromVersion();

    /**
     * Get the maximum version supported by this handler.
     */
    MinecraftVersion getToVersion();

    /**
     * Check if the given version is supported by this handler.
     *
     * @param version the version to check
     * @return true if the version is supported, false otherwise
     */
    boolean isVersionSupported(MinecraftVersion version);

}
