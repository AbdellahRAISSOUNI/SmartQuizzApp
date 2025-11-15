<%@ page language="java" contentType="text/html; charset=UTF-8" pageEncoding="UTF-8"%>
<%@ taglib uri="http://java.sun.com/jsp/jstl/core" prefix="c" %>
<%@ taglib uri="http://java.sun.com/jsp/jstl/functions" prefix="fn" %>
<!DOCTYPE html>
<html lang="fr">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Gestion des Étudiants - Smart Quiz</title>
    <style>
        body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: #F8F9FA; }
        .navbar { background: #2C3E50; color: white; padding: 20px 0; }
        .navbar-content { max-width: 1200px; margin: 0 auto; padding: 0 20px; display:flex; justify-content: space-between; align-items:center; }
        .container { max-width: 1200px; margin: 30px auto; padding: 0 20px; }
        h2 { color: #2C3E50; margin-bottom: 16px; }
        .card { background: white; padding: 20px; border-radius: 12px; box-shadow: 0 8px 24px rgba(0,0,0,0.06); margin-bottom: 24px; border: 1px solid #EEF2F4; }
        .toolbar { display:flex; gap:12px; align-items:center; justify-content: space-between; margin-bottom: 16px; }
        .search { position: relative; flex: 1; max-width: 420px; }
        .search input { width: 100%; padding: 12px 38px 12px 38px; border: 1px solid #D5DBDB; border-radius: 10px; outline: none; transition: box-shadow .2s, border-color .2s; background: #FBFCFC; }
        .search input:focus { border-color: #3498DB; box-shadow: 0 0 0 3px rgba(52,152,219,0.15); }
        .search-icon { position:absolute; left: 12px; top: 50%; transform: translateY(-50%); color:#7F8C8D; }
        .count { color:#7F8C8D; font-size: 14px; }
        table { width: 100%; border-collapse: collapse; border-radius: 10px; overflow: hidden; background:white; }
        th, td { padding: 12px 14px; border-bottom: 1px solid #ECF0F1; text-align: left; }
        th { background: #F7F9FA; color:#2C3E50; text-transform: uppercase; font-size: 12px; letter-spacing: .6px; }
        tr:hover td { background: #FAFBFB; }
        .actions { display: flex; gap: 8px; flex-wrap: wrap; }
        .btn { padding: 10px 14px; border: none; border-radius: 8px; cursor: pointer; text-decoration:none; color:white; display:inline-block; font-weight: 600; transition: transform .1s ease, box-shadow .2s; box-shadow: 0 2px 6px rgba(0,0,0,0.06); }
        .btn:active { transform: translateY(1px); }
        .btn-primary { background: linear-gradient(180deg, #4EA3D8, #3498DB); }
        .btn-danger { background: linear-gradient(180deg, #EF6B5A, #E74C3C); }
        .btn-warning { background: linear-gradient(180deg, #F0A35E, #E67E22); }
        .btn-ghost { background: transparent; color:#2C3E50; border:1px solid #D5DBDB; }
        .form-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 12px; }
        input { width: 100%; padding: 10px; border: 1px solid #D5DBDB; border-radius: 8px; background: #FBFCFC; }
        input:focus { outline:none; border-color:#3498DB; box-shadow: 0 0 0 3px rgba(52,152,219,0.15); }
        .mb-2 { margin-bottom: 12px; }
        .badge { background:#EEF2FF; color:#4F46E5; padding: 4px 8px; border-radius: 999px; font-size: 12px; font-weight: 700; }
        .email { color:#2C3E50; text-decoration: none; }
        .email:hover { text-decoration: underline; }
        @media (max-width: 720px){ .actions { gap:6px; } th:nth-child(4), td:nth-child(4), th:nth-child(5), td:nth-child(5) { display:none; } }
    </style>
    <script>
        function fillEditForm(id, username, email, firstName, lastName, studentId, level) {
            document.getElementById('edit-id').value = id;
            document.getElementById('edit-username').value = username;
            document.getElementById('edit-email').value = email;
            document.getElementById('edit-firstName').value = firstName;
            document.getElementById('edit-lastName').value = lastName;
            document.getElementById('edit-studentId').value = studentId;
            document.getElementById('edit-level').value = level;
            var title = document.getElementById('edit-title');
            var hint = document.getElementById('edit-hint');
            if (title) title.textContent = 'Modifier: ' + (firstName || '') + ' ' + (lastName || '') + ' (' + username + ')';
            if (hint) hint.textContent = 'ID #' + id;
        }
        function resetEditForm(){
            var title = document.getElementById('edit-title');
            var hint = document.getElementById('edit-hint');
            if (title) title.textContent = 'Modifier un étudiant';
            if (hint) hint.textContent = 'Sélectionnez une ligne pour charger le formulaire';
        }
    </script>
</head>
<body>
    <nav class="navbar">
        <div class="navbar-content">
            <h1>📚 Smart Quiz</h1>
            <a href="${pageContext.request.contextPath}/professor/dashboard" class="btn btn-warning">⬅ Retour</a>
        </div>
    </nav>

    <div class="container">
        <div class="card">
            <h2>Ajouter un étudiant</h2>
            <form action="${pageContext.request.contextPath}/professor/students" method="post" class="mb-2">
                <input type="hidden" name="action" value="create" />
                <div class="form-grid">
                    <input type="text" name="username" placeholder="Username" required />
                    <input type="email" name="email" placeholder="Email" required />
                    <input type="text" name="firstName" placeholder="Prénom" />
                    <input type="text" name="lastName" placeholder="Nom" />
                    <input type="text" name="studentId" placeholder="Matricule" />
                    <input type="text" name="level" placeholder="Niveau" />
                </div>
                <div class="mb-2" style="margin-top:10px;">
                    <button type="submit" class="btn btn-primary">Créer</button>
                </div>
            </form>
        </div>

        <div class="card">
            <div class="toolbar">
                <h2>Étudiants</h2>
                <div class="search">
                    <span class="search-icon">🔍</span>
                    <input type="text" id="search" placeholder="Rechercher par nom, email, matricule..." />
                </div>
                <div class="count"><span id="count"></span></div>
            </div>
            <table id="students-table">
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Username</th>
                        <th>Email</th>
                        <th>Prénom</th>
                        <th>Nom</th>
                        <th>Matricule</th>
                        <th>Niveau</th>
                        <th>Actions</th>
                    </tr>
                </thead>
                <tbody>
                <c:forEach var="s" items="${students}">
                    <tr class="student-row">
                        <td>${s.id}</td>
                        <td>${s.username}</td>
                        <td><a class="email" href="mailto:${s.email}">${s.email}</a></td>
                        <td>${s.firstName}</td>
                        <td>${s.lastName}</td>
                        <td>${s.studentId}</td>
                        <td><span class="badge">${s.level}</span></td>
                        <td>
                            <div class="actions">
                                <button class="btn btn-warning" type="button"
                                    onclick="fillEditForm('${s.id}', '${fn:escapeXml(s.username)}', '${fn:escapeXml(s.email)}', '${fn:escapeXml(s.firstName)}', '${fn:escapeXml(s.lastName)}', '${fn:escapeXml(s.studentId)}', '${fn:escapeXml(s.level)}')">Modifier</button>
                                <form action="${pageContext.request.contextPath}/professor/students" method="post" onsubmit="return confirm('Supprimer cet étudiant ?');">
                                    <input type="hidden" name="action" value="delete" />
                                    <input type="hidden" name="id" value="${s.id}" />
                                    <button type="submit" class="btn btn-danger">Supprimer</button>
                                </form>
                            </div>
                        </td>
                    </tr>
                </c:forEach>
                </tbody>
            </table>
        </div>

        <div class="card">
            <div class="toolbar">
                <h2 id="edit-title">Modifier un étudiant</h2>
                <span class="count" id="edit-hint">Sélectionnez une ligne pour charger le formulaire</span>
            </div>
            <form action="${pageContext.request.contextPath}/professor/students" method="post">
                <input type="hidden" name="action" value="update" />
                <input type="hidden" id="edit-id" name="id" />
                <div class="form-grid" style="grid-template-columns: repeat(auto-fit, minmax(220px, 1fr));">
                    <div>
                        <label for="edit-username" style="display:block; font-weight:600; margin-bottom:6px; color:#2C3E50;">Username</label>
                        <input type="text" id="edit-username" name="username" placeholder="ex: jdoe" required />
                    </div>
                    <div>
                        <label for="edit-email" style="display:block; font-weight:600; margin-bottom:6px; color:#2C3E50;">Email</label>
                        <input type="email" id="edit-email" name="email" placeholder="ex: john@exemple.com" required />
                    </div>
                    <div>
                        <label for="edit-firstName" style="display:block; font-weight:600; margin-bottom:6px; color:#2C3E50;">Prénom</label>
                        <input type="text" id="edit-firstName" name="firstName" placeholder="ex: John" />
                    </div>
                    <div>
                        <label for="edit-lastName" style="display:block; font-weight:600; margin-bottom:6px; color:#2C3E50;">Nom</label>
                        <input type="text" id="edit-lastName" name="lastName" placeholder="ex: Doe" />
                    </div>
                    <div>
                        <label for="edit-studentId" style="display:block; font-weight:600; margin-bottom:6px; color:#2C3E50;">Matricule</label>
                        <input type="text" id="edit-studentId" name="studentId" placeholder="ex: STU-001234" />
                    </div>
                    <div>
                        <label for="edit-level" style="display:block; font-weight:600; margin-bottom:6px; color:#2C3E50;">Niveau</label>
                        <input type="text" id="edit-level" name="level" placeholder="ex: L3 / M1" />
                    </div>
                </div>
                <div class="mb-2" style="margin-top:14px; display:flex; justify-content:flex-end; gap:8px;">
                    <button type="reset" class="btn btn-ghost" onclick="resetEditForm()">Réinitialiser</button>
                    <button type="submit" class="btn btn-primary">Enregistrer</button>
                </div>
            </form>
        </div>
    </div>

    <script>
        (function(){
            const input = document.getElementById('search');
            const rows = Array.from(document.querySelectorAll('#students-table tbody .student-row'));
            const count = document.getElementById('count');
            function normalize(t){ return (t||'').toString().toLowerCase(); }
            function renderCount(){
                const visible = rows.filter(r => r.style.display !== 'none').length;
                count.textContent = visible + ' / ' + rows.length + ' étudiants';
            }
            function filter(){
                const q = normalize(input.value);
                rows.forEach(tr => {
                    const text = normalize(tr.textContent);
                    tr.style.display = text.indexOf(q) !== -1 ? '' : 'none';
                });
                renderCount();
            }
            if (input) {
                input.addEventListener('input', filter);
            }
            renderCount();
        })();
    </script>
</body>
</html>


