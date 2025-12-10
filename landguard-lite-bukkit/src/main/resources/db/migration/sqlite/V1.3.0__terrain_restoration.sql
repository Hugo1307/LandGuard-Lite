-- Step 1: Rename the old table
ALTER TABLE access_groups_permissions RENAME TO access_groups_permissions_old;

-- Step 2: Create the new table with the updated CHECK constraint
CREATE TABLE access_groups_permissions
(
    access_group_id BIGINT NOT NULL,
    permission      VARCHAR(255),
    CHECK (permission IN (
                          'BREAK_BLOCKS', 'PLACE_BLOCKS', 'INTERACT', 'DAMAGE_FRIENDLY_MOBS', 'DAMAGE_HOSTILE_MOBS', 'ENTER',
                          'IGNITE', 'CHEST_ACCESS', 'RIDE', 'VEHICLE_DESTROY', 'VEHICLE_USE', 'BED_USE', 'ITEM_PICKUP', 'FERTILIZE',
                          'TELEPORT', 'MANAGE_MEMBERS', 'MANAGE_ROLES', 'MANAGE_PERMISSIONS', 'MANAGE_FLAGS', 'EXPAND', 'RENAME',
                          'UPDATE_DESCRIPTION', 'DELETE', 'RESTORE'
        ))
);

-- Step 3: Copy all data from old to new table
INSERT INTO access_groups_permissions (access_group_id, permission)
SELECT access_group_id, permission
FROM access_groups_permissions_old;

-- Step 4: Drop the old table
DROP TABLE access_groups_permissions_old;