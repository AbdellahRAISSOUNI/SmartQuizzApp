<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Résultats - ${quiz.title} - Smart Quiz</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <script src="https://cdn.jsdelivr.net/npm/chart.js"></script>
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
            transform: translateY(-2px);
        }

        .container {
            max-width: 1400px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .page-header {
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            margin-bottom: 30px;
        }

        .page-header h1 {
            color: #2C3E50;
            font-size: 32px;
            margin-bottom: 10px;
        }

        .page-header p {
            color: #7F8C8D;
            font-size: 16px;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
            gap: 20px;
            margin-bottom: 30px;
        }

        .stat-card {
            background: white;
            padding: 25px;
            border-radius: 15px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            text-align: center;
            border-top: 5px solid #3498DB;
            transition: all 0.3s;
        }

        .stat-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
        }

        .stat-value {
            font-size: 48px;
            font-weight: bold;
            color: #3498DB;
            margin-bottom: 10px;
        }

        .stat-label {
            color: #333;
            font-size: 14px;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        .chart-section {
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
            margin-bottom: 30px;
        }

        .chart-section h2 {
            color: #2C3E50;
            margin-bottom: 20px;
            font-size: 24px;
        }

        .attempts-table {
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 2px 10px rgba(0,0,0,0.05);
        }

        .attempts-table h2 {
            color: #2C3E50;
            margin-bottom: 20px;
            font-size: 24px;
        }

        table {
            width: 100%;
            border-collapse: collapse;
        }

        thead {
            background: #2C3E50;
            color: white;
        }

        th, td {
            padding: 15px;
            text-align: left;
            border-bottom: 1px solid #ECF0F1;
        }

        tr:hover {
            background: #F8F9FA;
        }

        .btn-view {
            background: #3498DB;
            color: white;
            padding: 6px 15px;
            border-radius: 6px;
            text-decoration: none;
            font-size: 13px;
        }

        .btn-view:hover {
            background: #2980B9;
        }

        .status-badge {
            padding: 4px 12px;
            border-radius: 12px;
            font-size: 12px;
            font-weight: 600;
        }

        .status-completed {
            background: #D4F6D4;
            color: #2ECC71;
        }

        .status-in-progress {
            background: #FFF3E0;
            color: #E67E22;
        }

        .btn-export {
            background: #2ECC71;
            color: white;
            padding: 10px 20px;
            border: none;
            border-radius: 8px;
            cursor: pointer;
            font-weight: 600;
            margin-left: 15px;
        }

        .btn-export:hover {
            background: #27AE60;
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📊 Smart Quiz - Statistiques</h1>
            <a href="${pageContext.request.contextPath}/professor/quiz/${quiz.id}" class="btn-nav">
                <i class="fas fa-arrow-left"></i> Retour au Quiz
            </a>
        </div>
    </nav>

    <div class="container">
        <div class="page-header">
            <h1>
                <i class="fas fa-chart-bar"></i> Statistiques: ${quiz.title}
            </h1>
            <p>
                <i class="fas fa-info-circle"></i> Analysez les performances de vos étudiants et exportez les résultats
            </p>
        </div>

        <!-- Statistics Cards -->
        <div class="stats-grid">
            <div class="stat-card">
                <div class="stat-value">${totalAttempts}</div>
                <div class="stat-label">Total Tentatives</div>
            </div>
            <div class="stat-card">
                <div class="stat-value">${completedAttempts}</div>
                <div class="stat-label">Complétées</div>
            </div>
            <div class="stat-card">
                <div class="stat-value"><fmt:formatNumber value="${avgScore}" maxFractionDigits="1"/>%</div>
                <div class="stat-label">Score Moyen</div>
            </div>
            <div class="stat-card">
                <div class="stat-value"><fmt:formatNumber value="${passRate}" maxFractionDigits="1"/>%</div>
                <div class="stat-label">Taux de Réussite</div>
            </div>
            <div class="stat-card">
                <div class="stat-value"><fmt:formatNumber value="${avgTime}" maxFractionDigits="1"/>min</div>
                <div class="stat-label">Temps Moyen</div>
            </div>
        </div>

        <!-- Chart Section -->
        <div class="chart-section">
            <h2>
                <i class="fas fa-chart-pie"></i> Distribution des Scores
            </h2>
            <canvas id="scoreChart" style="max-height: 400px;"></canvas>
        </div>

        <!-- Attempts Table -->
        <div class="attempts-table">
            <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
                <h2>
                    <i class="fas fa-list"></i> Toutes les Tentatives (${totalAttempts})
                </h2>
                <div>
                    <button class="btn-export" onclick="exportToCSV()">
                        <i class="fas fa-file-csv"></i> Exporter CSV
                    </button>
                </div>
            </div>

            <c:if test="${not empty attempts}">
                <table>
                    <thead>
                        <tr>
                            <th>Étudiant</th>
                            <th>Email</th>
                            <th>Score</th>
                            <th>Pourcentage</th>
                            <th>Durée</th>
                            <th>Statut</th>
                            <th>Date</th>
                            <th>Actions</th>
                        </tr>
                    </thead>
                    <tbody>
                        <c:forEach var="attempt" items="${attempts}">
                            <tr>
                                <td>${attempt.studentName}</td>
                                <td>${attempt.studentEmail}</td>
                                <td><strong>${attempt.score} / ${attempt.maxScore}</strong></td>
                                <td><fmt:formatNumber value="${attempt.percentage}" maxFractionDigits="1"/>%</td>
                                <td>
                                    <c:if test="${attempt.startTime != null && attempt.endTime != null}">
                                        <fmt:formatNumber value="${(attempt.endTime.time - attempt.startTime.time) / 60000}" maxFractionDigits="1"/> min
                                    </c:if>
                                </td>
                                <td>
                                    <span class="status-badge ${attempt.attemptStatus.isFinished() ? 'status-completed' : 'status-in-progress'}">
                                        ${attempt.attemptStatus.name}
                                    </span>
                                </td>
                                <td>
                                    <fmt:formatDate value="${attempt.startTime}" pattern="dd/MM/yyyy HH:mm"/>
                                </td>
                                <td>
                                    <a href="${pageContext.request.contextPath}/professor/attempt/${attempt.id}" class="btn-view">
                                        <i class="fas fa-eye"></i> Voir
                                    </a>
                                </td>
                            </tr>
                        </c:forEach>
                    </tbody>
                </table>
            </c:if>

            <c:if test="${empty attempts}">
                <div style="text-align: center; padding: 60px 20px; color: #7F8C8D;">
                    <i class="fas fa-inbox" style="font-size: 60px; margin-bottom: 20px;"></i>
                    <p>Aucune tentative pour ce quiz pour le moment.</p>
                </div>
            </c:if>
        </div>
    </div>

    <script>
        // Chart pour la distribution des scores
        const scoreDist = ${stats.scoreDistribution != null ? 'true' : 'false'};
        if (scoreDist) {
            const ctx = document.getElementById('scoreChart').getContext('2d');
            const scoreData = {
                <c:forEach var="entry" items="${stats.scoreDistribution}">
                    '${entry.key}': ${entry.value},
                </c:forEach>
            };
            
            new Chart(ctx, {
                type: 'bar',
                data: {
                    labels: Object.keys(scoreData),
                    datasets: [{
                        label: 'Nombre de tentatives',
                        data: Object.values(scoreData),
                        backgroundColor: '#3498DB',
                        borderColor: '#2980B9',
                        borderWidth: 2
                    }]
                },
                options: {
                    responsive: true,
                    maintainAspectRatio: true,
                    scales: {
                        y: {
                            beginAtZero: true
                        }
                    }
                }
            });
        }

        function exportToCSV() {
            window.location.href = '${pageContext.request.contextPath}/professor/quiz/${quiz.id}/export';
        }
    </script>
</body>
</html>

