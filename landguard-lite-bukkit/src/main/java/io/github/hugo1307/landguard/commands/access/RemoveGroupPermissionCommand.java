package io.github.hugo1307.landguard.commands.access;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.arguments.parsers.StringArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.data.domain.AccessGroup;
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

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@AutoValidation
@Command(alias = "permission remove", permission = PluginPermissions.REMOVE_GROUP_PERMISSION, description = CommandTranslationKeys.REMOVE_GROUP_PERMISSION_DESCRIPTION)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.REMOVE_GROUP_PERMISSION_ARG_LAND_ID, position = 0, parser = IntegerArgumentParser.class),
        @Argument(name = "groupName", description = CommandTranslationKeys.REMOVE_GROUP_PERMISSION_ARG_GROUP_NAME, position = 1, parser = StringArgumentParser.class),
        @Argument(name = "permission", description = CommandTranslationKeys.REMOVE_GROUP_PERMISSION_ARG_PERMISSION, position = 2, parser = StringArgumentParser.class)
})
@Dependencies(dependencies = {AccessService.class})
@SuppressWarnings("unused")
public class RemoveGroupPermissionCommand extends BukkitDevCommand {

    private final LandService landService;

    public RemoveGroupPermissionCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.landService = getDependency(LandService.class);
    }

    @Override
    public void execute() {

        final AccessService accessService = getDependency(AccessService.class);
        final LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        final EconomyService economyService = getDependency(EconomyService.class);

        int landId = (int) super.getArgumentParser(0).parse().orElseThrow();
        String groupName = (String) super.getArgumentParser(1).parse().orElseThrow();
        String permissionName = (String) super.getArgumentParser(2).parse().orElseThrow();

        Optional<Land> landOptional = landService.getLandById(landId);
        if (landOptional.isEmpty()) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_NOT_FOUND, String.valueOf(landId));
            return;
        }

        if (getCommandSender() instanceof Player && !accessService.hasPermission((Player) getCommandSender(), landOptional.get(), LandPermission.MANAGE_PERMISSIONS)) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.FORBIDDEN_OPERATION);
            return;
        }

        Optional<LandPermission> permission = LandPermission.fromString(permissionName);
        if (permission.isEmpty()) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.GROUPS_FAILURE_INVALID_PERMISSION);
            return;
        }

        if (!getCommandSender().hasPermission(PluginPermissions.getComposedPermission(PluginPermissions.GROUP_PERMISSION_ACCESS, permission.get().name()))) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.NO_PERMISSION);
            return;
        }

        Optional<AccessGroup> optionalAccessGroup = accessService.getAccessGroupByName(landOptional.get(), groupName);
        if (optionalAccessGroup.isEmpty()) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.GROUPS_FAILURE_UNKNOWN_GROUP);
            return;
        }

        if (economyService.verifiedWithdraw(getCommandSender(), EconomyOperation.REMOVE_GROUP_PERMISSION)) {
            return;
        }

        AccessGroup accessGroup = optionalAccessGroup.get();
        boolean permissionRemoved = accessService.removePermissionFromGroup(accessGroup, permission.get());
        if (!permissionRemoved) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.GROUPS_REMOVE_FAILURE_DOES_NOT_EXIST,
                    groupName, permission.get().name(), landOptional.get().getName());
            return;
        }

        accessService.updateAccessGroup(accessGroup)
                .thenRun(() -> {
                    economyService.withdraw(getCommandSender(), EconomyOperation.REMOVE_GROUP_PERMISSION);
                    translationService.sendTranslatedMessage(getCommandSender(), Message.GROUPS_REMOVE_SUCCESS_REMOVED,
                            permission.get().name(), groupName, landOptional.get().getName());
                })
                .exceptionally(throwable -> {
                    translationService.sendTranslatedMessage(getCommandSender(), Message.UNKNOWN_ERROR);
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
            IntegerArgumentParser integerArgumentParser = (IntegerArgumentParser) super.getArgumentParser(0);
            if (integerArgumentParser.isValid()) {
                int landId = integerArgumentParser.parse().orElseThrow();
                return landService.getLandById(landId)
                        .map(land -> land.getAccessGroups().stream().map(AccessGroup::getName).collect(Collectors.toUnmodifiableList()))
                        .orElse(null);
            }
        } else if (args.length == 3) {
            return Arrays.stream(LandPermission.values()).map(LandPermission::name).collect(Collectors.toUnmodifiableList());
        }

        return List.of();

    }

}
