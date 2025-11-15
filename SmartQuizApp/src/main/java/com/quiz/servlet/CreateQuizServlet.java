package com.quiz.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet de redirection pour la création de quiz
 * Affiche une page de choix entre création PDF et manuelle
 * 
 * URL: GET /professor/create-quiz
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/create-quiz")
public class CreateQuizServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    
    @Override
    public void init() throws ServletException {
        System.out.println("✅ CreateQuizServlet initialized");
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
        
        // Afficher la page de choix
        request.getRequestDispatcher("/views/professor/create-quiz-choice.jsp")
               .forward(request, response);
    }
}

