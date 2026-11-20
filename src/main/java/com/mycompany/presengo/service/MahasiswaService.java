package com.mycompany.presengo.service;

import com.mycompany.presengo.model.Mahasiswa;
import com.mycompany.presengo.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class MahasiswaService {

    private static final ObservableList<Mahasiswa> daftarMahasiswa =
            FXCollections.observableArrayList();

    public ObservableList<Mahasiswa> getDaftarMahasiswa() {
        return daftarMahasiswa;
    }

    public void muatData() throws SQLException {
        daftarMahasiswa.setAll(findAll());
    }

    public ObservableList<Mahasiswa> findAll() throws SQLException {
        ObservableList<Mahasiswa> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM mahasiswa ORDER BY nim";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Mahasiswa(rs.getInt("id"), rs.getString("nama"),
                        rs.getString("nim"), rs.getString("program_studi"),
                        rs.getInt("angkatan")));
            }
        }
        return list;
    }

    public void tambahMahasiswa(Mahasiswa m) throws SQLException {
        String sql = "INSERT INTO mahasiswa (nim, nama, program_studi, angkatan) VALUES (?,?,?,?)";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, m.getNim());
            ps.setString(2, m.getNama());
            ps.setString(3, m.getProgramStudi());
            ps.setInt(4, m.getAngkatan());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    m.setId(keys.getInt(1));
                }
            }
            daftarMahasiswa.add(m);
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("NIM sudah terdaftar!");
        }
    }

    public void ubahMahasiswa(Mahasiswa lama, Mahasiswa baru) throws SQLException {
        String sql = "UPDATE mahasiswa SET nim=?, nama=?, program_studi=?, angkatan=? WHERE id=?";
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, baru.getNim());
            ps.setString(2, baru.getNama());
            ps.setString(3, baru.getProgramStudi());
            ps.setInt(4, baru.getAngkatan());
            ps.setInt(5, lama.getId());
            ps.executeUpdate();
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new IllegalArgumentException("NIM sudah digunakan mahasiswa lain!");
        }
        lama.setNama(baru.getNama());
        lama.setNim(baru.getNim());
        lama.setProgramStudi(baru.getProgramStudi());
        lama.setAngkatan(baru.getAngkatan());
    }

    public void hapusMahasiswa(Mahasiswa m) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM mahasiswa WHERE id=?")) {
            ps.setInt(1, m.getId());
            ps.executeUpdate();
        }
        daftarMahasiswa.remove(m);
    }

    public int hitung() throws SQLException {
        return CountUtil.count("SELECT COUNT(*) FROM mahasiswa");
    }
}
