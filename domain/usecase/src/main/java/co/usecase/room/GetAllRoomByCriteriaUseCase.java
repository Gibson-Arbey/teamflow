package co.usecase.room;

import co.model.membership.gateways.MembershipRepository;
import co.model.room.Room;
import co.model.room.gateways.RoomRepository;
import co.usecase.room.criteria.RoomCriteria;
import lombok.RequiredArgsConstructor;

import java.util.List;
import java.util.UUID;

@RequiredArgsConstructor
public class GetAllRoomByCriteriaUseCase {

    private final RoomRepository roomRepository;
    private final MembershipRepository membershipRepository;

    public List<Room> execute(UUID userId, UUID communityId, String name, String status) {
        if (!isUserMemberOfCommunity(userId, communityId)) {
            throw new IllegalArgumentException("User is not a member of the specified community");
        }
        RoomCriteria criteria = new RoomCriteria(communityId, name, status);
        return roomRepository.getAllByCriteria(criteria.communityId(), criteria.name(), criteria.status());
    }

    private boolean isUserMemberOfCommunity(UUID userId, UUID communityId) {
        return membershipRepository.existsByUserIdAndCommunityId(userId, communityId);
    }
}
