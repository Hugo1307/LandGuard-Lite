package io.github.hugo1307.landguard.messages.translations;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import com.google.inject.name.Named;
import io.github.hugo1307.landguard.messages.Message;
import org.bukkit.ChatColor;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import java.io.File;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.logging.Logger;

@Singleton
public class LanguageTranslationService {

    private final Logger logger;

    private final Map<String, TranslationSource> translationSources = new HashMap<>();
    private final Locale[] defaultLocales = {Locale.forLanguageTag("en-US"), Locale.forLanguageTag("pt-BR"),
            Locale.forLanguageTag("es-ES"), Locale.forLanguageTag("de-DE"), Locale.forLanguageTag("fr-FR"),
            Locale.forLanguageTag("it-IT"), Locale.forLanguageTag("zh-CN"), Locale.forLanguageTag("ar-SA")};

    @Inject
    public LanguageTranslationService(@Named("pluginLogger") Logger logger) {
        this.logger = logger;
    }

    public String translate(Player player, Message message, String... arguments) {
        return translate(player, message.getTranslationKey(), arguments);
    }

    public String translate(Player player, String translationKey, String... arguments) {
        Locale playerLocale = getPlayerLocale(player);
        if (translationSources.containsKey(playerLocale.getLanguage())) {
            return replaceArguments(translationSources.get(playerLocale.getLanguage()).getString(translationKey), arguments);
        }
        // Fallback to English if the translations are not available for player's locale
        return replaceArguments(translationSources.get(Locale.US.getLanguage()).getString(translationKey), arguments);
    }

    public String translate(Message message, String... arguments) {
        return replaceArguments(translationSources.get(Locale.US.getLanguage()).getString(message.getTranslationKey()), arguments);
    }

    public String translate(String translationKey, String... arguments) {
        return replaceArguments(translationSources.get(Locale.US.getLanguage()).getString(translationKey), arguments);
    }

    /**
     * Sends a translated message to the command sender
     *
     * <p>
     * The translated message includes the plugin prefix
     *
     * @param commandSender the command sender to send the message to (typically the console)
     * @param message the message to send
     */
    public void sendTranslatedMessage(CommandSender commandSender, Message message, String... arguments) {
        if (commandSender instanceof Player) {
            commandSender.sendMessage(getPluginPrefix() + translate((Player) commandSender, message, arguments));
        } else {
            commandSender.sendMessage(getPluginPrefix() + translate(message, arguments));
        }
    }

    /**
     * Save the default translation sources to the plugin's data folder
     *
     * @param plugin the plugin to save the default sources to
     */
    public void storeDefaultSources(JavaPlugin plugin) {
        for (Locale locale : defaultLocales) {
            String localePath = "lang" + File.separator + "lang-" + locale + ".yml";
            if (!new File(plugin.getDataFolder(), localePath).exists()) {
                plugin.saveResource(localePath, false);
                logger.info("Created default translation source for locale " + locale);
            }
        }
    }

    /**
     * Register the translation sources for the plugin
     *
     * <p>
     * Takes all the available locales and registers a translation source for each one
     *
     * @param plugin the plugin to register the sources for
     */
    public void registerTranslationSources(JavaPlugin plugin) {
        for (Locale locale : Locale.getAvailableLocales()) {
            TranslationSource source = new TranslationSource(locale, plugin);
            if (source.isAvailable()) {
                translationSources.put(locale.getLanguage(), source);
                logger.info("Registered translation source for locale " + locale);
            }
        }
    }

    public String getPluginPrefix() {
        return ChatColor.YELLOW + "LandGuard Lite" + ChatColor.YELLOW + " > " + ChatColor.RESET + ChatColor.GRAY;
    }

    private Locale getPlayerLocale(Player player) {
        return Locale.forLanguageTag(player.getLocale().replace("_", "-"));
    }

    private String replaceArguments(String message, String... arguments) {
        if (message == null) {
            logger.warning("Unable to find translation for message.");
            return "N/A";
        }
        for (int i = 0; i < arguments.length; i++) {
            message = message.replace("{" + i + "}", arguments[i]);
        }
        return ChatColor.translateAlternateColorCodes('§', message);
    }

}
