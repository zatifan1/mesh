package ru.zakirkuchukov.mesh.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Единый формат ошибки API")
public class ApiErrorResponse {

    @Schema(description = "Код ошибки", example = "BAD_REQUEST")
    private String error;

    @Schema(description = "Описание причины ошибки", example = "Некорректный email")
    private String message;
}
