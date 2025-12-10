package io.github.hugo1307.landguard.utils;

import lombok.AccessLevel;
import lombok.NoArgsConstructor;

@NoArgsConstructor(access = AccessLevel.PRIVATE)
public final class PluginPermissions {

    public static final String ADD_GROUP_PERMISSION = "landguard.permissions.add";
    public static final String REMOVE_GROUP_PERMISSION = "landguard.permissions.remove";
    public static final String GROUP_PERMISSION_ACCESS = "landguard.permissions.access";
    public static final String CANCEL_LAND_CREATION = "landguard.cancel";
    public static final String CREATE_LAND = "landguard.land.create";
    public static final String DELETE_LAND = "landguard.land.delete";
    public static final String EXPAND_LAND = "landguard.land.expand";
    public static final String GET_LAND_INFORMATION = "landguard.land.info";
    public static final String GET_PLAYER_LANDS = "landguard.land.player.info";
    public static final String GET_ACCESSIBLE_LANDS = "landguard.land.info.all";
    public static final String RENAME_LAND = "landguard.land.rename";
    public static final String RESTORE_LAND = "landguard.land.restore";
    public static final String TELEPORT_TO_LAND = "landguard.land.teleport";
    public static final String UPDATE_LAND_DESCRIPTION = "landguard.land.description";
    public static final String PREVIEW_LAND = "landguard.land.preview";
    public static final String ADD_MEMBER = "landguard.members.add";
    public static final String DEMOTE_MEMBER = "landguard.members.demote";
    public static final String PROMOTE_MEMBER = "landguard.members.promote";
    public static final String REMOVE_MEMBER = "landguard.members.remove";
    public static final String PLUGIN_HELP = "landguard.help";
    public static final String CONFIRM_OPERATION = "landguard.confirm";
    public static final String GET_ALL_LANDS = "landguard.admin.land.all";
    public static final String DELETE_ANY_LAND = "landguard.admin.land.delete";
    public static final String PREVIEW_ANY_LAND = "landguard.admin.land.preview";
    public static final String RESTORE_ANY_LAND = "landguard.admin.land.restore";
    public static final String RELOAD_CONFIG = "landguard.admin.reload";
    public static final String TOGGLE_FLAG = "landguard.flags.toggle";
    public static final String FLAG_ACCESS = "landguard.flags.access";
    public static final String USE_GUIS = "landguard.gui.use";
    public static final String ACCESS_GROUPS_GUI = "landguard.gui.access_group";
    public static final String FLAGS_GUI = "landguard.gui.flags";
    public static final String LAND_GUI = "landguard.gui.land";
    public static final String LANDS_GUI = "landguard.gui.lands";
    public static final String MEMBERS_GUI = "landguard.gui.members";
    public static final String PERMISSIONS_GUI = "landguard.gui.permissions";

    /**
     * Composes a permission string by appending the element to the base permission.
     *
     * @param basePermission the base permission string
     * @param element        the element to append
     * @return the composed permission string
     */
    public static String getComposedPermission(String basePermission, String element) {
        return basePermission + "." + element;
    }

}
