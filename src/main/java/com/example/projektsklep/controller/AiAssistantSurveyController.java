package com.example.projektsklep.controller;

import com.example.projektsklep.service.AIAssistantSurveyService;
import com.example.projektsklep.service.SurveyQuota;
import com.example.projektsklep.utils.AiAssistantSurveyResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.security.Principal;
import java.util.List;

@Controller
public class AiAssistantSurveyController {
    private static final Logger logger = LoggerFactory.getLogger(AiAssistantSurveyController.class);

    private final AIAssistantSurveyService aiAssistantSurveyService;
    private final SurveyQuota quota;

    public AiAssistantSurveyController(AIAssistantSurveyService aiAssistantSurveyService, SurveyQuota quota) {
        this.aiAssistantSurveyService = aiAssistantSurveyService;
        this.quota = quota;
    }

    @GetMapping("/survey")
    public String showSurveyForm() {
        return "ai_assistant_survey_form";
    }

    @PostMapping("/survey")
    public String handleSurveySubmit(@ModelAttribute AiAssistantSurveyResponse surveyResponse, Principal principal, Model model) {
        if (!quota.tryAcquire(principal.getName())) {
            model.addAttribute("error", "Wykorzystano dzienny limit zapytań do asystenta. Spróbuj ponownie jutro.");
            return "ai_assistant_survey_form";
        }
        try {
            List<String> shoppingList = aiAssistantSurveyService.generateShoppingList(surveyResponse);
            model.addAttribute("shoppingList", shoppingList);
        } catch (Exception e) {
            logger.warn("Asystent AI niedostepny: {}", e.getMessage());
            model.addAttribute("error", "Przepraszamy, wystąpił problem. Spróbuj ponownie później.");
            return "ai_assistant_survey_form";
        }
        return "ai_assistant_survey_result";
    }
}
