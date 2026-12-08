package co.jpa.repository;

import co.jpa.entity.CommunityJpaEntity;
import co.model.community.CommunityVisibility;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface CommunityJpaRepository extends JpaRepository<CommunityJpaEntity, UUID> {

    List<CommunityJpaEntity> findAllByVisibilityOrderByCreatedAtDesc(CommunityVisibility visibility);
}
