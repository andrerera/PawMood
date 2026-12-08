package com.unsia.pawmood.util;

/**
 * Kalkulator usia kucing ke usia manusia & tahap hidup berdasarkan
 * 2021 AAHA/AAFP Feline Life Stage Guidelines.
 * Dirancang pure-Java agar dapat diuji langsung dengan JUnit 4 (Sesi 4).
 */
public class CatAgeCalculator {

    /**
     * Mengonversi usia kucing (dalam tahun, boleh desimal mis. 0.5 untuk 6 bulan)
     * ke estimasi usia manusia menurut standar AAHA/AAFP:
     * - 0 s.d. 1 tahun: proporsional hingga 15 tahun manusia
     * - 1 s.d. 2 tahun: 15 + (usia - 1) * 9 (mencapai 24 pada tahun ke-2)
     * - >= 2 tahun: 24 + (usia - 2) * 4
     */
    public double toHumanYears(double catAgeYears) {
        if (catAgeYears < 0) {
            throw new IllegalArgumentException("Usia kucing tidak boleh negatif");
        }
        if (catAgeYears <= 1.0) {
            return catAgeYears * 15.0;
        } else if (catAgeYears <= 2.0) {
            return 15.0 + ((catAgeYears - 1.0) * 9.0);
        } else {
            return 24.0 + ((catAgeYears - 2.0) * 4.0);
        }
    }

    /**
     * Klasifikasi 4 tahap hidup kucing menurut AAHA/AAFP 2021.
     */
    public String getLifeStage(double catAgeYears) {
        if (catAgeYears < 1.0) {
            return "Kitten (Anak Kucing)";
        } else if (catAgeYears <= 6.0) {
            return "Young Adult (Dewasa Muda)";
        } else if (catAgeYears <= 10.0) {
            return "Mature Adult (Dewasa Matang)";
        } else {
            return "Senior (Lansia)";
        }
    }

    /**
     * Rekomendasi frekuensi pemeriksaan dokter hewan sesuai tahap hidup AAHA/AAFP.
     */
    public String getVetCheckupAdvice(double catAgeYears) {
        if (catAgeYears < 1.0) {
            return "Cek vaksinasi rutin tiap 3–4 minggu hingga usia 16 minggu, lalu booster 1 tahun.";
        } else if (catAgeYears <= 10.0) {
            return "Pemeriksaan kesehatan umum & gigi minimal 1 kali setahun ke dokter hewan.";
        } else {
            return "Kucing senior disarankan cek kesehatan & laboratorium tiap 6 bulan sekali.";
        }
    }
}
