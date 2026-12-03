
package com.mebel.manajemenstokmebel1.dao;

import com.mebel.manajemenstokmebel1.config.HibernateUtil;
import com.mebel.manajemenstokmebel1.model.Produksi;
import com.mebel.manajemenstokmebel1.model.Produk;
import java.util.List;
import org.hibernate.Session;
import org.hibernate.Transaction;

public class ProduksiDAO {

    // Menambahkan data produksi dan menambah stok produk
    public void tambahProduksi(Produksi produksi) {
        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            if (produksi.getJumlah() <= 0 || produksi.getProduk() == null) {
                throw new RuntimeException("Data produksi tidak valid!");
            }

            Produk produk = session.get(
                    Produk.class,
                    produksi.getProduk().getIdProduk()
            );

            if (produk == null) {
                throw new RuntimeException("Produk tidak ditemukan!");
            }

            produksi.setProduk(produk);

            produk.setStok(produk.getStok() + produksi.getJumlah());

            session.persist(produksi);
            tx.commit();

            System.out.println("Produksi berhasil ditambahkan!");

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Gagal menambahkan produksi: "
                    + e.getMessage(), e);
        }
    }

    // Menampilkan seluruh data produksi
    public List<Produksi> tampilkanProduksi() {
        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            return session.createQuery(
                    "FROM Produksi ORDER BY idProduksi",
                    Produksi.class
            ).list();

        } catch (Exception e) {
            throw new RuntimeException(
                    "Gagal menampilkan data produksi: " + e.getMessage(), e);
        }
    }

    // Mengubah data produksi dan menyesuaikan stok produk
    public void ubahProduksi(Produksi produksi) {
        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            Produksi lama = session.get(
                    Produksi.class,
                    produksi.getIdProduksi()
            );

            if (lama == null) {
                throw new RuntimeException("Data produksi tidak ditemukan!");
            }

            if (produksi.getJumlah() <= 0 || produksi.getProduk() == null) {
                throw new RuntimeException("Data produksi tidak valid!");
            }

            Produk produkLama = lama.getProduk();

            Produk produkBaru = session.get(
                    Produk.class,
                    produksi.getProduk().getIdProduk()
            );

            if (produkBaru == null) {
                throw new RuntimeException("Produk tidak ditemukan!");
            }

            if (produkLama.getIdProduk() == produkBaru.getIdProduk()) {

                int stokBaru = produkBaru.getStok()
                        + produksi.getJumlah() - lama.getJumlah();

                if (stokBaru < 0) {
                    throw new RuntimeException(
                            "Stok produk tidak mencukupi!"
                    );
                }

                produkBaru.setStok(stokBaru);

            } else {

                if (produkLama.getStok() < lama.getJumlah()) {
                    throw new RuntimeException(
                            "Stok produk lama tidak mencukupi untuk perubahan!"
                    );
                }

                produkLama.setStok(
                        produkLama.getStok() - lama.getJumlah()
                );

                produkBaru.setStok(
                        produkBaru.getStok() + produksi.getJumlah()
                );
            }

            lama.setKodeProduksi(produksi.getKodeProduksi());
            lama.setProduk(produkBaru);
            lama.setTanggalProduksi(produksi.getTanggalProduksi());
            lama.setJumlah(produksi.getJumlah());
            lama.setKeterangan(produksi.getKeterangan());

            // Memperbarui data waktu dan status produksi
            lama.setWaktuMulai(produksi.getWaktuMulai());
            lama.setWaktuSelesai(produksi.getWaktuSelesai());
            lama.setStatusProduksi(produksi.getStatusProduksi());

            // Durasi dihitung otomatis oleh Produksi.java
            tx.commit();

            System.out.println("Produksi berhasil diubah!");

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Gagal mengubah produksi: "
                    + e.getMessage(), e);
        }
    }

    // Menghapus data produksi dan mengurangi stok produk
    public void hapusProduksi(int id) {
        Transaction tx = null;

        try (Session session = HibernateUtil
                .getSessionFactory().openSession()) {

            tx = session.beginTransaction();

            Produksi produksi = session.get(Produksi.class, id);

            if (produksi != null) {

                List<?> detail = session.createQuery(
                        "FROM DetailProduksi WHERE produksi.idProduksi = :id"
                ).setParameter("id", id).list();

                if (!detail.isEmpty()) {
                    throw new RuntimeException(
                            "Hapus detail penggunaan bahan baku terlebih dahulu!"
                    );
                }

                Produk produk = produksi.getProduk();

                if (produk.getStok() < produksi.getJumlah()) {
                    throw new RuntimeException(
                            "Stok produk tidak mencukupi untuk pembatalan produksi!"
                    );
                }

                produk.setStok(
                        produk.getStok() - produksi.getJumlah()
                );

                session.remove(produksi);
            }

            tx.commit();

            System.out.println("Produksi berhasil dihapus!");

        } catch (Exception e) {
            if (tx != null && tx.isActive()) {
                tx.rollback();
            }
            throw new RuntimeException("Gagal menghapus produksi: "
                    + e.getMessage(), e);
        }
    }
}
