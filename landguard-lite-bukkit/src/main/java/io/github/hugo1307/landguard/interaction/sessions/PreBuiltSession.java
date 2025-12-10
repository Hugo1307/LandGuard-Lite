package io.github.hugo1307.landguard.interaction.sessions;

import io.github.hugo1307.landguard.interaction.InteractiveSession;
import io.github.hugo1307.landguard.interaction.InteractiveSessionFormatter;
import io.github.hugo1307.landguard.interaction.InteractiveSessionManager;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import org.bukkit.entity.Player;

/**
 * This interface represents a "ready-to-use" session that can be used in the plugin.
 */
public abstract class PreBuiltSession {

    protected final Player player;
    protected final InteractiveSessionManager sessionManager;
    protected final LanguageTranslationService translationService;

    protected PreBuiltSession(Player player, InteractiveSessionManager sessionManager, LanguageTranslationService translationService) {
        this.player = player;
        this.sessionManager = sessionManager;
        this.translationService = translationService;
    }

    /**
     * Get the formatter for the session.
     *
     * @return an {@link InteractiveSessionFormatter} object representing the formatter for the session.
     */
    public abstract InteractiveSessionFormatter getFormatter();

    /**
     * Get the interactive session.
     *
     * @return an {@link InteractiveSession} object representing the interactive session.
     */
    public abstract InteractiveSession getSession();

    /**
     * Start the session.
     */
    public void startSession() {
        getSession().startSession();
    }

}
