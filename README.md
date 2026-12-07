# PresenGo

**PresenGo** is a student attendance management application designed to provide a more structured, practical, and efficient approach to attendance management.

The project aims to develop a digital attendance system with a focus on simplicity, usability, and reliable data management. Built with Java, PresenGo is designed to evolve into a more complete and maintainable application.

## Overview

Attendance management is an important part of academic activities. However, conventional attendance processes can be time-consuming and difficult to manage efficiently.

PresenGo aims to simplify this process through a digital system that supports attendance recording and student data management.

## Key Objectives

- Simplify student attendance management.
- Provide a structured approach to storing and managing student information.
- Build a maintainable application using Object-Oriented Programming principles.
- Establish a foundation for future attendance features and improvements.

## Tech Stack

| Technology | Purpose |
|---|---|
| Java | Main programming language |
| JavaFX | Desktop user interface |
| Maven | Dependency and project management |
| Apache NetBeans | Development environment |

## Project Structure

```text
PresenGo/
├── pom.xml
└── src/
    └── main/
        ├── java/
        │   └── com/mycompany/presengo/
        │       ├── app/
        │       ├── controller/
        │       ├── model/
        │       └── service/
        └── resources/
            └── com/mycompany/presengo/
```

## Getting Started

### Prerequisites

- Java Development Kit (JDK)
- Apache NetBeans or another Java IDE
- Maven

### Installation

1. Clone this repository:

   ```bash
   git clone https://github.com/USERNAME/PresenGo.git
   ```

2. Open the project in Apache NetBeans.
3. Allow Maven to resolve the required dependencies.
4. Run `App.java` (atau tombol Run di NetBeans) to launch the JavaFX application.

## Fitur

- Dashboard: total mahasiswa, mata kuliah, sesi aktif, dan jumlah hadir hari ini
- CRUD Data Mahasiswa (dengan pencarian)
- CRUD Mata Kuliah
- Sesi Presensi: buat/buka/tutup/hapus sesi, tampilkan QR, catat kehadiran (Hadir/Izin/Sakit/Alpa)
- Laporan rekap kehadiran per mata kuliah + ekspor CSV

## Database (Laragon / MySQL)

- Host `localhost:3306`, user `root`, password kosong (atur di `util/DatabaseConnection.java`)
- Database `presengo` dan tabel-tabelnya dibuat otomatis saat aplikasi dijalankan
- Skema + data contoh tersedia di `database/presengo.sql` (bisa diimpor lewat HeidiSQL)

Jalankan: `mvn clean javafx:run` atau klik Run di NetBeans.

### Presensi melalui QR

1. Pastikan Laragon/MySQL dan aplikasi PresenGo berjalan.
2. Pilih mata kuliah, buat sesi, lalu klik **Buka Sesi & Tampilkan QR**.
3. Mahasiswa membuka QR dari perangkat yang terhubung ke jaringan lokal yang sama.
4. Mahasiswa memasukkan NIM pada halaman yang terbuka; status presensi otomatis menjadi **Hadir**.
5. Klik **Tutup Sesi Presensi** pada jendela QR atau tombol **Tutup Sesi** di aplikasi untuk menonaktifkan QR.

## Project Status

**Currently in Development**

PresenGo is an evolving project. Its architecture and features will continue to grow throughout development, with the long-term goal of building a functional and maintainable attendance management application.

---

*Built with Java, developed step by step.*
