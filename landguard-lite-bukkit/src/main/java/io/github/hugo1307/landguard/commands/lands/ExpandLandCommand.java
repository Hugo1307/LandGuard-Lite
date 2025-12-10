package io.github.hugo1307.landguard.commands.lands;

import dev.hugog.minecraft.dev_command.annotations.*;
import dev.hugog.minecraft.dev_command.arguments.parsers.IntegerArgumentParser;
import dev.hugog.minecraft.dev_command.arguments.parsers.StringArgumentParser;
import dev.hugog.minecraft.dev_command.commands.BukkitDevCommand;
import dev.hugog.minecraft.dev_command.commands.data.BukkitCommandData;
import io.github.hugo1307.landguard.data.domain.Land;
import io.github.hugo1307.landguard.data.types.Direction;
import io.github.hugo1307.landguard.data.types.LandPermission;
import io.github.hugo1307.landguard.messages.CommandTranslationKeys;
import io.github.hugo1307.landguard.messages.Message;
import io.github.hugo1307.landguard.messages.translations.LanguageTranslationService;
import io.github.hugo1307.landguard.services.AccessService;
import io.github.hugo1307.landguard.services.LandService;
import io.github.hugo1307.landguard.services.economy.EconomyOperation;
import io.github.hugo1307.landguard.services.economy.EconomyService;
import io.github.hugo1307.landguard.utils.LandExpansionResult;
import io.github.hugo1307.landguard.utils.PluginPermissions;
import org.bukkit.command.CommandSender;
import org.bukkit.entity.Player;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import java.util.stream.Collectors;

@AutoValidation
@Command(alias = "land expand", permission = PluginPermissions.EXPAND_LAND, description = CommandTranslationKeys.EXPAND_LAND_DESCRIPTION, isPlayerOnly = true)
@Arguments(value = {
        @Argument(name = "landId", description = CommandTranslationKeys.EXPAND_LAND_ARG_LAND_ID, position = 0, parser = StringArgumentParser.class),
        @Argument(name = "direction", description = CommandTranslationKeys.EXPAND_LAND_ARG_DIRECTION, position = 1, parser = StringArgumentParser.class),
        @Argument(name = "rows", description = CommandTranslationKeys.EXPAND_LAND_ARG_ROWS, position = 2, parser = IntegerArgumentParser.class)
})
@Dependencies(dependencies = {LandService.class, AccessService.class, LanguageTranslationService.class})
@SuppressWarnings("unused")
public class ExpandLandCommand extends BukkitDevCommand {

    private final AccessService accessService;

    public ExpandLandCommand(BukkitCommandData commandData, CommandSender commandSender, String[] args) {
        super(commandData, commandSender, args);
        this.accessService = getDependency(AccessService.class);
    }

    @Override
    public void execute() {

        LandService landService = getDependency(LandService.class);
        LanguageTranslationService translationService = getDependency(LanguageTranslationService.class);
        EconomyService economyService = getDependency(EconomyService.class);

        Player player = (Player) getCommandSender();
        String landIdentifier = (String) super.getArgumentParser(0).parse().orElseThrow();
        String direction = (String) super.getArgumentParser(1).parse().orElseThrow();
        int amount = (int) super.getArgumentParser(2).parse().orElseThrow();

        Direction landDirection = Direction.fromString(direction);

        if (landDirection == null) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_EXPANSION_UNKNOWN_DIRECTION, direction);
            return;
        }

        // If the landIdentifier is a number, it will try to find the land by id, otherwise it will try to find the land by name.
        Supplier<Optional<Land>> findLandOperation = landIdentifier.matches("\\d+") ?
                () -> landService.getLandById(Integer.parseInt(landIdentifier)) :
                () -> landService.getLandByName(landIdentifier);

        Optional<Land> optionalLand = findLandOperation.get();
        if (optionalLand.isEmpty()) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_NOT_FOUND, landIdentifier);
            return;
        }

        Land land = optionalLand.get();

        if (!accessService.hasPermission(player, land.getId(), LandPermission.EXPAND)) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_EXPANSION_NO_PERMISSION);
            return;
        }

        long expandedBlocks = landService.calculateLandExpansionBlocks(land, landDirection, amount);
        double landExpansionCost = economyService.getCost(EconomyOperation.EXPAND_LAND) +
                economyService.getCost(EconomyOperation.EXPAND_LAND_BLOCK) * expandedBlocks;

        if (!economyService.hasBalance(player, landExpansionCost)) {
            translationService.sendTranslatedMessage(getCommandSender(), Message.NOT_ENOUGH_MONEY, String.valueOf(landExpansionCost));
            return;
        }

        LandExpansionResult landExpansionResult = landService.expandLand(land, landDirection, amount);
        switch (landExpansionResult) {
            case INTERSECTS_LAND:
                translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_EXPANSION_INTERSECTS_LAND);
                break;
            case EXCEEDS_MAX_SIZE:
                translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_EXPANSION_EXCEEDS_MAX_SIZE);
                break;
            case EXCEEDS_WORLD_SIZE:
                translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_EXPANSION_EXCEEDS_WORLD_SIZE);
                break;
            case CANCELED:
                translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_EXPANSION_CANCELED);
                break;
            case SUCCESS:
                landService.updateLand(land)
                        .thenRun(() -> {
                            economyService.withdraw(player, landExpansionCost);
                            translationService.sendTranslatedMessage(getCommandSender(), Message.LAND_EXPANSION_EXPANDED, land.getName(),
                                    String.valueOf(amount), landDirection.name());
                        })
                        .exceptionally(throwable -> {
                            translationService.sendTranslatedMessage(getCommandSender(), Message.UNKNOWN_ERROR);
                            return null;
                        });
                break;
        }

    }

    @Override
    public List<String> onTabComplete(String[] args) {

        if (args.length == 1) {
            return accessService.getLandsWithPermission((Player) getCommandSender(), LandPermission.EXPAND).stream()
                    .map(Land::getId)
                    .map(String::valueOf)
                    .collect(Collectors.toUnmodifiableList());
        } else if (args.length == 2) {
            return Arrays.stream(Direction.values()).map(Direction::name).collect(Collectors.toUnmodifiableList());
        } else if (args.length == 3) {
            return List.of("<amount>");
        }

        return List.of();
    }

}
