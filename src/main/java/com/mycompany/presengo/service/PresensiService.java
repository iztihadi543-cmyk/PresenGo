package com.mycompany.presengo.service;

import com.mycompany.presengo.model.Mahasiswa;
import com.mycompany.presengo.model.MataKuliah;
import com.mycompany.presengo.model.Presensi;
import com.mycompany.presengo.model.RekapPresensi;
import com.mycompany.presengo.model.SesiPresensi;
import com.mycompany.presengo.util.DatabaseConnection;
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
        String sql = "SELECT s.id AS sid, s.pertemuan, s.tanggal, s.topik, s.status, s.token, m.* "
                + "FROM sesi_presensi s JOIN mata_kuliah m ON s.mata_kuliah_id = m.id "
                + "ORDER BY s.tanggal DESC, s.id DESC";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                MataKuliah mk = MataKuliahService.map(rs);
                list.add(new SesiPresensi(rs.getInt("sid"), mk, rs.getInt("pertemuan"),
                        rs.getDate("tanggal").toLocalDate(), rs.getString("topik"),
                        rs.getString("status"), rs.getString("token")));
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

    /** Membuka sesi dan membuat token QR baru. */
    public void bukaSesi(SesiPresensi sesi) throws SQLException {
        String token = java.util.UUID.randomUUID().toString().replace("-", "");
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE sesi_presensi SET status=?, token=? WHERE id=?")) {
            ps.setString(1, SesiPresensi.DIBUKA);
            ps.setString(2, token);
            ps.setInt(3, sesi.getId());
            ps.executeUpdate();
        }
        sesi.setStatus(SesiPresensi.DIBUKA);
        sesi.setToken(token);
    }

    /** Menutup sesi; token dihapus sehingga QR tidak berlaku lagi. */
    public void tutupSesi(SesiPresensi sesi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "UPDATE sesi_presensi SET status=?, token=NULL WHERE id=?")) {
            ps.setString(1, SesiPresensi.DITUTUP);
            ps.setInt(2, sesi.getId());
            ps.executeUpdate();
        }
        sesi.setStatus(SesiPresensi.DITUTUP);
        sesi.setToken(null);
    }

    /** Info sesi berdasarkan token (null jika tidak valid / sudah ditutup). */
    public String infoSesiByToken(String token) throws SQLException {
        String sql = "SELECT m.kode, m.nama, s.pertemuan, s.tanggal FROM sesi_presensi s "
                + "JOIN mata_kuliah m ON s.mata_kuliah_id=m.id WHERE s.token=? AND s.status='DIBUKA'";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                return rs.getString("kode") + " - " + rs.getString("nama")
                        + " | Pertemuan " + rs.getInt("pertemuan") + " | " + rs.getDate("tanggal");
            }
        }
    }

    /**
     * Presensi mandiri mahasiswa melalui scan QR.
     * @return nama mahasiswa jika berhasil
     * @throws IllegalArgumentException jika token/NIM tidak valid atau sudah presensi
     */
    public String presensiViaQr(String token, String nim) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection()) {
            int sesiId;
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT id FROM sesi_presensi WHERE token=? AND status='DIBUKA'")) {
                ps.setString(1, token);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("Sesi presensi tidak ditemukan atau sudah ditutup.");
                    }
                    sesiId = rs.getInt(1);
                }
            }
            int mhsId;
            String nama;
            try (PreparedStatement ps = c.prepareStatement("SELECT id, nama FROM mahasiswa WHERE nim=?")) {
                ps.setString(1, nim);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new IllegalArgumentException("NIM " + nim + " tidak terdaftar.");
                    }
                    mhsId = rs.getInt(1);
                    nama = rs.getString(2);
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT status FROM presensi WHERE sesi_id=? AND mahasiswa_id=?")) {
                ps.setInt(1, sesiId);
                ps.setInt(2, mhsId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next() && "Hadir".equals(rs.getString(1))) {
                        throw new IllegalArgumentException(nama + " sudah melakukan presensi.");
                    }
                }
            }
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO presensi (sesi_id, mahasiswa_id, status) VALUES (?,?,'Hadir') "
                    + "ON DUPLICATE KEY UPDATE status='Hadir', waktu=CURRENT_TIMESTAMP")) {
                ps.setInt(1, sesiId);
                ps.setInt(2, mhsId);
                ps.executeUpdate();
            }
            return nama;
        }
    }

    public int hitungHadir(int sesiId) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM presensi WHERE sesi_id=? AND status='Hadir'")) {
            ps.setInt(1, sesiId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }

    public void hapusSesi(SesiPresensi sesi) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM sesi_presensi WHERE id=?")) {
            ps.setInt(1, sesi.getId());
            ps.executeUpdate();
        }
    }

    public int hitungSesiAktif() throws SQLException {
        return CountUtil.count("SELECT COUNT(*) FROM sesi_presensi WHERE status='DIBUKA'");
    }

    public int hitungHadirHariIni() throws SQLException {
        return CountUtil.count("SELECT COUNT(*) FROM presensi p JOIN sesi_presensi s ON p.sesi_id=s.id "
                + "WHERE s.tanggal = CURDATE() AND p.status='Hadir'");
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
                    Mahasiswa m = new Mahasiswa(rs.getInt("id"), rs.getString("nama"),
                            rs.getString("nim"), rs.getString("program_studi"), rs.getInt("angkatan"));
                    String st = rs.getString("pstatus");
                    list.add(new Presensi(m, st == null ? "Alpa" : st));
                }
            }
        }
        return list;
    }

    public void simpanPresensi(int sesiId, List<Presensi> data) throws SQLException {
        String sql = "INSERT INTO presensi (sesi_id, mahasiswa_id, status) VALUES (?,?,?) "
                + "ON DUPLICATE KEY UPDATE status = VALUES(status), waktu = CURRENT_TIMESTAMP";
        try (Connection c = DatabaseConnection.getConnection()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                for (Presensi p : data) {
                    ps.setInt(1, sesiId);
                    ps.setInt(2, p.getMahasiswa().getId());
                    ps.setString(3, p.getStatus());
                    ps.addBatch();
                }
                ps.executeBatch();
                c.commit();
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }

    // ===================== LAPORAN =====================

    public ObservableList<RekapPresensi> rekap(int mataKuliahId) throws SQLException {
        ObservableList<RekapPresensi> list = FXCollections.observableArrayList();
        int totalSesi;
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(
                     "SELECT COUNT(*) FROM sesi_presensi WHERE mata_kuliah_id=?")) {
            ps.setInt(1, mataKuliahId);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                totalSesi = rs.getInt(1);
            }
        }
        String sql = "SELECT m.nim, m.nama, "
                + "SUM(p.status='Hadir') AS hadir, SUM(p.status='Izin') AS izin, "
                + "SUM(p.status='Sakit') AS sakit, SUM(p.status='Alpa') AS alpa "
                + "FROM mahasiswa m "
                + "LEFT JOIN presensi p ON p.mahasiswa_id = m.id AND p.sesi_id IN "
                + "(SELECT id FROM sesi_presensi WHERE mata_kuliah_id = ?) "
                + "GROUP BY m.id, m.nim, m.nama ORDER BY m.nim";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, mataKuliahId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    int hadir = rs.getInt("hadir");
                    int izin = rs.getInt("izin");
                    int sakit = rs.getInt("sakit");
                    int alpaTercatat = rs.getInt("alpa");
                    // sesi tanpa catatan dianggap alpa
                    int alpa = Math.max(alpaTercatat, totalSesi - hadir - izin - sakit);
                    list.add(new RekapPresensi(rs.getString("nim"), rs.getString("nama"),
                            hadir, izin, sakit, alpa, totalSesi));
                }
            }
        }
        return list;
    }
}
