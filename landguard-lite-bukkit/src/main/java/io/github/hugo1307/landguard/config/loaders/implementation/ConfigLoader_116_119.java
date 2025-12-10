package io.github.hugo1307.landguard.config.loaders.implementation;

import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.data.LandGuardConfiguration;
import io.github.hugo1307.landguard.config.loaders.ConfigLoader;
import io.github.hugo1307.landguard.version.MinecraftVersion;
import org.yaml.snakeyaml.DumperOptions;
import org.yaml.snakeyaml.Yaml;
import org.yaml.snakeyaml.constructor.CustomClassLoaderConstructor;
import org.yaml.snakeyaml.representer.Representer;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileNotFoundException;
import java.io.InputStream;

public class ConfigLoader_116_119 extends ConfigLoader {
    public ConfigLoader_116_119() {
        super(new MinecraftVersion(16, 0), new MinecraftVersion(19, 4));
    }

    @Override
    public LandGuardConfiguration loadConfig(LandGuardLite plugin) {
        Representer representer = new Representer(new DumperOptions());
        representer.getPropertyUtils().setSkipMissingProperties(true);
        Yaml yaml = new Yaml(new CustomClassLoaderConstructor(LandGuardConfiguration.class.getClassLoader()), representer);

        InputStream inputStream;
        try {
            inputStream = new FileInputStream(new File(plugin.getDataFolder(), "config.yml"));
        } catch (FileNotFoundException e) {
            throw new RuntimeException(e);
        }

        plugin.reloadConfig();
        return yaml.loadAs(inputStream, LandGuardConfiguration.class);
    }
}
