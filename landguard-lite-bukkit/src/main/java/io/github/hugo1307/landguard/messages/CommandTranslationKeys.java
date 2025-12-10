package io.github.hugo1307.landguard.messages;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class CommandTranslationKeys {

    public static final String ADD_GROUP_PERMISSION_DESCRIPTION = "commands.groups.add.success.description";
    public static final String ADD_GROUP_PERMISSION_ARG_LAND_ID = "commands.groups.add.success.args.landId";
    public static final String ADD_GROUP_PERMISSION_ARG_GROUP_NAME = "commands.groups.add.success.args.groupName";
    public static final String ADD_GROUP_PERMISSION_ARG_PERMISSION = "commands.groups.add.success.args.permission";

    public static final String REMOVE_GROUP_PERMISSION_DESCRIPTION = "commands.groups.remove.success.description";
    public static final String REMOVE_GROUP_PERMISSION_ARG_LAND_ID = "commands.groups.remove.success.args.landId";
    public static final String REMOVE_GROUP_PERMISSION_ARG_GROUP_NAME = "commands.groups.remove.success.args.groupName";
    public static final String REMOVE_GROUP_PERMISSION_ARG_PERMISSION = "commands.groups.remove.success.args.permission";

    public static final String CANCEL_LAND_CREATION_DESCRIPTION = "commands.landCancel.success.description";

    public static final String CREATE_LAND_DESCRIPTION = "commands.landCreation.success.description";

    public static final String DELETE_LAND_DESCRIPTION = "commands.landDeletion.success.description";
    public static final String DELETE_LAND_ARG_LAND_ID = "commands.landDeletion.success.args.landId";

    public static final String EXPAND_LAND_DESCRIPTION = "commands.landExpansion.success.description";
    public static final String EXPAND_LAND_ARG_LAND_ID = "commands.landExpansion.success.args.landId";
    public static final String EXPAND_LAND_ARG_DIRECTION = "commands.landExpansion.success.args.direction";
    public static final String EXPAND_LAND_ARG_ROWS = "commands.landExpansion.success.args.rows";

    public static final String LAND_INFO_DESCRIPTION = "commands.landInfo.success.description";
    public static final String LAND_INFO_ARG_LAND_ID = "commands.landInfo.success.args.landId";

    public static final String LANDS_INFO_DESCRIPTION = "commands.landsInfo.success.description";
    public static final String LANDS_INFO_ARG_PAGE = "commands.landsInfo.success.args.page";
    public static final String LANDS_INFO_ARG_PLAYER_NAME = "commands.landsInfo.success.args.playerName";

    public static final String RENAME_LAND_DESCRIPTION = "commands.landRenaming.success.description";
    public static final String RENAME_LAND_ARG_LAND_ID = "commands.landRenaming.success.args.landId";
    public static final String RENAME_LAND_ARG_NEW_NAME = "commands.landRenaming.success.args.newName";

    public static final String RESTORE_LAND_DESCRIPTION = "commands.landRestore.success.description";
    public static final String RESTORE_LAND_ARG_LAND_ID = "commands.landRestore.success.args.landId";

    public static final String TELEPORT_LAND_DESCRIPTION = "commands.landTeleport.success.description";
    public static final String TELEPORT_LAND_ARG_LAND_ID = "commands.landTeleport.success.args.landId";

    public static final String PREVIEW_LAND_DESCRIPTION = "commands.landPreview.success.description";
    public static final String PREVIEW_LAND_ARG_LAND_ID = "commands.landPreview.success.args.landId";

    public static final String UPDATE_DESCRIPTION_LAND_DESCRIPTION = "commands.landDescription.success.description";
    public static final String UPDATE_DESCRIPTION_LAND_ARG_LAND_ID = "commands.landDescription.success.args.landId";
    public static final String UPDATE_DESCRIPTION_LAND_ARG_NEW_DESCRIPTION = "commands.landDescription.success.args.newDescription";

    public static final String MEMBER_ADD_DESCRIPTION = "commands.memberAddition.success.description";
    public static final String MEMBER_ADD_ARG_LAND_ID = "commands.memberAddition.success.args.landId";
    public static final String MEMBER_ADD_ARG_PLAYER_NAME = "commands.memberAddition.success.args.playerName";
    
    public static final String MEMBER_DEMOTE_DESCRIPTION = "commands.memberDemotion.success.description";
    public static final String MEMBER_DEMOTE_ARG_LAND_ID = "commands.memberDemotion.success.args.landId";
    public static final String MEMBER_DEMOTE_ARG_PLAYER_NAME = "commands.memberDemotion.success.args.playerName";
    
    public static final String MEMBER_PROMOTE_DESCRIPTION = "commands.memberPromotion.success.description";
    public static final String MEMBER_PROMOTE_ARG_LAND_ID = "commands.memberPromotion.success.args.landId";
    public static final String MEMBER_PROMOTE_ARG_PLAYER_NAME = "commands.memberPromotion.success.args.playerName";
    
    public static final String MEMBER_REMOVE_DESCRIPTION = "commands.memberRemoval.success.description";
    public static final String MEMBER_REMOVE_ARG_LAND_ID = "commands.memberRemoval.success.args.landId";
    public static final String MEMBER_REMOVE_ARG_PLAYER_NAME = "commands.memberRemoval.success.args.playerName";
    
    public static final String CONFIRMATION_DESCRIPTION = "commands.confirmation.success.description";
    
    public static final String HELP_DESCRIPTION = "commands.help.success.description";
    public static final String HELP_ARG_PAGE = "commands.help.success.args.page";
    
    public static final String MENU_DESCRIPTION = "commands.menu.success.description";
    
    public static final String RELOAD_DESCRIPTION = "commands.reload.success.description";

    public static final String GET_ALL_LANDS_DESCRIPTION = "commands.getAllLands.success.description";
    public static final String GET_ALL_LANDS_ARG_PAGE = "commands.getAllLands.success.args.page";

    public static final String TOGGLE_FLAG_DESCRIPTION = "commands.flagToggle.success.description";
    public static final String TOGGLE_FLAG_ARG_LAND_ID = "commands.flagToggle.success.args.landId";
    public static final String TOGGLE_FLAG_ARG_FLAG = "commands.flagToggle.success.args.flag";
    
}
