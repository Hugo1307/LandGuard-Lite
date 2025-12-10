package io.github.hugo1307.landguard.version;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor(access = AccessLevel.PROTECTED)
public class AbstractVersionHandler implements VersionHandler {
    protected final MinecraftVersion fromVersion;
    protected final MinecraftVersion toVersion;

    @Override
    public boolean isVersionSupported(MinecraftVersion version) {
        return version.compareTo(fromVersion) >= 0 && version.compareTo(toVersion) <= 0;
    }
}
