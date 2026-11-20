package com.mycompany.presengo.model;

public class Mahasiswa extends Pengguna {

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

    public Mahasiswa(String nama, String nim) {
        this(nama, nim, "-", 0);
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

    public void tampilkanIdentitas() {
        System.out.println("Nama: " + getNama());
        System.out.println("NIM: " + getNim());
        System.out.println("Program Studi: " + programStudi);
        System.out.println("Angkatan: " + angkatan);
    }

    @Override
    public String toString() {
        return getNim() + " - " + getNama();
    }
}
