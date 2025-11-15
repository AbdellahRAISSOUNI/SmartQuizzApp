<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Détails de la Tentative - Smart Quiz</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #F8F9FA;
            min-height: 100vh;
        }

        .navbar {
            background: #2C3E50;
            color: white;
            padding: 20px 0;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }

        .navbar-content {
            max-width: 1200px;
            margin: 0 auto;
            padding: 0 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .btn-nav {
            background: #E67E22;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-weight: 600;
            text-decoration: none;
            display: inline-block;
            transition: all 0.3s;
        }

        .btn-nav:hover {
            background: #d35400;
        }

        .container {
            max-width: 1200px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .card {
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            margin-bottom: 25px;
        }

        .attempt-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 20px;
            padding-bottom: 20px;
            border-bottom: 2px solid #ECF0F1;
        }

        .attempt-header h1 {
            color: #2C3E50;
            font-size: 28px;
        }

        .score-display {
            background: linear-gradient(135deg, #3498DB, #2C3E50);
            color: white;
            padding: 20px 40px;
            border-radius: 12px;
            text-align: center;
        }

        .score-value {
            font-size: 48px;
            font-weight: bold;
            margin-bottom: 5px;
        }

        .score-label {
            font-size: 14px;
            opacity: 0.9;
        }

        .info-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 15px;
            margin-top: 20px;
        }

        .info-item {
            padding: 15px;
            background: #F8F9FA;
            border-radius: 8px;
        }

        .info-label {
            font-size: 12px;
            color: #7F8C8D;
            text-transform: uppercase;
            margin-bottom: 5px;
        }

        .info-value {
            font-size: 16px;
            font-weight: 600;
            color: #2C3E50;
        }

        .question-review {
            background: #F8F9FA;
            padding: 20px;
            border-radius: 10px;
            margin-bottom: 15px;
            border-left: 4px solid #3498DB;
        }

        .question-review.correct {
            border-left-color: #2ECC71;
        }

        .question-review.incorrect {
            border-left-color: #E74C3C;
        }

        .question-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 15px;
        }

        .question-number {
            font-size: 18px;
            font-weight: bold;
            color: #2C3E50;
        }

        .points-earned {
            background: #3498DB;
            color: white;
            padding: 6px 15px;
            border-radius: 20px;
            font-weight: 600;
        }

        .options-list {
            list-style: none;
            padding-left: 0;
            margin-top: 15px;
        }

        .option-review {
            padding: 12px;
            margin-bottom: 8px;
            border-radius: 8px;
            border: 2px solid #ECF0F1;
            background: white;
        }

        .option-review.correct-answer {
            background: #D4F6D4;
            border-color: #2ECC71;
        }

        .option-review.student-answer {
            background: #FFE6E6;
            border-color: #E74C3C;
        }

        .answer-feedback {
            margin-top: 15px;
            padding: 12px;
            border-radius: 8px;
            background: #E3F2FD;
            border-left: 3px solid #3498DB;
        }

        .correct-feedback {
            background: #E8F5E9;
            border-left-color: #2ECC71;
        }

        .incorrect-feedback {
            background: #FFEBEE;
            border-left-color: #E74C3C;
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📝 Smart Quiz - Détails de la Tentative</h1>
            <c:choose>
                <c:when test="${not empty returnUrl}">
                    <a href="${returnUrl}" class="btn-nav">
                        <i class="fas fa-arrow-left"></i> Retour
                    </a>
                </c:when>
                <c:otherwise>
                    <a href="${pageContext.request.contextPath}/professor/quiz/${quiz.id}" class="btn-nav">
                        <i class="fas fa-arrow-left"></i> Retour
                    </a>
                </c:otherwise>
            </c:choose>
        </div>
    </nav>

    <div class="container">
        <div class="card">
            <div class="attempt-header">
                <div>
                    <h1>Quiz: ${quiz.title}</h1>
                    <p style="color: #7F8C8D; margin-top: 5px;">
                        <i class="fas fa-user"></i> ${student.firstName} ${student.lastName}
                    </p>
                </div>
                <div class="score-display">
                    <div class="score-value"><fmt:formatNumber value="${attempt.percentage}" maxFractionDigits="1"/>%</div>
                    <div class="score-label">${attempt.score} / ${attempt.maxScore}</div>
                </div>
            </div>

            <div class="info-grid">
                <div class="info-item">
                    <div class="info-label"><i class="fas fa-calendar"></i> Date</div>
                    <div class="info-value"><fmt:formatDate value="${attempt.startTime}" pattern="dd/MM/yyyy HH:mm"/></div>
                </div>
                <div class="info-item">
                    <div class="info-label"><i class="fas fa-clock"></i> Durée</div>
                    <div class="info-value">
                        <c:choose>
                            <c:when test="${attempt.endTime != null}">
                                <fmt:formatNumber value="${(attempt.endTime.time - attempt.startTime.time) / 60000}" maxFractionDigits="1"/> min
                            </c:when>
                            <c:otherwise>En cours...</c:otherwise>
                        </c:choose>
                    </div>
                </div>
                <div class="info-item">
                    <div class="info-label"><i class="fas fa-tag"></i> Statut</div>
                    <div class="info-value">${attempt.attemptStatus.name}</div>
                </div>
                <div class="info-item">
                    <div class="info-label"><i class="fas fa-envelope"></i> Email</div>
                    <div class="info-value">${student.email}</div>
                </div>
            </div>
        </div>

        <div class="card">
            <h2 style="color: #2C3E50; margin-bottom: 20px;">
                <i class="fas fa-list-ul"></i> Détail des Réponses
            </h2>

            <c:forEach var="question" items="${questions}" varStatus="status">
                <c:set var="studentAnswer" value="${null}" />
                <c:forEach var="answer" items="${answers}">
                    <c:if test="${answer.questionId == question.id}">
                        <c:set var="studentAnswer" value="${answer}" />
                    </c:if>
                </c:forEach>

                <div class="question-review ${studentAnswer != null && studentAnswer.isCorrect() ? 'correct' : 'incorrect'}">
                    <div class="question-header">
                        <div class="question-number">
                            <i class="fas fa-question-circle"></i> Question ${status.index + 1}
                        </div>
                        <div class="points-earned">
                            ${studentAnswer != null && studentAnswer.isCorrect() ? question.points : 0} / ${question.points}
                        </div>
                    </div>

                    <p style="font-weight: 600; color: #2C3E50; margin-bottom: 15px;">
                        ${question.text}
                    </p>

                    <ul class="options-list">
                        <c:forEach var="option" items="${question.options}">
                            <li class="option-review 
                                ${option.correct ? 'correct-answer' : ''} 
                                ${studentAnswer != null && studentAnswer.optionId == option.id && !option.correct ? 'student-answer' : ''}">
                                <c:if test="${option.correct}">
                                    <i class="fas fa-check-circle" style="color: #2ECC71;"></i>
                                </c:if>
                                <c:if test="${studentAnswer != null && studentAnswer.optionId == option.id && !option.correct}">
                                    <i class="fas fa-times-circle" style="color: #E74C3C;"></i>
                                </c:if>
                                ${option.text}
                            </li>
                        </c:forEach>
                    </ul>
                </div>
            </c:forEach>
        </div>
    </div>
</body>
</html>

