package io.github.hugo1307.landguard.interaction.sessions;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.interaction.*;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import org.bukkit.entity.Player;

import java.util.concurrent.atomic.AtomicReference;

/**
 * Pre-built interactive session for updating a land's description.
 */
public class LandDescriptionUpdateSession extends PreBuiltSession {

    private Land land;
    private LandService landService;
    private EconomyService economyService;
    private final AtomicReference<String> newDescription = new AtomicReference<>();

    public LandDescriptionUpdateSession(Player player, InteractiveSessionManager sessionManager, LanguageTranslationService translationService) {
        super(player, sessionManager, translationService);
    }

    /**
     * Add the session arguments to the session.
     *
     * @param land           the land to be added.
     * @param landService    the land service to be added.
     * @param economyService the economy service to be added.
     * @return the session instance.
     */
    public LandDescriptionUpdateSession withArguments(Land land, LandService landService, EconomyService economyService) {
        this.land = land;
        this.landService = landService;
        this.economyService = economyService;
        return this;
    }

    @Override
    public InteractiveSessionFormatter getFormatter() {
        return InteractiveSessionFormatter.builder(player, translationService)
                .title(translationService.translate(player, Message.LAND_DESCRIPTION_UPDATE_INTERACTION_TITLE))
                .summary(translationService.translate(player, Message.LAND_DESCRIPTION_UPDATE_INTERACTION_DESCRIPTION, land.getName()))
                .cancelMessage(translationService.translate(player, Message.LAND_DESCRIPTION_UPDATE_INTERACTION_CANCEL))
                .build();
    }

    @Override
    public InteractiveSession getSession() {
        return new InteractiveSessionBuilder(player, sessionManager)
                .withSessionFormatter(getFormatter())
                .withStep(
                        InteractiveStep.builder()
                                .message(translationService.translate(player, Message.LAND_RENAMING_INTERACTION_PROMPT_NAME))
                                .hint(translationService.translate(player, Message.LAND_RENAMING_INTERACTION_PROMPT_NAME_HINT))
                                .inputVerification(input -> input.length() > 2 && input.length() < 55)
                                .onValidInput(newDescription::set)
                                .build()
                )
                .withSessionEndCallback(() -> {
                    if (!economyService.verifyBalance(player, EconomyOperation.UPDATE_LAND_DESCRIPTION)) {
                        return;
                    }

                    landService.updateLandDescription(land, newDescription.get())
                            .thenRun(() -> {
                                economyService.verifiedWithdraw(player, EconomyOperation.UPDATE_LAND_DESCRIPTION);
                                translationService.sendTranslatedMessage(player, Message.LAND_DESCRIPTION_UPDATED, land.getName());
                            })
                            .exceptionally(throwable -> {
                                translationService.sendTranslatedMessage(player, Message.UNKNOWN_ERROR);
                                return null;
                            });
                })
                .build();
    }
}
