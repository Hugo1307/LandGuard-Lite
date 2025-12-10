package io.github.hugo1307.landguard.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.bukkit.entity.Entity;

import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class EntityUtil {

    private static final Set<String> friendlyEntities = Set.of("DONKEY", "MULE", "PIG", "SHEEP", "COW", "CHICKEN", "SQUID", "WOLF", "OCELOT", "HORSE",
            "RABBIT", "POLAR_BEAR", "LLAMA", "PARROT", "VILLAGER", "TURTLE", "SALMON", "PUFFERFISH",
            "TROPICAL_FISH", "DOLPHIN", "CAT", "PANDA", "FOX", "BEE", "AXOLOTL", "GLOW_SQUID",
            "GOAT", "ALLAY", "FROG", "CAMEL");

    private static final Set<String> hostileEntities = Set.of("ELDER_GUARDIAN", "WITHER_SKELETON", "ZOMBIE_VILLAGER", "EVOKER_FANGS", "EVOKER", "VEX",
            "CREEPER", "SKELETON", "SPIDER", "GIANT", "ZOMBIE", "SLIME", "GHAST", "ZOMBIFIED_PIGLIN",
            "ENDERMAN", "CAVE_SPIDER", "SILVERFISH", "BLAZE", "MAGMA_CUBE", "ENDER_DRAGON",
            "WITHER", "BAT", "WITCH", "ENDERMITE", "GUARDIAN", "SHULKER", "DROWNED",
            "PILLAGER", "RAVAGER", "HOGLIN", "PIGLIN", "PIGLIN_BRUTE", "WARDEN");

    /**
     * Check if the entity is friendly
     *
     * @param entity the entity to check
     * @return true if the entity is friendly, false otherwise
     */
    public static boolean isFriendly(Entity entity) {
        return friendlyEntities.contains(entity.getType().name());
    }

    /**
     * Check if the entity is hostile
     *
     * @param entity the entity to check
     * @return true if the entity is hostile, false otherwise
     */
    public static boolean isHostile(Entity entity) {
        return hostileEntities.contains(entity.getType().name());
    }
}
