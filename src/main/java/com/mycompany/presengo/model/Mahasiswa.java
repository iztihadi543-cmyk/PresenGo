package com.mycompany.presengo.model;

public class Mahasiswa extends Pengguna {
    private String programStudi;
    private int angkatan;

    public Mahasiswa(String nama, String nim, String programStudi, int angkatan) {
        super(nama, nim);

        this.programStudi = programStudi;
        this.angkatan = angkatan;
    }

    public String getProgramStudi(){
        return programStudi;
    }

    public void setprogramStudi(String programStudi) {
        this.programStudi = programStudi;
    }

    public int getAngkatan(){
        return angkatan;
    }

    public void setAngkatan (int angkatan) {
        this.angkatan = angkatan;
    }

    public void tampilkaninfo(){
        System.out.println("Nama: " + getNama());
        System.out.println("NIM: " + getNim());
        System.out.println("Program Studi: " + programStudi);
        System.out.println("Angkatan:" + angkatan);
    }
}