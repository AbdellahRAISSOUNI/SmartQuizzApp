package com.quiz.servlet;

import com.quiz.dao.QuizDAO;
import com.quiz.dao.QuizAttemptDAO;
import com.quiz.model.Quiz;
import com.quiz.model.QuizStatistics;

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
 * Servlet pour lister tous les quiz d'un professeur
 * 
 * URL: GET /professor/quizzes
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/quizzes")
public class ListQuizzesServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuizAttemptDAO attemptDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.attemptDAO = new QuizAttemptDAO();
        System.out.println("✅ ListQuizzesServlet initialized");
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
        String professorName = (String) session.getAttribute("professorName");
        
        try {
            // Récupérer tous les quiz du professeur
            List<Quiz> quizzes = quizDAO.findByOwnerId(professorId);
            
            // Calculer les statistiques pour chaque quiz
            Map<Long, QuizStatistics> statisticsMap = new HashMap<>();
            for (Quiz quiz : quizzes) {
                QuizStatistics stats = attemptDAO.calculateStatistics(quiz.getId());
                statisticsMap.put(quiz.getId(), stats);
                System.out.println("📊 Quiz " + quiz.getId() + " (" + quiz.getTitle() + "): " +
                    stats.getTotalAttempts() + " tentatives, " + 
                    stats.getAverageScoreFormatted() + " moyenne");
            }
            
            // Préparer les attributs
            request.setAttribute("professorName", professorName);
            request.setAttribute("quizzes", quizzes);
            request.setAttribute("totalQuizzes", quizzes.size());
            request.setAttribute("statisticsMap", statisticsMap);
            
            // Forward vers la JSP
            request.getRequestDispatcher("/views/professor/quiz-list.jsp")
                   .forward(request, response);
            
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur lors du chargement des quiz: " + e.getMessage());
        }
    }
}

