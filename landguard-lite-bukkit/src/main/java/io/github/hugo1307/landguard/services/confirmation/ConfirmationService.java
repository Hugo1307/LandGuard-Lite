package io.github.hugo1307.landguard.services.confirmation;

import com.google.inject.Inject;
import io.github.hugo1307.landguard.containers.ConfirmationContainer;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.DomainService;
import io.github.hugo1307.landguard.services.LandCreationService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.utils.LandCreationCheckResult;
import org.bukkit.entity.Player;

import java.util.UUID;

public class ConfirmationService implements DomainService {

    private final ConfirmationContainer confirmationContainer;
    private final LandService landService;
    private final LandCreationService landCreationService;
    private final EconomyService economyService;
    private final LanguageTranslationService translationService;

    @Inject
    public ConfirmationService(ConfirmationContainer confirmationContainer, LandService landService, LandCreationService landCreationService,
                               EconomyService economyService, LanguageTranslationService translationService) {
        this.confirmationContainer = confirmationContainer;
        this.landService = landService;
        this.landCreationService = landCreationService;
        this.economyService = economyService;
        this.translationService = translationService;
    }

    public void handleConfirmation(Player player) {
        ConfirmOperation operation = confirmationContainer.get(player.getUniqueId());
        if (operation == null) {
            translationService.sendTranslatedMessage(player, Message.NO_CONFIRMATION_PENDING);
            return;
        }

        switch (operation.type()) {
            case LAND_CREATE:
                LandCreationCheckResult status = landCreationService.canCreateLand(player);
                if (status == LandCreationCheckResult.SUCCESS) {
                    landCreationService.createLand(player);
                }
                translationService.sendTranslatedMessage(player, status.getMessage());
                break;
            case LAND_DELETE:
                Land landToDelete = operation.getData(0, Land.class);
                if (landToDelete == null) {
                    translationService.sendTranslatedMessage(player, Message.LAND_DELETION_CONFIRMATION_FAILED);
                    return;
                }
                if (economyService.verifyBalance(player, EconomyOperation.DELETE_LAND)) {
                    landService.removeLand(landToDelete.getId());
                    translationService.sendTranslatedMessage(player, Message.LAND_DELETION_DELETED, landToDelete.getName());
                }
                break;
        }
    }

    public void addOperation(UUID uuid, ConfirmOperation operation) {
        confirmationContainer.store(uuid, operation);
    }

}
