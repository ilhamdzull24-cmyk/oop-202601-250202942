package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.dao.AsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcAsetDAO;
import id.ac.upb.asetpinjam.dao.JdbcPeminjamanDAO;
import id.ac.upb.asetpinjam.dao.Koneksi;
import id.ac.upb.asetpinjam.dao.PeminjamanDAO;
import id.ac.upb.asetpinjam.exception.DataAksesException;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.Kondisi;
import id.ac.upb.asetpinjam.model.Peminjam;
import id.ac.upb.asetpinjam.model.Peminjaman;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.StatusAset;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

/** Tes buatan sendiri minggu 11: keputusan pemetaan dan perilaku DAO. Butuh database (DB_URL). */
@Tag("week11")
@EnabledIfEnvironmentVariable(named = "DB_URL", matches = ".+")
class KeputusanDaoTest {

    private static final Peminjam PEMINJAM_SEED = new Peminjam("P-01", "Peminjam Contoh");

    private AsetDAO asetDao;
    private PeminjamanDAO peminjamanDao;

    @BeforeEach
    void bersihkan() throws SQLException {
        try (Connection c = Koneksi.baru(); Statement s = c.createStatement()) {
            s.executeUpdate("DELETE FROM peminjaman");
            s.executeUpdate("DELETE FROM aset");
        }
        asetDao = new JdbcAsetDAO(Koneksi::baru);
        peminjamanDao = new JdbcPeminjamanDAO(Koneksi::baru, asetDao);
    }

    @Test
    void cariByKodeMengabaikanSpasiDanHurufKecil() {
        asetDao.simpan(new Ruang("R-1", "Aula", 80));
        assertThat(asetDao.cariByKode("  r-1 ")).isPresent();
    }

    @Test
    void hapusMengabaikanSpasiDanHurufKecil() {
        asetDao.simpan(new Ruang("R-1", "Aula", 80));
        assertThat(asetDao.hapus(" r-1 ")).isTrue();
    }

    @Test
    void perbaruiAsetYangTidakAdaMelemparDataAksesException() {
        assertThatThrownBy(() -> asetDao.perbarui(new Ruang("R-9", "Tidak ada", 1)))
                .isInstanceOf(DataAksesException.class);
    }

    @Test
    void hapusAsetYangDipakaiPeminjamanDitolakDanAsetTetapAda() {
        Ruang r = new Ruang("R-1", "Aula", 80);
        asetDao.simpan(r);
        peminjamanDao.simpan(TestSupport.pinjam("PJ-1", PEMINJAM_SEED, r, 9, 11));
        assertThatThrownBy(() -> asetDao.hapus("R-1")).isInstanceOf(DataAksesException.class);
        assertThat(asetDao.cariByKode("R-1")).isPresent();
    }

    @Test
    void simpanPeminjamanDenganPeminjamTidakAdaDitolak() {
        Ruang r = new Ruang("R-1", "Aula", 80);
        asetDao.simpan(r);
        Peminjaman p = TestSupport.pinjam("PJ-2", TestSupport.peminjam("TIDAK-ADA"), r, 9, 11);
        assertThatThrownBy(() -> peminjamanDao.simpan(p)).isInstanceOf(DataAksesException.class);
    }

    @Test
    void simpanPeminjamanDenganAsetBelumDisimpanDitolak() {
        Peminjaman p = TestSupport.pinjam("PJ-3", PEMINJAM_SEED, new Ruang("R-X", "Belum disimpan", 1), 9, 11);
        assertThatThrownBy(() -> peminjamanDao.simpan(p)).isInstanceOf(DataAksesException.class);
    }

    @Test
    void statusDanKondisiTersimpanSaatAsetDisimpan() {
        Ruang r = new Ruang("R-1", "Aula", 80);
        r.setStatus(StatusAset.DIPINJAM);
        r.setKondisi(Kondisi.RUSAK_RINGAN);
        asetDao.simpan(r);
        Aset hasil = asetDao.cariByKode("R-1").orElseThrow();
        assertThat(hasil.getStatus()).isEqualTo(StatusAset.DIPINJAM);
        assertThat(hasil.getKondisi()).isEqualTo(Kondisi.RUSAK_RINGAN);
    }

    @Test
    void alatLabTersimpanDenganLaboratoriumDanTingkatRisiko() {
        asetDao.simpan(new AlatLab("T-1", "Osiloskop", "Lab Fisika", TingkatRisiko.TINGGI));
        AlatLab hasil = (AlatLab) asetDao.cariByKode("T-1").orElseThrow();
        assertThat(hasil.getLaboratorium()).isEqualTo("Lab Fisika");
        assertThat(hasil.getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
    }

    @Test
    void semuaDiurutkanMenurutKode() {
        asetDao.simpan(new Ruang("R-B", "B", 1));
        asetDao.simpan(new Ruang("R-A", "A", 1));
        assertThat(asetDao.semua()).extracting(Aset::getKode).containsExactly("R-A", "R-B");
    }

    @Test
    void cariPeminjamanYangTidakAdaMengembalikanKosong() {
        assertThat(peminjamanDao.cariById("TIDAK-ADA")).isEmpty();
    }

    @Test
    void rentangWaktuPeminjamanTersimpanPersis() {
        Ruang r = new Ruang("R-1", "Aula", 80);
        asetDao.simpan(r);
        Peminjaman asal = TestSupport.pinjam("PJ-1", PEMINJAM_SEED, r, 9, 11);
        peminjamanDao.simpan(asal);
        Peminjaman hasil = peminjamanDao.cariById("PJ-1").orElseThrow();
        assertThat(hasil.getMulai()).isEqualTo(asal.getMulai());
        assertThat(hasil.getSelesai()).isEqualTo(asal.getSelesai());
    }
}