package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.response.AiCoachResponse;
import com.mustafaqasimov.fitforge.dto.response.DailyNutritionResponse;
import com.mustafaqasimov.fitforge.dto.response.DashboardSummaryResponse;
import com.mustafaqasimov.fitforge.exception.error.InvalidOperationException;
import com.mustafaqasimov.fitforge.service.interfaces.AiCoachService;
import com.mustafaqasimov.fitforge.service.interfaces.DashboardService;
import com.mustafaqasimov.fitforge.service.interfaces.NutritionAndBodyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AiCoachServiceImpl implements AiCoachService {

    private static final String GEMINI_INTERACTIONS_URL =
            "https://generativelanguage.googleapis.com/v1beta/interactions";
    private static final String API_REVISION = "2026-05-20";
    private static final List<String> FALLBACK_MODELS = List.of(
            "gemini-3.5-flash-lite",
            "gemini-3.5-flash"
    );

    private final DashboardService dashboardService;
    private final NutritionAndBodyService nutritionAndBodyService;
    private final ObjectMapper objectMapper;

    @Value("${app.ai.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${app.ai.gemini.model:gemini-3.6-flash}")
    private String geminiModel;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(15))
            .build();

    @Override
    public AiCoachResponse generateWeeklyCoach(Long userId, int weeklySteps, String language) {
        if (geminiApiKey == null || geminiApiKey.isBlank()) {
            throw new InvalidOperationException(
                    "AI food analysis is not configured on the server (GEMINI_API_KEY missing)."
            );
        }

        DashboardSummaryResponse summary = dashboardService.getSummary(userId);
        DailyNutritionResponse nutrition = nutritionAndBodyService.getDailyNutrition(userId, LocalDate.now(ZoneOffset.UTC));
        DashboardSummaryResponse.Kpis kpis = summary.getKpis();

        boolean isAz = language == null || !language.trim().toLowerCase(Locale.ROOT).startsWith("en");
        String langInstruction = isAz
                ? "Respond in natural Azerbaijani."
                : "Respond in natural English.";

        String prompt = String.format(Locale.ROOT,
                "You are an elite personal strength & nutrition coach. %s "
                        + "Analyze this athlete's current week and return a motivating headline, an integer readiness/consistency score (0-100), "
                        + "a 1-2 sentence summary, and exactly 3 short actionable tips (training, nutrition, recovery/steps). "
                        + "Stats: weeklyVolumeKg=%.1f, volumeDeltaPct=%.1f%%, workoutsCompleted=%d/%d, "
                        + "workoutCalories=%d kcal, weeklySteps=%d, bodyWeightKg=%.1f, weightDelta6wKg=%.1f, "
                        + "todayCalories=%d/%d kcal, todayProtein=%d/%dg, todayWater=%d/%d ml.",
                langInstruction,
                kpis.getWeeklyVolumeKg(),
                kpis.getWeeklyVolumeDeltaPct(),
                kpis.getWorkoutsCompleted(),
                kpis.getWorkoutsTarget(),
                kpis.getActiveCaloriesKcal(),
                Math.max(0, weeklySteps),
                kpis.getCurrentBodyWeightKg(),
                kpis.getWeightDelta6wKg(),
                nutrition.getCalories(),
                nutrition.getTargets().getCalories(),
                nutrition.getProteinG(),
                nutrition.getTargets().getProteinG(),
                nutrition.getWaterMl(),
                nutrition.getTargets().getWaterMl()
        );

        return callGeminiCoach(prompt);
    }

    private AiCoachResponse callGeminiCoach(String prompt) {
        List<String> models = resolveCandidateModels();
        int lastStatus = 0;

        for (String model : models) {
            String payload = buildPayload(model, prompt);
            try {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create(GEMINI_INTERACTIONS_URL))
                        .timeout(Duration.ofSeconds(30))
                        .header("Content-Type", "application/json")
                        .header("x-goog-api-key", geminiApiKey.trim())
                        .header("Api-Revision", API_REVISION)
                        .POST(HttpRequest.BodyPublishers.ofString(payload))
                        .build();

                HttpResponse<String> response = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                int status = response.statusCode();
                if (status >= 200 && status < 300) {
                    return parseCoachResponse(response.body());
                }

                lastStatus = status;
                log.warn("Gemini Coach model={} returned status {}", model, status);
                if (status == 429 || status == 503 || status == 502 || status == 504) {
                    continue;
                }
                throw new InvalidOperationException("AI food analysis failed (provider status " + status + ").");
            } catch (InvalidOperationException ex) {
                throw ex;
            } catch (Exception ex) {
                log.warn("Gemini Coach call failed on model={}: {}", model, ex.getMessage());
            }
        }

        if (lastStatus == 429) {
            throw new InvalidOperationException("AI daily free quota reached. Please try again later.");
        }
        if (lastStatus == 503 || lastStatus == 502 || lastStatus == 504) {
            throw new InvalidOperationException("AI service is temporarily experiencing high demand. Please try again in a moment.");
        }
        throw new InvalidOperationException("Could not reach AI food analysis service. Please try again.");
    }

    private List<String> resolveCandidateModels() {
        List<String> candidates = new ArrayList<>();
        String primary = (geminiModel != null && !geminiModel.isBlank()) ? geminiModel.trim() : "gemini-3.6-flash";
        candidates.add(primary);
        for (String fallback : FALLBACK_MODELS) {
            if (!candidates.contains(fallback)) {
                candidates.add(fallback);
            }
        }
        return candidates;
    }

    private String buildPayload(String model, String prompt) {
        Map<String, Object> props = new LinkedHashMap<>();
        props.put("headline", Map.of("type", "string"));
        props.put("score", Map.of("type", "integer"));
        props.put("summary", Map.of("type", "string"));
        props.put("tips", Map.of("type", "array", "items", Map.of("type", "string")));

        Map<String, Object> body = new LinkedHashMap<>();
        body.put("model", model);
        body.put("input", List.of(Map.of("type", "text", "text", prompt)));
        body.put("response_format", Map.of(
                "type", "text",
                "mime_type", "application/json",
                "schema", Map.of(
                        "type", "object",
                        "properties", props,
                        "required", List.of("headline", "score", "summary", "tips")
                )
        ));
        return objectMapper.writeValueAsString(body);
    }

    private AiCoachResponse parseCoachResponse(String rawResponse) {
        JsonNode root = objectMapper.readTree(rawResponse);
        String jsonText = null;
        JsonNode steps = root.path("steps");
        if (steps.isArray()) {
            for (int i = steps.size() - 1; i >= 0; i--) {
                JsonNode step = steps.get(i);
                if ("model_output".equals(step.path("type").asString(""))) {
                    for (JsonNode c : step.path("content")) {
                        if ("text".equals(c.path("type").asString(""))) {
                            jsonText = c.path("text").asString("");
                            break;
                        }
                    }
                    if (jsonText != null) break;
                }
            }
        }
        if ((jsonText == null || jsonText.isBlank()) && root.path("outputs").isArray() && !root.path("outputs").isEmpty()) {
            jsonText = root.path("outputs").get(root.path("outputs").size() - 1).path("text").asString("");
        }
        if (jsonText == null || jsonText.isBlank()) {
            throw new InvalidOperationException("AI returned an empty analysis.");
        }

        JsonNode parsed = objectMapper.readTree(jsonText);
        List<String> tips = new ArrayList<>();
        for (JsonNode tip : parsed.path("tips")) {
            String t = tip.asString("").trim();
            if (!t.isEmpty()) tips.add(t);
        }

        return AiCoachResponse.builder()
                .headline(parsed.path("headline").asString("Weekly Analysis"))
                .score(Math.max(0, Math.min(100, parsed.path("score").asInt(75))))
                .summary(parsed.path("summary").asString(""))
                .tips(tips)
                .build();
    }
}
