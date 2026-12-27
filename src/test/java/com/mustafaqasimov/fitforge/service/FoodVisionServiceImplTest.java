package com.mustafaqasimov.fitforge.service;

import com.mustafaqasimov.fitforge.dto.request.FoodPhotoAnalyzeRequest;
import com.mustafaqasimov.fitforge.dto.response.FoodPhotoAnalysisResponse;
import com.mustafaqasimov.fitforge.exception.error.InvalidOperationException;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.ObjectMapper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

class FoodVisionServiceImplTest {

    private final FoodVisionServiceImpl service = new FoodVisionServiceImpl(new ObjectMapper());

    @Test
    void throwsWhenApiKeyMissing() {
        FoodPhotoAnalyzeRequest req = new FoodPhotoAnalyzeRequest();
        req.setImageBase64("aGVsbG8=");
        req.setMimeType("image/jpeg");

        assertThrows(InvalidOperationException.class, () -> service.analyzeFoodPhoto(req));
    }

    @Test
    void parsesInteractionsStepsJsonCorrectly() {
        String raw = """
                {
                  "id": "v1_test",
                  "status": "completed",
                  "steps": [
                    {
                      "type": "model_output",
                      "content": [
                        {
                          "type": "text",
                          "text": "{\\"mealName\\":\\"Toyuq və düyü\\",\\"estimatedWeightG\\":350,\\"calories\\":520,\\"proteinG\\":42,\\"carbsG\\":55,\\"fatsG\\":12,\\"confidence\\":\\"HIGH\\",\\"summary\\":\\"Qızardılmış toyuq filesi və ağ düyü\\",\\"items\\":[{\\"name\\":\\"Toyuq filesi\\",\\"estimatedGrams\\":150,\\"calories\\":250,\\"proteinG\\":38,\\"carbsG\\":0,\\"fatsG\\":6},{\\"name\\":\\"Düyü\\",\\"estimatedGrams\\":200,\\"calories\\":270,\\"proteinG\\":4,\\"carbsG\\":55,\\"fatsG\\":6}]}"
                        }
                      ]
                    }
                  ]
                }
                """;

        FoodPhotoAnalysisResponse res = service.parseGeminiResponse(raw);
        assertNotNull(res);
        assertEquals("Toyuq və düyü", res.getMealName());
        assertEquals(350, res.getEstimatedWeightG());
        assertEquals(520, res.getCalories());
        assertEquals(42, res.getProteinG());
        assertEquals(55, res.getCarbsG());
        assertEquals(12, res.getFatsG());
        assertEquals("HIGH", res.getConfidence());
        assertEquals(2, res.getItems().size());
        assertEquals(150, res.getItems().get(0).getEstimatedGrams());
    }

    @Test
    void resolvesFallbackModelsInOrder() {
        var models = service.resolveCandidateModels();
        assertEquals(3, models.size());
        assertEquals("gemini-3.6-flash", models.get(0));
        assertEquals("gemini-3.5-flash-lite", models.get(1));
        assertEquals("gemini-3.5-flash", models.get(2));
    }
}
