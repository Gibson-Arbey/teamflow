package co.api.room.mapper;

import co.api.room.response.RoomMembershipResponse;
import co.model.room.RoomMembership;

public final class RoomMembershipResponseMapper {

    private RoomMembershipResponseMapper() {
    }

    public static RoomMembershipResponse toResponse(RoomMembership membership) {
        return new RoomMembershipResponse(
                membership.getId(),
                membership.getRoomId(),
                membership.getUserId(),
                membership.getStatus(),
                membership.getJoinedAt(),
                membership.getLeftAt()
        );
    }
}
