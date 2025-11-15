package com.quiz.servlet;

import com.quiz.util.DatabaseConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.Statement;

/**
 * Servlet pour exécuter le script de migration de la banque de questions
 * 
 * URL: GET /professor/run-question-bank-migration
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
@WebServlet("/professor/run-question-bank-migration")
public class RunMigrationServlet extends HttpServlet {
    
    private static final long serialVersionUID = 1L;
    
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        response.setContentType("text/html;charset=UTF-8");
        PrintWriter out = response.getWriter();
        
        out.println("<!DOCTYPE html>");
        out.println("<html><head><title>Migration Question Bank</title>");
        out.println("<style>body { font-family: Arial; padding: 20px; } .success { color: green; } .error { color: red; }</style>");
        out.println("</head><body>");
        out.println("<h1>Migration: Question Bank Schema</h1>");
        
        String[] sqlStatements = {
            "CREATE TABLE IF NOT EXISTS `QuestionBank` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                "`ownerId` BIGINT NOT NULL, " +
                "`text` TEXT NOT NULL, " +
                "`questionTypeId` INT NOT NULL, " +
                "`points` INT DEFAULT 1, " +
                "`createdAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP, " +
                "`updatedAt` TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP, " +
                "FOREIGN KEY (`ownerId`) REFERENCES `Professor`(`userId`) ON DELETE CASCADE, " +
                "FOREIGN KEY (`questionTypeId`) REFERENCES `QuestionType`(`id`)" +
            ")",
            
            "CREATE TABLE IF NOT EXISTS `QuestionBankOption` (" +
                "`id` BIGINT PRIMARY KEY AUTO_INCREMENT, " +
                "`questionBankId` BIGINT NOT NULL, " +
                "`text` TEXT NOT NULL, " +
                "`isCorrect` BOOLEAN DEFAULT FALSE, " +
                "`order` INT NOT NULL, " +
                "FOREIGN KEY (`questionBankId`) REFERENCES `QuestionBank`(`id`) ON DELETE CASCADE, " +
                "UNIQUE (`questionBankId`, `order`)" +
            ")",
            
            // Try to create index (may fail if it exists, that's OK)
            "CREATE INDEX `idx_questionbank_owner` ON `QuestionBank`(`ownerId`)",
            
            // Try to create index (may fail if it exists, that's OK)  
            "CREATE INDEX `idx_questionbankoption_question` ON `QuestionBankOption`(`questionBankId`)"
        };
        
        Connection conn = null;
        Statement stmt = null;
        int successCount = 0;
        int errorCount = 0;
        
        try {
            conn = DatabaseConnection.getInstance().getConnection();
            stmt = conn.createStatement();
            
            for (int i = 0; i < sqlStatements.length; i++) {
                try {
                    stmt.execute(sqlStatements[i]);
                    out.println("<p class='success'>✅ Statement " + (i + 1) + " executed successfully</p>");
                    successCount++;
                } catch (Exception e) {
                    // For indexes, check if error is because index already exists
                    String errorMsg = e.getMessage();
                    if (errorMsg != null && errorMsg.contains("Duplicate key name")) {
                        out.println("<p class='success'>ℹ️ Statement " + (i + 1) + " skipped (index already exists)</p>");
                        successCount++;
                    } else {
                        out.println("<p class='error'>❌ Error executing statement " + (i + 1) + ": " + errorMsg + "</p>");
                        errorCount++;
                    }
                    // Continue with next statement
                }
            }
            
            out.println("<hr>");
            out.println("<h2>Summary</h2>");
            out.println("<p>Success: " + successCount + "</p>");
            out.println("<p>Errors: " + errorCount + "</p>");
            
            if (errorCount == 0) {
                out.println("<p class='success'><strong>Migration completed successfully!</strong></p>");
            } else {
                out.println("<p class='error'><strong>Migration completed with errors. Check above for details.</strong></p>");
            }
            
        } catch (Exception e) {
            out.println("<p class='error'>❌ Fatal error: " + e.getMessage() + "</p>");
            e.printStackTrace(out);
        } finally {
            try {
                if (stmt != null) stmt.close();
                if (conn != null) conn.close();
            } catch (Exception e) {
                out.println("<p class='error'>Error closing connection: " + e.getMessage() + "</p>");
            }
        }
        
        out.println("<br><a href='" + request.getContextPath() + "/professor/dashboard'>Back to Dashboard</a>");
        out.println("</body></html>");
    }
}

