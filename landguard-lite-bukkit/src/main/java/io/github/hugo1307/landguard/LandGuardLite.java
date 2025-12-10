package io.github.hugo1307.landguard;

import com.google.inject.Inject;
import com.google.inject.Injector;
import dev.hugog.minecraft.dev_command.DevCommand;
import dev.hugog.minecraft.dev_command.commands.executors.DevCommandExecutor;
import dev.hugog.minecraft.dev_command.commands.handler.CommandHandler;
import dev.hugog.minecraft.dev_command.dependencies.DependencyHandler;
import dev.hugog.minecraft.dev_command.integration.Integration;
import dev.hugog.minesphere.sdk.core.MineSphereSDK;
import dev.hugog.minesphere.sdk.core.exceptions.RequestErrorException;
import io.github.hugo1307.landguard.cloud.CloudTask;
import io.github.hugo1307.landguard.cloud.listeners.CloudListener;
import io.github.hugo1307.landguard.commands.LandGuardValidationConfiguration;
import io.github.hugo1307.landguard.config.ConfigHandler;
import io.github.hugo1307.landguard.databases.DatabaseConfiguration;
import io.github.hugo1307.landguard.injection.BasicBinderModule;
import io.github.hugo1307.landguard.interaction.InteractiveSessionManager;
import io.github.hugo1307.landguard.listeners.InteractiveChatListener;
import io.github.hugo1307.landguard.listeners.LandCreationListener;
import io.github.hugo1307.landguard.listeners.LandProtectionListener;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.*;
import io.github.hugo1307.landguard.services.confirmation.ConfirmationService;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.ui.GuiManager;
import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;
import org.flywaydb.core.Flyway;
import xyz.xenondevs.invui.InvUI;

public final class LandGuardLite extends JavaPlugin {

    @Inject
    private ConfigHandler configHandler;
    @Inject
    private LandDataService landDataService;

    @Inject
    private LandService landService;
    @Inject
    private LandCreationService landCreationService;
    @Inject
    private ProtectionService protectionService;
    @Inject
    private AccessService accessService;
    @Inject
    private MemberService memberService;
    @Inject
    private LanguageTranslationService languageTranslationService;
    @Inject
    private EconomyService economyService;
    @Inject
    private ConfirmationService confirmationService;

    @Inject
    private LandCreationListener landCreationListener;
    @Inject
    private LandProtectionListener landProtectionListener;
    @Inject
    private CloudListener cloudListener;
    @Inject
    private InteractiveChatListener interactiveChatListener;

    @Inject
    private GuiManager guiManager;

    @Inject
    private MineSphereSDK mineSphereSDK;
    @Inject
    private CloudTask cloudTask;

    @Inject
    private InteractiveSessionManager interactiveSessionManager;

    @Inject
    private DatabaseConfiguration databaseConfiguration;

    @Override
    public void onEnable() {
        configureGuice();

        configureCommands();

        registerCommandDependencies();

        registerListeners();

        performDatabaseMigrations();

        loadTranslations();

        loadLands();

        // Initialize InventoryAPI
        InvUI.getInstance().setPlugin(this);

        // Authenticate in MineSphere service
        try {
            mineSphereSDK.authenticate();
            getLogger().info("Successfully authenticated in MineSphere service.");
        } catch (RequestErrorException e) {
            getLogger().warning(String.format("Failed to authenticate in MineSphere service. Caused by: [%s] %s", e.getCode(), e.getMessage()));
        }

        // Schedule the cloud task to run every 10 seconds
        getServer().getScheduler().runTaskTimerAsynchronously(this, cloudTask, 0, 20L * 10);
    }

    @Override
    public void onDisable() {
        // Store lands data in cache in the database
        landDataService.storeAllLands();
    }

    private void configureGuice() {
        BasicBinderModule guiceBinderModule = new BasicBinderModule(this);
        Injector injector = guiceBinderModule.createInjector();
        injector.injectMembers(this);
    }

    private void configureCommands() {

        PluginCommand mainPluginCommand = getCommand("lg");
        Integration pluginDevCommandsIntegration = Integration.createFromPlugin(this);

        if (mainPluginCommand == null) {
            return;
        }

        DevCommandExecutor devCommandExecutor = new DevCommandExecutor("lg", pluginDevCommandsIntegration);
        mainPluginCommand.setExecutor(devCommandExecutor);
        mainPluginCommand.setTabCompleter(devCommandExecutor);

        DevCommand devCommand = DevCommand.getOrCreateInstance();
        CommandHandler commandHandler = devCommand.getCommandHandler();

        commandHandler.useAutoValidationConfiguration(new LandGuardValidationConfiguration(languageTranslationService));
        commandHandler.initCommandsAutoConfiguration(pluginDevCommandsIntegration);

    }

    private void registerCommandDependencies() {
        DevCommand devCommand = DevCommand.getOrCreateInstance();
        DependencyHandler dependencyHandler = devCommand.getDependencyHandler();
        Integration pluginDevCommandsIntegration = Integration.createFromPlugin(this);

        dependencyHandler.registerDependency(pluginDevCommandsIntegration, this);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, landService);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, landCreationService);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, protectionService);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, accessService);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, memberService);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, languageTranslationService);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, guiManager);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, configHandler);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, interactiveSessionManager);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, economyService);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, confirmationService);
        dependencyHandler.registerDependency(pluginDevCommandsIntegration, mineSphereSDK);
    }

    private void registerListeners() {
        this.getServer().getPluginManager().registerEvents(landCreationListener, this);
        this.getServer().getPluginManager().registerEvents(landProtectionListener, this);
        this.getServer().getPluginManager().registerEvents(cloudListener, this);
        this.getServer().getPluginManager().registerEvents(interactiveChatListener, this);
    }

    private void loadTranslations() {
        languageTranslationService.storeDefaultSources(this);
        languageTranslationService.registerTranslationSources(this);
    }

    /**
     * Load lands data from database to cache. Not a blocking operation.
     */
    private void loadLands() {
        landDataService.loadAllLands();
    }

    /**
     * Perform database migrations if necessary using Flyway
     */
    private void performDatabaseMigrations() {
        String databaseType = configHandler.getConfiguration().getDatabase().getDbms();
        ClassLoader loader = this.getClass().getClassLoader();

        Flyway flyway = Flyway.configure(loader)
                .dataSource(databaseConfiguration.getConfiguration(configHandler).getProperty("hibernate.connection.url"),
                        databaseConfiguration.getConfiguration(configHandler).getProperty("hibernate.connection.username"),
                        databaseConfiguration.getConfiguration(configHandler).getProperty("hibernate.connection.password"))
                .locations("classpath:db/migration/" + databaseType.toLowerCase())
                .baselineOnMigrate(true)
                .mixed(true)
                .load();
        flyway.migrate();
    }

}
