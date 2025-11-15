package com.quiz.servlet;

import com.quiz.dao.*;
import com.quiz.model.*;
import com.quiz.service.GeminiApiService;
import com.quiz.service.PDFProcessingService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.MultipartConfig;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.servlet.http.Part;

import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/**
 * Servlet pour créer un quiz à partir d'un fichier PDF
 * Utilise Google Gemini AI pour générer automatiquement les questions
 * 
 * URL: POST /professor/create-quiz/pdf
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/create-quiz/pdf")
@MultipartConfig(
    fileSizeThreshold = 1024 * 1024,
    maxFileSize = 10 * 1024 * 1024,
    maxRequestSize = 15 * 1024 * 1024
)
public class CreateQuizFromPDFServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    private GeminiApiService geminiService;
    private PDFProcessingService pdfService;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        this.geminiService = new GeminiApiService();
        this.pdfService = new PDFProcessingService();
        System.out.println("✅ CreateQuizFromPDFServlet initialized");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        // Vérifier si le professeur est connecté
        if (session == null || session.getAttribute("professorId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }
        
        // Afficher le formulaire de création
        request.getRequestDispatcher("/views/professor/create-quiz-pdf.jsp")
               .forward(request, response);
    }
    
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        HttpSession session = request.getSession(false);
        
        // Vérifier si le professeur est connecté
        if (session == null || session.getAttribute("professorId") == null) {
            response.sendError(HttpServletResponse.SC_UNAUTHORIZED, "Non autorisé");
            return;
        }
        
        Long professorId = (Long) session.getAttribute("professorId");
        
        try {
            // Récupérer les paramètres du formulaire
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String difficultyStr = request.getParameter("difficulty");
            String timeLimitStr = request.getParameter("timeLimit");
            String numberOfQuestionsStr = request.getParameter("numberOfQuestions");
            String questionTypeStr = request.getParameter("questionType");
            
            // Récupérer le fichier PDF
            Part filePart = request.getPart("pdfFile");
            
            // Validation des champs
            if (title == null || title.trim().isEmpty() ||
                description == null || description.trim().isEmpty() ||
                difficultyStr == null || timeLimitStr == null ||
                numberOfQuestionsStr == null || questionTypeStr == null ||
                filePart == null || filePart.getSize() == 0) {
                
                request.setAttribute("error", "Veuillez remplir tous les champs requis");
                doGet(request, response);
                return;
            }
            
            // Valider le type de fichier
            String contentType = filePart.getContentType();
            if (!contentType.equals("application/pdf")) {
                request.setAttribute("error", "Le fichier doit être un PDF");
                doGet(request, response);
                return;
            }
            
            // Parser les paramètres
            DifficultyLevel difficulty = DifficultyLevel.fromName(difficultyStr);
            Integer timeLimit = Integer.parseInt(timeLimitStr);
            Integer numberOfQuestions = Integer.parseInt(numberOfQuestionsStr);
            QuestionType questionType = QuestionType.fromName(questionTypeStr);
            
            // Valider les limites
            if (numberOfQuestions < 1 || numberOfQuestions > 50) {
                request.setAttribute("error", "Le nombre de questions doit être entre 1 et 50");
                doGet(request, response);
                return;
            }
            
            if (timeLimit < 1 || timeLimit > 300) {
                request.setAttribute("error", "La limite de temps doit être entre 1 et 300 minutes");
                doGet(request, response);
                return;
            }
            
            // Extraire le texte du PDF
            byte[] pdfContent = filePart.getInputStream().readAllBytes();
            String pdfText = pdfService.extractTextFromPDF(pdfContent);
            
            if (pdfText == null || pdfText.trim().isEmpty()) {
                request.setAttribute("error", "Impossible d'extraire le texte du PDF");
                doGet(request, response);
                return;
            }
            
            System.out.println("📄 PDF text extracted: " + pdfText.length() + " characters");
            System.out.println("🤖 Calling Gemini API to generate quiz...");
            
            // Créer le quiz
            Quiz quiz = new Quiz();
            quiz.setTitle(title);
            quiz.setDescription(description);
            quiz.setDifficultyLevel(difficulty);
            quiz.setTimeLimit(timeLimit);
            quiz.setQuizType(QuizType.OFFICIAL);
            quiz.setOwnerId(professorId);
            quiz.setActive(true);
            
            // Appeler Gemini API pour générer les questions
            System.out.println("🤖 Calling Gemini API to generate questions...");
            String geminiResponse = geminiService.generateQuiz(pdfText, numberOfQuestions, questionType, difficulty);
            
            System.out.println("✅ Gemini response received");
            
            // Parser la réponse JSON de Gemini
            List<Question> questions = parseGeminiResponse(geminiResponse, questionType);
            quiz.setQuestions(questions);
            
            // Sauvegarder le quiz
            Long quizId = quizDAO.create(quiz);
            System.out.println("✅ Quiz created with ID: " + quizId);
            
            // Créer les questions et options
            int questionOrder = 1;
            for (Question question : quiz.getQuestions()) {
                question.setQuizId(quizId);
                question.setOrder(questionOrder++);
                
                Long questionId = questionDAO.create(question);
                System.out.println("✅ Question created with ID: " + questionId);
                
                // Créer les options
                int optionOrder = 1;
                for (Option option : question.getOptions()) {
                    option.setQuestionId(questionId);
                    option.setOrder(optionOrder++);
                    optionDAO.create(option);
                }
            }
            
            System.out.println("✅ All questions and options saved!");
            
            // Rediriger vers la page de détails du quiz
            response.sendRedirect(request.getContextPath() + "/professor/quiz/" + quizId + "?success=created");
            
        } catch (IllegalArgumentException e) {
            e.printStackTrace();
            request.setAttribute("error", "Paramètre invalide: " + e.getMessage());
            doGet(request, response);
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Erreur de base de données: " + e.getMessage());
            doGet(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Erreur lors de la génération du quiz: " + e.getMessage());
            doGet(request, response);
        }
    }
    
    /**
     * Parse la réponse JSON de Gemini et crée des objets Question
     */
    private List<Question> parseGeminiResponse(String response, QuestionType questionType) throws Exception {
        List<Question> questions = new ArrayList<>();
        
        try {
            System.out.println("📋 Raw Gemini response:");
            System.out.println(response.substring(0, Math.min(500, response.length())) + "...");
            
            // Extraire le JSON de la réponse (parfois Gemini ajoute du texte avant/après)
            String jsonContent = extractJsonFromResponse(response);
            
            System.out.println("📋 Extracted JSON:");
            System.out.println(jsonContent.substring(0, Math.min(1000, jsonContent.length())) + "...");
            
            // Parser le JSON
            JsonObject jsonObject = JsonParser.parseString(jsonContent).getAsJsonObject();
            
            // Vérifier si la structure est différente
            JsonElement questionsElement = jsonObject.get("questions");
            if (questionsElement == null) {
                System.err.println("❌ No 'questions' key found. Keys in JSON: " + jsonObject.keySet());
                throw new Exception("Response doesn't contain 'questions' key. Please try again.");
            }
            
            JsonArray questionsArray = questionsElement.getAsJsonArray();
            
            if (questionsArray == null || questionsArray.size() == 0) {
                System.err.println("❌ Questions array is empty");
                throw new Exception("No questions generated. Please try again with different settings.");
            }
            
            System.out.println("✅ Found " + questionsArray.size() + " questions");
            
            int order = 1;
            
            for (int i = 0; i < questionsArray.size(); i++) {
                try {
                    JsonObject questionObj = questionsArray.get(i).getAsJsonObject();
                    
                    // Créer la question
                    Question question = new Question();
                    question.setText(questionObj.get("text").getAsString());
                    question.setQuestionType(questionType);
                    question.setPoints(1); // 1 point par défaut
                    question.setOrder(order++);
                    
                    // Créer les options
                    JsonElement optionsElement = questionObj.get("options");
                    if (optionsElement == null || !optionsElement.isJsonArray()) {
                        System.err.println("❌ Question " + i + " has no options array");
                        continue;
                    }
                    
                    JsonArray optionsArray = optionsElement.getAsJsonArray();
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
                    
                } catch (Exception e) {
                    System.err.println("❌ Error parsing question " + i + ": " + e.getMessage());
                    e.printStackTrace();
                }
            }
            
            System.out.println("✅ Parsed " + questions.size() + " questions from Gemini");
            
        } catch (Exception e) {
            System.err.println("❌ Error parsing Gemini response: " + e.getMessage());
            e.printStackTrace();
            throw new Exception("Failed to parse quiz from Gemini response", e);
        }
        
        return questions;
    }
    
    /**
     * Extrait le contenu JSON de la réponse (supprime le texte avant/après)
     */
    private String extractJsonFromResponse(String response) {
        // Recherche d'abord le début du JSON avec "questions"
        int startIdx = response.indexOf("\"questions\"");
        if (startIdx == -1) {
            // Si pas de "questions", chercher juste le premier {
            startIdx = response.indexOf("{");
        } else {
            // Chercher le { qui précède "questions"
            startIdx = response.lastIndexOf("{", startIdx);
        }
        
        if (startIdx == -1) {
            return response;
        }
        
        // Trouver le { de départ correspondant en comptant les accolades
        int braceCount = 0;
        int endIdx = startIdx;
        
        for (int i = startIdx; i < response.length(); i++) {
            char c = response.charAt(i);
            if (c == '{') {
                braceCount++;
            } else if (c == '}') {
                braceCount--;
                if (braceCount == 0) {
                    endIdx = i + 1;
                    break;
                }
            }
        }
        
        if (endIdx > startIdx) {
            return response.substring(startIdx, endIdx);
        }
        
        return response;
    }
}

