package com.mycompany.presengo.controller;

import com.mycompany.presengo.model.MataKuliah;
import com.mycompany.presengo.model.RekapPresensi;
import com.mycompany.presengo.service.MataKuliahService;
import com.mycompany.presengo.service.PresensiService;
import com.mycompany.presengo.util.AlertUtil;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.FileChooser;

public class LaporanController {

    @FXML private ComboBox<MataKuliah> cbMataKuliah;
    @FXML private TableView<RekapPresensi> tableRekap;
    @FXML private TableColumn<RekapPresensi, String> kolomNim;
    @FXML private TableColumn<RekapPresensi, String> kolomNama;
    @FXML private TableColumn<RekapPresensi, Integer> kolomHadir;
    @FXML private TableColumn<RekapPresensi, Integer> kolomIzin;
    @FXML private TableColumn<RekapPresensi, Integer> kolomSakit;
    @FXML private TableColumn<RekapPresensi, Integer> kolomAlpa;
    @FXML private TableColumn<RekapPresensi, Integer> kolomTotal;
    @FXML private TableColumn<RekapPresensi, String> kolomPersen;

    private final PresensiService presensiService = new PresensiService();

    @FXML
    public void initialize() {
        kolomNim.setCellValueFactory(new PropertyValueFactory<>("nim"));
        kolomNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        kolomHadir.setCellValueFactory(new PropertyValueFactory<>("hadir"));
        kolomIzin.setCellValueFactory(new PropertyValueFactory<>("izin"));
        kolomSakit.setCellValueFactory(new PropertyValueFactory<>("sakit"));
        kolomAlpa.setCellValueFactory(new PropertyValueFactory<>("alpa"));
        kolomTotal.setCellValueFactory(new PropertyValueFactory<>("totalSesi"));
        kolomPersen.setCellValueFactory(new PropertyValueFactory<>("persentase"));

        try {
            cbMataKuliah.setItems(new MataKuliahService().findAll());
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat mata kuliah: " + e.getMessage());
        }
        cbMataKuliah.valueProperty().addListener((o, lama, mk) -> tampilkan());
    }

    @FXML
    private void tampilkan() {
        MataKuliah mk = cbMataKuliah.getValue();
        if (mk == null) {
            return;
        }
        try {
            tableRekap.setItems(presensiService.rekap(mk.getId()));
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat laporan: " + e.getMessage());
        }
    }

    @FXML
    private void eksporCsv() {
        if (cbMataKuliah.getValue() == null || tableRekap.getItems().isEmpty()) {
            AlertUtil.warning("Pilih mata kuliah dengan data rekap terlebih dahulu!");
            return;
        }
        FileChooser fc = new FileChooser();
        fc.setTitle("Simpan Laporan");
        fc.setInitialFileName("rekap-" + cbMataKuliah.getValue().getKode() + ".csv");
        fc.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV", "*.csv"));
        File file = fc.showSaveDialog(tableRekap.getScene().getWindow());
        if (file == null) {
            return;
        }
        try (PrintWriter pw = new PrintWriter(file, StandardCharsets.UTF_8)) {
            pw.println("NIM;Nama;Hadir;Izin;Sakit;Alpa;Total Sesi;Persentase");
            for (RekapPresensi r : tableRekap.getItems()) {
                pw.printf("%s;%s;%d;%d;%d;%d;%d;%s%n", r.getNim(), r.getNama(), r.getHadir(),
                        r.getIzin(), r.getSakit(), r.getAlpa(), r.getTotalSesi(), r.getPersentase());
            }
            AlertUtil.info("Laporan disimpan ke " + file.getAbsolutePath());
        } catch (IOException e) {
            AlertUtil.error("Gagal menyimpan file: " + e.getMessage());
        }
    }
}
