package co.jpa.mapper;

import co.jpa.entity.RoomJpaEntity;
import co.jpa.entity.RoomMembershipJpaEntity;
import co.jpa.entity.MembershipJpaEntity;
import co.jpa.mapper.MembershipJpaMapper;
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
                MembershipJpaMapper.toDomain(entity.getMembership()),
                entity.getStatus(),
                entity.getCreatedAt(),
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
                .membership(MembershipJpaEntity.builder().id(membership.getMembership().getId()).build())
                .status(membership.getStatus())
                .createdAt(membership.getCreatedAt())
                .joinedAt(membership.getJoinedAt())
                .leftAt(membership.getLeftAt())
                .build();
    }
}
