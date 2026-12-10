package co.jpa.adapter;

import co.model.room.Room;
import co.model.room.gateways.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class RoomJpaAdapter implements RoomRepository {

    @Override
    @Transactional
    public Room save(Room room) {
        return null;
    }

    @Override
    public void updateRoomStatus(UUID roomId, String status) {

    }

    @Override
    public boolean existsById(UUID roomId, UUID userId) {
        return false;
    }
}
