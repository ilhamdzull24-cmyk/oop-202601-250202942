package id.ac.upb.asetpinjam.mahasiswa;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import id.ac.upb.asetpinjam.TestSupport;
import id.ac.upb.asetpinjam.denda.DendaFlat;
import id.ac.upb.asetpinjam.denda.DendaProgresif;
import id.ac.upb.asetpinjam.denda.LayananDenda;
import id.ac.upb.asetpinjam.factory.AsetFactory;
import id.ac.upb.asetpinjam.model.AlatLab;
import id.ac.upb.asetpinjam.model.Aset;
import id.ac.upb.asetpinjam.model.JenisAset;
import id.ac.upb.asetpinjam.model.Ruang;
import id.ac.upb.asetpinjam.model.TingkatRisiko;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;

/** Tes buatan sendiri minggu 10: pola Factory dan Strategy. */
@Tag("week10")
class PolaDesainTest {

    @Test
    void factoryMenormalisasiKodeLewatKonstruktorAset() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, " r-1 ", "Aula", "5");
        assertThat(a.getKode()).isEqualTo("R-1");
    }

    @Test
    void factoryMenerimaKapasitasDenganSpasiDiSekitarAngka() {
        Aset a = AsetFactory.buat(JenisAset.RUANG, "R-2", "Aula", " 80 ");
        assertThat(((Ruang) a).getKapasitas()).isEqualTo(80);
    }

    @Test
    void factoryMenerimaTingkatRisikoTanpaPeduliHurufBesarKecil() {
        Aset a = AsetFactory.buat(JenisAset.ALAT_LAB, "T-1", "Osiloskop", "Lab Fisika", "tinggi");
        assertThat(((AlatLab) a).getTingkatRisiko()).isEqualTo(TingkatRisiko.TINGGI);
    }

    @Test
    void factoryMenolakKapasitasNolDanNegatif() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-3", "Aula", "0"))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-3", "Aula", "-5"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakAtributBerlebih() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.RUANG, "R-4", "Aula", "10", "lebih"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("RUANG");
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-4", "Laptop", "i5", "INV-4", "lebih"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void factoryMenolakAtributLaptopYangHanyaSpasi() {
        assertThatThrownBy(() -> AsetFactory.buat(JenisAset.LAPTOP, "L-5", "Laptop", "   ", "INV-5"))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void dendaProgresifSamaDenganFlatPadaBatasTingkatPertama() {
        Aset a = TestSupport.laptop("L-1");
        long flat = new LayananDenda(new DendaFlat()).hitung(a, 7);
        long progresif = new LayananDenda(new DendaProgresif()).hitung(a, 7);
        assertThat(progresif).isEqualTo(flat);
    }

    @Test
    void dendaProgresifMulaiLebihMahalSetelahHariKeTujuh() {
        Aset a = TestSupport.laptop("L-1");
        long flat = new LayananDenda(new DendaFlat()).hitung(a, 8);
        long progresif = new LayananDenda(new DendaProgresif()).hitung(a, 8);
        assertThat(progresif).isGreaterThan(flat);
    }

    @Test
    void layananDendaHariNolMenghasilkanNol() {
        Aset a = TestSupport.ruang("R-1");
        assertThat(new LayananDenda(new DendaFlat()).hitung(a, 0)).isZero();
        assertThat(new LayananDenda(new DendaProgresif()).hitung(a, 0)).isZero();
    }

    @Test
    void layananDendaMenolakHariNegatif() {
        Aset a = TestSupport.ruang("R-1");
        assertThatThrownBy(() -> new LayananDenda(new DendaFlat()).hitung(a, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> new LayananDenda(new DendaProgresif()).hitung(a, -1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void layananDendaMeneruskanAsetDanHariKeStrategi() {
        Aset a = TestSupport.ruang("R-9");
        List<Object> dipanggil = new ArrayList<>();
        LayananDenda layanan = new LayananDenda((aset, hari) -> {
            dipanggil.add(aset);
            dipanggil.add(hari);
            return 7L;
        });
        assertThat(layanan.hitung(a, 4)).isEqualTo(7L);
        assertThat(dipanggil).containsExactly(a, 4);
    }
}