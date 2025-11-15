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
import java.io.PrintWriter;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;

/**
 * Servlet pour exporter les résultats d'un quiz en CSV
 * 
 * URL: GET /professor/quiz/{id}/export
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/quiz/*/export")
public class ExportResultsServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuizAttemptDAO attemptDAO;
    private StudentDAO studentDAO;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.attemptDAO = new QuizAttemptDAO();
        this.studentDAO = new StudentDAO();
        System.out.println("✅ ExportResultsServlet initialized");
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
            if (pathParts.length < 3 || !pathParts[2].equals("export")) {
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
                response.sendError(HttpServletResponse.SC_FORBIDDEN, 
                    "Vous n'avez pas accès à ce quiz");
                return;
            }
            
            // Récupérer toutes les tentatives pour ce quiz
            List<QuizAttempt> attempts = attemptDAO.findByQuizId(quizId);
            
            // Configurer la réponse pour le téléchargement CSV
            String filename = "quiz-results-" + quizId + "-" + 
                new SimpleDateFormat("yyyyMMddHHmmss").format(new Date()) + ".csv";
            
            response.setContentType("text/csv");
            response.setHeader("Content-Disposition", 
                "attachment; filename=\"" + filename + "\"");
            
            // Écrire le CSV
            PrintWriter writer = response.getWriter();
            
            // En-têtes
            writer.println("Nom d'utilisateur,Nom Complet,Email,ID Étudiant,Score,Max Score,Pourcentage,Statut,Durée (min),Date Début,Date Fin");
            
            // Données
            for (QuizAttempt attempt : attempts) {
                Student student = studentDAO.findById(attempt.getStudentId());
                String username = (student != null) ? student.getUsername() : "Inconnu";
                String studentName = (student != null) ? 
                    student.getFirstName() + " " + student.getLastName() : "Inconnu";
                String email = (student != null) ? student.getEmail() : "";
                String studentId = (student != null) ? student.getStudentId() : "";
                
                String duration = "";
                if (attempt.getStartTime() != null && attempt.getEndTime() != null) {
                    long minutes = (attempt.getEndTime().getTime() - 
                        attempt.getStartTime().getTime()) / 60000;
                    duration = String.valueOf(minutes);
                }
                
                String dateDebut = (attempt.getStartTime() != null) ? 
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(attempt.getStartTime()) : "";
                String dateFin = (attempt.getEndTime() != null) ? 
                    new SimpleDateFormat("yyyy-MM-dd HH:mm").format(attempt.getEndTime()) : "";
                
                writer.println(String.format("%s,%s,%s,%s,%d,%d,%.2f,%s,%s,%s,%s",
                    escapeCSV(username),
                    escapeCSV(studentName),
                    escapeCSV(email),
                    escapeCSV(studentId),
                    attempt.getScore(),
                    attempt.getMaxScore(),
                    attempt.getPercentage(),
                    attempt.getAttemptStatus().name(),
                    duration,
                    dateDebut,
                    dateFin));
            }
            
            writer.flush();
            writer.close();
            
            System.out.println("✅ Exported " + attempts.size() + " attempts for quiz " + quizId);
            
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "ID de quiz invalide");
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR,
                "Erreur de base de données: " + e.getMessage());
        }
    }
    
    /**
     * Échappe les valeurs CSV (gère les virgules et guillemets)
     */
    private String escapeCSV(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"") || value.contains("\n")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}

