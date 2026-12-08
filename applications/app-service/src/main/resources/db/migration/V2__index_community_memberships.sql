CREATE INDEX IF NOT EXISTS idx_memberships_community_status_joined
    ON memberships (comm_id, memb_status, memb_joinedat ASC);
