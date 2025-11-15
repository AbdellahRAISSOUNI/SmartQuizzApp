package com.quiz.servlet;

import com.quiz.dao.QuestionBankDAO;
import com.quiz.model.QuestionBankItem;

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
 * Servlet pour afficher la banque de questions
 * 
 * URL: GET /professor/question-bank
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/question-bank")
public class QuestionBankServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuestionBankDAO questionBankDAO;
    
    @Override
    public void init() throws ServletException {
        this.questionBankDAO = new QuestionBankDAO();
        System.out.println("✅ QuestionBankServlet initialized");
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
            // Récupérer toutes les questions de la banque du professeur
            List<QuestionBankItem> questions = questionBankDAO.findByOwnerId(professorId);
            
            // Préparer les attributs
            request.setAttribute("professorName", professorName);
            request.setAttribute("questions", questions);
            request.setAttribute("totalQuestions", questions.size());
            
            // Forward vers la JSP
            request.getRequestDispatcher("/views/professor/question-bank.jsp")
                   .forward(request, response);
            
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur lors du chargement de la banque de questions: " + e.getMessage());
        }
    }
}






