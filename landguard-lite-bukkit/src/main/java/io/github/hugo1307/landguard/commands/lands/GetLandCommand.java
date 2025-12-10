package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.summary.LandInformationSummary;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@AutoValidation
@Command(alias = "land info", permission = PluginPermissions.GET_LAND_INFORMATION, description = CommandTranslationKeys.LAND_INFO_DESCRIPTION, isPlayerOnly = true)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.LAND_INFO_ARG_LAND_ID, position = 0, parser = IntegerArgumentParser.class)
})
@Dependencies(dependencies = {LanguageTranslationService.class, LandService.class})
@SuppressWarnings("unused")
public class GetLandCommand extends BukkitDevCommand {

    public GetLandCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        LandService landService = getDependency(LandService.class);

        Player player = (Player) getCommandSender();
        int landId = (int) super.getArgumentParser(0).parse().orElseThrow();

        Optional<Land> optionalLand = landService.getLandById(landId);
        if (optionalLand.isEmpty()) {
            translationService.sendTranslatedMessage(player, Message.LAND_NOT_FOUND, String.valueOf(landId));
            return;
        }

        Land land = optionalLand.get();
        LandInformationSummary summary = new LandInformationSummary(player, translationService, land);
        summary.sendSummary();

    }

    @Override
    public List<String> onTabComplete(String[] args) {

        AccessService accessService = getDependency(AccessService.class);
        Player player = (Player) getCommandSender();

        if (args.length == 1) {
            return accessService.getAccessibleLands(player).stream()
                    .map(land -> String.valueOf(land.getId()))
                    .collect(Collectors.toUnmodifiableList());
        }
        return List.of();

    }

}
