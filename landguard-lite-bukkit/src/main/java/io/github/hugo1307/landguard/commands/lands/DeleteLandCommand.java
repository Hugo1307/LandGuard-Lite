package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.summary.LandDeleteConfirmationSummary;
import io.github.hugo1307.landguard.messages.summary.Summary;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationOperationFactory;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Command(alias = "land delete", permission = PluginPermissions.DELETE_LAND, description = CommandTranslationKeys.DELETE_LAND_DESCRIPTION, isPlayerOnly = true)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.DELETE_LAND_ARG_LAND_ID, position = 0, parser = IntegerArgumentParser.class)
})
@Dependencies(dependencies = {LandService.class, AccessService.class, LanguageTranslationService.class})
@AutoValidation
@SuppressWarnings("unused")
public class DeleteLandCommand extends BukkitDevCommand {

    private final LandService landService;

    public DeleteLandCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.landService = getDependency(LandService.class);
    }

    @Override
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        EconomyService economyService = getDependency(EconomyService.class);
        ConfirmationService confirmationService = getDependency(ConfirmationService.class);
        AccessService accessService = getDependency(AccessService.class);

        Player player = (Player) getCommandSender();
        int landId = (int) super.getArgumentParser(0).parse().orElseThrow();

        if (!economyService.verifyBalance(player, EconomyOperation.DELETE_LAND)) {
            return;
        }

        Optional<Land> landOptional = landService.getLandById(landId);
        if (landOptional.isEmpty()) {
            translationService.sendTranslatedMessage(player, Message.LAND_NOT_FOUND, String.valueOf(landId));
            return;
        }

        Land land = landOptional.get();
        // If the player doesn't have permission to delete the land and is not an admin, prevent land deletion
        if (!accessService.hasPermission(player, land, LandPermission.DELETE) && !player.hasPermission(PluginPermissions.DELETE_ANY_LAND)) {
            translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
            return;
        }

        Summary summary = new LandDeleteConfirmationSummary(player, translationService);
        summary.sendSummary(land.getName());
        confirmationService.addOperation(player.getUniqueId(), ConfirmationOperationFactory.createLandDeleteConfirmation(land));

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
