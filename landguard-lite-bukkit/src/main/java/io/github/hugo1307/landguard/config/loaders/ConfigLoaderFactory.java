package io.github.hugo1307.landguard.config.loaders;

import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.loaders.implementation.ConfigLoader_116_119;
import io.github.hugo1307.landguard.config.loaders.implementation.ConfigLoader_120_121;
import io.github.hugo1307.landguard.version.MinecraftVersion;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;

import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class ConfigLoaderFactory {

    private static final Set<ConfigLoader> loaders = Set.of(
            new ConfigLoader_116_119(),
            new ConfigLoader_120_121()
    );

    public static ConfigLoader getLoader(LandGuardLite plugin) {
        MinecraftVersion currentVersion = MinecraftVersion.parse(plugin.getServer().getVersion());
        return loaders.stream()
                .filter(loader -> loader.isVersionSupported(currentVersion))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException("No config loader found for version: " + currentVersion));
    }

}
