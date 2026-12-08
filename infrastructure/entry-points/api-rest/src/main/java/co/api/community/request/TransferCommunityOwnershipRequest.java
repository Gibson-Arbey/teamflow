package co.api.community.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record TransferCommunityOwnershipRequest(@NotNull UUID userId) {
}
