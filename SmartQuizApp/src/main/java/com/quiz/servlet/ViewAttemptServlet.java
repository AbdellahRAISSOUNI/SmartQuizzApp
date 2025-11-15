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
import java.util.List;

/**
 * Servlet pour afficher les détails d'une tentative
 * 
 * URL: GET /professor/attempt/{attemptId}
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/attempt/*")
public class ViewAttemptServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizAttemptDAO attemptDAO;
    private StudentDAO studentDAO;
    private QuizDAO quizDAO;
    private StudentAnswerDAO answerDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    
    @Override
    public void init() throws ServletException {
        this.attemptDAO = new QuizAttemptDAO();
        this.studentDAO = new StudentDAO();
        this.quizDAO = new QuizDAO();
        this.answerDAO = new StudentAnswerDAO();
        this.questionDAO = new QuestionDAO();
        this.optionDAO = new OptionDAO();
        System.out.println("✅ ViewAttemptServlet initialized");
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
            // Extraire l'ID de la tentative depuis l'URL
            String pathInfo = request.getPathInfo();
            if (pathInfo == null || pathInfo.length() < 2) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de tentative manquant");
                return;
            }
            
            Long attemptId = Long.parseLong(pathInfo.substring(1));
            
            // Récupérer la tentative
            QuizAttempt attempt = attemptDAO.findById(attemptId);
            
            if (attempt == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Tentative introuvable");
                return;
            }
            
            // Récupérer le quiz
            Quiz quiz = quizDAO.findById(attempt.getQuizId());
            
            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Quiz introuvable");
                return;
            }
            
            // Vérifier que le professeur est propriétaire du quiz
            if (!quiz.getOwnerId().equals(professorId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, 
                    "Vous n'avez pas accès à cette tentative");
                return;
            }
            
            // Récupérer le student
            Student student = studentDAO.findById(attempt.getStudentId());
            if (student == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, 
                    "Étudiant introuvable pour cette tentative");
                return;
            }
            
            // Récupérer les réponses
            List<StudentAnswer> answers = answerDAO.findByQuizAttemptId(attemptId);
            
            // Charger les questions pour afficher les bonnes réponses
            List<Question> questions = questionDAO.findByQuizId(quiz.getId());
            for (Question q : questions) {
                List<Option> options = optionDAO.findByQuestionId(q.getId());
                q.setOptions(options);
            }
            
            System.out.println("✅ Loaded " + questions.size() + " questions for attempt review");
            
            // Préparer les attributs
            request.setAttribute("attempt", attempt);
            request.setAttribute("quiz", quiz);
            request.setAttribute("student", student);
            request.setAttribute("answers", answers);
            request.setAttribute("questions", questions);
            
            // Forward vers la JSP
            request.setAttribute("returnUrl", request.getContextPath() + "/professor/quiz/" + quiz.getId() + "/stats");
            request.getRequestDispatcher("/views/professor/attempt-details.jsp")
                   .forward(request, response);
            
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de tentative invalide");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur de base de données: " + e.getMessage());
        }
    }
}

