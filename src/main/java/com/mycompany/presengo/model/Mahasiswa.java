package com.mycompany.presengo.model;

public class Mahasiswa extends Pengguna implements Validatable {

    private int id;
    private String programStudi;
    private int angkatan;

    public Mahasiswa(int id, String nama, String nim, String programStudi, int angkatan) {
        super(nama, nim);
        this.id = id;
        this.programStudi = programStudi;
        this.angkatan = angkatan;
    }

    public Mahasiswa(String nama, String nim, String programStudi, int angkatan) {
        this(0, nama, nim, programStudi, angkatan);
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getProgramStudi() {
        return programStudi;
    }

    public void setProgramStudi(String programStudi) {
        this.programStudi = programStudi;
    }

    public int getAngkatan() {
        return angkatan;
    }

    public void setAngkatan(int angkatan) {
        this.angkatan = angkatan;
    }

    @Override
    public void validasi() {
        if (getNama() == null || getNama().isBlank()
                || getNim() == null || getNim().isBlank()
                || programStudi == null || programStudi.isBlank()) {
            throw new IllegalArgumentException("Semua data mahasiswa harus diisi!");
        }
        if (!getNim().matches("\\d+")) {
            throw new IllegalArgumentException("NPM harus berupa angka!");
        }
        if (getNama().matches(".*\\d.*")) {
            throw new IllegalArgumentException("Nama mahasiswa tidak boleh mengandung angka!");
        }
        if (programStudi.matches(".*\\d.*")) {
            throw new IllegalArgumentException("Program studi tidak boleh mengandung angka!");
        }
        if (angkatan <= 0) {
            throw new IllegalArgumentException("Angkatan harus lebih dari 0!");
        }
    }

    @Override
    public String toString() {
        return getNim() + " - " + getNama();
    }
}
