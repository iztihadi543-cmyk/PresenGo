package com.mycompany.presengo.controller;

import com.mycompany.presengo.app.App;
import com.mycompany.presengo.service.AlertUtil;
import java.io.IOException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.layout.StackPane;

/**
 * Controller utama untuk navigasi sidebar antar halaman PresenGo.
 */
public class MainController {

    @FXML private StackPane contentArea;
    @FXML private Button btnSesi;
    @FXML private Button btnMahasiswa;
    @FXML private Button btnMataKuliah;

    /** Memuat halaman awal Sesi & Presensi saat jendela dibuka. */
    @FXML
    public void initialize() {
        showSessions();
    }

    @FXML
    private void showSessions() {
        open("sesi", btnSesi);
    }

    @FXML
    private void showStudents() {
        open("mahasiswa", btnMahasiswa);
    }

    @FXML
    private void showCourses() {
        open("matakuliah", btnMataKuliah);
    }

    private void open(String fxml, Button active) {
        try {
            contentArea.getChildren().setAll(App.loadFXML(fxml));
            for (Button b : List.of(btnSesi, btnMahasiswa, btnMataKuliah)) {
                b.getStyleClass().remove("menu-active");
            }
            active.getStyleClass().add("menu-active");
        } catch (IOException e) {
            AlertUtil.error("Halaman gagal dibuka: " + e.getMessage());
        }
    }
}
