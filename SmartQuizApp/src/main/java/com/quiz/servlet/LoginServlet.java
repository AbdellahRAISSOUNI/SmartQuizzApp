// ==================== 1. LoginServlet.java ====================
package com.quiz.servlet;

import com.quiz.dao.UserDAO;
import com.quiz.model.User;
import com.quiz.model.UserRole;
import com.quiz.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;

/**
 * Servlet pour gérer l'authentification des utilisateurs
 * 
 * Endpoints:
 * - GET /login : Affiche la page de connexion
 * - POST /login : Traite les informations de connexion
 * - GET /logout : Déconnexion
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    private UserDAO userDAO;
    
    @Override
    public void init() throws ServletException {
        this.userDAO = new UserDAO();
        System.out.println("✅ LoginServlet initialized");
    }
    
    /**
     * GET: Affiche la page de connexion
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        // Si déjà connecté, rediriger vers le dashboard approprié
        HttpSession session = request.getSession(false);
        if (session != null && session.getAttribute("userId") != null) {
            String role = (String) session.getAttribute("userRole");
            redirectToDashboard(response, request.getContextPath(), role);
            return;
        }
        
        // Afficher la page de login
        request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
    }
    
    /**
     * POST: Traite la connexion
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        String email = request.getParameter("email");
        String password = request.getParameter("password");
        String remember = request.getParameter("remember");
        
        // Validation
        if (email == null || email.trim().isEmpty() || 
            password == null || password.trim().isEmpty()) {
            request.setAttribute("error", "Email et mot de passe sont requis");
            request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
            return;
        }
        
        try {
            // Chercher l'utilisateur par email
            User user = userDAO.findByEmail(email.trim());
            
            if (user == null) {
                request.setAttribute("error", "Email ou mot de passe incorrect");
                request.setAttribute("email", email);
                request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
                return;
            }
            
            // Vérifier le mot de passe
            if (!PasswordUtil.verifyPasswordSha256Hex(password, user.getPassword())) {
                request.setAttribute("error", "Email ou mot de passe incorrect");
                request.setAttribute("email", email);
                request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
                return;
            }
            

            
            // Créer la session
            HttpSession session = request.getSession(true);
            session.setAttribute("userId", user.getId());
            session.setAttribute("userEmail", user.getEmail());
            session.setAttribute("userName", user.getFirstName() + " " + user.getLastName());
            session.setAttribute("userRole", user.getRole().getName());
            session.setAttribute("loginTime", System.currentTimeMillis());
            
            // Attributs spécifiques selon le rôle
            if (user.getRole() == UserRole.STUDENT) {
                session.setAttribute("studentId", user.getId());
                session.setAttribute("studentName", user.getFirstName() + " " + user.getLastName());
            } else if (user.getRole() == UserRole.PROFESSOR) {
                session.setAttribute("professorId", user.getId());
                session.setAttribute("professorName", user.getFirstName() + " " + user.getLastName());
            }
            
            // Durée de la session (30 minutes par défaut)
            session.setMaxInactiveInterval(30 * 60);
            
            System.out.println("✅ User logged in: " + user.getEmail() + 
                             " (" + user.getRole().getName() + ")");
            
            // Rediriger vers le dashboard approprié
            redirectToDashboard(response, request.getContextPath(), user.getRole().getName());
            
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("error", "Erreur de connexion à la base de données");
            request.getRequestDispatcher("/views/auth/login.jsp").forward(request, response);
        }
    }
    
    /**
     * Redirige vers le dashboard approprié selon le rôle
     */
    private void redirectToDashboard(HttpServletResponse response, String contextPath, String role) 
            throws IOException {
        if (role.equals(UserRole.PROFESSOR.getName())) {
            response.sendRedirect(contextPath + "/professor/dashboard");
        } else if (role.equals(UserRole.STUDENT.getName())) {
            response.sendRedirect(contextPath + "/student/dashboard");
        } else {
            response.sendRedirect(contextPath + "/");
        }
    }
}

