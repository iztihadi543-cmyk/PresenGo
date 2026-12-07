package com.mycompany.presengo.model;

import java.time.LocalDate;

/**
 * Menyimpan informasi sesi presensi
 * pada suatu mata kuliah.
 */
public class SesiPresensi {

    // Konstanta status sesi
    public static final String DIBUKA = "DIBUKA";
    public static final String DITUTUP = "DITUTUP";

    // Atribut
    private int id;
    private MataKuliah mataKuliah;
    private int pertemuan;
    private LocalDate tanggal;
    private String topik;
    private String status;
    private String token;

    // Constructor
    public SesiPresensi(
            int id,
            MataKuliah mataKuliah,
            int pertemuan,
            LocalDate tanggal,
            String topik,
            String status,
            String token
    ) {
        this.id = id;
        this.mataKuliah = mataKuliah;
        this.pertemuan = pertemuan;
        this.tanggal = tanggal;
        this.topik = topik;
        this.status = status;
        this.token = token;
    }

    // Getter
    public int getId() {
        return id;
    }

    public MataKuliah getMataKuliah() {
        return mataKuliah;
    }

    public String getNamaMataKuliah() {
        return mataKuliah.toString();
    }

    public int getPertemuan() {
        return pertemuan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getTopik() {
        return topik;
    }

    public String getStatus() {
        return status;
    }

    public String getToken() {
        return token;
    }

    // Setter
    public void setStatus(String status) {
        this.status = status;
    }

    public void setToken(String token) {
        this.token = token;
    }

    // Memeriksa apakah sesi sedang dibuka
    public boolean isDibuka() {
        return DIBUKA.equals(status);
    }

    // Menampilkan informasi sesi presensi
    @Override
    public String toString() {
        return mataKuliah.getKode()
                + " | Pertemuan " + pertemuan
                + " | " + tanggal;
    }
}
