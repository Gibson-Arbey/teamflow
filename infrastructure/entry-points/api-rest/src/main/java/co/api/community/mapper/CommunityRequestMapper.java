package co.api.community.mapper;

import co.api.community.request.CreateCommunityRequest;
import co.api.community.request.UpdateCommunityRequest;
import co.usecase.community.command.CreateCommunityCommand;
import co.usecase.community.command.UpdateCommunityCommand;

public final class CommunityRequestMapper {

    private CommunityRequestMapper() {
    }

    public static CreateCommunityCommand toCreateCommand(CreateCommunityRequest request) {
        return new CreateCommunityCommand(request.name(), request.description(), request.visibility());
    }

    public static UpdateCommunityCommand toUpdateCommand(UpdateCommunityRequest request) {
        return new UpdateCommunityCommand(request.name(), request.description(), request.visibility());
    }
}
