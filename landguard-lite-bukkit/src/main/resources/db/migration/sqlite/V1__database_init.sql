create table access_groups
(
    id           integer
        primary key,
    access_level integer      not null,
    name         varchar(255) not null,
    land_id      bigint
);

create table access_groups_permissions
(
    access_group_id bigint not null,
    permission      varchar(255),
    check (permission in
           ('BREAK_BLOCKS', 'PLACE_BLOCKS', 'INTERACT', 'DAMAGE_FRIENDLY_MOBS', 'DAMAGE_HOSTILE_MOBS', 'ENTER',
            'IGNITE', 'CHEST_ACCESS', 'RIDE', 'VEHICLE_DESTROY', 'VEHICLE_USE', 'BED_USE', 'ITEM_PICKUP', 'FERTILIZE',
            'TELEPORT', 'MANAGE_MEMBERS', 'MANAGE_ROLES', 'MANAGE_PERMISSIONS', 'MANAGE_FLAGS', 'EXPAND', 'RENAME',
            'UPDATE_DESCRIPTION', 'DELETE'))
);

create table lands
(
    id              integer
        primary key,
    cloud_id        blob
        unique,
    created_at      timestamp,
    description     varchar(255) not null,
    name            varchar(255) not null,
    owner           blob         not null,
    updated_at      timestamp,
    max_position_id bigint
        unique,
    min_position_id bigint
        unique
);

create table members
(
    id              integer
        primary key,
    last_known_name varchar(255),
    player          blob,
    since           timestamp,
    access_group_id bigint,
    land_id         bigint
);

create table positions
(
    id    integer
        primary key,
    world varchar(64) not null,
    x     float,
    y     float,
    z     float
);

create table protection_flags
(
    id      integer
        primary key,
    enabled boolean      not null,
    flag    varchar(255) not null,
    land_id bigint,
    check (flag in
           ('BLOCK_BREAK', 'BLOCK_PLACE', 'INTERACT', 'DAMAGE_FRIENDLY_MOBS', 'DAMAGE_HOSTILE_MOBS', 'RECEIVE_DAMAGE',
            'MOB_SPAWNING', 'TNT_EXPLOSIONS', 'CREEPER_EXPLOSIONS', 'OTHER_EXPLOSIONS', 'ENTER', 'IGNITE',
            'FIRE_SPREADING', 'BLOCK_SPREADING', 'WATER_FLOW', 'LAVA_FLOW', 'PVP', 'CHEST_ACCESS', 'PISTON_USE',
            'LEAVE_DECAY', 'RIDE', 'VEHICLE_PLACE', 'VEHICLE_DESTROY', 'VEHICLE_USE', 'BED_USE', 'ITEM_PICKUP',
            'FERTILIZE'))
);
