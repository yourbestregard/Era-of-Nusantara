# Server multiplayer Age of Nusantara

Mengurus daftar room dan meneruskan perintah pemain. Permainannya sendiri dihitung di setiap HP (lockstep), termasuk botnya, jadi server ini ringan: tanpa basis data, tanpa pustaka tambahan, cukup Node 18 ke atas. Yang disimpan di disk hanya peta komunitas.

| Berkas | Isi |
|---|---|
| `nusantara/index.js` | Pintu masuk: perkenalan, daftar room, batas pesan |
| `nusantara/ruang.js` | Satu room: kursi kerajaan, giliran perintah, bot pengganti, penonton yang menyusul, pembanding keadaan |
| `nusantara/peta.js` | Peta komunitas: syarat minimum, penyimpanan, daftar |
| `nusantara/soket.js` | WebSocket |
| `server.js` | Menjalankannya sendirian, untuk uji di komputer |

Uji: `cd server && node --test` (Node 22). Uji bersama kode Kotlin: `ServerTest` di `inti/`, menjalankan `server.js` sungguhan.

## Memasang di server yang sudah ada

Server Altare pemilik (`azmunaasgameserver.go.tryaltare.ai:38886`) sudah menjalankan game lain (Garis Depan, Karam, Skak, Galasin) dalam satu proses Node. Program ini hanya memakai alamat `/ws-nusantara`, jadi bisa berdampingan:

1. Salin folder `nusantara/` ke samping berkas server yang sudah ada.
2. Di berkas server itu tambahkan `const nusantara = require('./nusantara').buat();`
   (bila memakai modul ES: `import nusantaraModul from './nusantara/index.js'; const nusantara = nusantaraModul.buat();`, dan beri folder `nusantara/` sebuah `package.json` berisi `{"type":"commonjs"}`).
3. Di awal penanganan `server.on('upgrade', (req, socket, head) => { ... })` tambahkan `if (nusantara.naik(req, socket, head)) return;`
4. Pastikan proses servernya boleh menulis di samping folder `nusantara/`: peta komunitas disimpan di folder `nusantara-peta/` yang dibuat sendiri saat peta pertama dikirim. Folder itu di luar modulnya, jadi **jangan dihapus saat memasang modul baru**, dan ikutkan bila servernya dicadangkan. Tempat lain bisa dipilih lewat `buat({ folderPeta: '/jalan/lain' })` atau variabel `NUSANTARA_PETA`.
5. Di jawaban `/health` tambahkan `nusantara: nusantara.kesehatan()`.
6. Nyalakan ulang server. Room game lain yang sedang berjalan ikut terputus, jadi pilih saat sepi.

Sudah terpasang bila `/health` memuat `"nusantara":{"versi":2,"kursi":32,...,"aturan":true,"peta":0}`. `versi` = protokol: 2 menambah slot pemain dan obrolan. `aturan` = server meneruskan pilihan permainan (kabut perang, Lindungi Datu, tuah candi); tanpa itu room tetap jalan, tetapi semua HP memakai pilihan bawaannya. `peta` = banyaknya peta komunitas; tanpa itu game menampilkan bahwa servernya belum diperbarui, dan room hanya bisa memakai peta Nusantara. Game lama yang memakai protokol 1 (build 234) tetap dilayani, dengan roomnya sendiri.

## Cara kerja singkat

- Pemilik room mengatur tiap kerajaan: boleh dipilih pemain, dimainkan bot, atau tidak ikut. Slot pemain dihitung terpisah, dan yang masuk memilih kerajaannya sendiri.
- Pilihan permainan (kabut perang, dan yang menyusul) juga diatur pemilik room dan dikirim ke semua HP saat mulai. Server hanya meneruskan nama dan nilainya, jadi pilihan baru tidak memerlukan pembaruan server.
- Peta selain Nusantara dipilih pemilik room; tiap pemain lalu memilih titik munculnya, dan bot yang belum diberi titik ditempatkan gamenya. Room menyimpan salinan petanya, jadi tetap bisa dimainkan walau pembuatnya menghapusnya.
- Obrolan diteruskan langsung, di luar giliran, jadi tidak memengaruhi permainan. Server mengingat 60 ucapan terakhir selama roomnya ada, lalu membuangnya.
- Tiap 100 ms server menutup satu giliran: semua perintah yang masuk diberi nomor giliran yang sama dan dikirim ke semua orang. Tiap HP menjalankan giliran itu dalam 6 langkah tetap (60 langkah per detik).
- Pemain yang tertinggal lebih dari 4 detik ditunggu; sesudah 20 detik ia dianggap terputus.
- Pemain yang terputus 30 detik digantikan bot, dan mendapat kerajaannya lagi begitu kembali.
- Penonton yang masuk di tengah permainan, dan pemain yang kembali, mendapat potret keadaan dari HP pemain lain, lalu mengejar giliran sesudahnya.
- Tiap 5 detik HP mengirim sidik keadaannya. Yang berbeda dari kebanyakan dimuat ulang dari potret.
- Room hanya bisa dimasuki game dengan nomor build yang sama, karena hitungannya harus sama persis.
- Lalu lintasnya tidak dienkripsi (`ws://`), jadi jangan mengirim kata sandi atau data pribadi lewat sini.

## Peta komunitas

- Peta yang dikirim dari editor diperiksa (`kekurangan` di `peta.js`, sama dengan `StandarPeta.kt` di gamenya) dan langsung tampil di daftar semua pemain. Tidak ada yang perlu didata dengan tangan.
- Pesannya: `peta_daftar`, `peta_ambil`, `peta_kirim`, `peta_hapus`. Tidak perlu `halo`, jadi bisa dibuka dari main sendiri dan tidak mengganggu room.
- Satu berkas JSON per peta di `nusantara-peta/`. Pemiliknya dikenali dari sidik kunci HP-nya; kuncinya sendiri tidak disimpan. Memperbarui peta memberinya kode baru, supaya HP yang menyimpan isi lamanya tidak salah pakai.
- Batasnya: 3000 peta, 40 per HP, satu kiriman per 10 detik per HP, dan peta yang isinya persis sama ditolak.
- Untuk membuang sebuah peta dari server, hapus berkasnya lalu nyalakan ulang.
