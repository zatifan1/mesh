package ru.zakirkuchukov.mesh.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.LocalDate;
import lombok.Getter;
import lombok.Setter;
import org.springframework.format.annotation.DateTimeFormat;

@Getter
@Setter
@Schema(description = "Фильтры поиска пользователей")
public class UserSearchRequest {

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @Schema(description = "Показывать пользователей с date_of_birth больше указанной даты", example = "1990-01-01")
    private LocalDate dateOfBirth;

    @Schema(description = "Точное совпадение телефона", example = "+79207865432")
    private String phone;

    @Schema(description = "Префикс имени (LIKE 'name%')", example = "Zak")
    private String name;

    @Schema(description = "Точное совпадение email", example = "zakir.kuchukov@example.com")
    private String email;
}
