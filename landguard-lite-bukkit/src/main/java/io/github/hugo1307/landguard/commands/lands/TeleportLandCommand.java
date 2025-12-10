package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.Argument;
import dev.hugog.minecraft.dev_command.annotations.Arguments;
import dev.hugog.minecraft.dev_command.annotations.Command;
import dev.hugog.minecraft.dev_command.annotations.Dependencies;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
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
import java.util.stream.Collectors;

@Command(alias = "land tp", permission = PluginPermissions.TELEPORT_TO_LAND, description = CommandTranslationKeys.TELEPORT_LAND_DESCRIPTION)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.TELEPORT_LAND_ARG_LAND_ID, position = 0, parser = IntegerArgumentParser.class)
})
@Dependencies(dependencies = { LandService.class, EconomyService.class, LanguageTranslationService.class, AccessService.class })
@SuppressWarnings("unused")
public class TeleportLandCommand extends BukkitDevCommand {

    private final LandService landService;

    public TeleportLandCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.landService = getDependency(LandService.class);
    }

    @Override
    public void execute() {

        EconomyService economyService = getDependency(EconomyService.class);
        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        AccessService accessService = getDependency(AccessService.class);

        Player player = (Player) getCommandSender();
        int landId = (int) super.getArgumentParser(0).parse().orElseThrow();

        Optional<Land> landOptional = landService.getLandById(landId);
        if (landOptional.isEmpty()) {
            translationService.sendTranslatedMessage(player, Message.LAND_NOT_FOUND, String.valueOf(landId));
            return;
        }

        if (!accessService.hasPermission(player, landOptional.get(), LandPermission.TELEPORT)) {
            translationService.sendTranslatedMessage(player, Message.FORBIDDEN_OPERATION);
            return;
        }

        if (economyService.verifiedWithdraw(player, EconomyOperation.TELEPORT_TO_LAND)) {
            landService.teleportPlayerToLand(player, landOptional.get());
        }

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
