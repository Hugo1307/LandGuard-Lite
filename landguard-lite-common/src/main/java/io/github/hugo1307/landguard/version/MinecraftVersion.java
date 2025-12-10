package io.github.hugo1307.landguard.version;

import lombok.RequiredArgsConstructor;

import java.util.Objects;

@RequiredArgsConstructor
public class MinecraftVersion implements Comparable<MinecraftVersion> {

    private final int major;
    private final int minor;

    public static MinecraftVersion parse(String versionString) {
        // Example format: "4484-Spigot-3dafb73-d688748 (MC: 1.21.5)"
        int start = versionString.indexOf("(MC: ") + 5;
        int end = versionString.indexOf(")", start);

        String strippedVersion = versionString.substring(start, end);
        String[] parts = strippedVersion.split("\\.");
        int major = Integer.parseInt(parts[1]);
        int minor = (parts.length > 2) ? Integer.parseInt(parts[2]) : 0;
        return new MinecraftVersion(major, minor);
    }

    @Override
    public int compareTo(MinecraftVersion o) {
        if (this.major != o.major) {
            return Integer.compare(this.major, o.major);
        }
        return Integer.compare(this.minor, o.minor);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        MinecraftVersion that = (MinecraftVersion) o;
        return major == that.major && minor == that.minor;
    }

    @Override
    public int hashCode() {
        return Objects.hash(major, minor);
    }

    @Override
    public String toString() {
        return major + "." + minor;
    }
}

