# Catatan Minggu 10: Design Pattern dan Testing

## Yang saya kerjakan
Pada minggu ini saya menerapkan dua design pattern. Untuk Factory, saya mengisi `AsetFactory.buat` agar bisa membuat `Ruang`, `Laptop`, dan `AlatLab` dari jenisnya. Untuk Strategy, saya mengisi `LayananDenda` agar menerima `AturanDenda` lewat konstruktor. Saya juga menulis 11 tes sendiri di `PolaDesainTest`, sehingga total tes buatan saya di folder `mahasiswa/` ada lebih dari 30. Seluruh tes minggu 1 sampai 10 sudah lulus.

## Keputusan desain
`AsetFactory` menjadi satu pintu pembuatan aset, jadi pemanggil tidak perlu tahu konstruktor tiap subclass. Pemeriksaan jumlah atribut, angka, dan tingkat risiko dipisah ke method pembantu agar `buat` tetap singkat dan mudah dibaca. Validasi kode dan nama tetap ditangani konstruktor `Aset`, sehingga tidak ditulis ulang di factory. Masukan kapasitas di-trim dan tingkat risiko tidak peka huruf besar-kecil, sedangkan jumlah atribut yang salah ditolak (A-07).

`LayananDenda` menyimpan `AturanDenda` sebagai field `final` yang disuntikkan lewat konstruktor, bukan dibuat di dalam kelas. Dengan begitu aturan bisa diganti (flat, progresif, atau lambda di tes) tanpa mengubah `LayananDenda`. Ini juga menerapkan prinsip DIP yang saya tulis di `solid.md`.

Tes yang menurut saya paling penting: (1) tes batas bentrok (`selesaiSamaDenganMulaiTidakBentrok`), karena kesalahan satu menit bisa membuat dua peminjam rebutan aset; (2) tes status yang dihitung dalam kuota dan perpindahan status tidak sah, karena menjaga aturan bisnis inti dan keadaan objek tetap konsisten; (3) tes `dendaProgresifSamaDenganFlatPadaBatasTingkatPertama`, karena batas hari ke-7 adalah titik yang paling mudah salah hitung.

## Kendala
Hal yang cukup menantang adalah menentukan perilaku factory untuk masukan yang berbentuk teks, misalnya angka berspasi atau huruf kecil. Saya memutuskan memaafkan spasi dan huruf kecil, tetapi tetap menolak jumlah atribut yang salah. Saya juga perlu ingat bahwa `NumberFormatException` sebenarnya sudah turunan `IllegalArgumentException`, tetapi saya tetap membungkusnya agar pesannya menyebut nama atribut yang bermasalah.

## Penggunaan AI
- Alat yang dipakai: Claude
- Bagian yang dibantu AI: `AsetFactory.buat`, konstruktor dan `hitung` pada `LayananDenda`, isi `PolaDesainTest`.
- Prompt utama: "buatkan rangkuman pemahaman pengerjaan minggu-10.md"
- Yang saya ubah atau tolak dari saran AI, dan alasannya:tidak ada perubahan pada kode. Saya menjalankan tes sampai lulus, lalu mempelajari tiap barisnya, terutama alasan `LayananDenda` menerima strategi lewat konstruktor dan cara `AsetFactory` memeriksa jumlah atribut.
- Satu hal yang saya pahami lebih baik sekarang: Factory memusatkan pembuatan objek, Strategy memisahkan aturan yang bisa berganti dari kelas yang memakainya, dan tes membuat saya berani mengubah kode karena kesalahan langsung ketahuan