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
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class PresensiService {

    // ===================== SESI =====================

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

    /** Membuka sesi presensi. */
    public void bukaSesi(SesiPresensi sesi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE sesi_presensi SET status=? WHERE id=?")) {
            ps.setString(1, SesiPresensi.DIBUKA);
            ps.setInt(2, sesi.getId());
            ps.executeUpdate();
        }
        sesi.setStatus(SesiPresensi.DIBUKA);
    }

    /** Menutup sesi presensi. */
    public void tutupSesi(SesiPresensi sesi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("UPDATE sesi_presensi SET status=? WHERE id=?")) {
            ps.setString(1, SesiPresensi.DITUTUP);
            ps.setInt(2, sesi.getId());
            ps.executeUpdate();
        }
        sesi.setStatus(SesiPresensi.DITUTUP);
    }

    public void hapusSesi(SesiPresensi sesi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM sesi_presensi WHERE id=?")) {
            ps.setInt(1, sesi.getId());
            ps.executeUpdate();
        }
    }

    /** Mencatat kehadiran mahasiswa (Hadir) melalui scan QR berdasarkan ID sesi dan NPM. */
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

    /** Daftar semua mahasiswa beserta status presensinya pada sesi tertentu (default Alpa). */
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
     * Menyimpan perubahan presensi ke database.
     * @return jumlah baris yang disimpan
     */
    public int simpanPresensi(int sesiId, List<Presensi> data) throws SQLException {
        String sql = "INSERT INTO presensi (sesi_id, mahasiswa_id, status) VALUES (?,?,?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status), waktu = CURRENT_TIMESTAMP";
        int jumlah = 0;
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (Presensi p : data) {
                    if (!p.isDiubah()) {
                        continue;
                    }
                    ps.setInt(1, sesiId);
                    ps.setInt(2, p.getMahasiswa().getId());
                    ps.setString(3, p.getStatus());
                    ps.addBatch();
                    jumlah++;
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
        return jumlah;
    }
}
