package co.jpa.mapper;

import co.jpa.entity.MembershipJpaEntity;
import co.model.membership.Membership;

public class MembershipJpaMapper {

    public static Membership toDomain(co.jpa.entity.MembershipJpaEntity entity) {
        if (entity == null) {
            return null;
        }

        return Membership.restore(
                entity.getId(),
                entity.getUserId(),
                entity.getCommunityId(),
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
                membership.getUserId(),
                membership.getCommunityId(),
                membership.getRole(),
                membership.getStatus(),
                membership.getJoinedAt()
        );
    }
}
