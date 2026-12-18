# Asumsi dan Keputusan Desain

Isi bagian ini sendiri. Satu entri per keputusan. Dinilai dari kejelasan alasan dan konsistensi dengan kode dan tes Anda,
bukan dari jawaban "benar".

Format tiap entri:

```
## A-NN: judul singkat
- Pertanyaan: ...
- Keputusan: ...
- Alasan: ...
- Dampak ke kode: ... (kelas/metode)
- Tes yang membuktikan: ... (nama tes di folder mahasiswa/)
```

## Aturan ambigu dari docs/aturan-bisnis.md

Salin setiap pertanyaan ambigu (nomor 1 sampai 7) ke sini dan jawab. Contoh:

## A-01: batas waktu bentrok
- Pertanyaan: 09:00-11:00 dan 11:00-13:00 pada aset yang sama bentrok atau tidak?
- Keputusan: tidak bentrok
- Alasan: waktu selesai peminjaman pertama sama dengan waktu mulai peminjaman kedua, tidak tumpang tindih
- Dampak ke kode: `JadwalPeminjaman.bentrok` pakai rentang setengah terbuka [mulai, selesai), yaitu bentrok kalau `a.mulai < b.selesai` dan `b.mulai < a.selesai`.
- Tes yang membuktikan: `BatasBentrokTest.selesaiSamaDenganMulaiTidakBentrok`, `BatasBentrokTest.mulaiSamaDenganSelesaiYangLainTidakBentrok`


## A-02: normalisasi kode aset
- Pertanyaan: apakah kode aset di-trim dan diubah ke huruf besar?
- Keputusan: ya, kode di-trim dan diubah ke huruf besar saat konstruktor dipanggil. Nama tidak dinormalisasi.
- Alasan: kode berfungsi sebagai identitas aset, jadi " a-01 " dan "A-01" harus dianggap aset yang sama agar pencarian dan perbandingan konsisten.
- Dampak ke kode: konstruktor Aset (trim dan toUpperCase pada kode).
- Tes yang membuktikan: Minggu02AsetTest.menyimpanKodeDanNamaDenganNilaiAwal (kode "A-01" tetap "A-01").
  

## A-03: rumus denda progresif
- Pertanyaan: bagaimana rumus denda progresif yang makin berat saat makin lama?
- Keputusan: denda dihitung bertahap per hari. Hari 1-7 dikenai 1,0x tarif harian, hari 8-14 dikenai 1,5x, dan hari 15 ke atas dikenai 2,0x. Tarif harian diambil dari aset.hitungDenda(1), jadi multiplier jenis aset tetap berlaku.
- Alasan: tiap tingkat hanya mengenai hari yang masuk tingkat itu, sehingga denda tidak pernah lebih murah dari flat, tidak pernah turun, dan tidak melonjak tiba-tiba di batas hari. Pada hari ke-30 hasilnya lebih mahal dari flat.
- Dampak ke kode: DendaProgresif.java
- Tes yang membuktikan: Minggu05AbstraksiTest.dendaProgresifMemenuhiSyaratMinimal

## A-04: status yang menempati jadwal
- Pertanyaan: apakah peminjaman berstatus DITOLAK atau DIBATALKAN masih menempati jadwal?
- Keputusan: tidak. Hanya peminjaman selain DITOLAK dan DIBATALKAN yang menempati jadwal. DIAJUKAN tetap menempati jadwal.
- Alasan: pengajuan yang ditolak atau dibatalkan tidak akan terjadi, jadi aset itu bebas dipinjam pada waktu yang sama. DIAJUKAN tetap menempati supaya dua pengajuan tidak saling berebut slot yang sama.
- Dampak ke kode: JadwalPeminjaman.bentrok (method pembantu menempatiJadwal).
- Tes yang membuktikan: BatasBentrokTest.peminjamanDitolakTidakMenempatiJadwal, BatasBentrokTest.peminjamanDibatalkanTidakMenempatiJadwal, BatasBentrokTest.peminjamanDiajukanMasihMenempatiJadwal 

## A-05: status yang dihitung dalam kuota laptop
- Pertanyaan: apakah peminjaman berstatus DIAJUKAN ikut dihitung dalam kuota laptop?
- Keputusan: tidak. Kuota hanya dihitung dari laptop berstatus DISETUJUI atau DIPINJAM milik peminjam yang sama. Peminjaman berstatus DIAJUKAN, DITOLAK, dan DIBATALKAN tidak dihitung.
- Alasan: aturan bisnis menyebutkan bahwa kuota berlaku untuk laptop yang sedang aktif, yaitu yang berstatus DISETUJUI atau DIPINJAM. Pengajuan yang belum disetujui belum memegang laptop, sedangkan pengajuan yang ditolak atau dibatalkan tidak akan terjadi.
- Dampak ke kode: `JadwalPeminjaman.ajukan` menyaring status DISETUJUI atau DIPINJAM ketika menghitung jumlah laptop aktif.
- Tes yang membuktikan: `KeputusanExceptionTest.diajukanTidakDihitungDalamKuota`, `KeputusanExceptionTest.dipinjamDihitungDalamKuota`, `KeputusanExceptionTest.ditolakTidakDihitungDalamKuota`, `KeputusanExceptionTest.dibatalkanTidakDihitungDalamKuota`

## A-06: pembatalan langsung dari status DIAJUKAN
- Pertanyaan: apakah peminjaman yang masih berstatus DIAJUKAN boleh langsung dibatalkan?
- Keputusan: tidak boleh. Status DIAJUKAN hanya dapat berpindah ke DISETUJUI atau DITOLAK, sedangkan DIBATALKAN hanya dapat dicapai dari DISETUJUI.
- Alasan: keputusan ini mengikuti tabel perpindahan status pada aturan bisnis, sehingga alur status tetap konsisten dan mudah diuji.
- Dampak ke kode: `Peminjaman.ubahStatus` memakai tabel `PERPINDAHAN_SAH` dan melempar `StatusTidakSahException` untuk perpindahan di luar tabel.
- Tes yang membuktikan: `KeputusanExceptionTest.diajukanLangsungDibatalkanTidakSah`
  
## A-07: penanganan masukan pada AsetFactory
- Pertanyaan: bagaimana factory memperlakukan masukan atribut yang berspasi atau berbeda huruf besar dan kecil?
- Keputusan: kapasitas di-trim sebelum diubah menjadi bilangan bulat, sedangkan tingkat risiko di-trim dan tidak peka huruf besar-kecil ("tinggi" dianggap TINGGI). Jumlah atribut yang kurang atau berlebih, kapasitas bukan angka, dan tingkat risiko yang tidak dikenal ditolak dengan IllegalArgumentException.
- Alasan: masukan ini biasanya berasal dari teks (formulir atau JSON), jadi spasi dan huruf kecil yang tidak disengaja sebaiknya dimaafkan, sedangkan jumlah atribut yang salah menandakan kesalahan pemanggil sehingga harus ditolak dengan pesan yang jelas.
- Dampak ke kode: `AsetFactory.buat` beserta method pembantu `periksaJumlah`, `keBilanganBulat`, dan `keTingkatRisiko`.
- Tes yang membuktikan: `PolaDesainTest.factoryMenerimaKapasitasDenganSpasiDiSekitarAngka`, `PolaDesainTest.factoryMenerimaTingkatRisikoTanpaPeduliHurufBesarKecil`, `PolaDesainTest.factoryMenolakAtributBerlebih`

## A-08: pemetaan hierarki aset ke satu tabel
- Pertanyaan: gimana caranya Aset (Ruang, Laptop, AlatLab) disimpan ke tabel database?
- Keputusan: saya pakai skema bawaan, yaitu satu tabel `aset` dengan kolom `jenis` sebagai pembeda. Kolom khusus tiap jenis (kapasitas, spesifikasi, nomor_inventaris, laboratorium, tingkat_risiko) dikosongkan (NULL) untuk jenis lain. Skemanya tidak saya ubah.
- Alasan: jenis asetnya cuma tiga dan atribut khususnya sedikit, jadi satu tabel sudah cukup. Bacanya juga gampang karena tidak perlu JOIN. Kekurangannya, ada banyak kolom kosong, dan kalau ada jenis baru harus nambah kolom.
- Dampak ke kode: `JdbcAsetDAO.simpan` mengisi kolom sesuai jenis, dan `JdbcAsetDAO.dariBaris` membuat objek lewat `AsetFactory` sesuai kolom `jenis`.
- Tes yang membuktikan: `Minggu11DaoTest.simpanLaluCariRuang`, `Minggu11DaoTest.simpanLaluCariLaptop`, `KeputusanDaoTest.alatLabTersimpanDenganLaboratoriumDanTingkatRisiko`

## A-09: normalisasi kode saat mencari dan menghapus
- Pertanyaan: kode aset sudah dinormalisasi (trim dan huruf besar) oleh `Aset` di A-02. Terus kode yang dicari atau dihapus di DAO diperlakukan gimana?
- Keputusan: kode yang dicari atau dihapus dinormalisasi dengan cara yang sama (trim dan huruf besar) sebelum dipakai di query.
- Alasan: di database kodenya sudah tersimpan dalam bentuk normalisasi. Kalau tidak disamakan, mencari " r-1 " atau kode huruf kecil tidak akan ketemu, padahal asetnya ada dengan kode "R-1".
- Dampak ke kode: method `JdbcAsetDAO.normalisasi`, dipakai oleh `cariByKode` dan `hapus`.
- Tes yang membuktikan: `KeputusanDaoTest.cariByKodeMengabaikanSpasiDanHurufKecil`, `KeputusanDaoTest.hapusMengabaikanSpasiDanHurufKecil`, `Minggu11DaoTest.masukanBerbahayaTersimpanApaAdanyaBukanDieksekusi`

## A-10: perilaku DAO pada kondisi yang tidak biasa
- Pertanyaan: apa yang terjadi kalau memperbarui aset yang tidak ada, menghapus aset yang masih dipakai peminjaman, atau menyimpan peminjaman dengan peminjam atau aset yang belum ada?
- Keputusan: semuanya ditolak dengan `DataAksesException`. `perbarui` pada kode yang tidak ada melempar exception (tidak diam saja), sedangkan `hapus` pada kode yang tidak ada mengembalikan false. DAO juga tidak memeriksa perpindahan status peminjaman, karena itu tugas `Peminjaman.ubahStatus`.
- Alasan: kalau gagal tapi diam saja, bug-nya susah dicari. Foreign key di database juga menjaga supaya data tetap nyambung. Aturan status saya biarkan di lapisan bisnis supaya DAO fokus ke penyimpanan data saja.
- Dampak ke kode: `JdbcAsetDAO.perbarui`, `JdbcAsetDAO.hapus`, `JdbcPeminjamanDAO.simpan`, dan `JdbcPeminjamanDAO.perbaruiStatus`.
- Tes yang membuktikan: `KeputusanDaoTest.perbaruiAsetYangTidakAdaMelemparDataAksesException`, `KeputusanDaoTest.hapusAsetYangDipakaiPeminjamanDitolakDanAsetTetapAda`, `KeputusanDaoTest.simpanPeminjamanDenganPeminjamTidakAdaDitolak`, `KeputusanDaoTest.simpanPeminjamanDenganAsetBelumDisimpanDitolak`

## A-11: pemetaan AsetRequest ke atribut AsetFactory
- Pertanyaan: `AsetRequest` punya banyak field yang bisa null. Bagaimana field itu dipetakan ke atribut `AsetFactory.buat`?
- Keputusan: atribut dipilih sesuai `jenis` (RUANG: kapasitas; LAPTOP: spesifikasi dan nomorInventaris; ALAT_LAB: laboratorium dan tingkatRisiko). Field yang tidak relevan untuk jenis itu diabaikan. Field yang relevan tetapi null diteruskan sebagai null ke `AsetFactory`, dan service tidak membuat pengecekan sendiri. Jenis yang kosong ditolak oleh service.
- Alasan: aturan validasi atribut sudah dimiliki `AsetFactory` dan konstruktor aset (minggu 10), jadi service tidak perlu menulisnya lagi. Semua kegagalan keluar sebagai `IllegalArgumentException` yang dipetakan ke HTTP 400 oleh `GlobalExceptionHandler`.
- Dampak ke kode: `AsetService.buat` dan `AsetService.atributDari`, serta `GlobalExceptionHandler` untuk pemetaan 400.
- Tes yang membuktikan: `KeputusanAsetApiTest.ruangTanpaKapasitasMengembalikan400`, `KeputusanAsetApiTest.laptopTanpaNomorInventarisMengembalikan400`, `KeputusanAsetApiTest.jenisKosongMengembalikan400`, `KeputusanAsetApiTest.tingkatRisikoHurufKecilDiterima`

## A-12: normalisasi kode di lapisan API dan bentuk respons
- Pertanyaan: bagaimana API memperlakukan kode yang berspasi atau berhuruf kecil saat membuat, mencari, dan menghapus aset?
- Keputusan: kode yang dicari atau dihapus dinormalisasi (trim dan huruf besar) seperti di `Aset` (A-02) dan DAO (A-09). Respons berisi kode dalam bentuk normalisasi, dan header `Location` pada 201 menunjuk ke `/api/aset/{kode}`. Respons hanya memuat kode, nama, jenis, status, dan kondisi.
- Alasan: kode tersimpan dalam bentuk normalisasi, sehingga `GET /api/aset/k12-7` harus menemukan aset "K12-7". Bentuk respons mengikuti kontrak dosen agar konsisten.
- Dampak ke kode: `AsetService.normalisasi` (dipakai `cari` dan `hapus`) serta `AsetController.buat`.
- Tes yang membuktikan: `KeputusanAsetApiTest.kodeDinormalisasiDanBisaDicariDenganHurufKecil`, `KeputusanAsetApiTest.hapusDenganKodeHurufKecilBerhasil`, `KeputusanAsetApiTest.pembuatanMemberiHeaderLocationKeAsetBaru`, `KeputusanAsetApiTest.responsTidakMemuatAtributKhususJenis`
## Asumsi lain

Tambahkan di sini keputusan lain yang Anda ambil: rumus denda progresif, perubahan skema database, format error API, dan seterusnya.

