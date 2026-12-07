package com.mycompany.presengo.model;

import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;

/** Status kehadiran seorang mahasiswa pada satu sesi (dipakai tabel presensi manual). */
public class Presensi {

    public static final String[] STATUS = {"Hadir", "Izin", "Sakit", "Alpa"};

    private final Mahasiswa mahasiswa;
    private final StringProperty status;

    public Presensi(Mahasiswa mahasiswa, String status) {
        this.mahasiswa = mahasiswa;
        this.status = new SimpleStringProperty(status);
    }

    public Mahasiswa getMahasiswa() {
        return mahasiswa;
    }

    public String getNim() {
        return mahasiswa.getNim();
    }

    public String getNama() {
        return mahasiswa.getNama();
    }

    public String getStatus() {
        return status.get();
    }

    public void setStatus(String status) {
        this.status.set(status);
    }

    public StringProperty statusProperty() {
        return status;
    }
}
