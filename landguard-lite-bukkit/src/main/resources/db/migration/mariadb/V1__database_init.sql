CREATE TABLE access_groups
(
    id           BIGINT AUTO_INCREMENT NOT NULL,
    name         VARCHAR(255) NOT NULL,
    access_level INT          NOT NULL,
    land_id      BIGINT NULL,
    CONSTRAINT pk_access_groups PRIMARY KEY (id)
);

CREATE TABLE access_groups_permissions
(
    access_group_id BIGINT NOT NULL,
    permission      VARCHAR(255) NULL
);

CREATE TABLE lands
(
    id              BIGINT AUTO_INCREMENT NOT NULL,
    cloud_id        BINARY(16)            NULL,
    name            VARCHAR(255) NOT NULL,
    `description`   VARCHAR(255) NOT NULL,
    owner           BINARY(16)            NOT NULL,
    min_position_id BIGINT NULL,
    max_position_id BIGINT NULL,
    created_at      datetime NULL,
    updated_at      datetime NULL,
    CONSTRAINT pk_lands PRIMARY KEY (id)
);

CREATE TABLE members
(
    id              BIGINT AUTO_INCREMENT NOT NULL,
    access_group_id BIGINT NULL,
    player          BINARY(16)            NULL,
    last_known_name VARCHAR(255) NULL,
    since           datetime NULL,
    land_id         BIGINT NULL,
    CONSTRAINT pk_members PRIMARY KEY (id)
);

CREATE TABLE positions
(
    id    BIGINT AUTO_INCREMENT NOT NULL,
    world VARCHAR(64) NOT NULL,
    x DOUBLE NULL,
    y DOUBLE NULL,
    z DOUBLE NULL,
    CONSTRAINT pk_positions PRIMARY KEY (id)
);

CREATE TABLE protection_flags
(
    id      BIGINT AUTO_INCREMENT NOT NULL,
    flag    VARCHAR(255) NOT NULL,
    enabled BIT(1)       NOT NULL,
    land_id BIGINT NULL,
    CONSTRAINT pk_protection_flags PRIMARY KEY (id)
);

ALTER TABLE lands
    ADD CONSTRAINT uc_lands_cloud UNIQUE (cloud_id);

ALTER TABLE lands
    ADD CONSTRAINT uc_lands_max_position UNIQUE (max_position_id);

ALTER TABLE lands
    ADD CONSTRAINT uc_lands_min_position UNIQUE (min_position_id);

ALTER TABLE access_groups
    ADD CONSTRAINT FK_ACCESS_GROUPS_ON_LAND FOREIGN KEY (land_id) REFERENCES lands (id);

ALTER TABLE lands
    ADD CONSTRAINT FK_LANDS_ON_MAX_POSITION FOREIGN KEY (max_position_id) REFERENCES positions (id);

ALTER TABLE lands
    ADD CONSTRAINT FK_LANDS_ON_MIN_POSITION FOREIGN KEY (min_position_id) REFERENCES positions (id);

ALTER TABLE members
    ADD CONSTRAINT FK_MEMBERS_ON_ACCESS_GROUP FOREIGN KEY (access_group_id) REFERENCES access_groups (id);

ALTER TABLE members
    ADD CONSTRAINT FK_MEMBERS_ON_LAND FOREIGN KEY (land_id) REFERENCES lands (id);

ALTER TABLE protection_flags
    ADD CONSTRAINT FK_PROTECTION_FLAGS_ON_LAND FOREIGN KEY (land_id) REFERENCES lands (id);

ALTER TABLE access_groups_permissions
    ADD CONSTRAINT fk_access_groups_permissions_on_access_group_model FOREIGN KEY (access_group_id) REFERENCES access_groups (id);