<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Mes Quiz - Smart Quiz</title>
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

        .page-header {
            background: white;
            padding: 30px;
            border-radius: 14px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            margin-bottom: 30px;
            border: 1px solid #EEF2F4;
        }

        .filters-section {
            background: white;
            padding: 20px;
            border-radius: 12px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            margin-bottom: 20px;
            border: 1px solid #EEF2F4;
        }

        .filters-row {
            display: flex;
            gap: 15px;
            flex-wrap: wrap;
            align-items: end;
        }

        .filter-group {
            flex: 1;
            min-width: 200px;
        }

        .filter-group label {
            display: block;
            margin-bottom: 5px;
            color: #2C3E50;
            font-weight: 600;
            font-size: 14px;
        }

        .filter-group input,
        .filter-group select {
            width: 100%;
            padding: 10px;
            border: 2px solid #ECF0F1;
            border-radius: 8px;
            font-size: 14px;
            transition: all 0.3s;
        }

        .filter-group input:focus,
        .filter-group select:focus {
            outline: none;
            border-color: #3498DB;
        }

        .btn-filter {
            background: #3498DB;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 8px;
            cursor: pointer;
            font-weight: 600;
            transition: all 0.3s;
        }

        .btn-filter:hover {
            background: #2980B9;
        }

        .btn-reset {
            background: #7F8C8D;
            color: white;
            border: none;
            padding: 10px 20px;
            border-radius: 8px;
            cursor: pointer;
            font-weight: 600;
            transition: all 0.3s;
        }

        .btn-reset:hover {
            background: #5F6C6D;
        }

        .page-header h1 {
            color: #2C3E50;
            font-size: 32px;
        }

        .btn-create {
            background: #2ECC71;
            color: white;
            padding: 12px 30px;
            border: none;
            border-radius: 8px;
            font-weight: 600;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            gap: 10px;
            transition: all 0.3s;
        }

        .btn-create:hover {
            background: #27AE60;
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(46, 204, 113, 0.4);
        }

        .quizzes-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
            gap: 25px;
        }

        .quiz-card {
            background: white;
            padding: 30px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            transition: transform .15s ease, box-shadow .2s ease;
            border-left: 5px solid #3498DB;
            border: 1px solid #EEF2F4;
        }

        .quiz-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 5px 20px rgba(0,0,0,0.1);
        }

        .quiz-card-header {
            display: flex;
            justify-content: space-between;
            align-items: flex-start;
            margin-bottom: 15px;
        }

        .quiz-card h3 {
            color: #2C3E50;
            font-size: 20px;
            flex: 1;
        }

        .status-badge {
            padding: 6px 15px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 600;
        }

        .status-badge.active {
            background: #D4F6D4;
            color: #2ECC71;
        }

        .status-badge.inactive {
            background: #FFE6E6;
            color: #E74C3C;
        }

        .quiz-meta {
            color: #7F8C8D;
            margin-bottom: 10px;
            font-size: 14px;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .quiz-description {
            color: #333333;
            margin-bottom: 20px;
            line-height: 1.6;
        }

        .quiz-stats {
            display: grid;
            grid-template-columns: repeat(3, 1fr);
            gap: 10px;
            margin-bottom: 20px;
            padding-top: 20px;
            border-top: 1px solid #ECF0F1;
        }

        .stat-item {
            text-align: center;
        }

        .stat-number {
            font-size: 24px;
            font-weight: bold;
            color: #3498DB;
        }

        .stat-label {
            font-size: 12px;
            color: #7F8C8D;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        .quiz-card-header {
            display: flex;
            justify-content: space-between;
            align-items: center;
            margin-bottom: 15px;
        }

        .status-badge {
            padding: 6px 12px;
            border-radius: 20px;
            font-size: 12px;
            font-weight: 600;
        }

        .status-badge.active {
            background: #D4F6D4;
            color: #2ECC71;
        }

        .status-badge.inactive {
            background: #FFE6E6;
            color: #E74C3C;
        }

        .quiz-actions {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
        }

        .action-btn {
            padding: 10px 15px;
            border: none;
            border-radius: 8px;
            font-size: 14px;
            font-weight: 600;
            cursor: pointer;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            gap: 6px;
            transition: all 0.3s;
            flex: 1;
            justify-content: center;
        }

        .btn-view {
            background: #3498DB;
            color: white;
        }

        .btn-view:hover {
            background: #2980B9;
            transform: translateY(-2px);
        }

        .btn-share {
            background: #2C3E50;
            color: white;
        }

        .btn-share:hover {
            background: #1A252F;
            transform: translateY(-2px);
        }

        .btn-edit {
            background: #3498DB;
            color: white;
        }

        .btn-edit:hover {
            background: #2980B9;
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

        .btn-delete {
            background: #E74C3C;
            color: white;
        }

        .btn-delete:hover {
            background: #C0392B;
            transform: translateY(-2px);
        }

        .empty-state {
            background: white;
            padding: 80px 40px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            text-align: center;
            border: 1px solid #EEF2F4;
        }

        .empty-state i {
            font-size: 80px;
            color: #BDC3C7;
            margin-bottom: 20px;
        }

        .empty-state h2 {
            color: #2C3E50;
            margin-bottom: 15px;
        }

        .empty-state p {
            color: #7F8C8D;
            margin-bottom: 30px;
        }

        .bulk-actions-bar {
            background: #3498DB;
            color: white;
            padding: 15px 20px;
            border-radius: 10px;
            margin-bottom: 20px;
            box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
        }

        .bulk-actions-content {
            display: flex;
            justify-content: space-between;
            align-items: center;
            flex-wrap: wrap;
            gap: 15px;
        }

        .bulk-actions-buttons {
            display: flex;
            gap: 10px;
            flex-wrap: wrap;
        }

        .btn-bulk {
            padding: 8px 16px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-weight: 600;
            transition: all 0.3s;
            color: white;
        }

        .btn-bulk-activate {
            background: #27AE60;
        }

        .btn-bulk-activate:hover {
            background: #229954;
        }

        .btn-bulk-deactivate {
            background: #95A5A6;
        }

        .btn-bulk-deactivate:hover {
            background: #7F8C8D;
        }

        .btn-bulk-delete {
            background: #E74C3C;
        }

        .btn-bulk-delete:hover {
            background: #C0392B;
        }

        .btn-bulk-cancel {
            background: #34495E;
        }

        .btn-bulk-cancel:hover {
            background: #2C3E50;
        }

        .quiz-card {
            position: relative;
        }

        .quiz-checkbox {
            position: absolute;
            top: 15px;
            left: 15px;
            z-index: 10;
        }

        .quiz-checkbox-input {
            width: 20px;
            height: 20px;
            cursor: pointer;
            accent-color: #3498DB;
        }

        .select-all-container {
            margin-bottom: 15px;
            padding: 10px;
            background: #F8F9FA;
            border-radius: 8px;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .select-all-container input[type="checkbox"] {
            width: 18px;
            height: 18px;
            cursor: pointer;
            accent-color: #3498DB;
        }

        @media (max-width: 768px) {
            .quizzes-grid {
                grid-template-columns: 1fr;
            }

            .page-header {
                flex-direction: column;
                align-items: flex-start;
            }

            .bulk-actions-content {
                flex-direction: column;
                align-items: stretch;
            }

            .bulk-actions-buttons {
                width: 100%;
            }

            .btn-bulk {
                flex: 1;
            }
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📚 Smart Quiz</h1>
            <a href="${pageContext.request.contextPath}/professor/dashboard" class="btn-nav">
                <i class="fas fa-arrow-left"></i> Dashboard
            </a>
        </div>
    </nav>

    <div class="container">
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="alert alert-success" style="background: #D4F6D4; color: #2ECC71; padding: 15px 20px; border-radius: 10px; margin-bottom: 20px; border-left: 4px solid #2ECC71;">
                <i class="fas fa-check-circle"></i>
                <strong>Succès :</strong> ${sessionScope.successMessage}
            </div>
            <c:remove var="successMessage" scope="session"/>
        </c:if>

        <div class="page-header" style="display: flex; justify-content: space-between; align-items: center;">
            <div>
                <h1>📋 Mes Quiz (${totalQuizzes})</h1>
                <p style="color: #7F8C8D; margin-top: 5px;">Gérez tous vos quiz et analysez les résultats</p>
            </div>
            <a href="${pageContext.request.contextPath}/professor/create-quiz" class="btn-create">
                <i class="fas fa-plus"></i> Créer un Quiz
            </a>
        </div>

        <!-- Filters Section -->
        <div class="filters-section">
            <div class="filters-row">
                <div class="filter-group">
                    <label><i class="fas fa-search"></i> Rechercher</label>
                    <input type="text" id="search-input" placeholder="Rechercher par titre...">
                </div>
                <div class="filter-group">
                    <label><i class="fas fa-filter"></i> Difficulté</label>
                    <select id="difficulty-filter">
                        <option value="">Toutes</option>
                        <option value="EASY">Facile</option>
                        <option value="MEDIUM">Moyen</option>
                        <option value="HARD">Difficile</option>
                    </select>
                </div>
                <div class="filter-group">
                    <label><i class="fas fa-sort"></i> Trier par</label>
                    <select id="sort-filter">
                        <option value="date">Date (Plus récent)</option>
                        <option value="title">Titre (A-Z)</option>
                        <option value="attempts">Tentatives</option>
                        <option value="score">Score moyen</option>
                    </select>
                </div>
                <div>
                    <button class="btn-filter" onclick="applyFilters()">
                        <i class="fas fa-search"></i> Filtrer
                    </button>
                    <button class="btn-reset" onclick="resetFilters()">
                        <i class="fas fa-redo"></i> Réinitialiser
                    </button>
                </div>
            </div>
        </div>

        <!-- Bulk Actions Bar -->
        <div id="bulk-actions-bar" class="bulk-actions-bar" style="display: none;">
            <div class="bulk-actions-content">
                <span id="selected-count">0</span> quiz(s) sélectionné(s)
                <div class="bulk-actions-buttons">
                    <button type="button" class="btn-bulk btn-bulk-activate" onclick="bulkAction('activate')">
                        <i class="fas fa-check"></i> Activer
                    </button>
                    <button type="button" class="btn-bulk btn-bulk-deactivate" onclick="bulkAction('deactivate')">
                        <i class="fas fa-times"></i> Désactiver
                    </button>
                    <button type="button" class="btn-bulk btn-bulk-delete" onclick="bulkAction('delete')">
                        <i class="fas fa-trash"></i> Supprimer
                    </button>
                    <button type="button" class="btn-bulk btn-bulk-cancel" onclick="clearSelection()">
                        <i class="fas fa-times"></i> Annuler
                    </button>
                </div>
            </div>
        </div>

        <c:if test="${not empty quizzes}">
            <div class="select-all-container">
                <input type="checkbox" id="select-all-checkbox" onchange="toggleSelectAll(this)">
                <label for="select-all-checkbox" style="cursor: pointer; font-weight: 600; color: #2C3E50;">
                    Tout sélectionner
                </label>
            </div>
            <div class="quizzes-grid" id="quizzes-container">
                <c:forEach var="quiz" items="${quizzes}">
                    <c:set var="quizStats" value="${statisticsMap[quiz.id]}" />
                    <div class="quiz-card" 
                         data-quiz-id="${quiz.id}" 
                         data-difficulty="${quiz.difficultyLevel.name}"
                         data-date="${quiz.createdAt.time}"
                         data-attempts="${quizStats != null ? quizStats.totalAttempts : 0}"
                         data-score="${quizStats != null ? quizStats.averageScore : 0}">
                        <div class="quiz-checkbox">
                            <input type="checkbox" class="quiz-checkbox-input" value="${quiz.id}" onchange="updateBulkActions()">
                        </div>
                        <div class="quiz-card-header">
                            <h3>${quiz.title}</h3>
                            <span class="status-badge ${quiz.active ? 'active' : 'inactive'}">
                                ${quiz.active ? 'Actif' : 'Inactif'}
                            </span>
                        </div>

                        <div class="quiz-description">
                            ${quiz.description}
                        </div>

                        <div class="quiz-meta">
                            <i class="fas fa-list-ol"></i> ${quiz.questions != null ? quiz.questions.size() : 0} questions
                        </div>

                        <div class="quiz-meta">
                            <i class="fas fa-signal"></i> ${quiz.difficultyLevel.name}
                        </div>

                        <div class="quiz-meta">
                            <i class="fas fa-clock"></i> ${quiz.timeLimit != null ? quiz.timeLimit : '∞'} min
                        </div>

                        <c:set var="quizStats" value="${statisticsMap[quiz.id]}" />
                        <div class="quiz-stats">
                            <div class="stat-item">
                                <div class="stat-number">${quizStats != null ? quizStats.totalAttempts : 0}</div>
                                <div class="stat-label">Tentatives</div>
                            </div>
                            <div class="stat-item">
                                <div class="stat-number">${quizStats != null ? quizStats.averageScoreFormatted : 'N/A'}</div>
                                <div class="stat-label">Moyenne</div>
                            </div>
                            <div class="stat-item">
                                <div class="stat-number">${quizStats != null ? quizStats.passedAttempts : 0}</div>
                                <div class="stat-label">Réussis</div>
                            </div>
                        </div>

                        <div class="quiz-actions">
                            <form method="post" action="${pageContext.request.contextPath}/professor/toggle-quiz-status" style="display: inline;" onsubmit="return confirm('Êtes-vous sûr de vouloir ${quiz.active ? 'désactiver' : 'activer'} ce quiz ?');">
                                <input type="hidden" name="quizId" value="${quiz.id}">
                                <input type="hidden" name="redirectUrl" value="${pageContext.request.contextPath}/professor/quizzes">
                                <button type="submit" class="action-btn ${quiz.active ? 'btn-inactive' : 'btn-active'}" title="${quiz.active ? 'Désactiver le quiz' : 'Activer le quiz'}">
                                    <i class="fas fa-power-off"></i> ${quiz.active ? 'Désactiver' : 'Activer'}
                                </button>
                            </form>
                            <a href="${pageContext.request.contextPath}/professor/quiz/${quiz.id}" class="action-btn btn-view">
                                <i class="fas fa-eye"></i> Voir
                            </a>
                            <form method="post" action="${pageContext.request.contextPath}/professor/clone-quiz" style="display: inline;" onsubmit="return confirm('Êtes-vous sûr de vouloir dupliquer ce quiz ?');">
                                <input type="hidden" name="quizId" value="${quiz.id}">
                                <input type="hidden" name="redirectUrl" value="${pageContext.request.contextPath}/professor/quizzes">
                                <button type="submit" class="action-btn btn-clone" title="Dupliquer ce quiz">
                                    <i class="fas fa-copy"></i> Dupliquer
                                </button>
                            </form>
                            <a href="${pageContext.request.contextPath}/professor/edit-quiz?id=${quiz.id}" class="action-btn btn-edit">
                                <i class="fas fa-edit"></i> Modifier
                            </a>
                            <a href="#" class="action-btn btn-delete" onclick="confirmDelete(${quiz.id}, '${quiz.title}'); return false;">
                                <i class="fas fa-trash"></i> Supprimer
                            </a>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:if>

        <c:if test="${empty quizzes}">
            <div class="empty-state">
                <i class="fas fa-folder-open"></i>
                <h2>Aucun quiz créé</h2>
                <p>Vous n'avez pas encore créé de quiz. Commencez par créer votre premier quiz !</p>
                <a href="${pageContext.request.contextPath}/professor/create-quiz" class="btn-create" style="margin-top: 20px;">
                    <i class="fas fa-plus"></i> Créer mon Premier Quiz
                </a>
            </div>
        </c:if>
    </div>

    <script>
        function showShareModal(quizId) {
            alert('Fonction de partage à implémenter prochainement pour le quiz #' + quizId);
        }

        function confirmDelete(quizId, quizTitle) {
            if (confirm('Êtes-vous sûr de vouloir supprimer le quiz "' + quizTitle + '" ?\n\nCette action est irréversible.')) {
                const form = document.createElement('form');
                form.method = 'post';
                form.action = '${pageContext.request.contextPath}/professor/delete-quiz';
                
                const quizIdInput = document.createElement('input');
                quizIdInput.type = 'hidden';
                quizIdInput.name = 'quizId';
                quizIdInput.value = quizId;
                
                form.appendChild(quizIdInput);
                document.body.appendChild(form);
                form.submit();
            }
        }

        // Bulk Actions Functions
        function updateBulkActions() {
            const checkboxes = document.querySelectorAll('.quiz-checkbox-input:checked');
            const selectedCount = checkboxes.length;
            const bulkBar = document.getElementById('bulk-actions-bar');
            const countSpan = document.getElementById('selected-count');
            
            if (selectedCount > 0) {
                bulkBar.style.display = 'block';
                countSpan.textContent = selectedCount;
            } else {
                bulkBar.style.display = 'none';
            }
            
            // Update select all checkbox
            const allCheckboxes = document.querySelectorAll('.quiz-checkbox-input');
            const selectAllCheckbox = document.getElementById('select-all-checkbox');
            if (selectAllCheckbox) {
                selectAllCheckbox.checked = selectedCount === allCheckboxes.length && allCheckboxes.length > 0;
            }
        }

        function toggleSelectAll(checkbox) {
            const allCheckboxes = document.querySelectorAll('.quiz-checkbox-input');
            allCheckboxes.forEach(cb => {
                cb.checked = checkbox.checked;
            });
            updateBulkActions();
        }

        function clearSelection() {
            const allCheckboxes = document.querySelectorAll('.quiz-checkbox-input');
            allCheckboxes.forEach(cb => {
                cb.checked = false;
            });
            const selectAllCheckbox = document.getElementById('select-all-checkbox');
            if (selectAllCheckbox) {
                selectAllCheckbox.checked = false;
            }
            updateBulkActions();
        }

        function getSelectedQuizIds() {
            const checkboxes = document.querySelectorAll('.quiz-checkbox-input:checked');
            return Array.from(checkboxes).map(cb => cb.value);
        }

        function bulkAction(action) {
            const selectedIds = getSelectedQuizIds();
            if (selectedIds.length === 0) {
                alert('Veuillez sélectionner au moins un quiz.');
                return;
            }
            
            let confirmMessage = '';
            let actionText = '';
            
            switch(action) {
                case 'activate':
                    actionText = 'activer';
                    confirmMessage = `Êtes-vous sûr de vouloir activer ${selectedIds.length} quiz(s) ?`;
                    break;
                case 'deactivate':
                    actionText = 'désactiver';
                    confirmMessage = `Êtes-vous sûr de vouloir désactiver ${selectedIds.length} quiz(s) ?`;
                    break;
                case 'delete':
                    actionText = 'supprimer';
                    confirmMessage = `Êtes-vous sûr de vouloir supprimer ${selectedIds.length} quiz(s) ?\n\nCette action est irréversible !`;
                    break;
            }
            
            if (!confirm(confirmMessage)) {
                return;
            }
            
            // Create and submit form
            const form = document.createElement('form');
            form.method = 'post';
            form.action = '${pageContext.request.contextPath}/professor/bulk-actions';
            
            // Add action parameter
            const actionInput = document.createElement('input');
            actionInput.type = 'hidden';
            actionInput.name = 'action';
            actionInput.value = action;
            form.appendChild(actionInput);
            
            // Add quiz IDs
            selectedIds.forEach(id => {
                const idInput = document.createElement('input');
                idInput.type = 'hidden';
                idInput.name = 'quizIds';
                idInput.value = id;
                form.appendChild(idInput);
            });
            
            document.body.appendChild(form);
            form.submit();
        }
    </script>

    <script>
        // Filter and search functionality
        function applyFilters() {
            const searchTerm = document.getElementById('search-input').value.toLowerCase();
            const difficulty = document.getElementById('difficulty-filter').value;
            const sortBy = document.getElementById('sort-filter').value;
            
            const quizCards = document.querySelectorAll('.quiz-card');
            let visibleCount = 0;
            
            // Convert to array for sorting
            const quizzesArray = Array.from(quizCards);
            
            // Apply filters and search
            quizzesArray.forEach(card => {
                const quizId = card.dataset.quizId;
                const titleElement = card.querySelector('h3');
                const title = titleElement ? titleElement.textContent.toLowerCase() : '';
                const descriptionElement = card.querySelector('.quiz-description');
                const description = descriptionElement ? descriptionElement.textContent.toLowerCase() : '';
                const quizDifficulty = card.dataset.difficulty;
                const statusBadge = card.querySelector('.status-badge');
                const isActive = statusBadge ? statusBadge.classList.contains('active') : true;
                
                let visible = true;
                
                // Search filter (search in title and description)
                if (searchTerm) {
                    if (!title.includes(searchTerm) && !description.includes(searchTerm)) {
                        visible = false;
                    }
                }
                
                // Difficulty filter
                if (difficulty && quizDifficulty !== difficulty) {
                    visible = false;
                }
                
                card.style.display = visible ? 'block' : 'none';
                if (visible) visibleCount++;
            });
            
            // Sort
            if (sortBy) {
                sortQuizzes(quizzesArray, sortBy);
            }
            
            // Update count
            const headerTitle = document.querySelector('.page-header h1');
            if (headerTitle) {
                headerTitle.textContent = `📋 Mes Quiz (${visibleCount} affiché${visibleCount > 1 ? 's' : ''})`;
            }
        }
        
        function sortQuizzes(quizzesArray, sortBy) {
            const container = document.querySelector('.quizzes-grid');
            quizzesArray.sort((a, b) => {
                switch(sortBy) {
                    case 'title':
                        const titleA = a.querySelector('h3') ? a.querySelector('h3').textContent : '';
                        const titleB = b.querySelector('h3') ? b.querySelector('h3').textContent : '';
                        return titleA.localeCompare(titleB);
                    case 'date':
                        return parseInt(b.dataset.date) - parseInt(a.dataset.date);
                    case 'attempts':
                        return parseInt(b.dataset.attempts) - parseInt(a.dataset.attempts);
                    case 'score':
                        return parseFloat(b.dataset.score) - parseFloat(a.dataset.score);
                    default:
                        return 0;
                }
            });
            
            quizzesArray.forEach(card => {
                container.appendChild(card);
            });
        }
        
        function resetFilters() {
            document.getElementById('search-input').value = '';
            document.getElementById('difficulty-filter').value = '';
            document.getElementById('sort-filter').value = 'date';
            
            document.querySelectorAll('.quiz-card').forEach(card => {
                card.style.display = 'block';
            });
            
            const headerTitle = document.querySelector('.page-header h1');
            if (headerTitle) {
                headerTitle.textContent = '📋 Mes Quiz';
            }
        }
        
        // Auto-search as user types
        const searchInput = document.getElementById('search-input');
        if (searchInput) {
            searchInput.addEventListener('input', function() {
                applyFilters();
            });
        }
    </script>
</body>
</html>

