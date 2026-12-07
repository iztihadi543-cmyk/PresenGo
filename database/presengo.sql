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

-- Data mahasiswa
INSERT IGNORE INTO mahasiswa (nim, nama, program_studi, angkatan) VALUES
('2517052001', 'AKBAR ROHMAN FADILAH', 'Sistem Informasi', 2025),
('2517052002', 'DIVA JULIA AZZAHRA', 'Sistem Informasi', 2025),
('2517052003', 'ERNI MAYASARI', 'Sistem Informasi', 2025),
('2517052004', 'NAILA ZAHRAH RAMADHANI', 'Sistem Informasi', 2025),
('2517052005', 'VARIZA AGUSTIN RACHMEDITA', 'Sistem Informasi', 2025),
('2517052006', 'IZTIHADI', 'Sistem Informasi', 2025),
('2517052007', 'MAULANA ZIDAN FERNADI', 'Sistem Informasi', 2025),
('2517052008', 'YASMIN', 'Sistem Informasi', 2025),
('2517052009', 'AHMAD SIDIQ FEBRIANSYAH', 'Sistem Informasi', 2025),
('2517052010', 'NADIA DELTA AMANDA', 'Sistem Informasi', 2025),
('2517052011', 'CHELSEA ALIFAH ISLAMY MUNAWAR', 'Sistem Informasi', 2025),
('2517052012', 'ZAHRA CHINTYA BELA', 'Sistem Informasi', 2025),
('2517052013', 'A. GUSTI SHAFWAN ZAKI', 'Sistem Informasi', 2025),
('2517052014', 'PUTRIA ALYA MAHARANI', 'Sistem Informasi', 2025),
('2517052015', 'RICKY DARMAWAN', 'Sistem Informasi', 2025),
('2517052016', 'MUHAMMAD NAUFAL ROFIQURROHIM', 'Sistem Informasi', 2025),
('2517052017', 'RAGIL ADITYA SAPUTRA', 'Sistem Informasi', 2025),
('2517052018', 'HOFIFAH INDAR PARAWANSA', 'Sistem Informasi', 2025),
('2517052019', 'ELFRADA P NAPITUPULU', 'Sistem Informasi', 2025),
('2517052021', 'BUNGA WULAN SARI', 'Sistem Informasi', 2025),
('2517052022', 'DINATA HENDRA RAMADANI', 'Sistem Informasi', 2025),
('2517052023', 'HANIF SULTON AULIA MARLEN', 'Sistem Informasi', 2025),
('2517052024', 'RUDHI', 'Sistem Informasi', 2025),
('2517052025', 'DEVINA ADELIA PUTRI', 'Sistem Informasi', 2025),
('2517052026', 'MAIMUNA YULIANTI', 'Sistem Informasi', 2025),
('2517052027', 'NUR ELIA SOFIA', 'Sistem Informasi', 2025),
('2517052028', 'TEGAR PRASETYA RAMADHAN MURTI', 'Sistem Informasi', 2025),
('2517052029', 'AUDI PUTRI CRESSYA', 'Sistem Informasi', 2025),
('2517052030', 'RAHUL HUKAMA ZULDA', 'Sistem Informasi', 2025),
('2517052031', 'BUNGA PERMATA SARI', 'Sistem Informasi', 2025),
('2517052032', 'SAFIRA RIZKI PUTRI', 'Sistem Informasi', 2025),
('2517052033', 'SUHATIO HARIANJA', 'Sistem Informasi', 2025),
('2517052034', 'RAMADIAN PASESA', 'Sistem Informasi', 2025),
('2517052036', 'RISTA APRILIA', 'Sistem Informasi', 2025),
('2517052037', 'MUHAMMAD IBNU PRATAMA PUTRA', 'Sistem Informasi', 2025),
('2517052041', 'ARIFAH KAMILAH AULIA', 'Sistem Informasi', 2025);

INSERT IGNORE INTO mata_kuliah (kode, nama, sks, dosen) VALUES
('IF201', 'Pemrograman Berorientasi Objek', 3, 'Dr. Rahmat'),
('IF202', 'Basis Data', 3, 'Siti Aminah, M.Kom');
