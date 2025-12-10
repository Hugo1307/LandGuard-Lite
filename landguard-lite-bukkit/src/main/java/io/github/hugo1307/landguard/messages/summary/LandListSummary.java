package io.github.hugo1307.landguard.messages.summary;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.utils.CloudUtil;
import io.github.hugo1307.landguard.utils.PageInstance;
import net.md_5.bungee.api.ChatColor;
import net.md_5.bungee.api.chat.ClickEvent;
import org.bukkit.entity.Player;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class LandListSummary extends Summary {

    private final Set<Land> lands;

    public LandListSummary(Player player, LanguageTranslationService translationService, Set<Land> lands) {
        super(player, translationService);
        this.lands = lands;
    }

    @Override
    public void sendSummary(String... arguments) {
        String command = arguments[0];
        int page = Integer.parseInt(arguments[1]);
        PageInstance<Land> pageInstance = getPageInstance(page);

        if (pageInstance.getEntities().isEmpty()) {
            translationService.sendTranslatedMessage(player, Message.UI_NEXT_PAGE_DISABLED);
            return;
        }

        super.sendHeader();
        super.sendEmptyLine();
        pageInstance.getEntities().forEach(land -> {
            super.sendMessage(CloudUtil.getClickableLandName(player, land, translationService));
            super.sendEmptyLine();
            super.sendMessage(ChatColor.GRAY + "  " + land.getDescription());
            super.sendEmptyLine();
            super.sendMessage(ChatColor.GREEN + "    • " + ChatColor.GRAY + translationService.translate(player, Message.LAND_INFO_OWNER, land.getOwnerName()));
            super.sendMessage(ChatColor.GREEN + "    • " + ChatColor.GRAY + translationService.translate(player, Message.LAND_INFO_WORLD, land.getCenter().getWorld()));
            super.sendEmptyLine();
            super.sendEmptyLine();
        });
        super.sendFooterWithPagination(pageInstance.getPage(), pageInstance.getMaxPage(),
                new ClickEvent(ClickEvent.Action.RUN_COMMAND, String.format("/lg %s %s", command, pageInstance.getPreviousPage().getPage())),
                new ClickEvent(ClickEvent.Action.RUN_COMMAND, String.format("/lg %s %s", command, pageInstance.getNextPage().getPage()))
        );
    }

    private PageInstance<Land> getPageInstance(int page) {
        List<Land> allLandsByName = lands.stream()
                .sorted((land1, land2) -> land1.getName().compareToIgnoreCase(land2.getName()))
                .collect(Collectors.toUnmodifiableList());
        return PageInstance.create(allLandsByName, page, 2);
    }

}
