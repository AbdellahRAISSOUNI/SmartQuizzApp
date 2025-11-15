<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Créer un Quiz Manuel - Smart Quiz</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/style.css">
    <style>
        * { margin: 0; padding: 0; box-sizing: border-box; }
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #F8F9FA; }
        .navbar { background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%); color: white; padding: 20px 0; box-shadow: 0 2px 10px rgba(0,0,0,0.1); }
        .navbar-content { max-width: 1200px; margin: 0 auto; padding: 0 20px; display: flex; justify-content: space-between; align-items: center; }
        .btn-back { background: #E67E22; color: white; border: none; padding: 10px 20px; border-radius: 5px; cursor: pointer; font-weight: 600; text-decoration: none; display: inline-block; transition: all 0.3s; }
        .btn-back:hover { background: #d35400; transform: translateY(-2px); }
        .container { max-width: 1200px; margin: 40px auto; padding: 0 20px; }
        .card { background: white; padding: 40px; border-radius: 15px; box-shadow: 0 2px 10px rgba(0,0,0,0.05); margin-bottom: 30px; }
        .form-group { margin-bottom: 25px; }
        .form-label { display: block; color: #333; font-weight: 600; margin-bottom: 10px; font-size: 16px; }
        .form-input, .form-select { width: 100%; padding: 15px; border: 2px solid #ECF0F1; border-radius: 10px; font-size: 16px; transition: all 0.3s; }
        .form-input:focus, .form-select:focus { outline: none; border-color: #3498DB; }
        .two-columns { display: grid; grid-template-columns: repeat(2, 1fr); gap: 20px; }
        .question-card { background: #F8F9FA; padding: 25px; border-radius: 10px; margin-bottom: 20px; border: 2px solid #ECF0F1; }
        .question-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px; }
        .btn-remove-question { background: #E74C3C; color: white; border: none; padding: 8px 15px; border-radius: 6px; cursor: pointer; font-weight: 600; }
        .option-item { display: flex; gap: 10px; margin-bottom: 10px; align-items: center; }
        .option-item input[type="text"] { flex: 1; padding: 10px; border: 2px solid #ECF0F1; border-radius: 6px; }
        .checkbox-correct { width: 20px; height: 20px; cursor: pointer; }
        .btn-add-option, .btn-remove-option { padding: 8px 15px; border: none; border-radius: 6px; cursor: pointer; font-weight: 600; }
        .btn-add-option { background: #3498DB; color: white; }
        .btn-remove-option { background: #E74C3C; color: white; }
        .btn-add-question { background: #2ECC71; color: white; border: none; padding: 15px 30px; border-radius: 10px; cursor: pointer; font-weight: 600; font-size: 16px; width: 100%; margin-top: 20px; }
        .btn-submit { background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%); color: white; border: none; padding: 18px; border-radius: 10px; font-size: 18px; font-weight: 600; cursor: pointer; width: 100%; display: flex; align-items: center; justify-content: center; gap: 10px; }
        .alert-error { background: #ffebee; color: #c62828; padding: 15px; border-radius: 10px; margin-bottom: 20px; border-left: 4px solid #c62828; }
    </style>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📚 Smart Quiz</h1>
            <a href="${pageContext.request.contextPath}/professor/dashboard" class="btn-back">
                <i class="fas fa-arrow-left"></i> Retour
            </a>
        </div>
    </nav>

    <div class="container">
        <div class="card">
            <h2><i class="fas fa-edit" style="color: #2ECC71;"></i> Créer un Quiz Manuel</h2>

            <c:if test="${not empty error}">
                <div class="alert-error"><i class="fas fa-exclamation-circle"></i> ${error}</div>
            </c:if>

            <form id="quiz-form" method="post" action="${pageContext.request.contextPath}/professor/create-quiz/manual">
                <div class="form-group">
                    <label class="form-label" for="title"><i class="fas fa-heading"></i> Titre du Quiz *</label>
                    <input type="text" id="title" name="title" class="form-input" placeholder="Ex: Quiz sur les Bases de Données" required>
                </div>

                <div class="form-group">
                    <label class="form-label" for="description"><i class="fas fa-align-left"></i> Description</label>
                    <input type="text" id="description" name="description" class="form-input" placeholder="Brève description">
                </div>

                <div class="two-columns">
                    <div class="form-group">
                        <label class="form-label" for="difficulty"><i class="fas fa-signal"></i> Difficulté *</label>
                        <select id="difficulty" name="difficulty" class="form-select" required>
                            <option value="EASY">Facile</option>
                            <option value="MEDIUM" selected>Moyen</option>
                            <option value="HARD">Difficile</option>
                        </select>
                    </div>
                    <div class="form-group">
                        <label class="form-label" for="timeLimit"><i class="fas fa-clock"></i> Durée (minutes)</label>
                        <input type="number" id="timeLimit" name="timeLimit" class="form-input" value="60" min="1" max="300">
                    </div>
                </div>

                <div class="form-group">
                    <h3 style="color: #2C3E50; margin-bottom: 20px;"><i class="fas fa-question-circle"></i> Questions</h3>
                    <div id="questions-list"></div>
                    <button type="button" class="btn-add-question" onclick="addQuestion()"><i class="fas fa-plus"></i> Ajouter une Question</button>
                </div>

                <button type="submit" class="btn-submit"><i class="fas fa-save"></i> Créer le Quiz</button>
            </form>
        </div>
    </div>

    <script>
        let questionCounter = 0;
        let questionOptionCounters = {};

        function addQuestion() {
            const qIndex = questionCounter++;
            questionOptionCounters[qIndex] = 0;
            
            const html = `
                <div class="question-card" id="question-${qIndex}" data-q-index="${qIndex}">
                    <div class="question-header">
                        <h4><i class="fas fa-question-circle"></i> Question ${qIndex + 1}</h4>
                        <button type="button" onclick="removeQuestion(${qIndex})" class="btn-remove-question"><i class="fas fa-trash"></i> Supprimer</button>
                    </div>
                    <input type="text" name="question_${qIndex}_text" placeholder="Texte de la question" required>
                    <input type="hidden" name="question_${qIndex}_type" value="QCU">
                    <input type="hidden" name="question_${qIndex}_points" value="1">
                    <div id="options-${qIndex}" style="margin: 15px 0;"></div>
                    <button type="button" onclick="addOptionFor(${qIndex})" class="btn-add-option"><i class="fas fa-plus"></i> Ajouter Option</button>
                </div>
            `;
            document.getElementById('questions-list').insertAdjacentHTML('beforeend', html);
            addOptionFor(qIndex); addOptionFor(qIndex);
        }

        function addOptionFor(qIndex) {
            const optIdx = questionOptionCounters[qIndex]++;
            const container = document.getElementById(`options-${qIndex}`);
            const html = `
                <div class="option-item">
                    <input type="checkbox" name="question_${qIndex}_option_${optIdx}_correct" value="true">
                    <input type="text" name="question_${qIndex}_option_${optIdx}" placeholder="Option" required>
                    <button type="button" onclick="this.parentElement.remove()" class="btn-remove-option"><i class="fas fa-times"></i></button>
                </div>
            `;
            container.insertAdjacentHTML('beforeend', html);
        }

        function removeQuestion(idx) {
            if(confirm('Supprimer cette question ?')) document.getElementById(`question-${idx}`).remove();
        }

        document.addEventListener('DOMContentLoaded', () => addQuestion());
    </script>
</body>
</html>

