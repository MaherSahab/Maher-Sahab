package com.mebel.manajemenstokmebel1.dao;

import com.mebel.manajemenstokmebel1.model.Pengguna;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional(readOnly = true)
public class LoginDAO {

    @PersistenceContext
    private EntityManager entityManager;

    public boolean validasiLogin(String username, String password) {

        Long jumlah = entityManager.createQuery(
                "SELECT COUNT(p) FROM Pengguna p "
                + "WHERE p.username = :username "
                + "AND p.password = :password",
                Long.class)
                .setParameter("username", username)
                .setParameter("password", password)
                .getSingleResult();

        return jumlah > 0;
    }
}