package co.usecase.room;

import co.model.membership.gateways.MembershipRepository;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.room.Room;
import co.model.room.RoomMembership;
import co.model.room.RoomMembershipStatus;
import co.model.room.RoomStatus;
import co.model.room.RoomType;
import co.model.room.exception.RoomAccessDeniedException;
import co.model.room.exception.RoomMembershipConflictException;
import co.model.room.exception.RoomNotFoundException;
import co.model.room.exception.RoomUnavailableException;
import co.model.room.gateways.RoomMembershipRepository;
import co.model.room.gateways.RoomRepository;
import co.model.exception.InvalidFieldException;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class SendRequestJoinUseCase {

    private final RoomRepository roomRepository;
    private final MembershipRepository membershipRepository;
    private final RoomMembershipRepository roomMembershipRepository;

    public RoomMembership execute(UUID roomId, UUID invitedUserId, UUID inviterUserId) {
        Room room = roomRepository.findById(roomId);
        if (room == null) {
            throw new RoomNotFoundException(roomId);
        }

        if (room.getStatus() != RoomStatus.ACTIVE) {
            throw new RoomUnavailableException();
        }

        if (room.getType() != RoomType.PRIVATE) {
            throw new InvalidFieldException("Invitations are only available for private rooms");
        }

        if (!room.getUserId().equals(inviterUserId)) {
            throw new RoomAccessDeniedException("Only the room owner can invite users");
        }

        if (invitedUserId.equals(inviterUserId)) {
            throw new InvalidFieldException("The room owner cannot invite themself");
        }

        requireActiveCommunityMember(inviterUserId, room.getCommunityId());
        Membership invitedUserMembership = requireActiveCommunityMember(invitedUserId, room.getCommunityId());

        RoomMembership existing = roomMembershipRepository.findByRoomIdAndUserId(roomId, invitedUserId);
        if (existing == null) {
            return roomMembershipRepository.save(RoomMembership.invite(roomId, invitedUserMembership));
        }

        if (existing.getStatus() == RoomMembershipStatus.PENDING) {
            return existing;
        }

        if (existing.getStatus() == RoomMembershipStatus.ACTIVE) {
            throw new RoomMembershipConflictException("User is already a member of this room");
        }

        return roomMembershipRepository.save(existing.inviteAgain());
    }

    private Membership requireActiveCommunityMember(UUID userId, UUID communityId) {
        Membership membership = membershipRepository.findByUserIdAndCommunityId(userId, communityId);
        if (membership == null || membership.getStatus() != MembershipStatus.ACTIVE) {
            throw new RoomAccessDeniedException("Active community membership is required");
        }
        return membership;
    }
}
