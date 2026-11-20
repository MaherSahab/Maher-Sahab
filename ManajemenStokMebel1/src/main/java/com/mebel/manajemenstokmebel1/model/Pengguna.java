
package com.mebel.manajemenstokmebel1.model;

import jakarta.persistence.*;

@Entity
@Table(name = "pengguna")
public class Pengguna {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_pengguna")
    private int idPengguna;

    @Column(name = "username")
    private String username;

    @Column(name = "password")
    private String password;

    public int getIdPengguna() {
        return idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}