# Catatan Minggu 11: Persistensi Data dengan DAO dan JDBC

## Yang saya kerjakan
Minggu ini saya mengerjakan `JdbcAsetDAO` (simpan, cariByKode, semua, perbarui, hapus) dan `JdbcPeminjamanDAO` (simpan, cariById, perbaruiStatus) supaya data bisa tersimpan di PostgreSQL. Saya juga bikin 11 tes sendiri di `KeputusanDaoTest`. Semua tes minggu 1 sampai 11 lulus, termasuk tes DAO yang jalan di database lokal dan di CI.

## Keputusan desain
Semua query saya tulis pakai `PreparedStatement` dengan tanda `?`, jadi input tidak pernah digabung langsung ke string SQL. Karena itu, input seperti `X'; DROP TABLE aset;--` tersimpan sebagai teks biasa dan tidak dijalankan sebagai perintah. Koneksi, statement, dan result set saya buka pakai try-with-resources supaya otomatis ditutup, dan setiap `SQLException` saya bungkus jadi `DataAksesException`.

Untuk hierarki aset, saya pakai satu tabel `aset` dengan kolom `jenis` sebagai pembeda (A-08), sesuai skema bawaan. Saat membaca data, objeknya dibuat lewat `AsetFactory` sesuai nilai `jenis`, lalu status dan kondisinya dipulihkan. Di `JdbcPeminjamanDAO`, data peminjam diambil pakai JOIN dalam satu query, sedangkan aset diambil lewat `AsetDAO` biar pembuatan objek aset tetap lewat factory. Kode yang dicari juga saya normalisasi seperti di `Aset` (A-09), dan perilaku di kondisi yang tidak biasa saya tulis di A-10.

## Kendala
Kendala yang paling kerasa muncul waktu mengetes input berbahaya: pencarian pakai kode aslinya tidak menemukan data, karena `Aset` menyimpan kode dalam huruf besar. Solusinya, kunci pencarian saya normalisasi dengan cara yang sama. Selain itu, saya juga harus menyiapkan database lewat Docker, menyalin `.env.example` jadi `.env`, dan mengatur variabel `DB_URL`, `DB_USER`, dan `DB_PASSWORD` di terminal.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: semua method di `JdbcAsetDAO` dan `JdbcPeminjamanDAO`
- Prompt utama: "buatkan rangkuman pemahaman pengerjaan minggu-10.md"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada perubahan di kode. Saya jalankan tes sampai lulus, lalu saya pelajari tiap barisnya, terutama kenapa pakai `PreparedStatement` dan kenapa kode dinormalisasi waktu mencari.
- Satu hal yang saya pahami lebih baik sekarang: PreparedStatement memisahkan perintah SQL dari datanya, jadi SQL injection tidak bisa terjadi, dan DAO memisahkan urusan penyimpanan dari logika bisnis