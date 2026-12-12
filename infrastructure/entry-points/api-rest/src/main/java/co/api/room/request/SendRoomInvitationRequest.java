package co.api.room.request;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SendRoomInvitationRequest(@NotNull UUID userId) {
}
