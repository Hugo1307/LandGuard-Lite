package io.github.hugo1307.landguard.listeners;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.data.domain.Position;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.summary.LandCreationConfirmationSummary;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.LandCreationService;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationOperationFactory;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationService;
import io.github.hugo1307.landguard.utils.LandCreationCheckResult;
import org.bukkit.block.Block;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.Action;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.inventory.EquipmentSlot;
import org.bukkit.persistence.PersistentDataType;

public class LandCreationListener implements Listener {

    private final ConfirmationService confirmationService;
    private final LandCreationService landCreationService;
    private final LanguageTranslationService translationService;

    @Inject
    public LandCreationListener(ConfirmationService confirmationService, LandCreationService landCreationService, LanguageTranslationService translationService) {
        this.confirmationService = confirmationService;
        this.landCreationService = landCreationService;
        this.translationService = translationService;
    }

    @EventHandler
    public void onBlockInteract(PlayerInteractEvent event) {

        if (event.getHand() == EquipmentSlot.OFF_HAND) {
            return;
        }

        Player player = event.getPlayer();
        Block interactedBlock = event.getClickedBlock();

        // If the block is null, we are not interacting with a block
        if (interactedBlock == null) {
            return;
        }

        // If the player haven't right-clicked the block, we are not adding corners to a land
        if (event.getAction() != Action.RIGHT_CLICK_BLOCK) {
            return;
        }

        // If the item used to interact is not the land creation tool, we are not adding corners to a land
        if (event.getItem() == null || event.getItem().getItemMeta() == null ||
                !event.getItem().getItemMeta().getPersistentDataContainer().has(landCreationService.getLandCreationToolKey(), PersistentDataType.BYTE)) {
            return;
        }

        LandCreationCheckResult result = landCreationService.canCreateLand(player);
        // If there are no missing positions, then the land is already set, we don't need to add more positions
        if (result != LandCreationCheckResult.MISSING_POSITIONS) {
            return;
        }

        landCreationService.addPositionToLand(player, new Position(interactedBlock.getWorld().getName(), interactedBlock.getX(), interactedBlock.getY(), interactedBlock.getZ()));
        translationService.sendTranslatedMessage(player, Message.LAND_CREATION_POSITION_ADDED);

        // Re-evaluate the result after adding the position
        result = landCreationService.canCreateLand(player);
        if (result == LandCreationCheckResult.SUCCESS) {
            LandCreationConfirmationSummary summary = new LandCreationConfirmationSummary(player, translationService);
            summary.sendSummary(landCreationService.getLandInCreation(player).getName());
            confirmationService.addOperation(player.getUniqueId(), ConfirmationOperationFactory.createLandCreateConfirmation());
            landCreationService.previewCreation(player);
        } else if (result != LandCreationCheckResult.MISSING_POSITIONS) {
            landCreationService.handleFailedLandSetUp(player, result);
        }
    }

}
