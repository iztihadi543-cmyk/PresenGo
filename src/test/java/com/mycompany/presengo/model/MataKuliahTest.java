package com.mycompany.presengo.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test untuk memverifikasi validasi dan perilaku model {@link MataKuliah}.
 */
public class MataKuliahTest {

    @Test
    void testValidasiMataKuliahNormal() {
        // Arrange
        MataKuliah mk = new MataKuliah(1, "IF201", "Pemrograman Berorientasi Objek", 3, "Dr. Rahmat");

        // Act & Assert
        assertDoesNotThrow(mk::validasi);
        assertEquals("IF201 - Pemrograman Berorientasi Objek", mk.toString());
    }

    @Test
    void testValidasiSksBatasValid() {
        // Arrange (batas bawah = 1 dan batas atas = 6)
        MataKuliah mkMin = new MataKuliah(1, "IF101", "Praktikum", MataKuliah.SKS_MIN, "Dosen A");
        MataKuliah mkMax = new MataKuliah(2, "IF499", "Skripsi", MataKuliah.SKS_MAX, "Dosen B");

        // Act & Assert
        assertDoesNotThrow(mkMin::validasi);
        assertDoesNotThrow(mkMax::validasi);
    }

    @Test
    void testValidasiSksDiLuarBatasMelemparException() {
        // Arrange (SKS 0 dan SKS 7 di luar rentang 1 - 6)
        MataKuliah mkNol = new MataKuliah(1, "IF101", "Basis Data", 0, "Siti Aminah");
        MataKuliah mkLebih = new MataKuliah(2, "IF102", "Basis Data", 7, "Siti Aminah");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, mkNol::validasi);
        assertThrows(IllegalArgumentException.class, mkLebih::validasi);
    }

    @Test
    void testValidasiNamaDosenMengandungAngkaMelemparException() {
        // Arrange
        MataKuliah mk = new MataKuliah(1, "IF202", "Basis Data", 3, "Dosen 1");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, mk::validasi);
    }

    @Test
    void testValidasiDataKosongMelemparException() {
        // Arrange
        MataKuliah mk = new MataKuliah(1, "", "Basis Data", 3, "Siti Aminah");

        // Act & Assert
        assertThrows(IllegalArgumentException.class, mk::validasi);
    }
}
