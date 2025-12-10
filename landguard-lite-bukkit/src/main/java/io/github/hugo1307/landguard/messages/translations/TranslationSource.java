package io.github.hugo1307.landguard.messages.translations;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.bukkit.configuration.file.YamlConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.io.File;
import java.util.Locale;

@Getter
@RequiredArgsConstructor
public class TranslationSource {

    private final Locale locale;
    private final JavaPlugin plugin;

    public String getString(String key) {
        return getTranslationConfiguration().getString(key);
    }

    public boolean isAvailable() {
        return getTranslationFile().exists();
    }

    private YamlConfiguration getTranslationConfiguration() {
        if (!isAvailable()) {
            throw new IllegalStateException("Translation file not found for locale " + locale);
        }
        return YamlConfiguration.loadConfiguration(getTranslationFile());
    }

    private File getTranslationFile() {
        return new File(plugin.getDataFolder(), "lang" + File.separator + "lang-" + locale + ".yml");
    }

}
