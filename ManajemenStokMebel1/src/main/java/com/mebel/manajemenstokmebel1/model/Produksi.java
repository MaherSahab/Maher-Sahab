
package com.mebel.manajemenstokmebel1.model;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "produksi")
public class Produksi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produksi")
    private int idProduksi;

    @Column(name = "kode_produksi", nullable = false, unique = true)
    private String kodeProduksi;

    @ManyToOne
    @JoinColumn(name = "id_produk", nullable = false)
    private Produk produk;

    @Column(name = "tanggal_produksi", nullable = false)
    private LocalDate tanggalProduksi;

    @Column(name = "jumlah", nullable = false)
    private int jumlah;

    @Column(name = "keterangan")
    private String keterangan;

    public Produksi() {
    }

    public int getIdProduksi() {
        return idProduksi;
    }
    
    public void setIdProduksi(int idProduksi) {
        this.idProduksi = idProduksi;
    }

    public String getKodeProduksi() {
        return kodeProduksi;
    }

    public void setKodeProduksi(String kodeProduksi) {
        this.kodeProduksi = kodeProduksi;
    }

    public Produk getProduk() {
        return produk;
    }

    public void setProduk(Produk produk) {
        this.produk = produk;
    }

    public LocalDate getTanggalProduksi() {
        return tanggalProduksi;
    }

    public void setTanggalProduksi(LocalDate tanggalProduksi) {
        this.tanggalProduksi = tanggalProduksi;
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
