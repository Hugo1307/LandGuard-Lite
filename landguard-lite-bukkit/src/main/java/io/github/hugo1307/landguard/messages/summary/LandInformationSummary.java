package io.github.hugo1307.landguard.messages.summary;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.utils.CloudUtil;
import net.md_5.bungee.api.ChatColor;
import org.bukkit.entity.Player;

import java.text.DecimalFormat;

public class LandInformationSummary extends Summary {

    private static final DecimalFormat DECIMAL_FORMAT = new DecimalFormat("#.##");

    private final Land land;

    public LandInformationSummary(Player player, LanguageTranslationService translationService, Land land) {
        super(player, translationService);
        this.land = land;
    }

    @Override
    public void sendSummary(String... arguments) {
        super.sendHeader();
        super.sendEmptyLine();
        super.sendMessage(CloudUtil.getClickableLandName(player, land, translationService));
        super.sendEmptyLine();
        super.sendMessage(ChatColor.GRAY + "  " + land.getDescription());
        super.sendEmptyLine();
        super.sendMessage(ChatColor.GREEN + "    • " + ChatColor.GRAY + translationService.translate(player, Message.LAND_INFO_OWNER, land.getOwnerName()));
        super.sendMessage(ChatColor.GREEN + "    • " + ChatColor.GRAY + translationService.translate(player, Message.LAND_INFO_AREA, DECIMAL_FORMAT.format(land.getArea())));
        super.sendMessage(ChatColor.GREEN + "    • " + ChatColor.GRAY + translationService.translate(player, Message.LAND_INFO_VOLUME, DECIMAL_FORMAT.format(land.getVolume())));
        super.sendMessage(ChatColor.GREEN + "    • " + ChatColor.GRAY + translationService.translate(player, Message.LAND_INFO_WORLD, land.getCenter().getWorld()));
        super.sendMessage(ChatColor.GREEN + "    • " + ChatColor.GRAY + translationService.translate(player, Message.LAND_INFO_CENTER, land.getCenter().toRepresentation()));
        super.sendEmptyLine();
        super.sendMessage(ChatColor.GREEN + "    • " + ChatColor.GRAY + translationService.translate(player, Message.LAND_INFO_MEMBERS, String.valueOf(land.getMembers().size())));
        super.sendEmptyLine();
        land.getMembers().forEach(member -> super.sendMessage(ChatColor.GRAY + "      • " + member.getLastKnownName() + ChatColor.GREEN + " [" + member.getAccessGroup().getName() + "]"));
        super.sendEmptyLine();
        super.sendFooter();
    }

}
