package com.mustafaqasimov.fitforge;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import static org.hamcrest.Matchers.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FitForgeApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Test
    void fullEndToEndFlowWorksAndEnforcesValidationAndOwnership() throws Exception {
        // 1. Register user 1
        MvcResult registerRes = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Mustafa",
                                  "email": "mustafa@fitforge.app",
                                  "password": "Password123!"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Set-Cookie"))
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andExpect(jsonPath("$.tokenType").value("Bearer"))
                .andReturn();

        String token1 = objectMapper.readTree(registerRes.getResponse().getContentAsString())
                .get("accessToken").asText();
        String refreshCookie = registerRes.getResponse().getCookie("refresh_token").getValue();

        // 2. Refresh token rotation
        MvcResult refreshRes = mockMvc.perform(post("/api/v1/auth/refresh")
                        .cookie(new jakarta.servlet.http.Cookie("refresh_token", refreshCookie)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").isNotEmpty())
                .andReturn();
        token1 = objectMapper.readTree(refreshRes.getResponse().getContentAsString())
                .get("accessToken").asText();

        // 3. Get & Update user profile
        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.name").value("Mustafa"))
                .andExpect(jsonPath("$.dailyTargets.waterMl").value(3000));

        mockMvc.perform(patch("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "level": "Pro Athlete",
                                  "dailyTargets": { "calories": 2550, "proteinG": 170 }
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.level").value("Pro Athlete"))
                .andExpect(jsonPath("$.dailyTargets.calories").value(2550))
                .andExpect(jsonPath("$.dailyTargets.proteinG").value(170));

        // 4. Search exercises
        MvcResult exercisesRes = mockMvc.perform(get("/api/v1/exercises")
                        .param("muscle", "Chest")
                        .param("equipment", "Barbell")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total", greaterThanOrEqualTo(1)))
                .andReturn();

        long benchExerciseId = objectMapper.readTree(exercisesRes.getResponse().getContentAsString())
                .get("items").get(0).get("id").asLong();

        // 5. Create Routine
        MvcResult routineRes = mockMvc.perform(post("/api/v1/routines")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Push Day",
                                  "difficulty": "Intermediate",
                                  "estimatedDurationMin": 55,
                                  "exercises": [
                                    { "exerciseId": %d, "targetSets": 2, "targetReps": "8-10", "targetWeightKg": 90 }
                                  ]
                                }
                                """.formatted(benchExerciseId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.name").value("Push Day"))
                .andReturn();

        long routineId = objectMapper.readTree(routineRes.getResponse().getContentAsString())
                .get("id").asLong();

        // 6. Start Active Workout Session from Routine
        MvcResult sessionRes = mockMvc.perform(post("/api/v1/workouts/sessions")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "routineId": %d }
                                """.formatted(routineId)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("in_progress"))
                .andExpect(jsonPath("$.exercises[0].sets", hasSize(2)))
                .andReturn();

        JsonNode sessionJson = objectMapper.readTree(sessionRes.getResponse().getContentAsString());
        long sessionId = sessionJson.get("id").asLong();
        long set1Id = sessionJson.get("exercises").get(0).get("sets").get(0).get("id").asLong();
        long set2Id = sessionJson.get("exercises").get(0).get("sets").get(1).get("id").asLong();

        // 7. Validation error check on negative weight
        mockMvc.perform(patch("/api/v1/workouts/sessions/{sessionId}/sets/{setId}", sessionId, set1Id)
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "weightKg": -10, "reps": 5, "completed": true }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error.code").value("VALIDATION_ERROR"))
                .andExpect(jsonPath("$.error.details[0].field").value("weightKg"));

        // 8. Update sets & add a 3rd set, then delete 2nd set
        mockMvc.perform(patch("/api/v1/workouts/sessions/{sessionId}/sets/{setId}", sessionId, set1Id)
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "weightKg": 95, "reps": 5, "completed": true }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));

        mockMvc.perform(delete("/api/v1/workouts/sessions/{sessionId}/sets/{setId}", sessionId, set2Id)
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isNoContent());

        mockMvc.perform(post("/api/v1/workouts/sessions/{sessionId}/exercises/{exerciseId}/sets", sessionId, benchExerciseId)
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "weightKg": 90, "reps": 8, "completed": true }
                                """))
                .andExpect(status().isCreated());

        // 9. Complete session and verify PR + volume + streak
        mockMvc.perform(post("/api/v1/workouts/sessions/{sessionId}/complete", sessionId)
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("completed"))
                .andExpect(jsonPath("$.totalVolumeKg").value(1195.0))
                .andExpect(jsonPath("$.completedSets").value(2))
                .andExpect(jsonPath("$.newPersonalRecords[0].weightKg").value(95.0))
                .andExpect(jsonPath("$.updatedStreakDays").value(1));

        // 9b. Completing another workout on the same day keeps streak at 1
        MvcResult session2Res = mockMvc.perform(post("/api/v1/workouts/sessions")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isCreated())
                .andReturn();
        long session2Id = objectMapper.readTree(session2Res.getResponse().getContentAsString())
                .get("id").asLong();

        mockMvc.perform(post("/api/v1/workouts/sessions/{sessionId}/complete", session2Id)
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.updatedStreakDays").value(1));

        // 10. Nutrition & Body Weight
        mockMvc.perform(post("/api/v1/nutrition/macros/log")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "date": "2026-12-06", "proteinG": 40, "carbsG": 50, "fatsG": 10 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.calories").value(450));

        mockMvc.perform(post("/api/v1/nutrition/water")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "date": "2026-12-06", "deltaMl": 250 }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.waterMl").value(250));

        mockMvc.perform(post("/api/v1/body/weight")
                        .header("Authorization", "Bearer " + token1)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "weightKg": 76.5 }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.weightKg").value(76.5));

        // 11. Dashboard, Analytics, Personal Records
        mockMvc.perform(get("/api/v1/dashboard/summary")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kpis.weeklyVolumeKg").value(1195.0))
                .andExpect(jsonPath("$.kpis.workoutsCompleted").value(2))
                .andExpect(jsonPath("$.kpis.currentBodyWeightKg").value(76.5));

        mockMvc.perform(get("/api/v1/analytics/weekly-activity")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.days", hasSize(7)));

        mockMvc.perform(get("/api/v1/records/personal")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].weightKg").value(95.0));

        // 12. Ownership check: Register user 2 and try to delete user 1's routine -> 403 Forbidden
        MvcResult user2Res = mockMvc.perform(post("/api/v1/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "name": "Other",
                                  "email": "other@fitforge.app",
                                  "password": "Password123!"
                                }
                                """))
                .andExpect(status().isCreated())
                .andReturn();
        String token2 = objectMapper.readTree(user2Res.getResponse().getContentAsString())
                .get("accessToken").asText();

        mockMvc.perform(delete("/api/v1/routines/{id}", routineId)
                        .header("Authorization", "Bearer " + token2))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("FORBIDDEN"));

        // 13. Swagger / OpenAPI docs & Actuator health accessible without auth, X-Request-Id returned
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Request-Id"))
                .andExpect(jsonPath("$.info.title").value("FitForge Backend API"))
                .andExpect(jsonPath("$.components.securitySchemes.bearerAuth").exists());

        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("UP"));

        mockMvc.perform(get("/api/v1/health"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("ok"));

        // 14. Logout immediately revokes the access token JTI
        mockMvc.perform(post("/api/v1/auth/logout")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + token1))
                .andExpect(status().isUnauthorized());

        // 15. Re-login, export user data, test logout-all, and delete account
        MvcResult reloginRes = mockMvc.perform(post("/api/v1/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email": "mustafa@fitforge.app",
                                  "password": "Password123!"
                                }
                                """))
                .andExpect(status().isOk())
                .andReturn();
        String freshToken = objectMapper.readTree(reloginRes.getResponse().getContentAsString())
                .get("accessToken").asText();

        mockMvc.perform(get("/api/v1/users/me/export")
                        .header("Authorization", "Bearer " + freshToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.profile.email").value("mustafa@fitforge.app"))
                .andExpect(jsonPath("$.workoutSessions", hasSize(2)));

        mockMvc.perform(delete("/api/v1/users/me")
                        .header("Authorization", "Bearer " + freshToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/v1/users/me")
                        .header("Authorization", "Bearer " + freshToken))
                .andExpect(status().isUnauthorized());

        // 16. Trusted vs untrusted X-Forwarded-For in RateLimitingFilter
        var rateFilter = new com.mustafaqasimov.fitforge.security.RateLimitingFilter("10.0.0.1");
        var trustedReq = new org.springframework.mock.web.MockHttpServletRequest();
        trustedReq.setRemoteAddr("10.0.0.1");
        trustedReq.addHeader("X-Forwarded-For", "203.0.113.50, 10.0.0.1");
        org.junit.jupiter.api.Assertions.assertEquals("203.0.113.50", rateFilter.extractClientIp(trustedReq));

        var untrustedReq = new org.springframework.mock.web.MockHttpServletRequest();
        untrustedReq.setRemoteAddr("198.51.100.99");
        untrustedReq.addHeader("X-Forwarded-For", "203.0.113.50");
        org.junit.jupiter.api.Assertions.assertEquals("198.51.100.99", rateFilter.extractClientIp(untrustedReq));
    }
}
