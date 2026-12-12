package co.usecase.room;

import co.model.room.RoomMembership;
import co.model.room.RoomMembershipStatus;
import co.model.room.gateways.RoomMembershipRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class LeaveRoomUseCase {

    private final RoomMembershipRepository roomMembershipRepository;

    public void execute(UUID roomId, UUID userId) {
        RoomMembership membership = roomMembershipRepository.findByRoomIdAndUserId(roomId, userId);
        if (membership != null && membership.getStatus() == RoomMembershipStatus.ACTIVE) {
            roomMembershipRepository.save(membership.leave());
        }
    }
}
