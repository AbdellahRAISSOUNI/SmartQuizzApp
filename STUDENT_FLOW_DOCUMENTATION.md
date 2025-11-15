# Smart Quiz - Student Flow Complete Documentation

## Project Overview
Smart Quiz is a JEE web application for creating and taking quizzes with AI-powered question generation using Google Gemini API. The system supports two main user roles: **Professors** and **Students**.

---

## Architecture Summary

### Technology Stack
- **Backend**: Java EE (JEE) with Jakarta Servlet
- **Database**: MySQL with JDBC
- **Frontend**: JSP with inline CSS/JavaScript
- **AI Integration**: Google Gemini API for quiz generation
- **PDF Processing**: Apache PDFBox
- **Security**: JWT tokens, password hashing (BCrypt)
- **Build Tool**: Maven

### Color Palette
- **Primary Gradient**: `#2C3E50` → `#3498DB` (Dark Blue to Light Blue)
- **Secondary (Success)**: `#2ECC71` (Green)
- **Accent (Warning/Orange)**: `#E67E22` (Orange)
- **Text Dark**: `#2C3E50`
- **Text Light**: `#7F8C8D`
- **Background**: `#F8F9FA`

---

## Student-Side Complete Flow

### 1. Student Dashboard (`/student/dashboard`)

**Servlet**: `StudentDashboardServlet.java`  
**View**: `student-dashboard.jsp`

#### Features:
1. **Two Main Modes**:
   - **Training Mode**: Students upload their own PDFs to generate practice quizzes
   - **Official Quiz Mode**: Students join quizzes created by professors using access codes

2. **Statistics Display**:
   - Total quizzes taken
   - Average score percentage
   - Number of passed quizzes
   - Training quizzes completed

#### Data Flow:
```
Session → studentId → QuizAttemptDAO.findByStudentId()
    ↓
Calculate Statistics:
- totalQuizzes: attempts.size()
- completedQuizzes: filter by status.isCompleted()
- averageScore: average of percentages
- passedQuizzes: count where percentage >= 50%
    ↓
Forward to student-dashboard.jsp
```

---

### 2. Training Mode Flow

#### 2.1 Generate Training Quiz
**Endpoint**: `POST /api/training/generate`  
**Servlet**: `TrainingServlet.java`  
**Service**: `TrainingQuizService.java`

**Process**:
1. Student uploads PDF file
2. Selects parameters:
   - Number of questions (1-50)
   - Question type (QCM/QCU)
   - Difficulty level (EASY/MEDIUM/HARD)
3. System extracts text from PDF using PDFBox
4. Sends text to Google Gemini API
5. AI generates questions with multiple choice options
6. Questions saved to database with `quizType = TRAINING`
7. Quiz ID returned to student

**API Request**:
```http
POST /api/training/generate
Authorization: Bearer <JWT_TOKEN>
Content-Type: multipart/form-data

file: <PDF_FILE>
numberOfQuestions: 10
questionType: QCM
difficultyLevel: MEDIUM
```

**Response**:
```json
{
  "success": true,
  "message": "Quiz généré avec succès",
  "quizId": 123
}
```

#### 2.2 Start Training Attempt
**Endpoint**: `POST /api/training/start`

**Process**:
1. Creates QuizAttempt with status = IN_PROGRESS
2. Returns attemptId
3. Student redirected to quiz taking page

#### 2.3 Record Answers
**Endpoint**: `POST /api/training/answer`

**Request**:
```json
{
  "attemptId": 456,
  "questionId": 789,
  "selectedOptionId": 101
}
```

#### 2.4 Submit & Get Feedback
**Endpoint**: `POST /api/training/submit`

**Process**:
1. Evaluates all answers
2. Calculates score
3. Generates detailed feedback with explanations
4. Updates attempt status to COMPLETED
5. Returns score and feedback

**Training Features**:
- ✅ Immediate feedback after submission
- ✅ Detailed explanations for correct/incorrect answers
- ✅ No time limit
- ✅ No anti-cheating measures
- ✅ Can retake unlimited times

---

### 3. Official Quiz Flow

#### 3.1 Join Quiz (`/join-quiz`)

**Servlet**: `JoinQuizServlet.java`  
**View**: `join-quiz.jsp`

**GET /join-quiz?token=XXX**:
1. Professor shares quiz link with token
2. System validates token exists and not expired
3. Loads quiz information
4. Shows join form

**Form Fields**:
- First Name
- Last Name
- Email
- Student ID

**POST /join-quiz**:
1. Validates all fields required
2. Checks if student exists by email
3. If new student:
   - Creates temporary student account
   - Username = email prefix
   - Temporary password generated
4. Initializes QuizAttempt with:
   - quizId from token
   - studentId
   - startTime = now
   - status = IN_PROGRESS
   - score = 0
   - maxScore = sum of question points
5. Stores attemptId in session
6. Redirects to `/take-quiz?attemptId=X`

#### 3.2 Take Quiz (`/take-quiz`)

**Servlet**: `TakeQuizServlet.java`  
**View**: `take-quiz.jsp`

**GET /take-quiz?attemptId=X**:
1. Validates attemptId exists
2. Checks attempt status is IN_PROGRESS
3. Loads quiz with all questions and options
4. Displays quiz interface

**Quiz Interface Features**:

**Header Section**:
- Quiz title and description
- Timer (countdown with warning at 5 minutes)
- Question progress (Question X of Y)
- Violation counter (0/3)

**Question Display**:
- One question at a time
- Question number badge
- Question text with points
- Multiple choice options (radio for QCU, checkbox for QCM)
- Navigation buttons (Previous/Next/Submit)

**Anti-Cheating Measures**:
```javascript
// Tab Change Detection
document.addEventListener('visibilitychange', function() {
    if (document.hidden) {
        recordViolation('TAB_SWITCH');
    }
});

// Copy/Paste Prevention
document.addEventListener('copy', function(e) {
    e.preventDefault();
    recordViolation('COPY_ATTEMPT');
});

// Right-Click Prevention
document.addEventListener('contextmenu', function(e) {
    e.preventDefault();
});

// Screenshot Detection (DevTools open)
setInterval(checkDevTools, 1000);
```

**Violation Tracking**:
- Each violation sent to `/api/security-violation/record`
- After 3 violations:
  - Quiz automatically submitted
  - Status changed to TERMINATED
  - Score calculated from answered questions only

**Timer Behavior**:
- Counts down from quiz.timeLimit minutes
- Shows warning at 5 minutes (orange color + pulse animation)
- At 0:
  - Auto-submit quiz
  - Status changed to EXPIRED
  - Redirect to results

#### 3.3 Submit Quiz

**JavaScript AJAX Call**:
```javascript
fetch('/quiz-attempt/submit', {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ attemptId: ATTEMPT_ID })
})
```

**Servlet**: `QuizAttemptServlet.java`  
**Endpoint**: `POST /quiz-attempt/submit`

**Process**:
1. Validates attemptId
2. Calls `QuizAttemptService.finalizeAttempt()`
   - Sets endTime = now
   - Calculates score from StudentAnswer table
   - Updates attempt status to COMPLETED
3. Generates QuizResult object
4. Clears session data
5. Returns score and redirect URL

#### 3.4 View Results (`/quiz-results`)

**View**: `result-quiz.jsp`

**Display Components**:

**Score Summary**:
- Large circular score display
- Percentage with color coding:
  - Green gradient if passed (≥50%)
  - Red gradient if failed (<50%)
- Status badge (COMPLETED/EXPIRED/TERMINATED)

**Statistics Grid**:
- Total questions
- Correct answers
- Incorrect answers
- Duration in minutes

**Detailed Review**:
For each question:
- Question text
- All options with indicators:
  - ✅ Correct option (green background)
  - ❌ Student's incorrect selection (red background)
  - ○ Unselected options (gray)
- "(Votre réponse)" label on selected option
- "(Réponse correcte)" label on correct option

**Actions**:
- Return to Dashboard button
- Print Results button

---

## Database Schema (Relevant Tables)

### Core Tables

#### User
```sql
CREATE TABLE User (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(255) UNIQUE NOT NULL,
    email VARCHAR(255) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    firstName VARCHAR(255),
    lastName VARCHAR(255),
    roleId INT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### Student (extends User)
```sql
CREATE TABLE Student (
    userId BIGINT PRIMARY KEY,
    studentId VARCHAR(255) UNIQUE,
    level VARCHAR(50),
    FOREIGN KEY (userId) REFERENCES User(id)
);
```

#### Professor (extends User)
```sql
CREATE TABLE Professor (
    userId BIGINT PRIMARY KEY,
    institution VARCHAR(255),
    department VARCHAR(255),
    FOREIGN KEY (userId) REFERENCES User(id)
);
```

#### Quiz
```sql
CREATE TABLE Quiz (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    title VARCHAR(255) NOT NULL,
    description TEXT,
    difficultyLevelId INT,
    timeLimit INT,  -- in minutes
    quizTypeId INT,  -- 1=TRAINING, 2=OFFICIAL
    isActive BOOLEAN DEFAULT TRUE,
    ownerId BIGINT,  -- Professor ID
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
```

#### Question
```sql
CREATE TABLE Question (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quizId BIGINT,
    text TEXT NOT NULL,
    questionTypeId INT,  -- 1=QCM, 2=QCU
    points INT DEFAULT 1,
    `order` INT,
    createdAt TIMESTAMP,
    updatedAt TIMESTAMP,
    FOREIGN KEY (quizId) REFERENCES Quiz(id) ON DELETE CASCADE
);
```

#### Option
```sql
CREATE TABLE `Option` (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    questionId BIGINT,
    text TEXT NOT NULL,
    isCorrect BOOLEAN DEFAULT FALSE,
    createdAt TIMESTAMP,
    updatedAt TIMESTAMP,
    FOREIGN KEY (questionId) REFERENCES Question(id) ON DELETE CASCADE
);
```

#### QuizAttempt
```sql
CREATE TABLE QuizAttempt (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quizId BIGINT,
    studentId BIGINT,
    startTime TIMESTAMP,
    endTime TIMESTAMP,
    score INT DEFAULT 0,
    maxScore INT,
    attemptStatusId INT,  -- 1=IN_PROGRESS, 2=COMPLETED, 3=EXPIRED, 4=TERMINATED
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updatedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (quizId) REFERENCES Quiz(id),
    FOREIGN KEY (studentId) REFERENCES Student(userId)
);
```

#### StudentAnswer
```sql
CREATE TABLE StudentAnswer (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    attemptId BIGINT,
    questionId BIGINT,
    selectedOptionId BIGINT,
    isCorrect BOOLEAN,
    createdAt TIMESTAMP,
    updatedAt TIMESTAMP,
    FOREIGN KEY (attemptId) REFERENCES QuizAttempt(id) ON DELETE CASCADE,
    FOREIGN KEY (questionId) REFERENCES Question(id),
    FOREIGN KEY (selectedOptionId) REFERENCES `Option`(id)
);
```

#### QuizShareToken
```sql
CREATE TABLE QuizShareToken (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quizId BIGINT,
    token VARCHAR(255) UNIQUE NOT NULL,
    expiresAt TIMESTAMP,
    maxUses INT DEFAULT -1,  -- -1 = unlimited
    currentUses INT DEFAULT 0,
    createdBy BIGINT,
    createdAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (quizId) REFERENCES Quiz(id) ON DELETE CASCADE
);
```

#### SecurityViolation
```sql
CREATE TABLE SecurityViolation (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    quizAttemptId BIGINT,
    violationType VARCHAR(50),  -- TAB_SWITCH, COPY_ATTEMPT, DEVTOOLS_OPEN, etc.
    detectedAt TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (quizAttemptId) REFERENCES QuizAttempt(id)
);
```

### Enum Tables

#### QuizType
- 1: TRAINING
- 2: OFFICIAL

#### QuestionType
- 1: QCM (Multiple Choice - Multiple Answers)
- 2: QCU (Multiple Choice - Single Answer)

#### DifficultyLevel
- 1: EASY
- 2: MEDIUM
- 3: HARD

#### AttemptStatus
- 1: IN_PROGRESS
- 2: COMPLETED
- 3: EXPIRED (time ran out)
- 4: TERMINATED (security violations)

---

## Services Layer

### QuizAttemptService
**Methods**:
- `initializeAttempt(quizId, studentId)`: Creates new attempt
- `getAttempt(attemptId)`: Retrieves attempt
- `saveAnswer(attemptId, questionId, optionId)`: Saves student answer
- `finalizeAttempt(attemptId)`: Calculates score and completes
- `expireAttempt(attemptId)`: Auto-expire on timeout
- `terminateAttempt(attemptId)`: Terminate on violations
- `getAttemptResults(attemptId)`: Returns QuizResult with full details

### TrainingQuizService
**Methods**:
- `generateTrainingQuizFromPDF(fileContent, fileName, studentId, numQuestions, type, difficulty)`: AI generation
- `startTrainingAttempt(quizId, studentId)`: Starts training
- `recordAnswer(attemptId, questionId, selectedOptionId)`: Records answer
- `evaluateAttempt(attemptId)`: Calculates score
- `generateDetailedFeedback(attemptId)`: Returns explanations
- `getStudentTrainingQuizzes(studentId)`: Lists student's quizzes
- `getAllTrainingQuizzes()`: Lists all training quizzes

### GeminiApiService
**Methods**:
- `generateQuestionsFromText(text, numQuestions, questionType, difficulty)`: Calls Gemini API
- Response format includes questions with options and correct answer markers

---

## Security Features

### Authentication
- JWT tokens for API endpoints
- Session-based auth for web pages
- Password hashing with BCrypt

### Anti-Cheating for Official Quizzes
1. **Tab switching detection** - records violation
2. **Copy/Paste prevention** - blocks and records
3. **Right-click disabled** - prevents context menu
4. **DevTools detection** - checks for debugging tools
5. **Screenshot prevention** - user-select: none
6. **Time limit enforcement** - auto-submit on expiry
7. **Violation limit** - 3 strikes = termination

### Security Violation Flow
```
Violation Detected (JavaScript)
    ↓
POST /api/security-violation/record
    ↓
SecurityViolationDAO.create()
    ↓
Count violations for attempt
    ↓
If count >= 3:
    - POST /quiz-attempt/terminate
    - Set status = TERMINATED
    - Auto-submit quiz
    - Redirect to results
```

---

## Key Differences: Training vs Official Quizzes

| Feature | Training Mode | Official Mode |
|---------|--------------|---------------|
| **Creation** | Student uploads PDF | Professor creates |
| **Access** | Personal library | Share token/code |
| **Time Limit** | None | Enforced |
| **Anti-Cheating** | Disabled | Fully enabled |
| **Feedback** | Immediate & detailed | Only final score |
| **Retakes** | Unlimited | Professor decides |
| **Purpose** | Practice & learning | Assessment |
| **AI Usage** | Always (Gemini) | Optional |

---

## Frontend Pages Summary

### Student Pages
1. **student-dashboard.jsp** - Main dashboard with two modes
2. **join-quiz.jsp** - Form to join official quiz
3. **take-quiz.jsp** - Quiz interface with anti-cheating
4. **result-quiz.jsp** - Detailed results with review

### Shared Pages
1. **index.jsp** - Landing page (just created)
2. **login.jsp** - Login form

---

## API Endpoints Summary

### Quiz Attempt API (`/quiz-attempt/*`)
- `POST /quiz-attempt/start` - Start attempt
- `POST /quiz-attempt/save-answer` - Save answer
- `POST /quiz-attempt/submit` - Submit quiz
- `POST /quiz-attempt/expire` - Auto-expire
- `POST /quiz-attempt/terminate` - Terminate for violations
- `GET /quiz-attempt/results?attemptId=X` - Get results

### Training API (`/api/training/*`)
- `POST /api/training/generate` - Generate from PDF
- `POST /api/training/start` - Start training attempt
- `POST /api/training/answer` - Record answer
- `POST /api/training/submit` - Submit & get feedback
- `GET /api/training/feedback?attemptId=X` - Get feedback
- `GET /api/training/quizzes?filter=personal` - List quizzes

### Security API
- `POST /api/security-violation/record` - Record violation

---

## Missing Professor Features (To Be Implemented)

Based on the existing student flow, the professor side needs:

1. **Quiz Creation Pages**:
   - Upload PDF to generate quiz
   - Manual quiz creation form
   - Edit existing quiz
   - Preview quiz

2. **Quiz Management**:
   - List all quizzes
   - View quiz details
   - Edit/Delete quiz
   - Activate/Deactivate quiz

3. **Sharing & Distribution**:
   - Generate share tokens
   - Set token expiration
   - Limit number of uses
   - Copy shareable link

4. **Results & Analytics**:
   - View all attempts for a quiz
   - Student-by-student results
   - Statistics dashboard
   - Export results (CSV/PDF)
   - Grade distribution charts

5. **Security Monitoring**:
   - View security violations
   - Review suspicious attempts
   - Ban/Flag students

---

## Notes for Professor Implementation

1. **Reuse existing components**:
   - Same color palette
   - Similar card layouts
   - Consistent navigation

2. **Key servlets needed**:
   - `CreateQuizServlet` - Quiz creation flow
   - `ManageQuizServlet` - CRUD operations
   - `ShareQuizServlet` - Token generation
   - `ViewResultsServlet` - Analytics
   - `ProfessorDashboardServlet` - Already exists!

3. **Additional DAOs needed**:
   - `QuizShareTokenDAO` - Already exists
   - `ProfessorDAO` - May need to create
   - Enhanced `QuizDAO` methods for professor-specific queries

4. **Services to enhance**:
   - `GeminiApiService` - Already available
   - `PDFProcessingService` - Already available
   - New: `QuizAnalyticsService` for statistics

---

## End of Documentation

