
package com.mebel.manajemenstokmebel1.view;

import com.mebel.manajemenstokmebel1.config.HibernateUtil;
import com.mebel.manajemenstokmebel1.dao.BarangKeluarDAO;
import com.mebel.manajemenstokmebel1.model.BarangKeluar;
import com.mebel.manajemenstokmebel1.model.BahanBaku;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.time.LocalDate;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import org.hibernate.Session;

public class FormBarangKeluar extends JFrame {

    private JComboBox<BahanBaku> cmbBahan;
    private JTextField txtTanggal, txtJumlah, txtKeterangan;
    private DefaultTableModel model;
    private final BarangKeluarDAO dao = new BarangKeluarDAO();

    public FormBarangKeluar() {
        setTitle("Form Barang Keluar");
        setSize(850, 500);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        JPanel baris1 = new JPanel(new FlowLayout(FlowLayout.LEFT));

        cmbBahan = new JComboBox<>();
        cmbBahan.setPreferredSize(new java.awt.Dimension(190, 25));

        txtTanggal = new JTextField(LocalDate.now().toString(), 10);
        txtJumlah = new JTextField(8);

        baris1.add(new JLabel("Bahan Baku:"));
        baris1.add(cmbBahan);
        baris1.add(new JLabel("Tanggal:"));
        baris1.add(txtTanggal);
        baris1.add(new JLabel("Jumlah:"));
        baris1.add(txtJumlah);

        JPanel baris2 = new JPanel(new FlowLayout(FlowLayout.LEFT));

        txtKeterangan = new JTextField(30);

        JButton btnSimpan = new JButton("Simpan");
        JButton btnBersihkan = new JButton("Bersihkan");

        baris2.add(new JLabel("Keterangan:"));
        baris2.add(txtKeterangan);
        baris2.add(btnSimpan);
        baris2.add(btnBersihkan);

        JPanel panelAtas = new JPanel(new GridLayout(2, 1));
        panelAtas.add(baris1);
        panelAtas.add(baris2);

        model = new DefaultTableModel(
                new String[]{"ID", "Kode Bahan", "Nama Bahan",
                    "Tanggal", "Jumlah", "Keterangan"}, 0);

        JTable tabel = new JTable(model);

        add(panelAtas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        btnSimpan.addActionListener(e -> simpan());
        btnBersihkan.addActionListener(e -> bersihkan());

        muatBahan();
        muatTabel();
    }

    private void muatBahan() {
        cmbBahan.removeAllItems();

        try (Session session = HibernateUtil.getSessionFactory().openSession()) {
            List<BahanBaku> daftar = session.createQuery(
                    "FROM BahanBaku ORDER BY namaBahan",
                    BahanBaku.class).list();

            for (BahanBaku bahan : daftar) {
                cmbBahan.addItem(bahan);
            }
        }

        cmbBahan.setRenderer(new DefaultListCellRenderer() {
            @Override
            public java.awt.Component getListCellRendererComponent(
                    JList<?> list, Object value, int index,
                    boolean isSelected, boolean cellHasFocus) {

                super.getListCellRendererComponent(
                        list, value, index, isSelected, cellHasFocus);

                if (value instanceof BahanBaku) {
                    BahanBaku b = (BahanBaku) value;
                    setText(b.getKodeBahan() + " - " + b.getNamaBahan());
                }
                return this;
            }
        });
    }

    private void muatTabel() {
        model.setRowCount(0);

        List<BarangKeluar> daftar = dao.tampilkanBarangKeluar();

        for (BarangKeluar bk : daftar) {
            model.addRow(new Object[]{
                bk.getIdKeluar(),
                bk.getBahanBaku().getKodeBahan(),
                bk.getBahanBaku().getNamaBahan(),
                bk.getTanggal(),
                bk.getJumlah(),
                bk.getKeterangan()
            });
        }
    }

    private void simpan() {
        try {
            BahanBaku bahan = (BahanBaku) cmbBahan.getSelectedItem();

            if (bahan == null) {
                JOptionPane.showMessageDialog(this, "Pilih bahan baku!");
                return;
            }

            LocalDate tanggal = LocalDate.parse(txtTanggal.getText().trim());
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());

            BarangKeluar bk = new BarangKeluar();
            bk.setBahanBaku(bahan);
            bk.setTanggal(tanggal);
            bk.setJumlah(jumlah);
            bk.setKeterangan(txtKeterangan.getText().trim());

            dao.tambahBarangKeluar(bk);

            JOptionPane.showMessageDialog(this,
                    "Barang keluar berhasil disimpan!");

            bersihkan();
            muatBahan();
            muatTabel();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan: " + ex.getMessage());
        }
    }

    private void bersihkan() {
        txtTanggal.setText(LocalDate.now().toString());
        txtJumlah.setText("");
        txtKeterangan.setText("");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() ->
                new FormBarangKeluar().setVisible(true));
    }
}
