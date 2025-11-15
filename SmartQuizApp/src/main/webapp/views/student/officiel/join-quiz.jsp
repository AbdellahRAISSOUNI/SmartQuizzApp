<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Rejoindre un Quiz - Smart Quiz</title>
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%);
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
        }

        .join-container {
            max-width: 500px;
            width: 100%;
            background: #F8F9FA;
            border-radius: 20px;
            box-shadow: 0 15px 50px rgba(0,0,0,0.3);
            overflow: hidden;
            animation: slideIn 0.5s ease-out;
        }

        @keyframes slideIn {
            from {
                opacity: 0;
                transform: translateY(-30px);
            }
            to {
                opacity: 1;
                transform: translateY(0);
            }
        }

        .join-header {
            background: #2C3E50;
            color: white;
            padding: 40px 30px;
            text-align: center;
        }

        .join-header h1 {
            font-size: 32px;
            margin-bottom: 10px;
        }

        .join-header p {
            font-size: 16px;
            color: #ECF0F1;
        }

        .join-icon {
            font-size: 60px;
            margin-bottom: 20px;
        }

        .join-body {
            padding: 40px 30px;
        }

        .form-group {
            margin-bottom: 25px;
        }

        .form-label {
            display: block;
            color: #333333;
            font-weight: 600;
            margin-bottom: 8px;
            font-size: 14px;
            text-transform: uppercase;
            letter-spacing: 0.5px;
        }

        .form-input {
            width: 100%;
            padding: 15px;
            border: 2px solid #ECF0F1;
            border-radius: 10px;
            font-size: 16px;
            transition: all 0.3s;
            background: white;
            color: #333333;
        }

        .form-input:focus {
            outline: none;
            border-color: #3498DB;
            box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.1);
        }

        .code-input {
            text-align: center;
            font-size: 24px;
            font-weight: bold;
            letter-spacing: 8px;
            text-transform: uppercase;
        }

        .btn {
            width: 100%;
            padding: 15px;
            border: none;
            border-radius: 10px;
            font-size: 18px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        .btn-primary {
            background: #3498DB;
            color: white;
            margin-bottom: 15px;
        }

        .btn-primary:hover {
            background: #2980B9;
            transform: translateY(-2px);
            box-shadow: 0 5px 20px rgba(52, 152, 219, 0.4);
        }

        .btn-primary:active {
            transform: translateY(0);
        }

        .btn-secondary {
            background: #ECF0F1;
            color: #333333;
        }

        .btn-secondary:hover {
            background: #D5DBDB;
        }

        .alert {
            padding: 15px;
            border-radius: 10px;
            margin-bottom: 20px;
            display: none;
            animation: fadeIn 0.3s;
        }

        .alert.show {
            display: block;
        }

        .alert-error {
            background: #FDE8E8;
            color: #C62828;
            border-left: 4px solid #C62828;
        }

        .alert-success {
            background: #E8F5E9;
            color: #2ECC71;
            border-left: 4px solid #2ECC71;
        }

        .alert-info {
            background: #E3F2FD;
            color: #3498DB;
            border-left: 4px solid #3498DB;
        }

        .divider {
            text-align: center;
            margin: 30px 0;
            position: relative;
        }

        .divider::before {
            content: '';
            position: absolute;
            top: 50%;
            left: 0;
            right: 0;
            height: 1px;
            background: #ECF0F1;
        }

        .divider span {
            background: #F8F9FA;
            padding: 0 15px;
            color: #7F8C8D;
            position: relative;
            font-size: 14px;
        }

        .info-box {
            background: white;
            border: 2px solid #ECF0F1;
            border-radius: 10px;
            padding: 20px;
            margin-top: 20px;
        }

        .info-box h3 {
            color: #2C3E50;
            font-size: 16px;
            margin-bottom: 15px;
        }

        .info-box ul {
            list-style: none;
            padding-left: 0;
        }

        .info-box li {
            color: #333333;
            padding: 8px 0;
            padding-left: 25px;
            position: relative;
        }

        .info-box li::before {
            content: '✓';
            position: absolute;
            left: 0;
            color: #2ECC71;
            font-weight: bold;
        }

        .loader {
            display: none;
            text-align: center;
            padding: 20px;
        }

        .loader.show {
            display: block;
        }

        .spinner {
            border: 3px solid #ECF0F1;
            border-top: 3px solid #3498DB;
            border-radius: 50%;
            width: 40px;
            height: 40px;
            animation: spin 1s linear infinite;
            margin: 0 auto;
        }

        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        @media (max-width: 600px) {
            .join-container {
                margin: 10px;
            }

            .join-header h1 {
                font-size: 24px;
            }

            .join-body {
                padding: 30px 20px;
            }
        }
    </style>
</head>
<body>
    <div class="join-container">
        <div class="join-header">
            <div class="join-icon">📝</div>
            <h1>Rejoindre un Quiz</h1>
            <p>Entrez le code fourni par votre professeur</p>
        </div>

        <div class="join-body">
            <div id="alert-container"></div>

            <form id="join-form" method="post" action="${pageContext.request.contextPath}/join-quiz">
                <input type="hidden" name="token" id="quiz-code" value="">
                
                <div class="form-group">
                    <label class="form-label" for="code-input">Code du Quiz</label>
                    <input 
                        type="text" 
                        id="code-input" 
                        class="form-input code-input" 
                        placeholder="XXXXX"
                        required
                        autocomplete="off">
                </div>

                <div class="form-group">
                    <label class="form-label" for="firstName">Prénom</label>
                    <input 
                        type="text" 
                        id="firstName" 
                        name="firstName"
                        class="form-input" 
                        placeholder="Ex: Mohamed"
                        required>
                </div>

                <div class="form-group">
                    <label class="form-label" for="lastName">Nom</label>
                    <input 
                        type="text" 
                        id="lastName" 
                        name="lastName"
                        class="form-input" 
                        placeholder="Ex: Ali"
                        required>
                </div>

                <div class="form-group">
                    <label class="form-label" for="email">Email</label>
                    <input 
                        type="email" 
                        id="email" 
                        name="email"
                        class="form-input" 
                        placeholder="votre.email@example.com"
                        required>
                </div>

                <div class="form-group">
                    <label class="form-label" for="studentId">ID Étudiant</label>
                    <input 
                        type="text" 
                        id="studentId" 
                        name="studentId"
                        class="form-input" 
                        placeholder="Ex: E12345"
                        required>
                </div>

                <button type="submit" class="btn btn-primary">
                    Commencer le Quiz
                </button>

                <button type="button" class="btn btn-secondary" onclick="goBack()">
                    Retour
                </button>
            </form>

            <div class="loader" id="loader">
                <div class="spinner"></div>
                <p style="margin-top: 15px; color: #333333;">Chargement du quiz...</p>
            </div>

            <div class="divider">
                <span>Informations importantes</span>
            </div>

            <div class="info-box">
                <h3>📋 Règles du Quiz</h3>
                <ul>
                    <li>Le temps est limité</li>
                    <li>Ne changez pas d'onglet</li>
                    <li>Pas de copier-coller</li>
                    <li>Pas de capture d'écran</li>
                    <li>3 violations = Quiz terminé</li>
                </ul>
            </div>
        </div>
    </div>

    <script>
        document.getElementById('join-form').addEventListener('submit', function(e) {
            e.preventDefault();
            joinQuiz();
        });

        // Auto-uppercase pour le code
        document.getElementById('code-input').addEventListener('input', function(e) {
            this.value = this.value.toUpperCase();
        });

        function joinQuiz() {
            const quizCode = document.getElementById('code-input').value.trim();
            const firstName = document.getElementById('firstName').value.trim();
            const lastName = document.getElementById('lastName').value.trim();
            const email = document.getElementById('email').value.trim();
            const studentId = document.getElementById('studentId').value.trim();

            if (!quizCode || !firstName || !lastName || !email || !studentId) {
                showAlert('Veuillez remplir tous les champs requis', 'error');
                return;
            }

            // Mettre le code dans le champ caché
            document.getElementById('quiz-code').value = quizCode;
            
            // Soumettre le formulaire
            document.getElementById('join-form').submit();
        }

        function showAlert(message, type) {
            const container = document.getElementById('alert-container');
            container.innerHTML = `
                <div class="alert alert-${type} show">
                    ${type === 'error' ? '❌' : type === 'success' ? '✅' : 'ℹ️'} ${message}
                </div>
            `;

            setTimeout(() => {
                container.innerHTML = '';
            }, 5000);
        }

        function goBack() {
            window.history.back();
        }
    </script>
</body>
</html>