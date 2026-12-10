package co.model.room.gateways;

import co.model.room.Room;

import java.util.UUID;

public interface RoomRepository {

    Room save(Room room);

    void updateRoomStatus(UUID roomId, String status);

    boolean existsById(UUID roomId, UUID userId);
}
