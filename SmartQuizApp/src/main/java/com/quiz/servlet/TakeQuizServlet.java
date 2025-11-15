package com.quiz.servlet;

import com.quiz.dao.QuizDAO;
import com.quiz.dao.QuestionDAO;
import com.quiz.model.Quiz;
import com.quiz.model.Question;
import com.quiz.service.QuizAttemptService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

/**
 * Servlet pour afficher la page de passage du quiz
 * 
 * URL: GET /take-quiz?attemptId=X
 * 
 * Charge le quiz avec toutes ses questions et options
 * puis forward vers take-quiz.jsp
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/take-quiz")
public class TakeQuizServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuestionDAO questionDAO;
    private QuizAttemptService attemptService;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.questionDAO = new QuestionDAO();
        this.attemptService = new QuizAttemptService();
        System.out.println("✅ TakeQuizServlet initialized");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String attemptIdStr = request.getParameter("attemptId");
        
        if (attemptIdStr == null || attemptIdStr.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                "Paramètre attemptId manquant");
            return;
        }
        
        try {
            Long attemptId = Long.parseLong(attemptIdStr);
            
            // Récupérer la tentative
            var attempt = attemptService.getAttempt(attemptId);
            
            if (attempt == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Tentative introuvable");
                return;
            }
            
            // Vérifier que la tentative est en cours
            if (!attempt.getAttemptStatus().isInProgress()) {
                // Rediriger vers les résultats si déjà terminé
                response.sendRedirect(request.getContextPath() + 
                    "/quiz-results?attemptId=" + attemptId);
                return;
            }
            
            // Récupérer le quiz avec toutes ses questions
            Quiz quiz = quizDAO.findById(attempt.getQuizId());
            
            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Quiz introuvable");
                return;
            }
            
            // Les questions sont déjà chargées dans le quiz via findById
            // Si ce n'est pas le cas, les charger explicitement
            if (quiz.getQuestions() == null || quiz.getQuestions().isEmpty()) {
                List<Question> questions = questionDAO.findByQuizId(quiz.getId());
                quiz.setQuestions(questions);
                
                // Charger les options pour chaque question
                for (Question question : questions) {
                    var options = questionDAO.findOptionsByQuestionId(question.getId());
                    question.setOptions(options);
                }
            }
            
            // Vérifier qu'il y a des questions
            if (quiz.getQuestions().isEmpty()) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND,
                    "Ce quiz ne contient aucune question");
                return;
            }
            
            // Préparer les attributs pour la JSP
            request.setAttribute("quiz", quiz);
            request.setAttribute("attemptId", attemptId);
            request.setAttribute("attempt", attempt);
            
            System.out.println("📝 Loading quiz: " + quiz.getTitle() + 
                             ", Questions: " + quiz.getQuestions().size() +
                             ", Attempt: " + attemptId);
            
            // Forward vers la JSP
            request.getRequestDispatcher("/views/student/official/take-quiz.jsp")
                   .forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST,
                "Format d'attemptId invalide");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur de base de données: " + e.getMessage());
        }
    }
}