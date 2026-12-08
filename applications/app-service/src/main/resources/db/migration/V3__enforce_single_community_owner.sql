CREATE UNIQUE INDEX IF NOT EXISTS uk_memberships_one_owner_per_community
    ON memberships (comm_id)
    WHERE memb_role = 'OWNER';
