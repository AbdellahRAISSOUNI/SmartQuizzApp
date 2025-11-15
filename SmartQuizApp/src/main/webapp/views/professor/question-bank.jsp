<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Banque de Questions - Smart Quiz</title>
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
            display: flex;
            justify-content: space-between;
            align-items: center;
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
            cursor: pointer;
        }

        .btn-create:hover {
            background: #27AE60;
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(46, 204, 113, 0.4);
        }

        .questions-grid {
            display: grid;
            grid-template-columns: repeat(auto-fill, minmax(400px, 1fr));
            gap: 25px;
            margin-bottom: 30px;
        }

        .question-card {
            background: white;
            padding: 25px;
            border-radius: 12px;
            box-shadow: 0 4px 15px rgba(0,0,0,0.08);
            border: 1px solid #EEF2F4;
            transition: all 0.3s;
        }

        .question-card:hover {
            transform: translateY(-5px);
            box-shadow: 0 8px 25px rgba(0,0,0,0.12);
        }

        .question-header {
            display: flex;
            justify-content: space-between;
            align-items: start;
            margin-bottom: 15px;
        }

        .question-text {
            font-size: 16px;
            font-weight: 600;
            color: #2C3E50;
            margin-bottom: 15px;
            line-height: 1.5;
        }

        .question-meta {
            display: flex;
            gap: 15px;
            margin-bottom: 15px;
            font-size: 14px;
            color: #7F8C8D;
        }

        .options-list {
            margin: 15px 0;
        }

        .option-item {
            padding: 8px 12px;
            margin-bottom: 8px;
            border-radius: 6px;
            background: #F8F9FA;
            display: flex;
            align-items: center;
            gap: 10px;
        }

        .option-item.correct {
            background: #D4F6D4;
            border-left: 3px solid #27AE60;
        }

        .option-item.incorrect {
            background: #FADBD8;
            border-left: 3px solid #E74C3C;
        }

        .option-check {
            color: #27AE60;
            font-size: 14px;
        }

        .question-actions {
            display: flex;
            gap: 10px;
            margin-top: 15px;
            padding-top: 15px;
            border-top: 1px solid #EEF2F4;
        }

        .btn-action {
            padding: 8px 16px;
            border: none;
            border-radius: 6px;
            cursor: pointer;
            font-weight: 600;
            transition: all 0.3s;
            text-decoration: none;
            display: inline-flex;
            align-items: center;
            gap: 5px;
        }

        .btn-delete {
            background: #E74C3C;
            color: white;
        }

        .btn-delete:hover {
            background: #C0392B;
        }

        .empty-state {
            background: white;
            padding: 80px 40px;
            border-radius: 15px;
            box-shadow: 0 10px 30px rgba(0,0,0,0.06);
            text-align: center;
        }

        .empty-state i {
            font-size: 80px;
            color: #BDC3C7;
            margin-bottom: 20px;
        }

        .alert {
            padding: 15px 20px;
            border-radius: 10px;
            margin-bottom: 20px;
            border-left: 4px solid;
        }

        .alert-success {
            background: #D4F6D4;
            color: #2ECC71;
            border-color: #2ECC71;
        }

        .alert-error {
            background: #FADBD8;
            color: #E74C3C;
            border-color: #E74C3C;
        }

        .modal {
            display: none;
            position: fixed;
            z-index: 1000;
            left: 0;
            top: 0;
            width: 100%;
            height: 100%;
            background-color: rgba(0,0,0,0.5);
        }

        .modal-content {
            background-color: white;
            margin: 5% auto;
            padding: 30px;
            border-radius: 12px;
            width: 90%;
            max-width: 600px;
            max-height: 80vh;
            overflow-y: auto;
        }

        .close {
            color: #aaa;
            float: right;
            font-size: 28px;
            font-weight: bold;
            cursor: pointer;
        }

        .close:hover {
            color: #000;
        }

        .form-group {
            margin-bottom: 20px;
        }

        .form-group label {
            display: block;
            margin-bottom: 5px;
            color: #2C3E50;
            font-weight: 600;
        }

        .form-group input,
        .form-group select,
        .form-group textarea {
            width: 100%;
            padding: 10px;
            border: 2px solid #ECF0F1;
            border-radius: 8px;
            font-size: 14px;
        }

        .form-group textarea {
            min-height: 100px;
            resize: vertical;
        }

        .btn-submit {
            background: #3498DB;
            color: white;
            padding: 12px 30px;
            border: none;
            border-radius: 8px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
        }

        .btn-submit:hover {
            background: #2980B9;
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📚 Smart Quiz - Banque de Questions</h1>
            <a href="${pageContext.request.contextPath}/professor/dashboard" class="btn-nav">
                <i class="fas fa-arrow-left"></i> Dashboard
            </a>
        </div>
    </nav>

    <div class="container">
        <c:if test="${not empty sessionScope.successMessage}">
            <div class="alert alert-success">
                <i class="fas fa-check-circle"></i>
                <strong>Succès :</strong> ${sessionScope.successMessage}
            </div>
            <c:remove var="successMessage" scope="session"/>
        </c:if>

        <c:if test="${not empty sessionScope.errorMessage}">
            <div class="alert alert-error">
                <i class="fas fa-exclamation-circle"></i>
                <strong>Erreur :</strong> ${sessionScope.errorMessage}
            </div>
            <c:remove var="errorMessage" scope="session"/>
        </c:if>

        <div class="page-header">
            <div>
                <h1>📋 Banque de Questions</h1>
                <p style="color: #7F8C8D; margin-top: 5px;">Gérez vos questions réutilisables</p>
            </div>
            <button class="btn-create" onclick="showAddQuestionModal()">
                <i class="fas fa-plus"></i> Ajouter une Question
            </button>
        </div>

        <c:if test="${not empty questions}">
            <div class="questions-grid">
                <c:forEach var="question" items="${questions}">
                    <div class="question-card">
                        <div class="question-header">
                            <div class="question-meta">
                                <span><i class="fas fa-tag"></i> ${question.questionType.name}</span>
                                <span><i class="fas fa-star"></i> ${question.points} point(s)</span>
                            </div>
                        </div>
                        <div class="question-text">${question.text}</div>
                        <div class="options-list">
                            <c:forEach var="option" items="${question.options}">
                                <div class="option-item ${option.isCorrect ? 'correct' : 'incorrect'}">
                                    <c:if test="${option.isCorrect}">
                                        <i class="fas fa-check-circle option-check"></i>
                                    </c:if>
                                    <span>${option.text}</span>
                                </div>
                            </c:forEach>
                        </div>
                        <div class="question-actions">
                            <form method="post" action="${pageContext.request.contextPath}/professor/delete-question-from-bank" 
                                  style="display: inline;" 
                                  onsubmit="return confirm('Êtes-vous sûr de vouloir supprimer cette question de la banque ?');">
                                <input type="hidden" name="questionId" value="${question.id}">
                                <button type="submit" class="btn-action btn-delete">
                                    <i class="fas fa-trash"></i> Supprimer
                                </button>
                            </form>
                        </div>
                    </div>
                </c:forEach>
            </div>
        </c:if>

        <c:if test="${empty questions}">
            <div class="empty-state">
                <i class="fas fa-inbox"></i>
                <h2>Aucune question dans la banque</h2>
                <p>Commencez par ajouter des questions réutilisables à votre banque.</p>
                <button class="btn-create" onclick="showAddQuestionModal()" style="margin-top: 20px;">
                    <i class="fas fa-plus"></i> Ajouter ma Première Question
                </button>
            </div>
        </c:if>
    </div>

    <!-- Modal pour ajouter une question -->
    <div id="addQuestionModal" class="modal">
        <div class="modal-content">
            <span class="close" onclick="closeAddQuestionModal()">&times;</span>
            <h2>Ajouter une Question à la Banque</h2>
            <form method="post" action="${pageContext.request.contextPath}/professor/add-question-to-bank" id="addQuestionForm">
                <input type="hidden" name="action" value="manual">
                
                <div class="form-group">
                    <label>Texte de la question *</label>
                    <textarea name="questionText" required placeholder="Tapez votre question ici..."></textarea>
                </div>

                <div class="form-group">
                    <label>Type de question</label>
                    <select name="questionType">
                        <option value="QCU">QCU (Question à Choix Unique)</option>
                        <option value="QCM">QCM (Question à Choix Multiples)</option>
                    </select>
                </div>

                <div class="form-group">
                    <label>Points</label>
                    <input type="number" name="points" value="1" min="1" required>
                </div>

                <div class="form-group">
                    <label>Options de réponse *</label>
                    <div id="options-container">
                        <!-- Options will be added dynamically -->
                    </div>
                    <button type="button" onclick="addOption()" style="margin-top: 10px; padding: 8px 16px; background: #3498DB; color: white; border: none; border-radius: 6px; cursor: pointer;">
                        <i class="fas fa-plus"></i> Ajouter une Option
                    </button>
                </div>

                <button type="submit" class="btn-submit" disabled style="opacity: 0.5; cursor: not-allowed;">Ajouter à la Banque</button>
            </form>
        </div>
    </div>

    <script>
        let optionIndex = 0;

        function showAddQuestionModal() {
            document.getElementById('addQuestionModal').style.display = 'block';
            optionIndex = 0;
            document.getElementById('options-container').innerHTML = '';
            addOption(); // Add first option
            addOption(); // Add second option
            updateSubmitButton();
        }

        function closeAddQuestionModal() {
            document.getElementById('addQuestionModal').style.display = 'none';
            // Reset form
            document.getElementById('addQuestionForm').reset();
            optionIndex = 0;
            document.getElementById('options-container').innerHTML = '';
        }

        function addOption() {
            const container = document.getElementById('options-container');
            const optionDiv = document.createElement('div');
            optionDiv.className = 'option-row';
            optionDiv.style.marginBottom = '10px';
            optionDiv.style.display = 'flex';
            optionDiv.style.gap = '10px';
            optionDiv.style.alignItems = 'center';
            
            // Capturer l'index actuel dans une variable locale
            const currentIndex = optionIndex;
            optionDiv.setAttribute('data-option-index', currentIndex);
            
            // Utiliser la concaténation de chaînes au lieu de template literals pour éviter les problèmes
            optionDiv.innerHTML = 
                '<input type="checkbox" name="option_' + currentIndex + '_correct" value="true" ' +
                       'style="width: auto;" onchange="updateSubmitButton()" class="option-correct-checkbox">' +
                '<span style="min-width: 70px;">Correcte</span>' +
                '<input type="text" name="option_' + currentIndex + '_text" ' +
                       'placeholder="Tapez l\'option de réponse..." ' +
                       'required style="flex: 1;" ' +
                       'oninput="updateSubmitButton()" ' +
                       'class="option-text-input">' +
                '<button type="button" onclick="removeOption(this)" ' +
                        'style="padding: 5px 10px; background: #E74C3C; color: white; border: none; border-radius: 4px; cursor: pointer;">' +
                    '<i class="fas fa-times"></i>' +
                '</button>';
            
            container.appendChild(optionDiv);
            optionIndex++;
            updateSubmitButton();
            
            // Debug: Vérifier les noms des champs créés
            const textInput = optionDiv.querySelector('input[name="option_' + currentIndex + '_text"]');
            const correctInput = optionDiv.querySelector('input[name="option_' + currentIndex + '_correct"]');
            console.log('Option ajoutée - Index: ' + currentIndex + ', Text name: ' + (textInput ? textInput.name : 'NOT FOUND') + ', Correct name: ' + (correctInput ? correctInput.name : 'NOT FOUND'));
        }

        function removeOption(button) {
            const container = document.getElementById('options-container');
            if (container.children.length > 2) {
                button.parentElement.remove();
                updateSubmitButton();
            } else {
                alert('Une question doit avoir au moins 2 options');
            }
        }

        function updateSubmitButton() {
            const submitButton = document.querySelector('#addQuestionForm .btn-submit');
            const questionText = document.querySelector('textarea[name="questionText"]').value.trim();
            const optionInputs = document.querySelectorAll('.option-text-input');
            const correctCheckboxes = document.querySelectorAll('.option-correct-checkbox:checked');
            
            // Compter les options non vides
            let validOptions = 0;
            optionInputs.forEach(input => {
                if (input.value.trim() !== '') {
                    validOptions++;
                }
            });
            
            // Vérifier les conditions
            const hasQuestionText = questionText !== '';
            const hasEnoughOptions = validOptions >= 2;
            const hasCorrectOption = correctCheckboxes.length > 0;
            
            const isValid = hasQuestionText && hasEnoughOptions && hasCorrectOption;
            
            // Mettre à jour le bouton
            if (isValid) {
                submitButton.disabled = false;
                submitButton.style.opacity = '1';
                submitButton.style.cursor = 'pointer';
                submitButton.title = '';
            } else {
                submitButton.disabled = true;
                submitButton.style.opacity = '0.5';
                submitButton.style.cursor = 'not-allowed';
                
                // Afficher le message d'erreur
                let errorMsg = 'Veuillez compléter: ';
                const errors = [];
                if (!hasQuestionText) errors.push('le texte de la question');
                if (!hasEnoughOptions) errors.push('au moins 2 options non vides');
                if (!hasCorrectOption) errors.push('au moins une option correcte');
                errorMsg += errors.join(', ');
                submitButton.title = errorMsg;
            }
        }

        // Close modal when clicking outside
        window.onclick = function(event) {
            const modal = document.getElementById('addQuestionModal');
            if (event.target == modal) {
                closeAddQuestionModal();
            }
        }

        // Form validation - comprehensive client-side validation
        document.getElementById('addQuestionForm').addEventListener('submit', function(e) {
            const questionText = document.querySelector('textarea[name="questionText"]').value.trim();
            const optionInputs = document.querySelectorAll('.option-text-input');
            const correctCheckboxes = document.querySelectorAll('.option-correct-checkbox:checked');
            
            // Debug: Afficher les données du formulaire
            console.log('=== Debug: Soumission du formulaire ===');
            console.log('Question texte:', questionText);
            console.log('Nombre d\'options:', optionInputs.length);
            
            // Valider le texte de la question
            if (!questionText) {
                e.preventDefault();
                alert('Veuillez saisir le texte de la question');
                return false;
            }
            
            // Compter les options non vides et afficher leurs valeurs
            let validOptions = [];
            optionInputs.forEach((input, index) => {
                const text = input.value.trim();
                console.log('Option ' + index + ' - name: ' + input.name + ', value: "' + text + '"');
                if (text !== '') {
                    validOptions.push(input);
                }
            });
            
            console.log('Options valides (non vides):', validOptions.length);
            correctCheckboxes.forEach((checkbox, index) => {
                console.log('Checkbox correcte ' + index + ' - name: ' + checkbox.name + ', checked: ' + checkbox.checked);
            });
            
            // Valider le nombre d'options
            if (validOptions.length < 2) {
                e.preventDefault();
                alert('Une question doit avoir au moins 2 options non vides. Options trouvées: ' + validOptions.length);
                return false;
            }
            
            // Valider qu'au moins une option est correcte
            if (correctCheckboxes.length === 0) {
                e.preventDefault();
                alert('Au moins une option doit être marquée comme correcte');
                return false;
            }
            
            // Vérifier que les options correctes ont du texte
            let hasValidCorrectOption = false;
            correctCheckboxes.forEach(checkbox => {
                const row = checkbox.closest('.option-row');
                const textInput = row.querySelector('.option-text-input');
                if (textInput && textInput.value.trim() !== '') {
                    hasValidCorrectOption = true;
                }
            });
            
            if (!hasValidCorrectOption) {
                e.preventDefault();
                alert('Les options marquées comme correctes doivent avoir du texte');
                return false;
            }
            
            console.log('Validation réussie, soumission du formulaire...');
            // Si tout est valide, permettre la soumission
            return true;
        });

        // Ajouter les listeners pour la validation en temps réel
        document.addEventListener('DOMContentLoaded', function() {
            // Écouter les changements dans le texte de la question
            const questionTextarea = document.querySelector('textarea[name="questionText"]');
            if (questionTextarea) {
                questionTextarea.addEventListener('input', updateSubmitButton);
            }
        });
    </script>
</body>
</html>


