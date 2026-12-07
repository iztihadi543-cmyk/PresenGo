package com.mycompany.presengo.app;

import com.mycompany.presengo.service.DatabaseConnection;
import com.mycompany.presengo.service.PresensiServer;
import java.io.IOException;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.stage.Stage;

public class App extends Application {

    private static Scene scene;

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

        try {
            PresensiServer.start();
        } catch (IOException e) {
            Alert alert = new Alert(Alert.AlertType.WARNING);
            alert.setTitle("Server Presensi");
            alert.setHeaderText("Server presensi QR gagal dijalankan di port " + PresensiServer.PORT);
            alert.setContentText("Presensi via scan QR tidak tersedia. Pastikan port tidak dipakai aplikasi lain.\n\n"
                    + e.getMessage());
            alert.showAndWait();
        }

        scene = new Scene(loadFXML("main"), 1150, 720);
        scene.getStylesheets().add(
                App.class.getResource("/com/mycompany/presengo/style.css").toExternalForm());
        stage.setTitle("PresenGo - Sistem Presensi Mahasiswa");
        stage.setMinWidth(1000);
        stage.setMinHeight(640);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() {
        PresensiServer.stop();
    }

    public static Parent loadFXML(String fxml) throws IOException {
        FXMLLoader loader = new FXMLLoader(
                App.class.getResource("/com/mycompany/presengo/" + fxml + ".fxml"));
        return loader.load();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
