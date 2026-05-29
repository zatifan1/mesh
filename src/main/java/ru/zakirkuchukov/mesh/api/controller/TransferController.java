package ru.zakirkuchukov.mesh.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.zakirkuchukov.mesh.api.dto.TransferRequest;
import ru.zakirkuchukov.mesh.service.TransferService;

@RestController
@RequiredArgsConstructor
@Tag(name = "Transfers", description = "Переводы между пользователями")
@RequestMapping("/api/v1/transfers")
public class TransferController {

    private final TransferService transferService;

    @PostMapping
    @Operation(
            summary = "Перевод денег",
            description = "Списывает сумму у текущего пользователя из JWT и зачисляет получателю.",
            security = @SecurityRequirement(name = "bearerAuth")
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Перевод выполнен"),
            @ApiResponse(responseCode = "400", description = "Некорректная сумма или недостаточно средств"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация"),
            @ApiResponse(responseCode = "404", description = "Счет отправителя или получателя не найден")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void transfer(
            @Parameter(hidden = true) Authentication authentication,
            @Valid @RequestBody TransferRequest request
    ) {
        Long fromUserId = (Long) authentication.getPrincipal();
        transferService.transfer(fromUserId, request.getToUserId(), request.getValue());
    }
}
