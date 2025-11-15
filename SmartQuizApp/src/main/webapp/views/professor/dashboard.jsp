<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tableau de Bord Professeur - Smart Quiz</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(180deg, #F9FBFC, #F4F7F9);
            min-height: 100vh;
        }

        .navbar {
            background: linear-gradient(135deg, #2C3E50 0%, #34495E 100%);
            color: white;
            padding: 20px 0;
            box-shadow: 0 6px 24px rgba(0,0,0,0.12);
        }

        .navbar-content {
            max-width: 1200px;
            margin: 0 auto;
            padding: 0 20px;
            display: flex;
            justify-content: space-between;
            align-items: center;
        }

        .navbar h1 {
            font-size: 28px;
        }

        .user-info {
            display: flex;
            align-items: center;
            gap: 15px;
        }

        .btn-logout {
            background: #E67E22;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 5px;
            cursor: pointer;
            font-weight: 600;
            transition: all 0.3s;
        }

        .btn-logout:hover {
            background: #d35400;
            transform: translateY(-2px);
        }

        .container {
            max-width: 1200px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .welcome-section {
            background: white;
            padding: 30px;
            border-radius: 14px;
            margin-bottom: 40px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            border: 1px solid #EEF2F4;
        }

        .welcome-section h2 {
            color: #2C3E50;
            font-size: 32px;
            margin-bottom: 10px;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 22px;
            margin-bottom: 40px;
        }

        .stat-card {
            background: white;
            padding: 28px;
            border-radius: 14px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            text-align: center;
            border: 1px solid #EEF2F4;
        }

        .stat-value {
            font-size: 42px;
            font-weight: 800;
            color: #3498DB;
            margin-bottom: 8px;
        }

        .stat-label {
            color: #333333;
            font-size: 16px;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        .action-buttons {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
            gap: 22px;
            margin-bottom: 40px;
        }

        .action-btn {
            background: white;
            padding: 28px;
            border-radius: 14px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            text-decoration: none;
            color: inherit;
            transition: transform .15s ease, box-shadow .2s ease;
            display: block;
            border: 1px solid #EEF2F4;
        }

        .action-btn:hover {
            transform: translateY(-3px);
            box-shadow: 0 16px 36px rgba(0,0,0,0.10);
        }

        .action-btn.create { border-left: 5px solid #2ECC71; }

        .action-btn.view { border-left: 5px solid #3498DB; }

        .quizzes-section {
            background: white;
            padding: 30px;
            border-radius: 14px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            border: 1px solid #EEF2F4;
        }

        .section-title {
            font-size: 24px;
            color: #2C3E50;
            margin-bottom: 20px;
        }

        .quiz-list {
            display: grid;
            gap: 15px;
        }

        .quiz-item {
            padding: 20px;
            background: #F8F9FA;
            border-radius: 8px;
            border-left: 4px solid #3498DB;
        }

        .quiz-item h4 {
            color: #2C3E50;
            margin-bottom: 10px;
        }

        .quiz-item p {
            color: #7F8C8D;
            margin-bottom: 5px;
        }

        .btn-primary {
            background: linear-gradient(180deg, #4EA3D8, #3498DB);
            color: white;
            padding: 12px 24px;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-weight: 700;
            text-decoration: none;
            display: inline-block;
            transition: transform .15s ease, box-shadow .2s ease;
            box-shadow: 0 6px 16px rgba(52,152,219,.28);
        }

        .btn-primary:hover { transform: translateY(-2px); }

        .btn-secondary {
            background: linear-gradient(180deg, #F0A35E, #E67E22);
            color: white;
            padding: 12px 24px;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-weight: 700;
            text-decoration: none;
            display: inline-block;
            transition: transform .15s ease, box-shadow .2s ease;
            box-shadow: 0 6px 16px rgba(230,126,34,.28);
        }

        .btn-secondary:hover { transform: translateY(-2px); }

        @media (max-width: 768px) {
            .stats-grid {
                grid-template-columns: repeat(2, 1fr);
            }

            .action-buttons {
                grid-template-columns: 1fr;
            }

            .navbar-content {
                flex-direction: column;
                gap: 15px;
            }
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📚 Smart Quiz</h1>
            <div class="user-info">
                <span>Bienvenue, ${professorName}</span>
                <form action="${pageContext.request.contextPath}/logout" method="post" style="display: inline;">
                    <button type="submit" class="btn-logout">Déconnexion</button>
                </form>
            </div>
        </div>
    </nav>

    <div class="container">
        <div class="welcome-section">
            <h2>👋 Bonjour ${professorName}!</h2>
            <p>Bienvenue sur votre tableau de bord. Gérez vos quiz et consultez les résultats.</p>
        </div>

        <!-- Statistiques -->
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-value">${totalQuizzes != null ? totalQuizzes : 0}</div>
                <div class="stat-label">Quiz Créés</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">${totalAttempts != null ? totalAttempts : 0}</div>
                <div class="stat-label">Tentatives</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">${totalQuestions != null ? totalQuestions : 0}</div>
                <div class="stat-label">Questions</div>
            </div>
        </div>

        <!-- Actions rapides -->
        <div class="action-buttons">
            <a href="${pageContext.request.contextPath}/professor/create-quiz" class="action-btn create">
                <h3 style="color: #2ECC71; margin-bottom: 10px;">➕ Créer un Quiz</h3>
                <p style="color: #7F8C8D;">Générez un nouveau quiz avec l'IA ou manuellement</p>
            </a>
            <a href="${pageContext.request.contextPath}/professor/quizzes" class="action-btn view">
                <h3 style="color: #3498DB; margin-bottom: 10px;">📋 Mes Quiz</h3>
                <p style="color: #7F8C8D;">Consultez tous vos quiz et leurs résultats</p>
            </a>
            <a href="${pageContext.request.contextPath}/professor/students" class="action-btn view">
                <h3 style="color: #8E44AD; margin-bottom: 10px;">👥 Étudiants</h3>
                <p style="color: #7F8C8D;">Voir et gérer tous les étudiants</p>
            </a>
            <a href="${pageContext.request.contextPath}/professor/question-bank" class="action-btn view">
                <h3 style="color: #16A085; margin-bottom: 10px;">📚 Banque de Questions</h3>
                <p style="color: #7F8C8D;">Gérer vos questions réutilisables</p>
            </a>
        </div>

        <!-- Derniers Quiz -->
        <div class="quizzes-section">
            <h2 class="section-title">📝 Vos Derniers Quiz</h2>
            <c:if test="${not empty quizzes}">
                <div class="quiz-list">
                    <c:forEach var="quiz" items="${quizzes}" begin="0" end="4">
                        <div class="quiz-item">
                            <h4>${quiz.title}</h4>
                            <p><strong>Description:</strong> ${quiz.description}</p>
                            <p><strong>Questions:</strong> ${quiz.questions != null ? quiz.questions.size() : 0}</p>
                            <a href="${pageContext.request.contextPath}/professor/quiz/${quiz.id}" class="btn-primary">Voir les détails</a>
                        </div>
                    </c:forEach>
                </div>
            </c:if>
            <c:if test="${empty quizzes}">
                <p style="text-align: center; color: #7F8C8D; padding: 40px;">
                    Vous n'avez pas encore créé de quiz. <a href="${pageContext.request.contextPath}/professor/create-quiz" style="color: #3498DB;">Créer votre premier quiz</a>
                </p>
            </c:if>
        </div>
    </div>
</body>
</html>
