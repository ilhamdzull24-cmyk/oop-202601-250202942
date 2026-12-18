package id.ac.upb.asetpinjam.api.mahasiswa;

import static org.hamcrest.Matchers.endsWith;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

/** Tes buatan sendiri minggu 12: pemetaan permintaan ke atribut, normalisasi kode, dan bentuk respons. */
@Tag("week12")
@SpringBootTest
@AutoConfigureMockMvc
class KeputusanAsetApiTest {

    @Autowired
    private MockMvc mvc;

    private ResultActions kirim(String json) throws Exception {
        return mvc.perform(post("/api/aset").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    @Test
    void ruangTanpaKapasitasMengembalikan400() throws Exception {
        kirim("""
                {"jenis":"RUANG","kode":"K12-1","nama":"Aula"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void kapasitasNolMengembalikan400() throws Exception {
        kirim("""
                {"jenis":"RUANG","kode":"K12-2","nama":"Aula","kapasitas":0}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void jenisTidakDikenalMengembalikan400() throws Exception {
        kirim("""
                {"jenis":"PESAWAT","kode":"K12-3","nama":"Jet"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void jenisKosongMengembalikan400() throws Exception {
        kirim("""
                {"kode":"K12-4","nama":"Tanpa jenis","kapasitas":10}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void laptopTanpaNomorInventarisMengembalikan400() throws Exception {
        kirim("""
                {"jenis":"LAPTOP","kode":"K12-5","nama":"Laptop","spesifikasi":"i5/16GB"}
                """).andExpect(status().isBadRequest());
    }

    @Test
    void tingkatRisikoHurufKecilDiterima() throws Exception {
        kirim("""
                {"jenis":"ALAT_LAB","kode":"K12-6","nama":"Osiloskop","laboratorium":"Lab Fisika","tingkatRisiko":"tinggi"}
                """).andExpect(status().isCreated());
    }

    @Test
    void kodeDinormalisasiDanBisaDicariDenganHurufKecil() throws Exception {
        kirim("""
                {"jenis":"RUANG","kode":" k12-7 ","nama":"Aula","kapasitas":30}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kode").value("K12-7"));
        mvc.perform(get("/api/aset/k12-7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.kode").value("K12-7"));
    }

    @Test
    void hapusDenganKodeHurufKecilBerhasil() throws Exception {
        kirim("""
                {"jenis":"RUANG","kode":"K12-8","nama":"Aula","kapasitas":30}
                """).andExpect(status().isCreated());
        mvc.perform(delete("/api/aset/k12-8")).andExpect(status().isNoContent());
    }

    @Test
    void responsTidakMemuatAtributKhususJenis() throws Exception {
        kirim("""
                {"jenis":"RUANG","kode":"K12-9","nama":"Aula","kapasitas":30}
                """)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.kapasitas").doesNotExist());
    }

    @Test
    void pembuatanMemberiHeaderLocationKeAsetBaru() throws Exception {
        kirim("""
                {"jenis":"RUANG","kode":"K12-10","nama":"Aula","kapasitas":30}
                """)
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", endsWith("/api/aset/K12-10")));
    }

    @Test
    void kesalahanMemakaiBentukKesalahanApi() throws Exception {
        mvc.perform(get("/api/aset/TIDAK-ADA-12"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.pesan").exists());
    }
}