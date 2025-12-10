package io.github.hugo1307.landguard.services.economy;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum EconomyOperation {

    CREATE_LAND("costs.create", "onCreate"),
    CREATE_LAND_BLOCK("costs.create", "perBlock"),
    DELETE_LAND("costs.delete", "onDelete"),
    EXPAND_LAND("costs.expand", "onExpand"),
    EXPAND_LAND_BLOCK("costs.expand", "perBlock"),
    RENAME_LAND("costs.rename", "onRename"),
    UPDATE_LAND_DESCRIPTION("costs.description", "onUpdate"),
    ADD_MEMBER("costs.members.add", "cost"),
    REMOVE_MEMBER("costs.members.remove", "cost"),
    PROMOTE_MEMBER("costs.members.promote", "cost"),
    DEMOTE_MEMBER("costs.members.demote", "cost"),
    ADD_GROUP_PERMISSION("costs.groups.add", "cost"),
    REMOVE_GROUP_PERMISSION("costs.groups.remove", "cost"),
    TOGGLE_PROTECTION_FLAG("costs.flags", "onFlagToggle"),
    TELEPORT_TO_LAND("costs.teleport", "cost"),
    RESTORE_LAND("costs.restore", "cost");

    private final String parentConfigPath;
    private final String configItem;

    public String getEnabledPath() {
        return parentConfigPath + ".enabled";
    }

    /**
     * Returns the full path of the configuration item.
     *
     * @return the full path of the configuration item.
     */
    public String getFullPath() {
        return parentConfigPath + "." + configItem;
    }

}
