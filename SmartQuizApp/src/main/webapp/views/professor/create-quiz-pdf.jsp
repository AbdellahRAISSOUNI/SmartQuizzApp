<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Créer un Quiz depuis PDF - Smart Quiz</title>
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
            max-width: 800px;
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
            margin-bottom: 30px;
            display: flex;
            align-items: center;
            gap: 15px;
        }

        .form-group {
            margin-bottom: 25px;
        }

        .form-label {
            display: block;
            color: #333333;
            font-weight: 600;
            margin-bottom: 10px;
            font-size: 16px;
        }

        .form-input, .form-select {
            width: 100%;
            padding: 15px;
            border: 2px solid #ECF0F1;
            border-radius: 10px;
            font-size: 16px;
            transition: all 0.3s;
            background: white;
            color: #333333;
        }

        .form-input:focus, .form-select:focus {
            outline: none;
            border-color: #3498DB;
            box-shadow: 0 0 0 4px rgba(52, 152, 219, 0.1);
        }

        .file-upload-area {
            border: 3px dashed #3498DB;
            border-radius: 15px;
            padding: 40px;
            text-align: center;
            background: #F8F9FA;
            transition: all 0.3s;
            cursor: pointer;
        }

        .file-upload-area:hover {
            border-color: #2ECC71;
            background: #F0F9F4;
        }

        .file-upload-area.dragover {
            border-color: #2ECC71;
            background: #E8F5E9;
        }

        .upload-icon {
            font-size: 60px;
            color: #3498DB;
            margin-bottom: 15px;
        }

        .file-input {
            display: none;
        }

        .file-name {
            margin-top: 15px;
            color: #333333;
            font-weight: 600;
        }

        .two-columns {
            display: grid;
            grid-template-columns: 1fr 1fr;
            gap: 20px;
        }

        .info-box {
            background: #E3F2FD;
            border-left: 4px solid #3498DB;
            padding: 20px;
            border-radius: 8px;
            margin-bottom: 25px;
        }

        .info-box ul {
            margin-left: 20px;
            margin-top: 10px;
        }

        .info-box li {
            margin-bottom: 8px;
            color: #333333;
        }

        .btn-submit {
            width: 100%;
            padding: 18px;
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

        .btn-submit:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(52, 152, 219, 0.4);
        }

        .btn-submit:disabled {
            opacity: 0.5;
            cursor: not-allowed;
        }

        .alert {
            padding: 15px 20px;
            border-radius: 10px;
            margin-bottom: 25px;
            display: flex;
            align-items: center;
            gap: 12px;
        }

        .alert-error {
            background: #ffebee;
            color: #c62828;
            border-left: 4px solid #c62828;
        }

        .loader {
            display: none;
            width: 20px;
            height: 20px;
            border: 3px solid rgba(255,255,255,0.3);
            border-top: 3px solid white;
            border-radius: 50%;
            animation: spin 1s linear infinite;
        }

        .loader.show {
            display: block;
        }

        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        @media (max-width: 768px) {
            .two-columns {
                grid-template-columns: 1fr;
            }

            .card {
                padding: 25px;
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
        <div class="card">
            <h2>
                <i class="fas fa-file-pdf" style="color: #3498DB;"></i>
                Créer un Quiz depuis PDF
            </h2>

            <c:if test="${not empty error}">
                <div class="alert alert-error">
                    <i class="fas fa-exclamation-circle"></i>
                    <span>${error}</span>
                </div>
            </c:if>

            <div class="info-box">
                <strong><i class="fas fa-info-circle"></i> Comment ça fonctionne ?</strong>
                <ul>
                    <li>Téléchargez votre document PDF</li>
                    <li>Notre IA analysera le contenu</li>
                    <li>Des questions seront générées automatiquement</li>
                    <li>Vous pourrez les modifier avant de publier</li>
                </ul>
            </div>

            <form id="create-quiz-form" method="post" enctype="multipart/form-data" action="${pageContext.request.contextPath}/professor/create-quiz/pdf">
                
                <div class="form-group">
                    <label class="form-label" for="title">
                        <i class="fas fa-heading"></i> Titre du Quiz *
                    </label>
                    <input type="text" id="title" name="title" class="form-input" 
                           placeholder="Ex: Quiz sur les Bases de Données" required>
                </div>

                <div class="form-group">
                    <label class="form-label" for="description">
                        <i class="fas fa-align-left"></i> Description *
                    </label>
                    <input type="text" id="description" name="description" class="form-input" 
                           placeholder="Brève description du quiz" required>
                </div>

                <div class="two-columns">
                    <div class="form-group">
                        <label class="form-label" for="difficulty">
                            <i class="fas fa-signal"></i> Difficulté *
                        </label>
                        <select id="difficulty" name="difficulty" class="form-select" required>
                            <option value="EASY">Facile</option>
                            <option value="MEDIUM" selected>Moyen</option>
                            <option value="HARD">Difficile</option>
                        </select>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="timeLimit">
                            <i class="fas fa-clock"></i> Durée (minutes) *
                        </label>
                        <input type="number" id="timeLimit" name="timeLimit" class="form-input" 
                               value="60" min="1" max="300" required>
                    </div>
                </div>

                <div class="two-columns">
                    <div class="form-group">
                        <label class="form-label" for="numberOfQuestions">
                            <i class="fas fa-list-ol"></i> Nombre de Questions *
                        </label>
                        <input type="number" id="numberOfQuestions" name="numberOfQuestions" 
                               class="form-input" value="10" min="1" max="50" required>
                    </div>

                    <div class="form-group">
                        <label class="form-label" for="questionType">
                            <i class="fas fa-question-circle"></i> Type de Questions *
                        </label>
                        <select id="questionType" name="questionType" class="form-select" required>
                            <option value="QCU" selected>Questions à Choix Unique (QCU)</option>
                            <option value="QCM">Questions à Choix Multiples (QCM)</option>
                        </select>
                    </div>
                </div>

                <div class="form-group">
                    <label class="form-label">
                        <i class="fas fa-file-upload"></i> Fichier PDF *
                    </label>
                    <div class="file-upload-area" id="file-upload-area">
                        <i class="fas fa-cloud-upload-alt upload-icon"></i>
                        <h3>Glissez-déposez votre PDF ici</h3>
                        <p>ou <span style="color: #3498DB; font-weight: 600;">cliquez pour parcourir</span></p>
                        <p style="margin-top: 10px; font-size: 14px; color: #7F8C8D;">
                            Format accepté: PDF uniquement (max 10MB)
                        </p>
                        <p class="file-name" id="file-name"></p>
                    </div>
                    <input type="file" id="pdfFile" name="pdfFile" accept=".pdf" class="file-input" 
                           required>
                </div>

                <button type="submit" class="btn-submit" id="submit-btn">
                    <i class="fas fa-robot" id="btn-icon"></i>
                    <span id="btn-text">Générer le Quiz avec l'IA</span>
                    <div class="loader" id="loader"></div>
                </button>
            </form>
        </div>
    </div>

    <script>
        const fileUploadArea = document.getElementById('file-upload-area');
        const fileInput = document.getElementById('pdfFile');
        const fileName = document.getElementById('file-name');
        const submitBtn = document.getElementById('submit-btn');
        const btnText = document.getElementById('btn-text');
        const btnIcon = document.getElementById('btn-icon');
        const loader = document.getElementById('loader');

        // Click to upload
        fileUploadArea.addEventListener('click', () => {
            fileInput.click();
        });

        // Drag and drop
        fileUploadArea.addEventListener('dragover', (e) => {
            e.preventDefault();
            fileUploadArea.classList.add('dragover');
        });

        fileUploadArea.addEventListener('dragleave', () => {
            fileUploadArea.classList.remove('dragover');
        });

        fileUploadArea.addEventListener('drop', (e) => {
            e.preventDefault();
            fileUploadArea.classList.remove('dragover');
            
            const files = e.dataTransfer.files;
            if (files.length > 0 && files[0].type === 'application/pdf') {
                fileInput.files = files;
                updateFileName(files[0].name);
            } else {
                alert('Veuillez sélectionner un fichier PDF');
            }
        });

        // File input change
        fileInput.addEventListener('change', (e) => {
            if (e.target.files.length > 0) {
                updateFileName(e.target.files[0].name);
            }
        });

        function updateFileName(name) {
            fileName.textContent = '📄 Fichier sélectionné: ' + name;
            fileName.style.color = '#2ECC71';
        }

        // Form submission
        document.getElementById('create-quiz-form').addEventListener('submit', function(e) {
            // Validate file
            if (fileInput.files.length === 0) {
                e.preventDefault();
                alert('Veuillez sélectionner un fichier PDF');
                return;
            }

            const file = fileInput.files[0];
            if (file.size > 10 * 1024 * 1024) {
                e.preventDefault();
                alert('Le fichier est trop volumineux (max 10MB)');
                return;
            }

            // Show loader
            btnText.style.display = 'none';
            btnIcon.style.display = 'none';
            loader.classList.add('show');
            submitBtn.disabled = true;

            // Prevent further submission attempts
            submitBtn.removeEventListener('click', arguments.callee);
        });

        // Auto-hide alert
        setTimeout(function() {
            const alert = document.querySelector('.alert');
            if (alert) {
                alert.style.transition = 'all 0.5s ease';
                alert.style.opacity = '0';
                setTimeout(() => alert.style.display = 'none', 500);
            }
        }, 5000);
    </script>
</body>
</html>

