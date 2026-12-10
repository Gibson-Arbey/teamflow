package co.jpa.mapper;

import co.jpa.entity.CommunityJpaEntity;
import co.jpa.entity.MembershipJpaEntity;
import co.jpa.entity.UserJpaEntity;
import co.model.membership.Membership;

public class MembershipJpaMapper {

    public static Membership toDomain(co.jpa.entity.MembershipJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Membership.restore(
                entity.getId(),
                entity.getUser().getId(),
                entity.getCommunity().getId(),
                entity.getRole(),
                entity.getStatus(),
                entity.getJoinedAt()
        );
    }

    public static MembershipJpaEntity toEntity(Membership membership) {
        if (membership == null) {
            return null;
        }

        return new MembershipJpaEntity(
                membership.getId(),
                UserJpaEntity.builder().id(membership.getUserId()).build(),
                CommunityJpaEntity.builder().id(membership.getCommunityId()).build(),
                membership.getRole(),
                membership.getStatus(),
                membership.getJoinedAt()
        );
    }
}
