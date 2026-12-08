package co.usecase.community.command;

import co.model.community.CommunityVisibility;

public record CreateCommunityCommand(String name, String description, CommunityVisibility visibility) {
}
