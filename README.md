# PresenGo

**PresenGo** adalah aplikasi desktop manajemen presensi mahasiswa berbasis **JavaFX** dan **MySQL (JDBC)** yang menerapkan prinsip **Pemrograman Berorientasi Objek (PBO)**, arsitektur **MVC**, **Clean Code**, serta fitur **QR Code** untuk pencatatan kehadiran mandiri melalui HP.

## Fitur Utama

- **Sesi & Presensi:** buat, buka, tutup, dan hapus sesi perkuliahan; tampilkan **QR Code** agar mahasiswa bisa mencatat kehadiran langsung dari HP (jaringan WiFi/hotspot lokal yang sama); serta ubah status kehadiran (`Hadir`, `Izin`, `Sakit`, `Alpa`) secara langsung dengan penyimpanan otomatis ke MySQL.
- **Data Mahasiswa:** CRUD data mahasiswa beserta validasi input.
- **Mata Kuliah:** CRUD data mata kuliah dan dosen pengampu beserta validasi input.

## Struktur Arsitektur MVC

```text
PresenGo/
├── pom.xml
├── database/
│   └── presengo.sql              # Skema tabel & data awal MySQL
└── src/
    ├── main/
    │   ├── java/com/mycompany/presengo/
    │   │   ├── app/              # Entry point aplikasi (App.java)
    │   │   ├── model/            # MODEL: Pengguna, Mahasiswa, MataKuliah, SesiPresensi, Presensi, Validatable
    │   │   ├── controller/       # CONTROLLER: MainController, SesiController, MahasiswaController, MataKuliahController
    │   │   └── service/          # SERVICE: DatabaseConnection, DataService, PresensiService, QrService, AlertUtil
    │   └── resources/com/mycompany/presengo/
    │       ├── main.fxml         # VIEW: Kerangka navigasi utama
    │       ├── sesi.fxml         # VIEW: Halaman Sesi & Presensi
    │       ├── mahasiswa.fxml    # VIEW: Halaman Data Mahasiswa
    │       ├── matakuliah.fxml   # VIEW: Halaman Mata Kuliah
    │       └── style.css         # Gaya tampilan JavaFX
    └── test/
        └── java/com/mycompany/presengo/model/
            ├── MahasiswaTest.java
            ├── MataKuliahTest.java
            └── SesiPresensiTest.java
```

## Prasyarat

- **JDK 21**
- **Apache Maven** (atau Apache NetBeans)
- **MySQL / Laragon** berjalan di `localhost:3306` (user `root`, password kosong — dapat diatur di `service/DatabaseConnection.java`)

## Cara Menjalankan Aplikasi

1. Pastikan **Laragon / MySQL** sudah berjalan.
2. Database `presengo` dan 4 tabelnya dibuat otomatis saat aplikasi dijalankan (atau impor `database/presengo.sql` untuk memuat 36 data awal mahasiswa).
3. Jalankan aplikasi melalui NetBeans (**Run Project**) atau terminal:
   ```bash
   mvn clean javafx:run
   ```

## Cara Menjalankan Unit Testing (JUnit 5)

Jalankan pengujian otomatis melalui NetBeans (**Test Project**) atau terminal:

```bash
mvn test
```

Seluruh skenario pengujian (`MahasiswaTest`, `MataKuliahTest`, `SesiPresensiTest`) mencakup kasus normal, kasus batas (*boundary*), dan penanganan exception (`IllegalArgumentException`).
