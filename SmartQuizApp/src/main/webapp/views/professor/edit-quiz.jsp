<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<%@ page errorPage="/views/error/500.jsp" %>
<!DOCTYPE html>

<c:if test="${empty quiz}">
    <c:redirect url="/professor/dashboard">
        <c:param name="error" value="Quiz introuvable ou non accessible" />
    </c:redirect>
</c:if>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Modifier Quiz - Smart Quiz</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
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
        .navbar h1 { font-size: 28px; }
        
        .btn-back { 
            background: #E67E22; 
            color: white; 
            padding: 10px 20px; 
            border-radius: 8px; 
            text-decoration: none; 
            font-weight: 600;
            transition: all 0.3s;
        }
        .btn-back:hover { background: #d35400; transform: translateY(-2px); }
        
        .container { 
            max-width: 900px; 
            margin: 40px auto; 
            padding: 0 20px; 
        }
        
        .card { 
            background: white; 
            padding: 40px; 
            border-radius: 15px; 
            box-shadow: 0 2px 10px rgba(0,0,0,0.05); 
            margin-bottom: 20px; 
        }
        .card h2 { 
            color: #2C3E50; 
            font-size: 32px; 
            margin-bottom: 10px;
            display: flex;
            align-items: center;
            gap: 15px;
        }
        .card p { 
            color: #7F8C8D; 
            margin-bottom: 30px; 
        }
        
        .form-group { margin-bottom: 25px; }
        .form-label { 
            display: block; 
            color: #333; 
            font-weight: 600; 
            margin-bottom: 10px; 
            font-size: 16px; 
        }
        .form-input, .form-select, .form-textarea { 
            width: 100%; 
            padding: 15px; 
            border: 2px solid #ECF0F1; 
            border-radius: 10px; 
            font-size: 16px; 
            font-family: inherit;
            transition: all 0.3s;
        }
        .form-input:focus, .form-select:focus, .form-textarea:focus { 
            outline: none; 
            border-color: #3498DB; 
            box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
        }
        .form-textarea { min-height: 100px; resize: vertical; }
        
        .two-columns { 
            display: grid; 
            grid-template-columns: repeat(2, 1fr); 
            gap: 20px; 
        }
        
        .section-title {
            color: #2C3E50;
            font-size: 24px;
            margin: 40px 0 20px;
            padding-bottom: 15px;
            border-bottom: 3px solid #3498DB;
            display: flex;
            align-items: center;
            gap: 10px;
        }
        
        .questions-list { margin-top: 20px; }
        
        .question-card { 
            background: #F8F9FA; 
            padding: 25px; 
            border-radius: 12px; 
            margin: 20px 0; 
            border: 2px solid #ECF0F1;
            transition: all 0.3s;
        }
        .question-card:hover {
            border-color: #3498DB;
            box-shadow: 0 4px 12px rgba(52, 152, 219, 0.15);
        }
        
        .question-header { 
            display: flex; 
            justify-content: space-between; 
            align-items: center; 
            margin-bottom: 15px; 
        }
        .question-number { 
            color: #2C3E50; 
            font-weight: 700;
            font-size: 18px;
        }
        
        .btn-remove-question { 
            background: #E74C3C; 
            color: white; 
            border: none; 
            padding: 8px 16px; 
            border-radius: 8px; 
            cursor: pointer; 
            font-weight: 600;
            transition: all 0.3s;
        }
        .btn-remove-question:hover { 
            background: #c0392b; 
            transform: translateY(-2px);
        }
        
        .question-input {
            width: 100%;
            padding: 12px;
            border: 2px solid #ECF0F1;
            border-radius: 8px;
            font-size: 16px;
            margin-bottom: 15px;
            font-family: inherit;
        }
        .question-input:focus {
            outline: none;
            border-color: #3498DB;
        }
        
        .options-container { margin: 15px 0; }
        
        .option-item { 
            display: flex; 
            gap: 12px; 
            margin: 12px 0; 
            align-items: center;
            background: white;
            padding: 10px;
            border-radius: 8px;
        }
        .option-input { 
            flex: 1; 
            padding: 12px; 
            border: 2px solid #ECF0F1; 
            border-radius: 8px;
            font-size: 15px;
        }
        .option-input:focus {
            outline: none;
            border-color: #2ECC71;
        }
        
        .checkbox-correct { 
            width: 22px; 
            height: 22px; 
            cursor: pointer;
            accent-color: #2ECC71;
        }
        .correct-label {
            font-size: 14px;
            color: #2ECC71;
            font-weight: 600;
            min-width: 80px;
        }
        
        .btn-remove-option { 
            background: #E74C3C; 
            color: white; 
            border: none; 
            padding: 8px 12px; 
            border-radius: 6px; 
            cursor: pointer;
            transition: all 0.3s;
        }
        .btn-remove-option:hover { 
            background: #c0392b; 
        }
        
        .btn-add-option { 
            background: #3498DB; 
            color: white; 
            border: none; 
            padding: 10px 18px; 
            border-radius: 8px; 
            cursor: pointer; 
            font-weight: 600; 
            margin: 10px 0;
            transition: all 0.3s;
        }
        .btn-add-option:hover { 
            background: #2980B9; 
            transform: translateY(-2px);
        }
        
        .btn-add-question { 
            background: #2ECC71; 
            color: white; 
            border: none; 
            padding: 16px 30px; 
            border-radius: 10px; 
            cursor: pointer; 
            font-weight: 600; 
            font-size: 17px; 
            width: 100%; 
            margin: 25px 0;
            transition: all 0.3s;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
        }
        .btn-add-question:hover { 
            background: #27AE60; 
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(46, 204, 113, 0.4);
        }
        
        .btn-submit { 
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%); 
            color: white; 
            border: none; 
            padding: 20px; 
            border-radius: 12px; 
            font-size: 19px; 
            font-weight: 700; 
            cursor: pointer; 
            width: 100%;
            transition: all 0.3s;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 12px;
        }
        .btn-submit:hover { 
            transform: translateY(-3px); 
            box-shadow: 0 8px 25px rgba(52, 152, 219, 0.5); 
        }
        
        .alert { 
            padding: 15px 20px; 
            border-radius: 10px; 
            margin-bottom: 20px;
            border-left: 4px solid;
        }
        .alert-error { 
            background: #ffebee; 
            color: #c62828; 
            border-left-color: #c62828;
        }
        .alert-warning {
            background: #fff3e0;
            color: #e65100;
            border-left-color: #e65100;
        }
        
        .loading {
            display: none;
            text-align: center;
            padding: 20px;
        }
        .loading.active {
            display: block;
        }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📚 Smart Quiz - Professeur</h1>
            <a href="${pageContext.request.contextPath}/professor/quiz/${quiz.id}" class="btn-back">
                <i class="fas fa-arrow-left"></i> Retour au Quiz
            </a>
        </div>
    </nav>

    <div class="container">
        <div class="card">
            <h2>
                <i class="fas fa-edit" style="color: #3498DB;"></i>
                Modifier le Quiz
            </h2>
            <p>Modifiez les informations de votre quiz et ses questions</p>

            <c:if test="${not empty error}">
                <div class="alert alert-error">
                    <i class="fas fa-exclamation-circle"></i> ${error}
                </div>
            </c:if>

            <c:if test="${not empty warning}">
                <div class="alert alert-warning">
                    <i class="fas fa-exclamation-triangle"></i> ${warning}
                </div>
            </c:if>

            <form id="edit-quiz-form" method="post" action="${pageContext.request.contextPath}/professor/edit-quiz?id=${quiz.id}">
                <input type="hidden" name="action" value="update">
                
                <!-- Informations de base -->
                <div class="form-group">
                    <label class="form-label" for="title">
                        <i class="fas fa-heading"></i> Titre du Quiz *
                    </label>
                    <input type="text" id="title" name="title" class="form-input" 
                           value="${fn:escapeXml(quiz.title)}" required>
                </div>
                
                <div class="form-group">
                    <label class="form-label" for="description">
                        <i class="fas fa-align-left"></i> Description
                    </label>
                    <textarea id="description" name="description" class="form-textarea">${fn:escapeXml(quiz.description)}</textarea>
                </div>
                
                <div class="two-columns">
                    <div class="form-group">
                        <label class="form-label" for="difficulty">
                            <i class="fas fa-signal"></i> Difficulté *
                        </label>
                        <select id="difficulty" name="difficulty" class="form-select" required>
                            <option value="EASY" ${quiz.difficultyLevel.name == 'EASY' ? 'selected' : ''}>
                                Facile
                            </option>
                            <option value="MEDIUM" ${quiz.difficultyLevel.name == 'MEDIUM' ? 'selected' : ''}>
                                Moyen
                            </option>
                            <option value="HARD" ${quiz.difficultyLevel.name == 'HARD' ? 'selected' : ''}>
                                Difficile
                            </option>
                        </select>
                    </div>
                    
                    <div class="form-group">
                        <label class="form-label" for="timeLimit">
                            <i class="fas fa-clock"></i> Durée (minutes)
                        </label>
                        <input type="number" id="timeLimit" name="timeLimit" class="form-input" 
                               value="${quiz.timeLimit}" min="1" max="300">
                    </div>
                </div>

                <!-- Questions -->
                <h3 class="section-title">
                    <i class="fas fa-question-circle"></i>
                    Questions du Quiz
                </h3>

                <div id="questions-list" class="questions-list"></div>

                <button type="button" class="btn-add-question" onclick="addNewQuestion()">
                    <i class="fas fa-plus-circle"></i> Ajouter une Question
                </button>

                <div class="loading" id="loading">
                    <i class="fas fa-spinner fa-spin" style="font-size: 24px; color: #3498DB;"></i>
                    <p>Enregistrement en cours...</p>
                </div>

                <button type="submit" class="btn-submit">
                    <i class="fas fa-save"></i> Enregistrer les Modifications
                </button>
            </form>
        </div>
    </div>

    <script>
        console.log('🚀 Edit Quiz Page Loaded');
        
        // Debug quiz object
        const quiz = {
            id: '${quiz.id}',
            title: '${fn:escapeXml(quiz.title)}',
            description: '${fn:escapeXml(quiz.description)}',
            difficulty: '${quiz.difficultyLevel.name}',
            timeLimit: '${quiz.timeLimit}'
        };
        console.log('📋 Quiz data:', quiz);
        
        let questionCounter = 0;
        let optionCounters = {};
        
        // Safely parse questions from the JSON provided by the servlet
        let existingQuestions = [];
        try {
            const jsonString = `${questionsJson}`;
            if (jsonString) {
                existingQuestions = JSON.parse(jsonString);
                console.log('📊 Parsed ' + existingQuestions.length + ' existing questions from JSON.');
            } else {
                console.log('No existing questions found in JSON.');
            }
        } catch (e) {
            console.error("❌ Failed to parse questions JSON:", e);
        }
        
        // Fonction pour ajouter une nouvelle question vide
        function addNewQuestion() {
            const qIdx = questionCounter++;
            optionCounters[qIdx] = 0;
            
            const questionHTML = `
                <div class="question-card" id="question-card-${qIdx}">
                    <div class="question-header">
                        <div class="question-number">
                            <i class="fas fa-question-circle"></i> Question ${qIdx + 1}
                        </div>
                        <button type="button" class="btn-remove-question" onclick="removeQuestion(${qIdx})">
                            <i class="fas fa-trash"></i> Supprimer
                        </button>
                    </div>
                    <input type="text" 
                           name="question_${qIdx}_text" 
                           class="question-input" 
                           placeholder="Entrez le texte de la question..." 
                           required>
                    <input type="hidden" name="question_${qIdx}_id" value="">
                    <input type="hidden" name="question_${qIdx}_type" value="QCU">
                    <input type="hidden" name="question_${qIdx}_points" value="1">
                    <div class="options-container" id="options-container-${qIdx}"></div>
                    <button type="button" class="btn-add-option" onclick="addOption(${qIdx})">
                        <i class="fas fa-plus"></i> Ajouter une Option
                    </button>
                </div>
            `;
            
            document.getElementById('questions-list').insertAdjacentHTML('beforeend', questionHTML);
            
            // Ajouter 2 options par défaut
            addOption(qIdx);
            addOption(qIdx);
            
            console.log('➕ Added new empty question:', qIdx);
        }
        
        // Fonction pour charger une question existante
        function loadExistingQuestion(questionData, index) {
            console.log('Loading question:', questionData);
            const qIdx = questionCounter++;
            optionCounters[qIdx] = 0;
            
            try {
                const questionHTML = `
                    <div class="question-card" id="question-card-${qIdx}">
                        <div class="question-header">
                            <div class="question-number">
                                <i class="fas fa-question-circle"></i> Question ${qIdx + 1}
                            </div>
                            <button type="button" class="btn-remove-question" onclick="removeQuestion(${qIdx})">
                                <i class="fas fa-trash"></i> Supprimer
                            </button>
                        </div>
                        <input type="text" 
                               name="question_${qIdx}_text" 
                               class="question-input" 
                               value="${escapeHtml(questionData.text)}" 
                               placeholder="Entrez le texte de la question..." 
                               required>
                        <input type="hidden" name="question_${qIdx}_id" value="${questionData.id}">
                        <input type="hidden" name="question_${qIdx}_type" value="${questionData.type}">
                        <input type="hidden" name="question_${qIdx}_points" value="${questionData.points}">
                        <div class="options-container" id="options-container-${qIdx}"></div>
                        <button type="button" class="btn-add-option" onclick="addOption(${qIdx})">
                            <i class="fas fa-plus"></i> Ajouter une Option
                        </button>
                    </div>
                `;
                
                const template = document.createElement('div');
                template.innerHTML = questionHTML;
                const questionCard = template.firstElementChild;
                
                document.getElementById('questions-list').appendChild(questionCard);
                
                // Ajouter les options
                if (questionData.options && Array.isArray(questionData.options)) {
                    console.log('Adding', questionData.options.length, 'options for question', qIdx);
                    questionData.options.forEach((optionData, optIdx) => {
                        try {
                            addOption(qIdx, optionData);
                        } catch (error) {
                            console.error('Error adding option', optIdx, 'for question', qIdx, ':', error);
                        }
                    });
                } else {
                    console.warn('No options array found for question', qIdx);
                }
                
                console.log('✅ Successfully loaded question', qIdx);
            } catch (error) {
                console.error('❌ Error loading question', qIdx, ':', error);
            }
        }
        
        // Fonction pour ajouter une option
        function addOption(qIdx, optionData = null) {
            if (!optionCounters[qIdx]) {
                optionCounters[qIdx] = 0;
            }
            
            const optIdx = optionCounters[qIdx]++;
            const container = document.getElementById(`options-container-${qIdx}`);
            
            if (!container) {
                console.error('❌ Options container not found for question', qIdx);
                return;
            }
            
            const optionHTML = `
                <div class="option-item" id="option-${qIdx}-${optIdx}">
                    <input type="text" 
                           name="question_${qIdx}_option_${optIdx}" 
                           class="option-input" 
                           placeholder="Texte de l'option" 
                           value="${optionData ? escapeHtml(optionData.text) : ''}"
                           required>
                    <input type="hidden" 
                           name="question_${qIdx}_option_${optIdx}_id" 
                           value="${optionData ? optionData.id : ''}">
                    <input type="checkbox" 
                           name="question_${qIdx}_option_${optIdx}_correct" 
                           value="true" 
                           class="checkbox-correct"
                           ${optionData && optionData.correct ? 'checked' : ''}>
                    <span class="correct-label">✓ Correcte</span>
                    <button type="button" class="btn-remove-option" onclick="removeOption(${qIdx}, ${optIdx})">
                        <i class="fas fa-times"></i>
                    </button>
                </div>
            `;
            
            container.insertAdjacentHTML('beforeend', optionHTML);
        }
        
        // Fonction pour supprimer une question
        function removeQuestion(qIdx) {
            if (confirm('Êtes-vous sûr de vouloir supprimer cette question ?')) {
                const questionCard = document.getElementById(`question-card-${qIdx}`);
                if (questionCard) {
                    questionCard.remove();
                    console.log('🗑️ Removed question', qIdx);
                    updateQuestionNumbers();
                }
            }
        }
        
        // Fonction pour supprimer une option
        function removeOption(qIdx, optIdx) {
            const option = document.getElementById(`option-${qIdx}-${optIdx}`);
            if (option) {
                option.remove();
                console.log('🗑️ Removed option', qIdx, optIdx);
            }
        }
        
        // Fonction pour mettre à jour les numéros de questions
        function updateQuestionNumbers() {
            const cards = document.querySelectorAll('.question-card');
            cards.forEach((card, index) => {
                const numberDiv = card.querySelector('.question-number');
                if (numberDiv) {
                    numberDiv.innerHTML = `<i class="fas fa-question-circle"></i> Question ${index + 1}`;
                }
            });
        }
        
        // Fonction helper pour échapper le HTML
        function escapeHtml(text) {
            const map = {
                '&': '&amp;',
                '<': '&lt;',
                '>': '&gt;',
                '"': '&quot;',
                "'": '&#039;'
            };
            return text ? text.replace(/[&<>"']/g, m => map[m]) : '';
        }
        
        // Gérer la soumission du formulaire
        document.getElementById('edit-quiz-form').addEventListener('submit', function(e) {
            const loading = document.getElementById('loading');
            loading.classList.add('active');
            console.log('📤 Submitting quiz update...');
        });
        
        // Initialiser la page au chargement
        document.addEventListener('DOMContentLoaded', function() {
            console.log('🎬 DOM Content Loaded');
            
            try {
                if (existingQuestions && existingQuestions.length > 0) {
                    console.log('📥 Loading', existingQuestions.length, 'existing questions...');
                    existingQuestions.forEach((q, index) => {
                        try {
                            console.log('Loading question', index + 1, ':', q);
                            loadExistingQuestion(q, index);
                        } catch (error) {
                            console.error('Error loading question', index + 1, ':', error);
                        }
                    });
                } else {
                    console.log('⚠️ No existing questions found, adding one empty question');
                    addNewQuestion();
                }
            } catch (error) {
                console.error('❌ Error during page initialization:', error);
                // Add a default empty question as fallback
                addNewQuestion();
            }
            
            console.log('✅ Page initialization complete');
        });
    </script>
</body>
</html>
