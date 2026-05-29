package ru.zakirkuchukov.mesh.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import javax.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запрос на добавление/обновление контакта")
public class ContactUpsertRequest {

    @NotBlank
    @Schema(description = "Значение контакта (email или phone)", example = "new1001@example.com")
    private String value;
}
