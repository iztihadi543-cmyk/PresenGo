package com.mycompany.presengo.controller;

import com.mycompany.presengo.app.App;
import com.mycompany.presengo.service.AlertUtil;
import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainController {

    @FXML private StackPane contentArea;
    @FXML private Label pageTitle;
    @FXML private Label pageDescription;
    @FXML private Button btnDashboard;
    @FXML private Button btnMahasiswa;
    @FXML private Button btnMataKuliah;
    @FXML private Button btnSesi;
    @FXML private Button btnLaporan;

    @FXML
    public void initialize() {
        showDashboard();
    }

    @FXML
    private void showDashboard() {
        open("dashboard", btnDashboard, "Dashboard", "Ringkasan aktivitas PresenGo.");
    }

    @FXML
    private void showStudents() {
        open("mahasiswa", btnMahasiswa, "Data Mahasiswa",
                "Kelola informasi mahasiswa yang terdaftar.");
    }

    @FXML
    private void showCourses() {
        open("matakuliah", btnMataKuliah, "Mata Kuliah", "Kelola data mata kuliah dan dosen.");
    }

    @FXML
    private void showSessions() {
        open("sesi", btnSesi, "Sesi Presensi", "Buat sesi dan catat kehadiran mahasiswa.");
    }

    @FXML
    private void showReports() {
        open("laporan", btnLaporan, "Laporan Presensi", "Lihat rekap kehadiran per mata kuliah.");
    }

    private void open(String fxml, Button active, String title, String desc) {
        try {
            contentArea.getChildren().setAll(App.loadFXML(fxml));
            pageTitle.setText(title);
            pageDescription.setText(desc);
            for (Button b : List.of(btnDashboard, btnMahasiswa, btnMataKuliah, btnSesi, btnLaporan)) {
                b.getStyleClass().remove("menu-active");
            }
            active.getStyleClass().add("menu-active");
        } catch (IOException e) {
            e.printStackTrace();
            AlertUtil.error("Halaman gagal dibuka: " + e.getMessage());
        }
    }
}
