package io.github.hugo1307.landguard.ui.guis;

import io.github.hugo1307.landguard.data.domain.AccessGroup;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.ui.AbstractPluginGui;
import io.github.hugo1307.landguard.ui.GuiManager;
import io.github.hugo1307.landguard.ui.items.NavigateBackItem;
import io.github.hugo1307.landguard.ui.items.NextPageItem;
import io.github.hugo1307.landguard.ui.items.PreviousPageItem;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.ChatColor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.bukkit.inventory.ItemFlag;
import org.jetbrains.annotations.NotNull;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.gui.structure.Markers;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.item.builder.ItemBuilder;
import xyz.xenondevs.invui.item.impl.AbstractItem;
import xyz.xenondevs.invui.item.impl.SimpleItem;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

public class PermissionsGui extends AbstractPluginGui {

    private final AccessService accessService;
    private final EconomyService economyService;
    private final AccessGroup accessGroup;
    private final Land land;

    private final List<EconomyOperation> economyOperations = new ArrayList<>();

    public PermissionsGui(Player player, GuiManager guiManager, AccessGroup accessGroup, Land land) {
        super(guiManager.getTranslationService().translate(player, Message.UI_PERMISSIONS_TITLE, accessGroup.getName()), PluginPermissions.PERMISSIONS_GUI,
                player, guiManager, guiManager.getTranslationService());
        this.accessService = guiManager.getAccessService();
        this.economyService = guiManager.getEconomyService();
        this.accessGroup = accessGroup;
        this.land = land;
    }

    @Override
    public Gui build() {
        List<Item> permissionItems = Arrays.stream(LandPermission.values())
                .map(landPermission -> (Item) new PermissionItem(landPermission, accessGroup))
                .collect(Collectors.toUnmodifiableList());

        setOnCloseCallback(() -> accessService.updateAccessGroup(accessGroup)
                .thenRun(() -> {
                    economyOperations.forEach(economyOperation -> economyService.withdraw(player, economyOperation));
                    economyOperations.clear();
                })
                .exceptionally(throwable -> {
                    translationService.sendTranslatedMessage(player, Message.UNKNOWN_ERROR);
                    return null;
                }));

        return PagedGui.items()
                .setStructure(
                        "# # # # # # # # #",
                        "# x x x x x x x #",
                        "# x x x x x x x #",
                        "# # # < - > # # #"
                )
                .addIngredient('#', new SimpleItem(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setDisplayName("")))
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('<', new PreviousPageItem(player, getTranslationService()))
                .addIngredient('-', new NavigateBackItem(player, guiManager))
                .addIngredient('>', new NextPageItem(player, getTranslationService()))
                .setContent(permissionItems)
                .build();
    }

    private class PermissionItem extends AbstractItem {
        private final LandPermission landPermission;
        private final AccessGroup accessGroup;

        public PermissionItem(LandPermission landPermission, AccessGroup accessGroup) {
            this.landPermission = landPermission;
            this.accessGroup = accessGroup;
        }

        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(landPermission.getRepresentation())
                    .setDisplayName(ChatColor.GREEN + landPermission.name())
                    .setItemFlags(List.of(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_POTION_EFFECTS))
                    .addLoreLines(
                            translationService.translate(player, Message.UI_PERMISSIONS_STATUS, accessGroup.getPermissions().contains(landPermission) ?
                                    translationService.translate(player, Message.UI_PERMISSIONS_GRANTED) :
                                    translationService.translate(player, Message.UI_PERMISSIONS_DENIED)),
                            "",
                            translationService.translate(player, Message.UI_PERMISSIONS_TOGGLE));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!accessService.containsPermission(land, accessGroup.getName(), landPermission)) {
                addPermissionToGroup(player, accessGroup, landPermission);
            } else {
                removePermissionToGroup(player, accessGroup, landPermission);
            }
            notifyWindows();
        }

        private void addPermissionToGroup(Player player, AccessGroup accessGroup, LandPermission landPermission) {
            if (!player.hasPermission(PluginPermissions.ADD_GROUP_PERMISSION) ||
                    !player.hasPermission(PluginPermissions.getComposedPermission(PluginPermissions.GROUP_PERMISSION_ACCESS, landPermission.name()))) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }
            if (!economyService.verifyBalance(player, EconomyOperation.ADD_GROUP_PERMISSION)) {
                return;
            }
            economyOperations.add(EconomyOperation.ADD_GROUP_PERMISSION);
            accessService.addPermissionToGroup(accessGroup, landPermission);
        }

        private void removePermissionToGroup(Player player, AccessGroup accessGroup, LandPermission landPermission) {
            if (!player.hasPermission(PluginPermissions.REMOVE_GROUP_PERMISSION) ||
                    !player.hasPermission(PluginPermissions.getComposedPermission(PluginPermissions.GROUP_PERMISSION_ACCESS, landPermission.name()))) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }
            if (!economyService.verifyBalance(player, EconomyOperation.REMOVE_GROUP_PERMISSION)) {
                return;
            }
            economyOperations.add(EconomyOperation.REMOVE_GROUP_PERMISSION);
            accessService.removePermissionFromGroup(accessGroup, landPermission);
        }
    }

}
