package com.mycompany.presengo.model;

/**
 * Kelas induk (superclass) untuk data identitas seseorang.
 * Dibuat abstract karena tidak pernah dibuat objeknya secara langsung;
 * yang dibuat selalu turunannya, yaitu {@link Mahasiswa}.
 */
public abstract class Pengguna {

    private String nama;
    private String nim;

    public Pengguna(String nama, String nim) {
        this.nama = nama;
        this.nim = nim;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getNim() {
        return nim;
    }

    public void setNim(String nim) {
        this.nim = nim;
    }
}
