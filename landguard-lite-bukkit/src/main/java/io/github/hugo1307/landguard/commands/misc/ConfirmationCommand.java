package io.github.hugo1307.landguard.commands.misc;

import dev.hugog.minecraft.dev_command.annotations.AutoValidation;
import dev.hugog.minecraft.dev_command.annotations.Command;
import dev.hugog.minecraft.dev_command.annotations.Dependencies;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationService;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@AutoValidation
@Command(alias = "confirm", permission = PluginPermissions.CONFIRM_OPERATION, description = CommandTranslationKeys.CONFIRMATION_DESCRIPTION, isPlayerOnly = true)
@Dependencies(dependencies = {ConfirmationService.class})
@SuppressWarnings("unused")
public class ConfirmationCommand extends BukkitDevCommand {

    public ConfirmationCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    public void execute() {
        ConfirmationService confirmationService = getDependency(ConfirmationService.class);
        Player player = (Player) getCommandSender();
        confirmationService.handleConfirmation(player);
    }

    @Override
    public List<String> onTabComplete(String[] args) {
        return List.of();
    }

}
