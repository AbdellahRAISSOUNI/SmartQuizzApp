<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Créer un Quiz - Smart Quiz</title>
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

        .navbar h1 {
            font-size: 28px;
        }

        .btn-back {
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

        .btn-back:hover {
            background: #d35400;
            transform: translateY(-2px);
        }

        .container {
            max-width: 1000px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .page-header {
            text-align: center;
            margin-bottom: 50px;
        }

        .page-header h1 {
            color: #2C3E50;
            font-size: 42px;
            margin-bottom: 15px;
        }

        .page-header p {
            color: #7F8C8D;
            font-size: 18px;
        }

        .options-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(400px, 1fr));
            gap: 30px;
            margin-top: 40px;
        }

        .option-card {
            background: white;
            padding: 40px;
            border-radius: 20px;
            box-shadow: 0 5px 20px rgba(0,0,0,0.08);
            transition: all 0.3s;
            text-decoration: none;
            color: inherit;
            display: block;
        }

        .option-card:hover {
            transform: translateY(-10px);
            box-shadow: 0 10px 30px rgba(0,0,0,0.15);
        }

        .option-icon {
            width: 80px;
            height: 80px;
            border-radius: 20px;
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 40px;
            margin-bottom: 25px;
        }

        .option-card.ai .option-icon {
            background: rgba(52, 152, 219, 0.1);
            color: #3498DB;
        }

        .option-card.manual .option-icon {
            background: rgba(46, 204, 113, 0.1);
            color: #2ECC71;
        }

        .option-card h2 {
            color: #2C3E50;
            font-size: 28px;
            margin-bottom: 15px;
        }

        .option-card p {
            color: #7F8C8D;
            line-height: 1.8;
            margin-bottom: 25px;
        }

        .features-list {
            list-style: none;
            margin-bottom: 25px;
        }

        .features-list li {
            padding: 10px 0;
            color: #333333;
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .features-list li i {
            color: #2ECC71;
            font-size: 18px;
        }

        .btn-action {
            width: 100%;
            padding: 16px;
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%);
            color: white;
            border: none;
            border-radius: 10px;
            font-size: 18px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
        }

        .option-card.ai .btn-action {
            background: linear-gradient(135deg, #3498DB 0%, #2ECC71 100%);
        }

        .option-card.manual .btn-action {
            background: linear-gradient(135deg, #2ECC71 0%, #3498DB 100%);
        }

        .btn-action:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(0,0,0,0.3);
        }

        @media (max-width: 768px) {
            .options-grid {
                grid-template-columns: 1fr;
            }

            .page-header h1 {
                font-size: 32px;
            }
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📚 Smart Quiz</h1>
            <a href="${pageContext.request.contextPath}/professor/dashboard" class="btn-back">
                <i class="fas fa-arrow-left"></i> Retour au Dashboard
            </a>
        </div>
    </nav>

    <div class="container">
        <div class="page-header">
            <h1>🆕 Créer un Nouveau Quiz</h1>
            <p>Choisissez votre méthode de création</p>
        </div>

        <div class="options-grid">
            <!-- Option 1: AI-Powered PDF -->
            <a href="${pageContext.request.contextPath}/professor/create-quiz/pdf" class="option-card ai">
                <div class="option-icon">
                    <i class="fas fa-robot"></i>
                </div>
                <h2>🤖 Avec l'IA (PDF)</h2>
                <p>
                    Téléchargez un document PDF et laissez notre IA Google Gemini générer 
                    automatiquement des questions pertinentes.
                </p>
                <ul class="features-list">
                    <li><i class="fas fa-check"></i> Upload de PDF</li>
                    <li><i class="fas fa-check"></i> Génération automatique par IA</li>
                    <li><i class="fas fa-check"></i> Gain de temps maximal</li>
                    <li><i class="fas fa-check"></i> Personnalisation possible</li>
                </ul>
                <button class="btn-action">
                    <i class="fas fa-file-pdf"></i>
                    Créer avec PDF
                </button>
            </a>

            <!-- Option 2: Manual Creation -->
            <a href="${pageContext.request.contextPath}/professor/create-quiz/manual" class="option-card manual">
                <div class="option-icon">
                    <i class="fas fa-edit"></i>
                </div>
                <h2>✍️ Création Manuelle</h2>
                <p>
                    Créez votre quiz manuellement en ajoutant chaque question et 
                    option de réponse.
                </p>
                <ul class="features-list">
                    <li><i class="fas fa-check"></i> Contrôle total</li>
                    <li><i class="fas fa-check"></i> Questions personnalisées</li>
                    <li><i class="fas fa-check"></i> Design flexible</li>
                    <li><i class="fas fa-check"></i> Nombre illimité de questions</li>
                </ul>
                <button class="btn-action">
                    <i class="fas fa-hand-point-up"></i>
                    Créer Manuellement
                </button>
            </a>
        </div>
    </div>
</body>
</html>

