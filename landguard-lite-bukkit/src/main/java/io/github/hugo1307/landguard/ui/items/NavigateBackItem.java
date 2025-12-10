package io.github.hugo1307.landguard.ui.items;

import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.ui.GuiManager;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.item.builder.ItemBuilder;
import xyz.xenondevs.invui.item.impl.AbstractItem;

import java.util.List;

public class NavigateBackItem extends AbstractItem {
    private final Player player;
    private final GuiManager guiManager;

    public NavigateBackItem(Player player, GuiManager guiManager) {
        this.player = player;
        this.guiManager = guiManager;
    }

    @Override
    public ItemProvider getItemProvider() {
        return new ItemBuilder(Material.REDSTONE_TORCH)
                .setDisplayName(guiManager.getTranslationService().translate(player, Message.UI_BACK))
                .setLegacyLore(List.of(guiManager.getTranslationService().translate(player, Message.UI_BACK_DESCRIPTION)));
    }

    @Override
    public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
        guiManager.navigateBack(player);
    }
}
