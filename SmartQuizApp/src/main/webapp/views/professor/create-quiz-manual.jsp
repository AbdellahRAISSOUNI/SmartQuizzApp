<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Créer un Quiz Manuel - Smart Quiz</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #F8F9FA; min-height: 100vh; }
        
        .navbar { 
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%); 
            color: white; padding: 20px 0; 
            box-shadow: 0 6px 24px rgba(0,0,0,0.12); 
        }
        .navbar-content { 
            max-width: 1200px; margin: 0 auto; padding: 0 20px; 
            display: flex; justify-content: space-between; align-items: center; 
        }
        .navbar h1 { font-size: 28px; }
        .btn-back { 
            background: #E67E22; color: white; border: none; padding: 10px 20px; 
            border-radius: 5px; cursor: pointer; font-weight: 600; text-decoration: none; 
            display: inline-block; transition: all 0.3s; 
        }
        .btn-back:hover { background: #d35400; transform: translateY(-2px); }
        
        .container { max-width: 1000px; margin: 40px auto; padding: 0 20px; }
        .card { 
            background: white; padding: 40px; border-radius: 15px; 
            box-shadow: 0 10px 30px rgba(0,0,0,0.06); margin-bottom: 30px; 
            border: 1px solid #EEF2F4; 
        }
        .card h2 { color: #2C3E50; font-size: 32px; margin-bottom: 30px; }
        
        .form-group { margin-bottom: 25px; }
        .form-label { 
            display: block; color: #333; font-weight: 600; 
            margin-bottom: 10px; font-size: 16px; 
        }
        .form-input, .form-select { 
            width: 100%; padding: 15px; border: 2px solid #ECF0F1; 
            border-radius: 10px; font-size: 16px; transition: all 0.3s; 
        }
        .form-input:focus, .form-select:focus { 
            outline: none; border-color: #3498DB; 
            box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1); 
        }
        .two-columns { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px; }
        
        .questions-section { margin-top: 40px; }
        .questions-section h3 { 
            color: #2C3E50; margin-bottom: 20px; font-size: 24px; 
            display: flex; align-items: center; gap: 10px; 
        }
        
        .question-card { 
            background: #F8F9FA; padding: 30px; border-radius: 15px; 
            margin-bottom: 25px; border: 2px solid #ECF0F1; 
            transition: all 0.3s; 
        }
        .question-card:hover { border-color: #3498DB; }
        
        .question-header { 
            display: flex; justify-content: space-between; align-items: center; 
            margin-bottom: 20px; 
        }
        .question-header h4 { 
            color: #2C3E50; font-size: 18px; 
            display: flex; align-items: center; gap: 8px; 
        }
        .question-number { 
            background: #3498DB; color: white; 
            width: 30px; height: 30px; border-radius: 50%; 
            display: flex; align-items: center; justify-content: center; 
            font-weight: 600; font-size: 14px; 
        }
        
        .question-input { 
            width: 100%; padding: 15px; border: 2px solid #ECF0F1; 
            border-radius: 10px; font-size: 16px; margin-bottom: 20px; 
            transition: all 0.3s; 
        }
        .question-input:focus { 
            outline: none; border-color: #3498DB; 
            box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1); 
        }
        
        .options-container { margin-bottom: 20px; }
        .options-label { 
            color: #555; font-weight: 600; margin-bottom: 15px; 
            display: block; font-size: 16px; 
        }
        
        .option-item { 
            display: flex; gap: 15px; margin-bottom: 15px; 
            align-items: center; padding: 15px; 
            background: white; border-radius: 10px; 
            border: 2px solid #ECF0F1; transition: all 0.3s; 
        }
        .option-item:hover { border-color: #3498DB; }
        
        .option-checkbox { 
            width: 20px; height: 20px; cursor: pointer; 
            accent-color: #27AE60; 
        }
        .option-input { 
            flex: 1; padding: 12px; border: 1px solid #DDD; 
            border-radius: 8px; font-size: 15px; 
        }
        .option-input:focus { 
            outline: none; border-color: #3498DB; 
        }
        
        .btn-remove-option { 
            background: #E74C3C; color: white; border: none; 
            padding: 8px 12px; border-radius: 6px; cursor: pointer; 
            font-size: 14px; transition: all 0.3s; 
        }
        .btn-remove-option:hover { background: #c0392b; transform: scale(1.05); }
        
        .btn-add-option { 
            background: #3498DB; color: white; border: none; 
            padding: 10px 20px; border-radius: 8px; cursor: pointer; 
            font-weight: 600; font-size: 14px; 
            display: flex; align-items: center; gap: 8px; 
            transition: all 0.3s; 
        }
        .btn-add-option:hover { background: #2980B9; transform: translateY(-2px); }
        
        .btn-remove-question { 
            background: #E74C3C; color: white; border: none; 
            padding: 8px 15px; border-radius: 6px; cursor: pointer; 
            font-weight: 600; font-size: 14px; 
            display: flex; align-items: center; gap: 5px; 
            transition: all 0.3s; 
        }
        .btn-remove-question:hover { background: #c0392b; transform: scale(1.05); }
        
        .btn-add-question { 
            background: #27AE60; color: white; border: none; 
            padding: 15px 30px; border-radius: 10px; cursor: pointer; 
            font-weight: 600; font-size: 16px; width: 100%; 
            margin: 20px 0; display: flex; align-items: center; 
            justify-content: center; gap: 10px; 
            transition: all 0.3s; 
        }
        .btn-add-question:hover { 
            background: #229954; transform: translateY(-2px); 
            box-shadow: 0 6px 20px rgba(39, 174, 96, 0.4); 
        }
        
        .btn-submit { 
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%); 
            color: white; border: none; padding: 18px; border-radius: 10px; 
            font-size: 18px; font-weight: 600; cursor: pointer; width: 100%; 
            display: flex; align-items: center; justify-content: center; gap: 10px; 
            margin-top: 30px; transition: all 0.3s; 
        }
        .btn-submit:hover { 
            transform: translateY(-2px); 
            box-shadow: 0 6px 20px rgba(52, 152, 219, 0.4); 
        }
        
        .alert-error { 
            background: #ffebee; color: #c62828; padding: 15px; 
            border-radius: 10px; margin-bottom: 20px; 
            border-left: 4px solid #c62828; 
            display: flex; align-items: center; gap: 10px; 
        }
        
        .correct-label { 
            font-size: 14px; color: #27AE60; font-weight: 600; 
        }
        
        .empty-state { 
            text-align: center; padding: 40px; color: #666; 
            font-style: italic; 
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1><i class="fas fa-graduation-cap"></i> Smart Quiz</h1>
            <a href="${pageContext.request.contextPath}/professor/dashboard" class="btn-back">
                <i class="fas fa-arrow-left"></i> Retour au Dashboard
            </a>
        </div>
    </nav>

    <div class="container">
        <div class="card">
            <h2><i class="fas fa-edit" style="color: #27AE60;"></i> Créer un Quiz Manuel</h2>

            <c:if test="${not empty error}">
                <div class="alert-error">
                    <i class="fas fa-exclamation-circle"></i> 
                    ${error}
                </div>
            </c:if>

            <form id="quiz-form" method="post" action="${pageContext.request.contextPath}/professor/create-quiz/manual">
                <!-- Informations du Quiz -->
                <div class="form-group">
                    <label class="form-label" for="title">
                        <i class="fas fa-heading"></i> Titre du Quiz *
                    </label>
                    <input type="text" id="title" name="title" class="form-input" 
                           placeholder="Ex: Quiz sur les Bases de Données" required>
                </div>
                
                <div class="form-group">
                    <label class="form-label" for="description">
                        <i class="fas fa-align-left"></i> Description
                    </label>
                    <input type="text" id="description" name="description" class="form-input" 
                           placeholder="Brève description du quiz (optionnel)">
                </div>
                
                <div class="two-columns">
                    <div class="form-group">
                        <label class="form-label" for="difficulty">
                            <i class="fas fa-chart-line"></i> Difficulté *
                        </label>
                        <select id="difficulty" name="difficulty" class="form-select" required>
                            <option value="EASY">🟢 Facile</option>
                            <option value="MEDIUM" selected>🟡 Moyen</option>
                            <option value="HARD">🔴 Difficile</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="timeLimit">
                            <i class="fas fa-clock"></i> Durée (minutes)
                        </label>
                        <input type="number" id="timeLimit" name="timeLimit" class="form-input" 
                               value="60" min="1" max="300" placeholder="Ex: 60">
                    </div>
                </div>

                <!-- Section Questions -->
                <div class="questions-section">
                    <h3><i class="fas fa-question-circle"></i> Questions du Quiz</h3>
                    <p style="color: #666; margin-bottom: 20px;">
                        Ajoutez de nouvelles questions manuellement ou importez-les depuis votre banque de questions ci-dessous.
                    </p>
                    
                    <div id="questions-container">
                        <div class="empty-state" id="empty-state">
                            <i class="fas fa-plus-circle" style="font-size: 48px; color: #BDC3C7; margin-bottom: 15px;"></i>
                            <p>Aucune question ajoutée. Cliquez sur "Ajouter une Question" ou sélectionnez des questions de la banque ci-dessous.</p>
                        </div>
                    </div>
                    
                    <button type="button" class="btn-add-question" onclick="addQuestion()">
                        <i class="fas fa-plus"></i> Ajouter une Question Manuelle
                    </button>
                </div>

                <!-- Section Banque de Questions -->
                <c:if test="${not empty bankQuestions}">
                    <div class="questions-section" style="margin-top: 40px; margin-bottom: 40px;">
                        <h3><i class="fas fa-database"></i> Questions de la Banque</h3>
                        <p style="color: #666; margin-bottom: 20px;">
                            Sélectionnez les questions que vous souhaitez importer depuis votre banque de questions.
                        </p>
                        <div class="bank-questions-container" style="max-height: 400px; overflow-y: auto; border: 2px solid #ECF0F1; border-radius: 10px; padding: 20px; background: #F8F9FA;">
                            <c:forEach var="bankQuestion" items="${bankQuestions}">
                                <div class="bank-question-item" style="background: white; padding: 20px; margin-bottom: 15px; border-radius: 8px; border: 1px solid #ECF0F1; transition: all 0.3s;">
                                    <div style="display: flex; align-items: flex-start; gap: 15px;">
                                        <input type="checkbox" 
                                               name="importedQuestionIds" 
                                               value="${bankQuestion.id}" 
                                               class="bank-question-checkbox" 
                                               style="margin-top: 5px; width: 20px; height: 20px; cursor: pointer;"
                                               onchange="updateImportedQuestions()">
                                        <div style="flex: 1;">
                                            <div style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 10px;">
                                                <h4 style="color: #2C3E50; font-size: 16px; margin: 0; flex: 1;">
                                                    ${bankQuestion.text}
                                                </h4>
                                                <div style="display: flex; gap: 10px; align-items: center;">
                                                    <span class="badge" style="background: #3498DB; color: white; padding: 4px 12px; border-radius: 12px; font-size: 12px; font-weight: 600;">
                                                        ${bankQuestion.questionType.name}
                                                    </span>
                                                    <span class="badge" style="background: #27AE60; color: white; padding: 4px 12px; border-radius: 12px; font-size: 12px; font-weight: 600;">
                                                        ${bankQuestion.points} point${bankQuestion.points > 1 ? 's' : ''}
                                                    </span>
                                                </div>
                                            </div>
                                            <div style="margin-top: 10px;">
                                                <strong style="color: #555; font-size: 14px;">Options:</strong>
                                                <ul style="margin: 8px 0 0 20px; color: #666; font-size: 14px;">
                                                    <c:forEach var="option" items="${bankQuestion.options}">
                                                        <li style="margin-bottom: 5px;">
                                                            ${option.text}
                                                            <c:if test="${option.isCorrect}">
                                                                <span style="color: #27AE60; font-weight: 600; margin-left: 8px;">
                                                                    <i class="fas fa-check-circle"></i> Correcte
                                                                </span>
                                                            </c:if>
                                                        </li>
                                                    </c:forEach>
                                                </ul>
                                            </div>
                                        </div>
                                    </div>
                                </div>
                            </c:forEach>
                        </div>
                        <div style="margin-top: 15px; padding: 12px; background: #E8F8F5; border-radius: 8px; border: 1px solid #27AE60;">
                            <strong style="color: #27AE60;">
                                <i class="fas fa-info-circle"></i>
                            </strong>
                            <span id="imported-count" style="color: #27AE60; margin-left: 8px;">
                                0 question(s) sélectionnée(s) pour l'import
                            </span>
                        </div>
                    </div>
                </c:if>

                <button type="submit" class="btn-submit">
                    <i class="fas fa-save"></i> Créer le Quiz
                </button>
            </form>
        </div>
    </div>

    <script>
        let questionCount = 0;
        
        // Fonction pour mettre à jour le compteur de questions importées
        function updateImportedQuestions() {
            const checkboxes = document.querySelectorAll('.bank-question-checkbox:checked');
            const count = checkboxes.length;
            const countElement = document.getElementById('imported-count');
            if (countElement) {
                countElement.textContent = count + ' question(s) sélectionnée(s) pour l\'import';
            }
        }
        
        // Initialiser le compteur au chargement
        document.addEventListener('DOMContentLoaded', function() {
            updateImportedQuestions();
        });
        
        function addQuestion() {
            // Masquer l'état vide
            document.getElementById('empty-state').style.display = 'none';
            
            const questionIndex = questionCount++;
            const container = document.getElementById('questions-container');
            
            const questionHtml = `
                <div class="question-card" id="question-` + questionIndex + `">
                    <div class="question-header">
                        <h4>
                            <span class="question-number">` + (questionIndex + 1) + `</span>
                            Question ` + (questionIndex + 1) + `
                        </h4>
                        <button type="button" class="btn-remove-question" onclick="removeQuestion(` + questionIndex + `)">
                            <i class="fas fa-trash"></i> Supprimer
                        </button>
                    </div>
                    
                    <input type="text" 
                           name="questions[` + questionIndex + `][text]" 
                           class="question-input" 
                           placeholder="Tapez votre question ici..." 
                           required>
                    
                    <div class="options-container">
                        <label class="options-label">
                            <i class="fas fa-list"></i> Options de réponse
                        </label>
                        <div id="options-` + questionIndex + `">
                            <!-- Les options seront ajoutées ici -->
                        </div>
                        <button type="button" class="btn-add-option" onclick="addOption(` + questionIndex + `)">
                            <i class="fas fa-plus"></i> Ajouter une Option
                        </button>
                    </div>
                </div>
            `;
            
            container.insertAdjacentHTML('beforeend', questionHtml);
            
            // Ajouter 2 options par défaut
            addOption(questionIndex);
            addOption(questionIndex);
            
            updateQuestionNumbers();
        }
        
        function addOption(questionIndex) {
            const container = document.getElementById('options-' + questionIndex);
            const optionIndex = container.children.length;
            
            const optionHtml = `
                <div class="option-item">
                    <input type="checkbox" 
                           name="questions[` + questionIndex + `][options][` + optionIndex + `][correct]" 
                           value="true" 
                           class="option-checkbox">
                    <span class="correct-label">Correcte</span>
                    <input type="text" 
                           name="questions[` + questionIndex + `][options][` + optionIndex + `][text]" 
                           class="option-input" 
                           placeholder="Tapez l'option de réponse..." 
                           required>
                    <button type="button" class="btn-remove-option" onclick="removeOption(this, ` + questionIndex + `)">
                        <i class="fas fa-times"></i>
                    </button>
                </div>
            `;
            
            container.insertAdjacentHTML('beforeend', optionHtml);
        }
        
        function removeOption(button, questionIndex) {
            const container = document.getElementById('options-' + questionIndex);
            if (container.children.length <= 2) {
                alert('Une question doit avoir au moins 2 options.');
                return;
            }
            
            if (confirm('Supprimer cette option ?')) {
                button.parentElement.remove();
                renumberOptions(questionIndex);
            }
        }
        
        function removeQuestion(questionIndex) {
            if (confirm('Supprimer cette question et toutes ses options ?')) {
                document.getElementById('question-' + questionIndex).remove();
                
                // Vérifier s'il reste des questions
                const remainingQuestions = document.querySelectorAll('.question-card');
                if (remainingQuestions.length === 0) {
                    document.getElementById('empty-state').style.display = 'block';
                }
                
                updateQuestionNumbers();
            }
        }
        
        function renumberOptions(questionIndex) {
            const container = document.getElementById('options-' + questionIndex);
            const options = container.children;
            
            for (let i = 0; i < options.length; i++) {
                const checkbox = options[i].querySelector('input[type="checkbox"]');
                const textInput = options[i].querySelector('input[type="text"]');
                
                checkbox.name = 'questions[' + questionIndex + '][options][' + i + '][correct]';
                textInput.name = 'questions[' + questionIndex + '][options][' + i + '][text]';
            }
        }
        
        function updateQuestionNumbers() {
            const questions = document.querySelectorAll('.question-card');
            questions.forEach((question, index) => {
                const numberSpan = question.querySelector('.question-number');
                const headerText = question.querySelector('.question-header h4');
                
                numberSpan.textContent = index + 1;
                headerText.innerHTML = '<span class="question-number">' + (index + 1) + '</span>Question ' + (index + 1);
                
                // Mettre à jour les noms des inputs
                const questionInput = question.querySelector('.question-input');
                questionInput.name = 'questions[' + index + '][text]';
                
                // Mettre à jour les options
                const optionsContainer = question.querySelector('.options-container > div');
                optionsContainer.id = 'options-' + index;
                
                const addOptionBtn = question.querySelector('.btn-add-option');
                addOptionBtn.setAttribute('onclick', 'addOption(' + index + ')');
                
                const removeQuestionBtn = question.querySelector('.btn-remove-question');
                removeQuestionBtn.setAttribute('onclick', 'removeQuestion(' + index + ')');
                
                // Renumber options
                renumberOptions(index);
                
                // Update remove option buttons
                const removeOptionBtns = question.querySelectorAll('.btn-remove-option');
                removeOptionBtns.forEach(btn => {
                    btn.setAttribute('onclick', 'removeOption(this, ' + index + ')');
                });
            });
        }
        
        // Validation du formulaire
        document.getElementById('quiz-form').addEventListener('submit', function(e) {
            const questions = document.querySelectorAll('.question-card');
            
            if (questions.length === 0) {
                e.preventDefault();
                alert('Vous devez ajouter au moins une question au quiz.');
                return false;
            }
            
            // Vérifier chaque question
            let hasError = false;
            questions.forEach((question, qIndex) => {
                const questionText = question.querySelector('.question-input').value.trim();
                if (!questionText) {
                    hasError = true;
                    alert(`La question ${qIndex + 1} ne peut pas être vide.`);
                    return;
                }
                
                const options = question.querySelectorAll('.option-item');
                if (options.length < 2) {
                    hasError = true;
                    alert(`La question ${qIndex + 1} doit avoir au moins 2 options.`);
                    return;
                }
                
                // Vérifier qu'il y a au moins une réponse correcte
                const correctOptions = question.querySelectorAll('input[type="checkbox"]:checked');
                if (correctOptions.length === 0) {
                    hasError = true;
                    alert(`La question ${qIndex + 1} doit avoir au moins une réponse correcte.`);
                    return;
                }
                
                // Vérifier que toutes les options ont du texte
                const optionInputs = question.querySelectorAll('.option-input');
                optionInputs.forEach((input, oIndex) => {
                    if (!input.value.trim()) {
                        hasError = true;
                        alert(`L'option ${oIndex + 1} de la question ${qIndex + 1} ne peut pas être vide.`);
                        return;
                    }
                });
            });
            
            if (hasError) {
                e.preventDefault();
                return false;
            }
        });
        
        // Ajouter une question par défaut au chargement
        document.addEventListener('DOMContentLoaded', function() {
            // Ne pas ajouter de question par défaut, laisser l'utilisateur décider
        });
    </script>
</body>
</html>
