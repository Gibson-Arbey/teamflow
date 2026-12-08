package co.jpa.mapper;

import co.jpa.entity.CommunityJpaEntity;
import co.model.community.Community;

public class CommunityJpaMapper {

    public static CommunityJpaEntity toEntity(Community community) {
        if (community == null) {
            return null;
        }

        return new CommunityJpaEntity(
                community.getId(),
                community.getName(),
                community.getDescription(),
                community.getVisibility(),
                community.getCreatedAt(),
                community.getUpdatedAt()
        );
    }

    public static Community toDomain(CommunityJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Community.restore(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getVisibility(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }
}
