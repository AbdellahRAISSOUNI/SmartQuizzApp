<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/fmt" prefix="fmt" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>${quiz.title} - Smart Quiz</title>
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
            max-width: 1200px;
            margin: 40px auto;
            padding: 0 20px;
        }

        .quiz-header {
            background: white;
            padding: 40px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            margin-bottom: 30px;
            border: 1px solid #EEF2F4;
        }

        .quiz-title-section {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            margin-bottom: 25px;
        }

        .quiz-title-section h1 {
            color: #2C3E50;
            font-size: 36px;
            flex: 1;
        }

        .status-badge {
            display: inline-block;
            padding: 8px 20px;
            border-radius: 20px;
            font-size: 14px;
            font-weight: 600;
            margin-left: 20px;
        }

        .status-badge.active {
            background: #D4F6D4;
            color: #2ECC71;
        }

        .status-badge.inactive {
            background: #FFE6E6;
            color: #E74C3C;
        }

        .action-buttons {
            display: flex;
            gap: 15px;
            flex-wrap: wrap;
        }

        .btn {
            padding: 12px 24px;
            border: none;
            border-radius: 8px;
            font-weight: 600;
            cursor: pointer;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            transition: all 0.3s;
        }

        .btn-edit {
            background: #3498DB;
            color: white;
        }

        .btn-edit:hover {
            background: #2980B9;
            transform: translateY(-2px);
        }

        .btn-share {
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%);
            color: white;
        }

        .btn-share:hover {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(52, 152, 219, 0.4);
        }

        .btn-results {
            background: #2ECC71;
            color: white;
        }

        .btn-results:hover {
            background: #27AE60;
            transform: translateY(-2px);
        }

        .btn-delete {
            background: #E74C3C;
            color: white;
        }

        .btn-delete:hover {
            background: #C0392B;
            transform: translateY(-2px);
        }

        .btn-active {
            background: #27AE60;
            color: white;
        }

        .btn-active:hover {
            background: #229954;
            transform: translateY(-2px);
        }

        .btn-inactive {
            background: #95A5A6;
            color: white;
        }

        .btn-inactive:hover {
            background: #7F8C8D;
            transform: translateY(-2px);
        }

        .btn-clone {
            background: #9B59B6;
            color: white;
        }

        .btn-clone:hover {
            background: #8E44AD;
            transform: translateY(-2px);
        }

        .quiz-meta {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
            margin-top: 25px;
        }

        .meta-item {
            padding: 15px;
            background: #F8F9FA;
            border-radius: 10px;
        }

        .meta-label {
            font-size: 12px;
            color: #7F8C8D;
            text-transform: uppercase;
            letter-spacing: 1px;
            margin-bottom: 5px;
        }

        .meta-value {
            font-size: 18px;
            font-weight: 600;
            color: #2C3E50;
        }

        .stats-section {
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            margin-bottom: 30px;
            border: 1px solid #EEF2F4;
        }

        .stats-title {
            font-size: 24px;
            color: #2C3E50;
            margin-bottom: 20px;
        }

        .stats-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 20px;
        }

        .stat-card {
            background: #F8F9FA;
            padding: 25px;
            border-radius: 10px;
            text-align: center;
        }

        .stat-value {
            font-size: 48px;
            font-weight: bold;
            color: #3498DB;
            margin-bottom: 10px;
        }

        .stat-label {
            color: #333333;
            font-size: 14px;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        .questions-section {
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            border: 1px solid #EEF2F4;
        }

        .questions-title {
            font-size: 24px;
            color: #2C3E50;
            margin-bottom: 20px;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .question-item {
            background: #F8F9FA;
            padding: 20px;
            border-radius: 10px;
            margin-bottom: 15px;
            border-left: 4px solid #3498DB;
        }

        .question-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 15px;
        }

        .question-text {
            font-size: 16px;
            color: #333333;
            margin-bottom: 15px;
            font-weight: 600;
        }

        .options-list {
            list-style: none;
            padding-left: 0;
        }

        .option-item {
            padding: 10px 15px;
            background: white;
            margin-bottom: 8px;
            border-radius: 8px;
            border: 2px solid #ECF0F1;
        }

        .option-item.correct {
            background: #D4F6D4;
            border-color: #2ECC71;
        }

        .success-message {
            background: #D4F6D4;
            color: #2ECC71;
            padding: 15px 20px;
            border-radius: 10px;
            margin-bottom: 20px;
            border-left: 4px solid #2ECC71;
        }

        .error-message {
            background: #ffebee;
            color: #c62828;
            padding: 15px 20px;
            border-radius: 10px;
            margin-bottom: 20px;
            border-left: 4px solid #c62828;
        }

        .delete-modal {
            display: none;
            position: fixed;
            z-index: 1000;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            background: rgba(0,0,0,0.5);
        }

        .modal-content {
            background: white;
            margin: 5% auto;
            padding: 0;
            border-radius: 15px;
            width: 550px;
            max-width: 90vw;
            max-height: 90vh;
            box-shadow: 0 5px 30px rgba(0,0,0,0.3);
            overflow: hidden;
            display: flex;
            flex-direction: column;
        }
        

        .modal-header {
            font-size: 24px;
            font-weight: bold;
            color: #2C3E50;
            margin-bottom: 20px;
        }

        .modal-body {
            color: #333;
            margin-bottom: 30px;
            line-height: 1.6;
        }

        .modal-actions {
            display: flex;
            gap: 15px;
            justify-content: flex-end;
        }

        @media (max-width: 768px) {
            .quiz-title-section {
                flex-direction: column;
                gap: 15px;
            }

            .action-buttons {
                width: 100%;
            }

            .btn {
                flex: 1;
                justify-content: center;
            }
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📚 Smart Quiz</h1>
            <div>
                <a href="${pageContext.request.contextPath}/professor/dashboard" class="btn-nav">
                    <i class="fas fa-arrow-left"></i> Dashboard
                </a>
            </div>
        </div>
    </nav>

    <div class="container">
        <c:if test="${not empty param.success}">
            <div class="success-message">
                <i class="fas fa-check-circle"></i>
                <strong>Quiz créé avec succès !</strong> Vous pouvez maintenant partager ce quiz avec vos étudiants.
            </div>
        </c:if>

        <c:if test="${not empty param.error}">
            <div class="error-message">
                <i class="fas fa-exclamation-circle"></i>
                <strong>Erreur :</strong> ${param.error}
            </div>
        </c:if>

        <!-- Quiz Header -->
        <div class="quiz-header">
            <div class="quiz-title-section">
                <div>
                    <h1>${quiz.title}</h1>
                    <p style="color: #7F8C8D; margin-top: 10px;">${quiz.description}</p>
                </div>
                <span class="status-badge ${quiz.active ? 'active' : 'inactive'}">
                    <i class="fas fa-circle"></i> ${quiz.active ? 'Actif' : 'Inactif'}
                </span>
            </div>

            <div class="action-buttons">
                <form method="post" action="${pageContext.request.contextPath}/professor/toggle-quiz-status" style="display: inline;">
                    <input type="hidden" name="quizId" value="${quiz.id}">
                    <input type="hidden" name="redirectUrl" value="${pageContext.request.contextPath}/professor/quiz/${quiz.id}">
                    <button type="submit" class="btn ${quiz.active ? 'btn-inactive' : 'btn-active'}" 
                            onclick="return confirm('Êtes-vous sûr de vouloir ${quiz.active ? 'désactiver' : 'activer'} ce quiz ?');">
                        <i class="fas fa-power-off"></i> ${quiz.active ? 'Désactiver' : 'Activer'}
                    </button>
                </form>
                <form method="post" action="${pageContext.request.contextPath}/professor/clone-quiz" style="display: inline;">
                    <input type="hidden" name="quizId" value="${quiz.id}">
                    <input type="hidden" name="redirectUrl" value="${pageContext.request.contextPath}/professor/quizzes">
                    <button type="submit" class="btn btn-clone" onclick="return confirm('Êtes-vous sûr de vouloir dupliquer ce quiz ?');">
                        <i class="fas fa-copy"></i> Dupliquer
                    </button>
                </form>
                <a href="${pageContext.request.contextPath}/professor/edit-quiz?id=${quiz.id}" class="btn btn-edit">
                    <i class="fas fa-edit"></i> Modifier
                </a>
                <a href="#" class="btn btn-share" onclick="showShareModal(); return false;">
                    <i class="fas fa-share-alt"></i> Partager
                </a>
                <a href="${pageContext.request.contextPath}/professor/quiz/${quiz.id}/stats" class="btn btn-results">
                    <i class="fas fa-chart-bar"></i> Statistiques (${totalAttempts})
                </a>
                <a href="#" class="btn btn-delete" onclick="showDeleteModal(); return false;">
                    <i class="fas fa-trash"></i> Supprimer
                </a>
            </div>

            <div class="quiz-meta">
                <div class="meta-item">
                    <div class="meta-label"><i class="fas fa-clock"></i> Durée</div>
                    <div class="meta-value">${quiz.timeLimit != null ? quiz.timeLimit : 'Illimitée'} min</div>
                </div>
                <div class="meta-item">
                    <div class="meta-label"><i class="fas fa-signal"></i> Difficulté</div>
                    <div class="meta-value">${quiz.difficultyLevel.name}</div>
                </div>
                <div class="meta-item">
                    <div class="meta-label"><i class="fas fa-list-ol"></i> Questions</div>
                    <div class="meta-value">${quiz.questions.size()}</div>
                </div>
                <div class="meta-item">
                    <div class="meta-label"><i class="fas fa-file-alt"></i> Type</div>
                    <div class="meta-value">${quiz.quizType.name}</div>
                </div>
            </div>
        </div>

        <!-- Statistics -->
        <div class="stats-section">
            <h2 class="stats-title">
                <i class="fas fa-chart-pie"></i> Statistiques
            </h2>
            <div class="stats-grid">
                <div class="stat-card">
                    <div class="stat-value">${totalAttempts}</div>
                    <div class="stat-label">Tentatives</div>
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
                    <div class="stat-value"><fmt:formatNumber value="${successRate}" maxFractionDigits="1"/>%</div>
                    <div class="stat-label">Taux de Réussite</div>
                </div>
            </div>
        </div>

        <!-- Questions -->
        <div class="questions-section">
            <h2 class="questions-title">
                <i class="fas fa-question-circle"></i>
                Questions (${quiz.questions.size()})
            </h2>

            <c:forEach var="question" items="${quiz.questions}" varStatus="status">
                <div class="question-item">
                    <div class="question-header">
                        <span style="background: #3498DB; color: white; padding: 6px 15px; border-radius: 20px; font-weight: bold;">
                            Question ${status.index + 1} - ${question.points} point(s)
                        </span>
                        <span style="color: #7F8C8D; font-size: 14px;">
                            <i class="fas fa-tag"></i> ${question.questionType.name}
                        </span>
                    </div>
                    <div class="question-text">
                        ${question.text}
                    </div>
                    <ul class="options-list">
                        <c:forEach var="option" items="${question.options}">
                            <li class="option-item ${option.correct ? 'correct' : ''}">
                                <c:if test="${option.correct}">
                                    <i class="fas fa-check-circle" style="color: #2ECC71; margin-right: 8px;"></i>
                                </c:if>
                                ${option.text}
                            </li>
                        </c:forEach>
                    </ul>
                </div>
            </c:forEach>
        </div>
    </div>

    <!-- Modal de partage -->
    <div id="shareModal" class="delete-modal">
        <div class="modal-content" style="animation: slideDown 0.3s ease;">
            <div style="padding: 20px; border-bottom: 2px solid #ECF0F1;">
                <div style="display: flex; align-items: center; gap: 12px;">
                    <div style="width: 45px; height: 45px; background: linear-gradient(135deg, #3498DB, #2C3E50); border-radius: 10px; display: flex; align-items: center; justify-content: center; flex-shrink: 0;">
                        <i class="fas fa-key" style="color: white; font-size: 18px;"></i>
                    </div>
                    <div style="min-width: 0;">
                        <div style="font-size: 16px; font-weight: 700; color: #2C3E50; line-height: 1.2;">Générer un Token</div>
                        <div style="font-size: 12px; color: #7F8C8D; margin-top: 2px; line-height: 1.3;">Créez un code d'accès</div>
                    </div>
                </div>
            </div>
            
            <div style="padding: 20px; max-height: calc(90vh - 140px); overflow-y: auto;">
                <div style="background: #E3F2FD; padding: 12px 15px; border-radius: 8px; margin-bottom: 18px; border-left: 3px solid #3498DB;">
                    <p style="color: #2C3E50; margin: 0; font-size: 13px; line-height: 1.5;">
                        <i class="fas fa-info-circle" style="color: #3498DB;"></i> Les étudiants utiliseront ce token pour accéder au quiz.
                    </p>
                </div>
                
                <div style="margin-bottom: 18px;">
                    <label class="form-label" for="expiryDays" style="display: flex; align-items: center; gap: 6px; margin-bottom: 8px; font-size: 13px;">
                        <i class="fas fa-clock" style="color: #E67E22; font-size: 14px;"></i>
                        <span>Durée de validité</span>
                    </label>
                    <select id="expiryDays" class="form-select" style="font-size: 14px;">
                        <option value="0">Permanent</option>
                        <option value="1" selected>1 jour</option>
                        <option value="7">7 jours</option>
                        <option value="30">30 jours</option>
                        <option value="90">90 jours</option>
                    </select>
                </div>
                
                <button onclick="generateShareLink()" class="btn" style="background: linear-gradient(135deg, #2ECC71, #27AE60); color: white; width: 100%; padding: 14px; font-size: 15px; box-shadow: 0 4px 12px rgba(46, 204, 113, 0.3); transition: all 0.3s;">
                    <i class="fas fa-magic"></i> Générer le Token
                </button>
                
                <div id="shareUrlDisplay" style="display: none; margin-top: 20px; animation: fadeIn 0.4s ease;">
                    <div style="background: linear-gradient(135deg, #F8F9FA, #E8F5E9); padding: 15px; border-radius: 10px; border: 2px solid #2ECC71;">
                        <div style="display: flex; align-items: center; gap: 8px; margin-bottom: 12px;">
                            <i class="fas fa-check-circle" style="color: #2ECC71; font-size: 18px;"></i>
                            <span style="font-weight: 600; color: #2C3E50; font-size: 14px;">Token généré</span>
                        </div>
                        
                        <div style="background: white; padding: 10px; border-radius: 8px; margin-bottom: 12px;">
                            <label style="font-size: 10px; color: #7F8C8D; text-transform: uppercase; letter-spacing: 0.5px; display: block; margin-bottom: 6px;">Code d'accès</label>
                            <input type="text" id="shareUrl" class="form-input" style="font-weight: 700; letter-spacing: 3px; text-align: center; font-size: 18px; background: #2C3E50; color: #2ECC71; border: 2px solid #2ECC71; font-family: 'Courier New', monospace; padding: 10px;" readonly>
                        </div>
                        
                        <button onclick="copyShareLink()" class="btn" style="background: #2ECC71; color: white; width: 100%; padding: 12px; font-size: 14px; transition: all 0.3s;">
                            <i class="fas fa-copy"></i> Copier le Token
                        </button>
                        
                        <div style="margin-top: 12px; padding: 10px; background: rgba(255,255,255,0.8); border-radius: 6px;">
                            <p id="expiryInfo" style="color: #555; font-size: 12px; margin: 0;">
                                <i class="fas fa-calendar" style="color: #E67E22; font-size: 11px;"></i> 
                                <strong>Expiration :</strong> <span id="expiryText"></span>
                            </p>
                        </div>
                    </div>
                </div>
            </div>
            
            <div style="padding: 15px; border-top: 1px solid #ECF0F1; background: #F8F9FA; border-radius: 0 0 15px 15px;">
                <button class="btn" onclick="closeShareModal()" style="background: #ECF0F1; color: #2C3E50; width: 100%; padding: 12px; font-size: 14px;">
                    <i class="fas fa-times"></i> Fermer
                </button>
            </div>
        </div>
    </div>
    
    <style>
        @keyframes slideDown {
            from {
                opacity: 0;
                transform: translateY(-30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }
        
        @keyframes fadeIn {
            from {
                opacity: 0;
            }
            to {
                opacity: 1;
            }
        }
    </style>

    <!-- Modal de suppression -->
    <div id="deleteModal" class="delete-modal">
        <div class="modal-content">
            <div class="modal-header">
                <i class="fas fa-exclamation-triangle" style="color: #E74C3C; margin-right: 10px;"></i>
                Confirmer la suppression
            </div>
            <div class="modal-body">
                <p>Êtes-vous sûr de vouloir supprimer le quiz <strong>"${quiz.title}"</strong> ?</p>
                <p>Cette action est irréversible et supprimera :</p>
                <ul style="margin-left: 20px; margin-top: 10px;">
                    <li>Le quiz et toutes ses questions</li>
                    <li>Toutes les options de réponse</li>
                    <li>Les tentatives associées</li>
                </ul>
                <p style="color: #E74C3C; font-weight: bold; margin-top: 15px;">
                    <i class="fas fa-exclamation-circle"></i> Attention : Cette action est définitive !
                </p>
            </div>
            <div class="modal-actions">
                <button class="btn" onclick="closeDeleteModal()" style="background: #95A5A6; color: white;">
                    <i class="fas fa-times"></i> Annuler
                </button>
                <form id="deleteForm" method="post" action="${pageContext.request.contextPath}/professor/delete-quiz" style="display: inline;">
                    <input type="hidden" name="quizId" value="${quiz.id}">
                    <button type="submit" class="btn btn-delete">
                        <i class="fas fa-trash"></i> Supprimer
                    </button>
                </form>
            </div>
        </div>
    </div>

    <script>
        function showShareModal() {
            document.getElementById('shareModal').style.display = 'block';
        }

        function closeShareModal() {
            document.getElementById('shareModal').style.display = 'none';
        }

        function generateShareLink() {
            const expiryDays = document.getElementById('expiryDays').value;
            const quizId = ${quiz.id};
            
            fetch('${pageContext.request.contextPath}/professor/share-quiz', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/x-www-form-urlencoded',
                },
                body: 'quizId=' + quizId + '&expiryDays=' + expiryDays
            })
            .then(response => response.json())
             .then(data => {
                 if (data.success) {
                     // Afficher seulement le token (pas l'URL complète)
                     document.getElementById('shareUrl').value = data.token;
                     document.getElementById('shareUrlDisplay').style.display = 'block';
                     
                     // Formater la date d'expiration
                     const expiryDate = data.expiryDate;
                     let expiryText = '';
                     if (expiryDate === 'Jamais') {
                         expiryText = '<span style="color: #2ECC71; font-weight: 600;">Jamais (permanent)</span>';
                     } else {
                         expiryText = '<span style="color: #E67E22;">' + expiryDate + '</span>';
                     }
                     document.getElementById('expiryText').innerHTML = expiryText;
                 } else {
                     alert('Erreur lors de la génération du token');
                 }
             })
            .catch(error => {
                console.error('Error:', error);
                alert('Erreur lors de la génération du token');
            });
        }

        function copyShareLink() {
            const shareUrlInput = document.getElementById('shareUrl');
            shareUrlInput.select();
            shareUrlInput.setSelectionRange(0, 99999);
            document.execCommand('copy');
            
            // Feedback visuel
            const btn = event.target.closest('button');
            const originalText = btn.innerHTML;
            btn.innerHTML = '<i class="fas fa-check"></i> Copié !';
            btn.style.background = '#2ECC71';
            setTimeout(() => {
                btn.innerHTML = originalText;
                btn.style.background = '#2ECC71';
            }, 2000);
        }

        const shareModalHandler = function(event) {
            const modal = document.getElementById('shareModal');
            if (event.target == modal) {
                closeShareModal();
            }
        };
        
        window.addEventListener('click', shareModalHandler);

        function showDeleteModal() {
            document.getElementById('deleteModal').style.display = 'block';
        }

        function closeDeleteModal() {
            document.getElementById('deleteModal').style.display = 'none';
        }
    </script>
</body>
</html>

