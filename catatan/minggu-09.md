# Catatan Minggu 09: Exception Handling

## Yang saya kerjakan
Pada minggu ini saya merapikan tiga exception domain, yaitu `PeminjamanBentrokException`, `KuotaHabisException`, dan `StatusTidakSahException`, agar pesan kesalahannya jelas. Setelah itu saya mengisi method `ubahStatus` di `Peminjaman` dan `ajukan` di `JadwalPeminjaman`. Saya juga menulis 10 tes sendiri di `KeputusanExceptionTest`. Seluruh tes minggu 1 sampai 9 sudah lulus.

## Keputusan desain
Konstruktor exception sekarang menerima data yang dibutuhkan untuk menyusun pesannya, yaitu kode aset, id peminjam beserta kuota, serta status asal dan tujuan. Dengan begitu pesan tidak mungkin lupa diisi dan tidak ada lagi tulisan "TODO". Ketiganya turunan `AsetPinjamException` yang bersifat unchecked, karena pelanggaran aturan bisnis termasuk kesalahan pemanggil, bukan kondisi yang harus ditangkap di setiap pemanggilan.

Pada `ubahStatus`, perpindahan status yang sah saya simpan dalam satu `Map<StatusPeminjaman, Set<StatusPeminjaman>>`, bukan rangkaian `if`. Status akhir (DITOLAK, DIBATALKAN, DIKEMBALIKAN) tidak punya entri, sehingga otomatis tidak bisa berpindah lagi. Yang paling penting, validasi dilakukan lebih dulu sebelum status diubah, jadi ketika exception terlempar, status tetap seperti semula.

Pada `ajukan`, semua pemeriksaan (bentrok, lalu kuota) dijalankan sebelum `daftar.add`, sehingga jika gagal, jadwal tidak berubah. Kuota hanya dihitung untuk laptop berstatus DISETUJUI atau DIPINJAM milik peminjam yang sama (A-NN), dan perpindahan langsung dari DIAJUKAN ke DIBATALKAN tidak diperbolehkan (A-MM). Keputusan bahwa peminjaman DITOLAK dan DIBATALKAN tidak menempati jadwal sudah saya tetapkan pada minggu 7.

## Kendala
Bagian tersulit adalah menentukan urutan pemeriksaan di `ajukan` agar keadaan objek tetap konsisten. Saya memastikan semua pemeriksaan selesai dulu sebelum list diubah. Saya juga sempat bingung kenapa kuota hanya dihitung dari status tertentu, lalu setelah membaca ulang aturan bisnis, ternyata memang hanya DISETUJUI dan DIPINJAM yang dihitung.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: tiga class exception, `Peminjaman.ubahStatus`, `JadwalPeminjaman.ajukan`, isi `KeputusanExceptionTest`
- Prompt utama: "buatkan rangkuman pemahaman pengerjaan minggu-09.md"
- Yang saya ubah atau tolak dari saran AI, dan alasannya: Yang saya ubah atau tolak dari saran AI, dan alasannya: tidak ada perubahan pada kode. Saya menjalankan tes sampai lulus, lalu mempelajari tiap barisnya, terutama alasan `ubahStatus` memeriksa dulu baru mengubah status dan urutan pemeriksaan pada `ajukan`.
- Satu hal yang saya pahami lebih baik sekarang: exception domain dengan pesan yang jelas, ditambah keadaan objek yang tetap konsisten saat terjadi kegagalan (periksa dulu baru ubah), membuat program lebih mudah ditelusuri dan lebih aman