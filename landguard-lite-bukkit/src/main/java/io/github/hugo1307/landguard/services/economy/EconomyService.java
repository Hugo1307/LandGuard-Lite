package io.github.hugo1307.landguard.services.economy;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.ConfigHandler;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.DomainService;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

/**
 * Service responsible for handling economy operations.
 */
@Singleton
public class EconomyService implements DomainService {

    private final ConfigHandler configHandler;
    private final LanguageTranslationService translationService;
    private EconomyHolder economyHolder = null;

    @Inject
    public EconomyService(LandGuardLite plugin, ConfigHandler configHandler, LanguageTranslationService translationService) {
        this.configHandler = configHandler;
        this.translationService = translationService;
        try {
            this.economyHolder = new EconomyHolder(plugin);
        } catch (ClassNotFoundException e) {
            EconomyHolder.sendVaultStatusMessage(plugin.getLogger(), EconomyHolder.EconomyLoadingStatus.NO_DEPENDENCY);
        }
    }

    /**
     * Attempt to withdraw money from a player.
     *
     * <p>
     * This method will calculate the cost of the operation and verify if the player has enough balance. If the player
     * has enough balance, the money will be withdrawn, otherwise, a message will be sent to the player.
     *
     * @param commandSender the player to withdraw money from
     * @param operation     the economy operation to perform
     * @return true if the transaction was successful, false otherwise
     */
    public boolean verifiedWithdraw(CommandSender commandSender, EconomyOperation operation) {
        if (verifyBalance(commandSender, operation)) {
            return withdraw(commandSender, getCost(operation));
        }
        return false;
    }


    /**
     * Verify the player's balance.
     *
     * <p>
     * This method differs from {@link #hasBalance(CommandSender, double)} as it sends a message to the player if there is not
     * enough balance.
     *
     * @param commandSender the player to verify the balance
     * @param operation     the economy operation to perform
     * @return true if the player has enough balance, false otherwise
     */
    public boolean verifyBalance(CommandSender commandSender, EconomyOperation operation) {
        if (!(commandSender instanceof Player)) {
            return true; // If the command sender is not a player, then we don't need to verify the balance
        }

        Player player = (Player) commandSender;
        double amount = getCost(operation);
        if (!hasBalance(player, amount)) {
            translationService.sendTranslatedMessage(player, Message.NOT_ENOUGH_MONEY, String.valueOf(amount));
            return false;
        }
        return true;
    }

    /**
     * Withdraw money from a player.
     *
     * @param commandSender the player to withdraw money from
     * @param operation     the operation to withdraw
     * @return true if the transaction was successful, false otherwise
     */
    public boolean withdraw(CommandSender commandSender, EconomyOperation operation) {
        return withdraw(commandSender, getCost(operation));
    }

    /**
     * Withdraw money from a player.
     *
     * @param amount the amount to withdraw
     * @return true if the transaction was successful, false otherwise
     */
    public boolean withdraw(CommandSender commandSender, double amount) {
        if (economyHolder.getEconomy() == null || !(commandSender instanceof Player)) {
            return true;
        }
        Player player = (Player) commandSender;
        return economyHolder.getEconomy().withdrawPlayer(player, amount).transactionSuccess();
    }

    /**
     * Check if a player has a certain amount of money.
     *
     * @param commandSender the sender to check
     * @param amount        the amount to check
     * @return true if the player has the amount, false otherwise
     */
    public boolean hasBalance(CommandSender commandSender, double amount) {
        if (economyHolder.getEconomy() == null || !(commandSender instanceof Player)) {
            return true;
        }
        Player player = (Player) commandSender;
        return economyHolder.getEconomy().has(player, amount);
    }

    /**
     * Get the cost of an economy operation.
     *
     * @param operation the operation to get the cost
     * @return the cost of the operation
     */
    public double getCost(EconomyOperation operation) {
        if (!isOperationEnabled(operation)) {
            return 0;
        }
        return getEconomyOperationValue(operation);
    }

    /**
     * Check if an economy operation is enabled.
     *
     * @param operation the operation to check
     * @return true if the operation is enabled, false otherwise
     */
    public boolean isOperationEnabled(EconomyOperation operation) {
        return configHandler.getBukkitConfig().getBoolean(operation.getEnabledPath());
    }

    private double getEconomyOperationValue(EconomyOperation operation) {
        return configHandler.getBukkitConfig().getDouble(operation.getFullPath());
    }

}
