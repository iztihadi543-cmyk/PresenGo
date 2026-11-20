package com.mycompany.presengo.model;

public class MataKuliah {

    private int id;
    private String kode;
    private String nama;
    private int sks;
    private String dosen;

    public MataKuliah(int id, String kode, String nama, int sks, String dosen) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.dosen = dosen;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = kode; }
    public String getNama() { return nama; }
    public void setNama(String nama) { this.nama = nama; }
    public int getSks() { return sks; }
    public void setSks(int sks) { this.sks = sks; }
    public String getDosen() { return dosen; }
    public void setDosen(String dosen) { this.dosen = dosen; }

    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
