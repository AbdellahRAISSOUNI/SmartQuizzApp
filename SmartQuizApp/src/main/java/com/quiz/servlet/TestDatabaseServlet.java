package com.quiz.servlet;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import com.quiz.util.DatabaseConnection;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Servlet pour tester la connexion à la base de données.
 * 
 * URL d'accès: http://localhost:8080/smart-quiz-app/test-db
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/test-db")
public class TestDatabaseServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        // Début du HTML
        printHTMLHeader(out);
        
        Connection conn = null;
        try {
            // Tenter la connexion
            conn = DatabaseConnection.getInstance().getConnection();
            
            if (conn != null && !conn.isClosed()) {
                // Connexion réussie
                printSuccessSection(out);
                printConnectionInfo(out, conn);
                printDatabaseTables(out, conn);
                printEnumerationData(out, conn);
                printStatistics(out, conn);
                
            } else {
                // Connexion échouée
                printErrorSection(out, "La connexion est null ou fermée.");
            }
            
        } catch (SQLException e) {
            // Erreur SQL
            printErrorSection(out, e);
            
        } catch (Exception e) {
            // Autre erreur
            out.println("<h1 class='error'>❌ Erreur Inattendue</h1>");
            out.println("<div class='info'>");
            out.println("<p><span class='info-label'>Message:</span> " + e.getMessage() + "</p>");
            out.println("</div>");
            e.printStackTrace();
            
        } finally {
            // Fermer la connexion
            if (conn != null) {
                try {
                    conn.close();
                    out.println("<p class='success-text'><em>✅ Connexion fermée proprement.</em></p>");
                } catch (SQLException e) {
                    out.println("<p class='error'>⚠️ Erreur lors de la fermeture: " + e.getMessage() + "</p>");
                }
            }
        }
        
        // Fin du HTML
        printHTMLFooter(out);
    }

    /**
     * Affiche l'en-tête HTML avec le CSS
     */
    private void printHTMLHeader(PrintWriter out) {
        out.println("<!DOCTYPE html>");
        out.println("<html lang='fr'>");
        out.println("<head>");
        out.println("<meta charset='UTF-8'>");
        out.println("<meta name='viewport' content='width=device-width, initial-scale=1.0'>");
        out.println("<title>Test Connexion Base de Données - Smart Quiz App</title>");
        out.println("<style>");
        out.println("* { margin: 0; padding: 0; box-sizing: border-box; }");
        out.println("body { font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); padding: 20px; min-height: 100vh; }");
        out.println(".container { max-width: 1200px; margin: 0 auto; background: white; padding: 40px; border-radius: 15px; box-shadow: 0 10px 40px rgba(0,0,0,0.2); }");
        out.println("h1 { margin-bottom: 30px; font-size: 32px; }");
        out.println("h2 { margin: 30px 0 15px 0; padding-bottom: 10px; border-bottom: 3px solid #667eea; color: #333; font-size: 24px; }");
        out.println("h3 { margin: 20px 0 10px 0; color: #555; font-size: 18px; }");
        out.println(".success { color: #28a745; }");
        out.println(".error { color: #dc3545; }");
        out.println(".warning { color: #ffc107; }");
        out.println(".success-text { color: #28a745; font-style: italic; }");
        out.println(".info { background: #e3f2fd; padding: 20px; border-radius: 8px; margin: 15px 0; border-left: 4px solid #2196f3; }");
        out.println(".info p { margin: 8px 0; line-height: 1.6; }");
        out.println(".info-label { font-weight: bold; color: #1976d2; display: inline-block; min-width: 150px; }");
        out.println(".error-box { background: #ffebee; padding: 20px; border-radius: 8px; margin: 15px 0; border-left: 4px solid #f44336; }");
        out.println("table { width: 100%; border-collapse: collapse; margin: 20px 0; box-shadow: 0 2px 8px rgba(0,0,0,0.1); }");
        out.println("th, td { padding: 15px; text-align: left; border-bottom: 1px solid #e0e0e0; }");
        out.println("th { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; font-weight: 600; text-transform: uppercase; font-size: 14px; }");
        out.println("tr:hover { background-color: #f5f5f5; }");
        out.println("tr:nth-child(even) { background-color: #fafafa; }");
        out.println("ul { margin: 15px 0; padding-left: 30px; }");
        out.println("li { margin: 8px 0; line-height: 1.6; }");
        out.println("code { background: #f5f5f5; padding: 2px 6px; border-radius: 3px; font-family: 'Courier New', monospace; color: #d32f2f; }");
        out.println(".badge { display: inline-block; padding: 5px 10px; border-radius: 20px; font-size: 12px; font-weight: bold; margin-left: 10px; }");
        out.println(".badge-success { background: #d4edda; color: #155724; }");
        out.println(".badge-warning { background: #fff3cd; color: #856404; }");
        out.println(".badge-error { background: #f8d7da; color: #721c24; }");
        out.println(".stat-grid { display: grid; grid-template-columns: repeat(auto-fit, minmax(200px, 1fr)); gap: 20px; margin: 20px 0; }");
        out.println(".stat-card { background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white; padding: 20px; border-radius: 10px; text-align: center; }");
        out.println(".stat-number { font-size: 36px; font-weight: bold; margin: 10px 0; }");
        out.println(".stat-label { font-size: 14px; opacity: 0.9; }");
        out.println("</style>");
        out.println("</head>");
        out.println("<body>");
        out.println("<div class='container'>");
    }

    /**
     * Affiche le pied de page HTML
     */
    private void printHTMLFooter(PrintWriter out) {
        out.println("<hr style='margin: 40px 0; border: none; border-top: 1px solid #e0e0e0;'>");
        out.println("<p style='text-align: center; color: #999; font-size: 14px;'>Smart Quiz Application - Test de Connexion DB</p>");
        out.println("<p style='text-align: center; color: #999; font-size: 12px; margin-top: 5px;'>ENSA Tétouan - Module JEE - 2025-2026</p>");
        out.println("</div>");
        out.println("</body>");
        out.println("</html>");
    }

    /**
     * Affiche la section de succès
     */
    private void printSuccessSection(PrintWriter out) {
        out.println("<h1 class='success'>✅ Connexion à la Base de Données Réussie !</h1>");
        out.println("<p style='font-size: 16px; color: #666; margin-bottom: 30px;'>");
        out.println("La connexion à la base de données <strong>smart_quiz_app</strong> a été établie avec succès.");
        out.println("</p>");
    }

    /**
     * Affiche les informations de connexion
     */
    private void printConnectionInfo(PrintWriter out, Connection conn) throws SQLException {
        out.println("<h2>📋 Informations de Connexion</h2>");
        
        DatabaseMetaData metaData = conn.getMetaData();
        
        out.println("<div class='info'>");
        out.println("<p><span class='info-label'>URL:</span> " + metaData.getURL() + "</p>");
        out.println("<p><span class='info-label'>Utilisateur:</span> " + metaData.getUserName() + "</p>");
        out.println("<p><span class='info-label'>Driver:</span> " + metaData.getDriverName() + "</p>");
        out.println("<p><span class='info-label'>Version du Driver:</span> " + metaData.getDriverVersion() + "</p>");
        out.println("<p><span class='info-label'>Produit:</span> " + metaData.getDatabaseProductName() + "</p>");
        out.println("<p><span class='info-label'>Version du Produit:</span> " + metaData.getDatabaseProductVersion() + "</p>");
        out.println("<p><span class='info-label'>État Auto-Commit:</span> " + (conn.getAutoCommit() ? "Activé" : "Désactivé") + "</p>");
        out.println("<p><span class='info-label'>Read-Only:</span> " + (conn.isReadOnly() ? "Oui" : "Non") + "</p>");
        out.println("</div>");
    }

    /**
     * Affiche la liste des tables
     */
    private void printDatabaseTables(PrintWriter out, Connection conn) throws SQLException {
        out.println("<h2>📊 Tables dans la Base de Données</h2>");
        
        DatabaseMetaData metaData = conn.getMetaData();
        ResultSet tables = metaData.getTables(null, null, "%", new String[]{"TABLE"});
        
        out.println("<table>");
        out.println("<thead>");
        out.println("<tr><th>#</th><th>Nom de la Table</th><th>Type</th><th>Remarques</th></tr>");
        out.println("</thead>");
        out.println("<tbody>");
        
        int tableCount = 0;
        while (tables.next()) {
            tableCount++;
            String tableName = tables.getString("TABLE_NAME");
            String tableType = tables.getString("TABLE_TYPE");
            String remarks = tables.getString("REMARKS");
            
            out.println("<tr>");
            out.println("<td>" + tableCount + "</td>");
            out.println("<td><strong>" + tableName + "</strong></td>");
            out.println("<td>" + tableType + "</td>");
            out.println("<td>" + (remarks != null ? remarks : "-") + "</td>");
            out.println("</tr>");
        }
        
        out.println("</tbody>");
        out.println("</table>");
        
        if (tableCount == 0) {
            out.println("<p class='warning'>⚠️ Aucune table trouvée. Avez-vous exécuté le script SQL de création ?</p>");
        } else {
            out.println("<p><strong>Total de tables:</strong> <span class='badge badge-success'>" + tableCount + "</span></p>");
        }
        
        tables.close();
    }

    /**
     * Affiche les données des tables d'énumération
     */
    private void printEnumerationData(PrintWriter out, Connection conn) {
        out.println("<h2>🔢 Données des Énumérations</h2>");
        
        String[] enumTables = {"UserRole", "DifficultyLevel", "QuizType", "QuestionType", "AttemptStatus"};
        
        for (String tableName : enumTables) {
            try {
                out.println("<h3>" + tableName + "</h3>");
                
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery("SELECT * FROM " + tableName);
                
                out.println("<table style='max-width: 600px;'>");
                out.println("<tr><th>ID</th><th>Nom</th></tr>");
                
                int count = 0;
                while (rs.next()) {
                    count++;
                    out.println("<tr>");
                    out.println("<td>" + rs.getInt(1) + "</td>");
                    out.println("<td>" + rs.getString(2) + "</td>");
                    out.println("</tr>");
                }
                
                out.println("</table>");
                
                if (count == 0) {
                    out.println("<p class='warning'>⚠️ Aucune donnée dans " + tableName + "</p>");
                }
                
                rs.close();
                stmt.close();
                
            } catch (SQLException e) {
                out.println("<p class='error'>❌ Erreur lors de la lecture de " + tableName + ": " + e.getMessage() + "</p>");
            }
        }
    }

    /**
     * Affiche les statistiques
     */
    private void printStatistics(PrintWriter out, Connection conn) {
        out.println("<h2>📈 Statistiques</h2>");
        out.println("<div class='stat-grid'>");
        
        String[][] queries = {
            {"Utilisateurs", "SELECT COUNT(*) FROM User"},
            {"Professeurs", "SELECT COUNT(*) FROM Professor"},
            {"Étudiants", "SELECT COUNT(*) FROM Student"},
            {"Quiz", "SELECT COUNT(*) FROM Quiz"},
            {"Questions", "SELECT COUNT(*) FROM Question"},
            {"Tentatives", "SELECT COUNT(*) FROM QuizAttempt"}
        };
        
        for (String[] query : queries) {
            try {
                Statement stmt = conn.createStatement();
                ResultSet rs = stmt.executeQuery(query[1]);
                
                if (rs.next()) {
                    int count = rs.getInt(1);
                    out.println("<div class='stat-card'>");
                    out.println("<div class='stat-label'>" + query[0] + "</div>");
                    out.println("<div class='stat-number'>" + count + "</div>");
                    out.println("</div>");
                }
                
                rs.close();
                stmt.close();
                
            } catch (SQLException e) {
                // Table peut ne pas exister encore
            }
        }
        
        out.println("</div>");
    }

    /**
     * Affiche une section d'erreur avec un message
     */
    private void printErrorSection(PrintWriter out, String message) {
        out.println("<h1 class='error'>❌ Échec de Connexion</h1>");
        out.println("<div class='error-box'>");
        out.println("<p><strong>Message:</strong> " + message + "</p>");
        out.println("</div>");
        printTroubleshootingGuide(out);
    }

    /**
     * Affiche une section d'erreur avec une exception
     */
    private void printErrorSection(PrintWriter out, SQLException e) {
        out.println("<h1 class='error'>❌ Erreur de Connexion SQL</h1>");
        out.println("<div class='error-box'>");
        out.println("<p><strong>Message:</strong> " + e.getMessage() + "</p>");
        out.println("<p><strong>Code d'erreur SQL:</strong> " + e.getErrorCode() + "</p>");
        out.println("<p><strong>État SQL:</strong> " + e.getSQLState() + "</p>");
        out.println("</div>");
        printTroubleshootingGuide(out);
    }

    /**
     * Affiche un guide de dépannage
     */
    private void printTroubleshootingGuide(PrintWriter out) {
        out.println("<h3>🔍 Guide de Dépannage</h3>");
        out.println("<ul>");
        out.println("<li>Vérifiez que MySQL est démarré: <code>systemctl status mysql</code> (Linux) ou Services (Windows)</li>");
        out.println("<li>Vérifiez que la base de données <code>smart_quiz_app</code> existe</li>");
        out.println("<li>Vérifiez les credentials dans <code>database.properties</code></li>");
        out.println("<li>Vérifiez que le driver MySQL JDBC est dans <code>/WEB-INF/lib/</code></li>");
        out.println("<li>Vérifiez que le port 3306 n'est pas bloqué par le firewall</li>");
        out.println("<li>Essayez de vous connecter manuellement: <code>mysql -u root -p</code></li>");
        out.println("</ul>");
        
        out.println("<h3>📝 Commandes Utiles</h3>");
        out.println("<div class='info'>");
        out.println("<p><strong>Créer la base de données:</strong></p>");
        out.println("<code>CREATE DATABASE IF NOT EXISTS smart_quiz_app;</code>");
        out.println("<p style='margin-top: 10px;'><strong>Vérifier les tables:</strong></p>");
        out.println("<code>USE smart_quiz_app; SHOW TABLES;</code>");
        out.println("</div>");
    }
}