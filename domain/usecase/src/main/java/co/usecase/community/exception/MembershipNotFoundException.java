package co.usecase.community.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

import java.util.UUID;

public class MembershipNotFoundException extends DomainException {

    public MembershipNotFoundException(UUID userId, UUID communityId) {
        super("Membership for user " + userId + " in community " + communityId + " was not found");
    }

    @Override
    public String getCode() {
        return "MEMBERSHIP_NOT_FOUND";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.NOT_FOUND;
    }
}
