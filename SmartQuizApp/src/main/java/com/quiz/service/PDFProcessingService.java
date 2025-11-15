package com.quiz.service;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.text.PDFTextStripper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.ByteArrayInputStream;
import java.io.IOException;

/**
 * Service pour traiter et extraire le texte des fichiers PDF
 * Compatible avec PDFBox 3.0+
 */
public class PDFProcessingService {
    
    private static final Logger logger = LoggerFactory.getLogger(PDFProcessingService.class);
    private static final int MAX_CHARACTERS = 50000; // Limite pour l'API Gemini
    
    /**
     * Extrait le texte d'un fichier PDF
     * @param pdfContent Le contenu du PDF en bytes
     * @return Le texte extrait du PDF
     * @throws IOException En cas d'erreur de lecture du PDF
     */
    public String extractTextFromPDF(byte[] pdfContent) throws IOException {
        logger.info("Extraction du texte du PDF, taille: {} bytes", pdfContent.length);
        
        // PDFBox 3.0+ utilise Loader.loadPDF() au lieu de PDDocument.load()
        try (PDDocument document = Loader.loadPDF(pdfContent)) {
            
            if (document.isEncrypted()) {
                logger.warn("Le PDF est chiffré, tentative de traitement sans mot de passe");
            }
            
            PDFTextStripper stripper = new PDFTextStripper();
            String text = stripper.getText(document);
            
            // Nettoyer et normaliser le texte
            text = cleanText(text);
            
            // Limiter la longueur du texte pour l'API Gemini
            if (text.length() > MAX_CHARACTERS) {
                logger.warn("Texte limité de {} à {} caractères", text.length(), MAX_CHARACTERS);
                text = text.substring(0, MAX_CHARACTERS);
            }
            
            logger.info("Texte extrait: {} caractères", text.length());
            return text;
            
        } catch (IOException e) {
            logger.error("Erreur lors de l'extraction du texte du PDF", e);
            throw new IOException("Impossible de lire le fichier PDF", e);
        }
    }
    
    /**
     * Nettoie et normalise le texte extrait du PDF
     */
    private String cleanText(String text) {
        // Supprimer les espaces blancs excessifs
        text = text.replaceAll("\\s+", " ");
        
        // Supprimer les caractères spéciaux inutiles
        text = text.replaceAll("[\\x00-\\x08\\x0B-\\x0C\\x0E-\\x1F\\x7F]", "");
        
        // Convertir en minuscules les répétitions excessives
        text = text.replaceAll("([a-z])\\1{3,}", "$1$1");
        
        return text.trim();
    }
    
    /**
     * Valide le format du fichier PDF
     */
    public boolean validatePDFFormat(byte[] fileContent) {
        if (fileContent == null || fileContent.length == 0) {
            return false;
        }
        
        // Vérifier la signature PDF
        String header = new String(fileContent, 0, Math.min(10, fileContent.length));
        return header.startsWith("%PDF");
    }
}