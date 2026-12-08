package com.mycompany.presengo.service;

import com.mycompany.presengo.model.Validatable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

/**
 * Utilitas untuk menampilkan dialog JavaFX dan memvalidasi objek model secara polimorfik.
 */
public final class AlertUtil {

    private AlertUtil() {
    }

    /**
     * Menampilkan dialog alert JavaFX.
     *
     * @param type    jenis alert (INFORMATION, WARNING, ERROR)
     * @param title   judul jendela dialog
     * @param message pesan yang ditampilkan
     */
    public static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * Menampilkan dialog informasi keberhasilan.
     *
     * @param message pesan informasi
     */
    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, "Berhasil", message);
    }

    /**
     * Menampilkan dialog peringatan.
     *
     * @param message pesan peringatan
     */
    public static void warning(String message) {
        show(Alert.AlertType.WARNING, "Peringatan", message);
    }

    /**
     * Menampilkan dialog kesalahan.
     *
     * @param message pesan kesalahan
     */
    public static void error(String message) {
        show(Alert.AlertType.ERROR, "Kesalahan", message);
    }

    /**
     * Menampilkan dialog konfirmasi OK / Cancel.
     *
     * @param message pertanyaan konfirmasi
     * @return {@code true} jika pengguna menekan tombol OK
     */
    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /**
     * Memvalidasi objek model secara polimorfik; menampilkan peringatan jika tidak valid.
     *
     * @param model objek yang mengimplementasikan {@link Validatable}
     * @return {@code true} jika valid, {@code false} jika terjadi {@link IllegalArgumentException}
     */
    public static boolean validasi(Validatable model) {
        try {
            model.validasi();
            return true;
        } catch (IllegalArgumentException e) {
            warning(e.getMessage());
            return false;
        }
    }
}
