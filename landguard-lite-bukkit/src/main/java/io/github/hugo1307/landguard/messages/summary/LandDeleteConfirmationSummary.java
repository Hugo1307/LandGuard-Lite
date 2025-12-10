package io.github.hugo1307.landguard.messages.summary;

import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class LandDeleteConfirmationSummary extends Summary {

    public LandDeleteConfirmationSummary(Player player, LanguageTranslationService translationService) {
        super(player, translationService);
    }

    @Override
    public void sendSummary(String... arguments) {
        sendHeader();
        sendEmptyLine();
        sendTranslatedMessage(Message.LAND_DELETION_SUMMARY_TITLE, ChatColor.GREEN);
        sendEmptyLine();
        sendTranslatedMessage(Message.LAND_DELETION_SUMMARY_DESCRIPTION, ChatColor.GRAY, arguments[0]);
        sendEmptyLine();
        sendTranslatedMessage(Message.SUMMARY_CONFIRMATION_HINT, ChatColor.GREEN, "/lg confirm");
        sendEmptyLine();
        sendFooter();
    }

}
