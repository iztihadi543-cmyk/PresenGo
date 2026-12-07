package com.mycompany.presengo.service;

/**
 * Exception untuk presensi yang ditolak karena aturan bisnis
 * (token tidak valid, sesi ditutup, NIM tidak ditemukan, sudah presensi).
 * Dibedakan dari SQLException yang berarti kegagalan teknis database.
 */
public class PresensiException extends Exception {

    private static final long serialVersionUID = 1L;

    public PresensiException(String message) {
        super(message);
    }
}
