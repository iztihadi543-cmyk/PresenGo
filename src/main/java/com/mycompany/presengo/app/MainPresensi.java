package com.mycompany.presengo.app;

import java.util.Scanner;
import com.mycompany.presengo.model.Mahasiswa;

public class MainPresensi {

    public static void main(String[] args) {

        Scanner input = new Scanner(System.in);

        System.out.println("================================");
        System.out.println("       SISTEM PRESENGO");
        System.out.println("================================");

        // Input identitas mahasiswa
        System.out.print("Masukkan nama: ");
        String nama = input.nextLine();

        System.out.print("Masukkan NIM: ");
        String nim = input.nextLine();

        System.out.print("Masukkan Program Studi: ");
        String programStudi = input.nextLine();

        int angkatan = 0;

        // Validasi input angkatan
        while (true) {
            try {
                System.out.print("Masukkan Angkatan: ");
                angkatan = Integer.parseInt(input.nextLine());

                if (angkatan <= 0) {
                    System.out.println("Angkatan harus berupa angka positif.");
                    continue;
                }

                break;

            } catch (NumberFormatException e) {
                System.out.println("Input tidak valid. Masukkan angka.");
            }
        }

        // Membuat objek mahasiswa
        Mahasiswa mahasiswa = new Mahasiswa(
                nama, nim, programStudi, angkatan
        );

        int pilihan = 0;

        // Menu utama
        while (pilihan != 3) {

            System.out.println("\n================================");
            System.out.println("          MENU PRESENGO");
            System.out.println("================================");
            System.out.println("1. Presensi");
            System.out.println("2. Lihat Identitas");
            System.out.println("3. Keluar");
            System.out.print("Pilih menu: ");

            try {
                pilihan = Integer.parseInt(input.nextLine());

                switch (pilihan) {

                    case 1:
                        System.out.println("\n=== INPUT PRESENSI ===");
                        System.out.println("1. Hadir");
                        System.out.println("0. Tidak Hadir");
                        System.out.print("Masukkan status: ");

                        try {
                            int status = Integer.parseInt(input.nextLine());

                            if (status == 1) {
                                System.out.println("Status: HADIR");
                            } else if (status == 0) {
                                System.out.println("Status: TIDAK HADIR");
                            } else {
                                System.out.println("Status tidak valid.");
                            }

                        } catch (NumberFormatException e) {
                            System.out.println("Input harus berupa angka.");
                        }

                        break;

                    case 2:
                        System.out.println("\n=== IDENTITAS MAHASISWA ===");
                        mahasiswa.tampilkanIdentitas();
                        break;

                    case 3:
                        System.out.println("\nTerima kasih telah menggunakan PresenGo.");
                        break;

                    default:
                        System.out.println("Pilihan tidak tersedia.");
                }

            } catch (NumberFormatException e) {
                System.out.println("Pilihan harus berupa angka.");
            }
        }

        input.close();
    }
}