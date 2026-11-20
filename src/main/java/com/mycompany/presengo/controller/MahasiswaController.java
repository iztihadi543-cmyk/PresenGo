package com.mycompany.presengo.controller;

import com.mycompany.presengo.model.Mahasiswa;
import com.mycompany.presengo.service.MahasiswaService;
import com.mycompany.presengo.util.AlertUtil;
import java.sql.SQLException;
import java.util.Locale;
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

    private final MahasiswaService mahasiswaService = new MahasiswaService();
    private Mahasiswa mahasiswaDipilih;

    @FXML
    public void initialize() {
        kolomNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        kolomNim.setCellValueFactory(new PropertyValueFactory<>("nim"));
        kolomProgramStudi.setCellValueFactory(new PropertyValueFactory<>("programStudi"));
        kolomAngkatan.setCellValueFactory(new PropertyValueFactory<>("angkatan"));

        try {
            mahasiswaService.muatData();
        } catch (SQLException e) {
            AlertUtil.error("Gagal memuat data mahasiswa: " + e.getMessage());
        }

        FilteredList<Mahasiswa> dataTersaring =
                new FilteredList<>(mahasiswaService.getDaftarMahasiswa(), d -> true);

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
            mahasiswaDipilih = baru;
            if (baru != null) {
                txtNama.setText(baru.getNama());
                txtNim.setText(baru.getNim());
                txtProgramStudi.setText(baru.getProgramStudi());
                txtAngkatan.setText(String.valueOf(baru.getAngkatan()));
            }
        });
    }

    /** Validasi form, mengembalikan objek Mahasiswa atau null jika tidak valid. */
    private Mahasiswa bacaForm() {
        String nama = txtNama.getText().trim();
        String nim = txtNim.getText().trim();
        String prodi = txtProgramStudi.getText().trim();
        String angkatanText = txtAngkatan.getText().trim();

        if (nama.isEmpty() || nim.isEmpty() || prodi.isEmpty() || angkatanText.isEmpty()) {
            AlertUtil.warning("Semua data harus diisi!");
            return null;
        }
        try {
            int angkatan = Integer.parseInt(angkatanText);
            if (angkatan <= 0) {
                AlertUtil.warning("Angkatan harus lebih dari 0!");
                return null;
            }
            return new Mahasiswa(nama, nim, prodi, angkatan);
        } catch (NumberFormatException e) {
            AlertUtil.error("Angkatan harus berupa angka!");
            return null;
        }
    }

    @FXML
    private void tambahMahasiswa() {
        Mahasiswa m = bacaForm();
        if (m == null) {
            return;
        }
        try {
            mahasiswaService.tambahMahasiswa(m);
            AlertUtil.info("Data mahasiswa berhasil ditambahkan!");
            bersihkanForm();
        } catch (IllegalArgumentException e) {
            AlertUtil.warning(e.getMessage());
        } catch (SQLException e) {
            AlertUtil.error("Database error: " + e.getMessage());
        }
    }

    @FXML
    private void ubahMahasiswa() {
        if (mahasiswaDipilih == null) {
            AlertUtil.warning("Pilih mahasiswa yang ingin diubah!");
            return;
        }
        Mahasiswa baru = bacaForm();
        if (baru == null) {
            return;
        }
        try {
            mahasiswaService.ubahMahasiswa(mahasiswaDipilih, baru);
            tableMahasiswa.refresh();
            AlertUtil.info("Data mahasiswa berhasil diperbarui!");
            bersihkanForm();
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
            mahasiswaService.hapusMahasiswa(m);
            AlertUtil.info("Data mahasiswa berhasil dihapus!");
            bersihkanForm();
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
        mahasiswaDipilih = null;
        tableMahasiswa.getSelectionModel().clearSelection();
    }
}
