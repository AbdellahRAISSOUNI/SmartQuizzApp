package com.quiz.servlet;

import com.quiz.dao.*;
import com.quiz.model.*;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet pour créer un quiz manuellement
 * Suit exactement le même pattern que CreateQuizFromPDFServlet
 * 
 * URL: GET /professor/create-quiz/manual (affiche le formulaire)
 *      POST /professor/create-quiz/manual (sauvegarde le quiz)
 * 
 * @author Smart Quiz Team
 * @version 2.0 - Recreated from scratch
 */
@WebServlet("/professor/create-quiz/manual")
public class CreateQuizManualServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    private QuestionBankDAO questionBankDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        this.questionBankDAO = new QuestionBankDAO();
        System.out.println("✅ CreateQuizManualServlet v2.0 initialized");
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
        
        Long professorId = (Long) session.getAttribute("professorId");
        
        try {
            // Charger les questions de la banque pour permettre l'import
            java.util.List<com.quiz.model.QuestionBankItem> bankQuestions = questionBankDAO.findByOwnerId(professorId);
            request.setAttribute("bankQuestions", bankQuestions);
        } catch (SQLException e) {
            System.err.println("Error loading question bank: " + e.getMessage());
            // Continue without bank questions
        }
        
        // Afficher le formulaire
        request.getRequestDispatcher("/views/professor/create-quiz-manual.jsp")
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
            // Récupérer les paramètres du quiz (même validation que PDF servlet)
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String difficultyStr = request.getParameter("difficulty");
            String timeLimitStr = request.getParameter("timeLimit");
            
            // Validation des champs obligatoires
            if (title == null || title.trim().isEmpty()) {
                request.setAttribute("error", "Le titre est obligatoire");
                doGet(request, response);
                return;
            }
            
            if (description == null) {
                description = "";
            }
            
            // Valider et parser la difficulté
            DifficultyLevel difficulty;
            try {
                difficulty = DifficultyLevel.fromName(difficultyStr);
                if (difficulty == null) {
                    request.setAttribute("error", "Niveau de difficulté invalide");
                    doGet(request, response);
                    return;
                }
            } catch (IllegalArgumentException e) {
                request.setAttribute("error", "Niveau de difficulté invalide: " + e.getMessage());
                doGet(request, response);
                return;
            }
            
            // Valider et parser la limite de temps
            Integer timeLimit = null;
            if (timeLimitStr != null && !timeLimitStr.trim().isEmpty()) {
                try {
                    timeLimit = Integer.parseInt(timeLimitStr);
                    if (timeLimit < 1 || timeLimit > 300) {
                        request.setAttribute("error", "La limite de temps doit être entre 1 et 300 minutes");
                        doGet(request, response);
                        return;
                    }
                } catch (NumberFormatException e) {
                    request.setAttribute("error", "La limite de temps doit être un nombre valide");
                    doGet(request, response);
                    return;
                }
            }
            
            // Parser les questions depuis les paramètres
            List<Question> questions = new ArrayList<>();
            
            // Vérifier s'il y a des questions importées de la banque
            String[] importedQuestionIds = request.getParameterValues("importedQuestionIds");
            if (importedQuestionIds != null && importedQuestionIds.length > 0) {
                // Importer les questions de la banque
                for (String questionIdStr : importedQuestionIds) {
                    try {
                        Long questionBankId = Long.parseLong(questionIdStr);
                        com.quiz.model.QuestionBankItem bankItem = questionBankDAO.findById(questionBankId);
                        if (bankItem != null && bankItem.getOwnerId().equals(professorId)) {
                            // Convertir QuestionBankItem en Question
                            Question question = convertBankItemToQuestion(bankItem, questions.size() + 1);
                            questions.add(question);
                        }
                    } catch (NumberFormatException | SQLException e) {
                        System.err.println("Error importing question from bank: " + e.getMessage());
                    }
                }
            }
            
            // Ajouter les questions manuelles
            List<Question> manualQuestions = parseQuestionsFromRequest(request);
            questions.addAll(manualQuestions);
            
            if (questions.isEmpty()) {
                request.setAttribute("error", "Vous devez ajouter au moins une question au quiz");
                doGet(request, response);
                return;
            }
            
            // Réorganiser l'ordre des questions
            for (int i = 0; i < questions.size(); i++) {
                questions.get(i).setOrder(i + 1);
            }
            
            // Valider que chaque question a au moins une réponse correcte
            for (int i = 0; i < questions.size(); i++) {
                Question question = questions.get(i);
                boolean hasCorrectAnswer = question.getOptions().stream()
                    .anyMatch(Option::isCorrect);
                
                if (!hasCorrectAnswer) {
                    request.setAttribute("error", "La question " + (i + 1) + " doit avoir au moins une réponse correcte");
                    doGet(request, response);
                    return;
                }
                
                if (question.getOptions().size() < 2) {
                    request.setAttribute("error", "La question " + (i + 1) + " doit avoir au moins 2 options");
                    doGet(request, response);
                    return;
                }
            }
            
            // Créer le quiz (même pattern que PDF servlet)
            Quiz quiz = new Quiz();
            quiz.setTitle(title.trim());
            quiz.setDescription(description.trim());
            quiz.setDifficultyLevel(difficulty);
            quiz.setTimeLimit(timeLimit);
            quiz.setQuizType(QuizType.OFFICIAL); // Même type que les quiz PDF
            quiz.setOwnerId(professorId);
            quiz.setActive(true);
            
            // Sauvegarder le quiz
            Long quizId = quizDAO.create(quiz);
            System.out.println("✅ Manual Quiz created with ID: " + quizId);
            
            // Créer les questions et options (même pattern que PDF servlet)
            int questionOrder = 1;
            for (Question question : questions) {
                question.setQuizId(quizId);
                question.setOrder(questionOrder++);
                
                Long questionId = questionDAO.create(question);
                System.out.println("✅ Question created with ID: " + questionId + " - Text: " + question.getText());
                
                // Créer les options
                int optionOrder = 1;
                for (Option option : question.getOptions()) {
                    option.setQuestionId(questionId);
                    option.setOrder(optionOrder++);
                    optionDAO.create(option);
                    System.out.println("  - Option " + option.getOrder() + ": " + option.getText() + " (correct: " + option.isCorrect() + ")");
                }
            }
            
            System.out.println("✅ All " + questions.size() + " questions and options saved!");
            
            // Rediriger vers la page de détails (même pattern que PDF servlet)
            response.sendRedirect(request.getContextPath() + "/professor/quiz/" + quizId + "?success=created");
            
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Erreur de base de données: " + e.getMessage());
            doGet(request, response);
        } catch (Exception e) {
            e.printStackTrace();
            request.setAttribute("error", "Erreur lors de la création du quiz: " + e.getMessage());
            doGet(request, response);
        }
    }
    
    /**
     * Parse les questions depuis les paramètres de la requête
     * Format attendu: questions[0][text], questions[0][options][0][text], etc.
     */
    private List<Question> parseQuestionsFromRequest(HttpServletRequest request) {
        List<Question> questions = new ArrayList<>();
        int questionIndex = 0;
        
        // Chercher les questions avec le format: questions[0][text], questions[0][options][0][text], etc.
        while (true) {
            String questionText = request.getParameter("questions[" + questionIndex + "][text]");
            
            if (questionText == null || questionText.trim().isEmpty()) {
                break; // Plus de questions
            }
            
            // Créer la question
            Question question = new Question();
            question.setText(questionText.trim());
            question.setQuestionType(QuestionType.QCU); // Par défaut QCU
            question.setPoints(1); // 1 point par défaut
            
            // Parser les options
            List<Option> options = new ArrayList<>();
            int optionIndex = 0;
            
            while (true) {
                String optionText = request.getParameter("questions[" + questionIndex + "][options][" + optionIndex + "][text]");
                String isCorrectStr = request.getParameter("questions[" + questionIndex + "][options][" + optionIndex + "][correct]");
                
                if (optionText == null || optionText.trim().isEmpty()) {
                    break; // Plus d'options pour cette question
                }
                
                Option option = new Option();
                option.setText(optionText.trim());
                option.setCorrect("true".equals(isCorrectStr));
                
                options.add(option);
                optionIndex++;
            }
            
            question.setOptions(options);
            questions.add(question);
            
            questionIndex++;
        }
        
        return questions;
    }
    
    /**
     * Convertir une QuestionBankItem en Question
     */
    private Question convertBankItemToQuestion(com.quiz.model.QuestionBankItem bankItem, int order) {
        Question question = new Question();
        question.setText(bankItem.getText());
        question.setQuestionType(bankItem.getQuestionType());
        question.setPoints(bankItem.getPoints());
        question.setOrder(order);
        
        // Convertir les options
        List<Option> options = new ArrayList<>();
        int optionOrder = 1;
        for (com.quiz.model.QuestionBankOption bankOption : bankItem.getOptions()) {
            Option option = new Option();
            option.setText(bankOption.getText());
            option.setCorrect(bankOption.getIsCorrect());
            option.setOrder(optionOrder++);
            options.add(option);
        }
        question.setOptions(options);
        
        return question;
    }
}
