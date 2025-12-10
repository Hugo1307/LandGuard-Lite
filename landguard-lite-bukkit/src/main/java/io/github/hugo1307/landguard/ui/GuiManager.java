package io.github.hugo1307.landguard.ui;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.data.domain.AccessGroup;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.interaction.InteractiveSessionManager;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.MemberService;
import io.github.hugo1307.landguard.services.ProtectionService;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationService;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.ui.guis.*;
import lombok.Getter;
import org.bukkit.entity.Player;

import java.util.*;

@Singleton
@Getter
public class GuiManager {

    private final Map<UUID, Deque<AbstractPluginGui>> playerStack;

    private final LandGuardLite plugin;
    private final LandService landService;
    private final MemberService memberService;
    private final AccessService accessService;
    private final ProtectionService protectionService;
    private final LanguageTranslationService translationService;
    private final EconomyService economyService;
    private final ConfirmationService confirmationService;
    private final InteractiveSessionManager sessionManager;

    @Inject
    public GuiManager(LandGuardLite plugin, LandService landService, MemberService memberService, AccessService accessService, ProtectionService protectionService, LanguageTranslationService translationService, EconomyService economyService, ConfirmationService confirmationService, InteractiveSessionManager sessionManager) {
        this.plugin = plugin;
        this.landService = landService;
        this.memberService = memberService;
        this.accessService = accessService;
        this.protectionService = protectionService;
        this.translationService = translationService;
        this.economyService = economyService;
        this.confirmationService = confirmationService;
        this.sessionManager = sessionManager;
        this.playerStack = new HashMap<>();
    }

    public void navigate(Player player, PluginGuiType guiType, Object... args) {
        AbstractPluginGui gui = createGui(guiType, player, args);
        if (!playerStack.containsKey(player.getUniqueId())) {
            playerStack.put(player.getUniqueId(), new LinkedList<>());
        }
        playerStack.get(player.getUniqueId()).push(gui);
        gui.open();
    }

    public void navigateBack(Player player) {
        if (!playerStack.containsKey(player.getUniqueId())) {
            return;
        }
        Deque<AbstractPluginGui> stack = playerStack.get(player.getUniqueId());
        if (stack.size() <= 1) {
            return;
        }
        stack.pop().close();
        stack.peek().open();
    }

    public void close(Player player) {
        player.closeInventory();
        if (!playerStack.containsKey(player.getUniqueId())) {
            return;
        }
        Deque<AbstractPluginGui> stack = playerStack.get(player.getUniqueId());
        if (!stack.isEmpty()) {
            stack.pop().close();
            stack.clear();
        }
    }

    private AbstractPluginGui createGui(PluginGuiType pluginGuiType, Player player, Object... args) {
        switch (pluginGuiType) {
            case PLAYER_LANDS_GUI:
                return new LandsGui(player, this);
            case SINGLE_LAND_GUI:
                return new LandGui(player, this, (Land) args[0]);
            case MEMBERS_GUI:
                return new MembersGui(player, this, (long) args[0]);
            case ACCESS_GROUPS_GUI:
                return new AccessGroupsGui(player, this, (Land) args[0]);
            case PERMISSIONS_GUI:
                return new PermissionsGui(player, this, (AccessGroup) args[0], (Land) args[1]);
            case FLAGS_GUI:
                return new FlagsGui(player, this, (Land) args[0]);
            default:
                throw new IllegalArgumentException("Unknown GUI type: " + pluginGuiType);
        }
    }

}
