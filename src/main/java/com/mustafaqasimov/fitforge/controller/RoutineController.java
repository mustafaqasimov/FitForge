package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.request.RoutineRequest;
import com.mustafaqasimov.fitforge.dto.response.ErrorResponse;
import com.mustafaqasimov.fitforge.dto.response.RoutineResponse;
import com.mustafaqasimov.fitforge.service.interfaces.RoutineService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/routines")
@RequiredArgsConstructor
@Tag(name = "Routines", description = "Manage user workout templates and planned exercises")
public class RoutineController {

    private final RoutineService routineService;

    @GetMapping
    @Operation(summary = "List user routines", description = "Returns all workout routine templates owned by the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Routines retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<RoutineResponse>> listRoutines(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(routineService.listUserRoutines(userId));
    }

    @PostMapping
    @Operation(summary = "Create a routine", description = "Creates a new workout routine template with ordered exercises.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Routine created"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Referenced exercise not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<RoutineResponse> createRoutine(
            @AuthenticationPrincipal Long userId,
            @Valid @RequestBody RoutineRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(routineService.createRoutine(userId, request));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a routine", description = "Replaces the details and exercises of an existing routine owned by the user.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Routine updated"),
            @ApiResponse(responseCode = "400", description = "Validation error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "403", description = "Routine belongs to another user",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Routine or exercise not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<RoutineResponse> updateRoutine(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Routine ID", example = "1") @PathVariable Long id,
            @Valid @RequestBody RoutineRequest request) {
        return ResponseEntity.ok(routineService.updateRoutine(userId, id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a routine", description = "Deletes a workout routine owned by the authenticated user.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Routine deleted"),
            @ApiResponse(responseCode = "403", description = "Routine belongs to another user",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "404", description = "Routine not found",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<Void> deleteRoutine(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Routine ID", example = "1") @PathVariable Long id) {
        routineService.deleteRoutine(userId, id);
        return ResponseEntity.noContent().build();
    }
}
