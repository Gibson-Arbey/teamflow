package co.usecase.user.command;

public record UpdateUserCommand(String username, String email, String password) {
}
