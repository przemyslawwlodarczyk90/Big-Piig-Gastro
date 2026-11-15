package com.example.projektsklep.utils;

import com.example.projektsklep.service.AIAssistantSurveyService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class AIAssistantSurveyResponseTest {

    private AIAssistantSurveyService service;

    @BeforeEach
    void setUp() {
        service = new AIAssistantSurveyService(null);
    }

    @Test
    void processSurveyResponse_IncludesAllSurveyAnswers() {
        AiAssistantSurveyResponse response = new AiAssistantSurveyResponse();
        response.setCuisineType("polska");
        response.setRestaurantSize("20-50 osób");
        response.setBudget("średni");
        response.setFurniturePreferences("nowoczesne");
        response.setDecorationDetails("tak");

        String prompt = service.processSurveyResponse(response);

        assertTrue(prompt.contains("Typ kuchni: Polska kuchnia. Wielkość lokalu: 20-50 osób. Budżet: Średni. "
                + "Preferencje meblowe: Nowoczesne meble. Dekoracje: Zależy na dekoracjach."));
        assertTrue(prompt.contains("każdy w osobnej linii"));
    }
}
