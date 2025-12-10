package io.github.hugo1307.landguard.services;

import com.google.inject.Inject;
import com.google.inject.Singleton;
import io.github.hugo1307.landguard.LandGuardLite;
import io.github.hugo1307.landguard.config.ConfigHandler;
import io.github.hugo1307.landguard.containers.LandCreationContainer;
import io.github.hugo1307.landguard.data.domain.AccessGroup;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.domain.Position;
import io.github.hugo1307.landguard.data.domain.ProtectionFlag;
import io.github.hugo1307.landguard.data.types.Flag;
import io.github.hugo1307.landguard.events.LandCreatedEvent;
import io.github.hugo1307.landguard.interaction.InteractiveSessionManager;
import io.github.hugo1307.landguard.interaction.sessions.LandCreationSession;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.utils.LandCreationCheckResult;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.ItemMeta;
import org.bukkit.persistence.PersistentDataType;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Singleton
public class LandCreationService implements DomainService {

    private final LandGuardLite plugin;
    private final LandService landService;
    private final LanguageTranslationService translationService;
    private final LandCreationContainer landCreationContainer;
    private final ConfigHandler configHandler;
    private final InteractiveSessionManager sessionManager;

    @Inject
    public LandCreationService(LandGuardLite plugin, LandService landService, LanguageTranslationService translationService, LandCreationContainer landCreationContainer,
                               ConfigHandler configHandler, InteractiveSessionManager sessionManager) {
        this.plugin = plugin;
        this.landService = landService;
        this.translationService = translationService;
        this.landCreationContainer = landCreationContainer;
        this.configHandler = configHandler;
        this.sessionManager = sessionManager;
    }

    /**
     * Starts the land creation process for the player
     *
     * @param player the player that is creating the land
     */
    public void startLandCreation(Player player) {
        Land land = new Land();
        LandCreationSession session = new LandCreationSession(player, sessionManager, translationService)
                .withArguments(land, this, configHandler);
        session.startSession();
    }

    /**
     * Starts process to define the boundaries of the land that the player is creating.
     *
     * <p>
     * This method should be called after the player has defined basic information for the land such as name and
     * description. This method will enable the player to define his properties boundaries.
     *
     * @param player the player that is creating the land
     * @param land   the land that the player is creating
     */
    public void startLandBoundaryDefinition(Player player, Land land) {
        Land createdLand = Land.builder()
                .name(land.getName())
                .description(land.getDescription())
                .ownerId(player.getUniqueId())
                .build();
        landCreationContainer.store(player.getUniqueId(), createdLand);
        plugin.getServer().getScheduler().runTask(plugin, () -> {
            removeLandCreationTool(player);
            addLandCreationTool(player);
        });
    }

    /**
     * Cancels the land creation process for the player.
     *
     * @param player the player that is creating the land
     */
    public void cancelLandCreation(Player player) {
        removeLandCreationTool(player);
        landCreationContainer.remove(player.getUniqueId());
    }

    /**
     * Adds a land creation tool to the player's inventory
     *
     * @param player The player to add the tool to
     */
    private void addLandCreationTool(Player player) {
        ItemStack creationTool = new ItemStack(Material.BLAZE_ROD, 1);
        ItemMeta creationToolMeta = creationTool.getItemMeta();
        if (creationToolMeta != null) {
            creationToolMeta.setDisplayName(translationService.translate(player, Message.LAND_CREATION_TOOL_NAME));
            creationToolMeta.setLore(Collections.singletonList(translationService.translate(player, Message.LAND_CREATION_TOOL_LORE)));
            creationToolMeta.getPersistentDataContainer().set(getLandCreationToolKey(), PersistentDataType.BYTE, (byte) 1);
        }
        creationTool.setItemMeta(creationToolMeta);

        // If the player's inventory is full, drop the item on the ground, otherwise add it to the inventory
        if (player.getInventory().firstEmpty() == -1) {
            player.getWorld().dropItem(player.getLocation(), creationTool);
        } else {
            player.getInventory().addItem(creationTool);
        }
    }

    /**
     * Removes all land creation tools from the player's inventory
     *
     * @param player the player to remove the tools from
     */
    private void removeLandCreationTool(Player player) {
        Arrays.stream(player.getInventory().getContents())
                .filter(item -> item != null && item.getItemMeta() != null)
                .filter(item -> item.getItemMeta().getPersistentDataContainer().has(getLandCreationToolKey(), PersistentDataType.BYTE))
                .forEach(item -> player.getInventory().remove(item));
    }

    /**
     * Gets the namespaced key used to identify the land creation tool
     *
     * @return the {@link NamespacedKey} used to identify the land creation tool
     */
    public NamespacedKey getLandCreationToolKey() {
        return new NamespacedKey(plugin, "land_creation_tool");
    }

    /**
     * Adds a position to the land that the player is creating
     *
     * @param player   The player that is creating the land
     * @param position The position to add to the land
     */
    public void addPositionToLand(Player player, Position position) {

        if (!isCreatingLand(player)) {
            return;
        }

        Land landInCreation = landCreationContainer.get(player.getUniqueId());

        // Then this is the first position
        if (landInCreation.getMinPosition() == null) {
            landInCreation.setMinPosition(position);
        } else { // This is the second position
            landInCreation.setMaxPosition(position);
        }

    }

    /**
     * Resets the land positions for the player
     *
     * @param player the player that is creating the land
     */
    public void resetLandPositions(Player player) {
        if (isCreatingLand(player)) {
            Land landInCreation = landCreationContainer.get(player.getUniqueId());
            landInCreation.setMinPosition(null);
            landInCreation.setMaxPosition(null);
        }
    }

    /**
     * Checks if the land can be created
     *
     * @param player the player that is creating the land
     * @return the result of the check
     */
    public LandCreationCheckResult canCreateLand(Player player) {
        if (!isCreatingLand(player)) {
            return LandCreationCheckResult.CREATION_NOT_STARTED;
        }

        Land landInCreation = landCreationContainer.get(player.getUniqueId());
        if (landInCreation.getMinPosition() == null || landInCreation.getMaxPosition() == null) {
            return LandCreationCheckResult.MISSING_POSITIONS;
        }

        // Make sure the min and max positions are correct and reorganize them if necessary
        reorganizePositions(landInCreation);
        boolean isBiDimensional = configHandler.getConfiguration().getLand().getGeometry().isBiDimensional();

        // If the land is bi-dimensional, set the minimum and maximum height
        if (isBiDimensional) {
            int minimumHeight = configHandler.getConfiguration().getLand().getGeometry().getMinHeight();
            int maximumHeight = configHandler.getConfiguration().getLand().getGeometry().getMaxHeight();
            landInCreation.getMinPosition().setY(minimumHeight);
            landInCreation.getMaxPosition().setY(maximumHeight);
        }

        if (landService.intersectsExistingLand(landInCreation)) {
            return LandCreationCheckResult.INTERSECTS_EXISTING_LAND;
        }

        double minimumLandArea = configHandler.getConfiguration().getLand().getMinLandArea();
        double maximumLandArea = configHandler.getConfiguration().getLand().getMaxLandArea();

        if (landInCreation.getArea() < minimumLandArea) {
            return LandCreationCheckResult.AREA_BELOW_LIMIT;
        } else if (landInCreation.getArea() > maximumLandArea) {
            return LandCreationCheckResult.AREA_EXCEEDS_LIMIT;
        }

        int playerLandsCount = landService.getPlayerOwnedLands(player.getUniqueId()).size();
        int maximumLandsPerPlayer = configHandler.getConfiguration().getGeneral().getMaxLandsPerPlayer();

        if (playerLandsCount >= maximumLandsPerPlayer) {
            return LandCreationCheckResult.MAX_LANDS_REACHED;
        }

        return LandCreationCheckResult.SUCCESS;
    }

    /**
     * Previews the land that the player is creating.
     *
     * @param player the player that is creating the land
     */
    public void previewCreation(Player player) {
        if (!isCreatingLand(player)) {
            return;
        }

        Land landInCreation = getLandInCreation(player);
        reorganizePositions(landInCreation);

        landService.previewLand(landInCreation, 15);
    }

    /**
     * Finishes the land creation process for the player
     *
     * @param player The player that is creating the land
     */
    public void createLand(Player player) {
        Land landInCreation = getLandInCreation(player);

        landInCreation.setDescription(landInCreation.getDescription());
        landInCreation.setOwnerId(player.getUniqueId());
        landInCreation.setMembers(Collections.emptySet());
        landInCreation.setAccessGroups(getDefaultAccessGroups());
        landInCreation.setFlags(getDefaultProtectionFlags());
        landInCreation.setCreatedAt(Timestamp.from(Instant.now()));
        landInCreation.setUpdatedAt(Timestamp.from(Instant.now()));

        removeLandCreationTool(player);

        landService.saveLand(landInCreation).thenAccept(landId -> {
            landInCreation.setId(landId);
            landCreationContainer.remove(player.getUniqueId());

            LandCreatedEvent createdEvent = new LandCreatedEvent(landInCreation);
            plugin.getServer().getScheduler().runTask(plugin, () -> plugin.getServer().getPluginManager().callEvent(createdEvent));
        });
    }

    /**
     * Checks if the player is creating a land
     *
     * @param player The player to check
     * @return True if the player has started the land creation process, false otherwise
     */
    @SuppressWarnings("BooleanMethodIsAlwaysInverted")
    public boolean isCreatingLand(Player player) {
        return landCreationContainer.has(player.getUniqueId());
    }

    /**
     * Gets the land that the player is creating
     *
     * @param player The player to get the land from
     * @return The land that the player is creating
     */
    public Land getLandInCreation(Player player) {
        return landCreationContainer.get(player.getUniqueId());
    }

    public void handleFailedLandSetUp(Player player, LandCreationCheckResult result) {
        // Send the message to the player
        translationService.sendTranslatedMessage(player, result.getMessage());

        if (result == LandCreationCheckResult.INTERSECTS_EXISTING_LAND || result == LandCreationCheckResult.AREA_EXCEEDS_LIMIT
                || result == LandCreationCheckResult.AREA_BELOW_LIMIT) {
            resetLandPositions(player);
            translationService.sendTranslatedMessage(player, Message.LAND_CREATION_POSITIONS_CLEARED);
        }
    }

    /**
     * Reorganizes the land to make sure the min position is the minimum and the max position is the maximum
     *
     * @param land The land to reorganize
     */
    private void reorganizePositions(Land land) {
        Position currentMinPosition = land.getMinPosition();
        Position currentMaxPosition = land.getMaxPosition();

        land.setMinPosition(new Position(currentMinPosition.getWorld(),
                Math.min(currentMinPosition.getX(), currentMaxPosition.getX()),
                Math.min(currentMinPosition.getY(), currentMaxPosition.getY()),
                Math.min(currentMinPosition.getZ(), currentMaxPosition.getZ()))
        );

        land.setMaxPosition(new Position(currentMaxPosition.getWorld(),
                Math.max(currentMinPosition.getX(), currentMaxPosition.getX()),
                Math.max(currentMinPosition.getY(), currentMaxPosition.getY()),
                Math.max(currentMinPosition.getZ(), currentMaxPosition.getZ()))
        );
    }

    private Set<AccessGroup> getDefaultAccessGroups() {
        return configHandler.getConfiguration().getProtection().getDefaultAccessGroups().stream()
                .map(accessGroupConfiguration -> new AccessGroup(
                        null,
                        accessGroupConfiguration.getName(),
                        accessGroupConfiguration.getAccessLevel(),
                        new HashSet<>(accessGroupConfiguration.getPermissions()))
                )
                .collect(Collectors.toSet());
    }

    private Set<ProtectionFlag> getDefaultProtectionFlags() {
        Map<Flag, Boolean> defaultFlagValues = configHandler.getConfiguration().getProtection().getDefaultFlagValuesAsMap();
        return Set.of(
                new ProtectionFlag(null, Flag.BLOCK_BREAK, defaultFlagValues.get(Flag.BLOCK_BREAK)),
                new ProtectionFlag(null, Flag.BLOCK_PLACE, defaultFlagValues.get(Flag.BLOCK_PLACE)),
                new ProtectionFlag(null, Flag.INTERACT, defaultFlagValues.get(Flag.INTERACT)),
                new ProtectionFlag(null, Flag.DAMAGE_FRIENDLY_MOBS, defaultFlagValues.get(Flag.DAMAGE_FRIENDLY_MOBS)),
                new ProtectionFlag(null, Flag.DAMAGE_HOSTILE_MOBS, defaultFlagValues.get(Flag.DAMAGE_HOSTILE_MOBS)),
                new ProtectionFlag(null, Flag.RECEIVE_DAMAGE, defaultFlagValues.get(Flag.RECEIVE_DAMAGE)),
                new ProtectionFlag(null, Flag.MOB_SPAWNING, defaultFlagValues.get(Flag.MOB_SPAWNING)),
                new ProtectionFlag(null, Flag.TNT_EXPLOSIONS, defaultFlagValues.get(Flag.TNT_EXPLOSIONS)),
                new ProtectionFlag(null, Flag.CREEPER_EXPLOSIONS, defaultFlagValues.get(Flag.CREEPER_EXPLOSIONS)),
                new ProtectionFlag(null, Flag.OTHER_EXPLOSIONS, defaultFlagValues.get(Flag.OTHER_EXPLOSIONS)),
                new ProtectionFlag(null, Flag.ENTER, defaultFlagValues.get(Flag.ENTER)),
                new ProtectionFlag(null, Flag.IGNITE, defaultFlagValues.get(Flag.IGNITE)),
                new ProtectionFlag(null, Flag.FIRE_SPREADING, defaultFlagValues.get(Flag.FIRE_SPREADING)),
                new ProtectionFlag(null, Flag.BLOCK_SPREADING, defaultFlagValues.get(Flag.BLOCK_SPREADING)),
                new ProtectionFlag(null, Flag.WATER_FLOW, defaultFlagValues.get(Flag.WATER_FLOW)),
                new ProtectionFlag(null, Flag.LAVA_FLOW, defaultFlagValues.get(Flag.LAVA_FLOW)),
                new ProtectionFlag(null, Flag.PVP, defaultFlagValues.get(Flag.PVP)),
                new ProtectionFlag(null, Flag.CHEST_ACCESS, defaultFlagValues.get(Flag.CHEST_ACCESS)),
                new ProtectionFlag(null, Flag.PISTON_USE, defaultFlagValues.get(Flag.PISTON_USE)),
                new ProtectionFlag(null, Flag.LEAVE_DECAY, defaultFlagValues.get(Flag.LEAVE_DECAY)),
                new ProtectionFlag(null, Flag.RIDE, defaultFlagValues.get(Flag.RIDE)),
                new ProtectionFlag(null, Flag.VEHICLE_PLACE, defaultFlagValues.get(Flag.VEHICLE_PLACE)),
                new ProtectionFlag(null, Flag.VEHICLE_DESTROY, defaultFlagValues.get(Flag.VEHICLE_DESTROY)),
                new ProtectionFlag(null, Flag.VEHICLE_USE, defaultFlagValues.get(Flag.VEHICLE_USE)),
                new ProtectionFlag(null, Flag.BED_USE, defaultFlagValues.get(Flag.BED_USE)),
                new ProtectionFlag(null, Flag.ITEM_PICKUP, defaultFlagValues.get(Flag.ITEM_PICKUP)),
                new ProtectionFlag(null, Flag.FERTILIZE, defaultFlagValues.get(Flag.FERTILIZE))
        );
    }

}
