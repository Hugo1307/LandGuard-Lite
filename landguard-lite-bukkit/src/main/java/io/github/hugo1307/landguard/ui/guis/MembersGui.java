package io.github.hugo1307.landguard.ui.guis;

import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.domain.Member;
import io.github.hugo1307.landguard.interaction.sessions.MemberAddSession;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.services.MemberService;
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
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

public class MembersGui extends AbstractPluginGui {

    private final MemberService memberService;
    private final EconomyService economyService;
    private final Land land;

    private final Set<Member> updatedMembers = ConcurrentHashMap.newKeySet();
    private final List<EconomyOperation> economyOperations = new ArrayList<>();

    public MembersGui(Player player, GuiManager guiManager, long landId) {
        super(guiManager.getTranslationService().translate(player, Message.UI_MEMBERS_TITLE), PluginPermissions.MEMBERS_GUI,
                player, guiManager, guiManager.getTranslationService());
        this.memberService = guiManager.getMemberService();
        this.economyService = guiManager.getEconomyService();
        // We want to get the land when the GUI is created, to ensure we always get the latest version of the land
        this.land = guiManager.getLandService().getLandById(landId)
                .orElseThrow(() -> new IllegalArgumentException("Land not found"));
    }

    @Override
    public Gui build() {
        List<Item> memberItems = land.getMembers().stream()
                .map(member -> (Item) new MemberItem(member))
                .collect(Collectors.toUnmodifiableList());

        setOnCloseCallback(() -> {
            updatedMembers.forEach(memberService::updateMember);
            economyOperations.forEach(economyOperation -> economyService.withdraw(player, economyOperation));
            updatedMembers.clear();
            economyOperations.clear();
        });

        return PagedGui.items()
                .setStructure(
                        "# # # # o # # # #",
                        "# x x x x x x x #",
                        "# x x x x x x x #",
                        "# x x x x x x x #",
                        "# # # < - > # # #"
                )
                .addIngredient('#', new SimpleItem(new ItemBuilder(Material.GRAY_STAINED_GLASS_PANE).setDisplayName("")))
                .addIngredient('x', Markers.CONTENT_LIST_SLOT_HORIZONTAL)
                .addIngredient('<', new PreviousPageItem(player, getTranslationService()))
                .addIngredient('-', new NavigateBackItem(player, guiManager))
                .addIngredient('>', new NextPageItem(player, getTranslationService()))
                .addIngredient('o', new AddMemberItem())
                .setContent(memberItems)
                .build();
    }

    private class MemberItem extends AbstractItem {
        private final Member member;
        private boolean memberRemoved;

        public MemberItem(Member member) {
            this.member = member;
        }

        @Override
        public ItemProvider getItemProvider() {
            return !memberRemoved ? new ItemBuilder(Material.PLAYER_HEAD)
                    .setDisplayName(ChatColor.GREEN + member.getLastKnownName())
                    .addLoreLines(
                            translationService.translate(player, Message.UI_MEMBERS_ACCESS_GROUP, member.getAccessGroup().getName()),
                            "",
                            translationService.translate(player, Message.UI_MEMBERS_PROMOTE),
                            translationService.translate(player, Message.UI_MEMBERS_DEMOTE),
                            translationService.translate(player, Message.UI_MEMBERS_REMOVE))
                    :
                    new ItemBuilder(Material.PLAYER_HEAD)
                            .setDisplayName(ChatColor.GREEN + member.getLastKnownName())
                            .addLoreLines(
                                    translationService.translate(player, Message.UI_MEMBERS_REMOVED));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (clickType.isShiftClick()) {
                removeMember(player, land, member);
            } else if (clickType.isRightClick()) {
                promoteMember(player, land, member);
            } else if (clickType.isLeftClick()) {
                demoteMember(player, land, member);
            }
            notifyWindows();
        }

        private void removeMember(Player player, Land land, Member member) {
            if (!player.hasPermission(PluginPermissions.REMOVE_MEMBER)) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }

            if (economyService.verifyBalance(player, EconomyOperation.REMOVE_MEMBER)) {
                memberService.removeMember(land.getId(), member.getPlayerId())
                        .thenRun(() -> {
                            if (member.getPlayer().isOnline()) {
                                translationService.sendTranslatedMessage((Player) member.getPlayer(), Message.MEMBER_REMOVAL_REMOVED_FROM_LAND, land.getName());
                            }
                            economyService.verifiedWithdraw(player, EconomyOperation.REMOVE_MEMBER);
                            this.memberRemoved = true;
                            notifyWindows();
                        })
                        .exceptionally(throwable -> {
                            translationService.sendTranslatedMessage(player, Message.UNKNOWN_ERROR);
                            close();
                            return null;
                        });
            }
        }

        private void promoteMember(Player player, Land land, Member member) {
            if (!player.hasPermission(PluginPermissions.PROMOTE_MEMBER)) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }

            if (economyService.verifiedWithdraw(player, EconomyOperation.PROMOTE_MEMBER) &&
                    memberService.canBePromoted(land.getId(), member.getPlayerId())) {
                memberService.promoteMember(land.getId(), member.getPlayerId());
                updatedMembers.add(member);
                economyOperations.add(EconomyOperation.PROMOTE_MEMBER);

                if (member.getPlayer().isOnline()) {
                    translationService.sendTranslatedMessage((Player) member.getPlayer(), Message.MEMBER_PROMOTION_PROMOTED_IN_LAND, member.getAccessGroup().getName(), land.getName());
                }
            }
        }

        private void demoteMember(Player player, Land land, Member member) {
            if (!player.hasPermission(PluginPermissions.DEMOTE_MEMBER)) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }

            if (economyService.verifiedWithdraw(player, EconomyOperation.DEMOTE_MEMBER) &&
                    memberService.canBeDemoted(land.getId(), member.getPlayerId())) {
                memberService.demoteMember(land.getId(), member.getPlayerId());
                updatedMembers.add(member);
                economyOperations.add(EconomyOperation.DEMOTE_MEMBER);

                if (member.getPlayer().isOnline()) {
                    translationService.sendTranslatedMessage((Player) member.getPlayer(), Message.MEMBER_DEMOTION_DEMOTED_IN_LAND, member.getAccessGroup().getName(), land.getName());
                }
            }
        }

    }

    private class AddMemberItem extends AbstractItem {

        @Override
        public ItemProvider getItemProvider() {
            return new ItemBuilder(Material.CRAFTING_TABLE)
                    .setDisplayName(translationService.translate(player, Message.UI_MEMBERS_ADD))
                    .addLoreLines(translationService.translate(player, Message.UI_MEMBERS_ADD_LORE));
        }

        @Override
        public void handleClick(@NotNull ClickType clickType, @NotNull Player player, @NotNull InventoryClickEvent inventoryClickEvent) {
            if (!player.hasPermission(PluginPermissions.ADD_MEMBER)) {
                translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
                return;
            }

            MemberAddSession addMemberSession = new MemberAddSession(player, guiManager.getSessionManager(),
                    guiManager.getTranslationService(), guiManager.getPlugin(), land);
            close();
            addMemberSession.startSession();
        }

    }

}
