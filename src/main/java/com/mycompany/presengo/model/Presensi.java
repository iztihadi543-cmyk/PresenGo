package com.mycompany.presengo.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/**
 * Model status kehadiran seorang mahasiswa pada satu sesi presensi.
 */
public class Presensi {

    public static final String[] STATUS = {"Hadir", "Izin", "Sakit", "Alpa"};

    private final Mahasiswa mahasiswa;
    private final StringProperty status;

    /**
     * Membuat objek Presensi.
     *
     * @param mahasiswa objek mahasiswa
     * @param status    status kehadiran (Hadir, Izin, Sakit, atau Alpa)
     */
    public Presensi(Mahasiswa mahasiswa, String status) {
        this.mahasiswa = mahasiswa;
        this.status = new SimpleStringProperty(status);
    }

    /** @return objek mahasiswa terkait */
    public Mahasiswa getMahasiswa() {
        return mahasiswa;
    }

    /** @return NPM mahasiswa */
    public String getNim() {
        return mahasiswa.getNim();
    }

    /** @return nama mahasiswa */
    public String getNama() {
        return mahasiswa.getNama();
    }

    /** @return status kehadiran saat ini */
    public String getStatus() {
        return status.get();
    }

    /** @param status status kehadiran baru */
    public void setStatus(String status) {
        this.status.set(status);
    }

    /** @return properti JavaFX untuk binding kolom tabel */
    public StringProperty statusProperty() {
        return status;
    }
}
