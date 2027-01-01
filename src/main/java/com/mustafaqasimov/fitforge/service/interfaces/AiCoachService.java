package com.mustafaqasimov.fitforge.service.interfaces;

import com.mustafaqasimov.fitforge.dto.response.AiCoachResponse;

public interface AiCoachService {

    AiCoachResponse generateWeeklyCoach(Long userId, int weeklySteps, String language);
}
