package com.hamza.lab4.service;

import com.hamza.lab4.model.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.UUID;

@Stateless
public class AuthService {

    private static final String SECRET_KEY = "mySuperSecretKeyForLab4_ChangeMeInProduction"; // Simple secret

    @PersistenceContext(unitName = "lab4PU")
    private EntityManager em;

    public User register(String username, String password) {
        if (findByUsername(username) != null) {
            throw new com.hamza.lab4.exception.UserAlreadyExistsException("User already exists");
        }
        String salt = UUID.randomUUID().toString();
        String hash = hashPassword(password, salt);
        String combined = salt + "$" + hash;
        User user = new User(username, combined);
        em.persist(user); // save user
        return user;
    }

    public User login(String username, String password) {
        User user = findByUsername(username);
        if (user != null) {
            String[] parts = user.getPasswordHash().split("\\$");
            if (parts.length == 2) {
                String salt = parts[0];
                String hash = parts[1];
                if (hash.equals(hashPassword(password, salt))) {
                    return user;
                }
            }
        }
        return null;
    }

    public User findByUsername(String username) {
        try {
            return em.createQuery("SELECT u FROM User u WHERE u.username = :username", User.class)
                    .setParameter("username", username)
                    .getSingleResult();
        } catch (Exception e) {
            return null;
        }
    }

    private String hashPassword(String password, String salt) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            String input = password + salt;
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not supported", e);

        }

    }

    private String sign(String data) throws Exception {
        javax.crypto.Mac mac = javax.crypto.Mac.getInstance("HmacSHA256");
        javax.crypto.spec.SecretKeySpec secretKeySpec = new javax.crypto.spec.SecretKeySpec(
                SECRET_KEY.getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        mac.init(secretKeySpec);
        byte[] signedBytes = mac.doFinal(data.getBytes(StandardCharsets.UTF_8));
        return Base64.getEncoder().encodeToString(signedBytes);
    }

    public String generateToken(User user) {
        try {
            String payload = user.getUsername();
            String signature = sign(payload);
            String tokenData = payload + ":" + signature;
            return Base64.getEncoder().encodeToString(tokenData.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new RuntimeException("Error generating token", e);
        }
    }

    public User validateToken(String token) {
        try {
            String decoded = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
            // Expected format: username:signature
            int lastColonIndex = decoded.lastIndexOf(':'); // Use lastIndexOf in case username has colon? Better to
                                                           // assume username doesn't have it or handle robustly.
            if (lastColonIndex == -1)
                return null;

            String username = decoded.substring(0, lastColonIndex);
            String providedSignature = decoded.substring(lastColonIndex + 1);

            String expectedSignature = sign(username);

            if (expectedSignature.equals(providedSignature)) {
                return findByUsername(username);
            }
        } catch (Exception e) {
            // parsing error or valid failure
        }
        return null;
    }
}
