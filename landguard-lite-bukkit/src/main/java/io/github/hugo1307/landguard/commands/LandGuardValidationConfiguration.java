package io.github.hugo1307.landguard.commands;

import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.validation.IAutoValidationConfiguration;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

public class LandGuardValidationConfiguration implements IAutoValidationConfiguration {

    private final LanguageTranslationService languageTranslationService;

    public LandGuardValidationConfiguration(LanguageTranslationService languageTranslationService) {
        this.languageTranslationService = languageTranslationService;
    }

    @Override
    public String getNoPermissionMessage(BukkitDevCommand bukkitDevCommand) {
        CommandSender commandSender = bukkitDevCommand.getCommandSender();
        if (commandSender instanceof Player) {
            return languageTranslationService.getPluginPrefix() + languageTranslationService.translate((Player) commandSender, Message.NO_PERMISSION);
        }
        return languageTranslationService.getPluginPrefix() + languageTranslationService.translate(Message.NO_PERMISSION);
    }

    @Override
    public String getInvalidArgumentsMessage(BukkitDevCommand bukkitDevCommand) {
        CommandSender commandSender = bukkitDevCommand.getCommandSender();
        if (commandSender instanceof Player) {
            return languageTranslationService.getPluginPrefix() + languageTranslationService.translate((Player) commandSender, Message.INVALID_ARGUMENTS);
        }
        return languageTranslationService.getPluginPrefix() + languageTranslationService.translate(Message.INVALID_ARGUMENTS);
    }

    @Override
    public String getInvalidSenderMessage(BukkitDevCommand bukkitDevCommand) {
        CommandSender commandSender = bukkitDevCommand.getCommandSender();
        if (commandSender instanceof Player) {
            return languageTranslationService.getPluginPrefix() + languageTranslationService.translate((Player) commandSender, Message.PLAYER_ONLY_COMMAND);
        }
        return languageTranslationService.getPluginPrefix() + languageTranslationService.translate(Message.PLAYER_ONLY_COMMAND);
    }

}
