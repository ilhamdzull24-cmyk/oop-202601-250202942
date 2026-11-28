package id.ac.upb.asetpinjam.exception;

/** Kuota peminjaman peminjam sudah habis. Pesan menyebut peminjam dan kuotanya. */
public class KuotaHabisException extends AsetPinjamException {

    public KuotaHabisException(String idPeminjam, int kuota) {
        super("Kuota laptop habis: peminjam " + idPeminjam
                + " sudah memegang " + kuota + " laptop aktif (kuota maksimal " + kuota + ")");
    }
}