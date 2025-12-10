package io.github.hugo1307.landguard.commands.admin;

import dev.hugog.minecraft.dev_command.annotations.AutoValidation;
import dev.hugog.minecraft.dev_command.annotations.Command;
import dev.hugog.minecraft.dev_command.annotations.Dependencies;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.config.ConfigHandler;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;

import java.util.List;

@AutoValidation
@Command(alias = "reload", permission = PluginPermissions.RELOAD_CONFIG, description = CommandTranslationKeys.RELOAD_DESCRIPTION, isPlayerOnly = true)
@Dependencies(dependencies = {ConfigHandler.class, LanguageTranslationService.class})
@SuppressWarnings("unused") // Used by DevCommand
public class ReloadCommand extends BukkitDevCommand {

    public ReloadCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        ConfigHandler configHandler = getDependency(ConfigHandler.class);
        configHandler.load();

        translationService.sendTranslatedMessage(getCommandSender(), Message.CONFIG_RELOADED);

    }

    @Override
    public List<String> onTabComplete(String[] strings) {
        return List.of();
    }

}
