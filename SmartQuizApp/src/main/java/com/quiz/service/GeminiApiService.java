package com.quiz.service;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.quiz.model.*;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Service pour l'intégration avec Google Gemini API
 * Gère la génération automatique de quiz à partir de texte/PDF
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class GeminiApiService {
    
    private final String apiKey;
    private final String apiUrl;
    private final String model;
    private final double temperature;
    private final int maxTokens;
    private final Gson gson;
    
    /**
     * Constructeur qui charge la configuration depuis gemini.properties
     */
    public GeminiApiService() {
        Properties props = new Properties();
        try {
            props.load(getClass().getClassLoader().getResourceAsStream("gemini.properties"));
            this.apiKey = props.getProperty("gemini.api.key");
            this.apiUrl = props.getProperty("gemini.api.url", 
                "https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent");
            this.model = props.getProperty("gemini.model", "gemini-pro");
            this.temperature = Double.parseDouble(props.getProperty("gemini.temperature", "0.7"));
            this.maxTokens = Integer.parseInt(props.getProperty("gemini.max.tokens", "2048"));
            this.gson = new Gson();
        } catch (IOException e) {
            throw new RuntimeException("Failed to load Gemini API configuration", e);
        }
    }
    
    /**
     * Génère un quiz complet à partir d'un contenu textuel
     * 
     * @param content Le contenu du cours (extrait du PDF)
     * @param title Le titre du quiz
     * @param difficulty Le niveau de difficulté
     * @param questionCount Nombre de questions à générer
     * @param questionType Type de questions (QCM ou QCU)
     * @return Quiz généré avec questions et options
     * @throws IOException En cas d'erreur de communication avec l'API
     */
    public String generateQuiz(String content, int numberOfQuestions, 
            QuestionType questionType, DifficultyLevel difficultyLevel) throws IOException {
        
        // Construire le prompt pour Gemini
    	String prompt = buildQuizPrompt(content, difficultyLevel, numberOfQuestions, questionType);
        
        
        // Appeler l'API Gemini
        String response = callGeminiApi(prompt);
        
      
        
        return response;
    }
    public Quiz generateQuizObject(String content, String title, DifficultyLevel difficulty, 
        int questionCount, QuestionType questionType) throws IOException {
		String response = generateQuiz(content, questionCount, questionType, difficulty);
		return parseQuizFromResponse(response, title, difficulty, questionType);
	}

    
    /**
     * Construit le prompt pour l'API Gemini
     */
    private String buildQuizPrompt(String content, DifficultyLevel difficulty, 
                                   int questionCount, QuestionType questionType) {
        
        String difficultyText = switch (difficulty) {
            case EASY -> "faciles (niveau débutant)";
            case MEDIUM -> "moyennes (niveau intermédiaire)";
            case HARD -> "difficiles (niveau avancé)";
        };
        
        String questionTypeText = questionType == QuestionType.QCM 
            ? "à choix multiples (plusieurs réponses possibles)" 
            : "à choix unique (une seule réponse correcte)";
        
        return String.format("""
            Tu es un expert en création de quiz éducatifs. Génère %d questions %s de type %s 
            basées sur le contenu suivant.
            
            CONTENU DU COURS:
            %s
            
            INSTRUCTIONS:
            1. Crée exactement %d questions pertinentes et bien formulées
            2. Chaque question doit avoir 4 options de réponse (A, B, C, D)
            3. Pour les QCM, il peut y avoir plusieurs bonnes réponses
            4. Pour les QCU, il n'y a qu'une seule bonne réponse
            5. Les questions doivent être de niveau %s
            6. Assure-toi que les questions couvrent différents aspects du contenu
            
            FORMAT DE RÉPONSE (IMPORTANT - Respecte ce format JSON exactement):
            {
              "questions": [
                {
                  "text": "Texte de la question ?",
                  "options": [
                    {"text": "Option A", "isCorrect": true},
                    {"text": "Option B", "isCorrect": false},
                    {"text": "Option C", "isCorrect": false},
                    {"text": "Option D", "isCorrect": false}
                  ],
                  "explanation": "Explication de la réponse correcte"
                }
              ]
            }
            
            GÉNÈRE MAINTENANT LE QUIZ:
            """, 
            questionCount, difficultyText, questionTypeText, content, questionCount, difficultyText);
    }
    
    /**
     * Appelle l'API Gemini et retourne la réponse brute
     */
    private String callGeminiApi(String prompt) throws IOException {
        // Construire l'URL avec la clé API
        String urlString = apiUrl + "?key=" + apiKey;
        URL url = new URL(urlString);
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        
        try {
            // Configurer la requête
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json");
            conn.setDoOutput(true);
            
            // Construire le body de la requête
            JsonObject requestBody = new JsonObject();
            JsonArray contents = new JsonArray();
            JsonObject content = new JsonObject();
            JsonArray parts = new JsonArray();
            JsonObject part = new JsonObject();
            
            part.addProperty("text", prompt);
            parts.add(part);
            content.add("parts", parts);
            contents.add(content);
            requestBody.add("contents", contents);
            
            // Ajouter les paramètres de génération
            JsonObject generationConfig = new JsonObject();
            generationConfig.addProperty("temperature", temperature);
            generationConfig.addProperty("maxOutputTokens", maxTokens);
            requestBody.add("generationConfig", generationConfig);
            
            // Envoyer la requête
            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = requestBody.toString().getBytes(StandardCharsets.UTF_8);
                os.write(input, 0, input.length);
            }
            
            // Lire la réponse
            int responseCode = conn.getResponseCode();
            if (responseCode != 200) {
                throw new IOException("Gemini API returned error code: " + responseCode);
            }
            
            StringBuilder response = new StringBuilder();
            try (BufferedReader br = new BufferedReader(
                    new InputStreamReader(conn.getInputStream(), StandardCharsets.UTF_8))) {
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
            }
            
            // Parser la réponse pour extraire le texte généré
            JsonObject responseJson = JsonParser.parseString(response.toString()).getAsJsonObject();
            JsonArray candidates = responseJson.getAsJsonArray("candidates");
            
            if (candidates != null && candidates.size() > 0) {
                JsonObject firstCandidate = candidates.get(0).getAsJsonObject();
                JsonObject contentObj = firstCandidate.getAsJsonObject("content");
                JsonArray partsArray = contentObj.getAsJsonArray("parts");
                
                if (partsArray != null && partsArray.size() > 0) {
                    JsonObject firstPart = partsArray.get(0).getAsJsonObject();
                    return firstPart.get("text").getAsString();
                }
            }
            
            throw new IOException("Invalid response format from Gemini API");
            
        } finally {
            conn.disconnect();
        }
    }
    
    /**
     * Parse la réponse de Gemini et crée un objet Quiz
     */
    private Quiz parseQuizFromResponse(String response, String title, 
                                      DifficultyLevel difficulty, QuestionType questionType) {
        
        Quiz quiz = new Quiz();
        quiz.setTitle(title);
        quiz.setDifficultyLevel(difficulty);
        quiz.setQuizType(QuizType.TRAINING); // Par défaut
        quiz.setActive(true);
        
        try {
            // Extraire le JSON de la réponse (parfois Gemini ajoute du texte avant/après)
            String jsonContent = extractJsonFromResponse(response);
            
            // Parser le JSON
            JsonObject jsonObject = JsonParser.parseString(jsonContent).getAsJsonObject();
            JsonArray questionsArray = jsonObject.getAsJsonArray("questions");
            
            List<Question> questions = new ArrayList<>();
            int order = 1;
            
            for (int i = 0; i < questionsArray.size(); i++) {
                JsonObject questionObj = questionsArray.get(i).getAsJsonObject();
                
                // Créer la question
                Question question = new Question();
                question.setText(questionObj.get("text").getAsString());
                question.setQuestionType(questionType);
                question.setPoints(1); // 1 point par défaut
                question.setOrder(order++);
                
                // Créer les options
                JsonArray optionsArray = questionObj.getAsJsonArray("options");
                List<Option> options = new ArrayList<>();
                
                for (int j = 0; j < optionsArray.size(); j++) {
                    JsonObject optionObj = optionsArray.get(j).getAsJsonObject();
                    
                    Option option = new Option();
                    option.setText(optionObj.get("text").getAsString());
                    option.setCorrect(optionObj.get("isCorrect").getAsBoolean());
                    option.setOrder(j + 1);
                    
                    options.add(option);
                }
                
                question.setOptions(options);
                questions.add(question);
            }
            
            quiz.setQuestions(questions);
            
        } catch (Exception e) {
            System.err.println("Error parsing Gemini response: " + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("Failed to parse quiz from Gemini response", e);
        }
        
        return quiz;
    }
    
    /**
     * Extrait le contenu JSON de la réponse (supprime le texte avant/après)
     */
    private String extractJsonFromResponse(String response) {
        // Chercher le premier { et le dernier }
        Pattern pattern = Pattern.compile("\\{[^{}]*(?:\\{[^{}]*\\}[^{}]*)*\\}", Pattern.DOTALL);
        Matcher matcher = pattern.matcher(response);
        
        if (matcher.find()) {
            return matcher.group();
        }
        
        // Si pas de JSON trouvé, retourner la réponse telle quelle
        return response;
    }
    
    /**
     * Génère des explications pour les réponses correctes
     * 
     * @param content Le contenu du cours
     * @param question La question
     * @return L'explication générée
     * @throws IOException En cas d'erreur
     */
    public String generateExplanation(String content, Question question) throws IOException {
        String prompt = String.format("""
            Basé sur le contenu suivant, explique pourquoi la réponse à cette question est correcte:
            
            CONTENU:
            %s
            
            QUESTION:
            %s
            
            RÉPONSES CORRECTES:
            %s
            
            Fournis une explication claire et concise (2-3 phrases maximum).
            """,
            content,
            question.getText(),
            question.getCorrectOptions().stream()
                .map(Option::getText)
                .reduce((a, b) -> a + ", " + b)
                .orElse("Aucune")
        );
        
        return callGeminiApi(prompt);
    }
    
    /**
     * Teste la connexion à l'API Gemini
     * 
     * @return true si la connexion fonctionne
     */
    public boolean testConnection() {
        try {
            String response = callGeminiApi("Dis juste 'OK' si tu me reçois.");
            return response != null && !response.isEmpty();
        } catch (IOException e) {
            System.err.println("Gemini API connection test failed: " + e.getMessage());
            return false;
        }
    }
}