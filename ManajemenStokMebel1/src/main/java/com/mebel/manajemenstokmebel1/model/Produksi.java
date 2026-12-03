
package com.mebel.manajemenstokmebel1.model;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.Duration;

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

    // Atribut tambahan
    @Column(name = "waktu_mulai")
    private LocalTime waktuMulai;

    @Column(name = "waktu_selesai")
    private LocalTime waktuSelesai;

    @Column(name = "status_produksi")
    private String statusProduksi = "Direncanakan";

    @Column(name = "durasi_menit")
    private Integer durasiMenit;

    public Produksi() {
    }

    @PrePersist
    @PreUpdate
    public void hitungDurasi() {
        if (waktuMulai != null && waktuSelesai != null) {
            Duration durasi = Duration.between(
                    waktuMulai, waktuSelesai);

            if (durasi.isNegative()) {
                durasi = durasi.plusDays(1);
            }

            durasiMenit = (int) durasi.toMinutes();
        } else {
            durasiMenit = null;
        }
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

    public LocalTime getWaktuMulai() {
        return waktuMulai;
    }

    public void setWaktuMulai(LocalTime waktuMulai) {
        this.waktuMulai = waktuMulai;
    }

    public LocalTime getWaktuSelesai() {
        return waktuSelesai;
    }

    public void setWaktuSelesai(LocalTime waktuSelesai) {
        this.waktuSelesai = waktuSelesai;
    }

    public String getStatusProduksi() {
        return statusProduksi;
    }

    public void setStatusProduksi(String statusProduksi) {
        this.statusProduksi = statusProduksi;
    }

    public Integer getDurasiMenit() {
        return durasiMenit;
    }

    public void setDurasiMenit(Integer durasiMenit) {
        this.durasiMenit = durasiMenit;
    }
}
