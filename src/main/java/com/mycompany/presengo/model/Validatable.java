package com.mycompany.presengo.model;

/**
 * Kontrak validasi data untuk model yang diinput pengguna.
 * Menerapkan konsep Interface dan Polymorphism.
 */
public interface Validatable {

    /**
     * Memeriksa apakah data objek sudah valid.
     * @throws IllegalArgumentException jika ada data yang kosong atau tidak sesuai aturan
     */
    void validasi();
}
