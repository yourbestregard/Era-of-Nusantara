# Panduan untuk AI dan pengembang

Berlaku untuk model atau akun apa pun yang melanjutkan proyek ini.

## Wajib sebelum mulai
1. Baca file ini, lalu `PERMINTAAN.md` (permintaan pemilik) dan `PROGRES.md` (rencana, status, kendala).
2. Cek `git log` dan cocokkan dengan `PROGRES.md`. Kalau berbeda, percayai kode, lalu perbaiki catatannya.

## Wajib SEBELUM mengerjakan apa pun (permintaan pemilik, 2026-12-22)
1. Catat permintaannya di `PERMINTAAN.md` dan rencana serta daftar kerjanya di `PROGRES.md`, termasuk nama cabang.
2. Dorong catatan itu ke `main` (hanya berkas `.md`, tidak memicu build), baru mulai bekerja.
3. Sebelum memulai, cek PR terbuka dan cabang lain supaya tidak mengerjakan hal yang sama dua kali.
4. Tiap butir selesai: centang di `PROGRES.md` pada cabang kerja, commit, dan push.

## Wajib setiap selesai mengerjakan sesuatu
Permintaan atau rencana baru dari pemilik langsung dicatat di `PERMINTAAN.md`, meskipun belum dikerjakan.

Perbarui `PROGRES.md` **di commit yang sama** dengan kodenya:
- status tahap dan daftar centang,
- satu entri di "Catatan kerja" (terbaru di atas),
- bila terasa oleh pemain, satu baris di bagian atas `app/src/main/assets/catatan_rilis.txt` (tampil di game) dan terjemahannya di urutan yang sama di `catatan_rilis_en.txt`,
- kendala baru, atau tandai yang sudah beres.

Fitur yang terasa oleh pemain juga dijelaskan di `inti/.../Panduan.kt` (layar "Cara bermain"). Bangunan, satuan, tempaan, zaman, dan tingkat lawan baru muncul sendiri dari enumnya; selain itu tulis di bab yang cocok atau tambahkan bab baru. Jangan menjelaskan fitur yang belum ada.

Kalau pekerjaan terputus di tengah, tulis apa yang belum selesai dan langkah berikutnya.
Jangan menulis "sudah dicoba di HP" kecuali pemilik proyek yang melaporkannya.

## Cara bekerja dengan pemilik proyek
- Berbahasa Indonesia.
- Satu tahap dalam satu waktu; selesai lalu berhenti dan minta konfirmasi (hemat token).
- Jangan menambah fitur di luar tahap yang disepakati tanpa bertanya.

## Aturan proyek
- Game strategi real-time orisinal bertema kerajaan Nusantara, nama: **Kedatuan** (dipilih pemilik 2026-12-28; sebelumnya Age of Nusantara). `Tentang.kt` memuat nama dan teks asal-usulnya; `TentangTest` menagih nama yang sama di `strings.xml` dan teks yang sama di README dan situs. Package name aplikasi (`applicationId`): `id.kedatuan.game`, dipilih pemilik 2026-12-29; jangan diganti lagi. Build 293 ke bawah bernama `id.aon.game`, jadi di HP keduanya aplikasi yang berbeda. `namespace`, paket kode `id.aon.*`, dan berkas simpanan tetap memakai nama lama karena tidak terlihat pemain.
- Bernuansa seperti Age of Empires II, tetapi jangan menyalin aset game lain. Gambar dan suara diutamakan buatan sendiri; aset berlisensi bebas (utamakan CC0) boleh bila hasilnya jauh lebih bagus, dengan sumber dan lisensi dicatat di `ASET.md`.
- **Tanpa wajah** (prinsip pemilik, 2026-12-29): makhluk hidup tidak boleh digambar utuh. Orang dan hewan di mana pun (sprite, ikon, lambang, situs, README, foto contoh) digambar tanpa mata, alis, hidung, mulut, dan kumis; benda berupa kepala (haluan kapal, topeng, ukiran) juga tidak diberi mata. Bentuk kepala, rambut, janggut, tutup kepala, serta tanduk, gading, belalai, moncong, dan paruh boleh, supaya jenisnya dikenali. Berlaku juga untuk aset dari luar.
- **Tanpa musik** (prinsip pemilik, 2026-12-29): tidak ada musik di game, situs, video, atau karya lain proyek ini. Tanda kejadian juga tidak memakai melodi, gong, atau alat musik. Yang boleh: kentongan dan ketukan kayu, suara orang dan hewan, alam, benda, dan senjata. Berlaku juga untuk suara dari luar.
- Game tersedia dalam **bahasa Indonesia dan Inggris** (permintaan pemilik, 2026-12-29). Setiap teks untuk pemain ditulis dalam kedua bahasa sekaligus: `dwi("Kayu", "Wood")` untuk teks yang dihitung saat dipakai, `"Kayu" en "Wood"` untuk isi enum dan daftar tetap; `BahasaTest` menagihnya. Bahasa hanya pilihan tampilan di tiap HP: jangan menyimpan hasil `dwi` di keadaan permainan, simpanan, atau pesan room, dan jangan menerjemahkan kode yang dipakai mencari gambar atau suara. Pesan server tetap berbahasa Indonesia dan diterjemahkan di HP oleh `PesanServer`, jadi pesan server baru ditambahkan juga di sana. Suara orang tetap berbahasa Indonesia; nama kerajaan, tempat, gelar, dan zaman sama di kedua bahasa.
- README dan situs juga dua bahasa: mengubah `README.md` atau `situs/index.html` berarti mengubah `README.en.md` atau `situs/en.html` juga (`TentangTest` membandingkan jumlah isinya). Istilah Inggrisnya mengikuti yang di game. Catatan lain (`PROGRES.md`, `PERMINTAAN.md`, kode, commit) tetap berbahasa Indonesia.
- Harus jalan di portrait dan landscape. Main sendiri melawan komputer sepenuhnya offline; internet hanya untuk main bersama, peta komunitas, dan tombol pembaruan.
- Perangkat uji pemilik: Motorola Edge 60 Fusion (Android 17, RAM 12 GB).
- Repositori ini (`yourbestregard/Kedatuan`) berawal sebagai fork dari `bhinneka45/Era-of-Nusantara`, dilepas dari jaringan fork-nya oleh pemilik pada 2026-12-29, dan menjadi tempat rilis resmi. Teks asal-usul yang menghargai bhinneka45 tetap dipertahankan. Jangan mengubah apa pun di repositori asal. Namanya `Era-of-Nusantara` sampai 2026-12-29; GitHub mengalihkan alamat lama, dan versi game yang sudah terpasang (build 291 ke bawah) masih memakainya untuk memperbarui, jadi jangan pernah membuat repositori baru bernama itu di akun ini.

## Struktur kode
| Lokasi | Isi |
|---|---|
| `inti/src/main/kotlin/id/aon/inti/` | Logika game, Kotlin murni tanpa Android (`Peta`, `Nusantara` (peta permainan dan letak kota), `TataKota` (susunan kota awal), `DaftarKerajaan` dan `Kelebihan` (21 kerajaan, sejarah, dan kelebihannya), `Susunan` (peserta permainan, serta `Pilihan` dan `Aturan`: yang bisa dinyalakan atau dimatikan sebelum mulai), `Persiapan` (aturan layar sebelum bermain), `PetaBuatan` (peta selain Nusantara: isi, titik muncul, dan bentuk ringkasnya), `StandarPeta` (syarat minimumnya; sama dengan `server/nusantara/peta.js`), `Rancangan` (peta yang sedang disunting: kuas, cermin, urungkan, melengkapi), `PembangkitPeta` (sembilan gaya peta acak dan `PetaBawaan`), `GudangPeta` (peta di HP: buatan sendiri, unduhan, dan draf), `Sumatera` (peta lama, hanya untuk uji), `KameraIso` (permainan), `Jalur`, `Permainan`, `Pasukan` (jenis satuan, latihan, tempaan, pangkat), `Khas` (kemampuan satuan khas tiap kerajaan), `Pertahanan` (pagar, gerbang, menara, berlindung), `Kawasan` (tanah kota, dan `LahanBangun`: hijau dan merahnya petak demi petak selama memilih letak), `TombolRancangan` (letak ceklis dan silang di samping rancangan), `Siluet` (hitungan garis tepi dari bentuk sebuah gambar), `Kerapatan` (supaya orang tidak menumpuk), `Komputer` (lawan), `Armada` (kapal lawan: menyeberang, mengawal, menjemput), `Perairan` dan `Pencari` (laut dan jalur kapal), `Pelayaran` (letak dermaga, naik dan turun kapal, karam), `Kota` (jalan, sumur, penduduk), `Penataan` (membongkar, memindahkan, puing, mengirim warga ke bangunan, alun-alun), `Dagang` (pasar), `Kampung` (kampung merdeka, upeti, dan pedagang), `Perantau` (komputer mengurus kampung dan pedagangnya), `Cukai` (selat, kapal saudagar asing, dan cukainya), `Kabut` (kabut perang, siapa melihat apa, dan menyergap tanpa obor), `Rimba` (rusa, berburu, dan harimau), `Musim` (kemarau, hujan, dan sungai meluap), `JuruPagar` (komputer memagari kotanya), `Cheat` (cheat di Pengaturan, hanya untuk main sendiri), `Datu` (pilihan Lindungi Datu, dan komputer menjaga datunya), `Tuah` (tuah candi: 21 kerajaan dalam lima jenis, pengisian, dan pengaruhnya), `JuruTuah` (komputer memakai tuahnya dan menyingkir dari tuah lawan), `Hubungan` (tim, damai, bermusuhan, dan keadaan tiap kerajaan untuk layar statistik; tanyakan `Permainan.bermusuhan(a, b)`, jangan membandingkan nomor pihak), `JuruDamai` (komputer menjawab dan mengajukan damai, mengingkarinya, dan membantu sekutu), `Sandi` (telik sandi dan anjing penjaga: menyamar, menyusup, mengendus), `Sihir` (dukun mengendalikan orang lawan), `Pengobatan` (tabib melindungi dari dukun, merawat, dan membebaskan), `JuruSandi` (komputer memakai keempatnya), `Riwayat` (catatan tiap kerajaan, grafik kekuatan, dan gelar di layar akhir), `TugasIstana` (kerja pegawai dan tukang selain pajak dan jalan), `Keseharian` (orang bercakap, kabar warga menganggur), `Senggang` (warga pemain kembali ke pekerjaan lamanya atau mencari kerja sendiri, sumber daya yang paling diperlukan, dan banyak pengumpulnya), `PotretJalan` (jaringan jalan untuk digambar), `Panduan` (isi layar "Cara bermain"), `Tentang` (nama game dan asal-usulnya), `Bahasa` (bahasa yang dipakai, `dwi`, dan `en`), `Pemandu` (petunjuk langkah demi langkah), `Keadaan` dan `Berkas` (menulis seluruh keadaan untuk simpanan dan sidik jari), `Daratan`, `Kisi`, `Hitung` (hitungan yang sama persis di semua HP; jangan memakai `Random` atau `Math.sin` di `inti/`)) |
| `inti/src/main/kotlin/id/aon/inti/jaringan/` | Multiplayer: WebSocket (`SoketWeb`), pesan server (`Pesan`), terjemahannya (`PesanServer`), sambungan (`Sambungan`), pengatur giliran lockstep (`MainBersama`), permainannya (`DuniaPermainan`), aturan room (`AturanRoom`), tim di room (`TimRoom`) dan obrolannya (`Obrolan`), peta komunitas (`LayananPeta`), dan `Penyuruh`: satu-satunya jalan layar menyuruh unit, langsung saat main sendiri atau lewat server saat main bersama |
| `inti/src/test/` | Uji logika |
| `app/src/main/kotlin/id/aon/game/` | Tampilan Android: `MainActivity`, `LayarAwal` (naskah lontar berisi nama game dan tombolnya), `Gaya` (warna, huruf, dan panel gaya Lontar; semua layar mengambilnya dari sini), `Perabot` dan `Panel` (tombol, kartu, dan dialog bergaya sama), `LayarBersiap` (kerangka layar sebelum bermain: peta yang bisa diketuk, kartu kerajaan, satu atau dua kolom), `LayarPersiapan` (main sendiri), `LayarPeta` (halaman peta bawaan, komunitas, dan buatanku) dengan `KoleksiPeta` (berkas dan unduhannya) dan `UrusanPeta` (jendela judul, syarat, kirim, dan peta baru), `LayarEditor` dan `KanvasEditor` (editor peta), `KartuPeta` (gambar kecil peta, titik muncul yang bisa diketuk, dan deret kerajaan), `PetaNusantara` dan `PetaBesar` (peta seluruh pulau), `RupaKerajaan` (gambar dan warna tiap kerajaan), `TampilanWilayah` (permainan, isometrik), `BatasKawasan` (batas tanah kota saat memilih letak), `LapisLahan` (hijau dan merah di seluruh tanah kota), `GarisTepi` (garis tepi benda yang dipilih atau diketuk; dibuat sekali per gambar dan perbesaran), `LapisTanah` dan `LukisJalan` (tanah dan jalan, dibuat di utas latar), `Gambar`, `Lukis`, `LukisKapal` (kapal, ombak, cetbang, tempuling, ikan), `LukisKota` (alun-alun, pasar, dan benda yang menutupi api obor), `LukisKampung` (kampung merdeka, penduduk, dan tandanya), `Cuaca` (lapisan kabut, hujan, dan sungai meluap), `LukisSatwa` (rusa, harimau, dan bangkai), `LukisDatu` (datu, pembawa payung, dan mahkotanya), `LukisTuah` (daerah dan rupa tuah di medan, kawanan, tandanya, dan hitung mundurnya), `RupaTim` (warna dan tombol tim), `PanelStatistik` (keadaan semua kerajaan, damai, dan bermusuhan), `LukisSandi` (tanda samaran, cahaya mantra, bangunan yang dikacaukan, dan panel mengintip), `LayarAkhir` (hasil, grafik, dan tabel sesudah permainan), `Postur` (besar badan tiap satuan dan yang dilemparnya), `PanelPanduan` (layar "Cara bermain"), `KartuPemandu` (kartu petunjuk di dalam permainan), `Cuplikan` (gambar kecil untuk keduanya), `Bersama` (sambungan multiplayer), `LayarRoom` dengan `HalamanDaftar` (nama dan daftar room) dan `HalamanRoom` (isi room), `PanelObrolan` (chat), `PilihanBahasa` (bahasa pilihan HP ini), `PilihanWarga` (warga mencari kerja sendiri atau diam) |
| `server/` | Server room multiplayer (Node, tanpa pustaka); cara kerja dan pemasangannya di `server/README.md` |
| `tools/buat_gambar.py` | Pembuat semua sprite (perlu numpy dan Pillow); `satuan` di belakangnya hanya membuat pasukan dan bengkel, `pertahanan` hanya menara, pagar, benteng, gerbang, dan balai tabib; `tanah` hanya tanah, laut, jalan, pohon, dan gunung beserta warna senjanya (`SENJA`). Ubah skrip lalu jalankan; jangan sunting gambarnya dengan tangan |
| `tools/gambar_kerajaan.py` | Bangunan pusat, rumah, istana, lumbung, dan barak khas 19 kerajaan (Sriwijaya dan Melayu ada di `buat_gambar.py`). `python3 tools/gambar_kerajaan.py [kode ...]` |
| `tools/gambar_kota.py` | Alun-alun 21 kerajaan tiap zaman, pasar beserta pedagangnya, sumur kotor, serta gerak orang yang bercakap, menyapu, dan menguras. `python3 tools/gambar_kota.py [awal nama ...]`, sekitar semenit untuk semuanya |
| `tools/gambar_kampung.py` | Balai kampung 21 daerah, barang tiap kampung, halamannya, pedagang, kapal dagang, dan kapal saudagar asing. `python3 tools/gambar_kampung.py [awal nama ...]`, sekitar setengah menit untuk semuanya |
| `tools/gambar_satwa.py` | Rusa, harimau, bangkai, dan warga yang berburu. `python3 tools/gambar_satwa.py [awal nama ...]`, sekitar setengah menit untuk semuanya |
| `tools/gambar_datu.py` | Penguasa 21 kerajaan delapan arah dan payungnya, langsung berwarna kerajaannya; memakai kerangka `gambar_khas.py`. `python3 tools/gambar_datu.py [kode atau awal nama ...]`, sekitar lima menit untuk semuanya |
| `tools/gambar_tuah.py` | Lambang tuah 21 kerajaan (`tuah_<kode>`) serta kawanan gajah dan kuda liar (`liar_*`), memakai `gajah` di `buat_gambar.py` dan `kuda` di `gambar_khas.py`. `python3 tools/gambar_tuah.py [awal nama ...]`, sekitar setengah menit untuk semuanya |
| `tools/gambar_sandi.py` | Telik sandi, anjing penjaga, dukun, dan tabib, satu gambar untuk semua kerajaan yang kainnya diwarnai di `app/`. `python3 tools/gambar_sandi.py [awal nama ...]`, sekitar setengah menit untuk semuanya |
| `tools/gambar_kapal.py` | Kapal delapan arah, dermaga, dan ikan. `python3 tools/gambar_kapal.py [awal nama ...]`, sekitar semenit untuk semuanya |
| `tools/gambar_khas.py` | Satuan khas tiap kerajaan (pejalan kaki, berkuda, pendobrak, dan tiga kapal), langsung berwarna kerajaannya. `python3 tools/gambar_khas.py [kode atau awal nama ...]`, sekitar lima menit untuk semuanya |
| `tools/buat_logo.py` | Pembuat ikon aplikasi dan lambang (perlu playwright dan Chromium) |
| `tools/buat_suara.py` | Perakit semua suara, tanpa musik, dari rekaman berlisensi bebas (cara mengambil sumbernya ada di kepala berkas; perlu numpy dan ffmpeg); `panah`, `kentongan`, `laut`, `uang`, `rimba`, `tuah`, `sandi`, atau `tanda` di belakangnya hanya membuat bunyi yang dibuat sendiri, hasilnya di `app/src/main/assets/suara/` |
| `app/src/main/assets/gambar/` | WebP hasil skrip dan `jangkar.txt` (titik kaki sprite) |
| `tools/gambar_lontar.py` | Urat daun lontar serta goresan peta dan jung di layar awal, hasilnya di `app/src/main/assets/lontar/` |
| `tools/buat_huruf.py` | Huruf game dari Mukta dan Yatra One (perlu fonttools), hasilnya di `app/src/main/assets/huruf/` |
| `situs/` | Website statis resmi (`index.html` berbahasa Indonesia dan `en.html` berbahasa Inggris, dengan `style.css` dan `script.js` yang sama), terbit lewat `pages.yml`. Dua tombol berlink tetap, lihat "Rilis Beta dan Stabil" |
| `situs/dukung.html`, `situs/support.html` | Halaman "Dukung Kedatuan" (Indonesia dan Inggris) berisi rekening bank pemilik, dengan `dukung.js` untuk tombol salinnya. Tombol Sponsor di GitHub menuju ke sana lewat `.github/FUNDING.yml`. **Rekening dan namanya hanya boleh diubah atas permintaan pemilik**, selalu di kedua halaman sekaligus (`TentangTest` membandingkannya), dan tidak ditulis di tempat lain. Jangan pernah menulis nomor kartu |
| `situs/aset/cuplikan/` | (`en/` = yang sama dari game berbahasa Inggris) Video, animasi, dan foto permainan untuk README dan situs, direkam dari aplikasi asli lewat Robolectric (bukan gambar rekaan). Videonya tanpa musik, sesuai prinsip pemilik (2026-12-29). Alat perekamnya di berkas proyek, `alat/robolectric/cuplikan/`, dengan cara pakainya di `alat/robolectric/BACA.md`. Rekam ulang bila tampilan game berubah banyak, dan jangan memakai rekaman build 296 ke bawah (masih berwajah) |
| `.github/workflows/apk.yml` | Uji, rakit APK, terbitkan ke Releases |

## Rilis Beta dan Stabil

- **Beta:** `releases/download/uji/Kedatuan.apk` (unduhan langsung; salinannya `AgeOfNusantara.apk` untuk tombol pembaruan di build 288 ke bawah; `perubahan.txt` dibaca game, `perubahan_en.txt` bila gamenya berbahasa Inggris, `catatan.txt` dibaca build 293 ke bawah dan selalu diawali pemberitahuan pindah aplikasi), dibuat ulang otomatis tiap build. `uji` dan arsip `build-N` selalu **pre-release**; jangan diubah.
- **Stabil:** `releases/download/stabil/Kedatuan.apk` (nama berkas harus persis itu). Tombol di website aktif sendiri begitu rilis itu ada, tanpa mengubah kode.
- Menerbitkan rilis stabil (hanya atas permintaan pemilik): pilih build yang sudah dicoba, lalu buat rilis bertag tepat `stabil`, **bukan** pre-release, berisi APK-nya. Sesi Claude di web tidak diizinkan membuat atau mengubah rilis, jadi dilakukan pemilik di halaman Releases atau lewat alat yang berizin:
  `gh release create stabil Kedatuan.apk --target <commit> --title "Kedatuan (stabil)" --latest`
  Rilis stabil berikutnya: ganti APK dan judul di rilis `stabil` yang sama (`gh release upload stabil Kedatuan.apk --clobber`), supaya linknya tetap.
- Nomor build = 200 + nomor run GitHub Actions (`NOMOR_BUILD`), supaya melanjutkan nomor repositori asal. Tanpa rahasia kunci, build `main` berhenti sebelum menerbitkan.
- Build `main` (dan build manual `workflow_dispatch`) ditandatangani kunci rilis pemilik dari GitHub Secrets (`KUNCI_RILIS` = keystore base64, `SANDI_KUNCI`, alias `rilis`). Kunci itu tidak boleh masuk repositori.

## Gaya kode
- Nama kelas, fungsi, dan variabel berbahasa Indonesia, mengikuti kode yang ada.
- Logika baru ditaruh di `inti/` dan diberi uji; `app/` hanya menggambar dan menerima sentuhan.
- Koordinat logika dalam satuan petak; ubah ke piksel lewat `KameraIso`.
- Warna, huruf, dan panel hanya dari `Gaya` dan `Huruf`: `PANEL` untuk bilah daun, `KAIN` untuk latar merah, `TEKS`, `REDUP`, dan `AKSEN` untuk tulisan di atas daun, `UTAMA` dengan tulisan `TERANG` untuk satu pilihan utama, `TALI` untuk garis emas. Warna dunia dibakar ke gambarnya; jangan memakai gradien, blur, atau lapisan selayar penuh yang dihitung tiap bingkai.
- Hindari pustaka tambahan bila tidak perlu.
- Jangan menyimpan token atau kata sandi di repositori (kecuali kunci uji di bawah dan kode cheat di `Pengaturan.kt`).

## Uji dan build
- Perintah: `gradle :inti:test :app:assembleRelease` (JDK 17, Gradle 8.11.1, Android SDK 35).
- Belum ada Gradle wrapper di repositori.
- Tanpa Android SDK/Maven, uji `inti/` dengan `bash tools/uji_lokal.sh`.
- PR juga diuji dan dirakit oleh GitHub Actions, tanpa menerbitkan rilis.
- Setiap push ke `main` membangun APK, menimpa rilis `uji` (dipakai tombol pembaruan), dan membuat arsip permanen `build-N` berisi APK, kode sumber, dan changelog. Jangan hapus arsip. Cek hasilnya sebelum melapor selesai.
- `app/uji.keystore` (sandi `android`) hanya untuk build di luar `main` dan bila rahasia belum dipasang.
