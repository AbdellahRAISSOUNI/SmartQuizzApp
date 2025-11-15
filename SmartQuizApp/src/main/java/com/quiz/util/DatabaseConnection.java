package com.quiz.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Singleton pour la gestion de la connexion à la base de données.
 * Utilise le pattern Singleton pour garantir une seule instance.
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class DatabaseConnection {
    
    private static DatabaseConnection instance;
    private String url;
    private String username;
    private String password;
    private String driver;

    /**
     * Constructeur privé pour empêcher l'instanciation directe.
     * Charge les propriétés depuis database.properties
     */
    private DatabaseConnection() {
        loadProperties();
        loadDriver();
    }

    /**
     * Retourne l'instance unique de DatabaseConnection (Singleton).
     * Thread-safe grâce au mot-clé synchronized.
     * 
     * @return L'instance unique de DatabaseConnection
     */
    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        }
        return instance;
    }

    /**
     * Charge les propriétés de connexion depuis database.properties
     */
    private void loadProperties() {
        Properties props = new Properties();
        InputStream input = null;
        
        try {
            // Essayer de charger depuis le classpath
            input = getClass().getClassLoader().getResourceAsStream("database.properties");
            
            if (input == null) {
                System.err.println("⚠️  Fichier database.properties introuvable !");
                System.err.println("Utilisation des valeurs par défaut...");
                setDefaultProperties();
                return;
            }
            
            // Charger les propriétés
            props.load(input);
            
            this.url = props.getProperty("db.url");
            this.username = props.getProperty("db.username");
            this.password = props.getProperty("db.password");
            this.driver = props.getProperty("db.driver");
            
            // Validation
            if (url == null || username == null || password == null || driver == null) {
                System.err.println("⚠️  Propriétés incomplètes dans database.properties");
                setDefaultProperties();
            } else {
                System.out.println("✅ Propriétés de connexion chargées avec succès");
            }
            
        } catch (IOException e) {
            System.err.println("❌ Erreur lors du chargement de database.properties: " + e.getMessage());
            setDefaultProperties();
        } finally {
            if (input != null) {
                try {
                    input.close();
                } catch (IOException e) {
                    System.err.println("Erreur lors de la fermeture du fichier: " + e.getMessage());
                }
            }
        }
    }

    /**
     * Définit les propriétés par défaut en cas d'erreur
     */
    private void setDefaultProperties() {
        this.driver = "com.mysql.cj.jdbc.Driver";
        this.url = "jdbc:mysql://localhost:3306/smart_quiz_app?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true";
        this.username = "root";
        this.password = ""; // À modifier
        System.out.println("⚠️  Utilisation des valeurs par défaut");
    }

    /**
     * Charge le driver JDBC MySQL
     */
    private void loadDriver() {
        try {
            Class.forName(driver);
            System.out.println("✅ Driver JDBC chargé: " + driver);
        } catch (ClassNotFoundException e) {
            System.err.println("❌ Driver JDBC introuvable: " + driver);
            System.err.println("Assurez-vous que mysql-connector-j.jar est dans /WEB-INF/lib/");
            e.printStackTrace();
        }
    }

    /**
     * Crée et retourne une nouvelle connexion à la base de données.
     * 
     * @return Une connexion active à la base de données
     * @throws SQLException Si la connexion échoue
     */
    public Connection getConnection() throws SQLException {
        try {
            Connection conn = DriverManager.getConnection(url, username, password);
            System.out.println("✅ Connexion établie avec succès");
            return conn;
        } catch (SQLException e) {
            System.err.println("❌ Erreur de connexion à la base de données");
            System.err.println("URL: " + url);
            System.err.println("Utilisateur: " + username);
            System.err.println("Message: " + e.getMessage());
            throw e;
        }
    }

    /**
     * Ferme proprement une connexion.
     * 
     * @param conn La connexion à fermer
     */
    public void closeConnection(Connection conn) {
        if (conn != null) {
            try {
                if (!conn.isClosed()) {
                    conn.close();
                    System.out.println("✅ Connexion fermée");
                }
            } catch (SQLException e) {
                System.err.println("❌ Erreur lors de la fermeture de la connexion: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }

    /**
     * Teste la connexion à la base de données.
     * 
     * @return true si la connexion est réussie, false sinon
     */
    public boolean testConnection() {
        Connection conn = null;
        try {
            conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            System.err.println("Test de connexion échoué: " + e.getMessage());
            return false;
        } finally {
            closeConnection(conn);
        }
    }

    // Getters pour debugging (optionnel)
    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getDriver() {
        return driver;
    }
}