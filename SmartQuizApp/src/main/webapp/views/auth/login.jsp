<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Connexion - Smart Quiz</title>
    <link rel="stylesheet" href="https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.4.0/css/all.min.css">
    <style>
        * {
            margin: 0;
            padding: 0;
            box-sizing: border-box;
        }

        body {
            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
            background-color: #F8F9FA;
            min-height: 100vh;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 20px;
            position: relative;
        }

        /* Fond décoratif */
        body::before {
            content: '';
            position: absolute;
            top: 0;
            left: 0;
            right: 0;
            height: 350px;
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%);
            z-index: 0;
        }

        .login-container {
            max-width: 480px;
            width: 100%;
            background: white;
            border-radius: 16px;
            box-shadow: 0 10px 40px rgba(0,0,0,0.15);
            overflow: hidden;
            animation: slideIn 0.5s ease-out;
            position: relative;
            z-index: 1;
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

        .login-header {
            background: linear-gradient(135deg, #2C3E50 0%, #3498DB 100%);
            color: white;
            padding: 45px 35px;
            text-align: center;
            position: relative;
        }

        .login-header::after {
            content: '';
            position: absolute;
            bottom: 0;
            left: 0;
            right: 0;
            height: 3px;
            background: #2ECC71;
        }

        .login-icon {
            font-size: 70px;
            margin-bottom: 15px;
            display: inline-block;
            animation: bounce 2s infinite;
        }

        @keyframes bounce {
            0%, 100% { transform: translateY(0); }
            50% { transform: translateY(-10px); }
        }

        .login-header h1 {
            font-size: 32px;
            margin-bottom: 8px;
            font-weight: 700;
        }

        .login-header p {
            font-size: 16px;
            opacity: 0.95;
            font-weight: 400;
        }

        .login-body {
            padding: 40px 35px;
        }

        .alert {
            padding: 16px 18px;
            border-radius: 10px;
            margin-bottom: 25px;
            animation: fadeIn 0.3s;
            display: flex;
            align-items: center;
            gap: 12px;
            font-size: 14px;
            font-weight: 500;
        }

        @keyframes fadeIn {
            from { opacity: 0; transform: translateY(-10px); }
            to { opacity: 1; transform: translateY(0); }
        }

        .alert i {
            font-size: 18px;
        }

        .alert-error {
            background-color: #fee;
            color: #c33;
            border-left: 4px solid #c33;
        }

        .alert-success {
            background-color: #d4edda;
            color: #2ECC71;
            border-left: 4px solid #2ECC71;
        }

        .form-group {
            margin-bottom: 25px;
        }

        .form-label {
            display: block;
            color: #333333;
            font-weight: 600;
            margin-bottom: 10px;
            font-size: 14px;
        }

        .input-wrapper {
            position: relative;
        }

        .input-icon {
            position: absolute;
            left: 15px;
            top: 50%;
            transform: translateY(-50%);
            color: #3498DB;
            font-size: 16px;
        }

        .form-input {
            width: 100%;
            padding: 15px 15px 15px 45px;
            border: 2px solid #ECF0F1;
            border-radius: 10px;
            font-size: 15px;
            transition: all 0.3s;
            background: white;
            color: #333333;
        }

        .form-input:focus {
            outline: none;
            border-color: #3498DB;
            box-shadow: 0 0 0 4px rgba(52, 152, 219, 0.1);
        }

        .form-input:disabled {
            background: #F8F9FA;
            cursor: not-allowed;
            opacity: 0.6;
        }

        .password-toggle {
            position: relative;
        }

        .password-toggle-btn {
            position: absolute;
            right: 15px;
            top: 50%;
            transform: translateY(-50%);
            background: none;
            border: none;
            cursor: pointer;
            font-size: 18px;
            color: #3498DB;
            padding: 5px 8px;
            transition: all 0.3s;
            border-radius: 5px;
        }

        .password-toggle-btn:hover {
            background-color: #ECF0F1;
        }

        .checkbox-group {
            display: flex;
            align-items: center;
            gap: 10px;
            margin-bottom: 25px;
        }

        .checkbox-group input[type="checkbox"] {
            width: 18px;
            height: 18px;
            cursor: pointer;
            accent-color: #3498DB;
        }

        .checkbox-group label {
            cursor: pointer;
            user-select: none;
            color: #333333;
            font-size: 14px;
        }

        .btn {
            width: 100%;
            padding: 16px;
            border: none;
            border-radius: 10px;
            font-size: 16px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
            display: flex;
            align-items: center;
            justify-content: center;
            gap: 10px;
        }

        .btn-primary {
            background: linear-gradient(135deg, #3498DB 0%, #2C3E50 100%);
            color: white;
            margin-bottom: 15px;
        }

        .btn-primary:hover:not(:disabled) {
            transform: translateY(-2px);
            box-shadow: 0 6px 20px rgba(52, 152, 219, 0.4);
        }

        .btn-primary:active:not(:disabled) {
            transform: translateY(0);
        }

        .btn-primary:disabled {
            opacity: 0.7;
            cursor: not-allowed;
            transform: none;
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
            background: white;
            padding: 0 20px;
            color: #999;
            position: relative;
            font-size: 13px;
            font-weight: 600;
            text-transform: uppercase;
            letter-spacing: 1px;
        }

        .links {
            text-align: center;
            margin-top: 20px;
        }

        .links a {
            color: #3498DB;
            text-decoration: none;
            font-weight: 600;
            font-size: 14px;
            display: inline-flex;
            align-items: center;
            gap: 8px;
            padding: 10px 20px;
            border-radius: 8px;
            transition: all 0.3s;
        }

        .links a:hover {
            background-color: #ECF0F1;
        }

        .demo-accounts {
            background: #F8F9FA;
            border: 2px solid #ECF0F1;
            border-radius: 12px;
            padding: 25px;
            margin-top: 30px;
        }

        .demo-accounts h3 {
            color: #333333;
            font-size: 16px;
            margin-bottom: 18px;
            display: flex;
            align-items: center;
            gap: 8px;
            font-weight: 700;
        }

        .demo-account {
            background: white;
            border: 2px solid #ECF0F1;
            border-radius: 10px;
            padding: 15px;
            margin-bottom: 12px;
            display: flex;
            justify-content: space-between;
            align-items: center;
            transition: all 0.3s;
        }

        .demo-account:last-child {
            margin-bottom: 0;
        }

        .demo-account:hover {
            border-color: #3498DB;
            box-shadow: 0 4px 12px rgba(52, 152, 219, 0.15);
            transform: translateX(5px);
        }

        .demo-info {
            flex: 1;
        }

        .demo-role {
            font-weight: 700;
            color: #2C3E50;
            font-size: 15px;
            margin-bottom: 4px;
            display: flex;
            align-items: center;
            gap: 8px;
        }

        .demo-email {
            color: #666;
            font-size: 13px;
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .demo-btn {
            padding: 10px 18px;
            background: #3498DB;
            color: white;
            border: none;
            border-radius: 8px;
            font-size: 13px;
            font-weight: 600;
            cursor: pointer;
            transition: all 0.3s;
            display: flex;
            align-items: center;
            gap: 6px;
        }

        .demo-btn:hover {
            background: #2C3E50;
            transform: translateY(-2px);
            box-shadow: 0 4px 12px rgba(52, 152, 219, 0.3);
        }

        .demo-btn:active {
            transform: translateY(0);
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

        @keyframes spin {
            0% { transform: rotate(0deg); }
            100% { transform: rotate(360deg); }
        }

        .footer-info {
            text-align: center;
            margin-top: 25px;
            padding-top: 25px;
            border-top: 1px solid #ECF0F1;
            color: #666;
            font-size: 13px;
        }

        .footer-info a {
            color: #3498DB;
            text-decoration: none;
            font-weight: 600;
        }

        .footer-info a:hover {
            text-decoration: underline;
        }

        /* Badge de rôle */
        .role-badge {
            display: inline-block;
            padding: 4px 10px;
            border-radius: 20px;
            font-size: 11px;
            font-weight: 700;
            text-transform: uppercase;
            letter-spacing: 0.5px;
        }

        .role-badge.professor {
            background-color: #E67E22;
            color: white;
        }

        .role-badge.student {
            background-color: #2ECC71;
            color: white;
        }

        @media (max-width: 600px) {
            body::before {
                height: 250px;
            }

            .login-container {
                margin: 10px;
            }

            .login-header {
                padding: 35px 25px;
            }

            .login-header h1 {
                font-size: 26px;
            }

            .login-icon {
                font-size: 60px;
            }

            .login-body {
                padding: 30px 25px;
            }

            .demo-account {
                flex-direction: column;
                gap: 12px;
                text-align: center;
            }

            .demo-info {
                width: 100%;
            }

            .demo-btn {
                width: 100%;
                justify-content: center;
            }
        }

        /* Animation pour les inputs */
        @keyframes shake {
            0%, 100% { transform: translateX(0); }
            10%, 30%, 50%, 70%, 90% { transform: translateX(-5px); }
            20%, 40%, 60%, 80% { transform: translateX(5px); }
        }

        .form-input.error {
            border-color: #c33;
            animation: shake 0.5s;
        }
    </style>
</head>
<body>
    <div class="login-container">
        <div class="login-header">
            <div class="login-icon">🎓</div>
            <h1>Smart Quiz</h1>
            <p>Connectez-vous pour continuer</p>
        </div>

        <div class="login-body">
            <!-- Message d'erreur -->
            <c:if test="${not empty error}">
                <div class="alert alert-error">
                    <i class="fas fa-exclamation-circle"></i>
                    <span>${error}</span>
                </div>
            </c:if>

            <!-- Message de succès -->
            <c:if test="${not empty success}">
                <div class="alert alert-success">
                    <i class="fas fa-check-circle"></i>
                    <span>${success}</span>
                </div>
            </c:if>

            <!-- Formulaire de connexion -->
            <form id="login-form" method="post" action="${pageContext.request.contextPath}/login">
                <div class="form-group">
                    <label class="form-label" for="email">
                        <i class="fas fa-envelope"></i> Adresse e-mail
                    </label>
                    <div class="input-wrapper">
                        <i class="fas fa-at input-icon"></i>
                        <input 
                            type="email" 
                            id="email" 
                            name="email" 
                            class="form-input" 
                            placeholder="votre.email@example.com"
                            value="${email}"
                            required
                            autofocus>
                    </div>
                </div>

                <div class="form-group">
                    <label class="form-label" for="password">
                        <i class="fas fa-lock"></i> Mot de passe
                    </label>
                    <div class="password-toggle">
                        <div class="input-wrapper">
                            <i class="fas fa-key input-icon"></i>
                            <input 
                                type="password" 
                                id="password" 
                                name="password" 
                                class="form-input" 
                                placeholder="••••••••"
                                required>
                        </div>
                        <button type="button" class="password-toggle-btn" onclick="togglePassword()" title="Afficher/Masquer le mot de passe">
                            <i class="fas fa-eye" id="password-icon"></i>
                        </button>
                    </div>
                </div>

                <div class="checkbox-group">
                    <input type="checkbox" id="remember" name="remember" value="true">
                    <label for="remember">Se souvenir de moi</label>
                </div>

                <button type="submit" class="btn btn-primary" id="submit-btn">
                    <i class="fas fa-sign-in-alt" id="btn-icon"></i>
                    <span id="btn-text">Se connecter</span>
                    <div class="loader" id="loader"></div>
                </button>
            </form>

            <div class="divider">
                <span>OU</span>
            </div>

            <div class="links">
                <a href="${pageContext.request.contextPath}/join-quiz">
                    <i class="fas fa-ticket-alt"></i>
                    Rejoindre un quiz avec un code
                </a>
            </div>

            <!-- Comptes de démonstration -->
            <div class="demo-accounts">
                <h3>
                    <i class="fas fa-flask"></i>
                    Comptes de Test
                </h3>
                
                <div class="demo-account">
                    <div class="demo-info">
                        <div class="demo-role">
                            <i class="fas fa-chalkboard-teacher" style="color: #E67E22;"></i>
                            Professeur
                            <span class="role-badge professor">Prof</span>
                        </div>
                        <div class="demo-email">
                            <i class="fas fa-envelope" style="color: #3498DB; font-size: 11px;"></i>
                            professor@smartquiz.com
                        </div>
                    </div>
                    <button type="button" class="demo-btn" onclick="fillLogin('professor@smartquiz.com', 'professor123')">
                        <i class="fas fa-arrow-right"></i>
                        Utiliser
                    </button>
                </div>

                <div class="demo-account">
                    <div class="demo-info">
                        <div class="demo-role">
                            <i class="fas fa-user-graduate" style="color: #2ECC71;"></i>
                            Étudiant
                            <span class="role-badge student">Student</span>
                        </div>
                        <div class="demo-email">
                            <i class="fas fa-envelope" style="color: #3498DB; font-size: 11px;"></i>
                            student@smartquiz.com
                        </div>
                    </div>
                    <button type="button" class="demo-btn" onclick="fillLogin('student@smartquiz.com', 'student123')">
                        <i class="fas fa-arrow-right"></i>
                        Utiliser
                    </button>
                </div>
            </div>

            <div class="footer-info">
                Pas encore de compte ? 
                <a href="${pageContext.request.contextPath}/register">Créer un compte</a>
            </div>
        </div>
    </div>

    <script>
        // Toggle password visibility
        function togglePassword() {
            const passwordInput = document.getElementById('password');
            const passwordIcon = document.getElementById('password-icon');
            
            if (passwordInput.type === 'password') {
                passwordInput.type = 'text';
                passwordIcon.className = 'fas fa-eye-slash';
            } else {
                passwordInput.type = 'password';
                passwordIcon.className = 'fas fa-eye';
            }
        }

        // Fill login form with demo credentials
        function fillLogin(email, password) {
            const emailInput = document.getElementById('email');
            const passwordInput = document.getElementById('password');
            
            emailInput.value = email;
            passwordInput.value = password;
            
            // Animation de remplissage
            emailInput.style.transition = 'all 0.3s';
            passwordInput.style.transition = 'all 0.3s';
            emailInput.style.backgroundColor = '#e3f2fd';
            passwordInput.style.backgroundColor = '#e3f2fd';
            
            setTimeout(function() {
                emailInput.style.backgroundColor = 'white';
                passwordInput.style.backgroundColor = 'white';
            }, 600);
            
            emailInput.focus();
        }

        // Handle form submission
        document.getElementById('login-form').addEventListener('submit', function(e) {
            const submitBtn = document.getElementById('submit-btn');
            const btnText = document.getElementById('btn-text');
            const btnIcon = document.getElementById('btn-icon');
            const loader = document.getElementById('loader');
            
            // Validation simple
            const email = document.getElementById('email').value;
            const password = document.getElementById('password').value;
            
            if (!email || !password) {
                e.preventDefault();
                
                if (!email) {
                    document.getElementById('email').classList.add('error');
                    setTimeout(function() {
                        document.getElementById('email').classList.remove('error');
                    }, 500);
                }
                
                if (!password) {
                    document.getElementById('password').classList.add('error');
                    setTimeout(function() {
                        document.getElementById('password').classList.remove('error');
                    }, 500);
                }
                
                return;
            }
            
            // Show loader
            btnText.style.display = 'none';
            btnIcon.style.display = 'none';
            loader.style.display = 'block';
            submitBtn.disabled = true;
        });

        // Auto-hide alerts after 5 seconds
        setTimeout(function() {
            const alerts = document.querySelectorAll('.alert');
            alerts.forEach(function(alert) {
                alert.style.transition = 'all 0.5s ease';
                alert.style.opacity = '0';
                alert.style.transform = 'translateY(-10px)';
                setTimeout(function() {
                    alert.style.display = 'none';
                }, 500);
            });
        }, 5000);

        // Focus effects
        const inputs = document.querySelectorAll('.form-input');
        inputs.forEach(function(input) {
            input.addEventListener('focus', function() {
                this.parentElement.style.transform = 'scale(1.02)';
                this.parentElement.style.transition = 'transform 0.2s';
            });
            
            input.addEventListener('blur', function() {
                this.parentElement.style.transform = 'scale(1)';
            });
        });

        // Keyboard shortcut (Ctrl+K) to focus on email
        document.addEventListener('keydown', function(e) {
            if (e.ctrlKey && e.key === 'k') {
                e.preventDefault();
                document.getElementById('email').focus();
            }
        });
    </script>
</body>
</html>