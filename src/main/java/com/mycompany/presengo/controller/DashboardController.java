package com.mycompany.presengo.controller;

import com.mycompany.presengo.service.MahasiswaService;
import com.mycompany.presengo.service.MataKuliahService;
import com.mycompany.presengo.service.PresensiService;
import com.mycompany.presengo.util.AlertUtil;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML private Label lblMahasiswa;
    @FXML private Label lblMataKuliah;
    @FXML private Label lblSesiAktif;
    @FXML private Label lblHadirHariIni;

    @FXML
    public void initialize() {
        try {
            lblMahasiswa.setText(String.valueOf(new MahasiswaService().hitung()));
            lblMataKuliah.setText(String.valueOf(new MataKuliahService().hitung()));
            PresensiService ps = new PresensiService();
            lblSesiAktif.setText(String.valueOf(ps.hitungSesiAktif()));
            lblHadirHariIni.setText(String.valueOf(ps.hitungHadirHariIni()));
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat ringkasan: " + e.getMessage());
        }
    }
}
