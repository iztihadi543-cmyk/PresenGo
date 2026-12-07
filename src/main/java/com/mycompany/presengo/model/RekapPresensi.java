package com.mycompany.presengo.model;

/**
 * Rekap kehadiran seorang mahasiswa
 * pada satu mata kuliah.
 */
public class RekapPresensi {

    // Atribut
    private String nim;
    private String nama;
    private int hadir;
    private int izin;
    private int sakit;
    private int alpa;
    private int totalSesi;

    // Constructor
    public RekapPresensi(
            String nim,
            String nama,
            int hadir,
            int izin,
            int sakit,
            int alpa,
            int totalSesi
    ) {
        this.nim = nim;
        this.nama = nama;
        this.hadir = hadir;
        this.izin = izin;
        this.sakit = sakit;
        this.alpa = alpa;
        this.totalSesi = totalSesi;
    }

    // Getter
    public String getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public int getHadir() {
        return hadir;
    }

    public int getIzin() {
        return izin;
    }

    public int getSakit() {
        return sakit;
    }

    public int getAlpa() {
        return alpa;
    }

    public int getTotalSesi() {
        return totalSesi;
    }

    // Menghitung persentase kehadiran
    public String getPersentase() {

        if (totalSesi == 0) {
            return "0%";
        }

        return String.format(
                "%.1f%%",
                hadir * 100.0 / totalSesi
        );
    }
}
