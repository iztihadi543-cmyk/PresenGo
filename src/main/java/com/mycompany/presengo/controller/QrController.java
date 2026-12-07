package com.mycompany.presengo.controller;

import com.mycompany.presengo.app.App;
import com.mycompany.presengo.model.SesiPresensi;
import com.mycompany.presengo.service.AlertUtil;
import com.mycompany.presengo.service.PresensiServer;
import com.mycompany.presengo.service.PresensiService;
import com.mycompany.presengo.service.QrCodeUtil;
import java.io.IOException;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;

/** Controller jendela QR (qr.fxml) yang ditampilkan ke mahasiswa. */
public class QrController {

    private static final Map<Integer, QrController> jendelaTerbuka = new HashMap<>();

    @FXML private Label lblInfo;
    @FXML private ImageView imgQr;
    @FXML private TextField txtUrl;
    @FXML private Label lblPeringatan;

    private final PresensiService service = new PresensiService();
    private SesiPresensi sesi;
    private Runnable onClose;
    private Stage stage;

    public static void tampilkan(SesiPresensi sesi, Runnable onClose) throws IOException {
        QrController terbuka = jendelaTerbuka.get(sesi.getId());
        if (terbuka != null) {
            terbuka.sesi = sesi;
            terbuka.onClose = onClose;
            terbuka.stage.toFront();
            return;
        }
        if (!pastikanServerBerjalan()) {
            return;
        }
        FXMLLoader loader = new FXMLLoader(QrController.class.getResource("/com/mycompany/presengo/qr.fxml"));
        Parent root = loader.load();
        QrController controller = loader.getController();

        Scene scene = new Scene(root, 500, 640);
        scene.getStylesheets().add(App.class.getResource("/com/mycompany/presengo/style.css").toExternalForm());

        Stage stage = new Stage();
        stage.setTitle("QR Presensi - " + sesi);
        stage.setScene(scene);
        controller.mulai(sesi, stage, onClose);
        jendelaTerbuka.put(sesi.getId(), controller);
        stage.show();
    }

    public static void tutupJendela(int sesiId) {
        QrController terbuka = jendelaTerbuka.get(sesiId);
        if (terbuka != null) {
            terbuka.stage.close();
        }
    }

    private static boolean pastikanServerBerjalan() {
        if (PresensiServer.isRunning()) {
            return true;
        }
        try {
            PresensiServer.start();
            return true;
        } catch (IOException e) {
            AlertUtil.error("Server presensi gagal dijalankan di port " + PresensiServer.PORT
                    + ".\nPastikan port tidak dipakai aplikasi lain.\n\n" + e.getMessage());
            return false;
        }
    }

    private void mulai(SesiPresensi sesi, Stage stage, Runnable onClose) {
        this.sesi = sesi;
        this.stage = stage;
        this.onClose = onClose;

        lblInfo.setText(sesi.getNamaMataKuliah() + "\nPertemuan " + sesi.getPertemuan() + " | " + sesi.getTanggal());

        String ip = PresensiServer.getIpLokal();
        if ("localhost".equals(ip)) {
            lblPeringatan.setText("Komputer tidak terhubung ke WiFi/LAN, HP tidak akan bisa membuka QR ini.");
            lblPeringatan.setManaged(true);
            lblPeringatan.setVisible(true);
        }

        String url = PresensiServer.urlFor(ip, sesi.getToken());
        imgQr.setImage(QrCodeUtil.generate(url, 320));
        txtUrl.setText(url);

        stage.setOnCloseRequest(e -> tanyaTutupSesi());
        stage.setOnHidden(e -> {
            jendelaTerbuka.remove(sesi.getId());
            if (onClose != null) {
                onClose.run();
            }
        });
    }

    @FXML
    private void tutupSesi() {
        try {
            service.tutupSesi(sesi);
            stage.close();
        } catch (SQLException e) {
            AlertUtil.error("Gagal menutup sesi: " + e.getMessage());
        }
    }

    private void tanyaTutupSesi() {
        boolean tutup = AlertUtil.yaTidak("Tutup juga sesi presensi ini?\n\n"
                + "Ya: sesi ditutup dan QR tidak berlaku lagi.\n"
                + "Tidak: hanya jendela QR yang ditutup, sesi tetap DIBUKA.");
        if (!tutup) {
            return;
        }
        try {
            service.tutupSesi(sesi);
        } catch (SQLException e) {
            AlertUtil.error("Gagal menutup sesi: " + e.getMessage());
        }
    }
}
