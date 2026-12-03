
package com.mebel.manajemenstokmebel1.dao;

import com.mebel.manajemenstokmebel1.config.HibernateUtil;
import com.mebel.manajemenstokmebel1.model.BarangMasuk;
import com.mebel.manajemenstokmebel1.model.BahanBaku;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class BarangMasukDAO {

    public void tambahBarangMasuk(BarangMasuk barang) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            if (barang.getJumlah() <= 0) {
                throw new IllegalArgumentException(
                        "Jumlah barang masuk harus lebih dari 0!");
            }

            BahanBaku bahan = session.get(
                    BahanBaku.class,
                    barang.getBahanBaku().getIdBahan()
            );

            if (bahan == null) {
                throw new IllegalArgumentException(
                        "Data bahan baku tidak ditemukan!");
            }

            bahan.setStok(bahan.getStok() + barang.getJumlah());
            barang.setBahanBaku(bahan);

            session.persist(barang);

            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException(
                    "Gagal menyimpan barang masuk: " + e.getMessage(), e);
        }
    }

    public List<BarangMasuk> tampilkanBarangMasuk() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT bm FROM BarangMasuk bm "
                    + "JOIN FETCH bm.bahanBaku "
                    + "ORDER BY bm.idMasuk DESC",
                    BarangMasuk.class
            ).list();
        }
    }
}
