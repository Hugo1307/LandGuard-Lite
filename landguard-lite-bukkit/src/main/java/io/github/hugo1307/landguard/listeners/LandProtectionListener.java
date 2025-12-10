package io.github.hugo1307.landguard.listeners;

import com.google.inject.Inject;
import com.google.inject.name.Named;
import io.github.hugo1307.landguard.containers.MessagingCooldownContainer;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.domain.Position;
import io.github.hugo1307.landguard.data.types.Flag;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.events.LandTerrainChangedEvent;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.ProtectionService;
import io.github.hugo1307.landguard.utils.BlockUtil;
import io.github.hugo1307.landguard.utils.EntityUtil;
import io.github.hugo1307.landguard.utils.WorldUtil;
import org.bukkit.Bukkit;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.block.Block;
import org.bukkit.block.BlockState;
import org.bukkit.entity.*;
import org.bukkit.event.Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.block.*;
import org.bukkit.event.entity.*;
import org.bukkit.event.player.PlayerBedEnterEvent;
import org.bukkit.event.player.PlayerInteractEvent;
import org.bukkit.event.player.PlayerMoveEvent;
import org.bukkit.event.vehicle.VehicleCreateEvent;
import org.bukkit.event.vehicle.VehicleDestroyEvent;
import org.bukkit.event.vehicle.VehicleEnterEvent;
import org.bukkit.event.world.PortalCreateEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

public class LandProtectionListener implements Listener {

    private final Logger logger;
    private final ProtectionService protectionService;
    private final AccessService accessService;
    private final LanguageTranslationService translationService;
    private final MessagingCooldownContainer messagingCooldownContainer;

    @Inject
    public LandProtectionListener(@Named("pluginLogger") Logger logger, ProtectionService protectionService, AccessService accessService,
                                  LanguageTranslationService translationService, MessagingCooldownContainer messagingCooldownContainer) {
        this.logger = logger;
        this.protectionService = protectionService;
        this.accessService = accessService;
        this.translationService = translationService;
        this.messagingCooldownContainer = messagingCooldownContainer;
    }

    @EventHandler
    public void onBlockBreak(BlockBreakEvent event) {

        if (event.isCancelled() || event.getBlock().getType().isAir()) {
            return;
        }

        Player player = event.getPlayer();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(event.getBlock().getLocation());

        landAtLocation.ifPresent(land -> {
            LandTerrainChangedEvent terrainUpdateEvent = new LandTerrainChangedEvent(land, LandTerrainChangedEvent.TerrainUpdateType.BLOCK_REMOVED);
            Bukkit.getPluginManager().callEvent(terrainUpdateEvent);

            if (terrainUpdateEvent.isCancelled()) {
                event.setCancelled(true);
                return;
            }

            if (accessService.hasPermission(player, land, LandPermission.BREAK_BLOCKS)
                    || protectionService.isFlagEnabled(land, Flag.BLOCK_BREAK)) {
                return;
            }

            if (!messagingCooldownContainer.has(player.getUniqueId())) {
                translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_BLOCK_BREAK);
                messagingCooldownContainer.store(player.getUniqueId(), System.currentTimeMillis());
            }

            event.setCancelled(true);
        });

    }

    @EventHandler
    public void onBlockPlace(BlockPlaceEvent event) {

        if (event.isCancelled() || event.getBlock().getType().isAir()) {
            return;
        }

        Player player = event.getPlayer();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(event.getBlock().getLocation());

        landAtLocation.ifPresent(land -> {
            LandTerrainChangedEvent terrainUpdateEvent = new LandTerrainChangedEvent(land, LandTerrainChangedEvent.TerrainUpdateType.BLOCK_REMOVED);
            Bukkit.getPluginManager().callEvent(terrainUpdateEvent);

            if (terrainUpdateEvent.isCancelled()) {
                event.setCancelled(true);
                return;
            }

            if (accessService.hasPermission(player, land, LandPermission.PLACE_BLOCKS)
                    || protectionService.isFlagEnabled(land, Flag.BLOCK_PLACE)) {
                return;
            }

            if (!messagingCooldownContainer.has(player.getUniqueId())) {
                translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_BLOCK_PLACE);
                messagingCooldownContainer.store(player.getUniqueId(), System.currentTimeMillis());
            }

            event.setCancelled(true);
        });

    }

    @EventHandler
    public void onEntityExplode(EntityExplodeEvent event) {

        if (event.isCancelled() || event.blockList().isEmpty()) {
            return;
        }

        List<Block> blockListToRemove = new ArrayList<>();
        event.blockList().stream()
                .filter(block -> {
                    Optional<Land> landAtLocation = protectionService.getProtectedLand(block.getLocation());
                    if (landAtLocation.isEmpty()) {
                        return false;
                    }

                    if (event.getEntity() instanceof TNTPrimed) {
                        return !protectionService.isFlagEnabled(landAtLocation.get(), Flag.TNT_EXPLOSIONS);
                    } else if (event.getEntity() instanceof Creeper) {
                        return !protectionService.isFlagEnabled(landAtLocation.get(), Flag.CREEPER_EXPLOSIONS);
                    } else {
                        return !protectionService.isFlagEnabled(landAtLocation.get(), Flag.OTHER_EXPLOSIONS);
                    }
                })
                .forEach(blockListToRemove::add);

        event.blockList().removeAll(blockListToRemove);

    }

    @EventHandler
    public void onPlayerInteract(PlayerInteractEvent event) {

        Player player = event.getPlayer();
        Block interactedBlock = event.getClickedBlock();

        if (interactedBlock == null || !BlockUtil.isBlockInteractable(interactedBlock.getBlockData())) {
            return;
        }

        if (event.getAction() == Action.LEFT_CLICK_BLOCK || event.getAction() == Action.LEFT_CLICK_AIR ||
                event.getAction() == Action.RIGHT_CLICK_AIR) {
            return;
        }

        Optional<Land> landAtLocation = protectionService.getProtectedLand(interactedBlock.getLocation());
        landAtLocation.ifPresent(land -> {
            if (!protectionService.isFlagEnabled(land, Flag.INTERACT) &&
                    !accessService.hasPermission(player, land, LandPermission.INTERACT)) {

                if (!messagingCooldownContainer.has(player.getUniqueId())) {
                    translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_INTERACT);
                    messagingCooldownContainer.store(player.getUniqueId(), System.currentTimeMillis());
                }
                event.setUseInteractedBlock(Event.Result.DENY);
                event.setCancelled(true);

            }

            if (BlockUtil.isChest(interactedBlock.getBlockData())
                    && !protectionService.isFlagEnabled(land, Flag.CHEST_ACCESS)
                    && !accessService.hasPermission(player, land, LandPermission.CHEST_ACCESS)) {

                if (!messagingCooldownContainer.has(player.getUniqueId())) {
                    translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_CHEST_ACCESS);
                    messagingCooldownContainer.store(player.getUniqueId(), System.currentTimeMillis());
                }
                event.setUseInteractedBlock(Event.Result.DENY);
                event.setCancelled(true);

            }

        });

    }

    @EventHandler
    public void onPlayerMove(PlayerMoveEvent event) {

        Player player = event.getPlayer();
        if (event.getTo() == null || event.getFrom().getBlock().equals(event.getTo().getBlock())) {
            return;
        }

        Optional<Land> landAtLocationTo = protectionService.getProtectedLand(event.getTo());
        Optional<Land> landAtLocationFrom = protectionService.getProtectedLand(event.getFrom());

        if (landAtLocationFrom.isEmpty() && landAtLocationTo.isPresent()) { // Player has entered a land
            Land land = landAtLocationTo.get();

            if (accessService.hasPermission(player, land, LandPermission.ENTER)
                    || protectionService.isFlagEnabled(land, Flag.ENTER)) {
                translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_ENTER_SUCCESS, land.getName());
                return;
            }

            WorldUtil.teleportPlayerBack(player, event.getFrom());
            translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_ENTER_FAILURE, land.getName());

        } else if (landAtLocationFrom.isPresent() && landAtLocationTo.isEmpty()) { // Player has left a land

            Land land = landAtLocationFrom.get();
            translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_EXIT_SUCCESS, land.getName());

        } else if (landAtLocationFrom.isPresent()) { // Both locations have lands

            if (landAtLocationFrom.get().getId().equals(landAtLocationTo.get().getId())) { // Player has moved inside the same land

                Land land = landAtLocationFrom.get();
                if (!accessService.hasPermission(player, land, LandPermission.ENTER)
                        && !protectionService.isFlagEnabled(land, Flag.ENTER)) {
                    Location minimumLocation = land.getMinPosition().toLocation().subtract(2, 0, 2);
                    Optional<Location> safeLocation = WorldUtil.findNearestSafeLocation(minimumLocation);

                    safeLocation.ifPresentOrElse(location -> {
                        player.teleport(location);
                        translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_ENTER_FAILURE, land.getName());
                    }, () -> logger.warning("Could not find a safe location to teleport player " + player.getName() + " to. The player may be stuck around " + minimumLocation));
                }

            }

        }

    }

    @EventHandler
    public void onBlockIgnite(BlockIgniteEvent event) {

        Block ignitingBlock = event.getBlock();
        Player player = event.getPlayer();

        Optional<Land> landAtLocation = protectionService.getProtectedLand(ignitingBlock.getLocation());
        if (landAtLocation.isEmpty()) {
            return;
        }

        // Igniting initiated by player
        if (player != null) {
            if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.IGNITE) &&
                    !accessService.hasPermission(player, landAtLocation.get(), LandPermission.IGNITE)) {
                event.setCancelled(true);
            }
        } else if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.IGNITE)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onBlockSpread(BlockSpreadEvent event) {

        Block spreadingBlock = event.getBlock();

        Optional<Land> landAtLocation = protectionService.getProtectedLand(spreadingBlock.getLocation());
        if (landAtLocation.isEmpty()) {
            return;
        }

        if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.BLOCK_SPREADING)) {
            event.setCancelled(true);
            return;
        }

        if (event.getSource().getType() == Material.FIRE && !protectionService.isFlagEnabled(landAtLocation.get(), Flag.FIRE_SPREADING)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onLiquidFlow(BlockFromToEvent event) {

        Location toLocation = event.getToBlock().getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(toLocation);
        if (landAtLocation.isEmpty()) {
            return;
        }

        Land land = landAtLocation.get();
        Material originBlockType = event.getBlock().getType();

        if ((originBlockType == Material.WATER && !protectionService.isFlagEnabled(land, Flag.WATER_FLOW)) ||
                (originBlockType == Material.LAVA && !protectionService.isFlagEnabled(land, Flag.LAVA_FLOW))) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onEntityDamagedByEntity(EntityDamageByEntityEvent event) {

        Location entityLocation = event.getEntity().getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(entityLocation);
        if (landAtLocation.isEmpty()) {
            return;
        }

        // Player hitting another player
        if (event.getDamager() instanceof Player && event.getEntity() instanceof Player) {
            if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.PVP)) {
                translationService.sendTranslatedMessage(event.getDamager(), Message.LAND_PROTECTION_PVP);
                event.setCancelled(true);
            }
        } else if (event.getDamager() instanceof Player) { // Player hitting some entity
            Player player = (Player) event.getDamager();
            if (EntityUtil.isFriendly(event.getEntity()) && !protectionService.isFlagEnabled(landAtLocation.get(), Flag.DAMAGE_FRIENDLY_MOBS)
                    && !accessService.hasPermission(player, landAtLocation.get(), LandPermission.DAMAGE_FRIENDLY_MOBS)) {
                translationService.sendTranslatedMessage(event.getDamager(), Message.LAND_PROTECTION_DAMAGE_FRIENDLY);
                event.setCancelled(true);
            } else if (EntityUtil.isHostile(event.getEntity()) && !protectionService.isFlagEnabled(landAtLocation.get(), Flag.DAMAGE_HOSTILE_MOBS)
                    && !accessService.hasPermission(player, landAtLocation.get(), LandPermission.DAMAGE_HOSTILE_MOBS)) {
                translationService.sendTranslatedMessage(event.getDamager(), Message.LAND_PROTECTION_DAMAGE_HOSTILE);
                event.setCancelled(true);
            }
        } else if (event.getEntity() instanceof Player && !protectionService.isFlagEnabled(landAtLocation.get(), Flag.RECEIVE_DAMAGE)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onEntityChangeBlock(EntityChangeBlockEvent event) {

        Location blockLocation = event.getBlock().getLocation();
        Entity entity = event.getEntity();

        // We are only interested in Enderman changing blocks
        if (!(entity instanceof Enderman)) {
            return;
        }

        Optional<Land> landAtLocation = protectionService.getProtectedLand(blockLocation);
        landAtLocation.ifPresent(land -> event.setCancelled(!protectionService.isFlagEnabled(land, Flag.BLOCK_BREAK)));

    }

    @EventHandler
    public void onPlayerPickupItem(EntityPickupItemEvent event) {

        Location pickupLocation = event.getEntity().getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(pickupLocation);
        if (landAtLocation.isEmpty()) {
            return;
        }

        Entity entity = event.getEntity();

        /*
        If the entity is a player, we need to check the flag and the permission.
        If the entity is not a player, we just need to check if the flag is enabled.
        */
        if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.ITEM_PICKUP) && (!(entity instanceof Player) || !accessService.hasPermission((Player) entity, landAtLocation.get(), LandPermission.ITEM_PICKUP))) {
            if (entity instanceof Player) {
                Player player = (Player) entity;
                if (!messagingCooldownContainer.has(player.getUniqueId())) {
                    translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_ITEM_PICKUP);
                    messagingCooldownContainer.store(player.getUniqueId(), System.currentTimeMillis());
                }
            }
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onCreatureSpawnEvent(CreatureSpawnEvent event) {

        Location spawnLocation = event.getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(spawnLocation);

        landAtLocation.ifPresent(land -> {
            if (!protectionService.isFlagEnabled(land, Flag.MOB_SPAWNING)) {
                event.setCancelled(true);
            }
        });

    }

    @EventHandler
    public void onLeaveDecay(LeavesDecayEvent event) {

        Location decayLocation = event.getBlock().getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(decayLocation);

        landAtLocation.ifPresent(land -> {
            if (!protectionService.isFlagEnabled(land, Flag.LEAVE_DECAY)) {
                event.setCancelled(true);
            }
        });

    }

    @EventHandler
    public void onPistonExtended(BlockPistonExtendEvent event) {

        Location pistonLocation = event.getBlock().getLocation();
        Optional<Land> landAtPistonLocation = protectionService.getProtectedLand(pistonLocation);

        // If the piston was extended inside the land and the flag is disabled, we cancel the event
        if (landAtPistonLocation.isPresent() && !protectionService.isFlagEnabled(landAtPistonLocation.get(), Flag.PISTON_USE)) {
            event.setCancelled(true);
            return;
        }

        Block farthestBlock = event.getBlock().getRelative(event.getDirection(), event.getBlocks().size() + 1);
        Optional<Land> landAtBlockLocation = protectionService.getProtectedLand(farthestBlock.getLocation());

        /*
        If the farthest block pushed by the piston is in a land but the piston pushing the block is not inside the land
        we need to cancel the event because it means that some piston from outside is trying to push blocks inside.
        */
        if (landAtBlockLocation.isPresent() && (landAtPistonLocation.isEmpty() ||
                !landAtPistonLocation.get().getId().equals(landAtBlockLocation.get().getId()))) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onPistonRetract(BlockPistonRetractEvent event) {

        // If the piston is not sticky it won't pull anything - there's no risk
        if (!event.isSticky()) {
            return;
        }

        Position pistonPosition = Position.fromLocation(event.getBlock().getLocation());
        Block farthestBlock = event.getBlock().getRelative(event.getDirection().getOppositeFace(), event.getBlocks().size() + 1);
        Optional<Land> landAtBlockLocation = protectionService.getProtectedLand(farthestBlock.getLocation());

        /*
        If the block being pulled by the piston is in a land but the piston pulling the block is not inside the land
        then we need to cancel the event because some piston from outside is trying to pull blocks from inside.
        */
        if (landAtBlockLocation.isPresent() && !landAtBlockLocation.get().contains(pistonPosition)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onBlockFertilize(BlockFertilizeEvent event) {

        List<BlockState> blocks = event.getBlocks();
        Player player = event.getPlayer();

        for (BlockState blockState : blocks) {
            Optional<Land> landAtLocation = protectionService.getProtectedLand(blockState.getLocation());
            if (landAtLocation.isEmpty()) {
                continue;
            }

            if (player != null) {
                if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.FERTILIZE) &&
                        !accessService.hasPermission(player, landAtLocation.get(), LandPermission.FERTILIZE)) {
                    if (!messagingCooldownContainer.has(player.getUniqueId())) {
                        translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_FERTILIZE);
                        messagingCooldownContainer.store(player.getUniqueId(), System.currentTimeMillis());
                    }
                    event.setCancelled(true);
                    break;
                }
            } else if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.FERTILIZE)) {
                event.setCancelled(true);
                break;
            }

        }

    }

    @EventHandler
    public void onEntityMount(VehicleEnterEvent event) {

        if (!(event.getEntered() instanceof Player)) {
            return;
        }

        Optional<Land> landAtLocation = protectionService.getProtectedLand(event.getVehicle().getLocation());
        if (landAtLocation.isEmpty()) {
            return;
        }

        Player player = (Player) event.getEntered();
        if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.RIDE)
                && !accessService.hasPermission(player, landAtLocation.get(), LandPermission.RIDE)) {
            translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_RIDE);
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onEntityTeleport(EntityTeleportEvent event) {

        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        Location toLocation = event.getTo();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(toLocation);
        if (landAtLocation.isEmpty()) {
            return;
        }

        Player player = (Player) event.getEntity();
        if (!accessService.hasPermission(player, landAtLocation.get(), LandPermission.TELEPORT)) {
            translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_TELEPORT);
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onVehicleCreation(VehicleCreateEvent event) {

        Location location = event.getVehicle().getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(location);
        if (landAtLocation.isEmpty()) {
            return;
        }

        if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.VEHICLE_PLACE)) {
            event.setCancelled(true);
        }

    }

    @EventHandler
    public void onVehicleDestroyed(VehicleDestroyEvent event) {

        Location location = event.getVehicle().getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(location);
        if (landAtLocation.isEmpty()) {
            return;
        }

        if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.VEHICLE_DESTROY)) {
            event.setCancelled(true);
        } else if (event.getAttacker() instanceof Player) {
            Player player = (Player) event.getAttacker();
            if (!accessService.hasPermission(player, landAtLocation.get(), LandPermission.VEHICLE_DESTROY)) {
                translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_VEHICLE_DESTROY);
                event.setCancelled(true);
            }
        }

    }

    @EventHandler
    public void onVehicleEnter(VehicleEnterEvent event) {

        Location location = event.getVehicle().getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(location);
        if (landAtLocation.isEmpty()) {
            return;
        }

        if (!protectionService.isFlagEnabled(landAtLocation.get(), Flag.VEHICLE_USE)) {
            event.setCancelled(true);
        } else if (event.getEntered() instanceof Player) {
            Player player = (Player) event.getEntered();
            if (!accessService.hasPermission(player, landAtLocation.get(), LandPermission.VEHICLE_USE)) {
                translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_VEHICLE_USE);
                event.setCancelled(true);
            }
        }

    }

    @EventHandler
    public void onPortalCreate(PortalCreateEvent event) {

        if (!(event.getEntity() instanceof Player)) {
            return;
        }

        List<BlockState> portalBlocks = event.getBlocks();
        Player player = (Player) event.getEntity();
        for (BlockState blockState : portalBlocks) {
            Optional<Land> landAtLocation = protectionService.getProtectedLand(blockState.getLocation());
            if (landAtLocation.isEmpty()) {
                continue;
            }

            if (!accessService.hasPermission(player, landAtLocation.get(), LandPermission.PLACE_BLOCKS)) {
                translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_PORTAL_CREATION);
                event.setCancelled(true);
                return;
            }

        }

    }

    @EventHandler
    public void onBedEnter(PlayerBedEnterEvent event) {

        Player player = event.getPlayer();
        Location bedLocation = event.getBed().getLocation();
        Optional<Land> landAtLocation = protectionService.getProtectedLand(bedLocation);

        if (landAtLocation.isEmpty()) {
            return;
        }

        if (!accessService.hasPermission(player, landAtLocation.get(), LandPermission.BED_USE) &&
                !protectionService.isFlagEnabled(landAtLocation.get(), Flag.BED_USE)) {
            if (!messagingCooldownContainer.has(player.getUniqueId())) {
                translationService.sendTranslatedMessage(player, Message.LAND_PROTECTION_BED_USE);
                messagingCooldownContainer.store(player.getUniqueId(), System.currentTimeMillis());
            }
            event.setCancelled(true);
        }

    }

}
