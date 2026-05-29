package ru.zakirkuchukov.mesh.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запрос на получение JWT токена")
public class AuthTokenRequest {

    @Schema(description = "Email для входа (используется вместе с password)", example = "zakir.kuchukov@example.com")
    private String email;

    @Schema(description = "Телефон для входа (используется вместе с password)", example = "+79207865432")
    private String phone;

    @Schema(description = "Пароль пользователя", example = "password01", requiredMode = Schema.RequiredMode.REQUIRED)
    private String password;
}
