package io.github.hugo1307.landguard.config.loaders;

import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.data.LandGuardConfiguration;
import io.github.hugo1307.landguard.version.AbstractVersionHandler;
import io.github.hugo1307.landguard.version.MinecraftVersion;

public abstract class ConfigLoader extends AbstractVersionHandler {

    protected ConfigLoader(MinecraftVersion fromVersion, MinecraftVersion toVersion) {
        super(fromVersion, toVersion);
    }

    public abstract LandGuardConfiguration loadConfig(LandGuardLite plugin);

}
