
package com.mebel.manajemenstokmebel1.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "barang_keluar")
public class BarangKeluar {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_keluar")
    private int idKeluar;

    @ManyToOne
    @JoinColumn(name = "id_bahan", nullable = false)
    private BahanBaku bahanBaku;

    @Column(name = "tanggal", nullable = false)
    private LocalDate tanggal;

    @Column(name = "jumlah", nullable = false)
    private int jumlah;

    @Column(name = "keterangan")
    private String keterangan;

    public BarangKeluar() {
    }

    public int getIdKeluar() {
        return idKeluar;
    }

    public BahanBaku getBahanBaku() {
        return bahanBaku;
    }

    public void setBahanBaku(BahanBaku bahanBaku) {
        this.bahanBaku = bahanBaku;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public void setTanggal(LocalDate tanggal) {
        this.tanggal = tanggal;
    }

    public int getJumlah() {
        return jumlah;
    }

    public void setJumlah(int jumlah) {
        this.jumlah = jumlah;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public void setKeterangan(String keterangan) {
        this.keterangan = keterangan;
    }
}
