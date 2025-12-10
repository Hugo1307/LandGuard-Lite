package io.github.hugo1307.landguard.messages;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Message {

    PLAYER_ONLY_COMMAND("commands.failure.playerOnly"),
    INVALID_ARGUMENTS("commands.failure.invalidArguments"),
    NO_PERMISSION("commands.failure.noPermission"),
    PLAYER_NOT_FOUND("commands.failure.playerNotFound"),
    LAND_NOT_FOUND("commands.failure.landNotFound"),
    CLICK_TO_SUGGEST_COMMAND("commands.success.clickToSuggestCommand"),
    NOT_ENOUGH_MONEY("commands.failure.notEnoughMoney"),
    CONFIG_RELOADED("commands.success.configReloaded"),
    FORBIDDEN_OPERATION("commands.failure.forbiddenOperation"),
    UNKNOWN_ERROR("commands.failure.unknownError"),
    NO_LANDS_FOUND("commands.failure.noLandsFound"),

    LAND_CREATION_STARTED("commands.landCreation.success.started"),
    LAND_CREATION_TWO_POSITIONS_REQUIRED("commands.landCreation.failure.twoPositionsRequired"),
    LAND_CREATION_INTERSECTS_EXISTING_LAND("commands.landCreation.failure.intersectsExistingLand"),
    LAND_CREATION_CONFIRMED("commands.landCreation.success.confirmed"),
    LAND_CREATION_MAX_LANDS_REACHED("commands.landCreation.failure.maxLandsReached"),
    LAND_CREATION_AREA_EXCEEDS_LIMITS("commands.landCreation.failure.areaExceedsLimits"),
    LAND_CREATION_AREA_BELOW_LIMITS("commands.landCreation.failure.areaBelowLimits"),
    LAND_CREATION_NOT_STARTED("commands.landCreation.failure.notStarted"),
    LAND_CREATION_POSITIONS_CLEARED("commands.landCreation.failure.positionsCleared"),

    LAND_CREATION_TITLE("summaries.landCreation.title"),
    LAND_CREATION_DESCRIPTION("summaries.landCreation.description"),
    LAND_CREATION_CANCEL("summaries.landCreation.cancel"),
    LAND_CREATION_POSITION_ADDED("events.landCreation.success.positionAdded"),

    LAND_CREATION_INTERACTION_TITLE("interaction.landCreation.title"),
    LAND_CREATION_INTERACTION_DESCRIPTION("interaction.landCreation.description"),
    LAND_CREATION_INTERACTION_CANCEL("interaction.landCreation.cancel"),
    LAND_CREATION_INTERACTION_PROMPT_NAME("interaction.landCreation.prompt.name"),
    LAND_CREATION_INTERACTION_PROMPT_NAME_HINT("interaction.landCreation.prompt.nameHint"),
    LAND_CREATION_INTERACTION_PROMPT_DESCRIPTION("interaction.landCreation.prompt.description"),
    LAND_CREATION_INTERACTION_PROMPT_DESCRIPTION_HINT("interaction.landCreation.prompt.descriptionHint"),

    LAND_CREATION_TOOL_NAME("items.landCreationTool.name"),
    LAND_CREATION_TOOL_LORE("items.landCreationTool.tip"),

    NO_CONFIRMATION_PENDING("commands.confirmation.failure.noConfirmationPending"),

    LAND_DELETION_DELETED("commands.landDeletion.success.deleted"),
    LAND_DELETION_CONFIRMATION_FAILED("commands.landDeletion.failure.confirmationFailed"),

    LAND_DELETION_SUMMARY_TITLE("summaries.landDeletion.title"),
    LAND_DELETION_SUMMARY_DESCRIPTION("summaries.landDeletion.description"),

    LAND_CREATION_CANCELLED("commands.landCancel.success.canceled"),

    LAND_EXPANSION_EXPANDED("commands.landExpansion.success.expanded"),
    LAND_EXPANSION_UNKNOWN_DIRECTION("commands.landExpansion.failure.unknownDirection"),
    LAND_EXPANSION_INTERSECTS_LAND("commands.landExpansion.failure.intersectsLand"),
    LAND_EXPANSION_EXCEEDS_MAX_SIZE("commands.landExpansion.failure.exceedsMaxSize"),
    LAND_EXPANSION_EXCEEDS_WORLD_SIZE("commands.landExpansion.failure.exceedsWorldSize"),
    LAND_EXPANSION_CANCELED("commands.landExpansion.failure.canceled"),
    LAND_EXPANSION_NO_PERMISSION("commands.landExpansion.failure.noPermission"),

    LAND_RENAMING_RENAMED("commands.landRenaming.success.renamed"),
    LAND_RENAMING_NO_PERMISSION("commands.landRenaming.failure.noPermission"),

    LAND_RENAMING_INTERACTION_TITLE("interaction.landRenaming.title"),
    LAND_RENAMING_INTERACTION_DESCRIPTION("interaction.landRenaming.description"),
    LAND_RENAMING_INTERACTION_CANCEL("interaction.landRenaming.cancel"),
    LAND_RENAMING_INTERACTION_PROMPT_NAME("interaction.landRenaming.prompt.name"),
    LAND_RENAMING_INTERACTION_PROMPT_NAME_HINT("interaction.landRenaming.prompt.nameHint"),

    LAND_RESTORE_RESTORED("commands.landRestore.success.restored"),
    LAND_RESTORE_NETWORK_ERROR("commands.landRestore.failure.networkError"),
    LAND_RESTORE_NO_PERMISSION("commands.landRestore.failure.noPermission"),

    LAND_DESCRIPTION_UPDATED("commands.landDescription.success.updated"),
    LAND_DESCRIPTION_NO_PERMISSION("commands.landDescription.failure.noPermission"),

    LAND_DESCRIPTION_UPDATE_INTERACTION_TITLE("interaction.landDescriptionUpdate.title"),
    LAND_DESCRIPTION_UPDATE_INTERACTION_DESCRIPTION("interaction.landDescriptionUpdate.description"),
    LAND_DESCRIPTION_UPDATE_INTERACTION_CANCEL("interaction.landDescriptionUpdate.cancel"),
    LAND_DESCRIPTION_UPDATE_INTERACTION_PROMPT_DESCRIPTION("interaction.landDescriptionUpdate.prompt.description"),

    LAND_TELEPORT_WAITING_TITLE("commands.landTeleport.success.waiting.title"),
    LAND_TELEPORT_WAITING_DESCRIPTION("commands.landTeleport.success.waiting.description"),
    LAND_TELEPORT_TELEPORTED_TITLE("commands.landTeleport.success.teleported.title"),
    LAND_TELEPORT_TELEPORTED_DESCRIPTION("commands.landTeleport.success.teleported.description"),
    LAND_TELEPORT_NO_SAFE_LOCATION("commands.landTeleport.failure.noSafeLocation"),

    LAND_PREVIEW_STARTED("commands.landPreview.success.started"),
    LAND_PREVIEW_FORBIDDEN("commands.landPreview.failure.forbidden"),

    MEMBER_ADDITION_MEMBER_ADDED("commands.memberAddition.success.memberAdded"),
    MEMBER_ADDITION_ADDED_TO_LAND("commands.memberAddition.success.addedToLand"),
    MEMBER_ADDITION_ALREADY_MEMBER("commands.memberAddition.failure.alreadyMember"),
    MEMBER_ADDITION_NO_PERMISSION("commands.memberAddition.failure.noPermission"),

    MEMBER_ADDITION_INTERACTION_TITLE("interaction.memberAddition.title"),
    MEMBER_ADDITION_INTERACTION_DESCRIPTION("interaction.memberAddition.description"),
    MEMBER_ADDITION_INTERACTION_CANCEL("interaction.memberAddition.cancel"),
    MEMBER_ADDITION_INTERACTION_PROMPT_NAME("interaction.memberAddition.prompt.playerName"),

    MEMBER_REMOVAL_MEMBER_REMOVED("commands.memberRemoval.success.memberRemoved"),
    MEMBER_REMOVAL_REMOVED_FROM_LAND("commands.memberRemoval.success.removedFromLand"),
    MEMBER_REMOVAL_NOT_MEMBER("commands.memberRemoval.failure.notMember"),
    MEMBER_REMOVAL_NO_PERMISSION("commands.memberRemoval.failure.noPermission"),

    MEMBER_PROMOTION_MEMBER_PROMOTED("commands.memberPromotion.success.memberPromoted"),
    MEMBER_PROMOTION_PROMOTED_IN_LAND("commands.memberPromotion.success.promotedInLand"),
    MEMBER_PROMOTION_NOT_MEMBER("commands.memberPromotion.failure.notMember"),
    MEMBER_PROMOTION_CANNOT_PROMOTE("commands.memberPromotion.failure.cannotPromote"),
    MEMBER_PROMOTION_NO_PERMISSION("commands.memberPromotion.failure.noPermission"),

    MEMBER_DEMOTION_MEMBER_DEMOTED("commands.memberDemotion.success.memberDemoted"),
    MEMBER_DEMOTION_DEMOTED_IN_LAND("commands.memberDemotion.success.demotedInLand"),
    MEMBER_DEMOTION_NOT_MEMBER("commands.memberDemotion.failure.notMember"),
    MEMBER_DEMOTION_CANNOT_DEMOTE("commands.memberDemotion.failure.cannotDemote"),
    MEMBER_DEMOTION_NO_PERMISSION("commands.memberDemotion.failure.noPermission"),

    SUMMARY_CONFIRMATION_HINT("summaries.confirmation.hint"),

    LAND_PROTECTION_BLOCK_BREAK("events.landProtection.failure.blockBreak"),
    LAND_PROTECTION_BLOCK_PLACE("events.landProtection.failure.blockPlace"),
    LAND_PROTECTION_BLOCK_DAMAGE("events.landProtection.failure.blockDamage"),
    LAND_PROTECTION_BLOCK_IGNITE("events.landProtection.failure.blockIgnite"),
    LAND_PROTECTION_INTERACT("events.landProtection.failure.interact"),
    LAND_PROTECTION_DAMAGE_FRIENDLY("events.landProtection.failure.damageFriendly"),
    LAND_PROTECTION_DAMAGE_HOSTILE("events.landProtection.failure.damageHostile"),
    LAND_PROTECTION_ENTER_FAILURE("events.landProtection.failure.enter"),
    LAND_PROTECTION_ENTER_SUCCESS("events.landProtection.success.enter"),
    LAND_PROTECTION_EXIT_SUCCESS("events.landProtection.success.exit"),
    LAND_PROTECTION_PVP("events.landProtection.failure.pvp"),
    LAND_PROTECTION_RIDE("events.landProtection.failure.ride"),
    LAND_PROTECTION_VEHICLE_USE("events.landProtection.failure.vehicleUse"),
    LAND_PROTECTION_VEHICLE_DESTROY("events.landProtection.failure.vehicleDestroy"),
    LAND_PROTECTION_TELEPORT("events.landProtection.failure.teleport"),
    LAND_PROTECTION_CHEST_ACCESS("events.landProtection.failure.chestAccess"),
    LAND_PROTECTION_BED_USE("events.landProtection.failure.bedUse"),
    LAND_PROTECTION_PORTAL_CREATION("events.landProtection.failure.portalCreation"),
    LAND_PROTECTION_ITEM_PICKUP("events.landProtection.failure.itemPickup"),
    LAND_PROTECTION_FERTILIZE("events.landProtection.failure.fertilize"),

    LAND_INFO_TITLE("summaries.landInfo.title"),
    LAND_INFO_CLOUD_HOVER("summaries.landInfo.cloudHover"),
    LAND_INFO_OWNER("summaries.landInfo.owner"),
    LAND_INFO_MEMBERS("summaries.landInfo.members"),
    LAND_INFO_AREA("summaries.landInfo.area"),
    LAND_INFO_VOLUME("summaries.landInfo.volume"),
    LAND_INFO_WORLD("summaries.landInfo.world"),
    LAND_INFO_CENTER("summaries.landInfo.center"),

    GROUPS_FAILURE_INVALID_PERMISSION("commands.groups.failure.invalidPermission"),
    GROUPS_FAILURE_UNKNOWN_GROUP("commands.groups.failure.unknownGroup"),
    GROUPS_ADD_SUCCESS_ADDED("commands.groups.add.success.added"),
    GROUPS_ADD_FAILURE_ALREADY_EXISTS("commands.groups.add.failure.alreadyExists"),
    GROUPS_REMOVE_SUCCESS_REMOVED("commands.groups.remove.success.removed"),
    GROUPS_REMOVE_FAILURE_DOES_NOT_EXIST("commands.groups.remove.failure.doesNotExist"),

    FLAG_TOGGLE_INVALID_FLAG("commands.flagToggle.failure.invalidFlag"),
    FLAG_TOGGLE_FLAG_SET("commands.flagToggle.success.flagSet"),

    UI_LAND_TITLE("ui.land.title"),
    UI_LAND_OWNER("ui.land.landOwner"),
    UI_LAND_LOCATION("ui.land.landLocation"),
    UI_LAND_MEMBERS_TITLE("ui.land.landMembersItem.title"),
    UI_LAND_MEMBERS_LORE("ui.land.landMembersItem.lore"),
    UI_LAND_PERMISSIONS_TITLE("ui.land.landPermissionsItem.title"),
    UI_LAND_PERMISSIONS_LORE("ui.land.landPermissionsItem.lore"),
    UI_LAND_FLAGS_TITLE("ui.land.landFlagsItem.title"),
    UI_LAND_FLAGS_LORE("ui.land.landFlagsItem.lore"),
    UI_LAND_TELEPORT_TITLE("ui.land.landTeleportItem.title"),
    UI_LAND_TELEPORT_LORE("ui.land.landTeleportItem.lore"),
    UI_LAND_NAME_UPDATE_TITLE("ui.land.landUpdateNameItem.title"),
    UI_LAND_NAME_UPDATE_LORE("ui.land.landUpdateNameItem.lore"),
    UI_LAND_DESCRIPTION_UPDATE_TITLE("ui.land.landUpdateDescriptionItem.title"),
    UI_LAND_DESCRIPTION_UPDATE_LORE("ui.land.landUpdateDescriptionItem.lore"),
    UI_LAND_DELETE_TITLE("ui.land.landDeleteItem.title"),
    UI_LAND_DELETE_LORE_1("ui.land.landDeleteItem.lore.line1"),
    UI_LAND_DELETE_LORE_2("ui.land.landDeleteItem.lore.line2"),

    UI_LANDS_TITLE("ui.lands.title"),
    UI_LANDS_ROLE("ui.lands.landRole"),
    UI_LANDS_OWNER_ROLE("ui.lands.ownerRole"),
    UI_LANDS_LOCATION("ui.lands.landLocation"),

    UI_MEMBERS_TITLE("ui.members.title"),
    UI_MEMBERS_ACCESS_GROUP("ui.members.memberItem.lore.accessGroup"),
    UI_MEMBERS_DEMOTE("ui.members.memberItem.lore.demote"),
    UI_MEMBERS_PROMOTE("ui.members.memberItem.lore.promote"),
    UI_MEMBERS_REMOVE("ui.members.memberItem.lore.remove"),
    UI_MEMBERS_RE_ADD("ui.members.memberItem.lore.reAdd"),
    UI_MEMBERS_REMOVED("ui.members.memberItem.lore.removed"),
    UI_MEMBERS_ADD("ui.members.memberAddItem.title"),
    UI_MEMBERS_ADD_LORE("ui.members.memberAddItem.lore.clickToAdd"),

    UI_PERMISSIONS_TITLE("ui.permissions.title"),
    UI_PERMISSIONS_STATUS("ui.permissions.permissionItem.lore.permissionStatus"),
    UI_PERMISSIONS_GRANTED("ui.permissions.permissionItem.lore.permissionGranted"),
    UI_PERMISSIONS_DENIED("ui.permissions.permissionItem.lore.permissionDenied"),
    UI_PERMISSIONS_TOGGLE("ui.permissions.permissionItem.lore.clickToggle"),

    UI_FLAGS_TITLE("ui.flags.title"),
    UI_FLAGS_STATUS("ui.flags.flagItem.lore.flagStatus"),
    UI_FLAGS_ENABLED("ui.flags.flagItem.lore.flagEnabled"),
    UI_FLAGS_DISABLED("ui.flags.flagItem.lore.flagDisabled"),
    UI_FLAGS_UNKNOWN("ui.flags.flagItem.lore.flagUnknown"),
    UI_FLAGS_TOGGLE("ui.flags.flagItem.lore.clickToggle"),

    UI_ACCESS_GROUPS_TITLE("ui.accessGroups.title"),
    UI_ACCESS_GROUPS_CLICK("ui.accessGroups.accessGroupItem.lore.clickToManage"),

    UI_PREVIOUS_PAGE("ui.pages.previous.title"),
    UI_PREVIOUS_PAGE_DISABLED("ui.pages.previous.disabled"),
    UI_NEXT_PAGE("ui.pages.next.title"),
    UI_NEXT_PAGE_DISABLED("ui.pages.next.disabled"),
    UI_AFTER_PAGE("ui.pages.afterPage"),
    UI_BACK("ui.pages.back.title"),
    UI_BACK_DESCRIPTION("ui.pages.back.description"),

    INTERACTION_HELP("interaction.help"),
    INTERACTION_CANCEL("interaction.cancel"),
    INTERACTION_INVALID_INPUT("interaction.invalidInput"),

    PLACEHOLDERS_BOOLEAN_TRUE("placeholders.boolean.true"),
    PLACEHOLDERS_BOOLEAN_FALSE("placeholders.boolean.false");

    private final String translationKey;

}
