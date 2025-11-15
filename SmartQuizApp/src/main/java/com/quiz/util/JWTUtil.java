package com.quiz.util;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import com.quiz.model.User;
import com.quiz.model.UserRole;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * Utilitaire pour la gestion des JSON Web Tokens (JWT)
 * Gère la création, validation et parsing des tokens d'authentification
 * 
 * @author Smart Quiz Team
 * @version 1.0
 */
public class JWTUtil {
    
    // Clé secrète pour signer les tokens (À CHANGER EN PRODUCTION!)
    private static final String SECRET_KEY = "MySecretKeyForJWTTokenGeneration2024SmartQuizApplicationVerySecureKey123!@#";
    
    // Durée de validité des tokens
    private static final long ACCESS_TOKEN_VALIDITY = 15 * 60 * 1000; // 15 minutes
    private static final long REFRESH_TOKEN_VALIDITY = 7 * 24 * 60 * 60 * 1000; // 7 jours
    
    private static final SecretKey key = Keys.hmacShaKeyFor(SECRET_KEY.getBytes(StandardCharsets.UTF_8));
    
    /**
     * Génère un Access Token JWT pour un utilisateur
     * 
     * @param user L'utilisateur pour lequel générer le token
     * @return Le token JWT signé
     */
    public static String generateAccessToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("username", user.getUsername());
        claims.put("email", user.getEmail());
        claims.put("role", user.getRole().getName());
        claims.put("firstName", user.getFirstName());
        claims.put("lastName", user.getLastName());
        
        return createToken(claims, user.getUsername(), ACCESS_TOKEN_VALIDITY);
    }
    
    /**
     * Génère un Refresh Token JWT pour un utilisateur
     * 
     * @param user L'utilisateur pour lequel générer le token
     * @return Le refresh token JWT signé
     */
    public static String generateRefreshToken(User user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        claims.put("type", "refresh");
        
        return createToken(claims, user.getUsername(), REFRESH_TOKEN_VALIDITY);
    }
    
    /**
     * Crée un token JWT avec les claims spécifiés
     * 
     * @param claims Les claims à inclure dans le token
     * @param subject Le sujet du token (généralement le username)
     * @param validity La durée de validité en millisecondes
     * @return Le token JWT signé
     */
    private static String createToken(Map<String, Object> claims, String subject, long validity) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + validity);
        
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }
    
    /**
     * Valide un token JWT
     * 
     * @param token Le token à valider
     * @return true si le token est valide, false sinon
     */
    public static boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (JwtException | IllegalArgumentException e) {
            System.err.println("Invalid JWT token: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Extrait le username du token
     * 
     * @param token Le token JWT
     * @return Le username (subject)
     */
    public static String getUsernameFromToken(String token) {
        return getClaimFromToken(token, Claims::getSubject);
    }
    
    /**
     * Extrait l'ID utilisateur du token
     * 
     * @param token Le token JWT
     * @return L'ID de l'utilisateur
     */
    public static Long getUserIdFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        Object userId = claims.get("userId");
        
        if (userId instanceof Number) {
            return ((Number) userId).longValue();
        }
        return Long.parseLong(userId.toString());
    }
    
    /**
     * Extrait le rôle de l'utilisateur du token
     * 
     * @param token Le token JWT
     * @return Le rôle de l'utilisateur
     */
    public static UserRole getRoleFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        String roleName = (String) claims.get("role");
        return UserRole.fromName(roleName);
    }
    
    /**
     * Extrait l'email de l'utilisateur du token
     * 
     * @param token Le token JWT
     * @return L'email de l'utilisateur
     */
    public static String getEmailFromToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        return (String) claims.get("email");
    }
    
    /**
     * Extrait la date d'expiration du token
     * 
     * @param token Le token JWT
     * @return La date d'expiration
     */
    public static Date getExpirationDateFromToken(String token) {
        return getClaimFromToken(token, Claims::getExpiration);
    }
    
    /**
     * Vérifie si le token est expiré
     * 
     * @param token Le token JWT
     * @return true si le token est expiré, false sinon
     */
    public static boolean isTokenExpired(String token) {
        try {
            Date expiration = getExpirationDateFromToken(token);
            return expiration.before(new Date());
        } catch (JwtException e) {
            return true;
        }
    }
    
    /**
     * Extrait un claim spécifique du token
     * 
     * @param token Le token JWT
     * @param claimsResolver Fonction pour extraire le claim
     * @return Le claim extrait
     */
    public static <T> T getClaimFromToken(String token, java.util.function.Function<Claims, T> claimsResolver) {
        Claims claims = getAllClaimsFromToken(token);
        return claimsResolver.apply(claims);
    }
    
    /**
     * Extrait tous les claims du token
     * 
     * @param token Le token JWT
     * @return Les claims du token
     */
    private static Claims getAllClaimsFromToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    
    /**
     * Vérifie si le token est un refresh token
     * 
     * @param token Le token JWT
     * @return true si c'est un refresh token, false sinon
     */
    public static boolean isRefreshToken(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            String type = (String) claims.get("type");
            return "refresh".equals(type);
        } catch (JwtException e) {
            return false;
        }
    }
    
    /**
     * Rafraîchit un access token à partir d'un refresh token valide
     * 
     * @param refreshToken Le refresh token
     * @param user L'utilisateur
     * @return Un nouveau access token
     */
    public static String refreshAccessToken(String refreshToken, User user) {
        if (!validateToken(refreshToken) || !isRefreshToken(refreshToken)) {
            throw new IllegalArgumentException("Invalid refresh token");
        }
        
        return generateAccessToken(user);
    }
    
    /**
     * Extrait le token JWT du header Authorization
     * Format attendu: "Bearer <token>"
     * 
     * @param authorizationHeader Le header Authorization
     * @return Le token JWT ou null si invalide
     */
    public static String extractTokenFromHeader(String authorizationHeader) {
        if (authorizationHeader != null && authorizationHeader.startsWith("Bearer ")) {
            return authorizationHeader.substring(7);
        }
        return null;
    }
    
    /**
     * Vérifie si un token appartient à un utilisateur spécifique
     * 
     * @param token Le token JWT
     * @param userId L'ID de l'utilisateur
     * @return true si le token appartient à cet utilisateur
     */
    public static boolean isTokenForUser(String token, Long userId) {
        try {
            Long tokenUserId = getUserIdFromToken(token);
            return tokenUserId.equals(userId);
        } catch (JwtException e) {
            return false;
        }
    }
    
    /**
     * Obtient le temps restant avant expiration (en millisecondes)
     * 
     * @param token Le token JWT
     * @return Le temps restant en millisecondes
     */
    public static long getTimeUntilExpiration(String token) {
        try {
            Date expiration = getExpirationDateFromToken(token);
            return expiration.getTime() - System.currentTimeMillis();
        } catch (JwtException e) {
            return 0;
        }
    }
    
    /**
     * Crée un token pour un quiz partagé
     * 
     * @param quizId L'ID du quiz
     * @param expiryMinutes Durée de validité en minutes (0 = permanent)
     * @return Le token JWT pour le quiz
     */
    public static String generateQuizShareToken(Long quizId, int expiryMinutes) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("quizId", quizId);
        claims.put("type", "quiz_share");
        
        long validity = expiryMinutes > 0 ? expiryMinutes * 60 * 1000L : Long.MAX_VALUE;
        return createToken(claims, "quiz-" + quizId, validity);
    }
    
    /**
     * Extrait l'ID du quiz d'un token de partage
     * 
     * @param token Le token de partage
     * @return L'ID du quiz
     */
    public static Long getQuizIdFromShareToken(String token) {
        Claims claims = getAllClaimsFromToken(token);
        Object quizId = claims.get("quizId");
        
        if (quizId instanceof Number) {
            return ((Number) quizId).longValue();
        }
        return Long.parseLong(quizId.toString());
    }
    
    /**
     * Vérifie si le token est un token de partage de quiz
     * 
     * @param token Le token JWT
     * @return true si c'est un token de partage de quiz
     */
    public static boolean isQuizShareToken(String token) {
        try {
            Claims claims = getAllClaimsFromToken(token);
            String type = (String) claims.get("type");
            return "quiz_share".equals(type);
        } catch (JwtException e) {
            return false;
        }
    }
}