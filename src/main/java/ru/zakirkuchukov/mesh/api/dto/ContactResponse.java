package ru.zakirkuchukov.mesh.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Контакт пользователя")
public class ContactResponse {

    @Schema(description = "ID записи контакта", example = "3001")
    private Long id;

    @Schema(description = "Значение контакта", example = "zakir.kuchukov@example.com")
    private String value;
}
