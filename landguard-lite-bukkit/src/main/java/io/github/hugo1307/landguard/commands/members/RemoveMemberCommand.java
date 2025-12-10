package io.github.hugo1307.landguard.commands.members;

import dev.hugog.minecraft.dev_command.annotations.Argument;
import dev.hugog.minecraft.dev_command.annotations.Arguments;
import dev.hugog.minecraft.dev_command.annotations.Command;
import dev.hugog.minecraft.dev_command.annotations.Dependencies;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.arguments.parsers.StringArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.data.domain.Member;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.MemberService;
import io.github.hugo1307.landguard.services.ProtectionService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@Command(alias = "member remove", permission = PluginPermissions.REMOVE_MEMBER, description = CommandTranslationKeys.MEMBER_REMOVE_DESCRIPTION, isPlayerOnly = true)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.MEMBER_REMOVE_ARG_LAND_ID, position = 0, parser = IntegerArgumentParser.class),
        @Argument(name = "playerName", description = CommandTranslationKeys.MEMBER_REMOVE_ARG_PLAYER_NAME, position = 1, parser = StringArgumentParser.class)
})
@Dependencies(dependencies = {LanguageTranslationService.class, LandService.class, AccessService.class, MemberService.class, ProtectionService.class, LandGuardLite.class})
@SuppressWarnings({"unused", "deprecation"})
public class RemoveMemberCommand extends BukkitDevCommand {

    private final LandService landService;

    public RemoveMemberCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.landService = getDependency(LandService.class);
    }

    @Override
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        AccessService accessService = getDependency(AccessService.class);
        MemberService memberService = getDependency(MemberService.class);
        LandGuardLite plugin = getDependency(LandGuardLite.class);
        EconomyService economyService = getDependency(EconomyService.class);

        if (!canSenderExecuteCommand()) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.PLAYER_ONLY_COMMAND);
            return;
        }

        Player player = (Player) getCommandSender();

        if (!hasPermissionToExecuteCommand()) {
            translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
            return;
        }

        if (!hasValidArgs()) {
            translationService.sendTranslatedMessage(player, Message.INVALID_ARGUMENTS);
            return;
        }

        long landId = Long.parseLong(getArgs()[0]);
        String playerName = getArgs()[1];

        // Obtaining the player name is too slow, therefore we delegate it to a different thread
        CompletableFuture.supplyAsync(() -> plugin.getServer().getOfflinePlayer(playerName))
                .thenAccept(targetPlayer -> {
                    if (!landService.doesLandExist(landId)) {
                        translationService.sendTranslatedMessage(player, Message.LAND_NOT_FOUND, String.valueOf(landId));
                        return;
                    }

                    if (!accessService.hasPermission(player, landId, LandPermission.MANAGE_MEMBERS)) {
                        translationService.sendTranslatedMessage(player, Message.MEMBER_REMOVAL_NO_PERMISSION);
                        return;
                    }

                    if (!memberService.isMember(landId, targetPlayer.getUniqueId())) {
                        translationService.sendTranslatedMessage(player, Message.MEMBER_REMOVAL_NOT_MEMBER, targetPlayer.getName());
                        return;
                    }

                    if (!economyService.verifyBalance(player, EconomyOperation.REMOVE_MEMBER)) {
                        return;
                    }

                    memberService.removeMember(landId, targetPlayer.getUniqueId())
                            .thenRun(() -> {
                                if (targetPlayer.isOnline()) {
                                    translationService.sendTranslatedMessage(targetPlayer.getPlayer(), Message.MEMBER_REMOVAL_REMOVED_FROM_LAND, landService.getLandById(landId).orElseThrow().getName());
                                }
                                economyService.verifiedWithdraw(player, EconomyOperation.REMOVE_MEMBER);
                                translationService.sendTranslatedMessage(player, Message.MEMBER_REMOVAL_MEMBER_REMOVED, targetPlayer.getName());
                            })
                            .exceptionally(throwable -> {
                                translationService.sendTranslatedMessage(player, Message.UNKNOWN_ERROR);
                                return null;
                            });

                });

    }

    @Override
    public List<String> onTabComplete(String[] args) {

        if (args.length == 1) {
            return landService.getPlayerOwnedLands(((Player) getCommandSender()).getUniqueId()).stream()
                    .map(land -> String.valueOf(land.getId()))
                    .collect(Collectors.toUnmodifiableList());
        } else if (args.length == 2) {
            IntegerArgumentParser integerArgumentParser = (IntegerArgumentParser) getArgumentParser(0);
            if (integerArgumentParser.isValid()) {
                int landId = integerArgumentParser.parse().orElseThrow();
                return landService.getLandById(landId)
                        .map(land -> land.getMembers().stream()
                                .map(Member::getLastKnownName)
                                .collect(Collectors.toUnmodifiableList()))
                        .orElse(null);
            }
        }
        return List.of();

    }

}
