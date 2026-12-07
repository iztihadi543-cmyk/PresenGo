package com.mycompany.presengo.controller;

import com.mycompany.presengo.model.Mahasiswa;
import com.mycompany.presengo.service.AlertUtil;
import com.mycompany.presengo.service.DataService;
import java.sql.SQLException;
import java.util.Locale;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class MahasiswaController {

    @FXML private TextField txtNama;
    @FXML private TextField txtNim;
    @FXML private TextField txtProgramStudi;
    @FXML private TextField txtAngkatan;
    @FXML private TextField txtCari;
    @FXML private TableView<Mahasiswa> tableMahasiswa;
    @FXML private TableColumn<Mahasiswa, String> kolomNama;
    @FXML private TableColumn<Mahasiswa, String> kolomNim;
    @FXML private TableColumn<Mahasiswa, String> kolomProgramStudi;
    @FXML private TableColumn<Mahasiswa, Integer> kolomAngkatan;

    private final DataService dataService = new DataService();
    private final ObservableList<Mahasiswa> daftarMahasiswa = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        kolomNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        kolomNim.setCellValueFactory(new PropertyValueFactory<>("nim"));
        kolomProgramStudi.setCellValueFactory(new PropertyValueFactory<>("programStudi"));
        kolomAngkatan.setCellValueFactory(new PropertyValueFactory<>("angkatan"));

        FilteredList<Mahasiswa> dataTersaring = new FilteredList<>(daftarMahasiswa, d -> true);
        txtCari.textProperty().addListener((obs, lama, baru) ->
                dataTersaring.setPredicate(m -> {
                    if (baru == null || baru.isBlank()) {
                        return true;
                    }
                    String k = baru.toLowerCase(Locale.ROOT);
                    return m.getNama().toLowerCase(Locale.ROOT).contains(k)
                            || m.getNim().toLowerCase(Locale.ROOT).contains(k);
                }));
        tableMahasiswa.setItems(dataTersaring);

        tableMahasiswa.getSelectionModel().selectedItemProperty().addListener((obs, lama, baru) -> {
            if (baru != null) {
                txtNama.setText(baru.getNama());
                txtNim.setText(baru.getNim());
                txtProgramStudi.setText(baru.getProgramStudi());
                txtAngkatan.setText(String.valueOf(baru.getAngkatan()));
            }
        });

        muatData();
    }

    private void muatData() {
        try {
            daftarMahasiswa.setAll(dataService.findAllMahasiswa());
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat data mahasiswa: " + e.getMessage());
        }
    }

    /** Membaca dan memvalidasi form, mengembalikan objek Mahasiswa atau null jika tidak valid. */
    private Mahasiswa bacaForm(int id) {
        String nama = txtNama.getText().trim();
        String nim = txtNim.getText().trim();
        String prodi = txtProgramStudi.getText().trim();
        String angkatanText = txtAngkatan.getText().trim();

        int angkatan;
        try {
            angkatan = angkatanText.isEmpty() ? 0 : Integer.parseInt(angkatanText);
        } catch (NumberFormatException e) {
            AlertUtil.error("Angkatan harus berupa angka!");
            return null;
        }

        Mahasiswa m = new Mahasiswa(id, nama, nim, prodi, angkatan);
        return AlertUtil.validasi(m) ? m : null;
    }

    @FXML
    private void tambahMahasiswa() {
        Mahasiswa m = bacaForm(0);
        if (m == null) {
            return;
        }
        try {
            dataService.tambahMahasiswa(m);
            AlertUtil.info("Data mahasiswa berhasil ditambahkan!");
            bersihkanForm();
            muatData();
        } catch (IllegalArgumentException e) {
            AlertUtil.warning(e.getMessage());
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void ubahMahasiswa() {
        Mahasiswa dipilih = tableMahasiswa.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            AlertUtil.warning("Pilih mahasiswa yang ingin diubah!");
            return;
        }
        Mahasiswa baru = bacaForm(dipilih.getId());
        if (baru == null) {
            return;
        }
        try {
            dataService.ubahMahasiswa(baru);
            AlertUtil.info("Data mahasiswa berhasil diperbarui!");
            bersihkanForm();
            muatData();
        } catch (IllegalArgumentException e) {
            AlertUtil.warning(e.getMessage());
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void hapusMahasiswa() {
        Mahasiswa m = tableMahasiswa.getSelectionModel().getSelectedItem();
        if (m == null) {
            AlertUtil.warning("Pilih mahasiswa yang ingin dihapus!");
            return;
        }
        if (!AlertUtil.confirm("Hapus mahasiswa " + m.getNama() + " beserta data presensinya?")) {
            return;
        }
        try {
            dataService.hapusMahasiswa(m);
            AlertUtil.info("Data mahasiswa berhasil dihapus!");
            bersihkanForm();
            muatData();
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void bersihkanForm() {
        txtNama.clear();
        txtNim.clear();
        txtProgramStudi.clear();
        txtAngkatan.clear();
        tableMahasiswa.getSelectionModel().clearSelection();
    }
}
