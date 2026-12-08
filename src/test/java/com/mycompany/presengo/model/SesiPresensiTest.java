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
}
