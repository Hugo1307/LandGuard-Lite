package io.github.hugo1307.landguard.interaction.sessions;


import io.github.hugo1307.landguard.config.ConfigHandler;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.interaction.*;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.LandCreationService;
import org.bukkit.entity.Player;

/**
 * Pre-built interactive session for creating a land.
 */
public class LandCreationSession extends PreBuiltSession {

    private Land land;
    private LandCreationService landCreationService;
    private ConfigHandler configHandler;

    public LandCreationSession(Player player, InteractiveSessionManager sessionManager, LanguageTranslationService translationService) {
        super(player, sessionManager, translationService);
    }

    /**
     * Add the land to the session.
     *
     * @param land                the land to be added
     * @param landCreationService the land creation service to be added
     * @param configHandler       the config handler to be added
     * @return the session instance
     */
    public LandCreationSession withArguments(Land land, LandCreationService landCreationService, ConfigHandler configHandler) {
        this.land = land;
        this.landCreationService = landCreationService;
        this.configHandler = configHandler;
        return this;
    }

    @Override
    public InteractiveSessionFormatter getFormatter() {
        return InteractiveSessionFormatter.builder(player, translationService)
                .title(translationService.translate(player, Message.LAND_CREATION_INTERACTION_TITLE))
                .summary(translationService.translate(player, Message.LAND_CREATION_INTERACTION_DESCRIPTION))
                .cancelMessage(translationService.translate(player, Message.LAND_CREATION_INTERACTION_CANCEL))
                .finalMessage(translationService.translate(player, Message.LAND_CREATION_STARTED))
                .build();
    }

    @Override
    public InteractiveSession getSession() {
        return new InteractiveSessionBuilder(player, sessionManager)
                .withSessionFormatter(getFormatter())
                .withSteps(
                        InteractiveStep.builder()
                                .message(translationService.translate(player, Message.LAND_CREATION_INTERACTION_PROMPT_NAME))
                                .hint(translationService.translate(player, Message.LAND_CREATION_INTERACTION_PROMPT_NAME_HINT))
                                .inputVerification(input -> input.length() > 2 && input.length() < 55)
                                .onValidInput(land::setName)
                                .build(),
                        InteractiveStep.builder()
                                .message(translationService.translate(player, Message.LAND_CREATION_INTERACTION_PROMPT_DESCRIPTION))
                                .hint(translationService.translate(player, Message.LAND_CREATION_INTERACTION_PROMPT_DESCRIPTION_HINT))
                                .inputVerification(input -> input.length() < 220)
                                .onValidInput(input -> {
                                    if (input.isEmpty()) {
                                        input = configHandler.getConfiguration().getGeneral().getDefaultDescription();
                                    }
                                    land.setDescription(input);
                                })
                                .build()
                )
                .withSessionEndCallback(() -> landCreationService.startLandBoundaryDefinition(player, land))
                .build();
    }
}
