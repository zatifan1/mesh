package ru.zakirkuchukov.mesh.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
@Schema(description = "Результат поиска пользователя")
public class UserSearchResponse {

    @Schema(description = "ID пользователя", example = "1001")
    private Long id;

    @Schema(description = "Имя пользователя", example = "Zakir Kuchukov")
    private String name;

    @Schema(description = "Дата рождения", example = "1993-05-01")
    private LocalDate dateOfBirth;

    @Schema(description = "Список email пользователя")
    private List<String> emails;

    @Schema(description = "Список телефонов пользователя")
    private List<String> phones;
}
