package io.github.hugo1307.landguard.messages.summary;

import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

public class LandCreationConfirmationSummary extends Summary {

    public LandCreationConfirmationSummary(Player player, LanguageTranslationService translationService) {
        super(player, translationService);
    }

    @Override
    public void sendSummary(String... arguments) {
        sendHeader();
        sendEmptyLine();
        sendTranslatedMessage(Message.LAND_CREATION_TITLE, ChatColor.GREEN);
        sendEmptyLine();
        sendTranslatedMessage(Message.LAND_CREATION_DESCRIPTION, ChatColor.GRAY, arguments[0]);
        sendEmptyLine();
        sendTranslatedMessage(Message.SUMMARY_CONFIRMATION_HINT, ChatColor.GREEN, "/lg confirm");
        sendEmptyLine();
        sendFooter();
    }

}
