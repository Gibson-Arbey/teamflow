package co.usecase.community.command;

import co.model.community.CommunityVisibility;

public record UpdateCommunityCommand(String name, String description, CommunityVisibility visibility) {
}
