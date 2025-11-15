package com.quiz.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;

/**
 * Servlet de test pour vérifier le mapping
 */
@WebServlet("/professor/test-edit")
public class TestEditServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    
    @Override
    public void init() throws ServletException {
        System.out.println("✅ TestEditServlet initialized");
    }
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        System.out.println("🔍 TestEditServlet.doGet() called");
        System.out.println("🔍 Request URI: " + request.getRequestURI());
        System.out.println("🔍 Query String: " + request.getQueryString());
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html>");
        out.println("<head><title>Test Edit Servlet</title></head>");
        out.println("<body>");
        out.println("<h1>✅ Test Edit Servlet Works!</h1>");
        out.println("<p>Request URI: " + request.getRequestURI() + "</p>");
        out.println("<p>Query String: " + request.getQueryString() + "</p>");
        out.println("<p>ID Parameter: " + request.getParameter("id") + "</p>");
        out.println("</body>");
        out.println("</html>");
    }
}
