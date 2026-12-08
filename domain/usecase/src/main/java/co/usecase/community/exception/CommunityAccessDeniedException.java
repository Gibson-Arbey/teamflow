package co.usecase.community.exception;

import co.model.exception.DomainException;
import co.model.exception.ErrorTypeEnum;

public class CommunityAccessDeniedException extends DomainException {

    public CommunityAccessDeniedException(String message) {
        super(message);
    }

    @Override
    public String getCode() {
        return "COMMUNITY_ACCESS_DENIED";
    }

    @Override
    public ErrorTypeEnum getErrorType() {
        return ErrorTypeEnum.FORBIDDEN;
    }
}
