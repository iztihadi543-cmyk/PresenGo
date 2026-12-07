package com.mycompany.presengo.model;

public class MataKuliah implements Validatable {

    // Atribut
    private int id;
    private String kode;
    private String nama;
    private int sks;
    private String dosen;

    // Constructor
    public MataKuliah(int id, String kode, String nama, int sks, String dosen) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.dosen = dosen;
    }

    // Getter dan Setter
    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public int getSks() {
        return sks;
    }

    public void setSks(int sks) {
        this.sks = sks;
    }

    public String getDosen() {
        return dosen;
    }

    public void setDosen(String dosen) {
        this.dosen = dosen;
    }

    @Override
    public void validasi() {
        if (kode == null || kode.isBlank()
                || nama == null || nama.isBlank()
                || dosen == null || dosen.isBlank()) {
            throw new IllegalArgumentException("Semua data mata kuliah harus diisi!");
        }
        if (nama.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Nama mata kuliah tidak boleh mengandung angka!");
        }
        if (dosen.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Nama dosen tidak boleh mengandung angka!");
        }
        if (sks <= 0 || sks > 6) {
            throw new IllegalArgumentException("SKS harus antara 1 - 6!");
        }
    }

    // Menampilkan kode dan nama mata kuliah
    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
