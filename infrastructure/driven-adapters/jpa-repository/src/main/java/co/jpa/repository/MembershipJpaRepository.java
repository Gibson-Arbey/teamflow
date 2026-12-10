package co.jpa.repository;

import co.jpa.entity.MembershipJpaEntity;
import co.model.membership.MembershipStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MembershipJpaRepository extends JpaRepository<MembershipJpaEntity, UUID> {

    @EntityGraph(attributePaths = {"user", "community"})
    MembershipJpaEntity findByUser_IdAndCommunity_Id(UUID userId, UUID communityId);

    @EntityGraph(attributePaths = {"user", "community"})
    List<MembershipJpaEntity> findAllByCommunity_IdAndStatusOrderByJoinedAtAsc(
            UUID communityId,
            MembershipStatus status
    );

    boolean existsByUser_IdAndCommunity_Id(UUID userId, UUID communityId);
}
