package ru.zakirkuchukov.mesh.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import javax.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import ru.zakirkuchukov.mesh.api.dto.ContactResponse;
import ru.zakirkuchukov.mesh.api.dto.ContactUpsertRequest;
import ru.zakirkuchukov.mesh.service.ContactService;

@Validated
@RestController
@RequiredArgsConstructor
@Tag(name = "Contacts", description = "Управление своими email и phone")
@RequestMapping("/api/v1/users/me")
public class ContactController {

    private final ContactService contactService;

    @GetMapping("/emails")
    @Operation(summary = "Список email", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список email получен"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация")
    })
    public List<ContactResponse> getEmails(@Parameter(hidden = true) Authentication authentication) {
        Long actorUserId = currentUserId(authentication);
        return contactService.getEmails(actorUserId);
    }

    @PostMapping("/emails")
    @Operation(summary = "Добавить email", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Email добавлен"),
            @ApiResponse(responseCode = "400", description = "Некорректный email"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация"),
            @ApiResponse(responseCode = "409", description = "Email уже занят")
    })
    @ResponseStatus(HttpStatus.CREATED)
    public ContactResponse addEmail(
            @Parameter(hidden = true) Authentication authentication,
            @Valid @RequestBody ContactUpsertRequest request
    ) {
        Long actorUserId = currentUserId(authentication);
        return contactService.addEmail(actorUserId, request.getValue());
    }

    @PutMapping("/emails/{emailId}")
    @Operation(summary = "Обновить email", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Email обновлен"),
            @ApiResponse(responseCode = "400", description = "Некорректный email"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация"),
            @ApiResponse(responseCode = "403", description = "Можно менять только свои данные"),
            @ApiResponse(responseCode = "404", description = "Email не найден"),
            @ApiResponse(responseCode = "409", description = "Email уже занят")
    })
    public ContactResponse updateEmail(
            @Parameter(hidden = true) Authentication authentication,
            @PathVariable Long emailId,
            @Valid @RequestBody ContactUpsertRequest request
    ) {
        Long actorUserId = currentUserId(authentication);
        return contactService.updateEmail(actorUserId, emailId, request.getValue());
    }

    @DeleteMapping("/emails/{emailId}")
    @Operation(summary = "Удалить email", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Email удален"),
            @ApiResponse(responseCode = "400", description = "Нельзя удалить последний email"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация"),
            @ApiResponse(responseCode = "403", description = "Можно менять только свои данные"),
            @ApiResponse(responseCode = "404", description = "Email не найден")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteEmail(
            @Parameter(hidden = true) Authentication authentication,
            @PathVariable Long emailId
    ) {
        Long actorUserId = currentUserId(authentication);
        contactService.deleteEmail(actorUserId, emailId);
    }

    @GetMapping("/phones")
    @Operation(summary = "Список phone", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список phone получен"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация")
    })
    public List<ContactResponse> getPhones(@Parameter(hidden = true) Authentication authentication) {
        Long actorUserId = currentUserId(authentication);
        return contactService.getPhones(actorUserId);
    }

    @PostMapping("/phones")
    @Operation(summary = "Добавить phone", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Phone добавлен"),
            @ApiResponse(responseCode = "400", description = "Некорректный phone"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация"),
            @ApiResponse(responseCode = "409", description = "Phone уже занят")
    })
    @ResponseStatus(HttpStatus.CREATED)
    public ContactResponse addPhone(
            @Parameter(hidden = true) Authentication authentication,
            @Valid @RequestBody ContactUpsertRequest request
    ) {
        Long actorUserId = currentUserId(authentication);
        return contactService.addPhone(actorUserId, request.getValue());
    }

    @PutMapping("/phones/{phoneId}")
    @Operation(summary = "Обновить phone", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Phone обновлен"),
            @ApiResponse(responseCode = "400", description = "Некорректный phone"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация"),
            @ApiResponse(responseCode = "403", description = "Можно менять только свои данные"),
            @ApiResponse(responseCode = "404", description = "Phone не найден"),
            @ApiResponse(responseCode = "409", description = "Phone уже занят")
    })
    public ContactResponse updatePhone(
            @Parameter(hidden = true) Authentication authentication,
            @PathVariable Long phoneId,
            @Valid @RequestBody ContactUpsertRequest request
    ) {
        Long actorUserId = currentUserId(authentication);
        return contactService.updatePhone(actorUserId, phoneId, request.getValue());
    }

    @DeleteMapping("/phones/{phoneId}")
    @Operation(summary = "Удалить phone", security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Phone удален"),
            @ApiResponse(responseCode = "400", description = "Нельзя удалить последний phone"),
            @ApiResponse(responseCode = "401", description = "Требуется авторизация"),
            @ApiResponse(responseCode = "403", description = "Можно менять только свои данные"),
            @ApiResponse(responseCode = "404", description = "Phone не найден")
    })
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deletePhone(
            @Parameter(hidden = true) Authentication authentication,
            @PathVariable Long phoneId
    ) {
        Long actorUserId = currentUserId(authentication);
        contactService.deletePhone(actorUserId, phoneId);
    }

    private Long currentUserId(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}
