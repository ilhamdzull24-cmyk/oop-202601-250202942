# Catatan Minggu 12: REST API Dasar dengan Spring Boot

## Yang saya kerjakan
Minggu ini saya mengerjakan lapisan API untuk aset. Saya mengisi `AsetService` (buat, cari, semua, hapus) dan `AsetController` dengan empat endpoint, yaitu POST, GET daftar, GET per kode, dan DELETE. Saya juga mengisi `GlobalExceptionHandler` supaya aset yang tidak ada menghasilkan 404, masukan yang salah menghasilkan 400, dan kode yang sudah ada menghasilkan 409. Terakhir, saya menulis 11 tes sendiri di `KeputusanAsetApiTest`. Semua tes minggu 1 sampai 12 lulus.

## Keputusan desain
Alurnya dibagi tiga lapis. Controller hanya menerima permintaan HTTP dan mengembalikan `ResponseEntity`, tanpa logika bisnis. Service yang memanggil `AsetFactory` dari modul core untuk membuat objek aset dan menyimpannya lewat `AsetRepository`. Dengan begitu aturan validasi tidak ditulis ulang karena sudah dimiliki factory dan konstruktor aset.

Untuk memetakan `AsetRequest` ke atribut factory, saya memilih atribut sesuai `jenis` dan meneruskan nilai null apa adanya, sehingga factory yang menolaknya dengan `IllegalArgumentException` dan handler mengubahnya jadi 400 (A-11). Kode yang dicari atau dihapus dinormalisasi seperti di `Aset`, jadi `GET /api/aset/k12-7` menemukan aset "K12-7" (A-12). Respons 201 juga memberi header `Location` ke aset yang baru dibuat. Semua kesalahan memakai bentuk `KesalahanApi` yang sama (status, pesan, kesalahan).

## Kendala
Awalnya saya heran kenapa aset yang tidak ada malah menghasilkan 500, padahal service sudah melempar `AsetTidakDitemukanException`. Ternyata tanpa `@ExceptionHandler`, Spring menganggapnya error server. Setelah handler di `GlobalExceptionHandler` diisi, hasilnya menjadi 404. Saya juga perlu memastikan masukan JSON dengan jenis yang tidak dikenal menghasilkan 400, bukan 500.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: `AsetService`, `AsetController`, `GlobalExceptionHandler`, isi `KeputusanAsetApiTest`
- Prompt utama: "buatkan rangkuman pemahaman pengerjaan minggu-12.md"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: -
- Satu hal yang saya pahami lebih baik sekarang: pemisahan controller, service, dan repository membuat tiap lapis punya satu tugas, dan exception handler terpusat membuat respons kesalahan konsisten tanpa mengotori controller