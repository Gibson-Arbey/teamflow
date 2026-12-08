package co.api.user.mapper;

import co.api.user.request.RegisterUserRequest;
import co.api.user.request.UpdateUserRequest;
import co.usecase.user.command.RegisterUserCommand;
import co.usecase.user.command.UpdateUserCommand;

public class UserRequestMapper {

    public static RegisterUserCommand toRegisterCommand(RegisterUserRequest registerUserRequest) {
        if(registerUserRequest == null) {
            return null;
        }
        return new RegisterUserCommand(
                registerUserRequest.username(),
                registerUserRequest.email(),
                registerUserRequest.password()
        );
    }

    public static UpdateUserCommand toUpdateCommand(UpdateUserRequest updateUserRequest) {
        if(updateUserRequest == null) {
            return null;
        }
        return new UpdateUserCommand(
                updateUserRequest.username(),
                updateUserRequest.email(),
                updateUserRequest.password()
        );
    }
}
