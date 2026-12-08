package com.mycompany.presengo.model;

import java.time.LocalDate;

/**
 * Model data sesi presensi pada suatu mata kuliah.
 */
public class SesiPresensi {

    public static final String DIBUKA = "DIBUKA";
    public static final String DITUTUP = "DITUTUP";

    private int id;
    private MataKuliah mataKuliah;
    private int pertemuan;
    private LocalDate tanggal;
    private String topik;
    private String status;

    /**
     * Membuat objek SesiPresensi.
     *
     * @param id         ID unik sesi di database
     * @param mataKuliah objek mata kuliah terkait
     * @param pertemuan  nomor pertemuan (harus positif)
     * @param tanggal    tanggal pelaksanaan sesi
     * @param topik      materi/topik perkuliahan
     * @param status     status sesi ({@value #DIBUKA} atau {@value #DITUTUP})
     */
    public SesiPresensi(int id, MataKuliah mataKuliah, int pertemuan,
                        LocalDate tanggal, String topik, String status) {
        this.id = id;
        this.mataKuliah = mataKuliah;
        this.pertemuan = pertemuan;
        this.tanggal = tanggal;
        this.topik = topik;
        this.status = status;
    }

    /** @return ID sesi */
    public int getId() {
        return id;
    }

    /** @return objek mata kuliah */
    public MataKuliah getMataKuliah() {
        return mataKuliah;
    }

    /** @return teks mata kuliah untuk kolom tabel */
    public String getNamaMataKuliah() {
        return mataKuliah.toString();
    }

    /** @return nomor pertemuan */
    public int getPertemuan() {
        return pertemuan;
    }

    /** @return tanggal sesi */
    public LocalDate getTanggal() {
        return tanggal;
    }

    /** @return topik perkuliahan */
    public String getTopik() {
        return topik;
    }

    /** @return status sesi saat ini */
    public String getStatus() {
        return status;
    }

    /** @param status status sesi baru ({@value #DIBUKA} atau {@value #DITUTUP}) */
    public void setStatus(String status) {
        this.status = status;
    }

    /** @return {@code true} jika status sesi adalah {@value #DIBUKA} */
    public boolean isDibuka() {
        return DIBUKA.equals(status);
    }

    /** @return ringkasan sesi berformat {@code Kode | Pertemuan N | Tanggal} */
    @Override
    public String toString() {
        return mataKuliah.getKode() + " | Pertemuan " + pertemuan + " | " + tanggal;
    }
}
