package id.ac.upb.asetpinjam.factory;

import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Laptop;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;

/** Minggu 10: pola Factory. Satu pintu untuk membuat aset dari jenisnya. */
public final class AsetFactory {

    private AsetFactory() {
    }

    /**
     * Buat aset sesuai jenis. Urutan atribut:
     * RUANG    : [kapasitas]
     * LAPTOP   : [spesifikasi, nomorInventaris]
     * ALAT_LAB : [laboratorium, tingkatRisiko (nama enum TingkatRisiko)]
     * Jumlah atribut salah, angka tidak valid, atau jenis null: IllegalArgumentException.
     */
    public static Aset buat(JenisAset jenis, String kode, String nama, String... atribut) {
        if (jenis == null) {
            throw new IllegalArgumentException("jenis aset tidak boleh null");
        }
        String[] a = atribut == null ? new String[0] : atribut;
        return switch (jenis) {
            case RUANG -> {
                periksaJumlah(jenis, a, 1);
                yield new Ruang(kode, nama, keBilanganBulat(a[0], "kapasitas"));
            }
            case LAPTOP -> {
                periksaJumlah(jenis, a, 2);
                yield new Laptop(kode, nama, a[0], a[1]);
            }
            case ALAT_LAB -> {
                periksaJumlah(jenis, a, 2);
                yield new AlatLab(kode, nama, a[0], keTingkatRisiko(a[1]));
            }
        };
    }

    private static void periksaJumlah(JenisAset jenis, String[] atribut, int diharapkan) {
        if (atribut.length != diharapkan) {
            throw new IllegalArgumentException("jenis " + jenis + " membutuhkan " + diharapkan
                    + " atribut, tetapi diberikan " + atribut.length);
        }
    }

    private static int keBilanganBulat(String nilai, String namaAtribut) {
        if (nilai == null) {
            throw new IllegalArgumentException(namaAtribut + " tidak boleh kosong");
        }
        try {
            return Integer.parseInt(nilai.trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(namaAtribut + " harus berupa bilangan bulat: " + nilai, e);
        }
    }

    private static TingkatRisiko keTingkatRisiko(String nilai) {
        if (nilai == null) {
            throw new IllegalArgumentException("tingkat risiko tidak boleh kosong");
        }
        try {
            return TingkatRisiko.valueOf(nilai.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("tingkat risiko tidak dikenal: " + nilai, e);
        }
    }
}
