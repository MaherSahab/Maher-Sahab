
package com.mebel.manajemenstokmebel1.model;

import jakarta.persistence.*;

@Entity
@Table(name = "detail_produksi")
public class DetailProduksi {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_detail")
    private int idDetail;

    @ManyToOne
    @JoinColumn(name = "id_produksi", nullable = false)
    private Produksi produksi;

    @ManyToOne
    @JoinColumn(name = "id_bahan", nullable = false)
    private BahanBaku bahanBaku;

    @Column(name = "jumlah_pakai", nullable = false)
    private int jumlahPakai;

    public DetailProduksi() {
    }

    public int getIdDetail() {
        return idDetail;
    }

    public Produksi getProduksi() {
        return produksi;
    }

    public void setProduksi(Produksi produksi) {
        this.produksi = produksi;
    }

    public BahanBaku getBahanBaku() {
        return bahanBaku;
    }

    public void setBahanBaku(BahanBaku bahanBaku) {
        this.bahanBaku = bahanBaku;
    }

    public int getJumlahPakai() {
        return jumlahPakai;
    }

    public void setJumlahPakai(int jumlahPakai) {
        this.jumlahPakai = jumlahPakai;
    }
}
