package co.usecase.room;

import co.model.membership.gateways.MembershipRepository;
import co.model.room.Room;
import co.model.room.RoomType;
import co.model.room.gateways.RoomRepository;
import co.usecase.room.command.CreateRoomCommand;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class CreateRoomUseCase {

    private final RoomRepository roomRepository;
    private final MembershipRepository membershipRepository;

    public Room execute(CreateRoomCommand command, UUID userId) {
        if(!isUserMemberOfCommunity(userId, command.communityId())) {
            throw new IllegalArgumentException("User is not a member of the community");
        }
        Room room = Room.create(
                command.communityId(),
                command.name(),
                command.description(),
                userId,
                RoomType.valueOf(command.roomType())
        );
        return roomRepository.save(room);
    }

    private boolean isUserMemberOfCommunity(UUID userId, UUID communityId) {
        return membershipRepository.existsByUserIdAndCommunityId(userId, communityId);
    }
}
