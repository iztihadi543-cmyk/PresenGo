package com.mycompany.presengo.service;

import com.mycompany.presengo.model.Validatable;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public final class AlertUtil {

    private AlertUtil() {
    }

    public static void show(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    public static void info(String message) {
        show(Alert.AlertType.INFORMATION, "Berhasil", message);
    }

    public static void warning(String message) {
        show(Alert.AlertType.WARNING, "Peringatan", message);
    }

    public static void error(String message) {
        show(Alert.AlertType.ERROR, "Kesalahan", message);
    }

    public static boolean confirm(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK;
    }

    /** Pertanyaan dengan tombol Ya / Tidak. */
    public static boolean yaTidak(String message) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, message, ButtonType.YES, ButtonType.NO);
        alert.setTitle("Konfirmasi");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.NO) == ButtonType.YES;
    }

    /** Memvalidasi objek model secara polimorfik; menampilkan peringatan jika tidak valid. */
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
