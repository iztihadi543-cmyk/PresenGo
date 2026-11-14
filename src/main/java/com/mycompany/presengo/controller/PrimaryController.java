package com.mycompany.presengo.controller;

import javafx.fxml.FXML;
import javafx.scene.control.Label;

public class PrimaryController {

    @FXML
    private Label pageTitle;

    @FXML
    private Label pageDescription;

    @FXML
    private void showDashboard() {
        changePage("Dashboard", "Ringkasan aktivitas PresenGo.");
    }

    @FXML
    private void showStudents() {
        changePage("Data Mahasiswa", "Kelola informasi mahasiswa yang terdaftar.");
    }

    @FXML
    private void showCourses() {
        changePage("Mata Kuliah", "Kelola data mata kuliah dan kelas.");
    }

    @FXML
    private void showSessions() {
        changePage("Sesi Presensi", "Buat dan kelola sesi presensi mahasiswa.");
    }

    @FXML
    private void showReports() {
        changePage("Laporan Presensi", "Lihat rekap kehadiran mahasiswa.");
    }

    private void changePage(String title, String description) {
        pageTitle.setText(title);
        pageDescription.setText(description);
    }
}
