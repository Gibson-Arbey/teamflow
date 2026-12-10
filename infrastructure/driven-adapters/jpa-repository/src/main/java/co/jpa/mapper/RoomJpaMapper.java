package co.jpa.mapper;

import co.jpa.entity.RoomJpaEntity;
import co.jpa.entity.CommunityJpaEntity;
import co.jpa.entity.UserJpaEntity;
import co.model.room.Room;

public class RoomJpaMapper {

    public static Room toDomain(co.jpa.entity.RoomJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Room.restore(
                entity.getId(),
                entity.getCommunity().getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getUser().getId(),
                entity.getType(),
                entity.getStatus()
        );
    }

    public static RoomJpaEntity toEntity(Room room) {
        if (room == null) {
            return null;
        }

        return new RoomJpaEntity(
                room.getId(),
                CommunityJpaEntity.builder().id(room.getCommunityId()).build(),
                UserJpaEntity.builder().id(room.getUserId()).build(),
                room.getName(),
                room.getDescription(),
                room.getType(),
                room.getStatus()
        );
    }
}
