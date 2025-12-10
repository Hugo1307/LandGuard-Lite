package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.arguments.parsers.StringArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.summary.LandListSummary;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.OfflinePlayer;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

@AutoValidation(arguments = false)
@Command(alias = "land list", permission = PluginPermissions.GET_ACCESSIBLE_LANDS, description = CommandTranslationKeys.LANDS_INFO_DESCRIPTION, isPlayerOnly = true)
@Dependencies(dependencies = {LanguageTranslationService.class, LandService.class, LandGuardLite.class})
@Arguments(value = {
        @Argument(name = "playerName", description = CommandTranslationKeys.LANDS_INFO_ARG_PLAYER_NAME, position = 0, parser = StringArgumentParser.class, optional = true),
        @Argument(name = "page", description = CommandTranslationKeys.LANDS_INFO_ARG_PAGE, position = 1, parser = IntegerArgumentParser.class, optional = true)
})
@SuppressWarnings("unused")
public class GetLandListCommand extends BukkitDevCommand {

    public GetLandListCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    @SuppressWarnings("deprecation")
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        LandService landService = getDependency(LandService.class);
        LandGuardLite plugin = getDependency(LandGuardLite.class);
        Player player = (Player) getCommandSender();
        Integer page = getOptionalArgumentParser(1)
                .map(argumentParser -> argumentParser.parse()
                        .map(Integer.class::cast)
                        .orElse(0))
                .orElse(0);

        if (getOptionalArgumentParser(0).isPresent() && player.hasPermission(PluginPermissions.GET_PLAYER_LANDS)) {
            StringArgumentParser targetPlayerNameParser = (StringArgumentParser) super.getArgumentParser(0);
            String playerName = targetPlayerNameParser.parse().orElseThrow();
            CompletableFuture.supplyAsync(() -> plugin.getServer().getOfflinePlayer(playerName))
                    .thenAccept(targetPlayer -> getLandsForPlayer(targetPlayer, player, page, landService, translationService));
        } else {
            getLandsForPlayer(player, player, page, landService, translationService);
        }

    }

    private void getLandsForPlayer(OfflinePlayer targetPlayer, Player player, Integer page, LandService landService, LanguageTranslationService translationService) {
        Set<Land> lands = landService.getPlayerOwnedLands(targetPlayer.getUniqueId());
        if (lands.isEmpty()) {
            translationService.sendTranslatedMessage(player, Message.NO_LANDS_FOUND);
            return;
        }

        LandListSummary summary = new LandListSummary(player, translationService, lands);
        String command = this.getCommandData().getAlias() + " " + targetPlayer.getName();
        summary.sendSummary(command, String.valueOf(page));
    }

    @Override
    public List<String> onTabComplete(String[] args) {
        return List.of();
    }

}
