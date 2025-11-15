package com.quiz.servlet;

import com.google.gson.Gson;
import com.quiz.dao.OptionDAO;
import com.quiz.dao.QuestionDAO;
import com.quiz.dao.QuizDAO;
import com.quiz.model.DifficultyLevel;
import com.quiz.model.Option;
import com.quiz.model.Question;
import com.quiz.model.QuestionType;
import com.quiz.model.Quiz;
import com.quiz.util.DatabaseConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@WebServlet("/professor/edit-quiz")
public class EditQuizServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private QuizDAO quizDAO;
    private QuestionDAO questionDAO;
    private OptionDAO optionDAO;
    private Gson gson;

    @Override
    public void init() throws ServletException {
        quizDAO = new QuizDAO();
        questionDAO = new QuestionDAO();
        optionDAO = new OptionDAO();
        gson = new Gson();
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || session.getAttribute("professorId") == null) {
            response.sendRedirect(request.getContextPath() + "/login");
            return;
        }

        String quizIdParam = request.getParameter("id");
        if (quizIdParam == null || quizIdParam.isEmpty()) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing quiz ID.");
            return;
        }

        try (Connection conn = DatabaseConnection.getInstance().getConnection()) {
            Long quizId = Long.parseLong(quizIdParam);
            Long professorId = (Long) session.getAttribute("professorId");

            Quiz quiz = quizDAO.findById(quizId, conn);

            if (quiz == null) {
                response.sendError(HttpServletResponse.SC_NOT_FOUND, "Quiz not found.");
                return;
            }

            if (!quiz.getOwnerId().equals(professorId)) {
                response.sendError(HttpServletResponse.SC_FORBIDDEN, "You do not own this quiz.");
                return;
            }

            request.setAttribute("quiz", quiz);
            request.setAttribute("questionsJson", gson.toJson(quiz.getQuestions()));
            request.getRequestDispatcher("/views/professor/edit-quiz.jsp").forward(request, response);

        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid quiz ID format.");
        } catch (SQLException e) {
            throw new ServletException("Database error loading quiz for editing.", e);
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

        Connection conn = null;
        try {
            String quizIdParam = request.getParameter("quizId");
            if (quizIdParam == null) {
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing quiz ID.");
                return;
            }
            
            Long quizId = Long.parseLong(quizIdParam);
            Long professorId = (Long) session.getAttribute("professorId");
            
            conn = DatabaseConnection.getInstance().getConnection();
            conn.setAutoCommit(false);

            Quiz quiz = quizDAO.findById(quizId, conn);
            if (quiz == null || !quiz.getOwnerId().equals(professorId)) {
                conn.rollback();
                response.sendError(HttpServletResponse.SC_FORBIDDEN);
                return;
            }

            // Update quiz metadata
            String title = request.getParameter("title");
            String description = request.getParameter("description");
            String difficultyStr = request.getParameter("difficulty");
            String timeLimitStr = request.getParameter("timeLimit");
            
            // Validate required fields
            if (title == null || title.trim().isEmpty()) {
                conn.rollback();
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Le titre est obligatoire");
                return;
            }
            
            if (description == null) {
                description = ""; // Allow empty description but not null
            }
            
            // Validate difficulty
            DifficultyLevel difficulty;
            try {
                difficulty = DifficultyLevel.fromName(difficultyStr);
                if (difficulty == null) {
                    conn.rollback();
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Niveau de difficulté invalide");
                    return;
                }
            } catch (IllegalArgumentException e) {
                conn.rollback();
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Niveau de difficulté invalide: " + e.getMessage());
                return;
            }
            
            // Validate time limit
            Integer timeLimit = null;
            if (timeLimitStr != null && !timeLimitStr.trim().isEmpty()) {
                try {
                    timeLimit = Integer.parseInt(timeLimitStr);
                    if (timeLimit < 0) {
                        conn.rollback();
                        response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Le temps limite ne peut pas être négatif");
                        return;
                    }
                } catch (NumberFormatException e) {
                    conn.rollback();
                    response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Le temps limite doit être un nombre valide");
                    return;
                }
            }
            
            quiz.setTitle(title.trim());
            quiz.setDescription(description.trim());
            quiz.setDifficultyLevel(difficulty);
            quiz.setTimeLimit(timeLimit);
            quizDAO.update(quiz, conn);

            // Safety check: if no questions are submitted, do not proceed to delete them.
            if (request.getParameter("question_0_text") == null) {
                conn.commit();
                response.sendRedirect(request.getContextPath() + "/professor/quiz/" + quiz.getId());
                return;
            }
            
            // Process questions and options
            List<Question> submittedQuestions = parseQuestionsFromRequest(request, quizId);
            updateQuestions(conn, quizId, submittedQuestions);

            conn.commit();
            response.sendRedirect(request.getContextPath() + "/professor/quiz/" + quiz.getId());

        } catch (Exception e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException ex) {
                    throw new ServletException("Failed to rollback transaction.", ex);
                }
            }
            throw new ServletException("Failed to save quiz.", e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true); // Reset auto-commit
                    conn.close();
                } catch (SQLException e) {
                    e.printStackTrace(); // Log error
                }
            }
        }
    }

    private void updateQuestions(Connection conn, Long quizId, List<Question> submittedQuestions) throws SQLException {
        Map<Long, Question> existingQuestions = questionDAO.findByQuizId(quizId, conn)
                .stream().collect(Collectors.toMap(Question::getId, q -> q));
        
        List<Long> submittedQuestionIds = new ArrayList<>();

        for (int i = 0; i < submittedQuestions.size(); i++) {
            Question subQuestion = submittedQuestions.get(i);
            subQuestion.setOrder(i + 1); // Re-order based on submission

            if (subQuestion.getId() != null && existingQuestions.containsKey(subQuestion.getId())) { // Existing question
                submittedQuestionIds.add(subQuestion.getId());
                questionDAO.update(subQuestion, conn);
                updateOptions(conn, subQuestion.getId(), subQuestion.getOptions());
            } else { // New question
                Long newQuestionId = questionDAO.create(subQuestion, conn);
                subQuestion.setId(newQuestionId); // Set the new ID for option processing
                updateOptions(conn, newQuestionId, subQuestion.getOptions());
            }
        }
        
        // Delete questions that were removed
        List<Long> idsToDelete = new ArrayList<>(existingQuestions.keySet());
        idsToDelete.removeAll(submittedQuestionIds);
        for (Long questionIdToDelete : idsToDelete) {
            // Cascade delete in DB schema handles options, but explicit deletion is safer
            optionDAO.deleteByQuestionId(questionIdToDelete, conn);
            questionDAO.delete(questionIdToDelete, conn);
        }
    }

    private void updateOptions(Connection conn, Long questionId, List<Option> submittedOptions) throws SQLException {
        Map<Long, Option> existingOptions = optionDAO.findByQuestionId(questionId, conn)
                .stream().collect(Collectors.toMap(Option::getId, o -> o));
        
        List<Long> submittedOptionIds = new ArrayList<>();
        
        for (int i = 0; i < submittedOptions.size(); i++) {
            Option subOption = submittedOptions.get(i);
            subOption.setQuestionId(questionId);
            subOption.setOrder(i + 1);

            if (subOption.getId() != null && existingOptions.containsKey(subOption.getId())) { // Existing option
                submittedOptionIds.add(subOption.getId());
                optionDAO.update(subOption, conn);
            } else { // New option
                optionDAO.create(subOption, conn);
            }
        }
        
        List<Long> idsToDelete = new ArrayList<>(existingOptions.keySet());
        idsToDelete.removeAll(submittedOptionIds);
        for (Long optionIdToDelete : idsToDelete) {
            optionDAO.delete(optionIdToDelete, conn);
        }
    }

    private List<Question> parseQuestionsFromRequest(HttpServletRequest request, Long quizId) {
        List<Question> questions = new ArrayList<>();
        int qIdx = 0;
        while (request.getParameter("question_" + qIdx + "_text") != null) {
            Question q = new Question();
            q.setQuizId(quizId);
            String questionIdStr = request.getParameter("question_" + qIdx + "_id");
            if (questionIdStr != null && !questionIdStr.isEmpty()) {
                q.setId(Long.parseLong(questionIdStr));
            }
            q.setText(request.getParameter("question_" + qIdx + "_text"));
            
            // Validate and set points
            String pointsStr = request.getParameter("question_" + qIdx + "_points");
            if (pointsStr == null || pointsStr.trim().isEmpty()) {
                q.setPoints(1); // Default value
            } else {
                try {
                    int points = Integer.parseInt(pointsStr);
                    if (points <= 0) {
                        q.setPoints(1); // Default to 1 if invalid
                    } else {
                        q.setPoints(points);
                    }
                } catch (NumberFormatException e) {
                    q.setPoints(1); // Default on error
                }
            }
            
            q.setQuestionType(QuestionType.fromName(request.getParameter("question_" + qIdx + "_type")));

            List<Option> options = new ArrayList<>();
            int oIdx = 0;
            String optionTextParam = "question_" + qIdx + "_option_" + oIdx;
            while (request.getParameter(optionTextParam) != null) {
                Option o = new Option();
                String optionIdStr = request.getParameter("question_" + qIdx + "_option_" + oIdx + "_id");
                if (optionIdStr != null && !optionIdStr.isEmpty()) {
                    o.setId(Long.parseLong(optionIdStr));
                }
                o.setText(request.getParameter(optionTextParam));
                String isCorrectParam = request.getParameter("question_" + qIdx + "_option_" + oIdx + "_correct");
                o.setCorrect(isCorrectParam != null && isCorrectParam.equals("true"));
                options.add(o);
                oIdx++;
                optionTextParam = "question_" + qIdx + "_option_" + oIdx;
            }
            q.setOptions(options);
            questions.add(q);
            qIdx++;
        }
        return questions;
    }
}