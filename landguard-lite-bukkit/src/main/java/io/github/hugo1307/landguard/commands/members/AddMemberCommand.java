package io.github.hugo1307.landguard.commands.members;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.arguments.parsers.StringArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.MemberService;
import io.github.hugo1307.landguard.services.ProtectionService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.Bukkit;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Collectors;

@AutoValidation
@Command(alias = "member add", permission = PluginPermissions.ADD_MEMBER, description = CommandTranslationKeys.MEMBER_ADD_DESCRIPTION, isPlayerOnly = true)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.MEMBER_ADD_ARG_LAND_ID, position = 0, parser = IntegerArgumentParser.class),
        @Argument(name = "playerName", description = CommandTranslationKeys.MEMBER_ADD_ARG_PLAYER_NAME, position = 1, parser = StringArgumentParser.class)
})
@Dependencies(dependencies = {LanguageTranslationService.class, LandService.class, AccessService.class, MemberService.class, ProtectionService.class, LandGuardLite.class})
public class AddMemberCommand extends BukkitDevCommand {

    private final LandService landService;

    public AddMemberCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.landService = getDependency(LandService.class);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void execute() {
        Player player = (Player) getCommandSender();
        long landId = (int) super.getArgumentParser(0).parse().orElseThrow();
        String playerName = (String) super.getArgumentParser(1).parse().orElseThrow();

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        LandGuardLite plugin = getDependency(LandGuardLite.class);
        AccessService accessService = getDependency(AccessService.class);
        MemberService memberService = getDependency(MemberService.class);
        EconomyService economyService = getDependency(EconomyService.class);

        // Obtaining the player name is too slow, therefore we delegate it to a different thread
        CompletableFuture.supplyAsync(() -> plugin.getServer().getOfflinePlayer(playerName))
                .thenAccept(targetPlayer -> {

                    if (!landService.doesLandExist(landId)) {
                        translationService.sendTranslatedMessage(player, Message.LAND_NOT_FOUND, String.valueOf(landId));
                        return;
                    }

                    if (!accessService.hasPermission(player, landId, LandPermission.MANAGE_MEMBERS)) {
                        translationService.sendTranslatedMessage(player, Message.MEMBER_ADDITION_NO_PERMISSION);
                        return;
                    }

                    if (memberService.isMember(landId, targetPlayer.getUniqueId())) {
                        translationService.sendTranslatedMessage(player, Message.MEMBER_ADDITION_ALREADY_MEMBER, targetPlayer.getName());
                        return;
                    }

                    if (!economyService.verifyBalance(player, EconomyOperation.ADD_MEMBER)) {
                        return;
                    }

                    memberService.addMember(landId, targetPlayer.getUniqueId(), targetPlayer.getName())
                            .thenAccept(member -> {
                                if (targetPlayer.isOnline()) {
                                    translationService.sendTranslatedMessage(targetPlayer.getPlayer(), Message.MEMBER_ADDITION_ADDED_TO_LAND, landService.getLandById(landId).orElseThrow().getName());
                                }
                                economyService.verifiedWithdraw(player, EconomyOperation.ADD_MEMBER);
                                translationService.sendTranslatedMessage(player, Message.MEMBER_ADDITION_MEMBER_ADDED, targetPlayer.getName(), member.getAccessGroup().getName());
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
            return Bukkit.getServer().getOnlinePlayers().stream()
                    .map(Player::getName)
                    .collect(Collectors.toUnmodifiableList());
        }
        return List.of();

    }

}
