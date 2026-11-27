
package com.mebel.manajemenstokmebel1.model;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "produk")
public class Produk {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_produk")
    private int idProduk;

    @Column(name = "kode_produk", nullable = false, unique = true)
    private String kodeProduk;

    @Column(name = "nama_produk", nullable = false)
    private String namaProduk;

    @Column(name = "harga", nullable = false)
    private BigDecimal harga;

    @Column(name = "stok", nullable = false)
    private int stok;

    public Produk() {
    }

    public int getIdProduk() {
        return idProduk;
    }
    
    public void setIdProduk(int idProduk) {
        this.idProduk = idProduk;
    }

    public String getKodeProduk() {
        return kodeProduk;
    }

    public void setKodeProduk(String kodeProduk) {
        this.kodeProduk = kodeProduk;
    }

    public String getNamaProduk() {
        return namaProduk;
    }

    public void setNamaProduk(String namaProduk) {
        this.namaProduk = namaProduk;
    }

    public BigDecimal getHarga() {
        return harga;
    }

    public void setHarga(BigDecimal harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }
}
