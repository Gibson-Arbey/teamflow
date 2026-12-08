package co.jpa.adapter;

import co.jpa.entity.CommunityJpaEntity;
import co.jpa.mapper.CommunityJpaMapper;
import co.jpa.mapper.MembershipJpaMapper;
import co.jpa.repository.CommunityJpaRepository;
import co.jpa.repository.MembershipJpaRepository;
import co.model.community.Community;
import co.model.community.CommunityVisibility;
import co.model.community.gateways.CommunityRepository;
import co.model.exception.PersistenceConflictException;
import co.model.membership.Membership;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.dao.DataIntegrityViolationException;

import java.util.List;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
public class CommunityJpaAdapter implements CommunityRepository {

    private final CommunityJpaRepository communityJpaRepository;
    private final MembershipJpaRepository membershipJpaRepository;

    @Override
    @Transactional
    public Community save(Community community) {
        try {
            return CommunityJpaMapper.toDomain(
                    communityJpaRepository.saveAndFlush(CommunityJpaMapper.toEntity(community))
            );
        } catch (DataIntegrityViolationException exception) {
            throw new PersistenceConflictException(exception);
        }
    }

    @Override
    @Transactional
    public Community saveWithOwnerMembership(Community community, Membership ownerMembership) {
        try {
            CommunityJpaEntity savedCommunity = communityJpaRepository
                    .saveAndFlush(CommunityJpaMapper.toEntity(community));
            membershipJpaRepository.saveAndFlush(MembershipJpaMapper.toEntity(ownerMembership));
            return CommunityJpaMapper.toDomain(savedCommunity);
        } catch (DataIntegrityViolationException exception) {
            throw new PersistenceConflictException(exception);
        }
    }

    @Override
    public Community findById(UUID id) {
        return CommunityJpaMapper.toDomain(communityJpaRepository.findById(id).orElse(null));
    }

    @Override
    public List<Community> findPublicCommunities() {
        return communityJpaRepository.findAllByVisibilityOrderByCreatedAtDesc(CommunityVisibility.PUBLIC)
                .stream()
                .map(CommunityJpaMapper::toDomain)
                .toList();
    }
}
