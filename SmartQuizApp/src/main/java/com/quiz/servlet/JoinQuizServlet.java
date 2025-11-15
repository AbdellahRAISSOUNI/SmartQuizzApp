package com.quiz.servlet;

import com.quiz.dao.QuizDAO;
import com.quiz.dao.StudentDAO;
import com.quiz.dao.QuizShareTokenDAO;
import com.quiz.model.Quiz;
import com.quiz.model.QuizShareToken;
import com.quiz.model.Student;
import com.quiz.service.QuizAttemptService;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet pour rejoindre un quiz via un lien de partage
 * 
 * URLs:
 * - GET /join-quiz?token=XXX : Affiche le formulaire pour entrer les infos
 * - POST /join-quiz : Valide les infos et démarre le quiz
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/join-quiz")
public class JoinQuizServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuizShareTokenDAO tokenDAO;
    private StudentDAO studentDAO;
    private QuizAttemptService attemptService;
    
    @Override
    public void init() throws ServletException {
        this.quizDAO = new QuizDAO();
        this.tokenDAO = new QuizShareTokenDAO();
        this.studentDAO = new StudentDAO();
        this.attemptService = new QuizAttemptService();
        System.out.println("✅ JoinQuizServlet initialized");
    }
    
    /**
     * GET: Affiche la page pour rejoindre le quiz
     * URL: /join-quiz?token=abc123
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String token = request.getParameter("token");
        
        // Si pas de token, afficher la page de saisie du code
        if (token == null || token.isEmpty()) {
            request.getRequestDispatcher("/views/student/official/join-quiz.jsp")
                   .forward(request, response);
            return;
        }
        
        try {
            // Vérifier que le token existe et est valide
            QuizShareToken shareToken = tokenDAO.findByToken(token);
            
            if (shareToken == null) {
                request.setAttribute("error", "Code invalide. Vérifiez le code fourni par votre professeur.");
                request.getRequestDispatcher("/views/student/official/join-quiz.jsp")
                       .forward(request, response);
                return;
            }
            
            // Vérifier l'expiration
            if (shareToken.isExpired()) {
                request.setAttribute("error", "Ce code a expiré. Contactez votre professeur.");
                request.getRequestDispatcher("/views/student/official/join-quiz.jsp")
                       .forward(request, response);
                return;
            }
            
            // Récupérer le quiz
            Quiz quiz = quizDAO.findById(shareToken.getQuizId());
            
            if (quiz == null || !quiz.isActive()) {
                request.setAttribute("error", "Ce quiz n'est plus disponible.");
                request.getRequestDispatcher("/views/student/official/join-quiz.jsp")
                       .forward(request, response);
                return;
            }
            
            // Préparer les données pour la JSP
            request.setAttribute("quiz", quiz);
            request.setAttribute("token", token);
            
            // Afficher la page join-quiz.jsp avec le formulaire pré-rempli
            request.getRequestDispatcher("/views/student/official/join-quiz.jsp")
                   .forward(request, response);
            
        } catch (SQLException e) {
            e.printStackTrace();
            response.sendError(HttpServletResponse.SC_INTERNAL_SERVER_ERROR, 
                "Erreur de base de données: " + e.getMessage());
        }
    }
    
    /**
     * POST: Traite les informations de l'étudiant et démarre le quiz
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Récupérer les paramètres du formulaire
        String token = request.getParameter("token");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String email = request.getParameter("email");
        String studentId = request.getParameter("studentId");
        
        // Validation des champs
        if (token == null || firstName == null || lastName == null || 
            email == null || studentId == null ||
            token.isEmpty() || firstName.isEmpty() || lastName.isEmpty() || 
            email.isEmpty() || studentId.isEmpty()) {
            
            request.setAttribute("error", "Tous les champs sont obligatoires.");
            doGet(request, response);
            return;
        }
        
        try {
            // Vérifier le token
            QuizShareToken shareToken = tokenDAO.findByToken(token);
            
            if (shareToken == null || shareToken.isExpired()) {
                response.sendError(HttpServletResponse.SC_GONE, 
                    "Le lien est invalide ou a expiré.");
                return;
            }
            
            Long quizId = shareToken.getQuizId();
            
            // Vérifier si l'étudiant existe déjà
            Student student = studentDAO.findByEmail(email);
            
            if (student == null) {
                // Créer un nouvel étudiant temporaire
                student = new Student();
                student.setUsername(email.split("@")[0]); // Username from email
                student.setEmail(email);
                student.setPassword("temp_" + System.currentTimeMillis()); // Temporary password
                student.setFirstName(firstName);
                student.setLastName(lastName);
                student.setStudentId(studentId);
                student.setLevel(""); // Can be empty for guest students
                
                Long userId = studentDAO.createStudent(student);
                student.setId(userId);
            }
            
            // Démarrer une nouvelle tentative
            var attempt = attemptService.initializeAttempt(quizId, student.getId());
            
            // Sauvegarder les informations en session
            HttpSession session = request.getSession();
            session.setAttribute("currentAttemptId", attempt.getId());
            session.setAttribute("studentId", student.getId());
            session.setAttribute("quizId", quizId);
            session.setAttribute("studentName", firstName + " " + lastName);
            
            // Rediriger vers la page du quiz
            response.sendRedirect(request.getContextPath() + 
                "/take-quiz?attemptId=" + attempt.getId());
            
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Erreur lors du démarrage du quiz: " + e.getMessage());
            doGet(request, response);
        }
    }
}
