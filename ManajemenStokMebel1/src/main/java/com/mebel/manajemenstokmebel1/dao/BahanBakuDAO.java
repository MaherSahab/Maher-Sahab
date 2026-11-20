package com.mebel.manajemenstokmebel1.dao;

import com.mebel.manajemenstokmebel1.model.BahanBaku;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import java.util.List;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
@Transactional
public class BahanBakuDAO {

    @PersistenceContext
    private EntityManager entityManager;

    // Menambahkan data
    public void tambahBahanBaku(BahanBaku bahan) {
        entityManager.persist(bahan);
    }

    // Menampilkan data
    @Transactional(readOnly = true)
    public List<BahanBaku> tampilkanBahanBaku() {
        return entityManager.createQuery(
                "FROM BahanBaku ORDER BY idBahan",
                BahanBaku.class
        ).getResultList();
    }

    // Mengubah data
    public void ubahBahanBaku(BahanBaku bahan) {
        entityManager.merge(bahan);
    }

    // Menghapus data
    public void hapusBahanBaku(int id) {
        BahanBaku bahan = entityManager.find(BahanBaku.class, id);

        if (bahan != null) {
            entityManager.remove(bahan);
        }
    }
}
