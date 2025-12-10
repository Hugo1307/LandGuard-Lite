package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.AutoValidation;
import dev.hugog.minecraft.dev_command.annotations.Command;
import dev.hugog.minecraft.dev_command.annotations.Dependencies;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.LandCreationService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@Command(alias = "land cancel", permission = PluginPermissions.CANCEL_LAND_CREATION, description = CommandTranslationKeys.CANCEL_LAND_CREATION_DESCRIPTION, isPlayerOnly = true)
@Dependencies(dependencies = {LandCreationService.class, LanguageTranslationService.class})
@AutoValidation
@SuppressWarnings("unused")
public class CancelLandCreationCommand extends BukkitDevCommand {

    public CancelLandCreationCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    public void execute() {

        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        LandCreationService landCreationService = getDependency(LandCreationService.class);

        Player player = (Player) getCommandSender();
        if (landCreationService.isCreatingLand(player)) {
            landCreationService.cancelLandCreation(player);
            translationService.sendTranslatedMessage(player, Message.LAND_CREATION_CANCELLED);
        } else {
            translationService.sendTranslatedMessage(player, Message.LAND_CREATION_NOT_STARTED);
        }

    }

    @Override
    public List<String> onTabComplete(String[] strings) {
        return List.of();
    }
}
