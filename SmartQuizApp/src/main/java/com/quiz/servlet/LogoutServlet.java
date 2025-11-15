// ==================== 2. LogoutServlet.java ====================
package com.quiz.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

/**
 * Servlet pour gérer la déconnexion
 * 
 * URL: GET /logout
 */
@WebServlet("/logout")
public class LogoutServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        doGet(request, response); // délègue à GET pour éviter la duplication
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        HttpSession session = request.getSession(false);
        if (session != null) {
            String userEmail = (String) session.getAttribute("userEmail");
            System.out.println("🚪 User logged out: " + userEmail);
            session.invalidate();
        }

        // (optionnel) invalider le cookie JSESSIONID côté client
        jakarta.servlet.http.Cookie kill = new jakarta.servlet.http.Cookie("JSESSIONID", "");
        kill.setMaxAge(0);
        kill.setHttpOnly(true);
        // Important: le path doit correspondre à celui du cookie émis
        String ctx = request.getContextPath();
        kill.setPath((ctx == null || ctx.isEmpty()) ? "/" : ctx);
        response.addCookie(kill);

        // (optionnel) si tu as un cookie "remember-me", supprime-le aussi ici

        response.sendRedirect(request.getContextPath() + "/login?logout=success");
    }
}
