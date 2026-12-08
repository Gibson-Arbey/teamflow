package co.usecase.community;

import co.model.community.Community;
import co.model.community.gateways.CommunityRepository;
import lombok.RequiredArgsConstructor;

import java.util.List;

@RequiredArgsConstructor
public class GetPublicCommunitiesUseCase {

    private final CommunityRepository communityRepository;

    public List<Community> execute() {
        return communityRepository.findPublicCommunities();
    }
}
