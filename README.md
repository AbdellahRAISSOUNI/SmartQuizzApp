# 🎓 Smart Quiz Application

<div align="center">

**Une application web intelligente de création et de gestion de quiz avec génération automatique via IA**

[![Java](https://img.shields.io/badge/Java-17-orange.svg)](https://www.oracle.com/java/)
[![Jakarta EE](https://img.shields.io/badge/Jakarta%20EE-10-blue.svg)](https://jakarta.ee/)
[![Tomcat](https://img.shields.io/badge/Tomcat-10.1-yellow.svg)](https://tomcat.apache.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue.svg)](https://www.mysql.com/)
[![License](https://img.shields.io/badge/License-MIT-green.svg)](LICENSE)

[🚀 Demo](#-demo) • [📖 Documentation](#-installation) • [🎯 Features](#-fonctionnalités) • [🏗️ Architecture](#-architecture)

</div>

---

## 📸 Demo & Screenshots

<div align="center">

### 🎬 Live Demo
> **Coming Soon**: Live demo will be available at `https://smartquiz-demo.herokuapp.com`

### 📱 Application Screenshots

| Professor Dashboard | Quiz Creation | Student Interface |
|:---:|:---:|:---:|
| ![Dashboard](docs/screenshots/dashboard.png) | ![Creation](docs/screenshots/create-quiz.png) | ![Student](docs/screenshots/student-quiz.png) |
| *Modern dashboard with analytics* | *AI-powered quiz generation* | *Secure quiz environment* |

| Quiz Analytics | PDF Processing | Anti-Cheat System |
|:---:|:---:|:---:|
| ![Analytics](docs/screenshots/analytics.png) | ![PDF](docs/screenshots/pdf-upload.png) | ![Security](docs/screenshots/anti-cheat.png) |
| *Detailed performance metrics* | *Automatic content extraction* | *Real-time violation detection* |

</div>

## 📋 Table des Matières

- [Aperçu](#-aperçu)
- [Fonctionnalités](#-fonctionnalités)
- [Architecture](#-architecture)
- [Technologies Utilisées](#-technologies-utilisées)
- [Prérequis](#-prérequis)
- [Installation](#-installation)
- [Configuration](#-configuration)
- [Structure du Projet](#-structure-du-projet)
- [Utilisation](#-utilisation)
- [Design Patterns](#-design-patterns)

---

## 🎯 Aperçu

**Smart Quiz Application** est une plateforme web complète développée avec **Jakarta EE (JEE)** qui révolutionne la création et la gestion de quiz éducatifs. Grâce à l'intégration de l'**intelligence artificielle (Google Gemini API)**, les professeurs peuvent automatiquement générer des quiz à partir de documents PDF, tandis que les étudiants bénéficient d'un environnement d'apprentissage sécurisé et interactif.

<div align="center">

### 🌟 Pourquoi Smart Quiz ?

| 🤖 **IA Intégrée** | 🛡️ **Sécurité Avancée** | 📊 **Analytics Poussées** | 🎨 **UX Moderne** |
|:---:|:---:|:---:|:---:|
| Génération automatique via Gemini API | Anti-triche en temps réel | Graphiques interactifs | Interface responsive |
| Support PDF natif | JWT + 2FA optionnel | Export CSV/Excel | Design Material |
| Questions QCM/QCU | Surveillance violations | Statistiques détaillées | Animations fluides |

</div>

### 🚀 Fonctionnalités Clés

- 🎯 **Génération automatique** de quiz depuis PDFs avec IA
- 📊 **Dashboard analytics** avec graphiques Chart.js interactifs  
- 🔒 **Système anti-triche** (détection onglets, captures, copie)
- 🎓 **Mode entraînement** pour auto-évaluation illimitée
- 📤 **Export CSV/Excel** des résultats complets
- 🔗 **Partage sécurisé** via tokens uniques et expirables
- 🏗️ **Architecture MVC** avec design patterns GoF
- 📱 **Interface responsive** compatible mobile/desktop

---

## 🚀 Fonctionnalités

### 👨‍🏫 Espace Professeur

- 📄 **Import de documents PDF** de cours
- 🎚️ **Paramétrage du quiz** (titre, niveau de difficulté : Facile/Moyen/Difficile)
- 🤖 **Génération automatique** de questions via Google Gemini API
- 🔗 **Création de liens de partage** sécurisés et uniques
- 📊 **Consultation des résultats** détaillés par étudiant
- 🚨 **Notifications en temps réel** des tentatives de fraude
- 📈 **Statistiques et analyses** des performances

### 👨‍🎓 Espace Étudiant

#### Quiz Officiels
- 🔐 **Accès sécurisé** via lien unique
- ⏱️ **Passage chronométré** avec limite de temps
- 🛡️ **Surveillance anti-triche** active :
  - Détection changement d'onglet
  - Blocage capture d'écran
  - Désactivation sélection/copie de texte
  - Compteur de violations
  - Soumission automatique en cas d'abus

#### Mode Entraînement
- 📚 **Upload de PDFs personnels**
- 🎯 **Génération de quiz** QCM/QCU personnalisés
- ✅ **Feedback immédiat** après chaque réponse
- 📖 **Explications détaillées** des corrections
- ♻️ **Entraînement illimité** sans restrictions

---

## 🏗️ Architecture

L'application suit le pattern **MVC (Model-View-Controller)** avec une architecture en couches :

```
┌─────────────────────────────────────────┐
│           Presentation Layer            │
│    (JSP, HTML, CSS, JavaScript)         │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│          Controller Layer               │
│         (Servlets, Filters)             │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│           Service Layer                 │
│       (Business Logic)                  │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│            DAO Layer                    │
│      (Data Access Objects)              │
└──────────────────┬──────────────────────┘
                   │
┌──────────────────▼──────────────────────┐
│         Database Layer                  │
│           (MySQL)                       │
└─────────────────────────────────────────┘
```

### Intégrations Externes

```
┌──────────────┐      ┌──────────────┐
│  Google      │◄─────┤  Application │
│  Gemini API  │      │              │
└──────────────┘      └──────────────┘
```

---

## 💻 Technologies Utilisées

### Backend
- **Java 17** - Langage principal
- **Jakarta EE 10** - Framework d'entreprise
- **Apache Tomcat 10.1** - Serveur d'application
- **MySQL 8.0** - Base de données relationnelle
- **JDBC** - Connectivité base de données
- **Servlets/JSP** - Composants web

### Frontend
- **HTML5** - Structure
- **CSS3** - Styles et animations
- **JavaScript (ES6+)** - Interactivité
- **Bootstrap 5** (optionnel) - Framework CSS

### Sécurité
- **JWT (JSON Web Tokens)** - Authentification stateless
- **BCrypt/SHA-256** - Hachage des mots de passe
- **2FA** - Authentification à deux facteurs (optionnel)

### IA & Traitement
- **Google Gemini API** - Génération de quiz
- **Apache PDFBox** - Extraction de texte PDF
- **Gson** - Parsing JSON

### Outils & Dépendances
- **Maven** - Gestion des dépendances
- **SLF4J + Logback** - Logging
- **JUnit 5** - Tests unitaires
- **Apache Commons** - Utilitaires

---

## 📋 Prérequis

Avant de commencer, assurez-vous d'avoir installé :

- ☕ **Java JDK 17+** - [Télécharger](https://www.oracle.com/java/technologies/downloads/)
- 🐱 **Apache Tomcat 10.1+** - [Télécharger](https://tomcat.apache.org/download-10.cgi)
- 🗄️ **MySQL 8.0+** - [Télécharger](https://dev.mysql.com/downloads/)
- 📦 **Maven 3.8+** - [Télécharger](https://maven.apache.org/download.cgi)
- 🔧 **Eclipse IDE** (ou IntelliJ IDEA) - [Télécharger](https://www.eclipse.org/downloads/)
- 🔑 **Clé API Google Gemini** - [Obtenir](https://makersuite.google.com/app/apikey)

---

## 🚀 Quick Start

<div align="center">

### ⚡ Déploiement en 5 minutes

</div>

```bash
# 1. Cloner le projet
git clone https://github.com/AbdellahRAISSOUNI/SmartQuizzApp.git
cd SmartQuizzApp

# 2. Configurer la base de données
mysql -u root -p -e "CREATE DATABASE smart_quiz_app;"
mysql -u root -p smart_quiz_app < SmartQuizApp/database/schema.sql

# 3. Configurer les propriétés
cp src/main/resources/database.properties.example src/main/resources/database.properties
cp src/main/resources/gemini.properties.example src/main/resources/gemini.properties

# 4. Compiler et déployer
cd SmartQuizApp
mvn clean package
cp target/smart-quiz-app.war $TOMCAT_HOME/webapps/

# 5. Démarrer Tomcat
$TOMCAT_HOME/bin/startup.sh
```

<div align="center">

🎉 **Application disponible sur** `http://localhost:8080/smart-quiz-app/`

</div>

---

## 📥 Installation Détaillée

### 1️⃣ Cloner le Dépôt

```bash
git clone https://github.com/AbdellahRAISSOUNI/SmartQuizzApp.git
cd SmartQuizzApp
```

### 2️⃣ Créer la Base de Données

```sql
-- Se connecter à MySQL
mysql -u root -p

-- Créer la base de données
CREATE DATABASE smart_quiz_app CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

-- Créer un utilisateur dédié (recommandé)
CREATE USER 'smartquiz'@'localhost' IDENTIFIED BY 'your_secure_password';
GRANT ALL PRIVILEGES ON smart_quiz_app.* TO 'smartquiz'@'localhost';
FLUSH PRIVILEGES;

-- Importer le schéma
USE smart_quiz_app;
SOURCE SmartQuizApp/database/schema.sql;
```

### 3️⃣ Configuration

#### A. Fichier `database.properties`

Créez le fichier `src/main/resources/database.properties` :

```properties
db.driver=com.mysql.cj.jdbc.Driver
db.url=jdbc:mysql://localhost:3306/smart_quiz_app?useSSL=false&serverTimezone=UTC
db.username=root
db.password=votre_mot_de_passe
```

#### B. Fichier `gemini.properties`

Créez le fichier `src/main/resources/gemini.properties` :

```properties
gemini.api.key=VOTRE_CLE_API_GEMINI
gemini.api.url=https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent
gemini.model=gemini-pro
gemini.temperature=0.7
gemini.max.tokens=2048
```

### 4️⃣ Compiler le Projet

#### Avec Maven :

```bash
mvn clean install
```

#### Avec Eclipse :

1. Importer le projet : `File > Import > Existing Maven Project`
2. Configurer Tomcat : `Window > Preferences > Server > Runtime Environments`
3. Ajouter le projet au serveur : Clic droit sur le serveur > `Add and Remove...`

### 5️⃣ Déployer l'Application

#### Avec Maven :

```bash
mvn tomcat7:deploy
```

#### Avec Eclipse :

1. Clic droit sur le projet > `Run As > Run on Server`
2. Sélectionner Tomcat 10.1
3. Cliquer sur `Finish`

### 6️⃣ Accéder à l'Application

Ouvrez votre navigateur et accédez à :

```
http://localhost:8080/smart-quiz-app/
```

### 7️⃣ Comptes de Test

| Rôle | Email | Mot de passe | Description |
|------|-------|--------------|-------------|
| **Professeur** | `prof@smartquiz.com` | `professor123` | Accès complet création/gestion |
| **Étudiant** | `student@smartquiz.com` | `student123` | Mode entraînement |
| **Admin** | `admin@smartquiz.com` | `admin123` | Administration système |

---

## 🐳 Déploiement Docker (Recommandé)

### Option 1: Docker Compose (Plus Simple)

```yaml
# docker-compose.yml
version: '3.8'
services:
  mysql:
    image: mysql:8.0
    environment:
      MYSQL_ROOT_PASSWORD: rootpassword
      MYSQL_DATABASE: smart_quiz_app
      MYSQL_USER: smartquiz
      MYSQL_PASSWORD: smartquiz123
    ports:
      - "3306:3306"
    volumes:
      - mysql_data:/var/lib/mysql
      - ./SmartQuizApp/database/schema.sql:/docker-entrypoint-initdb.d/schema.sql

  tomcat:
    image: tomcat:10.1-jdk17
    ports:
      - "8080:8080"
    volumes:
      - ./SmartQuizApp/target/smart-quiz-app.war:/usr/local/tomcat/webapps/smart-quiz-app.war
    depends_on:
      - mysql
    environment:
      - DB_HOST=mysql
      - DB_PORT=3306
      - DB_NAME=smart_quiz_app
      - DB_USER=smartquiz
      - DB_PASSWORD=smartquiz123

volumes:
  mysql_data:
```

```bash
# Démarrer les services
docker-compose up -d

# Vérifier les logs
docker-compose logs -f
```

### Option 2: Dockerfile Personnalisé

```dockerfile
# Dockerfile
FROM maven:3.9-openjdk-17 AS builder
WORKDIR /app
COPY SmartQuizApp/pom.xml .
COPY SmartQuizApp/src ./src
RUN mvn clean package -DskipTests

FROM tomcat:10.1-jdk17
COPY --from=builder /app/target/smart-quiz-app.war /usr/local/tomcat/webapps/
EXPOSE 8080
CMD ["catalina.sh", "run"]
```

```bash
# Construire l'image
docker build -t smartquiz:latest .

# Lancer le conteneur
docker run -d -p 8080:8080 --name smartquiz smartquiz:latest
```

---

## ⚙️ Configuration

### Variables d'Environnement (Optionnel)

Pour plus de sécurité, utilisez des variables d'environnement :

```bash
export DB_PASSWORD=votre_mot_de_passe
export GEMINI_API_KEY=votre_cle_api
export JWT_SECRET=votre_secret_jwt
```

### Configuration Tomcat

Éditez `conf/server.xml` pour ajuster les paramètres :

```xml
<Connector port="8080" protocol="HTTP/1.1"
           connectionTimeout="20000"
           maxThreads="200"
           redirectPort="8443" />
```

### Configuration de Sécurité

Dans `web.xml`, ajustez les paramètres de session :

```xml
<session-config>
    <session-timeout>30</session-timeout>
    <cookie-config>
        <http-only>true</http-only>
        <secure>true</secure> <!-- En production avec HTTPS -->
    </cookie-config>
</session-config>
```

---

## 📁 Structure du Projet

```
SmartQuizApp/
├── src/
│   ├── main/
│   │   ├── java/com/quiz/
│   │   │   ├── servlet/          # Servlets (Controllers)
│   │   │   │   ├── AuthController.java
│   │   │   │   ├── ProfessorController.java
│   │   │   │   ├── StudentController.java
│   │   │   │   └── QuizController.java
│   │   │   ├── model/               # Entités (Models)
│   │   │   │   ├── User.java
│   │   │   │   ├── Professor.java
│   │   │   │   ├── Student.java
│   │   │   │   ├── Quiz.java
│   │   │   │   ├── Question.java
│   │   │   │   ├── Option.java
│   │   │   │   ├── QuizAttempt.java
│   │   │   │   ├── StudentAnswer.java
│   │   │   │   ├── SecurityViolation.java
│   │   │   │   ├── RefreshToken.java
│   │   │   │   ├── QuizShareToken.java
│   │   │   │   └── Enumerations.java
│   │   │   ├── service/             # Services (Business Logic)
│   │   │   │   ├── AuthService.java
│   │   │   │   ├── QuizService.java
│   │   │   │   ├── ProfessorService.java
│   │   │   │   ├── StudentService.java
│   │   │   │   └── SecurityService.java
│   │   │   ├── dao/                 # Data Access Objects
│   │   │   │   ├── UserDAO.java
│   │   │   │   ├── QuizDAO.java
│   │   │   │   ├── QuestionDAO.java
│   │   │   │   └── QuizAttemptDAO.java
│   │   │   ├── util/                # Utilitaires
│   │   │   │   ├── DatabaseConnection.java
│   │   │   │   ├── PasswordUtil.java
│   │   │   │   └── ValidationUtil.java
│   │   │   ├── security/            # Sécurité & JWT
│   │   │   │   ├── JWTUtil.java
│   │   │   │   ├── AuthFilter.java
│   │   │   │   └── TwoFactorAuth.java
│   │   │   └── ai/                  # IA Integration
│   │   │       ├── GeminiService.java
│   │   │       ├── PDFProcessor.java
│   │   │       └── QuizGenerator.java
│   │   └── resources/
│   │       ├── database.properties
│   │       ├── gemini.properties
│   │       └── logback.xml
│   └── test/                        # Tests unitaires
│       └── java/com/quiz/
├── WebContent/
│   ├── WEB-INF/
│   │   ├── web.xml
│   │   └── lib/
│   ├── assets/
│   │   ├── css/
│   │   ├── js/
│   │   └── uploads/
│   ├── views/
│   │   ├── auth/
│   │   ├── professor/
│   │   └── student/
│   └── index.html
├── database/
│   └── schema.sql
├── docs/
│   ├── api/
│   ├── diagrams/
│   └── screenshots/
├── pom.xml
├── README.md
└── LICENSE
```

---

## 📖 Guide d'Utilisation

<div align="center">

### 🎯 Flux Utilisateur Complet

</div>

### 👨‍🏫 Interface Professeur

<details>
<summary><b>🚀 Démarrage Rapide Professeur</b></summary>

#### 1. **Connexion & Dashboard**
```
🌐 URL: http://localhost:8080/smart-quiz-app/login
📧 Email: prof@smartquiz.com
🔐 Mot de passe: professor123
```

#### 2. **Créer un Quiz (2 méthodes)**

**📄 Méthode 1: Depuis PDF (IA)**
1. Dashboard → **"Créer un Quiz"** → **"Avec PDF"**
2. 📤 Uploader votre PDF de cours
3. 🎚️ Sélectionner difficulté: `Facile` | `Moyen` | `Difficile`
4. 🤖 L'IA génère automatiquement les questions
5. ✅ Valider et sauvegarder

**✏️ Méthode 2: Création Manuelle**
1. Dashboard → **"Créer un Quiz"** → **"Manuel"**
2. ➕ Ajouter questions une par une
3. 🔘 Définir les options (QCM/QCU)
4. ✅ Marquer les bonnes réponses
5. 💾 Sauvegarder le quiz

#### 3. **Partager un Quiz**
1. **"Mes Quiz"** → Sélectionner un quiz
2. 🔗 Cliquer **"Partager"**
3. ⏰ Choisir durée d'expiration
4. 📋 Copier le token généré
5. 📤 Envoyer aux étudiants

#### 4. **Analyser les Résultats**
1. Quiz → **"Statistiques"**
2. 📊 Consulter graphiques interactifs
3. 📈 Analyser taux de réussite
4. 👥 Voir détails par étudiant
5. 📥 Exporter en CSV/Excel

</details>

### 👨‍🎓 Interface Étudiant

<details>
<summary><b>🎓 Guide Étudiant Complet</b></summary>

#### 1. **Rejoindre un Quiz Officiel**
```
🌐 URL: http://localhost:8080/smart-quiz-app/join-quiz
🎫 Token: [fourni par le professeur]
```

**Étapes:**
1. 🎫 Saisir le token du professeur
2. 📝 Remplir informations personnelles
3. ⏱️ Quiz chronométré démarre
4. 🛡️ Système anti-triche activé
5. 📊 Résultats instantanés

#### 2. **Mode Entraînement (Auto-apprentissage)**
```
🌐 URL: http://localhost:8080/smart-quiz-app/student/dashboard
📧 Compte: student@smartquiz.com
```

**Fonctionnalités:**
- 📚 Upload de vos propres PDFs
- 🎯 Génération quiz personnalisés
- ✅ Feedback immédiat après chaque réponse
- 📖 Explications détaillées des corrections
- ♻️ Tentatives illimitées
- 📈 Suivi de progression

</details>

---

## 🔌 API Documentation

<div align="center">

### 📡 Endpoints Principaux

</div>

<details>
<summary><b>🔍 API Reference Complète</b></summary>

### **Authentication**
```http
POST /api/auth/login
Content-Type: application/json

{
  "email": "prof@smartquiz.com",
  "password": "professor123"
}
```

### **Quiz Management**
```http
# Créer quiz depuis PDF
POST /professor/create-quiz/pdf
Content-Type: multipart/form-data

title: "Quiz Chapitre 1"
difficulty: "MEDIUM"
file: [PDF_FILE]

# Lister les quiz
GET /professor/quizzes?page=1&search=java

# Partager un quiz
POST /professor/share-quiz
Content-Type: application/json

{
  "quizId": 123,
  "expirationDays": 7
}
```

### **Student Operations**
```http
# Rejoindre quiz
POST /join-quiz
Content-Type: application/json

{
  "token": "abc123-def456",
  "firstName": "Jean",
  "lastName": "Dupont",
  "email": "jean@email.com"
}

# Soumettre réponses
POST /take-quiz/submit
Content-Type: application/json

{
  "attemptId": 456,
  "answers": [
    {"questionId": 1, "selectedOptions": [2]},
    {"questionId": 2, "selectedOptions": [1, 3]}
  ]
}
```

### **Analytics & Export**
```http
# Statistiques quiz
GET /professor/quiz/123/stats

# Export CSV
GET /professor/quiz/123/export
Accept: text/csv
```

</details>

---

## 🧪 Tests & Validation

<div align="center">

### ✅ Checklist de Tests

</div>

<details>
<summary><b>🔬 Scénarios de Test Complets</b></summary>

### **Tests Fonctionnels**

#### ✅ **Test 1: Création Quiz PDF**
```bash
# Objectif: Vérifier génération IA
1. Login professeur → Dashboard
2. "Créer Quiz" → "Avec PDF"
3. Upload PDF (>1MB, <10MB)
4. Sélectionner "Moyen"
5. ✅ Vérifier: Questions générées automatiquement
6. ✅ Vérifier: Options multiples par question
7. ✅ Vérifier: Sauvegarde en base de données
```

#### ✅ **Test 2: Partage & Accès Étudiant**
```bash
# Objectif: Workflow complet prof→étudiant
1. Professeur: Créer quiz → Partager
2. Copier token généré
3. Étudiant: /join-quiz → Saisir token
4. ✅ Vérifier: Accès autorisé
5. ✅ Vérifier: Timer fonctionne
6. ✅ Vérifier: Anti-triche actif
7. Soumettre réponses
8. ✅ Vérifier: Score calculé correctement
```

#### ✅ **Test 3: Analytics & Export**
```bash
# Objectif: Données et visualisation
1. Plusieurs étudiants passent le quiz
2. Professeur: Quiz → "Statistiques"
3. ✅ Vérifier: Graphiques Chart.js
4. ✅ Vérifier: Calculs moyennes/taux
5. "Exporter CSV"
6. ✅ Vérifier: Fichier téléchargé
7. ✅ Vérifier: Données complètes
```

### **Tests de Sécurité**

#### 🛡️ **Anti-Triche**
- Changement d'onglet → Violation détectée
- Tentative copie/coller → Bloquée
- Capture d'écran → Désactivée
- Rechargement page → Tentative sauvegardée

#### 🔐 **Authentification**
- JWT expiration → Redirection login
- Accès non autorisé → 403 Forbidden
- Token quiz invalide → Erreur explicite

</details>

---



### Codes de Réponse HTTP

| Code | Description |
|------|-------------|
| 200 | Succès |
| 201 | Créé avec succès |
| 400 | Requête invalide |
| 401 | Non autorisé |
| 403 | Accès interdit |
| 404 | Ressource non trouvée |
| 500 | Erreur serveur |

---

## 🎨 Design Patterns

L'application utilise plusieurs design patterns GoF :

### 1. Singleton

```java
public class DatabaseConnection {
    private static DatabaseConnection instance;
    
    private DatabaseConnection() {}
    
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }
}
```

### 2. Factory

```java
public class QuestionFactory {
    public static Question createQuestion(QuestionType type) {
        return switch (type) {
            case QCM -> new MultipleChoiceQuestion();
            case QCU -> new SingleChoiceQuestion();
            default -> throw new IllegalArgumentException();
        };
    }
}
```

### 3. Strategy

```java
public interface QuizGenerationStrategy {
    List<Question> generateQuestions(String content, DifficultyLevel level);
}

public class EasyQuizStrategy implements QuizGenerationStrategy {
    @Override
    public List<Question> generateQuestions(String content, DifficultyLevel level) {
        // Logique pour quiz facile
    }
}
```

### 4. Observer (pour notifications)

```java
public interface QuizObserver {
    void onQuizCompleted(QuizAttempt attempt);
    void onViolationDetected(SecurityViolation violation);
}
```

---

## 🤝 Contribution

<div align="center">

### 💡 Contribuer au Projet

</div>

Nous accueillons toutes les contributions ! Voici comment vous pouvez aider :

<details>
<summary><b>🚀 Guide de Contribution</b></summary>

### **Types de Contributions**
- 🐛 **Bug Reports** - Signaler des problèmes
- ✨ **Feature Requests** - Proposer de nouvelles fonctionnalités  
- 📖 **Documentation** - Améliorer la documentation
- 🔧 **Code** - Corrections et améliorations
- 🎨 **UI/UX** - Améliorations d'interface
- 🌍 **Traductions** - Support multilingue

### **Workflow de Contribution**

```bash
# 1. Fork le projet
git clone https://github.com/AbdellahRAISSOUNI/SmartQuizzApp.git
cd SmartQuizzApp

# 2. Créer une branche feature
git checkout -b feature/nouvelle-fonctionnalite

# 3. Faire vos modifications
# ... développement ...

# 4. Tester vos changements
mvn clean test
mvn clean package

# 5. Commit avec message descriptif
git commit -m "feat: ajouter système de notifications en temps réel"

# 6. Push et créer Pull Request
git push origin feature/nouvelle-fonctionnalite
```

### **Standards de Code**
- ✅ **Java 17+** avec conventions Oracle
- ✅ **Tests unitaires** obligatoires (JUnit 5)
- ✅ **Documentation** JavaDoc pour APIs publiques
- ✅ **Sécurité** validation des entrées utilisateur
- ✅ **Performance** optimisation requêtes SQL

### **Issues & Discussions**
- 🐛 [Signaler un Bug](https://github.com/AbdellahRAISSOUNI/SmartQuizzApp/issues/new?template=bug_report.md)
- ✨ [Demander une Feature](https://github.com/AbdellahRAISSOUNI/SmartQuizzApp/issues/new?template=feature_request.md)
- 💬 [Discussions](https://github.com/AbdellahRAISSOUNI/SmartQuizzApp/discussions)

</details>

---

## 📄 Licence

Ce projet est sous licence **MIT** - voir le fichier [LICENSE](LICENSE) pour plus de détails.

```
MIT License

Copyright (c) 2024 Smart Quiz Team

Permission is hereby granted, free of charge, to any person obtaining a copy
of this software and associated documentation files (the "Software"), to deal
in the Software without restriction, including without limitation the rights
to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
copies of the Software, and to permit persons to whom the Software is
furnished to do so, subject to the following conditions:

The above copyright notice and this permission notice shall be included in all
copies or substantial portions of the Software.
```

---

## 🙏 Remerciements

<div align="center">

### 💝 Crédits & Inspirations

</div>

- 🤖 **Google Gemini API** - Génération intelligente de contenu
- 📊 **Chart.js** - Graphiques interactifs magnifiques
- 🎨 **Bootstrap** - Framework CSS responsive
- ☕ **Jakarta EE** - Plateforme d'entreprise robuste
- 🗄️ **MySQL** - Base de données fiable
- 🐳 **Docker** - Conteneurisation simplifiée

### **Équipe de Développement**

| Rôle | Contributeur | Contact |
|------|-------------|---------|
| **Lead Developer** | Abdellah RAISSOUNI | [@AbdellahRAISSOUNI](https://github.com/AbdellahRAISSOUNI) |
| **Backend Architect** | Smart Quiz Team | [team@smartquiz.dev](mailto:team@smartquiz.dev) |
| **UI/UX Designer** | Community | [Contribuer](#-contribution) |

---

<div align="center">

### ⭐ Si ce projet vous a aidé, n'hésitez pas à lui donner une étoile !

[![GitHub stars](https://img.shields.io/github/stars/AbdellahRAISSOUNI/SmartQuizzApp?style=social)](https://github.com/AbdellahRAISSOUNI/SmartQuizzApp/stargazers)
[![GitHub forks](https://img.shields.io/github/forks/AbdellahRAISSOUNI/SmartQuizzApp?style=social)](https://github.com/AbdellahRAISSOUNI/SmartQuizzApp/network/members)
[![GitHub issues](https://img.shields.io/github/issues/AbdellahRAISSOUNI/SmartQuizzApp)](https://github.com/AbdellahRAISSOUNI/SmartQuizzApp/issues)

**Fait avec ❤️ par l'équipe Smart Quiz**

[⬆ Retour en haut](#-smart-quiz-application)

</div>
