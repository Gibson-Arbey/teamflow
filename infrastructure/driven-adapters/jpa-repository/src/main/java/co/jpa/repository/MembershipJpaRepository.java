package co.jpa.repository;

import co.jpa.entity.MembershipJpaEntity;
import co.model.membership.MembershipStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface MembershipJpaRepository extends JpaRepository<MembershipJpaEntity, UUID> {

    MembershipJpaEntity findByUserIdAndCommunityId(UUID userId, UUID communityId);

    List<MembershipJpaEntity> findAllByCommunityIdAndStatusOrderByJoinedAtAsc(
            UUID communityId,
            MembershipStatus status
    );
}
