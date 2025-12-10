package io.github.hugo1307.landguard.ui.guis;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.ui.AbstractPluginGui;
import io.github.hugo1307.landguard.ui.GuiManager;
import io.github.hugo1307.landguard.ui.PluginGuiType;
import io.github.hugo1307.landguard.ui.items.NextPageItem;
import io.github.hugo1307.landguard.ui.items.PreviousPageItem;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import lombok.RequiredArgsConstructor;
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

import java.util.List;
import java.util.stream.Collectors;

public class LandsGui extends AbstractPluginGui {

    private final AccessService accessService;

    public LandsGui(Player player, GuiManager guiManager) {
        super(guiManager.getTranslationService().translate(player, Message.UI_LANDS_TITLE), PluginPermissions.LANDS_GUI,
                player, guiManager, guiManager.getTranslationService());
        this.accessService = guiManager.getAccessService();
    }

    @Override
    public Gui build() {
        List<Item> landItems = accessService.getAccessibleLands(player).stream()
                .map(land -> (Item) new LandItem(land))
                .collect(Collectors.toUnmodifiableList());

        return PagedGui.items()
                .setStructure(
                        "# # # # # # # # #",
                        "# x x x x x x x #",
                        "# x x x x x x x #",
                        "# x x x x x x x #",
                        "# # # < # > # # #"
                )
                .addIngredient('#', new SimpleItem(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setDisplayName("")))
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('<', new PreviousPageItem(player, getTranslationService()))
                .addIngredient('>', new NextPageItem(player, getTranslationService()))
                .setContent(landItems)
                .build();
    }

    @RequiredArgsConstructor
    private class LandItem extends AbstractItem {
        private final Land land;

        @Override
        public ItemProvider getItemProvider() {
            String role;

            if (land.getOwnerId().equals(player.getUniqueId())) {
                role = translationService.translate(player, Message.UI_LANDS_OWNER_ROLE);
            } else {
                role = land.getMembers().stream()
                        .filter(member -> member.getPlayerId().equals(player.getUniqueId()))
                        .findFirst()
                        .map(member -> member.getAccessGroup().getName())
                        .orElse("Unknown");
            }

            return new ItemBuilder(Material.EMERALD_BLOCK)
                    .setDisplayName(ChatColor.GREEN + land.getName())
                    .addLoreLines(
                            translationService.translate(player, Message.UI_LANDS_ROLE, role),
                            translationService.translate(player, Message.UI_LANDS_LOCATION, land.getCenter().toRepresentation())
                    );
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            guiManager.navigate(player, PluginGuiType.SINGLE_LAND_GUI, land);
        }
    }

}
