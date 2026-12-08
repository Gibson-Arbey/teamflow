package co.api.community.request;

import co.model.membership.MembershipStatus;
import jakarta.validation.constraints.NotNull;

public record ModerateCommunityMemberRequest(@NotNull MembershipStatus status) {
}
