package io.github.hugo1307.landguard.interaction;

import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.summary.Summary;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import lombok.Builder;
import net.md_5.bungee.api.chat.HoverEvent;
import net.md_5.bungee.api.chat.TextComponent;
import net.md_5.bungee.api.chat.hover.content.Text;
import org.bukkit.ChatColor;
import org.bukkit.entity.Player;

import java.util.function.Supplier;

@Builder(builderMethodName = "")
public class InteractiveSessionFormatter {

  private final Player player;
  private final LanguageTranslationService translationService;

  private String title;
  private String summary;
  private String cancelMessage;
  private String finalMessage;
  private Supplier<String> finalMessageSupplier;

  public static InteractiveSessionFormatterBuilder builder(Player player, LanguageTranslationService translationService) {
    return new InteractiveSessionFormatterBuilder().player(player).translationService(translationService);
  }

  public void sendDescriptionMessages() {
    String titleComponent = String.valueOf(ChatColor.GREEN) + ChatColor.BOLD + title;
    String summaryComponent = ChatColor.GRAY + " " + summary;
    String interactionExplanationComponent = ChatColor.GRAY + " " + translationService.translate(player, Message.INTERACTION_HELP);
    String cancelInteractionComponent = ChatColor.GRAY + " " + translationService.translate(player, Message.INTERACTION_CANCEL,
            ChatColor.RED + "!cancel");

    player.sendMessage("");
    player.sendMessage(Summary.FOOTER);
    player.sendMessage("");
    player.sendMessage(titleComponent);
    player.sendMessage("");
    player.sendMessage(summaryComponent);
    player.sendMessage("");
    player.sendMessage(interactionExplanationComponent);
    player.sendMessage(cancelInteractionComponent);
    player.sendMessage("");
  }

  public void sendFinishingMessage() {
    if (finalMessageSupplier != null) {
      finalMessage = finalMessageSupplier.get();
    }
    player.sendMessage(Summary.FOOTER);
    // Send the final message if it has been defined
    if (finalMessage != null) {
      String finalMessageComponent = ChatColor.GRAY + "[" + ChatColor.GREEN + "!" + ChatColor.GRAY + "] " + finalMessage;
      player.sendMessage(finalMessageComponent);
    }
  }

  public void sendCancelMessage() {
    String cancelMessageComponent = ChatColor.RED + "!! " + cancelMessage;
    player.sendMessage(cancelMessageComponent);
    player.sendMessage(Summary.FOOTER);
  }

  public void sendFormattedInput(String input) {
    String formattedInputComponent = ChatColor.YELLOW + "    >> " + input;
    player.sendMessage(formattedInputComponent);
    player.sendMessage("");
  }

  public void sendInvalidInputMessage(String input) {
    String invalidInputComponent = ChatColor.RED + "    >> " + input + " - " + translationService.translate(player, Message.INTERACTION_INVALID_INPUT);
    player.sendMessage(invalidInputComponent);
  }

  public String getFormattedStepMessage(String message) {
    return ChatColor.GREEN + "   • " + ChatColor.GRAY + message;
  }

  public TextComponent getFormattedStepMessage(String message, String hint) {
    TextComponent stepMessageComponent = new TextComponent(getFormattedStepMessage(message));
    TextComponent hintComponent = new TextComponent(ChatColor.BLUE + " [?]");

    hintComponent.setHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, new Text(hint)));
    stepMessageComponent.addExtra(hintComponent);

    return stepMessageComponent;
  }

}
