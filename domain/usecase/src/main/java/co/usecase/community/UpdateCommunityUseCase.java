package co.usecase.community;

import co.model.community.Community;
import co.model.community.gateways.CommunityRepository;
import co.model.exception.InvalidFieldException;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.membership.gateways.MembershipRepository;
import co.usecase.community.command.UpdateCommunityCommand;
import co.usecase.community.exception.CommunityAccessDeniedException;
import co.usecase.community.exception.CommunityNotFoundException;
import lombok.RequiredArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@RequiredArgsConstructor
public class UpdateCommunityUseCase {

    private static final int MAX_TEXT_LENGTH = 255;
    private final CommunityRepository communityRepository;
    private final MembershipRepository membershipRepository;

    public Community execute(UUID actorId, UUID communityId, UpdateCommunityCommand command) {
        if (actorId == null || communityId == null || command == null) {
            throw new InvalidFieldException("Actor, community and update details are required");
        }
        if (command.name() == null && command.description() == null && command.visibility() == null) {
            throw new InvalidFieldException("At least one community field must be provided");
        }
        if (command.name() != null && command.name().isBlank()) {
            throw new InvalidFieldException("Community name must not be empty");
        }
        if ((command.name() != null && command.name().length() > MAX_TEXT_LENGTH)
                || (command.description() != null && command.description().length() > MAX_TEXT_LENGTH)) {
            throw new InvalidFieldException("Community name and description must not exceed 255 characters");
        }

        Community current = communityRepository.findById(communityId);
        if (current == null) {
            throw new CommunityNotFoundException(communityId);
        }
        requireCommunityAdministrator(actorId, communityId);

        Community updated = Community.restore(
                current.getId(),
                command.name() == null ? current.getName() : command.name(),
                command.description() == null ? current.getDescription() : command.description(),
                command.visibility() == null ? current.getVisibility() : command.visibility(),
                current.getCreatedAt(),
                LocalDateTime.now()
        );
        return communityRepository.save(updated);
    }

    private void requireCommunityAdministrator(UUID actorId, UUID communityId) {
        Membership membership = membershipRepository.findByUserIdAndCommunityId(actorId, communityId);
        if (membership == null || membership.getStatus() != MembershipStatus.ACTIVE
                || !membership.getRole().canUpdateCommunity()) {
            throw new CommunityAccessDeniedException("Only an active community owner or admin can update it");
        }
    }
}
