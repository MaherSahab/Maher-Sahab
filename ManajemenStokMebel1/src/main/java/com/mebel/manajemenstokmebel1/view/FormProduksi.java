
package com.mebel.manajemenstokmebel1.view;

import com.mebel.manajemenstokmebel1.dao.ProdukDAO;
import com.mebel.manajemenstokmebel1.dao.ProduksiDAO;
import com.mebel.manajemenstokmebel1.model.Produk;
import com.mebel.manajemenstokmebel1.model.Produksi;

import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormProduksi extends JFrame {

    private final ProdukDAO produkDAO = new ProdukDAO();
    private final ProduksiDAO produksiDAO = new ProduksiDAO();

    private JTextField txtKode, txtTanggal, txtJumlah, txtKeterangan;
    private JTextField txtMulai, txtSelesai;
    private JComboBox<Produk> cmbProduk;
    private JComboBox<String> cmbStatus;
    private JTable tabelProduksi;
    private DefaultTableModel model;

    private final DateTimeFormatter formatJam =
            DateTimeFormatter.ofPattern("HH:mm");

    public FormProduksi() {
        setTitle("Manajemen Data Produksi");
        setSize(1100, 750);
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

        JPanel form = new JPanel(new GridLayout(9, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Form Produksi"));

        txtKode = new JTextField();
        cmbProduk = new JComboBox<>();
        txtTanggal = new JTextField(LocalDate.now().toString());
        txtJumlah = new JTextField();
        txtKeterangan = new JTextField();

        txtMulai = new JTextField();
        txtSelesai = new JTextField();

        cmbStatus = new JComboBox<>(new String[]{
            "Direncanakan",
            "Berlangsung",
            "Selesai"
        });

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

        form.add(new JLabel("Waktu Mulai (HH:mm)"));
        form.add(txtMulai);

        form.add(new JLabel("Waktu Selesai (HH:mm)"));
        form.add(txtSelesai);

        form.add(new JLabel("Status Produksi"));
        form.add(cmbStatus);

        form.add(new JLabel("Keterangan"));
        form.add(txtKeterangan);

        form.add(new JLabel("Format Waktu"));
        form.add(new JLabel("Contoh: 08:00 atau 15:30"));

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
                new String[]{
                    "ID", "Kode Produksi", "Produk",
                    "Tanggal", "Jumlah", "Mulai",
                    "Selesai", "Status", "Durasi (Menit)",
                    "Keterangan"
                }, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelProduksi = new JTable(model);
        tabelProduksi.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);

        JScrollPane scroll = new JScrollPane(tabelProduksi);
        scroll.setBorder(BorderFactory.createTitledBorder("Daftar Produksi"));

        utama.add(bagianAtas, BorderLayout.CENTER);
        utama.add(scroll, BorderLayout.SOUTH);

        bagianAtas.setPreferredSize(new Dimension(1000, 380));
        scroll.setPreferredSize(new Dimension(1000, 250));

        add(utama);

        btnSimpan.addActionListener(e -> simpanProduksi());
        btnUbah.addActionListener(e -> ubahProduksi());
        btnHapus.addActionListener(e -> hapusProduksi());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        tabelProduksi.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabelProduksi.getSelectedRow();

                if (baris != -1) {
                    isiFormDariTabel(baris);
                }
            }
        });
    }

    private void isiFormDariTabel(int baris) {
        txtKode.setText(model.getValueAt(baris, 1).toString());
        txtTanggal.setText(model.getValueAt(baris, 3).toString());
        txtJumlah.setText(model.getValueAt(baris, 4).toString());

        txtMulai.setText(nilaiTeks(baris, 5));
        txtSelesai.setText(nilaiTeks(baris, 6));

        cmbStatus.setSelectedItem(model.getValueAt(baris, 7));

        txtKeterangan.setText(nilaiTeks(baris, 9));

        String namaProduk = model.getValueAt(baris, 2).toString();

        for (int i = 0; i < cmbProduk.getItemCount(); i++) {
            Produk produk = cmbProduk.getItemAt(i);

            if (produk.getNamaProduk().equals(namaProduk)) {
                cmbProduk.setSelectedIndex(i);
                break;
            }
        }
    }

    private String nilaiTeks(int baris, int kolom) {
        Object nilai = model.getValueAt(baris, kolom);
        return nilai == null ? "" : nilai.toString();
    }

    private void muatProduk() {
        cmbProduk.removeAllItems();

        List<Produk> daftar = produkDAO.tampilkanProduk();

        for (Produk produk : daftar) {
            cmbProduk.addItem(produk);
        }
    }

    private Produksi ambilDataForm() {
        if (txtKode.getText().trim().isEmpty()
                || txtTanggal.getText().trim().isEmpty()
                || txtJumlah.getText().trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Lengkapi semua data wajib!");
        }

        Produk produk = (Produk) cmbProduk.getSelectedItem();

        if (produk == null) {
            throw new IllegalArgumentException(
                    "Belum ada produk yang dipilih!");
        }

        int jumlah = Integer.parseInt(txtJumlah.getText().trim());

        if (jumlah <= 0) {
            throw new IllegalArgumentException(
                    "Jumlah produksi harus lebih dari 0!");
        }

        LocalDate tanggal = LocalDate.parse(
                txtTanggal.getText().trim());

        LocalTime mulai = parseWaktu(txtMulai.getText());
        LocalTime selesai = parseWaktu(txtSelesai.getText());

        String status = cmbStatus.getSelectedItem().toString();

        if (mulai == null && selesai != null) {
            throw new IllegalArgumentException(
                    "Isi waktu mulai terlebih dahulu!");
        }

        if (mulai != null && selesai == null
                && status.equals("Selesai")) {
            throw new IllegalArgumentException(
                    "Isi waktu selesai untuk produksi yang sudah selesai!");
        }

        if (selesai != null && mulai == null) {
            throw new IllegalArgumentException(
                    "Waktu mulai wajib diisi jika waktu selesai diisi!");
        }

        Produksi produksi = new Produksi();

        produksi.setKodeProduksi(txtKode.getText().trim());
        produksi.setProduk(produk);
        produksi.setTanggalProduksi(tanggal);
        produksi.setJumlah(jumlah);
        produksi.setKeterangan(txtKeterangan.getText().trim());

        produksi.setWaktuMulai(mulai);
        produksi.setWaktuSelesai(selesai);
        produksi.setStatusProduksi(status);

        return produksi;
    }

    private LocalTime parseWaktu(String nilai) {
        if (nilai == null || nilai.trim().isEmpty()) {
            return null;
        }

        return LocalTime.parse(nilai.trim(), formatJam);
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
                produksi.getWaktuMulai(),
                produksi.getWaktuSelesai(),
                produksi.getStatusProduksi(),
                produksi.getDurasiMenit(),
                produksi.getKeterangan()
            });
        }
    }

    private void bersihkanForm() {
        txtKode.setText("");
        txtTanggal.setText(LocalDate.now().toString());
        txtJumlah.setText("");
        txtMulai.setText("");
        txtSelesai.setText("");
        txtKeterangan.setText("");

        cmbStatus.setSelectedItem("Direncanakan");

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
