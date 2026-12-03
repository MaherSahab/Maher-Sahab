
package com.mebel.manajemenstokmebel1.view;

import java.awt.*;
import javax.swing.*;

public class FormMenuUtama extends JFrame {

    private JPanel panelUtama;

    public FormMenuUtama() {
        setTitle("Manajemen Stok Barang dan Produksi Usaha Mebel");
        setSize(900, 650);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        buatTampilan();
    }

    private void buatTampilan() {
        panelUtama = new JPanel(new BorderLayout());
        panelUtama.setBackground(new Color(245, 247, 250));

        // HEADER
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(45, 62, 80));
        header.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        JLabel judul = new JLabel("SISTEM MANAJEMEN MEBEL");
        judul.setForeground(Color.WHITE);
        judul.setFont(new Font("Arial", Font.BOLD, 25));

        JLabel subjudul = new JLabel(
                "Manajemen Stok Barang dan Produksi Usaha Mebel");
        subjudul.setForeground(Color.WHITE);
        subjudul.setFont(new Font("Arial", Font.PLAIN, 14));

        JPanel teksHeader = new JPanel(new GridLayout(2, 1, 0, 5));
        teksHeader.setOpaque(false);
        teksHeader.add(judul);
        teksHeader.add(subjudul);

        header.add(teksHeader, BorderLayout.CENTER);

        // MENU UTAMA
        JPanel menu = new JPanel(new GridLayout(0, 2, 20, 20));
        menu.setBackground(new Color(245, 247, 250));
        menu.setBorder(BorderFactory.createEmptyBorder(25, 50, 25, 50));

        tambahMenu(menu, "DATA BAHAN BAKU",
                "Kelola persediaan bahan baku",
                () -> new FormBahanBaku().setVisible(true));

        tambahMenu(menu, "DATA PRODUK",
                "Kelola data produk mebel",
                () -> new FormProduk().setVisible(true));

        tambahMenu(menu, "DATA PRODUKSI",
                "Kelola proses produksi",
                () -> new FormProduksi().setVisible(true));

        tambahMenu(menu, "DETAIL PRODUKSI",
                "Kelola pemakaian bahan baku",
                () -> new FormDetailProduksi().setVisible(true));

        // MENU BARANG MASUK DAN KELUAR
        tambahMenu(menu, "BARANG MASUK",
                "Catat penambahan stok bahan baku",
                () -> new FormBarangMasuk().setVisible(true));

        tambahMenu(menu, "BARANG KELUAR",
                "Catat pengurangan stok bahan baku",
                () -> new FormBarangKeluar().setVisible(true));

        // MENU LAPORAN
        tambahMenu(menu, "LAPORAN BAHAN BAKU",
                "Cetak laporan bahan baku",
                () -> bukaLaporanBahanBaku());

        tambahMenu(menu, "LAPORAN PRODUKSI",
                "Cetak laporan produksi",
                () -> bukaLaporanProduksi());

        tambahMenu(menu, "LAPORAN STOK BARANG",
                "Cetak laporan stok produk",
                () -> bukaLaporanStokBarang());

        tambahMenu(menu, "LAPORAN DETAIL PRODUKSI",
                "Cetak laporan pemakaian bahan baku",
                () -> bukaLaporanDetailProduksi());

        tambahMenu(menu, "LOGOUT",
                "Keluar dari aplikasi",
                () -> logout());

        JScrollPane scrollMenu = new JScrollPane(menu);
        scrollMenu.setBorder(null);
        scrollMenu.getVerticalScrollBar().setUnitIncrement(16);

        // FOOTER
        JLabel footer = new JLabel(
                "Aplikasi Manajemen Stok dan Produksi Mebel",
                JLabel.CENTER
        );

        footer.setFont(new Font("Arial", Font.PLAIN, 12));
        footer.setBorder(BorderFactory.createEmptyBorder(10, 10, 15, 10));

        panelUtama.add(header, BorderLayout.NORTH);
        panelUtama.add(scrollMenu, BorderLayout.CENTER);
        panelUtama.add(footer, BorderLayout.SOUTH);

        add(panelUtama);
    }

    // METHOD TOMBOL MENU
    private void tambahMenu(
            JPanel panel,
            String nama,
            String deskripsi,
            Runnable aksi) {

        JButton tombol = new JButton(
                "<html><center><b>"
                + nama
                + "</b><br><br>"
                + deskripsi
                + "</center></html>"
        );

        tombol.setFont(new Font("Arial", Font.PLAIN, 15));
        tombol.setBackground(Color.WHITE);
        tombol.setForeground(new Color(45, 62, 80));
        tombol.setFocusPainted(false);

        tombol.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(
                                new Color(210, 215, 220)),
                        BorderFactory.createEmptyBorder(
                                15, 15, 15, 15)
                )
        );

        tombol.setCursor(new Cursor(Cursor.HAND_CURSOR));
        tombol.addActionListener(e -> aksi.run());

        panel.add(tombol);
    }

    // METHOD LAPORAN BAHAN BAKU
    private void bukaLaporanBahanBaku() {
        com.mebel.manajemenstokmebel1.LaporanBahanBaku.main(
                new String[0]);
    }

    // METHOD LAPORAN PRODUKSI
    private void bukaLaporanProduksi() {
        com.mebel.manajemenstokmebel1.LaporanProduksi.main(
                new String[0]);
    }

    // METHOD LAPORAN STOK BARANG
    private void bukaLaporanStokBarang() {
        com.mebel.manajemenstokmebel1.LaporanStokBarang.main(
                new String[0]);
    }

    // METHOD LAPORAN DETAIL PRODUKSI
    private void bukaLaporanDetailProduksi() {
        com.mebel.manajemenstokmebel1.LaporanDetailProduksi.main(
                new String[0]);
    }

    // METHOD LOGOUT
    private void logout() {
        int pilihan = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin logout?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION
        );

        if (pilihan == JOptionPane.YES_OPTION) {
            dispose();

            SwingUtilities.invokeLater(() -> {
                new com.mebel.manajemenstokmebel1.Login()
                        .setVisible(true);
            });
        }
    }

    // MAIN METHOD
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FormMenuUtama().setVisible(true);
        });
    }
}
