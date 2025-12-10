package io.github.hugo1307.landguard.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import org.bukkit.block.data.AnaloguePowerable;
import org.bukkit.block.data.BlockData;
import org.bukkit.block.data.Powerable;
import org.bukkit.block.data.type.*;

import java.util.Set;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class BlockUtil {

    public static boolean isBlockInteractable(BlockData blockData) {
        Set<Class<? extends BlockData>> interactableBlockTypes = Set.of(Door.class, TrapDoor.class,
                Switch.class, Sign.class, Gate.class, Powerable.class, AnaloguePowerable.class, Furnace.class,
                Cake.class, Dispenser.class, Farmland.class, Hopper.class, Chest.class, Repeater.class, Comparator.class);
        return interactableBlockTypes.stream().anyMatch(blockType -> blockType.isInstance(blockData));
    }

    public static boolean isChest(BlockData blockData) {
        return blockData instanceof Chest;
    }

}
