package io.github.hugo1307.landguard.config;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.data.LandGuardConfiguration;
import io.github.hugo1307.landguard.config.loaders.ConfigLoaderFactory;
import lombok.Getter;
import org.bukkit.configuration.file.FileConfiguration;

import java.io.File;

@Singleton
public class ConfigHandler {

    private final LandGuardLite plugin;

    @Getter
    private LandGuardConfiguration configuration;

    @Inject
    public ConfigHandler(LandGuardLite plugin) {
        this.plugin = plugin;
        init();
    }

    /**
     * Initializes the configuration file.
     *
     * <p>
     * This method will save the default configuration file if it does not exist.
     */
    public void init() {
        if (!new File(plugin.getDataFolder(), "config.yml").exists()) {
            plugin.saveDefaultConfig();
        }
        load();
    }

    /**
     * Load the configuration file into memory.
     */
    public void load() {
        this.configuration = ConfigLoaderFactory.getLoader(plugin).loadConfig(plugin);
    }

    /**
     * Get the Bukkit default configuration handler.
     *
     * @return the Bukkit default configuration handler
     */
    public FileConfiguration getBukkitConfig() {
        return plugin.getConfig();
    }

    /**
     * Get the plugin's data folder.
     *
     * @return the plugin's data folder
     */
    public File getDataFolder() {
        return plugin.getDataFolder();
    }

}
