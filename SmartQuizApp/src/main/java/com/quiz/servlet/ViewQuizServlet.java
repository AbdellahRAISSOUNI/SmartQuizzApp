package com.quiz.servlet;

import com.quiz.dao.QuizDAO;
import com.quiz.dao.QuestionDAO;
import com.quiz.dao.QuizAttemptDAO;
import com.quiz.model.Quiz;
import com.quiz.model.QuizAttempt;
import com.quiz.model.Question;
import com.quiz.model.Student;
import java.util.List;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet pour afficher les détails d'un quiz
 * 
 * URL: GET /professor/quiz/{id}
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/quiz/*")
public class ViewQuizServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuizAttemptDAO attemptDAO;
    private QuestionDAO questionDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.attemptDAO = new QuizAttemptDAO();
        this.questionDAO = new QuestionDAO();
        System.out.println("✅ ViewQuizServlet initialized");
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
            if (pathInfo == null || pathInfo.equals("/")) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID du quiz manquant");
                return;
            }
            
            // Extraire l'ID (ex: /123 -> 123)
            String[] pathParts = pathInfo.split("/");
            if (pathParts.length < 2) {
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
            
            // Charger les questions avec leurs options
            List<Question> questions = questionDAO.findByQuizId(quizId);
            quiz.setQuestions(questions);
            System.out.println("✅ Loaded " + questions.size() + " questions for quiz " + quizId);
            
            // Récupérer toutes les tentatives pour ce quiz
            List<QuizAttempt> attempts = attemptDAO.findByQuizId(quizId);
            
            // Calculer les statistiques
            int totalAttempts = attempts.size();
            int completedAttempts = (int) attempts.stream()
                .filter(a -> a.getAttemptStatus().isFinished())
                .count();
            
            double avgScore = attempts.stream()
                .filter(a -> a.getAttemptStatus().isFinished())
                .mapToDouble(QuizAttempt::getPercentage)
                .average()
                .orElse(0.0);
            
            int successCount = (int) attempts.stream()
                .filter(a -> a.getAttemptStatus().isFinished() && a.getPercentage() >= 50.0)
                .count();
            
            double successRate = completedAttempts > 0 ? (successCount * 100.0 / completedAttempts) : 0.0;
            
            // Préparer les attributs
            request.setAttribute("quiz", quiz);
            request.setAttribute("attempts", attempts);
            request.setAttribute("totalAttempts", totalAttempts);
            request.setAttribute("completedAttempts", completedAttempts);
            request.setAttribute("avgScore", avgScore);
            request.setAttribute("successRate", successRate);
            
            // Forward vers la JSP
            request.getRequestDispatcher("/views/professor/quiz-details.jsp")
                   .forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de quiz invalide");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur de base de données: " + e.getMessage());
        }
    }
}

