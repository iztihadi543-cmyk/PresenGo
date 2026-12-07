package com.mycompany.presengo.service;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.io.OutputStream;
import java.net.DatagramSocket;
import java.net.Inet4Address;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.NetworkInterface;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.sql.SQLException;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Server HTTP kecil di dalam aplikasi admin. Mahasiswa memindai QR yang berisi
 * URL ke server ini, lalu mengisi NPM untuk presensi.
 */
public final class PresensiServer {

    public static final int PORT = 8080;

    private static HttpServer server;
    private static ExecutorService executor;
    private static final PresensiService service = new PresensiService();

    private PresensiServer() {
    }

    public static synchronized void start() throws IOException {
        if (server != null) {
            return;
        }
        server = HttpServer.create(new InetSocketAddress("0.0.0.0", PORT), 0);
        server.createContext("/presensi", PresensiServer::handle);
        executor = Executors.newFixedThreadPool(8);
        server.setExecutor(executor);
        server.start();
    }

    public static synchronized void stop() {
        if (server != null) {
            server.stop(0);
            server = null;
        }
        if (executor != null) {
            executor.shutdownNow();
            executor = null;
        }
    }

    public static synchronized boolean isRunning() {
        return server != null;
    }

    /** URL lengkap untuk dimasukkan ke dalam QR Code. */
    public static String urlFor(String ip, String token) {
        return "http://" + ip + ":" + PORT + "/presensi?token=" + token;
    }

    /** Mencari IPv4 jaringan lokal (WiFi/LAN) utama komputer, atau "localhost" jika offline. */
    public static String getIpLokal() {
        try (DatagramSocket s = new DatagramSocket()) {
            s.connect(InetAddress.getByName("8.8.8.8"), 80);
            InetAddress a = s.getLocalAddress();
            if (a instanceof Inet4Address && a.isSiteLocalAddress()) {
                return a.getHostAddress();
            }
        } catch (IOException ignored) {
        }
        try {
            for (NetworkInterface ni : Collections.list(NetworkInterface.getNetworkInterfaces())) {
                String n = ni.getDisplayName().toLowerCase();
                if (!ni.isUp() || ni.isLoopback() || n.contains("vmware") || n.contains("virtualbox")
                        || n.contains("vbox") || n.contains("hyper-v") || n.contains("wsl")) {
                    continue;
                }
                for (InetAddress a : Collections.list(ni.getInetAddresses())) {
                    if (a instanceof Inet4Address && a.isSiteLocalAddress()) {
                        return a.getHostAddress();
                    }
                }
            }
        } catch (IOException ignored) {
        }
        return "localhost";
    }

    // ===================== HANDLER =====================

    private static void handle(HttpExchange ex) throws IOException {
        String html;
        try {
            if ("POST".equalsIgnoreCase(ex.getRequestMethod())) {
                html = prosesPresensi(ex);
            } else {
                Map<String, String> query = parse(ex.getRequestURI().getRawQuery());
                html = tampilkanForm(query.getOrDefault("token", ""), null);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            html = resultPage(false, "Terjadi kesalahan penyimpanan data",
                    "Presensi belum tercatat. Silakan coba lagi atau hubungi dosen.");
        } catch (RuntimeException e) {
            e.printStackTrace();
            html = resultPage(false, "Terjadi kesalahan server", "Silakan coba lagi.");
        }
        send(ex, html);
    }

    private static String tampilkanForm(String token, String error) throws SQLException {
        String info;
        try {
            info = service.infoSesi(token);
        } catch (PresensiException e) {
            return resultPage(false, "QR tidak berlaku", esc(e.getMessage()));
        }
        String err = error == null ? "" : "<div class='err'>" + esc(error) + "</div>";
        return page("""
            <h2>Presensi Mahasiswa</h2>
            <p class='info'>%s</p>
            %s
            <form method='post' action='/presensi'>
              <input type='hidden' name='token' value='%s'>
              <input name='nim' placeholder='Masukkan NPM' inputmode='numeric' pattern='[0-9]+' autofocus required>
              <button type='submit'>Hadir</button>
            </form>
            """.formatted(esc(info), err, esc(token)));
    }

    private static String prosesPresensi(HttpExchange ex) throws IOException, SQLException {
        String body = new String(ex.getRequestBody().readAllBytes(), StandardCharsets.UTF_8);
        Map<String, String> form = parse(body);
        String token = form.getOrDefault("token", "");
        String nim = form.getOrDefault("nim", "").trim();
        if (nim.isEmpty()) {
            return tampilkanForm(token, "NPM wajib diisi.");
        }
        if (!nim.matches("\\d+")) {
            return tampilkanForm(token, "NPM harus berupa angka.");
        }
        try {
            String nama = service.presensiViaQr(token, nim);
            return resultPage(true, "Presensi berhasil!",
                    esc(nama) + " (" + esc(nim) + ") tercatat <b>HADIR</b>.");
        } catch (PresensiException e) {
            return tampilkanForm(token, e.getMessage());
        }
    }

    // ===================== HTML =====================

    private static String resultPage(boolean ok, String title, String msg) {
        return page("<div class='icon'>" + (ok ? "&#10004;" : "&#10006;") + "</div>"
                + "<h2 style='color:" + (ok ? "#16A34A" : "#DC2626") + "'>" + title + "</h2>"
                + "<p>" + msg + "</p>");
    }

    private static String page(String content) {
        return """
            <!DOCTYPE html><html><head><meta charset='UTF-8'>
            <meta name='viewport' content='width=device-width, initial-scale=1'>
            <title>PresenGo</title><style>
            body{font-family:Segoe UI,Arial,sans-serif;background:#F4F6FA;margin:0;padding:20px}
            .card{max-width:420px;margin:30px auto;background:#fff;border-radius:14px;padding:26px;
                  box-shadow:0 4px 18px rgba(0,0,0,.08);text-align:center}
            .brand{color:#172554;font-weight:bold;font-size:22px}
            .info{color:#475569;background:#EFF6FF;padding:10px;border-radius:8px}
            input{width:100%%;box-sizing:border-box;padding:14px;font-size:18px;border:1px solid #CBD5E1;
                  border-radius:8px;margin:10px 0}
            button{width:100%%;padding:14px;font-size:18px;background:#2563EB;color:#fff;border:0;border-radius:8px}
            .err{color:#B91C1C;background:#FEE2E2;padding:10px;border-radius:8px;margin:8px 0}
            .icon{font-size:56px}
            </style></head><body><div class='card'><div class='brand'>PresenGo</div>%s</div></body></html>
            """.formatted(content);
    }

    private static void send(HttpExchange ex, String html) throws IOException {
        byte[] b = html.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", "text/html; charset=UTF-8");
        ex.getResponseHeaders().set("Cache-Control", "no-store");
        ex.sendResponseHeaders(200, b.length);
        try (OutputStream os = ex.getResponseBody()) {
            os.write(b);
        }
    }

    private static Map<String, String> parse(String s) {
        Map<String, String> m = new HashMap<>();
        if (s == null || s.isEmpty()) {
            return m;
        }
        for (String pair : s.split("&")) {
            int i = pair.indexOf('=');
            if (i > 0) {
                m.put(URLDecoder.decode(pair.substring(0, i), StandardCharsets.UTF_8),
                        URLDecoder.decode(pair.substring(i + 1), StandardCharsets.UTF_8));
            }
        }
        return m;
    }

    private static String esc(String s) {
        if (s == null) {
            return "";
        }
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
                .replace("\"", "&quot;").replace("'", "&#39;");
    }
}
