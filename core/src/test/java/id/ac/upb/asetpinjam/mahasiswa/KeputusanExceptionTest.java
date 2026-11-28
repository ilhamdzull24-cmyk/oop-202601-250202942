package id.ac.upb.asetpinjam.mahasiswa;

import static id.ac.upb.asetpinjam.TestSupport.pinjam;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIAJUKAN;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIBATALKAN;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIKEMBALIKAN;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DIPINJAM;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DISETUJUI;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.DITOLAK;
import static id.ac.upb.asetpinjam.model.StatusPeminjaman.TERLAMBAT;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.config.Varian;
import id.ac.upb.asetpinjam.exception.KuotaHabisException;
import id.ac.upb.asetpinjam.exception.PeminjamanBentrokException;
import id.ac.upb.asetpinjam.exception.StatusTidakSahException;
import id.ac.upb.asetpinjam.jadwal.JadwalPeminjaman;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.StatusPeminjaman;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes buatan sendiri minggu 9: keputusan kuota, jadwal, dan perpindahan status. */
@Tag("week9")
class KeputusanExceptionTest {

    private int kuota;
    private JadwalPeminjaman jadwal;
    private Peminjam budi;

    @BeforeEach
    void siapkan() {
        kuota = Varian.aktif().kuotaLaptop;
        jadwal = new JadwalPeminjaman(kuota);
        budi = TestSupport.peminjam("P-BUDI");
    }

    /** Isi kuota budi dengan laptop berstatus tertentu (ditambah langsung tanpa pemeriksaan). */
    private void isiLaptop(StatusPeminjaman status) {
        for (int i = 1; i <= kuota; i++) {
            Peminjaman p = pinjam("k" + i, budi, TestSupport.laptop("L-" + i), 8, 9);
            p.setStatusDariPenyimpanan(status);
            jadwal.tambah(p);
        }
    }

    private Peminjaman laptopLagi() {
        return pinjam("lagi", budi, TestSupport.laptop("L-LAGI"), 8, 9);
    }

    @Test
    void diajukanTidakDihitungDalamKuota() {
        isiLaptop(DIAJUKAN);
        assertThatCode(() -> jadwal.ajukan(laptopLagi())).doesNotThrowAnyException();
    }

    @Test
    void dipinjamDihitungDalamKuota() {
        isiLaptop(DIPINJAM);
        assertThatThrownBy(() -> jadwal.ajukan(laptopLagi())).isInstanceOf(KuotaHabisException.class);
    }

    @Test
    void ditolakTidakDihitungDalamKuota() {
        isiLaptop(DITOLAK);
        assertThatCode(() -> jadwal.ajukan(laptopLagi())).doesNotThrowAnyException();
    }

    @Test
    void dibatalkanTidakDihitungDalamKuota() {
        isiLaptop(DIBATALKAN);
        assertThatCode(() -> jadwal.ajukan(laptopLagi())).doesNotThrowAnyException();
    }

    @Test
    void asetPernahDibatalkanBolehDiajukanLagiDiWaktuSama() {
        Peminjaman batal = pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-1"), 9, 11);
        batal.setStatusDariPenyimpanan(DIBATALKAN);
        jadwal.tambah(batal);
        Peminjaman baru = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-1"), 9, 11);
        assertThatCode(() -> jadwal.ajukan(baru)).doesNotThrowAnyException();
    }

    @Test
    void jadwalTidakBerubahSaatKuotaHabis() {
        isiLaptop(DISETUJUI);
        assertThatThrownBy(() -> jadwal.ajukan(laptopLagi())).isInstanceOf(KuotaHabisException.class);
        assertThat(jadwal.semuaUrutMulai()).hasSize(kuota);
    }

    @Test
    void pesanBentrokMemuatKodeAsetYangBentrok() {
        jadwal.ajukan(pinjam("1", TestSupport.peminjam("P1"), TestSupport.ruang("R-7"), 9, 11));
        Peminjaman bentrok = pinjam("2", TestSupport.peminjam("P2"), TestSupport.ruang("R-7"), 10, 12);
        assertThatThrownBy(() -> jadwal.ajukan(bentrok))
                .isInstanceOf(PeminjamanBentrokException.class)
                .hasMessageContaining("R-7");
    }

    @Test
    void diajukanLangsungDibatalkanTidakSah() {
        Peminjaman p = pinjam("x", budi, TestSupport.ruang("R-1"), 8, 9);
        assertThatThrownBy(() -> p.ubahStatus(DIBATALKAN)).isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(DIAJUKAN);
    }

    @Test
    void statusAkhirTidakBisaBerpindahLagi() {
        Peminjaman p = pinjam("x", budi, TestSupport.ruang("R-1"), 8, 9);
        p.ubahStatus(DISETUJUI);
        p.ubahStatus(DIPINJAM);
        p.ubahStatus(DIKEMBALIKAN);
        assertThatThrownBy(() -> p.ubahStatus(TERLAMBAT)).isInstanceOf(StatusTidakSahException.class);
        assertThat(p.getStatus()).isEqualTo(DIKEMBALIKAN);
    }

    @Test
    void statusBaruNullDitolak() {
        Peminjaman p = pinjam("x", budi, TestSupport.ruang("R-1"), 8, 9);
        assertThatThrownBy(() -> p.ubahStatus(null)).isInstanceOf(IllegalArgumentException.class);
        assertThat(p.getStatus()).isEqualTo(DIAJUKAN);
    }
}