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
 * Pre-built interactive session for renaming a land.
 */
public class LandRenameSession extends PreBuiltSession {

    private Land land;
    private LandService landService;
    private EconomyService economyService;
    private final AtomicReference<String> newName = new AtomicReference<>();

    public LandRenameSession(Player player, InteractiveSessionManager sessionManager, LanguageTranslationService translationService) {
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
    public LandRenameSession withArguments(Land land, LandService landService, EconomyService economyService) {
        this.land = land;
        this.landService = landService;
        this.economyService = economyService;
        return this;
    }

    @Override
    public InteractiveSessionFormatter getFormatter() {
        return InteractiveSessionFormatter.builder(player, translationService)
                .title(translationService.translate(player, Message.LAND_RENAMING_INTERACTION_TITLE))
                .summary(translationService.translate(player, Message.LAND_RENAMING_INTERACTION_DESCRIPTION, land.getName()))
                .cancelMessage(translationService.translate(player, Message.LAND_RENAMING_INTERACTION_CANCEL))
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
                                .onValidInput(newName::set)
                                .build()
                )
                .withSessionEndCallback(() -> {
                    if (!economyService.verifyBalance(player, EconomyOperation.RENAME_LAND)) {
                        return;
                    }

                    String oldName = land.getName();
                    landService.renameLand(land, newName.get())
                            .thenRun(() -> {
                                economyService.verifiedWithdraw(player, EconomyOperation.RENAME_LAND);
                                translationService.sendTranslatedMessage(player, Message.LAND_RENAMING_RENAMED, oldName, newName.get());
                            })
                            .exceptionally(throwable -> {
                                translationService.sendTranslatedMessage(player, Message.UNKNOWN_ERROR);
                                return null;
                            });
                })
                .build();
    }

}
