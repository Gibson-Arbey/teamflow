CREATE TABLE IF NOT EXISTS rooms (
    room_id UUID PRIMARY KEY,
    comm_id UUID NOT NULL REFERENCES communities (comm_id),
    user_id UUID NOT NULL REFERENCES users (user_id),
    room_name VARCHAR(255) NOT NULL,
    room_description VARCHAR(255),
    room_type VARCHAR(32) NOT NULL,
    room_status VARCHAR(32) NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_rooms_community_status
    ON rooms (comm_id, room_status);

CREATE TABLE IF NOT EXISTS room_memberships (
    rmemb_id UUID PRIMARY KEY,
    room_id UUID NOT NULL REFERENCES rooms (room_id),
    memb_id UUID NOT NULL REFERENCES memberships (memb_id),
    rmemb_status VARCHAR(32) NOT NULL,
    rmemb_createdat TIMESTAMP NOT NULL,
    rmemb_joinedat TIMESTAMP,
    rmemb_leftat TIMESTAMP,
    CONSTRAINT uk_room_memberships_room_membership UNIQUE (room_id, memb_id)
);

CREATE INDEX IF NOT EXISTS idx_room_memberships_room_status
    ON room_memberships (room_id, rmemb_status);
