package com.mycompany.presengo.service;

import com.mycompany.presengo.model.Mahasiswa;
import com.mycompany.presengo.model.MataKuliah;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

/** Mengelola data master Mahasiswa dan Mata Kuliah di database MySQL. */
public class DataService {

    // ===================== MAHASISWA =====================

    /**
     * Mengambil seluruh data mahasiswa terurut berdasarkan NPM.
     *
     * @return daftar mahasiswa untuk ditampilkan pada tabel JavaFX
     * @throws SQLException jika query database gagal
     */
    public ObservableList<Mahasiswa> findAllMahasiswa() throws SQLException {
        ObservableList<Mahasiswa> list = FXCollections.observableArrayList();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM mahasiswa ORDER BY nim");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapMahasiswa(rs));
            }
        }
        return list;
    }

    static Mahasiswa mapMahasiswa(ResultSet rs) throws SQLException {
        return new Mahasiswa(rs.getInt("id"), rs.getString("nama"), rs.getString("nim"),
                rs.getString("program_studi"), rs.getInt("angkatan"));
    }

    /**
     * Menyimpan data mahasiswa baru ke database.
     *
     * @param m objek mahasiswa yang akan ditambahkan
     * @throws SQLException             jika query gagal
     * @throws IllegalArgumentException jika NPM sudah terdaftar
     */
    public void tambahMahasiswa(Mahasiswa m) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, nama, program_studi, angkatan) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNim());
            ps.setString(2, m.getNama());
            ps.setString(3, m.getProgramStudi());
            ps.setInt(4, m.getAngkatan());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("NPM sudah terdaftar!");
        }
    }

    /**
     * Memperbarui data mahasiswa yang sudah ada.
     *
     * @param m objek mahasiswa dengan data terbaru
     * @throws SQLException             jika query gagal
     * @throws IllegalArgumentException jika NPM sudah dipakai mahasiswa lain
     */
    public void ubahMahasiswa(Mahasiswa m) throws SQLException {
        String sql = "UPDATE mahasiswa SET nim = ?, nama = ?, program_studi = ?, angkatan = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, m.getNim());
            ps.setString(2, m.getNama());
            ps.setString(3, m.getProgramStudi());
            ps.setInt(4, m.getAngkatan());
            ps.setInt(5, m.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("NPM sudah digunakan mahasiswa lain!");
        }
    }

    /**
     * Menghapus data mahasiswa berdasarkan ID.
     *
     * @param m objek mahasiswa yang akan dihapus
     * @throws SQLException jika query gagal
     */
    public void hapusMahasiswa(Mahasiswa m) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM mahasiswa WHERE id = ?")) {
            ps.setInt(1, m.getId());
            ps.executeUpdate();
        }
    }

    // ===================== MATA KULIAH =====================

    /**
     * Mengambil seluruh data mata kuliah terurut berdasarkan kode.
     *
     * @return daftar mata kuliah
     * @throws SQLException jika query gagal
     */
    public ObservableList<MataKuliah> findAllMataKuliah() throws SQLException {
        ObservableList<MataKuliah> list = FXCollections.observableArrayList();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM mata_kuliah ORDER BY kode");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapMataKuliah(rs));
            }
        }
        return list;
    }

    static MataKuliah mapMataKuliah(ResultSet rs) throws SQLException {
        return new MataKuliah(rs.getInt("id"), rs.getString("kode"),
                rs.getString("nama"), rs.getInt("sks"), rs.getString("dosen"));
    }

    /**
     * Menambahkan data mata kuliah baru ke database.
     *
     * @param mk objek mata kuliah baru
     * @throws SQLException             jika query gagal
     * @throws IllegalArgumentException jika kode mata kuliah sudah terdaftar
     */
    public void tambahMataKuliah(MataKuliah mk) throws SQLException {
        String sql = "INSERT INTO mata_kuliah (kode, nama, sks, dosen) VALUES (?, ?, ?, ?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mk.getKode());
            ps.setString(2, mk.getNama());
            ps.setInt(3, mk.getSks());
            ps.setString(4, mk.getDosen());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Kode mata kuliah sudah terdaftar!");
        }
    }

    /**
     * Memperbarui data mata kuliah berdasarkan ID.
     *
     * @param mk objek mata kuliah dengan data terbaru
     * @throws SQLException             jika query gagal
     * @throws IllegalArgumentException jika kode mata kuliah sudah digunakan
     */
    public void ubahMataKuliah(MataKuliah mk) throws SQLException {
        String sql = "UPDATE mata_kuliah SET kode = ?, nama = ?, sks = ?, dosen = ? WHERE id = ?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, mk.getKode());
            ps.setString(2, mk.getNama());
            ps.setInt(3, mk.getSks());
            ps.setString(4, mk.getDosen());
            ps.setInt(5, mk.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("Kode mata kuliah sudah digunakan!");
        }
    }

    /**
     * Menghapus mata kuliah berdasarkan ID.
     *
     * @param mk objek mata kuliah yang akan dihapus
     * @throws SQLException jika query gagal
     */
    public void hapusMataKuliah(MataKuliah mk) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM mata_kuliah WHERE id = ?")) {
            ps.setInt(1, mk.getId());
            ps.executeUpdate();
        }
    }
}
