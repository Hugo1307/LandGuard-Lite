package io.github.hugo1307.landguard.ui.items;

import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.item.builder.ItemBuilder;
import xyz.xenondevs.invui.item.impl.controlitem.PageItem;

public class NextPageItem extends PageItem {

    private final Player player;
    private final LanguageTranslationService translationService;

    public NextPageItem(Player player, LanguageTranslationService translationService) {
        super(true);
        this.player = player;
        this.translationService = translationService;
    }

    @Override
    public ItemProvider getItemProvider(PagedGui<?> gui) {
        ItemBuilder builder = new ItemBuilder(Material.GREEN_STAINED_GLASS_PANE);
        builder.setDisplayName(translationService.translate(player, Message.UI_NEXT_PAGE))
                .addLoreLines(gui.hasNextPage()
                        ? translationService.translate(player, Message.UI_AFTER_PAGE, String.valueOf(gui.getCurrentPage() + 2), String.valueOf(gui.getPageAmount()))
                        : translationService.translate(player, Message.UI_NEXT_PAGE_DISABLED));
        return builder;
    }
}
