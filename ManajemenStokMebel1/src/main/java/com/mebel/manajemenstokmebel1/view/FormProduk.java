
package com.mebel.manajemenstokmebel1.view;

import com.mebel.manajemenstokmebel1.dao.ProdukDAO;
import com.mebel.manajemenstokmebel1.model.Produk;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormProduk extends JFrame {

    private final ProdukDAO produkDAO = new ProdukDAO();

    private JTextField txtKode, txtNama, txtHarga, txtStok;
    private JTable tabelProduk;
    private DefaultTableModel model;

    public FormProduk() {
        setTitle("Manajemen Data Produk");
        setSize(800, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        tampilkanData();
    }

    private void buatTampilan() {
        JPanel utama = new JPanel(new BorderLayout(10, 10));
        utama.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel judul = new JLabel("DATA PRODUK", JLabel.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 24));
        utama.add(judul, BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(10, 10));

        JPanel form = new JPanel(new GridLayout(4, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Form Produk"));

        txtKode = new JTextField();
        txtNama = new JTextField();
        txtHarga = new JTextField();
        txtStok = new JTextField();

        form.add(new JLabel("Kode Produk"));
        form.add(txtKode);
        form.add(new JLabel("Nama Produk"));
        form.add(txtNama);
        form.add(new JLabel("Harga"));
        form.add(txtHarga);
        form.add(new JLabel("Stok"));
        form.add(txtStok);

        JPanel tombol = new JPanel(new FlowLayout(FlowLayout.CENTER));

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);

        JPanel bagianAtas = new JPanel(new BorderLayout(10, 10));
        bagianAtas.add(form, BorderLayout.CENTER);
        bagianAtas.add(tombol, BorderLayout.SOUTH);

        model = new DefaultTableModel(
            new String[]{"ID", "Kode Produk", "Nama Produk", "Harga", "Stok"}, 0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelProduk = new JTable(model);
        JScrollPane scroll = new JScrollPane(tabelProduk);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Produk"));

        tengah.add(bagianAtas, BorderLayout.NORTH);
        tengah.add(scroll, BorderLayout.CENTER);

        utama.add(tengah, BorderLayout.CENTER);
        add(utama);

        btnSimpan.addActionListener(e -> simpanProduk());
        btnUbah.addActionListener(e -> ubahProduk());
        btnHapus.addActionListener(e -> hapusProduk());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        tabelProduk.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabelProduk.getSelectedRow();

                if (baris != -1) {
                    txtKode.setText(model.getValueAt(baris, 1).toString());
                    txtNama.setText(model.getValueAt(baris, 2).toString());
                    txtHarga.setText(model.getValueAt(baris, 3).toString());
                    txtStok.setText(model.getValueAt(baris, 4).toString());
                }
            }
        });
    }

    private Produk ambilDataForm() {
        if (txtKode.getText().trim().isEmpty()
                || txtNama.getText().trim().isEmpty()
                || txtHarga.getText().trim().isEmpty()
                || txtStok.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Semua data harus diisi!");
        }

        BigDecimal harga = new BigDecimal(txtHarga.getText().trim());
        int stok = Integer.parseInt(txtStok.getText().trim());

        if (harga.compareTo(BigDecimal.ZERO) < 0 || stok < 0) {
            throw new IllegalArgumentException("Harga dan stok tidak boleh negatif!");
        }

        Produk produk = new Produk();
        produk.setKodeProduk(txtKode.getText().trim());
        produk.setNamaProduk(txtNama.getText().trim());
        produk.setHarga(harga);
        produk.setStok(stok);

        return produk;
    }

    private void simpanProduk() {
        try {
            Produk produk = ambilDataForm();
            produkDAO.tambahProduk(produk);
            tampilkanData();
            bersihkanForm();
            JOptionPane.showMessageDialog(this, "Data produk berhasil disimpan!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void ubahProduk() {
        int baris = tabelProduk.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin diubah!");
            return;
        }

        try {
            Produk produk = ambilDataForm();
            produk.setIdProduk(Integer.parseInt(model.getValueAt(baris, 0).toString()));

            produkDAO.ubahProduk(produk);
            tampilkanData();
            bersihkanForm();

            JOptionPane.showMessageDialog(this, "Data produk berhasil diubah!");
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Gagal mengubah: " + e.getMessage());
        }
    }

    private void hapusProduk() {
        int baris = tabelProduk.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
            this,
            "Yakin ingin menghapus produk ini?",
            "Konfirmasi",
            JOptionPane.YES_NO_OPTION
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(model.getValueAt(baris, 0).toString());
                produkDAO.hapusProduk(id);
                tampilkanData();
                bersihkanForm();
                JOptionPane.showMessageDialog(this, "Data produk berhasil dihapus!");
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + e.getMessage());
            }
        }
    }

    private void tampilkanData() {
        model.setRowCount(0);

        List<Produk> daftar = produkDAO.tampilkanProduk();

        for (Produk produk : daftar) {
            model.addRow(new Object[]{
                produk.getIdProduk(),
                produk.getKodeProduk(),
                produk.getNamaProduk(),
                produk.getHarga(),
                produk.getStok()
            });
        }
    }

    private void bersihkanForm() {
        txtKode.setText("");
        txtNama.setText("");
        txtHarga.setText("");
        txtStok.setText("");
        tabelProduk.clearSelection();
        txtKode.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FormProduk().setVisible(true));
    }
}
