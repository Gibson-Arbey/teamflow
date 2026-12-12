package co.jpa.repository;

import co.jpa.entity.RoomMembershipJpaEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface RoomMembershipJpaRepository extends JpaRepository<RoomMembershipJpaEntity, UUID> {

    @EntityGraph(attributePaths = {"room", "membership", "membership.user", "membership.community"})
    RoomMembershipJpaEntity findByRoom_IdAndMembership_User_Id(UUID roomId, UUID userId);
}
