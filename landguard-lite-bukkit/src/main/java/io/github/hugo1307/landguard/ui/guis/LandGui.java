package io.github.hugo1307.landguard.ui.guis;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.interaction.InteractiveSessionManager;
import io.github.hugo1307.landguard.interaction.sessions.LandDescriptionUpdateSession;
import io.github.hugo1307.landguard.interaction.sessions.LandRenameSession;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.summary.LandDeleteConfirmationSummary;
import io.github.hugo1307.landguard.messages.summary.Summary;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationOperationFactory;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationService;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.ui.AbstractPluginGui;
import io.github.hugo1307.landguard.ui.GuiManager;
import io.github.hugo1307.landguard.ui.PluginGuiType;
import io.github.hugo1307.landguard.ui.items.NavigateBackItem;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import lombok.RequiredArgsConstructor;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.event.inventory.ClickType;
import org.bukkit.event.inventory.InventoryClickEvent;
import org.jetbrains.annotations.NotNull;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.item.builder.ItemBuilder;
import xyz.xenondevs.invui.item.impl.AbstractItem;
import xyz.xenondevs.invui.item.impl.SimpleItem;

import java.util.List;

public class LandGui extends AbstractPluginGui {

    private final LandService landService;
    private final AccessService accessService;
    private final ConfirmationService confirmationService;
    private final EconomyService economyService;
    private final InteractiveSessionManager interactiveSessionManager;
    private final Land land;

    public LandGui(Player player, GuiManager guiManager, Land land) {
        super(guiManager.getTranslationService().translate(player, Message.UI_LAND_TITLE), PluginPermissions.LAND_GUI, player, guiManager, guiManager.getTranslationService());
        this.landService = guiManager.getLandService();
        this.accessService = guiManager.getAccessService();
        this.confirmationService = guiManager.getConfirmationService();
        this.economyService = guiManager.getEconomyService();
        this.interactiveSessionManager = guiManager.getSessionManager();
        this.land = land;
    }

    @Override
    public Gui build() {
        Gui gui = Gui.empty(9, 5);
        gui.fill(new SimpleItem(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setDisplayName("")), true);

        gui.setItem(4, 0, new SimpleItem(new ItemBuilder(Material.EMERALD_BLOCK)
                .setDisplayName(land.getName())
                .setLegacyLore(List.of(
                        translationService.translate(player, Message.UI_LAND_OWNER, land.getOwnerName()),
                        translationService.translate(player, Message.UI_LAND_LOCATION, land.getCenter().toRepresentation())
                ))
        ));

        gui.setItem(1, 2, new MembersItem());
        gui.setItem(3, 2, new PermissionsItem(land));
        gui.setItem(5, 2, new FlagsItem(land));
        gui.setItem(7, 2, new TeleportItem(land));
        gui.setItem(2, 3, new UpdateNameItem());
        gui.setItem(4, 3, new UpdateDescriptionItem());
        gui.setItem(6, 3, new DeleteLandItem());
        gui.setItem(8, 4, new NavigateBackItem(player, guiManager));

        return gui;
    }

    private class MembersItem extends AbstractItem {
        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.PLAYER_HEAD)
                    .setDisplayName(translationService.translate(player, Message.UI_LAND_MEMBERS_TITLE))
                    .addLoreLines(translationService.translate(player, Message.UI_LAND_MEMBERS_LORE));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!accessService.hasPermission(player, land, LandPermission.MANAGE_MEMBERS)) {
                translationService.sendTranslatedMessage(player, Message.FORBIDDEN_OPERATION);
                return;
            }
            guiManager.navigate(player, PluginGuiType.MEMBERS_GUI, land.getId());
        }
    }

    @RequiredArgsConstructor
    private class PermissionsItem extends AbstractItem {
        private final Land land;

        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.CHEST)
                    .setDisplayName(translationService.translate(player, Message.UI_LAND_PERMISSIONS_TITLE))
                    .addLoreLines(translationService.translate(player, Message.UI_LAND_PERMISSIONS_LORE));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!accessService.hasPermission(player, land, LandPermission.MANAGE_PERMISSIONS)) {
                translationService.sendTranslatedMessage(player, Message.FORBIDDEN_OPERATION);
                return;
            }
            guiManager.navigate(player, PluginGuiType.ACCESS_GROUPS_GUI, land);
        }

    }

    @RequiredArgsConstructor
    private class FlagsItem extends AbstractItem {
        private final Land land;

        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.LEVER)
                    .setDisplayName(translationService.translate(player, Message.UI_LAND_FLAGS_TITLE))
                    .addLoreLines(translationService.translate(player, Message.UI_LAND_FLAGS_LORE));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!accessService.hasPermission(player, land, LandPermission.MANAGE_FLAGS)) {
                translationService.sendTranslatedMessage(player, Message.FORBIDDEN_OPERATION);
                return;
            }
            guiManager.navigate(player, PluginGuiType.FLAGS_GUI, land);
        }
    }

    @RequiredArgsConstructor
    private class TeleportItem extends AbstractItem {
        private final Land land;

        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.ENDER_PEARL)
                    .setDisplayName(translationService.translate(player, Message.UI_LAND_TELEPORT_TITLE))
                    .addLoreLines(translationService.translate(player, Message.UI_LAND_TELEPORT_LORE));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!player.hasPermission(PluginPermissions.TELEPORT_TO_LAND)) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }
            if (!accessService.hasPermission(player, land, LandPermission.TELEPORT)) {
                translationService.sendTranslatedMessage(player, Message.FORBIDDEN_OPERATION);
                return;
            }
            landService.teleportPlayerToLand(player, land);
            guiManager.close(player);
        }
    }

    private class UpdateNameItem extends AbstractItem {
        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.NAME_TAG)
                    .setDisplayName(translationService.translate(player, Message.UI_LAND_NAME_UPDATE_TITLE))
                    .addLoreLines(translationService.translate(player, Message.UI_LAND_NAME_UPDATE_LORE));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!player.hasPermission(PluginPermissions.RENAME_LAND)) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }
            if (!accessService.hasPermission(player, land, LandPermission.RENAME)) {
                translationService.sendTranslatedMessage(player, Message.FORBIDDEN_OPERATION);
                return;
            }
            LandRenameSession landRenameSession = new LandRenameSession(player, interactiveSessionManager, translationService)
                    .withArguments(land, landService, economyService);
            landRenameSession.startSession();
            guiManager.close(player);
        }
    }

    private class UpdateDescriptionItem extends AbstractItem {
        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.BOOK)
                    .setDisplayName(translationService.translate(player, Message.UI_LAND_DESCRIPTION_UPDATE_TITLE))
                    .addLoreLines(translationService.translate(player, Message.UI_LAND_DESCRIPTION_UPDATE_LORE));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!player.hasPermission(PluginPermissions.UPDATE_LAND_DESCRIPTION)) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }
            if (!accessService.hasPermission(player, land, LandPermission.UPDATE_DESCRIPTION)) {
                translationService.sendTranslatedMessage(player, Message.FORBIDDEN_OPERATION);
                return;
            }
            LandDescriptionUpdateSession landDescriptionUpdateSession = new LandDescriptionUpdateSession(player, interactiveSessionManager, translationService)
                    .withArguments(land, landService, economyService);
            landDescriptionUpdateSession.startSession();
            guiManager.close(player);
        }
    }

    private class DeleteLandItem extends AbstractItem {
        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.TNT)
                    .setDisplayName(translationService.translate(player, Message.UI_LAND_DELETE_TITLE))
                    .addLoreLines(
                            translationService.translate(player, Message.UI_LAND_DELETE_LORE_1),
                            "",
                            translationService.translate(player, Message.UI_LAND_DELETE_LORE_2)
                    );
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!player.hasPermission(PluginPermissions.DELETE_LAND)) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }
            if (!accessService.hasPermission(player, land, LandPermission.DELETE)) {
                translationService.sendTranslatedMessage(player, Message.FORBIDDEN_OPERATION);
                return;
            }
            Summary summary = new LandDeleteConfirmationSummary(player, translationService);
            summary.sendSummary(land.getName());
            guiManager.close(player);
            confirmationService.addOperation(player.getUniqueId(), ConfirmationOperationFactory.createLandDeleteConfirmation(land));
        }
    }

}
