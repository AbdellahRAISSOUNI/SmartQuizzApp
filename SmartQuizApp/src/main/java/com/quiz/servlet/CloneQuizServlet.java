package com.quiz.servlet;

import com.quiz.dao.*;
import com.quiz.model.*;
import com.quiz.util.DatabaseConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet pour dupliquer/cloner un quiz
 * 
 * URL: POST /professor/clone-quiz
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/clone-quiz")
public class CloneQuizServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        System.out.println("✅ CloneQuizServlet initialized");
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
        
        Connection conn = null;
        try {
            // Récupérer l'ID du quiz à cloner
            String quizIdParam = request.getParameter("quizId");
            if (quizIdParam == null || quizIdParam.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID du quiz manquant");
                return;
            }
            
            Long quizId = Long.parseLong(quizIdParam);
            
            // Utiliser une transaction pour garantir l'intégrité
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);
            
            // Récupérer le quiz original
            Quiz originalQuiz = quizDAO.findById(quizId, conn);
            if (originalQuiz == null) {
                conn.rollback();
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Quiz introuvable");
                return;
            }
            
            // Vérifier que le quiz appartient au professeur
            if (!originalQuiz.getOwnerId().equals(professorId)) {
                conn.rollback();
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Vous n'êtes pas autorisé");
                return;
            }
            
            // Créer un nouveau quiz avec les mêmes propriétés
            Quiz clonedQuiz = new Quiz();
            clonedQuiz.setTitle(originalQuiz.getTitle() + " (Copie)");
            clonedQuiz.setDescription(originalQuiz.getDescription());
            clonedQuiz.setDifficultyLevel(originalQuiz.getDifficultyLevel());
            clonedQuiz.setTimeLimit(originalQuiz.getTimeLimit());
            clonedQuiz.setQuizType(originalQuiz.getQuizType());
            clonedQuiz.setOwnerId(professorId);
            clonedQuiz.setActive(false); // Nouveau quiz désactivé par défaut
            
            // Créer le quiz dans la base de données
            Long clonedQuizId = quizDAO.create(clonedQuiz);
            System.out.println("✅ Cloned quiz created with ID: " + clonedQuizId);
            
            // Récupérer les questions du quiz original
            List<Question> originalQuestions = questionDAO.findByQuizId(quizId, conn);
            
            // Cloner les questions et options
            int questionOrder = 1;
            for (Question originalQuestion : originalQuestions) {
                // Créer une nouvelle question
                Question clonedQuestion = new Question();
                clonedQuestion.setQuizId(clonedQuizId);
                clonedQuestion.setText(originalQuestion.getText());
                clonedQuestion.setQuestionType(originalQuestion.getQuestionType());
                clonedQuestion.setPoints(originalQuestion.getPoints());
                clonedQuestion.setOrder(questionOrder++);
                
                // Créer la question dans la base de données
                Long clonedQuestionId = questionDAO.create(clonedQuestion, conn);
                System.out.println("✅ Cloned question created with ID: " + clonedQuestionId);
                
                // Cloner les options de la question
                List<Option> originalOptions = originalQuestion.getOptions();
                int optionOrder = 1;
                for (Option originalOption : originalOptions) {
                    Option clonedOption = new Option();
                    clonedOption.setQuestionId(clonedQuestionId);
                    clonedOption.setText(originalOption.getText());
                    clonedOption.setCorrect(originalOption.isCorrect());
                    clonedOption.setOrder(optionOrder++);
                    
                    // Créer l'option dans la base de données
                    optionDAO.create(clonedOption, conn);
                }
                
                System.out.println("✅ Cloned " + originalOptions.size() + " options for question " + clonedQuestionId);
            }
            
            // Commit la transaction
            conn.commit();
            
            System.out.println("✅ Quiz cloned successfully: " + originalQuiz.getTitle() + " -> " + clonedQuiz.getTitle());
            
            // Message de succès
            session.setAttribute("successMessage", 
                "Le quiz \"" + originalQuiz.getTitle() + "\" a été dupliqué avec succès.");
            
            // Rediriger vers le nouveau quiz
            String redirectUrl = request.getParameter("redirectUrl");
            if (redirectUrl != null && !redirectUrl.trim().isEmpty()) {
                response.sendRedirect(redirectUrl);
            } else {
                response.sendRedirect(request.getContextPath() + "/professor/quiz/" + clonedQuizId);
            }
            
        } catch (NumberFormatException e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) {}
            }
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de quiz invalide");
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("❌ Transaction rolled back due to error: " + e.getMessage());
                } catch (SQLException rollbackEx) {
                    System.err.println("❌ Error during rollback: " + rollbackEx.getMessage());
                }
            }
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                "Erreur de base de données: " + e.getMessage());
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException e) {
                    System.err.println("❌ Error closing connection: " + e.getMessage());
                }
            }
        }
    }
}






