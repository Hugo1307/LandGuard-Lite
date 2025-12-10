package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.StringArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@Command(alias = "land setdesc", permission = PluginPermissions.UPDATE_LAND_DESCRIPTION, description = CommandTranslationKeys.UPDATE_DESCRIPTION_LAND_DESCRIPTION, isPlayerOnly = true)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.UPDATE_DESCRIPTION_LAND_ARG_LAND_ID, position = 0, parser = StringArgumentParser.class),
        @Argument(name = "description", description = CommandTranslationKeys.UPDATE_DESCRIPTION_LAND_ARG_NEW_DESCRIPTION, position = 1, optional = true, parser = StringArgumentParser.class)
})
@Dependencies(dependencies = {LandService.class, AccessService.class, LanguageTranslationService.class})
@AutoValidation(arguments = false)
@SuppressWarnings("unused")
public class UpdateDescriptionLandCommand extends BukkitDevCommand {

    private final LandService landService;

    public UpdateDescriptionLandCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.landService = getDependency(LandService.class);
    }

    @Override
    public void execute() {

        AccessService accessService = getDependency(AccessService.class);
        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        EconomyService economyService = getDependency(EconomyService.class);

        Player player = (Player) getCommandSender();

        if (getArgs().length < 2) {
            translationService.sendTranslatedMessage(player, Message.INVALID_ARGUMENTS);
            return;
        }

        String landIdentifier = getArgs()[0];
        String newDescription = String.join(" ", List.of(getArgs()).subList(1, getArgs().length));

        // If the landIdentifier is a number, it will try to find the land by id, otherwise it will try to find the land by name.
        Supplier<Optional<Land>> findLandOperation = landIdentifier.matches("\\d+") ?
                () -> landService.getLandById(Integer.parseInt(landIdentifier)) :
                () -> landService.getLandByName(landIdentifier);

        Optional<Land> optionalLand = findLandOperation.get();
        if (optionalLand.isEmpty()) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_NOT_FOUND, landIdentifier);
            return;
        }

        Land land = optionalLand.get();
        if (!accessService.hasPermission(player, land.getId(), LandPermission.UPDATE_DESCRIPTION)) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_DESCRIPTION_NO_PERMISSION);
            return;
        }

        if (!economyService.verifyBalance(player, EconomyOperation.UPDATE_LAND_DESCRIPTION)) {
            return;
        }

        landService.updateLandDescription(land, newDescription)
                .thenRun(() -> {
                    economyService.verifiedWithdraw(player, EconomyOperation.UPDATE_LAND_DESCRIPTION);
                    translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_DESCRIPTION_UPDATED, land.getName());
                })
                .exceptionally(throwable -> {
                    translationService.sendTranslatedMessage(getCommandSender(), Message.UNKNOWN_ERROR);
                    return null;
                });

    }

    @Override
    public List<String> onTabComplete(String[] args) {

        Player player = (Player) getCommandSender();

        if (args.length == 1) {
            return landService.getPlayerOwnedLands(player.getUniqueId()).stream()
                    .map(land -> String.valueOf(land.getId()))
                    .collect(Collectors.toUnmodifiableList());
        }
        return List.of();

    }

}
