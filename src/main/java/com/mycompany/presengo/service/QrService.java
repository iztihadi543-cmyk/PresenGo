package com.mycompany.presengo.service;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.WriterException;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.QRCodeWriter;
import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.DatagramSocket;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import javafx.scene.image.Image;
import javafx.scene.image.PixelWriter;
import javafx.scene.image.WritableImage;
import javafx.scene.paint.Color;

/**
 * Layanan QR Code dan server HTTP mini untuk presensi mahasiswa melalui HP.
 */
public final class QrService {

    public static final int PORT = 8080;
    private static final int HTTP_OK = 200;
    private static final String DNS_PROBE_HOST = "8.8.8.8";
    private static final int DNS_PROBE_PORT = 80;

    private static HttpServer server;
    private static Runnable onPresensiMasuk;
    private static final PresensiService presensiService = new PresensiService();

    private QrService() {
    }

    /**
     * Mendaftarkan callback yang dijalankan setiap kali presensi QR berhasil disimpan.
     *
     * @param aksi aksi pembaruan UI (misalnya me-refresh tabel presensi)
     */
    public static void setOnPresensiMasuk(Runnable aksi) {
        onPresensiMasuk = aksi;
    }

    /**
     * Menjalankan server HTTP mini di port {@value #PORT} jika belum berjalan.
     *
     * @throws IOException jika port gagal dibuka atau sudah digunakan aplikasi lain
     */
    public static void mulaiServer() throws IOException {
        if (server == null) {
            server = HttpServer.create(new InetSocketAddress(PORT), 0);
            server.createContext("/presensi", QrService::tangani);
            server.start();
        }
    }

    /** Menghentikan server HTTP mini apabila sedang berjalan. */
    public static void hentikanServer() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
    }

    /**
     * Membentuk URL presensi lokal untuk suatu sesi.
     *
     * @param sesiId ID sesi presensi
     * @return URL lengkap menuju halaman presensi sesi tersebut
     */
    public static String getUrl(int sesiId) {
        String ip = "localhost";
        try (DatagramSocket s = new DatagramSocket()) {
            s.connect(InetAddress.getByName(DNS_PROBE_HOST), DNS_PROBE_PORT);
            ip = s.getLocalAddress().getHostAddress();
        } catch (IOException e) {
            System.err.println("Deteksi IP lokal gagal, fallback ke localhost: " + e.getMessage());
        }
        return "http://" + ip + ":" + PORT + "/presensi?sesi=" + sesiId;
    }

    /**
     * Mengonversi teks menjadi gambar QR Code untuk ditampilkan pada JavaFX.
     *
     * @param teks   teks atau URL yang akan dikodekan ke QR
     * @param ukuran lebar dan tinggi gambar QR dalam piksel
     * @return objek {@link Image} berisi gambar QR Code
     * @throws IllegalStateException jika proses encoding QR gagal
     */
    public static Image buatGambarQr(String teks, int ukuran) {
        try {
            BitMatrix m = new QRCodeWriter().encode(teks, BarcodeFormat.QR_CODE, ukuran, ukuran);
            WritableImage img = new WritableImage(m.getWidth(), m.getHeight());
            PixelWriter pw = img.getPixelWriter();
            for (int x = 0; x < m.getWidth(); x++) {
                for (int y = 0; y < m.getHeight(); y++) {
                    pw.setColor(x, y, m.get(x, y) ? Color.BLACK : Color.WHITE);
                }
            }
            return img;
        } catch (WriterException e) {
            throw new IllegalStateException("Gagal membuat QR: " + e.getMessage(), e);
        }
    }

    private static void tangani(HttpExchange ex) throws IOException {
        String html;
        if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
            String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
            String sesi = param(body, "sesi");
            String nim = param(body, "nim").trim();
            try {
                String nama = presensiService.catatHadirByNim(Integer.parseInt(sesi), nim);
                if (onPresensiMasuk != null) {
                    onPresensiMasuk.run();
                }
                html = "<h2>Presensi Berhasil</h2><p>Halo <b>" + nama + "</b>, kehadiran tercatat.</p>";
            } catch (Exception e) {
                html = form(sesi, e.getMessage());
            }
        } else {
            html = form(param(ex.getRequestURI().getRawQuery(), "sesi"), null);
        }

        byte[] data = ("<!DOCTYPE html><html><head><meta charset='UTF-8'>"
                + "<meta name='viewport' content='width=device-width,initial-scale=1'></head>"
                + "<body style='font-family:sans-serif;max-width:340px;margin:40px auto'>" + html + "</body></html>")
                .getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.sendResponseHeaders(HTTP_OK, data.length);
        try (OutputStream out = ex.getResponseBody()) {
            out.write(data);
        }
    }

    private static String form(String sesi, String err) {
        String pesan = (err == null) ? "" : "<p style='color:red'>" + err + "</p>";
        return "<h2>PresenGo</h2>" + pesan
                + "<form method='POST' action='/presensi'>"
                + "<input type='hidden' name='sesi' value='" + sesi + "'>"
                + "<input name='nim' placeholder='Masukkan NPM' required style='width:100%;padding:10px;margin:8px 0'>"
                + "<button style='width:100%;padding:10px;background:#2563eb;color:#fff;border:0'>Hadir</button></form>";
    }

    private static String param(String q, String key) {
        if (q == null) {
            return "";
        }
        for (String p : q.split("&")) {
            String[] kv = p.split("=", 2);
            if (kv.length == 2 && kv[0].equals(key)) {
                return URLDecoder.decode(kv[1], StandardCharsets.UTF_8);
            }
        }
        return "";
    }
}
