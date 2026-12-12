package co.jpa.adapter;

import co.jpa.mapper.RoomJpaMapper;
import co.jpa.repository.RoomJpaRepository;
import co.model.room.Room;
import co.model.room.RoomStatus;
import co.model.room.RoomType;
import co.model.room.gateways.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RoomJpaAdapter implements RoomRepository {

    private final RoomJpaRepository roomJpaRepository;

    @Override
    @Transactional
    public Room save(Room room) {
        return RoomJpaMapper.toDomain(roomJpaRepository.save(RoomJpaMapper.toEntity(room)));
    }

    @Override
    public Room findById(UUID roomId) {
        return roomJpaRepository.findById(roomId)
                .map(RoomJpaMapper::toDomain)
                .orElse(null);
    }

    @Override
    public boolean existsById(UUID roomId) {
        return roomJpaRepository.existsById(roomId);
    }

    @Override
    @Transactional
    public void updateRoomStatus(UUID roomId, RoomStatus status) {
        roomJpaRepository.updateStatusById(roomId, status);
    }

    @Override
    public List<Room> getAllByCriteria(UUID communityId, String name, RoomStatus status) {
        return roomJpaRepository.findAllByCriteria(communityId, name, status)
                .stream()
                .map(RoomJpaMapper::toDomain)
                .toList();
    }
}
