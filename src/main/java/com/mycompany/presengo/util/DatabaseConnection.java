package com.mycompany.presengo.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Mengelola koneksi ke MySQL (Laragon) dan membuat skema database otomatis.
 */
public final class DatabaseConnection {

    private static final String HOST = "localhost";
    private static final int PORT = 3306;
    private static final String DATABASE = "presengo";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?createDatabaseIfNotExist=true&useSSL=false&allowPublicKeyRetrieval=true"
            + "&serverTimezone=Asia/Jakarta&characterEncoding=UTF-8";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    /** Membuat tabel jika belum ada. */
    public static void initialize() throws SQLException {
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS mahasiswa (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    nim VARCHAR(30) NOT NULL UNIQUE,
                    nama VARCHAR(100) NOT NULL,
                    program_studi VARCHAR(100) NOT NULL,
                    angkatan INT NOT NULL
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS mata_kuliah (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    kode VARCHAR(20) NOT NULL UNIQUE,
                    nama VARCHAR(100) NOT NULL,
                    sks INT NOT NULL,
                    dosen VARCHAR(100) NOT NULL
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS sesi_presensi (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    mata_kuliah_id INT NOT NULL,
                    pertemuan INT NOT NULL,
                    tanggal DATE NOT NULL,
                    topik VARCHAR(200),
                    status VARCHAR(10) NOT NULL DEFAULT 'DIBUKA',
                    FOREIGN KEY (mata_kuliah_id) REFERENCES mata_kuliah(id) ON DELETE CASCADE
                )""");
            st.executeUpdate("""
                CREATE TABLE IF NOT EXISTS presensi (
                    id INT AUTO_INCREMENT PRIMARY KEY,
                    sesi_id INT NOT NULL,
                    mahasiswa_id INT NOT NULL,
                    status VARCHAR(15) NOT NULL,
                    waktu TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                    UNIQUE KEY uk_sesi_mhs (sesi_id, mahasiswa_id),
                    FOREIGN KEY (sesi_id) REFERENCES sesi_presensi(id) ON DELETE CASCADE,
                    FOREIGN KEY (mahasiswa_id) REFERENCES mahasiswa(id) ON DELETE CASCADE
                )""");
            // Kolom token QR (untuk database lama yang belum memilikinya)
            try {
                st.executeUpdate("ALTER TABLE sesi_presensi ADD COLUMN token VARCHAR(64) NULL");
            } catch (SQLException ignored) {
                // kolom sudah ada
            }
        }
    }
}
