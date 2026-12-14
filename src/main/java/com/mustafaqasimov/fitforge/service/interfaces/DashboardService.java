package com.mustafaqasimov.fitforge.service.interfaces;

import com.mustafaqasimov.fitforge.dto.response.DashboardSummaryResponse;
import com.mustafaqasimov.fitforge.dto.response.PersonalRecordResponse;
import com.mustafaqasimov.fitforge.dto.response.WeeklyActivityResponse;

import java.util.List;

public interface DashboardService {
    DashboardSummaryResponse getSummary(Long userId);

    WeeklyActivityResponse getWeeklyActivity(Long userId, int weekOffset);

    List<PersonalRecordResponse> getPersonalRecords(Long userId);
}
