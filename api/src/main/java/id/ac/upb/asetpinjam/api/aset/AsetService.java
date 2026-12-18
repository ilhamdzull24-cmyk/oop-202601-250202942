package id.ac.upb.asetpinjam.api.aset;

import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.Aset;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Minggu 12: logika aplikasi di antara controller dan repository.
 * Gunakan AsetFactory dari modul core untuk membuat objek aset (jangan membuat sendiri per jenis di sini).
 */
@Service
public class AsetService {

    private final AsetRepository repository;

    public AsetService(AsetRepository repository) {
        this.repository = repository;
    }

    /**
     * Buat aset dari permintaan lalu simpan. Atribut yang null diteruskan apa adanya ke AsetFactory,
     * yang menolaknya dengan IllegalArgumentException (dipetakan ke HTTP 400).
     * Minggu 13: kode yang sudah ada melempar AsetSudahAdaException.
     */
    public AsetResponse buat(AsetRequest permintaan) {
        if (permintaan == null) {
            throw new IllegalArgumentException("badan permintaan tidak boleh kosong");
        }
        if (permintaan.jenis() == null) {
            throw new IllegalArgumentException("jenis aset tidak boleh kosong");
        }
        Aset aset = AsetFactory.buat(
                permintaan.jenis(), permintaan.kode(), permintaan.nama(), atributDari(permintaan));
        repository.simpan(aset);
        return AsetResponse.dari(aset);
    }

    /** Urutan atribut mengikuti kontrak AsetFactory.buat. */
    private static String[] atributDari(AsetRequest p) {
        return switch (p.jenis()) {
            case RUANG -> new String[] {p.kapasitas() == null ? null : String.valueOf(p.kapasitas())};
            case LAPTOP -> new String[] {p.spesifikasi(), p.nomorInventaris()};
            case ALAT_LAB -> new String[] {p.laboratorium(), p.tingkatRisiko()};
        };
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public AsetResponse cari(String kode) {
        return repository.cariByKode(normalisasi(kode))
                .map(AsetResponse::dari)
                .orElseThrow(() -> new AsetTidakDitemukanException(kode));
    }

    public List<AsetResponse> semua() {
        return repository.semua().stream().map(AsetResponse::dari).toList();
    }

    /** Tidak ketemu melempar AsetTidakDitemukanException. */
    public void hapus(String kode) {
        if (!repository.hapus(normalisasi(kode))) {
            throw new AsetTidakDitemukanException(kode);
        }
    }

    /** Kode di penyimpanan sudah dinormalisasi oleh Aset (trim dan huruf besar), jadi kunci pencarian disamakan. */
    private static String normalisasi(String kode) {
        if (kode == null) {
            throw new IllegalArgumentException("kode tidak boleh kosong");
        }
        return kode.trim().toUpperCase();
    }
}