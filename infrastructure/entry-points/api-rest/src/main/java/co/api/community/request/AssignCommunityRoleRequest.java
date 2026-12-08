package co.api.community.request;

import co.model.membership.CommunityRole;
import jakarta.validation.constraints.NotNull;

public record AssignCommunityRoleRequest(@NotNull CommunityRole role) {
}
