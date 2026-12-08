package com.mycompany.presengo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test untuk memverifikasi validasi dan perilaku model {@link Mahasiswa}.
 */
public class MahasiswaTest {

    @Test
    void testValidasiMahasiswaNormal() {
        // Arrange
        Mahasiswa m = new Mahasiswa("Iztihadi", "2517052006", "Sistem Informasi", 2025);

        // Act & Assert
        assertDoesNotThrow(m::validasi);
        assertEquals("2517052006 - Iztihadi", m.toString());
    }

    @Test
    void testValidasiAngkatanBatasMinimal() {
        // Arrange (batas bawah valid: angkatan = 1)
        Mahasiswa m = new Mahasiswa("Yasmin", "2517052008", "Sistem Informasi", Mahasiswa.ANGKATAN_MIN);

        // Act & Assert
        assertDoesNotThrow(m::validasi);
    }

    @Test
    void testValidasiAngkatanNolMelemparException() {
        // Arrange (batas tidak valid: angkatan = 0)
        Mahasiswa m = new Mahasiswa("Yasmin", "2517052008", "Sistem Informasi", 0);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, m::validasi);
    }

    @Test
    void testValidasiNpmBukanAngkaMelemparException() {
        // Arrange
        Mahasiswa m = new Mahasiswa("Rudhi", "25170ABC", "Sistem Informasi", 2025);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, m::validasi);
    }

    @Test
    void testValidasiNamaMengandungAngkaMelemparException() {
        // Arrange
        Mahasiswa m = new Mahasiswa("Rudhi123", "2517052024", "Sistem Informasi", 2025);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, m::validasi);
    }

    @Test
    void testValidasiDataKosongMelemparException() {
        // Arrange
        Mahasiswa m = new Mahasiswa("", "2517052024", "Sistem Informasi", 2025);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, m::validasi);
    }
}
