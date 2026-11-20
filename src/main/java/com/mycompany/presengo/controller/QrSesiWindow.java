package com.mycompany.presengo.controller;

import com.mycompany.presengo.model.SesiPresensi;
import com.mycompany.presengo.server.PresensiServer;
import com.mycompany.presengo.service.PresensiService;
import com.mycompany.presengo.util.QrCodeUtil;
import java.sql.SQLException;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Jendela yang menampilkan QR code sesi untuk dipindai mahasiswa (cocok ditampilkan di proyektor). */
public class QrSesiWindow {

    private QrSesiWindow() {
    }

    public static void show(SesiPresensi sesi, Runnable onClose) {
        PresensiService service = new PresensiService();
        String url = PresensiServer.urlFor(sesi.getToken());

        Label judul = new Label("Scan untuk Presensi");
        judul.setStyle("-fx-font-size: 26px; -fx-font-weight: bold; -fx-text-fill: #172554;");
        Label info = new Label(sesi.getNamaMataKuliah() + "\nPertemuan " + sesi.getPertemuan()
                + " | " + sesi.getTanggal());
        info.setStyle("-fx-font-size: 15px; -fx-text-fill: #475569; -fx-text-alignment: center;");

        ImageView qr = new ImageView(QrCodeUtil.generate(url, 380));

        TextField txtUrl = new TextField(url);
        txtUrl.setEditable(false);
        txtUrl.setMaxWidth(420);

        Label hint = new Label("Pastikan HP mahasiswa terhubung ke WiFi yang sama dengan komputer ini.");
        hint.setStyle("-fx-text-fill: #64748B;");

        Label lblHadir = new Label("Hadir: 0");
        lblHadir.setStyle("-fx-font-size: 22px; -fx-font-weight: bold; -fx-text-fill: #16A34A;");

        Stage stage = new Stage();
        Button btnTutup = new Button("Tutup Sesi Presensi");
        btnTutup.setStyle("-fx-background-color: #DC2626; -fx-text-fill: white; -fx-font-size: 14px;"
                + "-fx-background-radius: 6; -fx-padding: 8 18;");
        btnTutup.setOnAction(e -> {
            try {
                service.tutupSesi(sesi);
            } catch (SQLException ex) {
                ex.printStackTrace();
            }
            stage.close();
        });

        Timeline refresh = new Timeline(new KeyFrame(Duration.seconds(2), e -> {
            try {
                lblHadir.setText("Hadir: " + service.hitungHadir(sesi.getId()));
            } catch (SQLException ignored) {
                // abaikan error sementara
            }
        }));
        refresh.setCycleCount(Timeline.INDEFINITE);
        refresh.play();

        VBox root = new VBox(12, judul, info, qr, lblHadir, txtUrl, hint, btnTutup);
        root.setAlignment(Pos.CENTER);
        root.setPadding(new Insets(25));
        root.setStyle("-fx-background-color: white;");

        stage.setTitle("QR Presensi - " + sesi);
        stage.setScene(new Scene(root, 560, 720));
        stage.setOnHidden(e -> {
            refresh.stop();
            if (onClose != null) {
                onClose.run();
            }
        });
        stage.show();
    }
}
