package co.api.user;

import co.api.config.ApiPath;
import co.api.shared.converter.FileResourceConverter;
import co.api.shared.converter.JsonConverter;
import co.api.user.mapper.UserRequestMapper;
import co.api.user.mapper.UserResponseMapper;
import co.api.user.request.RegisterUserRequest;
import co.api.user.request.UpdateUserRequest;
import co.api.user.response.UserResponse;
import co.model.authentication.AuthenticatedIdentity;
import co.model.exception.InvalidFieldException;
import co.model.shared.FileResource;
import co.usecase.user.GetUserByIdUseCase;
import co.usecase.user.GetUserImageByIdUseCase;
import co.usecase.user.RegisterUserUseCase;
import co.usecase.user.UpdateUserByIdUseCase;
import co.usecase.user.command.RegisterUserCommand;
import jakarta.validation.ConstraintViolation;
import jakarta.validation.ConstraintViolationException;
import jakarta.validation.Validator;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.Set;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping(path = ApiPath.ROUTE_USER, version = ApiPath.V1)
public class UserApiRest {

    private final RegisterUserUseCase registerUserUseCase;
    private final GetUserByIdUseCase getUserByIdUseCase;
    private final GetUserImageByIdUseCase getUserImageByIdUseCase;
    private final UpdateUserByIdUseCase updateUserByIdUseCase;
    private final Validator validator;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponse> registerUser(@RequestParam(name = "registerUserRequest") String registerUserRequest, @RequestParam(name = "userImage", required = false) MultipartFile userImage) {
        RegisterUserRequest request = JsonConverter.toObject(registerUserRequest, RegisterUserRequest.class);
        validate(request);
        FileResource fileResource = FileResourceConverter.toFileResource(userImage);
        return ResponseEntity.status(HttpStatus.CREATED).body(
                UserResponseMapper.toResponse(
                        registerUserUseCase.execute(UserRequestMapper.toRegisterCommand(request), fileResource)
                )
        );
    }

    @GetMapping
    public ResponseEntity<UserResponse> getUserById(@AuthenticationPrincipal AuthenticatedIdentity identity) {
        return ResponseEntity.ok(
                UserResponseMapper.toResponse(getUserByIdUseCase.execute(identity.userId()))
        );
    }

    @GetMapping("/{userId}/image")
    public ResponseEntity<byte[]> getUserImage(@PathVariable UUID userId) {
        FileResource image = getUserImageByIdUseCase.execute(userId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(image.contentType()))
                .cacheControl(CacheControl.noCache().mustRevalidate())
                .header("X-Content-Type-Options", "nosniff")
                .body(image.content());
    }

    @PutMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<UserResponse> UpdateUserbyId(@AuthenticationPrincipal AuthenticatedIdentity identity, @RequestParam(name = "updateUserRequest") String updateUserRequest,
                                                       @RequestParam(name = "userImage", required = false) MultipartFile userImage) {
        UpdateUserRequest request = JsonConverter.toObject(updateUserRequest, UpdateUserRequest.class);
        validate(request);
        FileResource fileResource = FileResourceConverter.toFileResource(userImage);
        return ResponseEntity.ok(
                UserResponseMapper.toResponse(updateUserByIdUseCase
                        .execute(identity.userId(), UserRequestMapper.toUpdateCommand(request), fileResource))
        );
    }

    private <T> void validate(T request) {
        if (request == null) {
            throw new InvalidFieldException("Request body is required");
        }
        Set<ConstraintViolation<?>> violations = new java.util.HashSet<>(validator.validate(request));
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }
    }
}
