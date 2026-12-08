package com.mycompany.presengo.service;

import com.mycompany.presengo.model.Mahasiswa;
import com.mycompany.presengo.model.MataKuliah;
import com.mycompany.presengo.model.Presensi;
import com.mycompany.presengo.model.SesiPresensi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/**
 * Layanan akses database untuk pengelolaan sesi perkuliahan dan data kehadiran mahasiswa.
 */
public class PresensiService {

    // ===================== SESI =====================

    /**
     * Mengambil seluruh sesi presensi beserta mata kuliah terkait, terbaru di atas.
     *
     * @return daftar sesi presensi
     * @throws SQLException jika query gagal
     */
    public ObservableList<SesiPresensi> findAllSesi() throws SQLException {
        ObservableList<SesiPresensi> list = FXCollections.observableArrayList();
        String sql = "SELECT s.id AS sid, s.pertemuan, s.tanggal, s.topik, s.status, m.* "
                + "FROM sesi_presensi s JOIN mata_kuliah m ON s.mata_kuliah_id = m.id "
                + "ORDER BY s.tanggal DESC, s.id DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MataKuliah mk = DataService.mapMataKuliah(rs);
                list.add(new SesiPresensi(rs.getInt("sid"), mk, rs.getInt("pertemuan"),
                        rs.getDate("tanggal").toLocalDate(), rs.getString("topik"),
                        rs.getString("status")));
            }
        }
        return list;
    }

    /**
     * Membuat sesi presensi baru dengan status awal {@link SesiPresensi#DITUTUP}.
     *
     * @param mataKuliahId ID mata kuliah
     * @param pertemuan    nomor pertemuan
     * @param tanggal      tanggal sesi
     * @param topik        materi perkuliahan
     * @throws SQLException jika query gagal
     */
    public void tambahSesi(int mataKuliahId, int pertemuan, java.time.LocalDate tanggal,
                           String topik) throws SQLException {
        String sql = "INSERT INTO sesi_presensi (mata_kuliah_id, pertemuan, tanggal, topik, status) "
                + "VALUES (?,?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mataKuliahId);
            ps.setInt(2, pertemuan);
            ps.setDate(3, Date.valueOf(tanggal));
            ps.setString(4, topik);
            ps.setString(5, SesiPresensi.DITUTUP);
            ps.executeUpdate();
        }
    }

    /**
     * Membuka sesi presensi sehingga dapat menerima presensi QR.
     *
     * @param sesi objek sesi yang akan dibuka
     * @throws SQLException jika query gagal
     */
    public void bukaSesi(SesiPresensi sesi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE sesi_presensi SET status=? WHERE id=?")) {
            ps.setString(1, SesiPresensi.DIBUKA);
            ps.setInt(2, sesi.getId());
            ps.executeUpdate();
        }
        sesi.setStatus(SesiPresensi.DIBUKA);
    }

    /**
     * Menutup sesi presensi sehingga QR tidak dapat digunakan lagi.
     *
     * @param sesi objek sesi yang akan ditutup
     * @throws SQLException jika query gagal
     */
    public void tutupSesi(SesiPresensi sesi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE sesi_presensi SET status=? WHERE id=?")) {
            ps.setString(1, SesiPresensi.DITUTUP);
            ps.setInt(2, sesi.getId());
            ps.executeUpdate();
        }
        sesi.setStatus(SesiPresensi.DITUTUP);
    }

    /**
     * Menghapus sesi presensi beserta seluruh catatan kehadirannya.
     *
     * @param sesi objek sesi yang akan dihapus
     * @throws SQLException jika query gagal
     */
    public void hapusSesi(SesiPresensi sesi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM sesi_presensi WHERE id=?")) {
            ps.setInt(1, sesi.getId());
            ps.executeUpdate();
        }
    }

    /**
     * Mencatat kehadiran mahasiswa ({@code Hadir}) melalui scan QR.
     *
     * @param sesiId ID sesi presensi yang sedang dibuka
     * @param nim    NPM mahasiswa
     * @return nama mahasiswa yang berhasil dicatat hadir
     * @throws SQLException             jika query database gagal
     * @throws IllegalArgumentException jika NPM kosong, sesi ditutup, atau NPM tidak terdaftar
     */
    public String catatHadirByNim(int sesiId, String nim) throws SQLException {
        if (nim == null || nim.isBlank()) {
            throw new IllegalArgumentException("NPM wajib diisi!");
        }
        try (Connection c = DatabaseConnection.getConnection()) {
            try (PreparedStatement ps = c.prepareStatement("SELECT status FROM sesi_presensi WHERE id=?")) {
                ps.setInt(1, sesiId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next() || !SesiPresensi.DIBUKA.equals(rs.getString("status"))) {
                        throw new IllegalArgumentException("Sesi presensi sudah ditutup atau tidak ditemukan.");
                    }
                }
            }
            int mhsId;
            String nama;
            try (PreparedStatement ps = c.prepareStatement("SELECT id, nama FROM mahasiswa WHERE nim=?")) {
                ps.setString(1, nim);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Mahasiswa dengan NPM " + nim + " tidak ditemukan.");
                    }
                    mhsId = rs.getInt("id");
                    nama = rs.getString("nama");
                }
            }
            String sql = "INSERT INTO presensi (sesi_id, mahasiswa_id, status) VALUES (?, ?, 'Hadir') "
                    + "ON DUPLICATE KEY UPDATE status = 'Hadir', waktu = CURRENT_TIMESTAMP";
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, sesiId);
                ps.setInt(2, mhsId);
                ps.executeUpdate();
            }
            return nama;
        }
    }

    // ===================== PRESENSI =====================

    /**
     * Mengambil daftar seluruh mahasiswa beserta status kehadirannya pada satu sesi.
     * Mahasiswa yang belum tercatat otomatis diberi status default {@code Alpa}.
     *
     * @param sesiId ID sesi presensi
     * @return daftar objek {@link Presensi} untuk ditampilkan di tabel
     * @throws SQLException jika query gagal
     */
    public ObservableList<Presensi> findPresensi(int sesiId) throws SQLException {
        ObservableList<Presensi> list = FXCollections.observableArrayList();
        String sql = "SELECT m.*, p.status AS pstatus FROM mahasiswa m "
                + "LEFT JOIN presensi p ON p.mahasiswa_id = m.id AND p.sesi_id = ? ORDER BY m.nim";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sesiId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Mahasiswa m = DataService.mapMahasiswa(rs);
                    String st = rs.getString("pstatus");
                    list.add(new Presensi(m, st == null ? "Alpa" : st));
                }
            }
        }
        return list;
    }

    /**
     * Menyimpan perubahan status kehadiran seorang mahasiswa ke database.
     *
     * @param sesiId      ID sesi presensi
     * @param mahasiswaId ID mahasiswa
     * @param status      status kehadiran baru (Hadir, Izin, Sakit, atau Alpa)
     * @throws SQLException jika query gagal
     */
    public void simpanStatus(int sesiId, int mahasiswaId, String status) throws SQLException {
        String sql = "INSERT INTO presensi (sesi_id, mahasiswa_id, status) VALUES (?,?,?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status), waktu = CURRENT_TIMESTAMP";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, sesiId);
            ps.setInt(2, mahasiswaId);
            ps.setString(3, status);
            ps.executeUpdate();
        }
    }
}
