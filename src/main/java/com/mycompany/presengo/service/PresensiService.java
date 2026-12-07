package com.mycompany.presengo.service;

import com.mycompany.presengo.model.Mahasiswa;
import com.mycompany.presengo.model.MataKuliah;
import com.mycompany.presengo.model.Presensi;
import com.mycompany.presengo.model.RekapPresensi;
import com.mycompany.presengo.model.SesiPresensi;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.util.List;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class PresensiService {

    /** Kode error MySQL untuk data duplikat pada UNIQUE KEY. */
    private static final int DUPLICATE_KEY = 1062;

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
                MataKuliah mk = DataService.mapMataKuliah(rs);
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

    /**
     * Menutup sesi. Token tetap disimpan agar mahasiswa yang memindai QR lama
     * mendapat pesan "sesi sudah ditutup"; presensi tetap ditolak karena status DITUTUP.
     * Saat sesi dibuka lagi, token baru dibuat sehingga QR lama tidak berlaku.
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
     * Mencari sesi berdasarkan token QR dan memastikan sesi masih dibuka.
     * @return id sesi
     * @throws PresensiException jika token tidak valid atau sesi sudah ditutup
     */
    private int cariSesiDibuka(Connection c, String token) throws SQLException, PresensiException {
        if (token == null || token.isBlank()) {
            throw new PresensiException("Token QR tidak valid. Pindai ulang QR dari layar dosen.");
        }
        try (PreparedStatement ps = c.prepareStatement("SELECT id, status FROM sesi_presensi WHERE token=?")) {
            ps.setString(1, token);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    throw new PresensiException("Token QR tidak valid atau sudah diganti. "
                            + "Pindai ulang QR terbaru dari layar dosen.");
                }
                if (!SesiPresensi.DIBUKA.equals(rs.getString("status"))) {
                    throw new PresensiException("Sesi presensi sudah ditutup.");
                }
                return rs.getInt("id");
            }
        }
    }

    /** Teks info sesi untuk halaman presensi di HP. */
    public String infoSesi(String token) throws SQLException, PresensiException {
        String sql = "SELECT m.kode, m.nama, s.pertemuan, s.tanggal FROM sesi_presensi s "
                + "JOIN mata_kuliah m ON s.mata_kuliah_id = m.id WHERE s.id = ?";
        try (Connection c = DatabaseConnection.getConnection()) {
            int sesiId = cariSesiDibuka(c, token);
            try (PreparedStatement ps = c.prepareStatement(sql)) {
                ps.setInt(1, sesiId);
                try (ResultSet rs = ps.executeQuery()) {
                    rs.next();
                    return rs.getString("kode") + " - " + rs.getString("nama")
                            + " | Pertemuan " + rs.getInt("pertemuan") + " | " + rs.getDate("tanggal");
                }
            }
        }
    }

    /**
     * Presensi mandiri mahasiswa melalui scan QR. Method ini baru mengembalikan nama
     * setelah data benar-benar tersimpan ke database.
     * @return nama mahasiswa jika berhasil
     * @throws PresensiException jika presensi ditolak (token, sesi, NIM, atau sudah presensi)
     * @throws SQLException jika terjadi kesalahan database
     */
    public String presensiViaQr(String token, String nim) throws SQLException, PresensiException {
        try (Connection c = DatabaseConnection.getConnection()) {
            int sesiId = cariSesiDibuka(c, token);

            int mhsId;
            String nama;
            try (PreparedStatement ps = c.prepareStatement("SELECT id, nama FROM mahasiswa WHERE nim=?")) {
                ps.setString(1, nim);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        throw new PresensiException("Mahasiswa dengan NPM " + nim + " tidak ditemukan.");
                    }
                    mhsId = rs.getInt("id");
                    nama = rs.getString("nama");
                }
            }

            // 1) Sudah ada catatan Izin/Sakit/Alpa dari admin -> ubah menjadi Hadir
            try (PreparedStatement ps = c.prepareStatement(
                    "UPDATE presensi SET status='Hadir', waktu=CURRENT_TIMESTAMP "
                    + "WHERE sesi_id=? AND mahasiswa_id=? AND status<>'Hadir'")) {
                ps.setInt(1, sesiId);
                ps.setInt(2, mhsId);
                if (ps.executeUpdate() == 1) {
                    return nama;
                }
            }

            // 2) Belum ada catatan -> tambah baru. UNIQUE KEY (sesi_id, mahasiswa_id) menolak
            //    jika sudah Hadir, termasuk saat tombol ditekan dua kali bersamaan.
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO presensi (sesi_id, mahasiswa_id, status) VALUES (?,?,'Hadir')")) {
                ps.setInt(1, sesiId);
                ps.setInt(2, mhsId);
                ps.executeUpdate();
                return nama;
            } catch (SQLIntegrityConstraintViolationException e) {
                if (e.getErrorCode() != DUPLICATE_KEY) {
                    throw e;
                }
                throw new PresensiException(nama + " sudah melakukan presensi pada sesi ini.");
            }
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
        return DatabaseConnection.hitung("SELECT COUNT(*) FROM sesi_presensi WHERE status='DIBUKA'");
    }

    public int hitungHadirHariIni() throws SQLException {
        return DatabaseConnection.hitung("SELECT COUNT(*) FROM presensi p JOIN sesi_presensi s ON p.sesi_id=s.id "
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
                    Mahasiswa m = DataService.mapMahasiswa(rs);
                    String st = rs.getString("pstatus");
                    list.add(new Presensi(m, st == null ? "Alpa" : st));
                }
            }
        }
        return list;
    }

    /**
     * Menyimpan presensi manual. Hanya baris yang statusnya diubah admin yang disimpan,
     * supaya data "Hadir" hasil scan QR yang masuk setelah tabel dimuat tidak tertimpa.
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
