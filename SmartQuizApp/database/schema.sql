-- Création de la base de données
CREATE DATABASE IF NOT EXISTS `smart_quiz_app`;
USE `smart_quiz_app`;

-- Table pour les rôles des utilisateurs
CREATE TABLE `UserRole` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `roleName` VARCHAR(50) NOT NULL UNIQUE
);

-- Insertion des rôles prédéfinis
INSERT INTO `UserRole` (`roleName`) VALUES ('PROFESSOR'), ('STUDENT');

-- Table abstraite pour les utilisateurs (conceptuelle, en MySQL on gère l'héritage avec une clé étrangère vers le rôle spécifique)
CREATE TABLE `User` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `username` VARCHAR(255) NOT NULL UNIQUE,
    `email` VARCHAR(255) NOT NULL UNIQUE,
    `password` VARCHAR(255) NOT NULL, -- Stocker les mots de passe hachés
    `firstName` VARCHAR(255),
    `lastName` VARCHAR(255),
    `roleId` INT NOT NULL,
    `twoFactorEnabled` BOOLEAN DEFAULT FALSE, -- Ajout pour la 2FA optionnelle
    `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updatedAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`roleId`) REFERENCES `UserRole`(`id`)
);

-- Table pour les professeurs
CREATE TABLE `Professor` (
    `userId` BIGINT PRIMARY KEY,
    `institution` VARCHAR(255),
    `department` VARCHAR(255),
    FOREIGN KEY (`userId`) REFERENCES `User`(`id`) ON DELETE CASCADE
);

-- Table pour les étudiants
CREATE TABLE `Student` (
    `userId` BIGINT PRIMARY KEY,
    `studentId` VARCHAR(255) UNIQUE, -- Identifiant étudiant (ex: numéro d'inscription)
    `level` VARCHAR(255),
    FOREIGN KEY (`userId`) REFERENCES `User`(`id`) ON DELETE CASCADE
);

-- Table pour les niveaux de difficulté
CREATE TABLE `DifficultyLevel` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `levelName` VARCHAR(50) NOT NULL UNIQUE
);

-- Insertion des niveaux de difficulté
INSERT INTO `DifficultyLevel` (`levelName`) VALUES ('EASY'), ('MEDIUM'), ('HARD');

-- Table pour les types de quiz
CREATE TABLE `QuizType` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `typeName` VARCHAR(50) NOT NULL UNIQUE
);

-- Insertion des types de quiz
INSERT INTO `QuizType` (`typeName`) VALUES ('OFFICIAL'), ('TRAINING');

-- Table pour les quiz
CREATE TABLE `Quiz` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `title` VARCHAR(255) NOT NULL,
    `description` TEXT,
    `difficultyLevelId` INT NOT NULL,
    `timeLimit` INT, -- en minutes
    `quizTypeId` INT NOT NULL,
    `isActive` BOOLEAN DEFAULT TRUE, -- Pour activer/désactiver un quiz
    `ownerId` BIGINT NOT NULL, -- Référence au professeur qui a créé le quiz
    `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updatedAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`difficultyLevelId`) REFERENCES `DifficultyLevel`(`id`),
    FOREIGN KEY (`quizTypeId`) REFERENCES `QuizType`(`id`),
    FOREIGN KEY (`ownerId`) REFERENCES `Professor`(`userId`) ON DELETE CASCADE
);

-- Table pour les types de question
CREATE TABLE `QuestionType` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `typeName` VARCHAR(50) NOT NULL UNIQUE
);

-- Insertion des types de question
INSERT INTO `QuestionType` (`typeName`) VALUES ('QCM'), ('QCU');

-- Table pour les questions
CREATE TABLE `Question` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `quizId` BIGINT NOT NULL,
    `text` TEXT NOT NULL,
    `questionTypeId` INT NOT NULL,
    `points` INT DEFAULT 1,
    `order` INT NOT NULL, -- Ordre d'affichage de la question dans le quiz
    `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updatedAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`quizId`) REFERENCES `Quiz`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`questionTypeId`) REFERENCES `QuestionType`(`id`),
    UNIQUE (`quizId`, `order`) -- Assure un ordre unique par quiz
);

-- Table pour les options de réponse d'une question
CREATE TABLE `Option` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `questionId` BIGINT NOT NULL,
    `text` TEXT NOT NULL,
    `isCorrect` BOOLEAN DEFAULT FALSE,
    `order` INT NOT NULL, -- Ordre d'affichage de l'option
    FOREIGN KEY (`questionId`) REFERENCES `Question`(`id`) ON DELETE CASCADE,
    UNIQUE (`questionId`, `order`) -- Assure un ordre unique par question
);

-- Table pour les statuts de tentative de quiz
CREATE TABLE `AttemptStatus` (
    `id` INT PRIMARY KEY AUTO_INCREMENT,
    `statusName` VARCHAR(50) NOT NULL UNIQUE
);

-- Insertion des statuts de tentative
INSERT INTO `AttemptStatus` (`statusName`) VALUES ('IN_PROGRESS'), ('COMPLETED'), ('EXPIRED'), ('TERMINATED');

-- Table pour les tentatives de quiz des étudiants
CREATE TABLE `QuizAttempt` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `quizId` BIGINT NOT NULL,
    `studentId` BIGINT NOT NULL,
    `startTime` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `endTime` TIMESTAMP NULL,
    `score` INT DEFAULT 0,
    `maxScore` INT DEFAULT 0, -- Score total possible du quiz
    `attemptStatusId` INT NOT NULL,
    `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updatedAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`quizId`) REFERENCES `Quiz`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`studentId`) REFERENCES `Student`(`userId`) ON DELETE CASCADE,
    FOREIGN KEY (`attemptStatusId`) REFERENCES `AttemptStatus`(`id`)
);

-- Table pour les réponses des étudiants aux questions
CREATE TABLE `StudentAnswer` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `quizAttemptId` BIGINT NOT NULL,
    `questionId` BIGINT NOT NULL,
    `selectedOptionId` BIGINT, -- L'ID de l'option choisie par l'étudiant
    `isCorrect` BOOLEAN, -- Pourrait être calculé, mais utile pour un accès rapide
    `answeredAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`quizAttemptId`) REFERENCES `QuizAttempt`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`questionId`) REFERENCES `Question`(`id`) ON DELETE CASCADE,
    FOREIGN KEY (`selectedOptionId`) REFERENCES `Option`(`id`) ON DELETE SET NULL, -- Si une option est supprimée, la réponse peut être conservée mais l'option sera nulle
    UNIQUE (`quizAttemptId`, `questionId`) -- Un étudiant ne peut répondre qu'une fois à une question dans une tentative
);

-- Table pour les violations de sécurité
CREATE TABLE `SecurityViolation` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `quizAttemptId` BIGINT NOT NULL,
    `eventType` VARCHAR(255) NOT NULL, -- Ex: 'TAB_CHANGE', 'SCREENSHOT', 'TEXT_SELECTION'
    `timestamp` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `description` TEXT,
    FOREIGN KEY (`quizAttemptId`) REFERENCES `QuizAttempt`(`id`) ON DELETE CASCADE
);

-- Table pour les jetons de rafraîchissement (pour la gestion des sessions JWT)
CREATE TABLE `RefreshToken` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `userId` BIGINT NOT NULL,
    `token` VARCHAR(255) NOT NULL UNIQUE,
    `expiryDate` TIMESTAMP NOT NULL,
    `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`userId`) REFERENCES `User`(`id`) ON DELETE CASCADE
);

-- Table pour les tokens de partage de quiz (pour les liens sécurisés)
CREATE TABLE `QuizShareToken` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `quizId` BIGINT NOT NULL,
    `token` VARCHAR(255) NOT NULL UNIQUE,
    `expiryDate` TIMESTAMP NULL, -- Peut être null si le lien est permanent
    `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (`quizId`) REFERENCES `Quiz`(`id`) ON DELETE CASCADE
);

-- ============================================
-- Question Bank Schema
-- Tables for storing reusable questions across quizzes
-- ============================================

-- Table pour stocker les questions dans la banque de questions (questions réutilisables)
CREATE TABLE IF NOT EXISTS `QuestionBank` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `ownerId` BIGINT NOT NULL, -- Référence au professeur qui a créé la question
    `text` TEXT NOT NULL,
    `questionTypeId` INT NOT NULL,
    `points` INT DEFAULT 1,
    `createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    `updatedAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (`ownerId`) REFERENCES `Professor`(`userId`) ON DELETE CASCADE,
    FOREIGN KEY (`questionTypeId`) REFERENCES `QuestionType`(`id`)
);

-- Table pour stocker les options dans la banque de questions
CREATE TABLE IF NOT EXISTS `QuestionBankOption` (
    `id` BIGINT PRIMARY KEY AUTO_INCREMENT,
    `questionBankId` BIGINT NOT NULL,
    `text` TEXT NOT NULL,
    `isCorrect` BOOLEAN DEFAULT FALSE,
    `order` INT NOT NULL,
    FOREIGN KEY (`questionBankId`) REFERENCES `QuestionBank`(`id`) ON DELETE CASCADE,
    UNIQUE (`questionBankId`, `order`) -- Assure un ordre unique par question
);

-- Index pour améliorer les performances des requêtes
-- Utilisation de SQL dynamique pour éviter les erreurs si les index existent déjà
SET @dbname = DATABASE();
SET @tablename = 'QuestionBank';
SET @indexname = 'idx_questionbank_owner';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
    WHERE
      (table_schema = @dbname)
      AND (table_name = @tablename)
      AND (index_name = @indexname)
  ) > 0,
  'SELECT 1',
  CONCAT('CREATE INDEX ', @indexname, ' ON ', @tablename, '(`ownerId`)')
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @tablename = 'QuestionBankOption';
SET @indexname = 'idx_questionbankoption_question';
SET @preparedStatement = (SELECT IF(
  (
    SELECT COUNT(*) FROM INFORMATION_SCHEMA.STATISTICS
    WHERE
      (table_schema = @dbname)
      AND (table_name = @tablename)
      AND (index_name = @indexname)
  ) > 0,
  'SELECT 1',
  CONCAT('CREATE INDEX ', @indexname, ' ON ', @tablename, '(`questionBankId`)')
));
PREPARE stmt FROM @preparedStatement;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;