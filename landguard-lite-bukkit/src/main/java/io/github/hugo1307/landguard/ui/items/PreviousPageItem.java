package io.github.hugo1307.landguard.ui.items;

import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.item.builder.ItemBuilder;
import xyz.xenondevs.invui.item.impl.controlitem.PageItem;

public class PreviousPageItem extends PageItem {

    private final Player player;
    private final LanguageTranslationService translationService;

    public PreviousPageItem(Player player, LanguageTranslationService translationService) {
        super(false);
        this.player = player;
        this.translationService = translationService;
    }

    @Override
    public ItemProvider getItemProvider(PagedGui<?> gui) {
        ItemBuilder builder = new ItemBuilder(Material.RED_STAINED_GLASS_PANE);
        builder.setDisplayName(translationService.translate(player, Message.UI_PREVIOUS_PAGE))
                .addLoreLines(gui.hasPreviousPage()
                        ? translationService.translate(player, Message.UI_AFTER_PAGE, String.valueOf(gui.getCurrentPage()), String.valueOf(gui.getPageAmount()))
                        : translationService.translate(player, Message.UI_PREVIOUS_PAGE_DISABLED));
        return builder;
    }
}
