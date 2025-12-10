package io.github.hugo1307.landguard.listeners;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.interaction.InteractiveSessionManager;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.player.AsyncPlayerChatEvent;

/**
 * This class listens for chat events and handles them accordingly.
 * It is used for interactive chat sessions.
 */
@Singleton
public class InteractiveChatListener implements Listener {

  private final InteractiveSessionManager interactiveSessionManager;

  /**
   * Constructor for the InteractiveChatListener class.
   *
   * @param interactiveSessionManager The manager for interactive sessions.
   */
  @Inject
  public InteractiveChatListener(InteractiveSessionManager interactiveSessionManager) {
    this.interactiveSessionManager = interactiveSessionManager;
  }

  /**
   * This method handles the AsyncChatEvent.
   *
   * @param event The AsyncChatEvent to be handled.
   */
  @EventHandler(priority = EventPriority.HIGH)
  public void onPlayerChat(AsyncPlayerChatEvent event) {
    String text = event.getMessage();

    // If the player is interacting with the chat, we cancel the event and notify the session
    if (interactiveSessionManager.hasActiveSession(event.getPlayer())) {
      interactiveSessionManager.notifyPlayerInput(event.getPlayer(), text);
      event.setCancelled(true);
    }

  }

}