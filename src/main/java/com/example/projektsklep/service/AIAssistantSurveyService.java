package com.example.projektsklep.service;

import com.example.projektsklep.utils.AiAssistantSurveyResponse;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Set;

@Service
public class AIAssistantSurveyService {

    private static final Set<String> RESTAURANT_SIZES = Set.of("do 20 osób", "20-50 osób", "50-100 osób");

    private final OpenAiClient openAiClient;

    public AIAssistantSurveyService(OpenAiClient openAiClient) {
        this.openAiClient = openAiClient;
    }

    public List<String> generateShoppingList(AiAssistantSurveyResponse response) throws Exception {
        String text = openAiClient.complete(processSurveyResponse(response));
        return Arrays.stream(text.split("\\R"))
                .map(line -> line.replace("**", "").replaceFirst("^\\s*(?:[-*•]|\\d+[.)])\\s+", "").trim())
                .filter(line -> !line.isEmpty())
                .toList();
    }

    public String processSurveyResponse(AiAssistantSurveyResponse response) {
        StringBuilder prompt = new StringBuilder("Pomóż mi stworzyć biznes plan - listę zakupów dla nowo otwieranej restauracji. ");
        prompt.append("Typ kuchni: ").append(mapCuisineType(response.getCuisineType())).append(". ");
        prompt.append("Wielkość lokalu: ").append(mapRestaurantSize(response.getRestaurantSize())).append(". ");
        prompt.append("Budżet: ").append(mapBudget(response.getBudget())).append(". ");
        prompt.append("Preferencje meblowe: ").append(mapFurniturePreferences(response.getFurniturePreferences())).append(". ");
        prompt.append("Dekoracje: ").append(mapDecorationDetails(response.getDecorationDetails())).append(".");
        prompt.append(" Weź pod uwagę wszystkie powyższe informacje, także wielkość lokalu. "
                + "Podaj przedmioty do kupienia wraz z ilością, każdy w osobnej linii, zwykłym tekstem bez formatowania. "
                + "Na końcu dopisz parę zdań o urządzaniu lokalu.");
        return prompt.toString();
    }

    private String mapCuisineType(String cuisineType) {
        return switch (cuisineType == null ? "" : cuisineType) {
            case "polska" -> "Polska kuchnia";
            case "włoska" -> "Włoska kuchnia";
            case "grecka" -> "Grecka kuchnia";
            case "kebab" -> "Kebab";
            case "lodziarnia" -> "Lodziarnia";
            default -> "Nieokreślony typ kuchni";
        };
    }

    // Wartosc pochodzi z formularza, wiec do promptu trafiaja tylko znane opcje.
    private String mapRestaurantSize(String size) {
        return size != null && RESTAURANT_SIZES.contains(size) ? size : "Nieokreślona";
    }

    private String mapBudget(String budget) {
        return switch (budget == null ? "" : budget) {
            case "niski" -> "Niski";
            case "średni" -> "Średni";
            case "wysoki" -> "Wysoki";
            default -> "Nieokreślony budżet";
        };
    }

    private String mapFurniturePreferences(String furniturePreferences) {
        return switch (furniturePreferences == null ? "" : furniturePreferences) {
            case "nowoczesne" -> "Nowoczesne meble";
            case "klasyczne" -> "Klasyczne meble";
            case "vintage" -> "Meble vintage";
            default -> "Nieokreślone preferencje meblowe";
        };
    }

    private String mapDecorationDetails(String decorationDetails) {
        return "tak".equals(decorationDetails) ? "Zależy na dekoracjach" : "Nie zależy na dekoracjach";
    }
}
