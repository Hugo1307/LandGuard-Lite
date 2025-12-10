package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.Command;
import dev.hugog.minecraft.dev_command.annotations.Dependencies;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.interaction.InteractiveSessionManager;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.LandCreationService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@Command(alias = "land create", permission = PluginPermissions.CREATE_LAND, description = CommandTranslationKeys.CREATE_LAND_DESCRIPTION, isPlayerOnly = true)
@Dependencies(dependencies = {LandCreationService.class, LanguageTranslationService.class})
@SuppressWarnings("unused")
public class CreateLandCommand extends BukkitDevCommand {

    public CreateLandCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        LandCreationService landCreationService = getDependency(LandCreationService.class);
        InteractiveSessionManager sessionManager = getDependency(InteractiveSessionManager.class);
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

        if (!economyService.verifyBalance(player, EconomyOperation.CREATE_LAND)) {
            return;
        }

        economyService.verifiedWithdraw(player, EconomyOperation.CREATE_LAND);
        landCreationService.startLandCreation(player);

    }

    @Override
    public List<String> onTabComplete(String[] args) {
        return List.of();
    }

}
