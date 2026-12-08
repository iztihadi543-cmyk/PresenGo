package com.mycompany.presengo.model;

/**
 * Model data mata kuliah yang menerapkan kontrak validasi {@link Validatable}.
 */
public class MataKuliah implements Validatable {

    public static final int SKS_MIN = 1;
    public static final int SKS_MAX = 6;

    private int id;
    private String kode;
    private String nama;
    private int sks;
    private String dosen;

    /**
     * Membuat objek MataKuliah.
     *
     * @param id    ID unik mata kuliah di database
     * @param kode  kode mata kuliah (contoh: IF201)
     * @param nama  nama mata kuliah
     * @param sks   jumlah SKS ({@value #SKS_MIN} - {@value #SKS_MAX})
     * @param dosen nama dosen pengampu
     */
    public MataKuliah(int id, String kode, String nama, int sks, String dosen) {
        this.id = id;
        this.kode = kode;
        this.nama = nama;
        this.sks = sks;
        this.dosen = dosen;
    }

    /** @return ID mata kuliah */
    public int getId() {
        return id;
    }

    /** @param id ID mata kuliah baru */
    public void setId(int id) {
        this.id = id;
    }

    /** @return kode mata kuliah */
    public String getKode() {
        return kode;
    }

    /** @param kode kode mata kuliah baru */
    public void setKode(String kode) {
        this.kode = kode;
    }

    /** @return nama mata kuliah */
    public String getNama() {
        return nama;
    }

    /** @param nama nama mata kuliah baru */
    public void setNama(String nama) {
        this.nama = nama;
    }

    /** @return jumlah SKS */
    public int getSks() {
        return sks;
    }

    /** @param sks jumlah SKS baru */
    public void setSks(int sks) {
        this.sks = sks;
    }

    /** @return nama dosen pengampu */
    public String getDosen() {
        return dosen;
    }

    /** @param dosen nama dosen pengampu baru */
    public void setDosen(String dosen) {
        this.dosen = dosen;
    }

    /**
     * Memvalidasi seluruh atribut mata kuliah.
     *
     * @throws IllegalArgumentException jika ada field kosong, nama/dosen mengandung angka,
     *                                  atau SKS di luar rentang {@value #SKS_MIN} - {@value #SKS_MAX}
     */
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
        if (sks < SKS_MIN || sks > SKS_MAX) {
            throw new IllegalArgumentException("SKS harus antara " + SKS_MIN + " - " + SKS_MAX + "!");
        }
    }

    /** @return representasi teks berformat {@code Kode - Nama} */
    @Override
    public String toString() {
        return kode + " - " + nama;
    }
}
