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
            throw new RoomAccessDeniedException("You are not allowed to join this room");
        }

        if (room.getStatus() != RoomStatus.ACTIVE) {
            throw new RoomUnavailableException();
        }

        RoomMembership existingMembership = roomMembershipRepository.findByRoomIdAndUserId(roomId, userId);

        if (room.getType() == RoomType.PRIVATE) {
            if (existingMembership == null) {
                if (!room.getUserId().equals(userId)) {
                    throw new RoomAccessDeniedException("An invitation is required to join this private room");
                }
                return roomMembershipRepository.save(RoomMembership.create(roomId, membership));
            }

            if (existingMembership.getStatus() == RoomMembershipStatus.PENDING) {
                return roomMembershipRepository.save(existingMembership.acceptInvitation());
            }

            if (existingMembership.getStatus() == RoomMembershipStatus.LEFT
                    && !room.getUserId().equals(userId)) {
                throw new RoomAccessDeniedException("A new invitation is required to rejoin this private room");
            }
        }

        if (existingMembership == null) {
            return roomMembershipRepository.save(RoomMembership.create(roomId, membership));
        }

        if (existingMembership.getStatus() == RoomMembershipStatus.LEFT) {
            return roomMembershipRepository.save(existingMembership.rejoin());
        }

        return existingMembership;
    }
}
