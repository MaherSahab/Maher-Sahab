
package com.mebel.manajemenstokmebel1.dao;

import com.mebel.manajemenstokmebel1.config.HibernateUtil;
import com.mebel.manajemenstokmebel1.model.Produk;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class ProdukDAO {

    public void tambahProduk(Produk produk) {
        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();
            session.persist(produk);
            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public List<Produk> tampilkanProduk() {
        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                "FROM Produk ORDER BY idProduk",
                Produk.class
            ).list();
        }
    }

    public void ubahProduk(Produk produk) {
        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();
            session.merge(produk);
            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }

    public void hapusProduk(int id) {
        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            Produk produk = session.get(Produk.class, id);

            if (produk != null) {
                session.remove(produk);
            }

            tx.commit();

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            e.printStackTrace();
        }
    }
}
