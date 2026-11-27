
package com.mebel.manajemenstokmebel1.view;

import com.mebel.manajemenstokmebel1.dao.ProdukDAO;
import com.mebel.manajemenstokmebel1.dao.ProduksiDAO;
import com.mebel.manajemenstokmebel1.model.Produk;
import com.mebel.manajemenstokmebel1.model.Produksi;

import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormProduksi extends JFrame {

    private final ProdukDAO produkDAO = new ProdukDAO();
    private final ProduksiDAO produksiDAO = new ProduksiDAO();

    private JTextField txtKode, txtTanggal, txtJumlah, txtKeterangan;
    private JComboBox<Produk> cmbProduk;
    private JTable tabelProduksi;
    private DefaultTableModel model;

    public FormProduksi() {
        setTitle("Manajemen Data Produksi");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        muatProduk();
        tampilkanData();
    }

    private void buatTampilan() {
        JPanel utama = new JPanel(new BorderLayout(10, 10));
        utama.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel judul = new JLabel("DATA PRODUKSI", JLabel.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 24));
        utama.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(5, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Form Produksi"));

        txtKode = new JTextField();
        cmbProduk = new JComboBox<>();
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtJumlah = new JTextField();
        txtKeterangan = new JTextField();

        cmbProduk.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Produk) {
                    Produk p = (Produk) value;
                    setText(p.getKodeProduk() + " - " + p.getNamaProduk());
                }
                return this;
            }
        });

        form.add(new JLabel("Kode Produksi"));
        form.add(txtKode);
        form.add(new JLabel("Pilih Produk"));
        form.add(cmbProduk);
        form.add(new JLabel("Tanggal (YYYY-MM-DD)"));
        form.add(txtTanggal);
        form.add(new JLabel("Jumlah Produksi"));
        form.add(txtJumlah);
        form.add(new JLabel("Keterangan"));
        form.add(txtKeterangan);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnUbah = new JButton("Ubah");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel tombol = new JPanel(new FlowLayout());
        tombol.add(btnSimpan);
        tombol.add(btnUbah);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);

        JPanel bagianAtas = new JPanel(new BorderLayout(10, 10));
        bagianAtas.add(form, BorderLayout.CENTER);
        bagianAtas.add(tombol, BorderLayout.SOUTH);

        model = new DefaultTableModel(
                new String[]{"ID", "Kode Produksi", "Produk",
                    "Tanggal", "Jumlah", "Keterangan"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelProduksi = new JTable(model);
        JScrollPane scroll = new JScrollPane(tabelProduksi);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Produksi"));

        utama.add(bagianAtas, BorderLayout.CENTER);
        utama.add(scroll, BorderLayout.SOUTH);

        // Atur ukuran area tabel dan form
        bagianAtas.setPreferredSize(new Dimension(850, 220));
        scroll.setPreferredSize(new Dimension(850, 250));

        add(utama);

        btnSimpan.addActionListener(e -> simpanProduksi());
        btnUbah.addActionListener(e -> ubahProduksi());
        btnHapus.addActionListener(e -> hapusProduksi());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        tabelProduksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabelProduksi.getSelectedRow();

                if (baris != -1) {
                    txtKode.setText(model.getValueAt(baris, 1).toString());
                    txtTanggal.setText(model.getValueAt(baris, 3).toString());
                    txtJumlah.setText(model.getValueAt(baris, 4).toString());
                    txtKeterangan.setText(
                            model.getValueAt(baris, 5) == null
                            ? "" : model.getValueAt(baris, 5).toString());

                    pilihProdukDariTabel(baris);
                }
            }
        });
    }

    private void muatProduk() {
        cmbProduk.removeAllItems();

        List<Produk> daftar = produkDAO.tampilkanProduk();

        for (Produk produk : daftar) {
            cmbProduk.addItem(produk);
        }
    }

    private void pilihProdukDariTabel(int baris) {
        String namaProduk = model.getValueAt(baris, 2).toString();

        for (int i = 0; i < cmbProduk.getItemCount(); i++) {
            Produk produk = cmbProduk.getItemAt(i);

            if (produk.getNamaProduk().equals(namaProduk)) {
                cmbProduk.setSelectedIndex(i);
                break;
            }
        }
    }

    private Produksi ambilDataForm() {
        if (txtKode.getText().trim().isEmpty()
                || txtTanggal.getText().trim().isEmpty()
                || txtJumlah.getText().trim().isEmpty()) {
            throw new IllegalArgumentException("Lengkapi semua data wajib!");
        }

        Produk produk = (Produk) cmbProduk.getSelectedItem();

        if (produk == null) {
            throw new IllegalArgumentException("Belum ada produk yang dipilih!");
        }

        int jumlah = Integer.parseInt(txtJumlah.getText().trim());

        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah produksi harus lebih dari 0!");
        }

        Produksi produksi = new Produksi();
        produksi.setKodeProduksi(txtKode.getText().trim());
        produksi.setProduk(produk);
        produksi.setTanggalProduksi(
                LocalDate.parse(txtTanggal.getText().trim()));
        produksi.setJumlah(jumlah);
        produksi.setKeterangan(txtKeterangan.getText().trim());

        return produksi;
    }

    private void simpanProduksi() {
        try {
            Produksi produksi = ambilDataForm();

            produksiDAO.tambahProduksi(produksi);

            tampilkanData();
            muatProduk();
            bersihkanForm();

            JOptionPane.showMessageDialog(
                    this, "Data produksi berhasil disimpan!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void ubahProduksi() {
        int baris = tabelProduksi.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih data yang ingin diubah!");
            return;
        }

        try {
            Produksi produksi = ambilDataForm();

            produksi.setIdProduksi(
                    Integer.parseInt(model.getValueAt(baris, 0).toString()));

            produksiDAO.ubahProduksi(produksi);

            tampilkanData();
            muatProduk();
            bersihkanForm();

            JOptionPane.showMessageDialog(
                    this, "Data produksi berhasil diubah!");

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this, "Gagal mengubah: " + e.getMessage());
        }
    }

    private void hapusProduksi() {
        int baris = tabelProduksi.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih data yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus data produksi ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(
                        model.getValueAt(baris, 0).toString());

                produksiDAO.hapusProduksi(id);

                tampilkanData();
                muatProduk();
                bersihkanForm();

                JOptionPane.showMessageDialog(
                        this, "Data produksi berhasil dihapus!");

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        this, "Gagal menghapus: " + e.getMessage());
            }
        }
    }

    private void tampilkanData() {
        model.setRowCount(0);

        List<Produksi> daftar = produksiDAO.tampilkanProduksi();

        for (Produksi produksi : daftar) {
            model.addRow(new Object[]{
                produksi.getIdProduksi(),
                produksi.getKodeProduksi(),
                produksi.getProduk().getNamaProduk(),
                produksi.getTanggalProduksi(),
                produksi.getJumlah(),
                produksi.getKeterangan()
            });
        }
    }

    private void bersihkanForm() {
        txtKode.setText("");
        txtTanggal.setText(LocalDate.now().toString());
        txtJumlah.setText("");
        txtKeterangan.setText("");

        if (cmbProduk.getItemCount() > 0) {
            cmbProduk.setSelectedIndex(0);
        }

        tabelProduksi.clearSelection();
        txtKode.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FormProduksi().setVisible(true);
        });
    }
}
