package co.jpa.adapter;

import co.jpa.mapper.RoomMembershipJpaMapper;
import co.jpa.repository.RoomMembershipJpaRepository;
import co.model.exception.PersistenceConflictException;
import co.model.room.RoomMembership;
import co.model.room.gateways.RoomMembershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RoomMembershipJpaAdapter implements RoomMembershipRepository {

    private final RoomMembershipJpaRepository roomMembershipJpaRepository;

    @Override
    public RoomMembership findByRoomIdAndUserId(UUID roomId, UUID userId) {
        return RoomMembershipJpaMapper.toDomain(
                roomMembershipJpaRepository.findByRoom_IdAndMembership_User_Id(roomId, userId)
        );
    }

    @Override
    @Transactional
    public RoomMembership save(RoomMembership membership) {
        try {
            return RoomMembershipJpaMapper.toDomain(
                    roomMembershipJpaRepository.saveAndFlush(RoomMembershipJpaMapper.toEntity(membership))
            );
        } catch (DataIntegrityViolationException exception) {
            throw new PersistenceConflictException(exception);
        }
    }
}
