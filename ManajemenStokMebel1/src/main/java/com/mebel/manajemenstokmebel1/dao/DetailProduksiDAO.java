
package com.mebel.manajemenstokmebel1.dao;

import com.mebel.manajemenstokmebel1.config.HibernateUtil;
import com.mebel.manajemenstokmebel1.model.DetailProduksi;
import com.mebel.manajemenstokmebel1.model.Produksi;
import com.mebel.manajemenstokmebel1.model.BahanBaku;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class DetailProduksiDAO {

    // Menambahkan detail penggunaan bahan baku
    public void tambahDetail(int idProduksi, int idBahan, int jumlahPakai) {
        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            Produksi produksi = session.get(Produksi.class, idProduksi);
            BahanBaku bahan = session.get(BahanBaku.class, idBahan);

            if (produksi == null || bahan == null) {
                throw new RuntimeException(
                    "Data produksi atau bahan tidak ditemukan!"
                );
            }

            if (jumlahPakai <= 0) {
                throw new RuntimeException(
                    "Jumlah pemakaian harus lebih dari nol!"
                );
            }

            if (bahan.getStok() < jumlahPakai) {
                throw new RuntimeException(
                    "Stok bahan baku tidak mencukupi!"
                );
            }

            bahan.setStok(bahan.getStok() - jumlahPakai);

            DetailProduksi detail = new DetailProduksi();
            detail.setProduksi(produksi);
            detail.setBahanBaku(bahan);
            detail.setJumlahPakai(jumlahPakai);

            session.persist(detail);

            tx.commit();

            System.out.println(
                "Detail produksi berhasil ditambahkan!"
            );

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }

            e.printStackTrace();
        }
    }

    // Menampilkan detail berdasarkan ID produksi
    public List<DetailProduksi> tampilkanDetail(int idProduksi) {
        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                "FROM DetailProduksi WHERE produksi.idProduksi = :id",
                DetailProduksi.class
            ).setParameter("id", idProduksi).list();
        }
    }

    // Menghapus detail produksi dan mengembalikan stok bahan
    public void hapusDetail(int id) {
        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            DetailProduksi detail =
                session.get(DetailProduksi.class, id);

            if (detail != null) {
                BahanBaku bahan = detail.getBahanBaku();

                bahan.setStok(
                    bahan.getStok() + detail.getJumlahPakai()
                );

                session.remove(detail);
            }

            tx.commit();

            System.out.println(
                "Detail produksi berhasil dihapus!"
            );

        } catch (Exception e) {
            if (tx != null) {
                tx.rollback();
            }

            e.printStackTrace();
        }
    }
}
