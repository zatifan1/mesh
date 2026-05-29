package ru.zakirkuchukov.mesh.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springdoc.api.annotations.ParameterObject;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.zakirkuchukov.mesh.api.dto.UserSearchRequest;
import ru.zakirkuchukov.mesh.api.dto.UserSearchResponse;
import ru.zakirkuchukov.mesh.service.UserService;

@RestController
@RequiredArgsConstructor
@Tag(name = "Users", description = "Поиск пользователей")
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/search")
    @Operation(
            summary = "Поиск пользователей",
            description = "Поддерживает фильтры: dateOfBirth (больше), phone (точное), name (prefix), email (точное)."
    )
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Список пользователей получен"),
            @ApiResponse(responseCode = "400", description = "Некорректные параметры фильтрации")
    })
    public Page<UserSearchResponse> search(
            @ParameterObject @ModelAttribute UserSearchRequest request,
            @ParameterObject Pageable pageable
    ) {
        return userService.searchUsers(request, pageable);
    }
}
