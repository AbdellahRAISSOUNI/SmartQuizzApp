<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Résultats du Quiz - Smart Quiz</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            min-height: 100vh;
            padding: 20px;
        }

        .results-container {
            max-width: 1000px;
            margin: 0 auto;
            background: white;
            border-radius: 15px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.2);
            overflow: hidden;
        }

        .results-header {
            background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
            color: white;
            padding: 40px;
            text-align: center;
        }

        .results-header h1 {
            font-size: 32px;
            margin-bottom: 10px;
        }

        .results-header p {
            font-size: 18px;
            opacity: 0.9;
        }

        .score-summary {
            padding: 40px;
            background: #f8f9fa;
            border-bottom: 3px solid #e9ecef;
        }

        .score-display {
            display: flex;
            justify-content: center;
            align-items: center;
            gap: 40px;
            margin-bottom: 30px;
            flex-wrap: wrap;
        }

        .score-circle {
            width: 200px;
            height: 200px;
            border-radius: 50%;
            display: flex;
            flex-direction: column;
            justify-content: center;
            align-items: center;
            font-size: 48px;
            font-weight: bold;
            color: white;
            position: relative;
            box-shadow: 0 5px 20px rgba(0,0,0,0.2);
        }

        .score-circle.passed {
            background: linear-gradient(135deg, #28a745, #20c997);
        }

        .score-circle.failed {
            background: linear-gradient(135deg, #dc3545, #fd7e14);
        }

        .score-percentage {
            font-size: 60px;
            font-weight: bold;
        }

        .score-label {
            font-size: 16px;
            opacity: 0.9;
            margin-top: 5px;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
        }

        .stat-card {
            background: white;
            padding: 20px;
            border-radius: 10px;
            text-align: center;
            box-shadow: 0 2px 10px rgba(0,0,0,0.1);
        }

        .stat-value {
            font-size: 36px;
            font-weight: bold;
            color: #667eea;
            margin-bottom: 5px;
        }

        .stat-label {
            font-size: 14px;
            color: #666;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        .status-badge {
            display: inline-block;
            padding: 10px 30px;
            border-radius: 50px;
            font-size: 18px;
            font-weight: bold;
            margin-top: 20px;
        }

        .status-badge.success {
            background: #d4edda;
            color: #155724;
        }

        .status-badge.danger {
            background: #f8d7da;
            color: #721c24;
        }

        .status-badge.warning {
            background: #fff3cd;
            color: #856404;
        }

        .results-body {
            padding: 40px;
        }

        .section-title {
            font-size: 24px;
            color: #333;
            margin-bottom: 20px;
            padding-bottom: 10px;
            border-bottom: 3px solid #667eea;
        }

        .question-review {
            margin-bottom: 30px;
            border: 2px solid #e9ecef;
            border-radius: 10px;
            overflow: hidden;
        }

        .question-review-header {
            padding: 20px;
            background: #f8f9fa;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .question-review-header.correct {
            background: #d4edda;
            border-left: 5px solid #28a745;
        }

        .question-review-header.incorrect {
            background: #f8d7da;
            border-left: 5px solid #dc3545;
        }

        .question-review-title {
            font-weight: bold;
            color: #333;
        }

        .question-review-status {
            display: flex;
            align-items: center;
            gap: 10px;
            font-weight: bold;
        }

        .question-review-status.correct {
            color: #28a745;
        }

        .question-review-status.incorrect {
            color: #dc3545;
        }

        .question-review-body {
            padding: 20px;
        }

        .question-review-text {
            font-size: 16px;
            color: #333;
            margin-bottom: 15px;
            line-height: 1.6;
        }

        .review-option {
            padding: 12px 15px;
            margin-bottom: 10px;
            border-radius: 8px;
            border: 2px solid #e9ecef;
            background: #f8f9fa;
        }

        .review-option.correct {
            background: #d4edda;
            border-color: #28a745;
        }

        .review-option.incorrect {
            background: #f8d7da;
            border-color: #dc3545;
        }

        .review-option.selected {
            border-width: 3px;
            font-weight: bold;
        }

        .option-icon {
            margin-right: 10px;
            font-weight: bold;
        }

        .actions {
            display: flex;
            justify-content: center;
            gap: 20px;
            padding: 40px;
            background: #f8f9fa;
        }

        .btn {
            padding: 15px 40px;
            border: none;
            border-radius: 8px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
            text-decoration: none;
            display: inline-block;
        }

        .btn-primary {
            background: #667eea;
            color: white;
        }

        .btn-primary:hover {
            background: #5568d3;
            transform: translateY(-2px);
        }

        .btn-secondary {
            background: #6c757d;
            color: white;
        }

        .btn-secondary:hover {
            background: #5a6268;
        }

        @media print {
            .actions {
                display: none;
            }
        }
    </style>
</head>
<body>
    <div class="results-container">
        <div class="results-header">
            <h1>📊 Résultats du Quiz</h1>
            <p>${quiz.title}</p>
        </div>

        <div class="score-summary">
            <div class="score-display">
                <div class="score-circle ${result.passed ? 'passed' : 'failed'}">
                    <div>
                        <div class="score-percentage">
                            <fmt:formatNumber value="${result.percentage}" maxFractionDigits="1"/>%
                        </div>
                        <div class="score-label">${attempt.score} / ${attempt.maxScore}</div>
                    </div>
                </div>

                <div class="stats-grid">
                    <div class="stat-card">
                        <div class="stat-value">${result.totalQuestions}</div>
                        <div class="stat-label">Questions</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-value">${result.correctAnswers}</div>
                        <div class="stat-label">Correctes</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-value">${result.totalQuestions - result.correctAnswers}</div>
                        <div class="stat-label">Incorrectes</div>
                    </div>
                    <div class="stat-card">
                        <div class="stat-value">${result.durationMinutes} min</div>
                        <div class="stat-label">Durée</div>
                    </div>
                </div>
            </div>

            <div style="text-align: center;">
                <c:choose>
                    <c:when test="${attempt.attemptStatus.name == 'COMPLETED'}">
                        <span class="status-badge ${result.passed ? 'success' : 'danger'}">
                            <c:choose>
                                <c:when test="${result.passed}">
                                    ✅ Quiz Réussi !
                                </c:when>
                                <c:otherwise>
                                    ❌ Quiz Non Réussi
                                </c:otherwise>
                            </c:choose>
                        </span>
                    </c:when>
                    <c:when test="${attempt.attemptStatus.name == 'EXPIRED'}">
                        <span class="status-badge warning">⏱️ Temps Expiré</span>
                    </c:when>
                    <c:when test="${attempt.attemptStatus.name == 'TERMINATED'}">
                        <span class="status-badge danger">⚠️ Quiz Terminé (Violations)</span>
                    </c:when>
                </c:choose>
            </div>
        </div>

        <div class="results-body">
            <h2 class="section-title">📝 Révision des Questions</h2>

            <c:forEach var="question" items="${result.questions}" varStatus="qStatus">
                <c:set var="studentAnswer" value="${result.getAnswerForQuestion(question.id)}" />
                <c:set var="isCorrect" value="${studentAnswer != null && studentAnswer.isCorrect}" />

                <div class="question-review">
                    <div class="question-review-header ${isCorrect ? 'correct' : 'incorrect'}">
                        <div class="question-review-title">
                            Question ${qStatus.index + 1} - ${question.points} point(s)
                        </div>
                        <div class="question-review-status ${isCorrect ? 'correct' : 'incorrect'}">
                            <c:choose>
                                <c:when test="${isCorrect}">
                                    <span>✅ Correct</span>
                                </c:when>
                                <c:otherwise>
                                    <span>❌ Incorrect</span>
                                </c:otherwise>
                            </c:choose>
                        </div>
                    </div>

                    <div class="question-review-body">
                        <div class="question-review-text">${question.text}</div>

                        <c:forEach var="option" items="${question.options}">
                            <c:set var="isSelected" value="${studentAnswer != null && studentAnswer.selectedOptionId == option.id}" />
                            
                            <div class="review-option 
                                        ${option.correct ? 'correct' : ''} 
                                        ${isSelected ? 'selected' : ''}
                                        ${isSelected && !option.correct ? 'incorrect' : ''}">
                                <span class="option-icon">
                                    <c:choose>
                                        <c:when test="${option.correct}">✓</c:when>
                                        <c:when test="${isSelected && !option.correct}">✗</c:when>
                                        <c:otherwise>○</c:otherwise>
                                    </c:choose>
                                </span>
                                ${option.text}
                                <c:if test="${isSelected}">
                                    <strong>(Votre réponse)</strong>
                                </c:if>
                                <c:if test="${option.correct}">
                                    <strong>(Réponse correcte)</strong>
                                </c:if>
                            </div>
                        </c:forEach>
                    </div>
                </div>
            </c:forEach>
        </div>

        <div class="actions">
            <a href="/smart-quiz-app/student/dashboard" class="btn btn-primary">
                🏠 Retour au Dashboard
            </a>
            <button onclick="window.print()" class="btn btn-secondary">
                🖨️ Imprimer les Résultats
            </button>
        </div>
    </div>

    <script>
        // Animation au chargement
        document.addEventListener('DOMContentLoaded', function() {
            animateScore();
        });

        function animateScore() {
            const scoreElement = document.querySelector('.score-percentage');
            const finalScore = parseFloat(scoreElement.textContent);
            let currentScore = 0;
            const increment = finalScore / 50;

            const interval = setInterval(function() {
                currentScore += increment;
                if (currentScore >= finalScore) {
                    currentScore = finalScore;
                    clearInterval(interval);
                }
                scoreElement.textContent = currentScore.toFixed(1) + '%';
            }, 20);
        }
    </script>
</body>
</html>