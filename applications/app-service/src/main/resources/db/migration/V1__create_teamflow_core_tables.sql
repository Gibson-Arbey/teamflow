CREATE TABLE IF NOT EXISTS users (
    user_id UUID PRIMARY KEY,
    user_username VARCHAR(255) NOT NULL,
    user_email VARCHAR(255) NOT NULL UNIQUE,
    user_password VARCHAR(255) NOT NULL,
    user_status VARCHAR(32) NOT NULL,
    user_image VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS communities (
    comm_id UUID PRIMARY KEY,
    comm_name VARCHAR(255) NOT NULL,
    comm_description VARCHAR(255) NOT NULL,
    comm_visibility VARCHAR(32) NOT NULL,
    comm_createdat TIMESTAMP NOT NULL,
    comm_updatedat TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS memberships (
    memb_id UUID PRIMARY KEY,
    user_id UUID NOT NULL REFERENCES users (user_id),
    comm_id UUID NOT NULL REFERENCES communities (comm_id),
    memb_role VARCHAR(32) NOT NULL,
    memb_status VARCHAR(32) NOT NULL,
    memb_joinedat TIMESTAMP NOT NULL,
    CONSTRAINT uk_memberships_user_community UNIQUE (user_id, comm_id)
);

CREATE INDEX IF NOT EXISTS idx_communities_visibility_created
    ON communities (comm_visibility, comm_createdat DESC);
