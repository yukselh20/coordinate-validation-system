package com.hamza.lab4.service;

import com.hamza.lab4.model.Result;
import com.hamza.lab4.model.User;
import jakarta.ejb.Stateless;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;

@Stateless
public class ResultService {

    @PersistenceContext(unitName = "lab4PU")
    private EntityManager em;

    public void save(Result result) {
        em.persist(result);
    }

    public List<Result> getUserResults(User user) {
        return em
                .createQuery("SELECT r FROM Result r WHERE r.user.id = :userId ORDER BY r.checkTime DESC", Result.class)
                .setParameter("userId", user.getId())
                .getResultList();
    }

    public void clearUserResults(User user) {
        em.createQuery("DELETE FROM Result r WHERE r.user.id = :userId")
                .setParameter("userId", user.getId())
                .executeUpdate();
    }
}
