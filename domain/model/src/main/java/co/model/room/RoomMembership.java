package co.model.room;

import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class RoomMembership {

    private final UUID id;
    private final UUID roomId;
    private final UUID userId;
    private final RoomMembershipStatus status;
    private final LocalDateTime joinedAt;
    private final LocalDateTime leftAt;

    private RoomMembership(
            UUID id,
            UUID roomId,
            UUID userId,
            RoomMembershipStatus status,
            LocalDateTime joinedAt,
            LocalDateTime leftAt
    ) {
        this.id = id;
        this.roomId = roomId;
        this.userId = userId;
        this.status = status;
        this.joinedAt = joinedAt;
        this.leftAt = leftAt;
    }

    public static RoomMembership create(UUID roomId, UUID userId) {
        return new RoomMembership(
                UUID.randomUUID(),
                roomId,
                userId,
                RoomMembershipStatus.ACTIVE,
                LocalDateTime.now(),
                null
        );
    }

    public static RoomMembership restore(
            UUID id,
            UUID roomId,
            UUID userId,
            RoomMembershipStatus status,
            LocalDateTime joinedAt,
            LocalDateTime leftAt
    ) {
        return new RoomMembership(id, roomId, userId, status, joinedAt, leftAt);
    }

    public RoomMembership leave() {
        if (status == RoomMembershipStatus.LEFT) {
            return this;
        }
        return new RoomMembership(id, roomId, userId, RoomMembershipStatus.LEFT, joinedAt, LocalDateTime.now());
    }

    public RoomMembership rejoin() {
        if (status == RoomMembershipStatus.ACTIVE) {
            return this;
        }
        return new RoomMembership(
                id,
                roomId,
                userId,
                RoomMembershipStatus.ACTIVE,
                LocalDateTime.now(),
                null
        );
    }
}
