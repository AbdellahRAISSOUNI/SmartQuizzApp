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
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Servlet pour afficher les résultats d'un quiz
 * 
 * URL: GET /professor/quiz/{id}/results
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/quiz/*/stats")
public class QuizResultsServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuizAttemptDAO attemptDAO;
    private StudentDAO studentDAO;
    private QuestionDAO questionDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.attemptDAO = new QuizAttemptDAO();
        this.studentDAO = new StudentDAO();
        this.questionDAO = new QuestionDAO();
        System.out.println("✅ QuizResultsServlet initialized");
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
            // Extraire l'ID du quiz depuis l'URL
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.length() < 2) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID du quiz manquant");
                return;
            }
            
            String[] pathParts = pathInfo.split("/");
            if (pathParts.length < 3 || !pathParts[2].equals("stats")) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Format d'URL invalide");
                return;
            }
            
            Long quizId = Long.parseLong(pathParts[1]);
            
            // Récupérer le quiz
            Quiz quiz = quizDAO.findById(quizId);
            
            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Quiz introuvable");
                return;
            }
            
            // Vérifier que le quiz appartient au professeur
            if (!quiz.getOwnerId().equals(professorId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "Vous n'avez pas accès à ce quiz");
                return;
            }
            
            // Récupérer toutes les tentatives pour ce quiz
            List<QuizAttempt> attempts = attemptDAO.findByQuizId(quizId);
            
            // Calculer les statistiques
            Map<String, Object> stats = calculateStatistics(attempts, quizId);
            
            // Préparer les attributs
            request.setAttribute("quiz", quiz);
            request.setAttribute("attempts", attempts);
            request.setAttribute("stats", stats);
            request.setAttribute("totalAttempts", attempts.size());
            request.setAttribute("completedAttempts", stats.get("completedAttempts"));
            request.setAttribute("avgScore", stats.get("avgScore"));
            request.setAttribute("avgTime", stats.get("avgTime"));
            request.setAttribute("passRate", stats.get("passRate"));
            request.setAttribute("scoreDistribution", stats.get("scoreDistribution"));
            
            // Forward vers la JSP
            request.getRequestDispatcher("/views/professor/quiz-results.jsp")
                   .forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de quiz invalide");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur de base de données: " + e.getMessage());
        }
    }
    
    /**
     * Calcule les statistiques pour un quiz
     */
    private Map<String, Object> calculateStatistics(List<QuizAttempt> attempts, Long quizId) throws SQLException {
        Map<String, Object> stats = new HashMap<>();
        
        // Filtrer les tentatives complétées
        List<QuizAttempt> completedAttempts = new java.util.ArrayList<>();
        for (QuizAttempt attempt : attempts) {
            if (attempt.getAttemptStatus().isFinished()) {
                completedAttempts.add(attempt);
            }
        }
        
        stats.put("completedAttempts", completedAttempts.size());
        
        if (!completedAttempts.isEmpty()) {
            // Calculer le score moyen
            double avgScore = completedAttempts.stream()
                .mapToDouble(QuizAttempt::getPercentage)
                .average()
                .orElse(0.0);
            stats.put("avgScore", avgScore);
            
            // Calculer le temps moyen
            double avgTime = completedAttempts.stream()
                .filter(a -> a.getEndTime() != null && a.getStartTime() != null)
                .mapToLong(a -> (a.getEndTime().getTime() - a.getStartTime().getTime()) / 60000)
                .average()
                .orElse(0.0);
            stats.put("avgTime", avgTime);
            
            // Calculer le taux de réussite
            long passedCount = completedAttempts.stream()
                .filter(a -> a.getPercentage() >= 50.0)
                .count();
            double passRate = (passedCount * 100.0) / completedAttempts.size();
            stats.put("passRate", passRate);
            
            // Distribution des scores
            Map<String, Integer> scoreDistribution = new HashMap<>();
            for (QuizAttempt attempt : completedAttempts) {
                int percentage = (int) attempt.getPercentage();
                int range = (percentage / 10) * 10;
                String rangeKey = range + "-" + (range + 9) + "%";
                scoreDistribution.put(rangeKey, scoreDistribution.getOrDefault(rangeKey, 0) + 1);
            }
            stats.put("scoreDistribution", scoreDistribution);
        } else {
            stats.put("avgScore", 0.0);
            stats.put("avgTime", 0.0);
            stats.put("passRate", 0.0);
            stats.put("scoreDistribution", new HashMap<>());
        }
        
        return stats;
    }
}

