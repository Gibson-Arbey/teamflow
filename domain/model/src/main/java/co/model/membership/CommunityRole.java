package co.model.membership;

public enum CommunityRole {
    OWNER,
    MEMBER,
    MODERATOR,
    ADMIN;

    public boolean canUpdateCommunity() {
        return this == OWNER || this == ADMIN;
    }

    public boolean canReviewMembershipRequests() {
        return this == OWNER || this == ADMIN;
    }

    public boolean canModerate(CommunityRole targetRole) {
        if (targetRole == null || targetRole == OWNER) {
            return false;
        }
        return switch (this) {
            case OWNER -> true;
            case ADMIN -> targetRole == MODERATOR || targetRole == MEMBER;
            case MODERATOR -> targetRole == MEMBER;
            case MEMBER -> false;
        };
    }

    public boolean canAssignRole(CommunityRole currentTargetRole, CommunityRole requestedRole) {
        if (currentTargetRole == null || requestedRole == null
                || currentTargetRole == OWNER || requestedRole == OWNER) {
            return false;
        }
        return switch (this) {
            case OWNER -> true;
            case ADMIN -> (currentTargetRole == MODERATOR || currentTargetRole == MEMBER)
                    && (requestedRole == MODERATOR || requestedRole == MEMBER);
            case MODERATOR, MEMBER -> false;
        };
    }
}
