
package com.mebel.manajemenstokmebel1.dao;

import com.mebel.manajemenstokmebel1.config.HibernateUtil;
import com.mebel.manajemenstokmebel1.model.BarangKeluar;
import com.mebel.manajemenstokmebel1.model.BahanBaku;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class BarangKeluarDAO {

    public void tambahBarangKeluar(BarangKeluar barang) {
        Transaction tx = null;

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            tx = session.beginTransaction();

            if (barang.getJumlah() <= 0) {
                throw new IllegalArgumentException(
                        "Jumlah barang keluar harus lebih dari 0!");
            }

            BahanBaku bahan = session.get(
                    BahanBaku.class,
                    barang.getBahanBaku().getIdBahan()
            );

            if (bahan == null) {
                throw new IllegalArgumentException(
                        "Data bahan baku tidak ditemukan!");
            }

            if (bahan.getStok() < barang.getJumlah()) {
                throw new IllegalArgumentException(
                        "Stok bahan baku tidak mencukupi!");
            }

            bahan.setStok(bahan.getStok() - barang.getJumlah());
            barang.setBahanBaku(bahan);

            session.persist(barang);

            tx.commit();

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException(
                    "Gagal menyimpan barang keluar: " + e.getMessage(), e);
        }
    }

    public List<BarangKeluar> tampilkanBarangKeluar() {
        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            return session.createQuery(
                    "SELECT bk FROM BarangKeluar bk "
                    + "JOIN FETCH bk.bahanBaku "
                    + "ORDER BY bk.idKeluar DESC",
                    BarangKeluar.class
            ).list();
        }
    }
}
