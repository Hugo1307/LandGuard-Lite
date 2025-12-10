package io.github.hugo1307.landguard.commands.misc;

import dev.hugog.minecraft.dev_command.annotations.AutoValidation;
import dev.hugog.minecraft.dev_command.annotations.Command;
import dev.hugog.minecraft.dev_command.annotations.Dependencies;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.ui.GuiManager;
import io.github.hugo1307.landguard.ui.PluginGuiType;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.List;

@Command(alias = "", permission = PluginPermissions.USE_GUIS, description = CommandTranslationKeys.MENU_DESCRIPTION, isPlayerOnly = true)
@Dependencies(dependencies = {GuiManager.class})
@AutoValidation(arguments = false)
@SuppressWarnings("unused")
public class MenuCommand extends BukkitDevCommand {

    public MenuCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
    }

    @Override
    public void execute() {
        Player player = (Player) getCommandSender();
        GuiManager guiManager = getDependency(GuiManager.class);

        guiManager.navigate(player, PluginGuiType.PLAYER_LANDS_GUI);
    }

    @Override
    public List<String> onTabComplete(String[] args) {
        return List.of();
    }

}
