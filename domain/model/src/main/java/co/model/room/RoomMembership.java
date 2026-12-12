package co.model.room;

import co.model.membership.Membership;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.UUID;

@Getter
public class RoomMembership {

    private final UUID id;
    private final UUID roomId;
    private final Membership membership;
    private final RoomMembershipStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime joinedAt;
    private final LocalDateTime leftAt;

    private RoomMembership(
            UUID id,
            UUID roomId,
            Membership membership,
            RoomMembershipStatus status,
            LocalDateTime createdAt,
            LocalDateTime joinedAt,
            LocalDateTime leftAt
    ) {
        this.id = id;
        this.roomId = roomId;
        this.membership = membership;
        this.status = status;
        this.createdAt = createdAt;
        this.joinedAt = joinedAt;
        this.leftAt = leftAt;
    }

    public static RoomMembership create(UUID roomId, Membership membership) {
        LocalDateTime now = LocalDateTime.now();
        return new RoomMembership(
                UUID.randomUUID(),
                roomId,
                membership,
                RoomMembershipStatus.ACTIVE,
                now,
                now,
                null
        );
    }

    public static RoomMembership invite(UUID roomId, Membership membership) {
        return new RoomMembership(
                UUID.randomUUID(),
                roomId,
                membership,
                RoomMembershipStatus.PENDING,
                LocalDateTime.now(),
                null,
                null
        );
    }

    public static RoomMembership restore(
            UUID id,
            UUID roomId,
            Membership membership,
            RoomMembershipStatus status,
            LocalDateTime createdAt,
            LocalDateTime joinedAt,
            LocalDateTime leftAt
    ) {
        return new RoomMembership(id, roomId, membership, status, createdAt, joinedAt, leftAt);
    }

    public RoomMembership leave() {
        if (status == RoomMembershipStatus.LEFT) {
            return this;
        }
        return new RoomMembership(
                id,
                roomId,
                membership,
                RoomMembershipStatus.LEFT,
                createdAt,
                joinedAt,
                LocalDateTime.now()
        );
    }

    public RoomMembership rejoin() {
        if (status != RoomMembershipStatus.LEFT) {
            return this;
        }
        LocalDateTime now = LocalDateTime.now();
        return new RoomMembership(
                id,
                roomId,
                membership,
                RoomMembershipStatus.ACTIVE,
                now,
                now,
                null
        );
    }

    public RoomMembership acceptInvitation() {
        if (status != RoomMembershipStatus.PENDING) {
            return this;
        }
        return new RoomMembership(
                id,
                roomId,
                membership,
                RoomMembershipStatus.ACTIVE,
                createdAt,
                LocalDateTime.now(),
                null
        );
    }

    public RoomMembership inviteAgain() {
        if (status != RoomMembershipStatus.LEFT) {
            return this;
        }
        return new RoomMembership(
                id,
                roomId,
                membership,
                RoomMembershipStatus.PENDING,
                LocalDateTime.now(),
                null,
                null
        );
    }
}
