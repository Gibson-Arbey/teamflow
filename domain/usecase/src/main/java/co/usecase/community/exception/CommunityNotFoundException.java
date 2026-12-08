package co.usecase.community.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

import java.util.UUID;

public class CommunityNotFoundException extends DomainException {

    public CommunityNotFoundException(UUID communityId) {
        super("Community with id " + communityId + " was not found");
    }

    @Override
    public String getCode() {
        return "COMMUNITY_NOT_FOUND";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.NOT_FOUND;
    }
}
