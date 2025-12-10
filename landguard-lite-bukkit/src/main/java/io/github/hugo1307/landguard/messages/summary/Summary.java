package io.github.hugo1307.landguard.messages.summary;

import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import net.md_5.bungee.api.chat.BaseComponent;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public abstract class Summary {

    public static final String HEADER = ChatColor.GRAY + "-=-=-=-=-=-=-=-=- [" + ChatColor.YELLOW + "LandGuard Lite" + ChatColor.GRAY + "] -=-=-=-=-=-=-=-=-";
    public static final String FOOTER = ChatColor.GRAY + "-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-=-";

    protected final Player player;
    protected final LanguageTranslationService translationService;

    protected Summary(Player player, LanguageTranslationService translationService) {
        this.player = player;
        this.translationService = translationService;
    }

    /**
     * Sends the summary message to the player
     */
    public abstract void sendSummary(String... arguments);

    protected void sendTranslatedMessage(Message message, ChatColor color, String... arguments) {
        player.sendMessage(color + translationService.translate(player, message, arguments));
    }

    protected void sendHeader() {
        player.sendMessage(HEADER);
    }

    protected void sendFooter() {
        player.sendMessage(FOOTER);
    }

    protected void sendFooterWithPagination(int currentPage, int totalPages, ClickEvent previousPageEvent, ClickEvent nextPageEvent) {
        String footerFill = ChatColor.GRAY + "-=-=-=-=-=-=-=-=-=-";
        TextComponent footer = new TextComponent();
        TextComponent previousPageButton = new TextComponent(ChatColor.YELLOW + "" + ChatColor.BOLD + " << ");
        TextComponent nextPageButton = new TextComponent(ChatColor.YELLOW + "" + ChatColor.BOLD + " >> ");
        TextComponent pageInfo = new TextComponent(ChatColor.GREEN + String.valueOf(currentPage + 1) + ChatColor.GRAY + " | " + ChatColor.GREEN + totalPages);

        // If the page is lower than the max page, we can go to the next page
        if (currentPage < totalPages - 1) {
            nextPageButton.setClickEvent(nextPageEvent);
            nextPageButton.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new Text(translationService.translate(player, Message.UI_NEXT_PAGE))));
        } else { // Otherwise, we disable the button and show a message that the next page is disabled
            nextPageButton.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new Text(translationService.translate(player, Message.UI_NEXT_PAGE_DISABLED))));
        }

        // If the page is higher than 0, we can go to the previous page
        if (currentPage > 0) {
            previousPageButton.setClickEvent(previousPageEvent);
            previousPageButton.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new Text(translationService.translate(player, Message.UI_PREVIOUS_PAGE))));
        } else { // Otherwise, we disable the button and show a message that the previous page is disabled
            previousPageButton.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT,
                    new Text(translationService.translate(player, Message.UI_PREVIOUS_PAGE_DISABLED))));
        }

        footer.addExtra(footerFill);
        footer.addExtra(previousPageButton);
        footer.addExtra(pageInfo);
        footer.addExtra(nextPageButton);
        footer.addExtra(footerFill);

        player.spigot().sendMessage(footer);
    }

    protected void sendEmptyLine() {
        player.sendMessage("");
    }

    protected void sendMessage(String message) {
        player.sendMessage(message);
    }

    protected void sendMessage(BaseComponent message) {
        player.spigot().sendMessage(message);
    }

}
