package io.github.hugo1307.landguard.commands.protection;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.arguments.parsers.StringArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.domain.ProtectionFlag;
import io.github.hugo1307.landguard.data.types.Flag;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.ProtectionService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@AutoValidation
@Command(alias = "flag toggle", permission = PluginPermissions.TOGGLE_FLAG, description = CommandTranslationKeys.TOGGLE_FLAG_DESCRIPTION)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.TOGGLE_FLAG_ARG_LAND_ID, position = 0, parser = IntegerArgumentParser.class),
        @Argument(name = "flag", description = CommandTranslationKeys.TOGGLE_FLAG_ARG_FLAG, position = 1, parser = StringArgumentParser.class),
})
@Dependencies(dependencies = {LandService.class, ProtectionService.class, LanguageTranslationService.class, AccessService.class})
@SuppressWarnings("unused")
public class ToggleFlagCommand extends BukkitDevCommand {

    private final LandService landService;

    public ToggleFlagCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.landService = getDependency(LandService.class);
    }

    @Override
    public void execute() {

        ProtectionService protectionService = getDependency(ProtectionService.class);
        LanguageTranslationService languageTranslationService = getDependency(LanguageTranslationService.class);
        EconomyService economyService = getDependency(EconomyService.class);
        AccessService accessService = getDependency(AccessService.class);

        int landId = (int) getArgumentParser(0).parse().orElseThrow();
        String flagArgument = (String) getArgumentParser(1).parse().orElseThrow();

        Flag flag = Flag.fromString(flagArgument);

        if (flag == null) {
            languageTranslationService.sendTranslatedMessage(getCommandSender(), Message.FLAG_TOGGLE_INVALID_FLAG);
            return;
        }

        if (!getCommandSender().hasPermission(PluginPermissions.getComposedPermission(PluginPermissions.FLAG_ACCESS, flag.name()))) {
            languageTranslationService.sendTranslatedMessage(getCommandSender(), Message.NO_PERMISSION);
            return;
        }

        if (!economyService.verifyBalance(getCommandSender(), EconomyOperation.TOGGLE_PROTECTION_FLAG)) {
            return;
        }

        Optional<Land> optionalLand = landService.getLandById(landId);
        if (optionalLand.isEmpty()) {
            languageTranslationService.sendTranslatedMessage(getCommandSender(), Message.LAND_NOT_FOUND, String.valueOf(landId));
            return;
        }

        Land land = optionalLand.get();
        if (getCommandSender() instanceof Player && !accessService.hasPermission((Player) getCommandSender(), land.getId(), LandPermission.MANAGE_FLAGS)) {
            languageTranslationService.sendTranslatedMessage(getCommandSender(), Message.FORBIDDEN_OPERATION);
            return;
        }

        ProtectionFlag updatedProtectionFlag = protectionService.toggleFlag(land, flag);

        protectionService.updateProtectionFlag(updatedProtectionFlag)
                .thenRun(() -> {
                    economyService.verifiedWithdraw(getCommandSender(), EconomyOperation.TOGGLE_PROTECTION_FLAG);
                    languageTranslationService.sendTranslatedMessage(getCommandSender(), Message.FLAG_TOGGLE_FLAG_SET,
                            flag.name(), String.valueOf(updatedProtectionFlag), land.getName());
                })
                .exceptionally(throwable -> {
                    languageTranslationService.sendTranslatedMessage(getCommandSender(), Message.UNKNOWN_ERROR);
                    return null;
                });

    }

    @Override
    public List<String> onTabComplete(String[] args) {

        if (args.length == 1) {
            if (getCommandSender() instanceof Player) {
                Player player = (Player) getCommandSender();
                return landService.getPlayerOwnedLands(player.getUniqueId()).stream()
                        .map(land -> String.valueOf(land.getId()))
                        .collect(Collectors.toUnmodifiableList());
            }
        } else if (args.length == 2) {
            return Arrays.stream(Flag.values()).map(Flag::name).collect(Collectors.toUnmodifiableList());
        }
        return List.of();

    }

}
