package com.mustafaqasimov.fitforge.controller;

import com.mustafaqasimov.fitforge.dto.response.DashboardSummaryResponse;
import com.mustafaqasimov.fitforge.dto.response.PersonalRecordResponse;
import com.mustafaqasimov.fitforge.dto.response.WeeklyActivityResponse;
import com.mustafaqasimov.fitforge.service.interfaces.DashboardService;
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
public class DashboardController {

    private final DashboardService dashboardService;

    @GetMapping("/dashboard/summary")
    public ResponseEntity<DashboardSummaryResponse> getSummary(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(dashboardService.getSummary(userId));
    }

    @GetMapping("/analytics/weekly-activity")
    public ResponseEntity<WeeklyActivityResponse> getWeeklyActivity(
            @AuthenticationPrincipal Long userId,
            @RequestParam(defaultValue = "0") int weekOffset) {
        return ResponseEntity.ok(dashboardService.getWeeklyActivity(userId, weekOffset));
    }

    @GetMapping("/records/personal")
    public ResponseEntity<List<PersonalRecordResponse>> getPersonalRecords(@AuthenticationPrincipal Long userId) {
        return ResponseEntity.ok(dashboardService.getPersonalRecords(userId));
    }
}
