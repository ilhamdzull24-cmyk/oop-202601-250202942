package id.ac.upb.asetpinjam.exception;

/** Jadwal peminjaman bentrok. Pesan menyebut kode aset yang bentrok. */
public class PeminjamanBentrokException extends AsetPinjamException {

    public PeminjamanBentrokException(String kodeAset) {
        super("Jadwal bentrok: aset " + kodeAset + " sudah dipinjam pada rentang waktu tersebut");
    }
}