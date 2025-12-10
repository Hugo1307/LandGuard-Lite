package io.github.hugo1307.landguard.interaction.sessions;

import dev.hugog.minecraft.dev_command.DevCommand;
import dev.hugog.minecraft.dev_command.commands.handler.CommandHandler;
import dev.hugog.minecraft.dev_command.integration.Integration;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.commands.members.AddMemberCommand;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.interaction.*;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import org.bukkit.entity.Player;

/**
 * Pre-built interactive session for adding a member to a land.
 */
public class MemberAddSession extends PreBuiltSession {

    private final LandGuardLite landGuardLite;
    private final Land land;

    private String memberName;

    public MemberAddSession(Player player, InteractiveSessionManager sessionManager, LanguageTranslationService translationService, LandGuardLite landGuardLite, Land land) {
        super(player, sessionManager, translationService);
        this.landGuardLite = landGuardLite;
        this.land = land;
    }

    @Override
    public InteractiveSessionFormatter getFormatter() {
        return InteractiveSessionFormatter.builder(player, translationService)
                .title(translationService.translate(player, Message.MEMBER_ADDITION_INTERACTION_TITLE))
                .summary(translationService.translate(player, Message.MEMBER_ADDITION_INTERACTION_DESCRIPTION, land.getName()))
                .cancelMessage(translationService.translate(player, Message.MEMBER_ADDITION_INTERACTION_CANCEL))
                .build();
    }

    @Override
    public InteractiveSession getSession() {
        return new InteractiveSessionBuilder(player, sessionManager)
                .withSessionFormatter(getFormatter())
                .withStep(
                        InteractiveStep.builder()
                                .message(translationService.translate(player, Message.MEMBER_ADDITION_INTERACTION_PROMPT_NAME))
                                .inputVerification(input -> !input.isEmpty() && input.length() <= 16)
                                .onValidInput(input -> this.memberName = input)
                                .build()
                )
                .withSessionEndCallback(() -> {
                    // Execute the command to add the member internally to reuse the same logic
                    Integration pluginCommandIntegration = Integration.createFromPlugin(landGuardLite);
                    CommandHandler commandHandler = DevCommand.getOrCreateInstance().getCommandHandler();
                    commandHandler.executeCommand(pluginCommandIntegration, player, AddMemberCommand.class, String.valueOf(land.getId()), memberName);
                })
                .build();
    }
}
