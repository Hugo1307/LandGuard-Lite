package io.github.hugo1307.landguard.ui.guis;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.domain.ProtectionFlag;
import io.github.hugo1307.landguard.data.types.Flag;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.services.ProtectionService;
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
import org.jetbrains.annotations.Nullable;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.gui.PagedGui;
import xyz.xenondevs.invui.gui.structure.Markers;
import xyz.xenondevs.invui.item.Item;
import xyz.xenondevs.invui.item.ItemProvider;
import xyz.xenondevs.invui.item.builder.ItemBuilder;
import xyz.xenondevs.invui.item.impl.AbstractItem;
import xyz.xenondevs.invui.item.impl.SimpleItem;

import java.util.*;
import java.util.stream.Collectors;

public class FlagsGui extends AbstractPluginGui {

    private final ProtectionService protectionService;
    private final EconomyService economyService;
    private final Land land;

    private final Set<ProtectionFlag> updatedFlags = new HashSet<>();

    public FlagsGui(Player player, GuiManager guiManager, Land land) {
        super(guiManager.getTranslationService().translate(player, Message.UI_FLAGS_TITLE), PluginPermissions.FLAGS_GUI,
                player, guiManager, guiManager.getTranslationService());
        this.protectionService = guiManager.getProtectionService();
        this.economyService = guiManager.getEconomyService();
        this.land = land;
    }

    @Override
    public Gui build() {
        List<Item> flagsItems = Arrays.stream(Flag.values())
                .map(flag -> {
                    ProtectionFlag currentProtectionFlag = land.getFlags().stream()
                            .filter(protectionFlag -> protectionFlag.getFlag() == flag)
                            .findFirst()
                            .orElse(null);
                    return (Item) new FlagItem(flag, currentProtectionFlag);
                })
                .collect(Collectors.toUnmodifiableList());

        setOnCloseCallback(() -> updatedFlags.forEach(updatedFlag -> protectionService.updateProtectionFlag(updatedFlag)
                .thenRun(() -> economyService.withdraw(player, EconomyOperation.TOGGLE_PROTECTION_FLAG))
                .exceptionally(throwable -> {
                    translationService.sendTranslatedMessage(player, Message.UNKNOWN_ERROR);
                    return null;
                })));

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
                .setContent(flagsItems)
                .build();
    }

    private class FlagItem extends AbstractItem {
        private final Flag flag;
        private final ProtectionFlag protectionFlag;

        public FlagItem(Flag flag, @Nullable ProtectionFlag protectionFlag) {
            this.flag = flag;
            this.protectionFlag = protectionFlag;
        }

        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(flag.getRepresentation())
                    .setDisplayName(ChatColor.GREEN + flag.name())
                    .setItemFlags(List.of(ItemFlag.HIDE_ATTRIBUTES, ItemFlag.HIDE_POTION_EFFECTS))
                    .addLoreLines(
                            translationService.translate(player, Message.UI_FLAGS_STATUS, getStatus()),
                            "",
                            translationService.translate(player, Message.UI_FLAGS_TOGGLE)
                    );
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!player.hasPermission(PluginPermissions.TOGGLE_FLAG)
                    || !player.hasPermission(PluginPermissions.getComposedPermission(PluginPermissions.FLAG_ACCESS, flag.name()))) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }
            if (economyService.verifiedWithdraw(player, EconomyOperation.TOGGLE_PROTECTION_FLAG)) {
                protectionService.setFlag(land, flag, protectionFlag == null || !protectionFlag.isEnabled());
                updatedFlags.add(protectionFlag);
                notifyWindows();
            }
        }

        private String getStatus() {
            if (protectionFlag == null) {
                return translationService.translate(player, Message.UI_FLAGS_UNKNOWN);
            } else {
                if (protectionFlag.isEnabled()) {
                    return translationService.translate(player, Message.UI_FLAGS_ENABLED);
                } else {
                    return translationService.translate(player, Message.UI_FLAGS_DISABLED);
                }
            }
        }

    }

}
