package co.usecase.room;

import co.model.membership.CommunityRole;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.room.Room;
import co.model.room.RoomMembership;
import co.model.room.RoomMembershipStatus;
import co.model.room.RoomStatus;
import co.model.room.RoomType;
import co.model.room.exception.RoomAccessDeniedException;
import co.model.room.gateways.RoomMembershipRepository;
import co.model.room.gateways.RoomRepository;
import org.junit.jupiter.api.Test;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class SubscribeToRoomEventsUseCaseTest {

    private final RoomRepository roomRepository = mock(RoomRepository.class);
    private final RoomMembershipRepository roomMembershipRepository = mock(RoomMembershipRepository.class);
    private final SubscribeToRoomEventsUseCase useCase = new SubscribeToRoomEventsUseCase(
            roomRepository,
            roomMembershipRepository
    );

    private final UUID roomId = UUID.randomUUID();
    private final UUID userId = UUID.randomUUID();
    private final UUID communityId = UUID.randomUUID();

    @Test
    void allowsActiveMemberOfTheRoomCommunityToSubscribe() {
        when(roomRepository.findById(roomId)).thenReturn(activePrivateRoom());
        when(roomMembershipRepository.findByRoomIdAndUserId(roomId, userId))
                .thenReturn(roomMembership(RoomMembershipStatus.ACTIVE, communityId, MembershipStatus.ACTIVE));

        assertDoesNotThrow(() -> useCase.execute(roomId, userId));
    }

    @Test
    void rejectsPendingRoomInvitation() {
        when(roomRepository.findById(roomId)).thenReturn(activePrivateRoom());
        when(roomMembershipRepository.findByRoomIdAndUserId(roomId, userId))
                .thenReturn(roomMembership(RoomMembershipStatus.PENDING, communityId, MembershipStatus.ACTIVE));

        assertThrows(RoomAccessDeniedException.class, () -> useCase.execute(roomId, userId));
    }

    @Test
    void rejectsMembershipFromAnotherCommunity() {
        when(roomRepository.findById(roomId)).thenReturn(activePrivateRoom());
        when(roomMembershipRepository.findByRoomIdAndUserId(roomId, userId))
                .thenReturn(roomMembership(RoomMembershipStatus.ACTIVE, UUID.randomUUID(), MembershipStatus.ACTIVE));

        assertThrows(RoomAccessDeniedException.class, () -> useCase.execute(roomId, userId));
    }

    private Room activePrivateRoom() {
        return Room.restore(roomId, communityId, "private", null, UUID.randomUUID(), RoomType.PRIVATE,
                RoomStatus.ACTIVE);
    }

    private RoomMembership roomMembership(
            RoomMembershipStatus roomStatus,
            UUID membershipCommunityId,
            MembershipStatus communityMembershipStatus
    ) {
        Membership membership = Membership.create(userId, membershipCommunityId, CommunityRole.MEMBER,
                communityMembershipStatus);
        return RoomMembership.restore(UUID.randomUUID(), roomId, membership, roomStatus, null, null, null);
    }
}
