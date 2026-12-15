package co.usecase.room;

import co.model.membership.MembershipStatus;
import co.model.membership.Membership;
import co.model.room.Room;
import co.model.room.RoomMembership;
import co.model.room.RoomMembershipStatus;
import co.model.room.RoomStatus;
import co.model.room.exception.RoomAccessDeniedException;
import co.model.room.exception.RoomNotFoundException;
import co.model.room.exception.RoomUnavailableException;
import co.model.room.gateways.RoomMembershipRepository;
import co.model.room.gateways.RoomRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class SubscribeToRoomEventsUseCase {

    private final RoomRepository roomRepository;
    private final RoomMembershipRepository roomMembershipRepository;

    public void execute(UUID roomId, UUID userId) {
        Room room = roomRepository.findById(roomId);
        if (room == null) {
            throw new RoomNotFoundException(roomId);
        }

        if (room.getStatus() != RoomStatus.ACTIVE) {
            throw new RoomUnavailableException();
        }

        RoomMembership roomMembership = roomMembershipRepository.findByRoomIdAndUserId(roomId, userId);
        Membership membership = roomMembership == null ? null : roomMembership.getMembership();
        if (roomMembership == null
                || roomMembership.getStatus() != RoomMembershipStatus.ACTIVE
                || membership == null
                || membership.getStatus() != MembershipStatus.ACTIVE
                || !room.getCommunityId().equals(membership.getCommunityId())) {
            throw new RoomAccessDeniedException("Active membership in this room is required");
        }
    }
}
