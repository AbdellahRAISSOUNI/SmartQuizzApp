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
 * Servlet pour supprimer un quiz
 * 
 * URL: POST /professor/quiz/{id}/delete
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/delete-quiz")
public class DeleteQuizServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuizAttemptDAO attemptDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.attemptDAO = new QuizAttemptDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        System.out.println("✅ DeleteQuizServlet initialized");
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
            // Récupérer l'ID du quiz depuis le paramètre
            String quizIdParam = request.getParameter("quizId");
            
            if (quizIdParam == null || quizIdParam.isEmpty()) {
                System.err.println("❌ DeleteQuizServlet - Quiz ID parameter is missing");
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID du quiz manquant");
                return;
            }
            
            Long quizId = Long.parseLong(quizIdParam);
            System.out.println("🔍 DeleteQuizServlet - Quiz ID: " + quizId);
            
            // Récupérer le quiz
            Quiz quiz = quizDAO.findById(quizId);
            
            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Quiz introuvable");
                return;
            }
            
            // Vérifier que le quiz appartient au professeur
            if (!quiz.getOwnerId().equals(professorId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, 
                    "Vous n'êtes pas autorisé à supprimer ce quiz");
                return;
            }
            
            // Vérifier s'il y a des tentatives actives ou complétées
            List<QuizAttempt> attempts = attemptDAO.findByQuizId(quizId);
            boolean hasActiveAttempts = attempts.stream()
                .anyMatch(a -> !a.getAttemptStatus().isFinished());
            
            if (hasActiveAttempts) {
                // Rediriger avec un message d'erreur
                response.sendRedirect(request.getContextPath() + 
                    "/professor/quiz/" + quizId + 
                    "?error=Cannot delete quiz with active attempts");
                return;
            }
            
            // Si le quiz a des tentatives complétées, on peut quand même les supprimer
            // mais on va afficher un warning au professeur
            
            // Utiliser une transaction pour garantir l'intégrité des données
            Connection conn = null;
            try {
                conn = DatabaseConnection.getInstance().getConnection();
                conn.setAutoCommit(false); // Désactiver l'auto-commit pour la transaction
                
                // Supprimer toutes les options (cascade devrait s'en charger, mais on le fait explicitement)
                List<Question> questions = questionDAO.findByQuizId(quizId, conn);
                for (Question question : questions) {
                    optionDAO.deleteByQuestionId(question.getId(), conn);
                }
                
                // Supprimer toutes les questions (les QuizAttempts et StudentAnswers seront supprimés par CASCADE)
                for (Question question : questions) {
                    questionDAO.delete(question.getId(), conn);
                }
                
                // Supprimer le quiz lui-même (QuizShareToken sera supprimé par CASCADE)
                quizDAO.delete(quizId, conn);
                
                // Tout s'est bien passé, commit la transaction
                conn.commit();
                
                System.out.println("✅ Quiz deleted with ID: " + quizId);
                
                // Message de succès
                String quizTitle = (quiz.getTitle() != null && !quiz.getTitle().isEmpty()) 
                    ? quiz.getTitle() 
                    : "ce quiz";
                session.setAttribute("successMessage", 
                    "Le quiz \"" + quizTitle + "\" a été supprimé avec succès.");
                
                // Rediriger vers la liste des quiz
                response.sendRedirect(request.getContextPath() + "/professor/quizzes");
                
            } catch (SQLException e) {
                // En cas d'erreur, rollback la transaction
                if (conn != null) {
                    try {
                        conn.rollback();
                        System.err.println("❌ Transaction rolled back due to error: " + e.getMessage());
                    } catch (SQLException rollbackEx) {
                        System.err.println("❌ Error during rollback: " + rollbackEx.getMessage());
                    }
                }
                throw e; // Re-throw pour être géré par le catch externe
            } finally {
                // Restaurer l'auto-commit et fermer la connexion
                if (conn != null) {
                    try {
                        conn.setAutoCommit(true); // Restaurer l'auto-commit
                        conn.close();
                    } catch (SQLException e) {
                        System.err.println("❌ Error closing connection: " + e.getMessage());
                    }
                }
            }
            
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de quiz invalide");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                "Erreur de base de données: " + e.getMessage());
        }
    }
}

