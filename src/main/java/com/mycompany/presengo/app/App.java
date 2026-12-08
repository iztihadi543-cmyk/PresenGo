package com.mycompany.presengo.app;

import com.mycompany.presengo.service.DatabaseConnection;
import com.mycompany.presengo.service.QrService;
import java.io.IOException;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

/**
 * Titik masuk utama aplikasi desktop JavaFX PresenGo.
 */
public class App extends Application {

    private static final double LEBAR_AWAL = 1150;
    private static final double TINGGI_AWAL = 720;
    private static final double LEBAR_MIN = 1000;
    private static final double TINGGI_MIN = 640;

    private static Scene scene;

    /**
     * Menginisialisasi database, memuat tampilan utama, dan menampilkan jendela aplikasi.
     *
     * @param stage jendela utama JavaFX
     * @throws IOException jika file FXML utama gagal dimuat
     */
    @Override
    public void start(Stage stage) throws IOException {
        try {
            DatabaseConnection.initialize();
        } catch (SQLException e) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Koneksi Database Gagal");
            alert.setHeaderText("Tidak dapat terhubung ke MySQL (Laragon)");
            alert.setContentText("Pastikan Laragon dan MySQL sudah berjalan di localhost:3306.\n\n"
                    + e.getMessage());
            alert.showAndWait();
            Platform.exit();
            return;
        }

        scene = new Scene(loadFXML("main"), LEBAR_AWAL, TINGGI_AWAL);
        scene.getStylesheets().add(
                App.class.getResource("/com/mycompany/presengo/style.css").toExternalForm());
        stage.setTitle("PresenGo - Sistem Presensi Mahasiswa");
        stage.setMinWidth(LEBAR_MIN);
        stage.setMinHeight(TINGGI_MIN);
        stage.setScene(scene);
        stage.show();
    }

    /** Menghentikan server QR mini saat aplikasi ditutup. */
    @Override
    public void stop() {
        QrService.hentikanServer();
    }

    /**
     * Memuat file FXML dari folder resources aplikasi.
     *
     * @param fxml nama file FXML tanpa ekstensi {@code .fxml}
     * @return node root hasil pemuatan FXML
     * @throws IOException jika file FXML tidak ditemukan atau gagal dibaca
     */
    public static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/com/mycompany/presengo/" + fxml + ".fxml"));
        return loader.load();
    }

    /**
     * Method utama untuk meluncurkan aplikasi JavaFX.
     *
     * @param args argumen baris perintah
     */
    public static void main(String[] args) {
        launch(args);
    }
}
