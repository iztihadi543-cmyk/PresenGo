package com.mycompany.presengo.controller;

import com.mycompany.presengo.service.AlertUtil;
import com.mycompany.presengo.service.DataService;
import com.mycompany.presengo.service.PresensiServer;
import com.mycompany.presengo.service.PresensiService;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class DashboardController {

    @FXML private Label lblTanggal;
    @FXML private Label lblStatusServer;
    @FXML private Label lblMahasiswa;
    @FXML private Label lblMataKuliah;
    @FXML private Label lblSesiAktif;
    @FXML private Label lblHadirHariIni;

    @FXML
    public void initialize() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.forLanguageTag("id-ID"));
        lblTanggal.setText(LocalDate.now().format(fmt));

        if (PresensiServer.isRunning()) {
            lblStatusServer.setText("Server QR: Aktif (Port " + PresensiServer.PORT + ")");
            lblStatusServer.getStyleClass().setAll("badge-ok");
        } else {
            lblStatusServer.setText("Server QR: Tidak Aktif");
            lblStatusServer.getStyleClass().setAll("badge-off");
        }

        try {
            DataService ds = new DataService();
            lblMahasiswa.setText(String.valueOf(ds.hitungMahasiswa()));
            lblMataKuliah.setText(String.valueOf(ds.hitungMataKuliah()));
            PresensiService ps = new PresensiService();
            lblSesiAktif.setText(String.valueOf(ps.hitungSesiAktif()));
            lblHadirHariIni.setText(String.valueOf(ps.hitungHadirHariIni()));
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat ringkasan: " + e.getMessage());
        }
    }
}
