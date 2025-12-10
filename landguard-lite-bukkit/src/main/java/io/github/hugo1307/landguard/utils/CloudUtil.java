package io.github.hugo1307.landguard.utils;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.entity.Player;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CloudUtil {

    public static TextComponent getClickableLandName(Player player, Land land, LanguageTranslationService translationService) {
        String cloudUrl = "https://www.minesphere.app/details/%s";
        TextComponent cloudUrlComponent = new TextComponent("  " + ChatColor.GREEN + land.getName() + " " + ChatColor.GRAY + "[#" + land.getId() + "]");
        cloudUrlComponent.setClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, String.format(cloudUrl, land.getCloudId())));
        cloudUrlComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(translationService.translate(player, Message.LAND_INFO_CLOUD_HOVER))));
        return cloudUrlComponent;
    }

}
