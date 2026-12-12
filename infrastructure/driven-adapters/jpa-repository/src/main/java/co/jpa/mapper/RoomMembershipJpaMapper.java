package co.jpa.mapper;

import co.jpa.entity.RoomJpaEntity;
import co.jpa.entity.RoomMembershipJpaEntity;
import co.jpa.entity.UserJpaEntity;
import co.model.room.RoomMembership;

public final class RoomMembershipJpaMapper {

    private RoomMembershipJpaMapper() {
    }

    public static RoomMembership toDomain(RoomMembershipJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return RoomMembership.restore(
                entity.getId(),
                entity.getRoom().getId(),
                entity.getUser().getId(),
                entity.getStatus(),
                entity.getJoinedAt(),
                entity.getLeftAt()
        );
    }

    public static RoomMembershipJpaEntity toEntity(RoomMembership membership) {
        if (membership == null) {
            return null;
        }

        return RoomMembershipJpaEntity.builder()
                .id(membership.getId())
                .room(RoomJpaEntity.builder().id(membership.getRoomId()).build())
                .user(UserJpaEntity.builder().id(membership.getUserId()).build())
                .status(membership.getStatus())
                .joinedAt(membership.getJoinedAt())
                .leftAt(membership.getLeftAt())
                .build();
    }
}
