package com.mycompany.presengo.controller;

import com.mycompany.presengo.model.MataKuliah;
import com.mycompany.presengo.model.Presensi;
import com.mycompany.presengo.model.SesiPresensi;
import com.mycompany.presengo.service.AlertUtil;
import com.mycompany.presengo.service.DataService;
import com.mycompany.presengo.service.PresensiService;
import java.io.IOException;
import java.sql.SQLException;
import java.time.LocalDate;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.ComboBoxTableCell;
import javafx.scene.control.cell.PropertyValueFactory;

public class SesiController {

    @FXML private ComboBox<MataKuliah> cbMataKuliah;
    @FXML private TextField txtPertemuan;
    @FXML private DatePicker dpTanggal;
    @FXML private TextField txtTopik;

    @FXML private TableView<SesiPresensi> tableSesi;
    @FXML private TableColumn<SesiPresensi, String> kolomMk;
    @FXML private TableColumn<SesiPresensi, Integer> kolomPertemuan;
    @FXML private TableColumn<SesiPresensi, LocalDate> kolomTanggal;
    @FXML private TableColumn<SesiPresensi, String> kolomTopik;
    @FXML private TableColumn<SesiPresensi, String> kolomStatus;

    @FXML private Label lblSesiDipilih;
    @FXML private TableView<Presensi> tablePresensi;
    @FXML private TableColumn<Presensi, String> kolomNim;
    @FXML private TableColumn<Presensi, String> kolomNama;
    @FXML private TableColumn<Presensi, String> kolomKehadiran;

    private final PresensiService presensiService = new PresensiService();
    private final DataService dataService = new DataService();

    @FXML
    public void initialize() {
        dpTanggal.setValue(LocalDate.now());

        kolomMk.setCellValueFactory(new PropertyValueFactory<>("namaMataKuliah"));
        kolomPertemuan.setCellValueFactory(new PropertyValueFactory<>("pertemuan"));
        kolomTanggal.setCellValueFactory(new PropertyValueFactory<>("tanggal"));
        kolomTopik.setCellValueFactory(new PropertyValueFactory<>("topik"));
        kolomStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        kolomNim.setCellValueFactory(new PropertyValueFactory<>("nim"));
        kolomNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        kolomKehadiran.setCellValueFactory(c -> c.getValue().statusProperty());
        kolomKehadiran.setCellFactory(
                ComboBoxTableCell.forTableColumn(FXCollections.observableArrayList(Presensi.STATUS)));
        tablePresensi.setEditable(true);

        tableSesi.getSelectionModel().selectedItemProperty()
                .addListener((o, lama, sesi) -> muatPresensi(sesi));

        try {
            cbMataKuliah.setItems(dataService.findAllMataKuliah());
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat mata kuliah: " + e.getMessage());
        }
        muatSesi();
    }

    private void muatSesi() {
        try {
            tableSesi.setItems(presensiService.findAllSesi());
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat sesi: " + e.getMessage());
        }
    }

    private void muatPresensi(SesiPresensi sesi) {
        if (sesi == null) {
            lblSesiDipilih.setText("Pilih sesi untuk mencatat presensi");
            tablePresensi.getItems().clear();
            return;
        }
        lblSesiDipilih.setText("Presensi: " + sesi + " [" + sesi.getStatus() + "]");
        try {
            tablePresensi.setItems(presensiService.findPresensi(sesi.getId()));
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat presensi: " + e.getMessage());
        }
    }

    @FXML
    private void buatSesi() {
        MataKuliah mk = cbMataKuliah.getValue();
        if (mk == null || txtPertemuan.getText().isBlank() || dpTanggal.getValue() == null) {
            AlertUtil.warning("Mata kuliah, pertemuan, dan tanggal wajib diisi!");
            return;
        }
        try {
            int pertemuan = Integer.parseInt(txtPertemuan.getText().trim());
            if (pertemuan <= 0) {
                AlertUtil.warning("Pertemuan harus lebih dari 0!");
                return;
            }
            presensiService.tambahSesi(mk.getId(), pertemuan, dpTanggal.getValue(),
                    txtTopik.getText().trim());
            AlertUtil.info("Sesi presensi berhasil dibuat!");
            txtPertemuan.clear();
            txtTopik.clear();
            muatSesi();
        } catch (NumberFormatException e) {
            AlertUtil.error("Pertemuan harus berupa angka!");
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    private SesiPresensi sesiTerpilih() {
        SesiPresensi s = tableSesi.getSelectionModel().getSelectedItem();
        if (s == null) {
            AlertUtil.warning("Pilih sesi terlebih dahulu!");
        }
        return s;
    }

    @FXML
    private void bukaSesiQr() {
        SesiPresensi s = sesiTerpilih();
        if (s == null) {
            return;
        }
        try {
            if (!s.isDibuka() || s.getToken() == null) {
                presensiService.bukaSesi(s);
            }
            tableSesi.refresh();
            muatPresensi(s);
            QrController.tampilkan(s, () -> {
                tableSesi.refresh();
                muatPresensi(tableSesi.getSelectionModel().getSelectedItem());
            });
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        } catch (IOException e) {
            AlertUtil.error("Gagal membuka jendela QR: " + e.getMessage());
        }
    }

    @FXML
    private void tutupSesi() {
        SesiPresensi s = sesiTerpilih();
        if (s == null) {
            return;
        }
        try {
            presensiService.tutupSesi(s);
            QrController.tutupJendela(s.getId());
            tableSesi.refresh();
            muatPresensi(s);
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void refreshPresensi() {
        muatPresensi(tableSesi.getSelectionModel().getSelectedItem());
    }

    @FXML
    private void hapusSesi() {
        SesiPresensi s = sesiTerpilih();
        if (s == null || !AlertUtil.confirm("Hapus sesi ini beserta data presensinya?")) {
            return;
        }
        try {
            QrController.tutupJendela(s.getId());
            presensiService.hapusSesi(s);
            muatSesi();
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void semuaHadir() {
        SesiPresensi s = sesiTerpilih();
        if (s == null) {
            return;
        }
        for (Presensi p : tablePresensi.getItems()) {
            p.setStatus("Hadir");
        }
    }

    @FXML
    private void simpanPresensi() {
        SesiPresensi s = sesiTerpilih();
        if (s == null) {
            return;
        }
        if (tablePresensi.getItems().isEmpty()) {
            AlertUtil.warning("Belum ada data mahasiswa.");
            return;
        }
        try {
            int jumlah = presensiService.simpanPresensi(s.getId(), tablePresensi.getItems());
            if (jumlah == 0) {
                AlertUtil.info("Tidak ada perubahan presensi yang perlu disimpan.");
            } else {
                AlertUtil.info(jumlah + " data presensi berhasil disimpan!");
                muatPresensi(s);
            }
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }
}
