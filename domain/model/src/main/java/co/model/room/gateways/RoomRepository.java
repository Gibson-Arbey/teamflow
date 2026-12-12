package co.model.room.gateways;

import co.model.room.Room;
import co.model.room.RoomStatus;

import java.util.List;
import java.util.UUID;

public interface RoomRepository {

    Room save(Room room);

    Room findById(UUID roomId);

    boolean existsById(UUID roomId);

    void updateRoomStatus(UUID roomId, RoomStatus status);

    List<Room> getAllByCriteria(UUID communityId, String name, RoomStatus status);
}
