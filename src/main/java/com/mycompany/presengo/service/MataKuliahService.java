package com.mycompany.presengo.service;

import com.mycompany.presengo.model.MataKuliah;
import com.mycompany.presengo.util.DatabaseConnection;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;

public class MataKuliahService {

    public ObservableList<MataKuliah> findAll() throws SQLException {
        ObservableList<MataKuliah> list = FXCollections.observableArrayList();
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM mata_kuliah ORDER BY kode");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(map(rs));
            }
        }
        return list;
    }

    static MataKuliah map(ResultSet rs) throws SQLException {
        return new MataKuliah(rs.getInt("id"), rs.getString("kode"),
                rs.getString("nama"), rs.getInt("sks"), rs.getString("dosen"));
    }

    public void tambah(MataKuliah mk) throws SQLException {
        String sql = "INSERT INTO mata_kuliah (kode, nama, sks, dosen) VALUES (?,?,?,?)";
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

    public void ubah(MataKuliah mk) throws SQLException {
        String sql = "UPDATE mata_kuliah SET kode=?, nama=?, sks=?, dosen=? WHERE id=?";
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

    public void hapus(MataKuliah mk) throws SQLException {
        try (Connection c = DatabaseConnection.getConnection();
             PreparedStatement ps = c.prepareStatement("DELETE FROM mata_kuliah WHERE id=?")) {
            ps.setInt(1, mk.getId());
            ps.executeUpdate();
        }
    }

    public int hitung() throws SQLException {
        return CountUtil.count("SELECT COUNT(*) FROM mata_kuliah");
    }
}
