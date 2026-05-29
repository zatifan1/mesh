package ru.zakirkuchukov.mesh.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.zakirkuchukov.mesh.api.dto.AuthTokenRequest;
import ru.zakirkuchukov.mesh.api.dto.AuthTokenResponse;
import ru.zakirkuchukov.mesh.service.AuthService;

@RestController
@RequiredArgsConstructor
@Tag(name = "Auth", description = "Аутентификация и получение JWT токена")
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/token")
    @Operation(
            summary = "Получить JWT токен",
            description = "Аутентификация по email+password или phone+password. В токен добавляется claim USER_ID."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Токен успешно выдан"),
            @ApiResponse(responseCode = "400", description = "Некорректный запрос на аутентификацию"),
            @ApiResponse(responseCode = "401", description = "Неверные учетные данные")
    })
    public AuthTokenResponse issueToken(@Valid @RequestBody AuthTokenRequest request) {
        String token = authService.issueToken(request.getEmail(), request.getPhone(), request.getPassword());
        return new AuthTokenResponse(token);
    }
}
