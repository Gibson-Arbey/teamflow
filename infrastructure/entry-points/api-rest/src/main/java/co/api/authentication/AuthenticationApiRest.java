package co.api.authentication;

import co.api.authentication.mapper.AuthenticationResponseMapper;
import co.api.authentication.request.LoginRequest;
import co.api.authentication.response.AuthenticationResponse;
import co.api.config.ApiPath;
import co.usecase.authentication.LoginUseCase;
import co.usecase.authentication.command.LoginCommand;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = ApiPath.ROUTE_AUTH, version = ApiPath.V1)
public class AuthenticationApiRest {

    private final LoginUseCase loginUseCase;

    @PostMapping("/login")
    public ResponseEntity<AuthenticationResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginCommand command = new LoginCommand(request.email(), request.password());
        return ResponseEntity.ok(AuthenticationResponseMapper.toResponse(loginUseCase.execute(command)));
    }
}
