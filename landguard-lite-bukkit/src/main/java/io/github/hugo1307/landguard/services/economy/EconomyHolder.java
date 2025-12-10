package io.github.hugo1307.landguard.services.economy;

import lombok.Getter;
import net.milkbowl.vault.economy.Economy;
import org.bukkit.plugin.Plugin;
import org.bukkit.plugin.RegisteredServiceProvider;

import java.util.logging.Logger;

@Getter
public class EconomyHolder {

    private Economy economy;

    public EconomyHolder(Plugin plugin) throws ClassNotFoundException {
        EconomyLoadingStatus loadingStatus = setupEconomy(plugin);
        sendVaultStatusMessage(plugin.getLogger(), loadingStatus);
    }

    /**
     * Set up the economy system using Vault.
     *
     * @return the economy provider
     */
    private EconomyLoadingStatus setupEconomy(Plugin plugin) {
        if (plugin.getServer().getPluginManager().getPlugin("Vault") == null) {
            return EconomyLoadingStatus.NO_VAULT;
        }
        RegisteredServiceProvider<Economy> rsp = plugin.getServer().getServicesManager().getRegistration(Economy.class);
        if (rsp == null) {
            return EconomyLoadingStatus.NO_PROVIDER;
        }

        this.economy = rsp.getProvider();
        return EconomyLoadingStatus.SUCCESS;
    }

    /**
     * Send a message to the console when Vault is not found.
     *
     * @param logger the logger to send the message to
     */
    public static void sendVaultStatusMessage(Logger logger, EconomyLoadingStatus status) {
        switch (status) {
            case SUCCESS:
                logger.info("Vault economy system successfully loaded!");
                break;
            case NO_DEPENDENCY:
                logger.warning("Vault dependency not found. Economy features are disabled!");
                logger.warning("Please make sure you have Vault installed in your server.");
                break;
            case NO_VAULT:
                logger.warning("Vault not found. Economy features are disabled!");
                logger.warning("Please make sure you have Vault installed in your server.");
                break;
            case NO_PROVIDER:
                logger.warning("Vault provider not found. Economy features are disabled!");
                logger.warning("Please make sure you have a Vault-compatible economy plugin installed in your server.");
                break;
        }
        if (status != EconomyLoadingStatus.SUCCESS) {
            logger.warning("In practice, this means you won't be able to charge players. Everything will be free!!");
        }
    }

    public enum EconomyLoadingStatus {
        SUCCESS,
        NO_DEPENDENCY,
        NO_VAULT,
        NO_PROVIDER,
    }

}
