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

    @PersistenceContext(unitName = "lab4PU")
    private EntityManager em;

    public User register(String username, String password) {
        if (findByUsername(username) != null) {
            throw new IllegalArgumentException("User already exists");
        }
        String hash = hashPassword(password);
        User user = new User(username, hash);
        em.persist(user); // save user
        return user;
    }

    public User login(String username, String password) {
        User user = findByUsername(username);
        if (user != null && user.getPasswordHash().equals(hashPassword(password))) {
            return user;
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

    private String hashPassword(String password) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(password.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException("SHA-256 not supported", e);
        }
    }

    public String generateToken(User user) {
        String raw = user.getUsername() + ":" + UUID.randomUUID().toString();
        return Base64.getEncoder().encodeToString(raw.getBytes(StandardCharsets.UTF_8));
    }

    public User validateToken(String token) {
        try {
            String decoded = new String(Base64.getDecoder().decode(token), StandardCharsets.UTF_8);
            String username = decoded.split(":")[0];
            return findByUsername(username);
        } catch (Exception e) {
            return null;
        }
    }
}
