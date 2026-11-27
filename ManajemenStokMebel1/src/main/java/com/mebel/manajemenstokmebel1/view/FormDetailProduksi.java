
package com.mebel.manajemenstokmebel1.view;

import com.mebel.manajemenstokmebel1.config.SpringConfig;
import com.mebel.manajemenstokmebel1.dao.BahanBakuDAO;
import com.mebel.manajemenstokmebel1.dao.DetailProduksiDAO;
import com.mebel.manajemenstokmebel1.dao.ProduksiDAO;
import com.mebel.manajemenstokmebel1.model.BahanBaku;
import com.mebel.manajemenstokmebel1.model.DetailProduksi;
import com.mebel.manajemenstokmebel1.model.Produksi;

import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormDetailProduksi extends JFrame {

    private final BahanBakuDAO bahanDAO =
            SpringConfig.getContext().getBean(BahanBakuDAO.class);

    private final ProduksiDAO produksiDAO = new ProduksiDAO();
    private final DetailProduksiDAO detailDAO = new DetailProduksiDAO();

    private JComboBox<Produksi> cmbProduksi;
    private JComboBox<BahanBaku> cmbBahan;
    private JTextField txtJumlah;
    private JTable tabelDetail;
    private DefaultTableModel model;

    private boolean sedangMemuat = false;

    public FormDetailProduksi() {
        setTitle("Manajemen Detail Produksi");
        setSize(850, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        buatTampilan();
        muatProduksi();
        muatBahanBaku();
        tampilkanData();
    }

    private void buatTampilan() {
        JPanel utama = new JPanel(new BorderLayout(10, 10));
        utama.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JLabel judul = new JLabel("DETAIL PRODUKSI", JLabel.CENTER);
        judul.setFont(new Font("Arial", Font.BOLD, 24));
        utama.add(judul, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(3, 2, 10, 10));
        form.setBorder(BorderFactory.createTitledBorder("Form Detail Produksi"));

        cmbProduksi = new JComboBox<>();
        cmbBahan = new JComboBox<>();
        txtJumlah = new JTextField();

        cmbProduksi.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof Produksi) {
                    Produksi p = (Produksi) value;
                    setText(p.getKodeProduksi() + " - "
                            + p.getProduk().getNamaProduk());
                }
                return this;
            }
        });

        cmbBahan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof BahanBaku) {
                    BahanBaku b = (BahanBaku) value;
                    setText(b.getKodeBahan() + " - " + b.getNamaBahan()
                            + " (Stok: " + b.getStok()
                            + " " + b.getSatuan() + ")");
                }
                return this;
            }
        });

        form.add(new JLabel("Pilih Produksi"));
        form.add(cmbProduksi);
        form.add(new JLabel("Pilih Bahan Baku"));
        form.add(cmbBahan);
        form.add(new JLabel("Jumlah Pemakaian"));
        form.add(txtJumlah);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnHapus = new JButton("Hapus");
        JButton btnBersihkan = new JButton("Bersihkan");

        JPanel tombol = new JPanel(new FlowLayout());
        tombol.add(btnSimpan);
        tombol.add(btnHapus);
        tombol.add(btnBersihkan);

        JPanel bagianAtas = new JPanel(new BorderLayout(10, 10));
        bagianAtas.add(form, BorderLayout.CENTER);
        bagianAtas.add(tombol, BorderLayout.SOUTH);

        model = new DefaultTableModel(
                new String[]{"ID Detail", "Kode Bahan", "Nama Bahan",
                    "Satuan", "Jumlah Pakai"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tabelDetail = new JTable(model);

        JScrollPane scroll = new JScrollPane(tabelDetail);
        scroll.setBorder(BorderFactory.createTitledBorder(
                "Daftar Bahan Baku yang Digunakan"));

        utama.add(bagianAtas, BorderLayout.CENTER);
        utama.add(scroll, BorderLayout.SOUTH);

        bagianAtas.setPreferredSize(new Dimension(800, 170));
        scroll.setPreferredSize(new Dimension(800, 250));

        add(utama);

        btnSimpan.addActionListener(e -> simpanDetail());
        btnHapus.addActionListener(e -> hapusDetail());
        btnBersihkan.addActionListener(e -> bersihkanForm());

        cmbProduksi.addActionListener(e -> {
            if (!sedangMemuat) {
                tampilkanData();
                bersihkanForm();
            }
        });

        tabelDetail.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                int baris = tabelDetail.getSelectedRow();

                if (baris != -1) {
                    String kodeBahan =
                            model.getValueAt(baris, 1).toString();

                    for (int i = 0; i < cmbBahan.getItemCount(); i++) {
                        BahanBaku bahan = cmbBahan.getItemAt(i);

                        if (bahan.getKodeBahan().equals(kodeBahan)) {
                            cmbBahan.setSelectedIndex(i);
                            break;
                        }
                    }

                    txtJumlah.setText(
                            model.getValueAt(baris, 4).toString());
                }
            }
        });
    }

    private void muatProduksi() {
        sedangMemuat = true;
        cmbProduksi.removeAllItems();

        List<Produksi> daftar = produksiDAO.tampilkanProduksi();

        for (Produksi produksi : daftar) {
            cmbProduksi.addItem(produksi);
        }

        sedangMemuat = false;
    }

    private void muatBahanBaku() {
        cmbBahan.removeAllItems();

        List<BahanBaku> daftar = bahanDAO.tampilkanBahanBaku();

        for (BahanBaku bahan : daftar) {
            cmbBahan.addItem(bahan);
        }
    }

    private void tampilkanData() {
        model.setRowCount(0);

        Produksi produksi =
                (Produksi) cmbProduksi.getSelectedItem();

        if (produksi == null) {
            return;
        }

        List<DetailProduksi> daftar =
                detailDAO.tampilkanDetail(produksi.getIdProduksi());

        for (DetailProduksi detail : daftar) {
            BahanBaku bahan = detail.getBahanBaku();

            model.addRow(new Object[]{
                detail.getIdDetail(),
                bahan.getKodeBahan(),
                bahan.getNamaBahan(),
                bahan.getSatuan(),
                detail.getJumlahPakai()
            });
        }
    }

    private void simpanDetail() {
        try {
            Produksi produksi =
                    (Produksi) cmbProduksi.getSelectedItem();

            BahanBaku bahan =
                    (BahanBaku) cmbBahan.getSelectedItem();

            if (produksi == null || bahan == null) {
                throw new IllegalArgumentException(
                        "Pilih produksi dan bahan baku terlebih dahulu!");
            }

            if (txtJumlah.getText().trim().isEmpty()) {
                throw new IllegalArgumentException(
                        "Jumlah pemakaian harus diisi!");
            }

            int jumlah =
                    Integer.parseInt(txtJumlah.getText().trim());

            if (jumlah <= 0) {
                throw new IllegalArgumentException(
                        "Jumlah pemakaian harus lebih dari 0!");
            }

            int jumlahSebelum = detailDAO.tampilkanDetail(
                    produksi.getIdProduksi()).size();

            detailDAO.tambahDetail(
                    produksi.getIdProduksi(),
                    bahan.getIdBahan(),
                    jumlah
            );

            List<DetailProduksi> hasil = detailDAO.tampilkanDetail(
                    produksi.getIdProduksi());

            tampilkanData();
            muatBahanBaku();

            if (hasil.size() > jumlahSebelum) {
                bersihkanForm();
                JOptionPane.showMessageDialog(
                        this, "Detail produksi berhasil disimpan!");
            } else {
                JOptionPane.showMessageDialog(
                        this, "Data gagal disimpan. Periksa stok bahan baku dan konsol NetBeans.");
            }

        } catch (Exception e) {
            JOptionPane.showMessageDialog(
                    this, "Gagal menyimpan: " + e.getMessage());
        }
    }

    private void hapusDetail() {
        int baris = tabelDetail.getSelectedRow();

        if (baris == -1) {
            JOptionPane.showMessageDialog(
                    this, "Pilih detail yang ingin dihapus!");
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus detail produksi ini?",
                "Konfirmasi",
                JOptionPane.YES_NO_OPTION);

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(
                        model.getValueAt(baris, 0).toString());

                Produksi produksi =
                        (Produksi) cmbProduksi.getSelectedItem();

                int jumlahSebelum = detailDAO.tampilkanDetail(
                        produksi.getIdProduksi()).size();

                detailDAO.hapusDetail(id);

                List<DetailProduksi> hasil = detailDAO.tampilkanDetail(
                        produksi.getIdProduksi());

                tampilkanData();
                muatBahanBaku();

                if (hasil.size() < jumlahSebelum) {
                    bersihkanForm();
                    JOptionPane.showMessageDialog(
                            this, "Detail berhasil dihapus dan stok bahan baku dikembalikan!");
                } else {
                    JOptionPane.showMessageDialog(
                            this, "Data gagal dihapus. Periksa konsol NetBeans.");
                }

            } catch (Exception e) {
                JOptionPane.showMessageDialog(
                        this, "Gagal menghapus: " + e.getMessage());
            }
        }
    }

    private void bersihkanForm() {
        txtJumlah.setText("");
        tabelDetail.clearSelection();

        if (cmbBahan.getItemCount() > 0) {
            cmbBahan.setSelectedIndex(0);
        }

        txtJumlah.requestFocus();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new FormDetailProduksi().setVisible(true);
        });
    }
}
