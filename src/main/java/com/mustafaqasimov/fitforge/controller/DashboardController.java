package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.response.AiCoachResponse;
import com.mustafaqasimov.fitforge.dto.response.DashboardSummaryResponse;
import com.mustafaqasimov.fitforge.dto.response.ErrorResponse;
import com.mustafaqasimov.fitforge.dto.response.PersonalRecordResponse;
import com.mustafaqasimov.fitforge.dto.response.WeeklyActivityResponse;
import com.mustafaqasimov.fitforge.service.interfaces.AiCoachService;
import com.mustafaqasimov.fitforge.service.interfaces.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
@RequiredArgsConstructor
@Tag(name = "Dashboard & Analytics", description = "KPI summary, weekly activity breakdown, and personal records (PRs)")
public class DashboardController {

    private final DashboardService dashboardService;
    private final AiCoachService aiCoachService;

    @GetMapping("/dashboard/summary")
    @Operation(summary = "Get dashboard summary", description = "Returns the 4 dashboard KPIs (weekly volume, workouts completed, active calories, body weight) and today's routine.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Summary retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<DashboardSummaryResponse> getSummary(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(dashboardService.getSummary(userId));
    }

    @GetMapping("/analytics/weekly-activity")
    @Operation(summary = "Get weekly activity", description = "Returns Monday-to-Sunday volume, duration, and focus breakdown for the requested week offset.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Weekly activity retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<WeeklyActivityResponse> getWeeklyActivity(
            @AuthenticationPrincipal Long userId,
            @Parameter(description = "Week offset relative to the current week (0 = current, -1 = previous)", example = "0")
            @RequestParam(defaultValue = "0") int weekOffset) {
        return ResponseEntity.ok(dashboardService.getWeeklyActivity(userId, weekOffset));
    }

    @GetMapping("/records/personal")
    @Operation(summary = "Get personal records", description = "Returns the user's best personal records (PRs) ordered by most recently achieved.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Personal records retrieved"),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<List<PersonalRecordResponse>> getPersonalRecords(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(dashboardService.getPersonalRecords(userId));
    }

    @GetMapping("/dashboard/ai-coach")
    @Operation(summary = "Get AI weekly coach report", description = "Analyzes the athlete's weekly training volume, steps, weight, and nutrition via Gemini AI.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "AI coach report generated"),
            @ApiResponse(responseCode = "400", description = "AI configuration or quota error",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
            @ApiResponse(responseCode = "401", description = "Authentication required",
                    content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
    })
    public ResponseEntity<AiCoachResponse> getAiWeeklyCoach(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int weeklySteps,
            @RequestParam(defaultValue = "az") String language) {
        return ResponseEntity.ok(aiCoachService.generateWeeklyCoach(userId, weeklySteps, language));
    }
}
