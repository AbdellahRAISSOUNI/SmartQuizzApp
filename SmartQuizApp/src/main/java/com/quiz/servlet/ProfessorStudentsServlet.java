package com.quiz.servlet;

import com.quiz.dao.StudentDAO;
import com.quiz.model.Student;
import com.quiz.util.PasswordUtil;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.SQLException;
import java.util.List;

@WebServlet("/professor/students")
public class ProfessorStudentsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private StudentDAO studentDAO;

    @Override
    public void init() throws ServletException {
        studentDAO = new StudentDAO();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("professorId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        try {
            List<Student> students = studentDAO.listAll();
            request.setAttribute("students", students);
            request.getRequestDispatcher("/views/professor/students.jsp").forward(request, response);
        } catch (SQLException e) {
            throw new ServletException("Erreur lors du chargement des étudiants", e);
        }
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("professorId") == null) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN);
            return;
        }

        String action = request.getParameter("action");
        if (action == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action manquante");
            return;
        }

        try {
            switch (action) {
                case "create":
                    handleCreate(request);
                    break;
                case "update":
                    handleUpdate(request);
                    break;
                case "delete":
                    handleDelete(request);
                    break;
                default:
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Action invalide");
                    return;
            }
            response.sendRedirect(request.getContextPath() + "/professor/students");
        } catch (IllegalArgumentException e) {
            request.getSession().setAttribute("errorMessage", e.getMessage());
            response.sendRedirect(request.getContextPath() + "/professor/students");
        } catch (SQLException e) {
            e.printStackTrace();
            request.getSession().setAttribute("errorMessage", "Erreur de base de données: " + e.getMessage());
            response.sendRedirect(request.getContextPath() + "/professor/students");
        }
    }

    private void handleCreate(HttpServletRequest request) throws SQLException, IllegalArgumentException {
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String studentId = request.getParameter("studentId");
        String level = request.getParameter("level");

        // Validation des champs obligatoires
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom d'utilisateur est obligatoire");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email est obligatoire");
        }
        // Validation basique de l'email
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Format d'email invalide");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }

        String randomPassword = PasswordUtil.generateRandomPassword(10);
        String hashed = PasswordUtil.sha256Hex(randomPassword);

        Student s = new Student();
        s.setUsername(username.trim());
        s.setEmail(email.trim().toLowerCase());
        s.setFirstName(firstName.trim());
        s.setLastName(lastName.trim());
        s.setStudentId(studentId != null ? studentId.trim() : null);
        s.setLevel(level != null ? level.trim() : null);
        s.setPassword(hashed);

        studentDAO.createStudent(s);
        // Note: In real app we might email the generated password to the student.
    }

    private void handleUpdate(HttpServletRequest request) throws SQLException, IllegalArgumentException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            throw new IllegalArgumentException("ID manquant");
        }
        
        Long id;
        try {
            id = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID invalide");
        }
        
        String username = request.getParameter("username");
        String email = request.getParameter("email");
        String firstName = request.getParameter("firstName");
        String lastName = request.getParameter("lastName");
        String studentId = request.getParameter("studentId");
        String level = request.getParameter("level");

        // Validation des champs obligatoires
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom d'utilisateur est obligatoire");
        }
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("L'email est obligatoire");
        }
        // Validation basique de l'email
        if (!email.matches("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")) {
            throw new IllegalArgumentException("Format d'email invalide");
        }
        if (firstName == null || firstName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le prénom est obligatoire");
        }
        if (lastName == null || lastName.trim().isEmpty()) {
            throw new IllegalArgumentException("Le nom est obligatoire");
        }

        Student s = new Student();
        s.setId(id);
        s.setUsername(username.trim());
        s.setEmail(email.trim().toLowerCase());
        s.setFirstName(firstName.trim());
        s.setLastName(lastName.trim());
        s.setStudentId(studentId != null ? studentId.trim() : null);
        s.setLevel(level != null ? level.trim() : null);

        studentDAO.updateStudent(s);
    }

    private void handleDelete(HttpServletRequest request) throws SQLException, IllegalArgumentException {
        String idParam = request.getParameter("id");
        if (idParam == null || idParam.trim().isEmpty()) {
            throw new IllegalArgumentException("ID manquant");
        }
        
        Long id;
        try {
            id = Long.parseLong(idParam);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("ID invalide");
        }
        
        studentDAO.deleteByUserId(id);
    }
}


