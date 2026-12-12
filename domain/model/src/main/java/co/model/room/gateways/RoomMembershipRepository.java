package co.model.room.gateways;

import co.model.room.RoomMembership;

import java.util.UUID;

public interface RoomMembershipRepository {

    RoomMembership findByRoomIdAndUserId(UUID roomId, UUID userId);

    RoomMembership save(RoomMembership membership);
}
