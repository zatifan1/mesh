package ru.zakirkuchukov.mesh.api.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Запрос на перевод средств")
public class TransferRequest {

    @NotNull
    @Schema(description = "ID пользователя-получателя", example = "1002")
    private Long toUserId;

    @NotNull
    @DecimalMin(value = "0.01")
    @Schema(description = "Сумма перевода", example = "125.50")
    private BigDecimal value;
}
