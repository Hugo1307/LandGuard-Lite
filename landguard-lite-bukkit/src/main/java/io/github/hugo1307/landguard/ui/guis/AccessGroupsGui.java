package io.github.hugo1307.landguard.ui.guis;

import io.github.hugo1307.landguard.data.domain.AccessGroup;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.ui.AbstractPluginGui;
import io.github.hugo1307.landguard.ui.GuiManager;
import io.github.hugo1307.landguard.ui.PluginGuiType;
import io.github.hugo1307.landguard.ui.items.NavigateBackItem;
import io.github.hugo1307.landguard.ui.items.NextPageItem;
import io.github.hugo1307.landguard.ui.items.PreviousPageItem;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.gui.structure.Markers;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.item.builder.ItemBuilder;
import xyz.xenondevs.invui.item.impl.AbstractItem;
import xyz.xenondevs.invui.item.impl.SimpleItem;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

public class AccessGroupsGui extends AbstractPluginGui {

    private final Land land;

    public AccessGroupsGui(Player player, GuiManager guiManager, Land land) {
        super(guiManager.getTranslationService().translate(player, Message.UI_ACCESS_GROUPS_TITLE), PluginPermissions.ACCESS_GROUPS_GUI,
                player, guiManager, guiManager.getTranslationService());
        this.land = land;
    }

    @Override
    public Gui build() {
        List<Item> accessGroupItems = land.getAccessGroups().stream()
                .sorted(Comparator.comparing(AccessGroup::getAccessLevel))
                .map(accessGroup -> (Item) new AccessGroupItem(accessGroup))
                .collect(Collectors.toUnmodifiableList());

        return PagedGui.items()
                .setStructure(
                        "# # # # # # # # #",
                        "# x x x x x x x #",
                        "# # # < # > # # -"
                )
                .addIngredient('#', new SimpleItem(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setDisplayName("")))
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('<', new PreviousPageItem(player, getTranslationService()))
                .addIngredient('>', new NextPageItem(player, getTranslationService()))
                .addIngredient('-', new NavigateBackItem(player, guiManager))
                .setContent(accessGroupItems)
                .build();
    }

    private class AccessGroupItem extends AbstractItem {
        private final AccessGroup accessGroup;

        public AccessGroupItem(AccessGroup accessGroup) {
            this.accessGroup = accessGroup;
        }

        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.PLAYER_HEAD)
                    .setDisplayName(ChatColor.GREEN + accessGroup.getName())
                    .addLoreLines(translationService.translate(player, Message.UI_ACCESS_GROUPS_CLICK));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            guiManager.navigate(player, PluginGuiType.PERMISSIONS_GUI, accessGroup, land);
        }
    }

}
