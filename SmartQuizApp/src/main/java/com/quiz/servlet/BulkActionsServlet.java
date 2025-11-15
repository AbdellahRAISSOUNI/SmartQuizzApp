package com.quiz.servlet;

import com.quiz.dao.QuizDAO;
import com.quiz.dao.QuestionDAO;
import com.quiz.dao.OptionDAO;
import com.quiz.model.Quiz;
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
import java.util.ArrayList;
import java.util.List;

/**
 * Servlet pour les actions en masse sur les quiz
 * 
 * URL: POST /professor/bulk-actions
 * 
 * Actions supportées:
 * - activate: Activer plusieurs quiz
 * - deactivate: Désactiver plusieurs quiz
 * - delete: Supprimer plusieurs quiz
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/bulk-actions")
public class BulkActionsServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        System.out.println("✅ BulkActionsServlet initialized");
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
            // Récupérer l'action à effectuer
            String action = request.getParameter("action");
            if (action == null || action.trim().isEmpty()) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action manquante");
                return;
            }
            
            // Récupérer les IDs des quiz
            String[] quizIdsParam = request.getParameterValues("quizIds");
            if (quizIdsParam == null || quizIdsParam.length == 0) {
                session.setAttribute("errorMessage", "Aucun quiz sélectionné.");
                response.sendRedirect(request.getContextPath() + "/professor/quizzes");
                return;
            }
            
            // Convertir les IDs en Long
            List<Long> quizIds = new ArrayList<>();
            for (String idStr : quizIdsParam) {
                try {
                    quizIds.add(Long.parseLong(idStr));
                } catch (NumberFormatException e) {
                    System.err.println("❌ Invalid quiz ID: " + idStr);
                }
            }
            
            if (quizIds.isEmpty()) {
                session.setAttribute("errorMessage", "Aucun ID de quiz valide fourni.");
                response.sendRedirect(request.getContextPath() + "/professor/quizzes");
                return;
            }
            
            // Vérifier que tous les quiz appartiennent au professeur
            for (Long quizId : quizIds) {
                Quiz quiz = quizDAO.findById(quizId);
                if (quiz == null || !quiz.getOwnerId().equals(professorId)) {
                    session.setAttribute("errorMessage", "Vous n'êtes pas autorisé à modifier certains quiz.");
                    response.sendRedirect(request.getContextPath() + "/professor/quizzes");
                    return;
                }
            }
            
            // Effectuer l'action
            int successCount = 0;
            String actionMessage = "";
            
            switch (action) {
                case "activate":
                    successCount = bulkActivate(quizIds);
                    actionMessage = successCount + " quiz(s) activé(s) avec succès.";
                    break;
                case "deactivate":
                    successCount = bulkDeactivate(quizIds);
                    actionMessage = successCount + " quiz(s) désactivé(s) avec succès.";
                    break;
                case "delete":
                    successCount = bulkDelete(quizIds);
                    actionMessage = successCount + " quiz(s) supprimé(s) avec succès.";
                    break;
                default:
                    session.setAttribute("errorMessage", "Action non reconnue: " + action);
                    response.sendRedirect(request.getContextPath() + "/professor/quizzes");
                    return;
            }
            
            session.setAttribute("successMessage", actionMessage);
            response.sendRedirect(request.getContextPath() + "/professor/quizzes");
            
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMessage", "Erreur de base de données: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/professor/quizzes");
        }
    }
    
    /**
     * Activer plusieurs quiz
     */
    private int bulkActivate(List<Long> quizIds) throws SQLException {
        int count = 0;
        for (Long quizId : quizIds) {
            Quiz quiz = quizDAO.findById(quizId);
            if (quiz != null && !quiz.isActive()) {
                quiz.setActive(true);
                quizDAO.update(quiz);
                count++;
                System.out.println("✅ Activated quiz: " + quizId);
            }
        }
        return count;
    }
    
    /**
     * Désactiver plusieurs quiz
     */
    private int bulkDeactivate(List<Long> quizIds) throws SQLException {
        int count = 0;
        for (Long quizId : quizIds) {
            Quiz quiz = quizDAO.findById(quizId);
            if (quiz != null && quiz.isActive()) {
                quiz.setActive(false);
                quizDAO.update(quiz);
                count++;
                System.out.println("✅ Deactivated quiz: " + quizId);
            }
        }
        return count;
    }
    
    /**
     * Supprimer plusieurs quiz (avec gestion de transaction)
     */
    private int bulkDelete(List<Long> quizIds) throws SQLException {
        int count = 0;
        Connection conn = null;
        
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);
            
            for (Long quizId : quizIds) {
                try {
                    // Récupérer les questions du quiz
                    List<com.quiz.model.Question> questions = questionDAO.findByQuizId(quizId, conn);
                    
                    // Supprimer les options de chaque question
                    for (com.quiz.model.Question question : questions) {
                        optionDAO.deleteByQuestionId(question.getId(), conn);
                    }
                    
                    // Supprimer les questions
                    for (com.quiz.model.Question question : questions) {
                        questionDAO.delete(question.getId(), conn);
                    }
                    
                    // Supprimer le quiz
                    quizDAO.delete(quizId, conn);
                    
                    count++;
                    System.out.println("✅ Deleted quiz: " + quizId);
                    
                } catch (SQLException e) {
                    System.err.println("❌ Error deleting quiz " + quizId + ": " + e.getMessage());
                    // Continue with next quiz
                }
            }
            
            // Commit toutes les suppressions
            conn.commit();
            
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                    System.err.println("❌ Transaction rolled back due to error: " + e.getMessage());
                } catch (SQLException rollbackEx) {
                    System.err.println("❌ Error during rollback: " + rollbackEx.getMessage());
                }
            }
            throw e;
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
        
        return count;
    }
}






