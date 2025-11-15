package com.quiz.model;

/**
 * Énumération pour les statuts de tentative de quiz
 * Chaque statut correspond à un ID unique dans la table AttemptStatus de la base de données.
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public enum AttemptStatus {
    /**
     * En cours - L'étudiant est en train de passer le quiz
     */
    IN_PROGRESS(1, "IN_PROGRESS", "En cours"),
    
    /**
     * Terminé - L'étudiant a terminé le quiz normalement
     */
    COMPLETED(2, "COMPLETED", "Terminé"),
    
    /**
     * Expiré - Le temps imparti est écoulé
     */
    EXPIRED(3, "EXPIRED", "Expiré"),
    
    /**
     * Arrêté - Le quiz a été arrêté (dépassement de violations de sécurité)
     */
    TERMINATED(4, "TERMINATED", "Arrêté");

    private final int id;
    private final String name;
    private final String displayName;

    /**
     * Constructeur privé de l'énumération.
     * 
     * @param id L'identifiant unique du statut en base de données
     * @param name Le nom technique du statut
     * @param displayName Le nom d'affichage pour l'interface utilisateur
     */
    AttemptStatus(int id, String name, String displayName) {
        this.id = id;
        this.name = name;
        this.displayName = displayName;
    }

    /**
     * Retourne l'identifiant du statut.
     * 
     * @return L'ID du statut
     */
    public int getId() {
        return id;
    }

    /**
     * Retourne le nom technique du statut.
     * 
     * @return Le nom du statut
     */
    public String getName() {
        return name;
    }

    /**
     * Retourne le nom d'affichage du statut.
     * 
     * @return Le nom d'affichage
     */
    public String getDisplayName() {
        return displayName;
    }

    /**
     * Vérifie si le quiz est en cours.
     * 
     * @return true si le statut est IN_PROGRESS, false sinon
     */
    public boolean isInProgress() {
        return this == IN_PROGRESS;
    }

    /**
     * Vérifie si le quiz est terminé (normalement ou anormalement).
     * 
     * @return true si le statut est COMPLETED, EXPIRED ou TERMINATED
     */
    public boolean isFinished() {
        return this == COMPLETED || this == EXPIRED || this == TERMINATED;
    }

    /**
     * Vérifie si le quiz est terminé avec succès.
     * 
     * @return true si le statut est COMPLETED, false sinon
     */
    public boolean isCompleted() {
        return this == COMPLETED;
    }

    /**
     * Vérifie si le quiz a été arrêté pour cause de violation.
     * 
     * @return true si le statut est TERMINATED, false sinon
     */
    public boolean isTerminated() {
        return this == TERMINATED;
    }

    /**
     * Vérifie si le quiz a expiré par dépassement du temps.
     * 
     * @return true si le statut est EXPIRED, false sinon
     */
    public boolean isExpired() {
        return this == EXPIRED;
    }

    /**
     * Trouve un statut à partir de son ID.
     * 
     * @param id L'identifiant du statut à rechercher
     * @return Le statut correspondant
     * @throws IllegalArgumentException si l'ID est invalide
     */
    public static AttemptStatus fromId(int id) {
        for (AttemptStatus status : values()) {
            if (status.id == id) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid attempt status id: " + id);
    }

    /**
     * Trouve un statut à partir de son nom (insensible à la casse).
     * 
     * @param name Le nom du statut à rechercher
     * @return Le statut correspondant
     * @throws IllegalArgumentException si le nom est invalide
     */
    public static AttemptStatus fromName(String name) {
        for (AttemptStatus status : values()) {
            if (status.name.equalsIgnoreCase(name)) {
                return status;
            }
        }
        throw new IllegalArgumentException("Invalid attempt status name: " + name);
    }

    @Override
    public String toString() {
        return displayName;
    }
}