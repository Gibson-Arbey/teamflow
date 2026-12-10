package co.model.room;

import lombok.Getter;

import java.util.UUID;

@Getter
public class Room {

    private final UUID id;
    private final UUID communityId;
    private final String name;
    private final String description;
    private final UUID userId;
    private final RoomType type;
    private final RoomStatus status;

    private Room(UUID id, UUID communityId, String name, String description, UUID userId, RoomType type, RoomStatus status) {
        this.id = id;
        this.communityId = communityId;
        this.name = name;
        this.description = description;
        this.userId = userId;
        this.type = type;
        this.status = status;
    }

    public static Room create(UUID communityId, String name, String description, UUID userId, RoomType type) {
        return new Room(UUID.randomUUID(), communityId, name, description, userId, type, RoomStatus.ACTIVE);
    }

    public static Room restore(UUID id, UUID communityId, String name, String description, UUID userId, RoomType type, RoomStatus status) {
        return new Room(id, communityId, name, description, userId, type, status);
    }
}
