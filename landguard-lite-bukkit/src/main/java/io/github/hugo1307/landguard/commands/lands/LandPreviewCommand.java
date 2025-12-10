package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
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
@Command(alias = "land preview", permission = PluginPermissions.PREVIEW_LAND, description = CommandTranslationKeys.PREVIEW_LAND_DESCRIPTION, isPlayerOnly = true)
@Dependencies(dependencies = {LandService.class, LanguageTranslationService.class, AccessService.class})
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.PREVIEW_LAND_ARG_LAND_ID, position = 0, parser = IntegerArgumentParser.class)
})
@SuppressWarnings("unused")
public class LandPreviewCommand extends BukkitDevCommand {

    private final AccessService accessService;

    public LandPreviewCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.accessService = getDependency(AccessService.class);
    }

    @Override
    public void execute() {

        LandService landService = getDependency(LandService.class);
        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        Integer landId = getArgumentParser(0).parse().map(Integer.class::cast).orElseThrow();

        Optional<Land> landOptional = landService.getLandById(landId);
        if (landOptional.isEmpty()) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_NOT_FOUND, String.valueOf(landId));
            return;
        }

        // If the sender is a player and does not have permission to preview the land and is not an admin, prevent the preview
        if (getCommandSender() instanceof Player && !getCommandSender().hasPermission(PluginPermissions.PREVIEW_ANY_LAND)
                && !accessService.isLandAccessible(landOptional.get(), (Player) getCommandSender())) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_PREVIEW_FORBIDDEN);
            return;
        }

        // Start the land preview animation with particles
        landService.previewLand(landOptional.get(), 10);
        translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_PREVIEW_STARTED);

    }

    @Override
    public List<String> onTabComplete(String[] args) {
        Player player = (Player) getCommandSender();
        if (args.length == 1) {
            return accessService.getAccessibleLands(player).stream()
                    .map(land -> String.valueOf(land.getId()))
                    .collect(Collectors.toUnmodifiableList());
        }
        return List.of();
    }
}
