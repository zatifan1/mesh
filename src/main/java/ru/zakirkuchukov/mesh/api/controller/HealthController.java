package ru.zakirkuchukov.mesh.api.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Health", description = "Служебная проверка состояния приложения")
@RequestMapping("/api/v1/health")
public class HealthController {

    @GetMapping
    @Operation(summary = "Проверка доступности сервиса")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Сервис доступен")
    })
    public Map<String, String> health() {
        return Map.of("status", "UP");
    }
}
