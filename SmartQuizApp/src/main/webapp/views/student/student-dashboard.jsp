<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Tableau de Bord Étudiant - Smart Quiz</title>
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
            border-radius: 10px;
            margin-bottom: 40px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
        }

        .welcome-section h2 {
            color: #2C3E50;
            font-size: 32px;
            margin-bottom: 10px;
        }

        .welcome-section p {
            color: #333333;
            font-size: 16px;
        }

        .dashboard-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
            gap: 30px;
            margin-top: 30px;
        }

        .dashboard-card {
            background: white;
            border-radius: 15px;
            padding: 40px;
            box-shadow: 0 5px 20px rgba(0,0,0,0.08);
            transition: all 0.3s;
            border: 2px solid transparent;
        }

        .dashboard-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 10px 30px rgba(0,0,0,0.15);
        }

        .dashboard-card.training {
            border-color: #2ECC71;
        }

        .dashboard-card.training:hover {
            border-color: #27ae60;
        }

        .dashboard-card.exam {
            border-color: #3498DB;
        }

        .dashboard-card.exam:hover {
            border-color: #2980b9;
        }

        .card-icon {
            width: 80px;
            height: 80px;
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 40px;
            margin-bottom: 20px;
        }

        .training .card-icon {
            background: rgba(46, 204, 113, 0.1);
            color: #2ECC71;
        }

        .exam .card-icon {
            background: rgba(52, 152, 219, 0.1);
            color: #3498DB;
        }

        .card-title {
            font-size: 28px;
            color: #2C3E50;
            margin-bottom: 15px;
            font-weight: 700;
        }

        .card-description {
            color: #333333;
            font-size: 16px;
            line-height: 1.6;
            margin-bottom: 25px;
        }

        .card-features {
            list-style: none;
            margin-bottom: 25px;
        }

        .card-features li {
            padding: 8px 0;
            color: #333333;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .card-features li::before {
            content: "✓";
            color: #2ECC71;
            font-weight: bold;
            font-size: 18px;
        }

        .btn-action {
            width: 100%;
            padding: 15px 30px;
            border: none;
            border-radius: 8px;
            font-size: 18px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
            text-decoration: none;
            display: inline-block;
            text-align: center;
        }

        .btn-training {
            background: #2ECC71;
            color: white;
        }

        .btn-training:hover {
            background: #27ae60;
            transform: scale(1.02);
        }

        .btn-exam {
            background: #3498DB;
            color: white;
        }

        .btn-exam:hover {
            background: #2980b9;
            transform: scale(1.02);
        }

        .stats-section {
            background: white;
            padding: 30px;
            border-radius: 10px;
            margin-top: 40px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
        }

        .stats-section h3 {
            color: #2C3E50;
            font-size: 24px;
            margin-bottom: 20px;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
        }

        .stat-card {
            background: #ECF0F1;
            padding: 20px;
            border-radius: 10px;
            text-align: center;
        }

        .stat-value {
            font-size: 36px;
            font-weight: bold;
            color: #3498DB;
            margin-bottom: 5px;
        }

        .stat-label {
            color: #333333;
            font-size: 14px;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        @media (max-width: 768px) {
            .dashboard-grid {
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
                <span>Bienvenue, ${student.firstName} ${student.lastName}</span>
                <form action="${pageContext.request.contextPath}/logout" method="post" style="display: inline;">
                    <button type="submit" class="btn-logout">Déconnexion</button>
                </form>
            </div>
        </div>
    </nav>

    <div class="container">
        <div class="welcome-section">
            <h2>👋 Bonjour ${student.firstName}!</h2>
            <p>Bienvenue sur votre tableau de bord. Choisissez un mode pour commencer.</p>
        </div>

        <div class="dashboard-grid">
            <!-- Mode Entraînement -->
            <div class="dashboard-card training">
                <div class="card-icon">📖</div>
                <h3 class="card-title">Mode Entraînement</h3>
                <p class="card-description">
                    Préparez-vous pour vos examens en créant vos propres quiz à partir de vos documents PDF.
                </p>
                <ul class="card-features">
                    <li>Upload de vos propres PDFs</li>
                    <li>Génération de quiz personnalisés</li>
                    <li>Feedback immédiat</li>
                    <li>Explications détaillées</li>
                    <li>Entraînement illimité</li>
                </ul>
                <a href="${pageContext.request.contextPath}/student/training-mode" class="btn-action btn-training">
                    Commencer l'entraînement
                </a>
            </div>

            <!-- Passer un Quiz Officiel -->
            <div class="dashboard-card exam">
                <div class="card-icon">🎯</div>
                <h3 class="card-title">Passer un Quiz</h3>
                <p class="card-description">
                    Passez un quiz officiel créé par votre professeur en utilisant le code d'accès fourni.
                </p>
                <ul class="card-features">
                    <li>Quiz chronométrés</li>
                    <li>Questions variées (QCM/QCU)</li>
                    <li>Notation automatique</li>
                    <li>Résultats détaillés</li>
                    <li>Surveillance anti-triche</li>
                </ul>
                <button class="btn-action btn-exam" onclick="showJoinQuizModal()">
                    Rejoindre un Quiz
                </button>
            </div>
        </div>

        <!-- Statistiques -->
        <div class="stats-section">
            <h3>📊 Vos Statistiques</h3>
            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-value">${totalAttempts != null ? totalAttempts : 0}</div>
                    <div class="stat-label">Quiz Passés</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value">${averageScore != null ? averageScore : 0}%</div>
                    <div class="stat-label">Score Moyen</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value">${successfulQuizzes != null ? successfulQuizzes : 0}</div>
                    <div class="stat-label">Quiz Réussis</div>
                </div>
                <div class="stat-card">
                    <div class="stat-value">${trainingQuizzes != null ? trainingQuizzes : 0}</div>
                    <div class="stat-label">Entraînements</div>
                </div>
            </div>
        </div>
    </div>

    <!-- Modal pour rejoindre un quiz -->
    <div id="joinQuizModal" style="display: none; position: fixed; top: 0; left: 0; width: 100%; height: 100%; background: rgba(0,0,0,0.5); z-index: 1000; align-items: center; justify-content: center;">
        <div style="background: white; padding: 40px; border-radius: 15px; max-width: 500px; width: 90%;">
            <h2 style="color: #2C3E50; margin-bottom: 20px;">Rejoindre un Quiz</h2>
            <p style="color: #333333; margin-bottom: 20px;">Entrez le code d'accès fourni par votre professeur :</p>
            
            <form id="joinQuizForm" action="${pageContext.request.contextPath}/student/join-quiz" method="post">
                <input type="text" 
                       name="quizCode" 
                       id="quizCode" 
                       placeholder="Code du quiz (ex: ABC123XYZ)"
                       required
                       style="width: 100%; padding: 15px; font-size: 18px; border: 2px solid #ECF0F1; border-radius: 8px; margin-bottom: 20px; text-align: center; text-transform: uppercase; letter-spacing: 2px;">
                
                <div style="display: flex; gap: 10px;">
                    <button type="button" 
                            onclick="hideJoinQuizModal()"
                            style="flex: 1; padding: 12px; background: #ECF0F1; color: #333333; border: none; border-radius: 8px; font-size: 16px; font-weight: 600; cursor: pointer;">
                        Annuler
                    </button>
                    <button type="submit"
                            style="flex: 1; padding: 12px; background: #3498DB; color: white; border: none; border-radius: 8px; font-size: 16px; font-weight: 600; cursor: pointer;">
                        Rejoindre
                    </button>
                </div>
            </form>
        </div>
    </div>

    <script>
        function showJoinQuizModal() {
            const modal = document.getElementById('joinQuizModal');
            modal.style.display = 'flex';
            document.getElementById('quizCode').focus();
        }

        function hideJoinQuizModal() {
            const modal = document.getElementById('joinQuizModal');
            modal.style.display = 'none';
            document.getElementById('quizCode').value = '';
        }

        // Fermer le modal en cliquant en dehors
        document.getElementById('joinQuizModal').addEventListener('click', function(e) {
            if (e.target === this) {
                hideJoinQuizModal();
            }
        });

        // Fermer avec la touche Escape
        document.addEventListener('keydown', function(e) {
            if (e.key === 'Escape') {
                hideJoinQuizModal();
            }
        });
    </script>
</body>
</html>