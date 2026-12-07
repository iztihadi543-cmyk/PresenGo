-- Skema database PresenGo (opsional: aplikasi juga membuatnya otomatis saat dijalankan)
CREATE DATABASE IF NOT EXISTS presengo;
USE presengo;

CREATE TABLE IF NOT EXISTS mahasiswa (
    id INT AUTO_INCREMENT PRIMARY KEY,
    nim VARCHAR(30) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    program_studi VARCHAR(100) NOT NULL,
    angkatan INT NOT NULL
);

CREATE TABLE IF NOT EXISTS mata_kuliah (
    id INT AUTO_INCREMENT PRIMARY KEY,
    kode VARCHAR(20) NOT NULL UNIQUE,
    nama VARCHAR(100) NOT NULL,
    sks INT NOT NULL,
    dosen VARCHAR(100) NOT NULL
);

CREATE TABLE IF NOT EXISTS sesi_presensi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    mata_kuliah_id INT NOT NULL,
    pertemuan INT NOT NULL,
    tanggal DATE NOT NULL,
    topik VARCHAR(200),
    status VARCHAR(10) NOT NULL DEFAULT 'DIBUKA',
    token VARCHAR(64) NULL,
    FOREIGN KEY (mata_kuliah_id) REFERENCES mata_kuliah(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS presensi (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sesi_id INT NOT NULL,
    mahasiswa_id INT NOT NULL,
    status VARCHAR(15) NOT NULL,
    waktu TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    UNIQUE KEY uk_sesi_mhs (sesi_id, mahasiswa_id),
    FOREIGN KEY (sesi_id) REFERENCES sesi_presensi(id) ON DELETE CASCADE,
    FOREIGN KEY (mahasiswa_id) REFERENCES mahasiswa(id) ON DELETE CASCADE
);

-- Data contoh
INSERT IGNORE INTO mahasiswa (nim, nama, program_studi, angkatan) VALUES
('2301001', 'Andi Pratama', 'Teknik Informatika', 2023),
('2301002', 'Budi Santoso', 'Teknik Informatika', 2023),
('2301003', 'Citra Lestari', 'Sistem Informasi', 2023);

INSERT IGNORE INTO mata_kuliah (kode, nama, sks, dosen) VALUES
('IF201', 'Pemrograman Berorientasi Objek', 3, 'Dr. Rahmat'),
('IF202', 'Basis Data', 3, 'Siti Aminah, M.Kom');
