package com.mycompany.presengo.model;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test untuk memverifikasi status dan format tampilan {@link SesiPresensi}.
 */
public class SesiPresensiTest {

    @Test
    void testStatusSesiDibukaDanDitutup() {
        // Arrange
        MataKuliah mk = new MataKuliah(1, "IF201", "PBO", 3, "Dr. Rahmat");
        SesiPresensi sesi = new SesiPresensi(1, mk, 1, LocalDate.of(2026, 12, 8), "Clean Code", SesiPresensi.DITUTUP);

        // Act & Assert (status awal DITUTUP)
        assertFalse(sesi.isDibuka());

        // Act & Assert (setelah dibuka)
        sesi.setStatus(SesiPresensi.DIBUKA);
        assertTrue(sesi.isDibuka());
    }

    @Test
    void testFormatToString() {
        // Arrange
        MataKuliah mk = new MataKuliah(1, "IF201", "PBO", 3, "Dr. Rahmat");
        SesiPresensi sesi = new SesiPresensi(1, mk, 5, LocalDate.of(2026, 12, 8), "Testing", SesiPresensi.DIBUKA);

        // Act
        String hasil = sesi.toString();

        // Assert
        assertEquals("IF201 | Pertemuan 5 | 2026-12-08", hasil);
    }

    @Test
    void testValidasiPertemuanBatasValid() {
        // Arrange (batas bawah = 1 dan batas atas = 16)
        MataKuliah mk = new MataKuliah(1, "IF201", "PBO", 3, "Dr. Rahmat");
        SesiPresensi sesiMin = new SesiPresensi(1, mk, SesiPresensi.PERTEMUAN_MIN, LocalDate.of(2026, 12, 8), "Intro", SesiPresensi.DITUTUP);
        SesiPresensi sesiMax = new SesiPresensi(2, mk, SesiPresensi.PERTEMUAN_MAX, LocalDate.of(2026, 12, 8), "UAS", SesiPresensi.DITUTUP);

        // Act & Assert
        assertDoesNotThrow(sesiMin::validasi);
        assertDoesNotThrow(sesiMax::validasi);
    }

    @Test
    void testValidasiPertemuanDiLuarBatasMelemparException() {
        // Arrange (pertemuan 0 dan 17 di luar rentang 1 - 16)
        MataKuliah mk = new MataKuliah(1, "IF201", "PBO", 3, "Dr. Rahmat");
        SesiPresensi sesiNol = new SesiPresensi(1, mk, 0, LocalDate.of(2026, 12, 8), "Intro", SesiPresensi.DITUTUP);
        SesiPresensi sesiLebih = new SesiPresensi(2, mk, 17, LocalDate.of(2026, 12, 8), "Ekstra", SesiPresensi.DITUTUP);

        // Act & Assert
        assertThrows(IllegalArgumentException.class, sesiNol::validasi);
        assertThrows(IllegalArgumentException.class, sesiLebih::validasi);
    }
}
