package com.mycompany.presengo.model;

/**
 * Kelas induk (superclass) abstrak untuk menyimpan identitas dasar pengguna.
 * Tidak diinstansiasi langsung; diwariskan oleh {@link Mahasiswa}.
 */
public abstract class Pengguna {

    private String nama;
    private String nim;

    /**
     * Membuat objek Pengguna dengan nama dan NPM.
     *
     * @param nama nama lengkap pengguna
     * @param nim  nomor induk / NPM pengguna
     */
    public Pengguna(String nama, String nim) {
        this.nama = nama;
        this.nim = nim;
    }

    /** @return nama lengkap pengguna */
    public String getNama() {
        return nama;
    }

    /** @param nama nama lengkap pengguna baru */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return NPM pengguna */
    public String getNim() {
        return nim;
    }

    /** @param nim NPM pengguna baru */
    public void setNim(String nim) {
        this.nim = nim;
    }
}
