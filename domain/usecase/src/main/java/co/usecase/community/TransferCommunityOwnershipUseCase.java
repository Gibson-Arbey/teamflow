package co.usecase.community;

import co.model.community.gateways.CommunityRepository;
import co.model.exception.InvalidFieldException;
import co.model.membership.CommunityRole;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.membership.gateways.MembershipRepository;
import co.usecase.community.exception.CommunityAccessDeniedException;
import co.usecase.community.exception.CommunityNotFoundException;
import co.usecase.community.exception.MembershipConflictException;
import co.usecase.community.exception.MembershipNotFoundException;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class TransferCommunityOwnershipUseCase {

    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;

    public Membership execute(UUID currentOwnerId, UUID communityId, UUID newOwnerId) {
        if (currentOwnerId == null || communityId == null || newOwnerId == null) {
            throw new InvalidFieldException("Owner, community and new owner ids are required");
        }
        if (currentOwnerId.equals(newOwnerId)) {
            throw new MembershipConflictException("The current owner cannot transfer ownership to themselves");
        }
        if (communityRepository.findById(communityId) == null) {
            throw new CommunityNotFoundException(communityId);
        }

        Membership currentOwner = membershipRepository.findByUserIdAndCommunityId(currentOwnerId, communityId);
        if (currentOwner == null || currentOwner.getStatus() != MembershipStatus.ACTIVE
                || currentOwner.getRole() != CommunityRole.OWNER) {
            throw new CommunityAccessDeniedException("Only the active community owner can transfer ownership");
        }

        Membership newOwner = membershipRepository.findByUserIdAndCommunityId(newOwnerId, communityId);
        if (newOwner == null) {
            throw new MembershipNotFoundException(newOwnerId, communityId);
        }
        if (newOwner.getStatus() != MembershipStatus.ACTIVE || newOwner.getRole() == CommunityRole.OWNER) {
            throw new MembershipConflictException("Ownership can only be transferred to another active member");
        }

        Membership formerOwnerAsAdmin = Membership.restore(
                currentOwner.getId(), currentOwner.getUserId(), currentOwner.getCommunityId(),
                CommunityRole.ADMIN, currentOwner.getStatus(), currentOwner.getJoinedAt()
        );
        Membership promotedOwner = Membership.restore(
                newOwner.getId(), newOwner.getUserId(), newOwner.getCommunityId(),
                CommunityRole.OWNER, newOwner.getStatus(), newOwner.getJoinedAt()
        );

        return membershipRepository.transferOwnership(formerOwnerAsAdmin, promotedOwner);
    }
}
