package co.usecase.room;

import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.membership.gateways.MembershipRepository;
import co.model.room.Room;
import co.model.room.RoomMembership;
import co.model.room.RoomMembershipStatus;
import co.model.room.RoomStatus;
import co.model.room.RoomType;
import co.model.room.exception.RoomAccessDeniedException;
import co.model.room.exception.RoomNotFoundException;
import co.model.room.exception.RoomUnavailableException;
import co.model.room.gateways.RoomMembershipRepository;
import co.model.room.gateways.RoomRepository;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class JoinRoomUseCase {

    private final RoomRepository roomRepository;
    private final MembershipRepository membershipRepository;
    private final RoomMembershipRepository roomMembershipRepository;

    public RoomMembership execute(UUID roomId, UUID userId) {
        Room room = roomRepository.findById(roomId);
        if (room == null) {
            throw new RoomNotFoundException(roomId);
        }

        Membership membership = membershipRepository.findByUserIdAndCommunityId(
                userId,
                room.getCommunityId()
        );
        if (membership == null || membership.getStatus() != MembershipStatus.ACTIVE) {
            throw new RoomAccessDeniedException();
        }

        if (room.getStatus() != RoomStatus.ACTIVE) {
            throw new RoomUnavailableException();
        }

        if (room.getType() == RoomType.PRIVATE && !room.getUserId().equals(userId)) {
            throw new RoomAccessDeniedException();
        }

        RoomMembership existingMembership = roomMembershipRepository.findByRoomIdAndUserId(roomId, userId);
        if (existingMembership == null) {
            return roomMembershipRepository.save(RoomMembership.create(roomId, userId));
        }

        if (existingMembership.getStatus() == RoomMembershipStatus.LEFT) {
            return roomMembershipRepository.save(existingMembership.rejoin());
        }

        return existingMembership;
    }
}
