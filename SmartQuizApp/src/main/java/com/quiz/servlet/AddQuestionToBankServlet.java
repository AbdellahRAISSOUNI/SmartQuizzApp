package com.quiz.servlet;

import com.quiz.dao.QuestionBankDAO;
import com.quiz.dao.QuestionDAO;
import com.quiz.dao.OptionDAO;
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
 * Servlet pour ajouter des questions à la banque
 * 
 * URL: POST /professor/add-question-to-bank
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/add-question-to-bank")
public class AddQuestionToBankServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuestionBankDAO questionBankDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    
    @Override
    public void init() throws ServletException {
        this.questionBankDAO = new QuestionBankDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        System.out.println("✅ AddQuestionToBankServlet initialized");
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
            String action = request.getParameter("action");
            
            if ("from_quiz".equals(action)) {
                // Ajouter une question depuis un quiz existant
                addQuestionFromQuiz(request, professorId);
            } else if ("manual".equals(action)) {
                // Ajouter une question manuellement
                addQuestionManually(request, professorId);
            } else {
                session.setAttribute("errorMessage", "Action non reconnue.");
                response.sendRedirect(request.getContextPath() + "/professor/question-bank");
                return;
            }
            
            session.setAttribute("successMessage", "Question ajoutée à la banque avec succès.");
            response.sendRedirect(request.getContextPath() + "/professor/question-bank");
            
        } catch (IllegalArgumentException e) {
            session.setAttribute("errorMessage", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/professor/question-bank");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMessage", "Erreur de base de données: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/professor/question-bank");
        }
    }
    
    /**
     * Ajouter une question depuis un quiz existant
     */
    private void addQuestionFromQuiz(HttpServletRequest request, Long professorId) 
            throws SQLException, IllegalArgumentException {
        
        String questionIdParam = request.getParameter("questionId");
        if (questionIdParam == null || questionIdParam.trim().isEmpty()) {
            throw new IllegalArgumentException("ID de question manquant");
        }
        
        Long questionId = Long.parseLong(questionIdParam);
        
        // Récupérer la question
        Question question = questionDAO.findById(questionId);
        if (question == null) {
            throw new IllegalArgumentException("Question introuvable");
        }
        
        // Vérifier que la question appartient à un quiz du professeur
        // (Vous devrez vérifier cela via le quiz)
        
        // Créer une QuestionBankItem à partir de la Question
        QuestionBankItem bankItem = new QuestionBankItem();
        bankItem.setOwnerId(professorId);
        bankItem.setText(question.getText());
        bankItem.setQuestionType(question.getQuestionType());
        bankItem.setPoints(question.getPoints());
        
        // Convertir les options
        List<QuestionBankOption> bankOptions = new ArrayList<>();
        int order = 1;
        for (Option option : question.getOptions()) {
            QuestionBankOption bankOption = new QuestionBankOption();
            bankOption.setText(option.getText());
            bankOption.setIsCorrect(option.isCorrect());
            bankOption.setOrder(order++);
            bankOptions.add(bankOption);
        }
        bankItem.setOptions(bankOptions);
        
        // Sauvegarder dans la banque
        questionBankDAO.create(bankItem);
    }
    
    /**
     * Ajouter une question manuellement
     */
    private void addQuestionManually(HttpServletRequest request, Long professorId) 
            throws SQLException, IllegalArgumentException {
        
        String questionText = request.getParameter("questionText");
        String questionTypeStr = request.getParameter("questionType");
        String pointsStr = request.getParameter("points");
        
        if (questionText == null || questionText.trim().isEmpty()) {
            throw new IllegalArgumentException("Le texte de la question est obligatoire");
        }
        
        QuestionType questionType = QuestionType.fromName(questionTypeStr != null ? questionTypeStr : "QCU");
        int points = 1;
        if (pointsStr != null && !pointsStr.trim().isEmpty()) {
            try {
                points = Integer.parseInt(pointsStr);
            } catch (NumberFormatException e) {
                // Use default
            }
        }
        
        // Créer la question
        QuestionBankItem bankItem = new QuestionBankItem();
        bankItem.setOwnerId(professorId);
        bankItem.setText(questionText.trim());
        bankItem.setQuestionType(questionType);
        bankItem.setPoints(points);
        
        // Parser les options - utiliser une approche plus robuste
        List<QuestionBankOption> bankOptions = new ArrayList<>();
        
        // Debug: Afficher tous les paramètres reçus
        System.out.println("=== Debug: Paramètres reçus ===");
        java.util.Map<String, String[]> parameterMap = request.getParameterMap();
        for (String paramName : parameterMap.keySet()) {
            String[] values = parameterMap.get(paramName);
            System.out.println("Paramètre: " + paramName + " = " + (values != null && values.length > 0 ? values[0] : "null"));
        }
        System.out.println("================================");
        
        // Méthode 1: Chercher dans les noms de paramètres
        java.util.Set<Integer> optionIndices = new java.util.TreeSet<>();
        for (String paramName : parameterMap.keySet()) {
            if (paramName.startsWith("option_") && paramName.endsWith("_text")) {
                try {
                    // Extraire l'index: option_X_text -> X
                    String indexStr = paramName.replace("option_", "").replace("_text", "");
                    int index = Integer.parseInt(indexStr);
                    optionIndices.add(index);
                    System.out.println("Option trouvée avec index: " + index);
                } catch (NumberFormatException e) {
                    System.out.println("Paramètre mal formé ignoré: " + paramName);
                    continue;
                }
            }
        }
        
        // Méthode 2: Si aucune option trouvée, chercher jusqu'à 50 indices
        if (optionIndices.isEmpty()) {
            System.out.println("Aucune option trouvée via noms de paramètres, essai d'indices 0-50...");
            for (int i = 0; i < 50; i++) {
                String optionText = request.getParameter("option_" + i + "_text");
                if (optionText != null) {
                    optionIndices.add(i);
                    System.out.println("Option trouvée à l'index " + i + " via recherche directe");
                }
            }
        }
        
        System.out.println("Nombre d'indices d'options trouvés: " + optionIndices.size());
        
        // Parser chaque option dans l'ordre
        int order = 1;
        for (Integer index : optionIndices) {
            String optionText = request.getParameter("option_" + index + "_text");
            String isCorrectStr = request.getParameter("option_" + index + "_correct");
            
            System.out.println("Index " + index + " - Texte: '" + optionText + "', Correct: " + isCorrectStr);
            
            // Ignorer les options vides ou nulles
            if (optionText != null && !optionText.trim().isEmpty()) {
                QuestionBankOption bankOption = new QuestionBankOption();
                bankOption.setText(optionText.trim());
                bankOption.setIsCorrect("true".equals(isCorrectStr));
                bankOption.setOrder(order++);
                bankOptions.add(bankOption);
                System.out.println("Option valide ajoutée: '" + bankOption.getText() + "' (correct: " + bankOption.getIsCorrect() + ")");
            } else {
                System.out.println("Option vide ignorée à l'index " + index + " (texte: '" + optionText + "')");
            }
        }
        
        System.out.println("Nombre total d'options valides: " + bankOptions.size());
        
        if (bankOptions.size() < 2) {
            // Message d'erreur plus détaillé
            StringBuilder errorMsg = new StringBuilder("Une question doit avoir au moins 2 options valides (non vides). ");
            errorMsg.append("Options trouvées: ").append(bankOptions.size());
            if (optionIndices.isEmpty()) {
                errorMsg.append(". Aucun paramètre 'option_*_text' trouvé dans la requête.");
            } else {
                errorMsg.append(". Indices vérifiés: ").append(optionIndices);
            }
            throw new IllegalArgumentException(errorMsg.toString());
        }
        
        // Vérifier qu'au moins une option est correcte
        boolean hasCorrect = bankOptions.stream().anyMatch(QuestionBankOption::getIsCorrect);
        if (!hasCorrect) {
            throw new IllegalArgumentException("Au moins une option doit être correcte");
        }
        
        bankItem.setOptions(bankOptions);
        
        // Sauvegarder dans la banque
        questionBankDAO.create(bankItem);
    }
}


