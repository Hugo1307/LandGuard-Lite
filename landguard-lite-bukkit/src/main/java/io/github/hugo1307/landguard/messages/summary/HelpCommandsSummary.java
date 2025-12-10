package io.github.hugo1307.landguard.messages.summary;

import dev.hugog.minecraft.dev_command.DevCommand;
import dev.hugog.minecraft.dev_command.commands.data.AbstractCommandData;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import dev.hugog.minecraft.dev_command.integration.Integration;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.utils.PageInstance;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class HelpCommandsSummary extends Summary {

    private static final String MAIN_COMMAND = "lg";

    private final LandGuardLite plugin;

    public HelpCommandsSummary(Player player, LanguageTranslationService translationService, LandGuardLite plugin) {
        super(player, translationService);
        this.plugin = plugin;
    }

    @Override
    public void sendSummary(String... arguments) {

        DevCommand devCommand = DevCommand.getOrCreateInstance();
        List<AbstractCommandData> allCommands = devCommand.getCommandHandler().getRegisteredCommands(Integration.createFromPlugin(plugin)).stream()
                .map(BukkitCommandData.class::cast)
                .filter(commandData -> player.hasPermission(commandData.getPermission()))
                .sorted(Comparator.comparing(AbstractCommandData::getAlias))
                .collect(Collectors.toUnmodifiableList());
        int currentPage = Integer.parseInt(arguments[0]);
        PageInstance<AbstractCommandData> pageInstance = PageInstance.create(allCommands, currentPage, 5);

        if (pageInstance.getEntities().isEmpty()) {
            translationService.sendTranslatedMessage(player, Message.UI_NEXT_PAGE_DISABLED);
            return;
        }

        super.sendHeader();
        super.sendEmptyLine();
        pageInstance.getEntities().forEach(commandData -> {
            String commandText = String.format("/%s %s %s", MAIN_COMMAND, commandData.getAlias(), getCommandArgumentsString((BukkitCommandData) commandData));
            TextComponent commandComponent = new TextComponent(String.format("  • /%s %s", MAIN_COMMAND, commandData.getAlias()));
            commandComponent.addExtra(getCommandArgumentsComponent((BukkitCommandData) commandData));
            commandComponent.setColor(net.md_5.bungee.api.ChatColor.GREEN);
            commandComponent.setClickEvent(new ClickEvent(ClickEvent.Action.SUGGEST_COMMAND, commandText));
            commandComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(translationService.translate(player, Message.CLICK_TO_SUGGEST_COMMAND))));
            super.sendMessage(commandComponent);
            super.sendMessage(ChatColor.GREEN + "      ╰ " + ChatColor.GRAY + translationService.translate(player, commandData.getDescription()));
            super.sendEmptyLine();
        });

        super.sendFooterWithPagination(pageInstance.getPage(), pageInstance.getMaxPage(),
                new ClickEvent(ClickEvent.Action.RUN_COMMAND, String.format("/lg help %s", pageInstance.getPreviousPage().getPage())),
                new ClickEvent(ClickEvent.Action.RUN_COMMAND, String.format("/lg help %s", pageInstance.getNextPage().getPage()))
        );

    }

    private BaseComponent getCommandArgumentsComponent(BukkitCommandData commandData) {

        BaseComponent commandArgumentsBuilder = new TextComponent();
        if (commandData.getArguments() == null) {
            return commandArgumentsBuilder;
        }

        Arrays.stream(commandData.getArguments()).forEach(commandArgument -> {
            TextComponent argumentComponent;
            if (commandArgument.optional()) {
                argumentComponent = new TextComponent(" [" + commandArgument.name() + "]");
            } else {
                argumentComponent = new TextComponent(" <" + commandArgument.name() + ">");
            }
            argumentComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(translationService.translate(player, commandArgument.description()))));
            commandArgumentsBuilder.addExtra(argumentComponent);
        });
        return commandArgumentsBuilder;

    }

    private String getCommandArgumentsString(BukkitCommandData commandData) {

        StringBuilder commandArgumentsBuilder = new StringBuilder();
        if (commandData.getArguments() == null) {
            return commandArgumentsBuilder.toString();
        }

        Arrays.stream(commandData.getArguments()).forEach(commandArgument -> {
            if (commandArgument.optional()) {
                commandArgumentsBuilder.append(String.format("[%s] ", commandArgument.name()));
            } else {
                commandArgumentsBuilder.append(String.format("<%s> ", commandArgument.name()));
            }
        });
        return commandArgumentsBuilder.toString();

    }

}
