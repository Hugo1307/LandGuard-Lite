package io.github.hugo1307.landguard.commands.misc;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.summary.HelpCommandsSummary;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@Command(alias = "help", permission = PluginPermissions.PLUGIN_HELP, description = CommandTranslationKeys.HELP_DESCRIPTION, isPlayerOnly = true)
@Arguments(value = {
        @Argument(name = "page", description = CommandTranslationKeys.HELP_ARG_PAGE, position = 0, parser = IntegerArgumentParser.class, optional = true),
})
@Dependencies(dependencies = {LanguageTranslationService.class, LandGuardLite.class})
@AutoValidation(arguments = false)
@SuppressWarnings("unused")
public class HelpCommand extends BukkitDevCommand {

    public HelpCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        LandGuardLite plugin = getDependency(LandGuardLite.class);
        Player player = (Player) getCommandSender();
        Integer page = getOptionalArgumentParser(0)
                .map(argumentParser -> argumentParser.parse()
                        .map(Integer.class::cast)
                        .orElse(0))
                .orElse(0);

        HelpCommandsSummary summary = new HelpCommandsSummary(player, translationService, plugin);
        summary.sendSummary(String.valueOf(page));

    }

    @Override
    public List<String> onTabComplete(String[] args) {
        return List.of();
    }

}
