<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" isErrorPage="true" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Erreur Serveur - Smart Quiz</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: #F8F9FA;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }
        .error-container {
            max-width: 600px;
            width: 100%;
            background: white;
            padding: 40px;
            border-radius: 15px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.1);
            text-align: center;
        }
        .error-icon {
            font-size: 80px;
            color: #E74C3C;
            margin-bottom: 20px;
        }
        h1 {
            color: #2C3E50;
            font-size: 32px;
            margin-bottom: 15px;
        }
        p {
            color: #7F8C8D;
            margin-bottom: 30px;
            line-height: 1.6;
        }
        .error-details {
            background: #FFF5F5;
            padding: 20px;
            border-radius: 10px;
            margin: 20px 0;
            text-align: left;
            border-left: 4px solid #E74C3C;
        }
        .error-details pre {
            margin: 10px 0;
            white-space: pre-wrap;
            word-wrap: break-word;
            color: #C0392B;
            font-family: monospace;
        }
        .btn {
            display: inline-flex;
            align-items: center;
            gap: 8px;
            background: #3498DB;
            color: white;
            text-decoration: none;
            padding: 12px 25px;
            border-radius: 8px;
            font-weight: 600;
            transition: all 0.3s;
        }
        .btn:hover {
            background: #2980B9;
            transform: translateY(-2px);
        }
        .btn-back {
            background: #2C3E50;
        }
        .btn-back:hover {
            background: #1A252F;
        }
        .buttons {
            display: flex;
            gap: 15px;
            justify-content: center;
        }
    </style>
</head>
<body>
    <div class="error-container">
        <i class="fas fa-exclamation-circle error-icon"></i>
        <h1>Erreur Serveur</h1>
        <p>Une erreur inattendue s'est produite lors du traitement de votre demande. Nos équipes ont été notifiées et travaillent à résoudre le problème.</p>
        
        <% if (exception != null) { %>
            <div class="error-details">
                <strong>Détails de l'erreur :</strong>
                <pre><%= exception.getMessage() %></pre>
            </div>
        <% } %>
        
        <div class="buttons">
            <a href="javascript:history.back()" class="btn btn-back">
                <i class="fas fa-arrow-left"></i>
                Retour
            </a>
            <a href="${pageContext.request.contextPath}/professor/dashboard" class="btn">
                <i class="fas fa-home"></i>
                Dashboard
            </a>
        </div>
    </div>
</body>
</html>














