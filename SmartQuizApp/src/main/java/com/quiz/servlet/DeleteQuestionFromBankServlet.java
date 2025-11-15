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

/**
 * Servlet pour supprimer une question de la banque
 * 
 * URL: POST /professor/delete-question-from-bank
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/delete-question-from-bank")
public class DeleteQuestionFromBankServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuestionBankDAO questionBankDAO;
    
    @Override
    public void init() throws ServletException {
        this.questionBankDAO = new QuestionBankDAO();
        System.out.println("✅ DeleteQuestionFromBankServlet initialized");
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
            String questionIdParam = request.getParameter("questionId");
            if (questionIdParam == null || questionIdParam.trim().isEmpty()) {
                session.setAttribute("errorMessage", "ID de question manquant");
                response.sendRedirect(request.getContextPath() + "/professor/question-bank");
                return;
            }
            
            Long questionId = Long.parseLong(questionIdParam);
            
            // Vérifier que la question appartient au professeur
            QuestionBankItem question = questionBankDAO.findById(questionId);
            if (question == null || !question.getOwnerId().equals(professorId)) {
                session.setAttribute("errorMessage", "Vous n'êtes pas autorisé à supprimer cette question");
                response.sendRedirect(request.getContextPath() + "/professor/question-bank");
                return;
            }
            
            // Supprimer la question
            questionBankDAO.delete(questionId);
            
            session.setAttribute("successMessage", "Question supprimée de la banque avec succès.");
            response.sendRedirect(request.getContextPath() + "/professor/question-bank");
            
        } catch (NumberFormatException e) {
            session.setAttribute("errorMessage", "ID de question invalide");
            response.sendRedirect(request.getContextPath() + "/professor/question-bank");
        } catch (SQLException e) {
            e.printStackTrace();
            session.setAttribute("errorMessage", "Erreur de base de données: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/professor/question-bank");
        }
    }
}






