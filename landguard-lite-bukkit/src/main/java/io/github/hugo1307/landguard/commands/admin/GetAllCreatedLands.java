package io.github.hugo1307.landguard.commands.admin;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.summary.LandListSummary;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;

@AutoValidation
@Command(alias = "land all", permission = PluginPermissions.GET_ALL_LANDS, description = CommandTranslationKeys.GET_ALL_LANDS_DESCRIPTION, isPlayerOnly = true)
@Dependencies(dependencies = {LanguageTranslationService.class})
@Arguments(value = {
        @Argument(name = "page", description = CommandTranslationKeys.GET_ALL_LANDS_ARG_PAGE, position = 0, parser = IntegerArgumentParser.class, optional = true)
})
@SuppressWarnings("unused")
public class GetAllCreatedLands extends BukkitDevCommand {

    public GetAllCreatedLands(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        LandService landService = getDependency(LandService.class);
        Player player = (Player) getCommandSender();
        Integer page = getOptionalArgumentParser(0)
                .map(argumentParser -> argumentParser.parse()
                        .map(Integer.class::cast)
                        .orElse(0))
                .orElse(0);

        Set<Land> lands = landService.getAllLands();
        if (lands.isEmpty()) {
            translationService.sendTranslatedMessage(player, Message.NO_LANDS_FOUND);
            return;
        }

        LandListSummary summary = new LandListSummary(player, translationService, landService.getAllLands());
        summary.sendSummary(this.getCommandData().getAlias(), String.valueOf(page));

    }

    @Override
    public List<String> onTabComplete(String[] strings) {
        return List.of();
    }
}
