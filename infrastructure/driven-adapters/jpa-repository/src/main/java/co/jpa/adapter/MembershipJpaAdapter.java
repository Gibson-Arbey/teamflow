package co.jpa.adapter;

import co.jpa.mapper.MembershipJpaMapper;
import co.jpa.repository.MembershipJpaRepository;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.exception.PersistenceConflictException;
import co.model.membership.gateways.MembershipRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class MembershipJpaAdapter implements MembershipRepository {

    private final MembershipJpaRepository membershipJpaRepository;

    @Override
    public Membership save(Membership membership) {
        try {
            return MembershipJpaMapper.toDomain(
                    membershipJpaRepository.saveAndFlush(MembershipJpaMapper.toEntity(membership))
            );
        } catch (DataIntegrityViolationException exception) {
            throw new PersistenceConflictException(exception);
        }
    }

    @Override
    @Transactional
    public Membership transferOwnership(Membership formerOwner, Membership newOwner) {
        try {
            membershipJpaRepository.saveAndFlush(MembershipJpaMapper.toEntity(formerOwner));
            return MembershipJpaMapper.toDomain(
                    membershipJpaRepository.saveAndFlush(MembershipJpaMapper.toEntity(newOwner))
            );
        } catch (DataIntegrityViolationException exception) {
            throw new PersistenceConflictException(exception);
        }
    }

    @Override
    public Membership findByUserIdAndCommunityId(UUID userId, UUID communityId) {
        return MembershipJpaMapper.toDomain(
                membershipJpaRepository.findByUser_IdAndCommunity_Id(userId, communityId)
        );
    }

    @Override
    public boolean existsByUserIdAndCommunityId(UUID userId, UUID communityId) {
        return membershipJpaRepository.existsByUser_IdAndCommunity_Id(userId, communityId);
    }

    @Override
    public List<Membership> findByCommunityIdAndStatus(UUID communityId, MembershipStatus status) {
        return membershipJpaRepository.findAllByCommunity_IdAndStatusOrderByJoinedAtAsc(communityId, status)
                .stream()
                .map(MembershipJpaMapper::toDomain)
                .toList();
    }
}
