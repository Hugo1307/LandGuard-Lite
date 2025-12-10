package io.github.hugo1307.landguard.config.loaders.implementation;

import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.data.LandGuardConfiguration;
import io.github.hugo1307.landguard.config.loaders.ConfigLoader;
import io.github.hugo1307.landguard.version.MinecraftVersion;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.LoaderOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.Constructor;
import org.yaml.snakeyaml.representer.Representer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class ConfigLoader_120_121 extends ConfigLoader {
    public ConfigLoader_120_121() {
        super(new MinecraftVersion(20, 0), new MinecraftVersion(21, 10));
    }

    @Override
    public LandGuardConfiguration loadConfig(LandGuardLite plugin) {
        Representer representer = new Representer(new DumperOptions());
        representer.getPropertyUtils().setSkipMissingProperties(true);

        Yaml yaml = new Yaml(new Constructor(LandGuardConfiguration.class, new LoaderOptions()), representer);
        InputStream inputStream;
        try {
            inputStream = new FileInputStream(new File(plugin.getDataFolder(), "config.yml"));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        plugin.reloadConfig();
        return yaml.load(inputStream);
    }
}
