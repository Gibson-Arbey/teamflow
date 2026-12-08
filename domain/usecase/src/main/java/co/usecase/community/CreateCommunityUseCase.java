package co.usecase.community;

import co.model.community.Community;
import co.model.membership.CommunityRole;
import co.model.membership.Membership;
import co.model.membership.MembershipStatus;
import co.model.community.gateways.CommunityRepository;
import co.model.exception.InvalidFieldException;
import co.usecase.community.command.CreateCommunityCommand;
import lombok.RequiredArgsConstructor;

import java.util.UUID;

@RequiredArgsConstructor
public class CreateCommunityUseCase {

    private static final int MAX_TEXT_LENGTH = 255;
    private final CommunityRepository communityRepository;

    public Community execute(UUID creatorId, CreateCommunityCommand command) {
        if (creatorId == null || command == null) {
            throw new InvalidFieldException("Creator id and community details are required");
        }
        if (command.name() == null || command.name().isBlank()) {
            throw new InvalidFieldException("Community name must not be empty");
        }
        if (command.name().length() > MAX_TEXT_LENGTH
                || (command.description() != null && command.description().length() > MAX_TEXT_LENGTH)) {
            throw new InvalidFieldException("Community name and description must not exceed 255 characters");
        }
        if (command.visibility() == null) {
            throw new InvalidFieldException("Community visibility is required");
        }

        String description = command.description() == null ? "" : command.description();
        Community community = Community.create(command.name(), description, command.visibility());
        Membership ownerMembership = Membership.create(
                creatorId,
                community.getId(),
                CommunityRole.OWNER,
                MembershipStatus.ACTIVE
        );

        return communityRepository.saveWithOwnerMembership(community, ownerMembership);
    }
}
