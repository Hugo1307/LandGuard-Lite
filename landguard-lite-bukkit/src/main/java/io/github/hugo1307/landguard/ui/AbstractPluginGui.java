package io.github.hugo1307.landguard.ui;

import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import lombok.Getter;
import lombok.Setter;
import org.bukkit.entity.Player;
import xyz.xenondevs.invui.gui.Gui;
import xyz.xenondevs.invui.window.Window;

@Getter
public abstract class AbstractPluginGui {

    protected final String title;
    protected final String permission;
    protected final Player player;
    protected final GuiManager guiManager;
    protected final LanguageTranslationService translationService;

    @Setter
    protected Runnable onCloseCallback;
    protected Window window;

    protected AbstractPluginGui(String title, String permission, Player player, GuiManager guiManager, LanguageTranslationService translationService) {
        this.title = title;
        this.permission = permission;
        this.player = player;
        this.guiManager = guiManager;
        this.translationService = translationService;
    }

    /**
     * Opens the GUI for the player
     */
    public void open() {
        if (!player.hasPermission(permission)) {
            translationService.sendTranslatedMessage(player, Message.NO_PERMISSION);
            return;
        }

        window = Window.single()
                .setTitle(title)
                .setViewer(player)
                .setGui(this::build)
                .build();

        if (onCloseCallback != null) {
            window.addCloseHandler(onCloseCallback);
        }
        window.open();
    }

    public void close() {
        window.close();
    }

    /**
     * Builds the GUI
     *
     * @return the GUI
     */
    public abstract Gui build();

}
