<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${quiz.title} - Smart Quiz</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
            user-select: none;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%);
            min-height: 100vh;
            padding: 20px;
        }

        .quiz-container {
            max-width: 900px;
            margin: 0 auto;
            background: #F8F9FA;
            border-radius: 20px;
            box-shadow: 0 15px 50px rgba(0,0,0,0.3);
            overflow: hidden;
        }

        .quiz-header {
            background: #2C3E50;
            color: white;
            padding: 30px;
        }

        .quiz-title {
            font-size: 28px;
            margin-bottom: 10px;
            color: #ECF0F1;
        }

        .quiz-description {
            color: #ECF0F1;
            opacity: 0.9;
        }

        .quiz-info {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-top: 20px;
            flex-wrap: wrap;
            gap: 15px;
        }

        .timer {
            font-size: 22px;
            font-weight: bold;
            padding: 12px 24px;
            background: #3498DB;
            border-radius: 10px;
            display: flex;
            align-items: center;
            gap: 10px;
            color: white;
        }

        .timer.warning {
            background: #E67E22;
            animation: pulse 1s infinite;
        }

        @keyframes pulse {
            0%, 100% { transform: scale(1); }
            50% { transform: scale(1.05); }
        }

        .question-progress {
            font-size: 16px;
            color: #ECF0F1;
            background: rgba(255,255,255,0.1);
            padding: 10px 20px;
            border-radius: 10px;
        }

        .violation-counter {
            background: #E67E22;
            color: white;
            padding: 10px 20px;
            border-radius: 10px;
            font-weight: bold;
        }

        .quiz-body {
            padding: 40px;
            background: #F8F9FA;
        }

        .question-card {
            display: none;
            animation: fadeIn 0.3s;
        }

        .question-card.active {
            display: block;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(20px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .question-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 25px;
        }

        .question-number {
            background: #3498DB;
            color: white;
            padding: 8px 20px;
            border-radius: 20px;
            font-weight: bold;
            font-size: 16px;
        }

        .question-points {
            color: #333333;
            font-size: 14px;
            font-weight: 600;
        }

        .question-text {
            font-size: 20px;
            color: #333333;
            margin-bottom: 30px;
            line-height: 1.8;
            padding: 20px;
            background: white;
            border-left: 4px solid #3498DB;
            border-radius: 8px;
        }

        .options-container {
            display: flex;
            flex-direction: column;
            gap: 15px;
        }

        .option {
            padding: 20px;
            border: 2px solid #ECF0F1;
            border-radius: 12px;
            cursor: pointer;
            transition: all 0.3s;
            display: flex;
            align-items: center;
            gap: 15px;
            background: white;
        }

        .option:hover {
            border-color: #3498DB;
            background: #E3F2FD;
            transform: translateX(5px);
            box-shadow: 0 4px 12px rgba(52, 152, 219, 0.2);
        }

        .option input[type="radio"],
        .option input[type="checkbox"] {
            width: 22px;
            height: 22px;
            cursor: pointer;
            accent-color: #3498DB;
        }

        .option.selected {
            border-color: #3498DB;
            background: #E3F2FD;
            border-width: 3px;
        }

        .option-text {
            flex: 1;
            font-size: 16px;
            color: #333333;
        }

        .navigation {
            display: flex;
            justify-content: space-between;
            margin-top: 40px;
            padding-top: 25px;
            border-top: 3px solid #ECF0F1;
        }

        .btn {
            padding: 14px 35px;
            border: none;
            border-radius: 10px;
            font-size: 16px;
            cursor: pointer;
            transition: all 0.3s;
            font-weight: 600;
            text-transform: uppercase;
            letter-spacing: 0.5px;
        }

        .btn-previous {
            background: #ECF0F1;
            color: #333333;
        }

        .btn-previous:hover:not(:disabled) {
            background: #D5DBDB;
            transform: translateX(-3px);
        }

        .btn-next {
            background: #3498DB;
            color: white;
        }

        .btn-next:hover:not(:disabled) {
            background: #2980B9;
            transform: translateX(3px);
            box-shadow: 0 4px 12px rgba(52, 152, 219, 0.4);
        }

        .btn-submit {
            background: #2ECC71;
            color: white;
            font-size: 18px;
            padding: 16px 45px;
        }

        .btn-submit:hover {
            background: #27AE60;
            transform: scale(1.05);
            box-shadow: 0 4px 12px rgba(46, 204, 113, 0.4);
        }

        .btn:disabled {
            opacity: 0.5;
            cursor: not-allowed;
        }

        .warning-banner {
            background: #FFF3CD;
            border: 2px solid #E67E22;
            color: #856404;
            padding: 18px;
            border-radius: 10px;
            margin-bottom: 25px;
            display: none;
            font-weight: 600;
        }

        .warning-banner.show {
            display: block;
            animation: shake 0.5s;
        }

        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            25% { transform: translateX(-10px); }
            75% { transform: translateX(10px); }
        }

        body {
            -webkit-touch-callout: none;
            -webkit-user-select: none;
            -khtml-user-select: none;
            -moz-user-select: none;
            -ms-user-select: none;
        }

        @media (max-width: 768px) {
            .quiz-body {
                padding: 20px;
            }

            .question-text {
                font-size: 18px;
            }

            .navigation {
                flex-direction: column;
                gap: 15px;
            }

            .btn {
                width: 100%;
            }
        }
    </style>
</head>
<body>
    <div class="quiz-container">
        <div class="quiz-header">
            <h1 class="quiz-title">${quiz.title}</h1>
            <p class="quiz-description">${quiz.description}</p>
            
            <div class="quiz-info">
                <div class="timer" id="timer">
                    <span>⏱️</span>
                    <span id="time-display">00:00</span>
                </div>
                <div class="question-progress">
                    Question <span id="current-question">1</span> sur <span id="total-questions">${quiz.questions.size()}</span>
                </div>
                <div class="violation-counter" id="violation-counter" style="display:none;">
                    ⚠️ Violations: <span id="violation-count">0</span>/3
                </div>
            </div>
        </div>

        <div class="quiz-body">
            <div class="warning-banner" id="warning-banner">
                ⚠️ <strong>Attention!</strong> <span id="warning-message"></span>
            </div>

            <form id="quiz-form">
                <c:forEach var="question" items="${quiz.questions}" varStatus="status">
                    <div class="question-card ${status.first ? 'active' : ''}" data-question-id="${question.id}">
                        <div class="question-header">
                            <span class="question-number">Question ${status.index + 1}</span>
                            <span class="question-points">${question.points} point(s)</span>
                        </div>

                        <div class="question-text">${question.text}</div>

                        <div class="options-container">
                            <c:forEach var="option" items="${question.options}">
                                <label class="option">
                                    <c:choose>
                                        <c:when test="${question.questionType.name == 'QCM'}">
                                            <input type="checkbox" 
                                                   name="question_${question.id}" 
                                                   value="${option.id}"
                                                   data-question-id="${question.id}">
                                        </c:when>
                                        <c:otherwise>
                                            <input type="radio" 
                                                   name="question_${question.id}" 
                                                   value="${option.id}"
                                                   data-question-id="${question.id}">
                                        </c:otherwise>
                                    </c:choose>
                                    <span class="option-text">${option.text}</span>
                                </label>
                            </c:forEach>
                        </div>
                    </div>
                </c:forEach>

                <div class="navigation">
                    <button type="button" class="btn btn-previous" id="btn-previous" disabled>
                        ← Précédent
                    </button>
                    <button type="button" class="btn btn-next" id="btn-next">
                        Suivant →
                    </button>
                    <button type="button" class="btn btn-submit" id="btn-submit" style="display:none;">
                        Soumettre le Quiz
                    </button>
                </div>
            </form>
        </div>
    </div>

    <script>
        const QUIZ_TIME_LIMIT = ${quiz.timeLimit} * 60;
        const MAX_VIOLATIONS = 3;
        const ATTEMPT_ID = ${attemptId};
        
        let currentQuestionIndex = 0;
        let totalQuestions = ${quiz.questions.size()};
        let timeRemaining = QUIZ_TIME_LIMIT;
        let timerInterval = null;
        let violationCount = 0;
        let answers = {};
        
        document.addEventListener('DOMContentLoaded', function() {
            initQuiz();
            startTimer();
            setupEventListeners();
            setupProctoring();
        });
        
        function initQuiz() {
            updateQuestionDisplay();
            updateProgressDisplay();
        }
        
        function startTimer() {
            updateTimerDisplay();
            
            timerInterval = setInterval(function() {
                timeRemaining--;
                updateTimerDisplay();
                
                if (timeRemaining === 300) {
                    document.getElementById('timer').classList.add('warning');
                    showWarning('Il ne reste que 5 minutes!');
                }
                
                if (timeRemaining <= 0) {
                    clearInterval(timerInterval);
                    expireQuiz();
                }
            }, 1000);
        }
        
        function updateTimerDisplay() {
            const minutes = Math.floor(timeRemaining / 60);
            const seconds = timeRemaining % 60;
            const display = String(minutes).padStart(2, '0') + ':' + String(seconds).padStart(2, '0');
            document.getElementById('time-display').textContent = display;
        }
        
        function setupEventListeners() {
            document.getElementById('btn-previous').addEventListener('click', previousQuestion);
            document.getElementById('btn-next').addEventListener('click', nextQuestion);
            document.getElementById('btn-submit').addEventListener('click', submitQuiz);
            
            const options = document.querySelectorAll('.option input');
            options.forEach(function(input) {
                input.addEventListener('change', function() {
                    const option = this.closest('.option');
                    const questionCard = this.closest('.question-card');
                    
                    if (this.type === 'radio') {
                        questionCard.querySelectorAll('.option').forEach(function(opt) {
                            opt.classList.remove('selected');
                        });
                    }
                    
                    if (this.checked) {
                        option.classList.add('selected');
                    } else {
                        option.classList.remove('selected');
                    }
                    
                    saveAnswer(this);
                });
            });
        }
        
        function updateQuestionDisplay() {
            const questionCards = document.querySelectorAll('.question-card');
            questionCards.forEach(function(card, index) {
                if (index === currentQuestionIndex) {
                    card.classList.add('active');
                } else {
                    card.classList.remove('active');
                }
            });
            
            document.getElementById('btn-previous').disabled = (currentQuestionIndex === 0);
            
            if (currentQuestionIndex === totalQuestions - 1) {