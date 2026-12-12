package co.jpa.repository;

import co.jpa.entity.RoomMembershipJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RoomMembershipJpaRepository extends JpaRepository<RoomMembershipJpaEntity, UUID> {

    @EntityGraph(attributePaths = {"room", "user"})
    RoomMembershipJpaEntity findByRoom_IdAndUser_Id(UUID roomId, UUID userId);
}
