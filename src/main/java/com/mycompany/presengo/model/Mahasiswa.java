package com.mycompany.presengo.model;

/**
 * Model data mahasiswa yang mewarisi {@link Pengguna} dan menerapkan {@link Validatable}.
 */
public class Mahasiswa extends Pengguna implements Validatable {

    public static final int ANGKATAN_MIN = 1;
    private static final int ID_BARU = 0;

    private int id;
    private String programStudi;
    private int angkatan;

    /**
     * Membuat objek Mahasiswa lengkap beserta ID database.
     *
     * @param id           ID unik mahasiswa di database
     * @param nama         nama lengkap mahasiswa
     * @param nim          NPM mahasiswa (hanya angka)
     * @param programStudi nama program studi
     * @param angkatan     tahun angkatan (minimal {@value #ANGKATAN_MIN})
     */
    public Mahasiswa(int id, String nama, String nim, String programStudi, int angkatan) {
        super(nama, nim);
        this.id = id;
        this.programStudi = programStudi;
        this.angkatan = angkatan;
    }

    /**
     * Membuat objek Mahasiswa baru sebelum disimpan ke database (ID default {@value #ID_BARU}).
     *
     * @param nama         nama lengkap mahasiswa
     * @param nim          NPM mahasiswa
     * @param programStudi nama program studi
     * @param angkatan     tahun angkatan
     */
    public Mahasiswa(String nama, String nim, String programStudi, int angkatan) {
        this(ID_BARU, nama, nim, programStudi, angkatan);
    }

    /** @return ID mahasiswa */
    public int getId() {
        return id;
    }

    /** @param id ID mahasiswa baru */
    public void setId(int id) {
        this.id = id;
    }

    /** @return program studi mahasiswa */
    public String getProgramStudi() {
        return programStudi;
    }

    /** @param programStudi program studi baru */
    public void setProgramStudi(String programStudi) {
        this.programStudi = programStudi;
    }

    /** @return tahun angkatan mahasiswa */
    public int getAngkatan() {
        return angkatan;
    }

    /** @param angkatan tahun angkatan baru */
    public void setAngkatan(int angkatan) {
        this.angkatan = angkatan;
    }

    /**
     * Memvalidasi seluruh atribut mahasiswa.
     *
     * @throws IllegalArgumentException jika ada field kosong, NPM bukan angka,
     *                                  nama/prodi mengandung angka, atau angkatan tidak valid
     */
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
        if (angkatan < ANGKATAN_MIN) {
            throw new IllegalArgumentException("Angkatan harus lebih dari 0!");
        }
    }

    /** @return representasi teks berformat {@code NPM - Nama} */
    @Override
    public String toString() {
        return getNim() + " - " + getNama();
    }
}
