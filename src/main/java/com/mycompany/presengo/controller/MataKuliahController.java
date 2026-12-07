package com.mycompany.presengo.controller;

import com.mycompany.presengo.model.MataKuliah;
import com.mycompany.presengo.service.AlertUtil;
import com.mycompany.presengo.service.DataService;
import java.sql.SQLException;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

public class MataKuliahController {

    @FXML private TextField txtKode;
    @FXML private TextField txtNama;
    @FXML private TextField txtSks;
    @FXML private TextField txtDosen;
    @FXML private TableView<MataKuliah> tableMataKuliah;
    @FXML private TableColumn<MataKuliah, String> kolomKode;
    @FXML private TableColumn<MataKuliah, String> kolomNama;
    @FXML private TableColumn<MataKuliah, Integer> kolomSks;
    @FXML private TableColumn<MataKuliah, String> kolomDosen;

    private final DataService service = new DataService();

    @FXML
    public void initialize() {
        kolomKode.setCellValueFactory(new PropertyValueFactory<>("kode"));
        kolomNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        kolomSks.setCellValueFactory(new PropertyValueFactory<>("sks"));
        kolomDosen.setCellValueFactory(new PropertyValueFactory<>("dosen"));

        tableMataKuliah.getSelectionModel().selectedItemProperty().addListener((o, lama, mk) -> {
            if (mk != null) {
                txtKode.setText(mk.getKode());
                txtNama.setText(mk.getNama());
                txtSks.setText(String.valueOf(mk.getSks()));
                txtDosen.setText(mk.getDosen());
            }
        });
        muat();
    }

    private void muat() {
        try {
            tableMataKuliah.setItems(service.findAllMataKuliah());
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat mata kuliah: " + e.getMessage());
        }
    }

    private MataKuliah bacaForm(int id) {
        String kode = txtKode.getText().trim();
        String nama = txtNama.getText().trim();
        String sksText = txtSks.getText().trim();
        String dosen = txtDosen.getText().trim();

        int sks;
        try {
            sks = sksText.isEmpty() ? 0 : Integer.parseInt(sksText);
        } catch (NumberFormatException e) {
            AlertUtil.error("SKS harus berupa angka!");
            return null;
        }

        MataKuliah mk = new MataKuliah(id, kode, nama, sks, dosen);
        return AlertUtil.validasi(mk) ? mk : null;
    }

    @FXML
    private void tambah() {
        MataKuliah mk = bacaForm(0);
        if (mk == null) {
            return;
        }
        try {
            service.tambahMataKuliah(mk);
            AlertUtil.info("Mata kuliah berhasil ditambahkan!");
            bersihkan();
            muat();
        } catch (IllegalArgumentException e) {
            AlertUtil.warning(e.getMessage());
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void ubah() {
        MataKuliah dipilih = tableMataKuliah.getSelectionModel().getSelectedItem();
        if (dipilih == null) {
            AlertUtil.warning("Pilih mata kuliah yang ingin diubah!");
            return;
        }
        MataKuliah mk = bacaForm(dipilih.getId());
        if (mk == null) {
            return;
        }
        try {
            service.ubahMataKuliah(mk);
            AlertUtil.info("Mata kuliah berhasil diperbarui!");
            bersihkan();
            muat();
        } catch (IllegalArgumentException e) {
            AlertUtil.warning(e.getMessage());
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void hapus() {
        MataKuliah mk = tableMataKuliah.getSelectionModel().getSelectedItem();
        if (mk == null) {
            AlertUtil.warning("Pilih mata kuliah yang ingin dihapus!");
            return;
        }
        if (!AlertUtil.confirm("Hapus " + mk.getNama() + "? Semua sesi & presensinya ikut terhapus.")) {
            return;
        }
        try {
            service.hapusMataKuliah(mk);
            AlertUtil.info("Mata kuliah berhasil dihapus!");
            bersihkan();
            muat();
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void bersihkan() {
        txtKode.clear();
        txtNama.clear();
        txtSks.clear();
        txtDosen.clear();
        tableMataKuliah.getSelectionModel().clearSelection();
    }
}
