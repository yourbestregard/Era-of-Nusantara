# Progres pengembangan

Terakhir diperbarui: 2027-01-02

## Sedang dikerjakan: cek pembaruan otomatis di layar awal (feedback pemilik 2027-01-01)
**Cabang:** `claude/cek-versi-otomatis`, dari `main`.

Rancangan:
- Layar awal kini memeriksa pembaruan sendiri saat dibuka, tanpa perlu menekan "Periksa pembaruan" di Pengaturan dulu.
- Memakai infrastruktur yang sama dengan tombol pembaruan di Pengaturan: membaca `versi.txt` dari rilis `uji` (`https://github.com/yourbestregard/Kedatuan/releases/download/uji/versi.txt`) dan membandingkannya dengan `versionCode` terpasang lewat `Pembaruan.adaBaru` (logika `inti/`).
- Bila ada build yang lebih baru, muncul panel bergaya game menawarkan "Unduh di browser" (membuka `Kedatuan.apk` dari rilis `uji`) atau "Nanti".
- Hanya tampil sekali per aplikasi terbuka (`sudahCekPembaruan`); tidak berulang di tiap bingkai. Tanpa koneksi atau tanpa rilis: diam saja.
- Teksnya dua bahasa (`dwi`). Tidak ada gambar baru.

- [x] `LayarAwal.kt`: `terpasang` dari `packageManager`, `cekPembaruan()` di `onAttachedToWindow` (sekali), panel tawaran unduh
- [x] Memakai `Pembaruan.nomor`/`adaBaru` dari `inti/` (bukan menduplikasi)
- [x] Membaca `versi.txt` & membuka `Kedatuan.apk` dari rilis `uji`, sama seperti Pengaturan
- [x] Catatan rilis dua bahasa (`catatan_rilis.txt`, `catatan_rilis_en.txt`)
- [ ] Dipotret lewat Robolectric, tegak dan mendatar (bila alat tersedia)
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

## Sedang dikerjakan: lumbung di luar zona bangun (permintaan pemilik 2026-12-29 22:37)
**Cabang:** `claude/project-thread-q1u79b`, dari `main`. Penggabungan ladang dan peternakan dari pesan yang sama dikerjakan di thread lain. Penanda hijau dan merah untuk seluruh area bangun ada di cabang `claude/project-thread-u2j1or`; yang untuk lumbung diselaraskan dengannya.

Aturan yang disetujui pemilik (22:38):
- Di tanah kota sendiri tidak berubah. Di luarnya, lumbung boleh berdiri di tanah yang sudah pernah dilihat (bila kabut perang menyala), paling dekat 8 petak dari batas tanah kerajaan lain yang belum kalah. Kampung merdeka tidak dihitung.
- Lumbung tidak lagi menambah tanah kota, di mana pun letaknya, supaya tidak bisa dijadikan pijakan untuk barak atau menara di dekat lawan.
- Bot membangunnya di dekat sumber daya yang jauh dari tempat setorannya.

- [ ] Aturan letak dan alasannya untuk pemain, uji
- [ ] Yang menghitung seluruh kota (jalan, pegawai, pagar, penjagaan bot) tidak ikut terseret ke lumbung yang jauh, uji
- [ ] Bot memakai lumbung luar, uji
- [ ] Batas kawasan dan penanda hijau dan merah untuk lumbung
- [ ] Panduan, keterangan bangunan, dan catatan rilis dua bahasa
- [ ] Dipotret lewat Robolectric, tegak dan mendatar
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

## Dikerjakan: satu bangunan Ladang menggantikan kebun, sawah, dan tiga kandang (permintaan pemilik 2026-12-29 22:37)
**Cabang:** `claude/project-thread-b22wgq`, dari `main`. Lumbung di luar tanah kota dari pesan yang sama dikerjakan di thread lain; perilaku warga menganggur di `claude/project-thread-8da2br`.

Rancangan:
- Satu jenis bangunan, 3 x 3 petak dan berpagar: petak tanaman, dan kandang kecil di sisi pintunya. Tanaman dan hewannya berganti tiap zaman (ayam, domba, kerbau), jadi terlihat berkembang.
- Laju panen dan isinya naik sendiri begitu kerajaannya naik zaman, tanpa membangun ulang.
- Kelebihan Mataram, Bali, Umalulu, Kutai, dan Ternate serta bonus sungai meluap berlaku untuk Ladang, dengan angka yang dihitung ulang.
- Simpanan lama tetap terbuka: kelima bangunan lama dibaca sebagai Ladang. Server tidak berubah.

- [ ] Logika di `inti/`: bangunan, hasil tiap zaman, hewan, musim, bot
- [ ] Kelebihan kerajaan diseimbangkan lagi
- [ ] Simpanan lama dibuka sebagai Ladang, uji
- [ ] Gambar Ladang tiga zaman dan tampilannya
- [ ] Menu bangun, "Cara bermain", petunjuk, README, dan situs dua bahasa; catatan rilis
- [ ] Dipotret lewat Robolectric, tegak dan mendatar
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

## Disetujui digabung (PR #32): warga menganggur, jumlah pengumpul, dan pilihannya di Pengaturan (permintaan pemilik 2026-12-29 22:23)
**Cabang:** `claude/project-thread-8da2br`, dari `main`. Mode bangun, garis tepi objek terpilih, dan ide unit baru dikerjakan di thread lain.

Rancangan:
- Tiap warga mengingat pekerjaan mengumpulkan atau menggarap yang terakhir. Hanya untuk kerajaan yang dimainkan orang; bot tetap mengatur warganya sendiri.
- Pilihannya milik tiap pemain dan tersimpan di HP-nya, tetapi dikirim ke room sebagai perintah, karena memengaruhi hitungan permainan: semua HP harus mengetahuinya. Server tidak berubah.
- Sumber daya prioritas = yang persediaannya paling sedikit dibanding kebutuhannya, dengan menghitung yang sudah mengumpulkannya, supaya beberapa warga sekaligus tidak menyerbu satu jenis. Hitungannya `(persediaan + 25 × pengumpul) / bobot`, yang terkecil lebih dulu; bobot kayu 3, makanan 3, emas 2 di zaman Wanua lalu 3, batu 1.
- Urutan sesudah membangun (jeda 5 detik): bangunan lain yang belum jadi, pekerjaan lamanya, jenis yang sama di sekitarnya, jenis lain di sekitarnya (15 petak), lalu sumber daya prioritas. Sesudah semenit menganggur di siang hari urutannya sama, ditambah memperbaiki bangunan yang rusak.
- Sumber prioritas dicari sampai 60 petak dari candi, hanya di tempat yang sudah pernah dilihat, supaya warga tidak membocorkan isi kabut.
- Bila pilihannya mati, warga diam menunggu perintah. Yang baru selesai membangun tetap kembali ke pekerjaan lamanya, karena itu meneruskan perintah pemain, bukan mencari kerja sendiri.

- [x] Kembali ke pekerjaan sebelumnya sesudah membangun, dan muatan disetor sebelum berganti jenis
- [x] Menganggur semenit: sumber di sekitarnya, lalu sumber daya prioritas di kota
- [x] Jumlah pengumpul tiap sumber daya di bar atas
- [x] Pilihan di Pengaturan, berlaku juga di room, ikut tersimpan
- [x] Uji, layar "Cara bermain", catatan rilis dua bahasa
- [x] Dipotret lewat Robolectric, tegak dan mendatar
- [x] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

## Disetujui digabung (PR #33, lewat PR #32): mode bangun dan objek terpilih lebih jelas (permintaan pemilik 2026-12-29 22:23)
**Cabang:** `claude/project-thread-u2j1or`, dari `main`. Perilaku warga menganggur, indikator pekerja, dan pengaturannya dari pesan yang sama dikerjakan di cabang lain yang juga mengubah `TampilanWilayah.kt`, jadi gambar dan hitungan baru di sini ditaruh di berkas sendiri.

Rancangan:
- Arti warnanya tetap: hijau bisa menjadi tengah bangunan, jadi mengetuk hijau selalu sah. Yang ditandai seluruh tanah kota (di dalam garis emas), untuk semua bangunan termasuk pagar, menara, dermaga, dan saat memindahkan.
- Ceklis di kanan dan silang di kiri bangunan, ikut bergerak bersamanya, dan tetap di dalam layar bila bangunannya di tepi. Pagar: di kedua sisi garis yang ditarik.
- Garis tepi mengikuti bentuk gambarnya: emas untuk milik sendiri dan alam, merah untuk musuh, biru untuk sekutu. Yang terpilih terus bergaris tepi; yang hanya diketuk (pohon, tambang, lawan, hewan) beberapa detik.
- Hanya tampilan: simpanan, room, dan server tidak berubah.

- [x] Hijau dan merah di seluruh area bangun, uji
- [x] Tombol ceklis dan silang di samping bangunan, uji
- [x] Garis tepi pada yang dipilih dan diketuk, uji
- [x] Panduan, petunjuk, README, dan situs dua bahasa; catatan rilis
- [x] Dipotret lewat Robolectric, tegak dan mendatar
- [x] APK dirakit di PR
- [ ] Digabung ke `main`
- [ ] Dicoba di HP

## Sedang dikerjakan: unit baru Paket 1 (permintaan pemilik 2026-12-29 22:23, dipilih 22:44)
**Cabang:** `claude/project-thread-orsz11`, dari `main`. Pemilik memilih ketiga paket di `RANCANGAN.md` ("Usulan unit baru") secara berurutan; Paket 2 dan 3 menunggu Paket 1 dicoba di HP. Cabang `claude/project-thread-8da2br` (warga menganggur) dan `claude/project-thread-u2j1or` (mode bangun) juga mengubah `TampilanWilayah.kt` dan `Permainan.kt`, jadi `main` disatukan lagi sebelum digabung.

- [x] Sepuluh usulan dalam tiga paket; kuda, tameng, dan bedil dicoba dalam simulasi di salinan kode
- [ ] Penunggang kuda dan Kandang Kuda, uji
- [ ] Pembawa tameng, uji
- [ ] Juru api: bangunan terbakar, padam, dan pengaruh musim, uji
- [ ] Cetbang darat: dipasang, jarak terdekat, ledakan, uji
- [ ] Keseimbangan lewat simulasi
- [ ] Komputer memakai dan menghadapi keempatnya
- [ ] Simpanan dan room
- [ ] Gambar tanpa wajah, bunyi tanpa musik
- [ ] Tampilan, panduan, README dan situs dua bahasa, catatan rilis
- [ ] Dipotret lewat Robolectric, tegak dan mendatar
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

## Selesai, menunggu dicoba di HP: tampilan tetap pas saat HP diputar (permintaan pemilik 2026-12-29 20:28)
**Cabang:** `claude/project-thread-fea60l`, dari `main`. Hanya `app/`; tidak bersinggungan dengan halaman "Dukung Kedatuan" (PR #29), yang hanya mengubah situs.

Ukurannya: tampilan yang diputar saat terbuka harus sama dengan yang ditutup lalu dibuka ulang. Itu diperiksa untuk setiap panel dan layar, tegak ke mendatar dan sebaliknya.

- [x] Alat uji yang membandingkan "diputar" dengan "dibuka ulang"
- [x] Panel (menu, Pengaturan, Statistik, rincian peta, obrolan, dan lainnya)
- [x] Layar penuh (awal, sebelum bermain, peta, editor, room, permainan, layar akhir)
- [x] Layar yang sedang tidak tampak saat HP diputar, lalu dibuka lagi
- [x] Catatan rilis dua bahasa
- [x] APK dirakit di PR (PR #31)
- [x] Digabung ke `main` atas persetujuan pemilik (21:03 WIB), build 323
- [ ] Dicoba di HP

## Selesai (PR #29 dan #30): halaman "Dukung Kedatuan" dan tombol Sponsor (permintaan pemilik 2026-12-29 20:20)
**Cabang:** `claude/project-thread-gbzlzb`. Hanya situs, README, dan `.github/FUNDING.yml`; game tidak berubah.

Rancangan: `FUNDING.yml` hanya menerima akun layanan donasi atau tautan, jadi isinya tautan ke halaman di situs. Rekeningnya hanya ditulis di halaman itu, tidak di catatan ini. Nomor kartu Mastercard atau Visa tidak pernah ditulis di mana pun.

- [x] `situs/dukung.html` dan `situs/support.html`: rekening, tombol salin, cara mengirim, dan peringatan penipuan
- [x] Keterangan: bila OCBC NISP Syariah tidak ditemukan, pilih bank OCBC (permintaan pemilik 20:30; nomor rekeningnya sudah ia benarkan, dan 20:31 ia meminta PR ini digabung)
- [x] `.github/FUNDING.yml` mengarah ke halaman itu
- [x] Tautan dari kaki situs dan README, dalam kedua bahasa
- [x] Uji: kedua halaman sama isinya, rekeningnya sama, dan tautan `FUNDING.yml` menuju berkas yang ada
- [x] Diperiksa di ukuran HP dan komputer
- [x] Digabung ke `main` atas permintaan pemilik (20:31); kedua halaman di situs sama persis dengan di `main`
- [x] Tombol Sponsor tampak di GitHub (dilihat pemilik, 20:38)
- [x] Keterangan Mastercard (permintaan pemilik 20:38): pemilik memilih "Cara kirim dengan Mastercard" (20:39), yaitu lewat layanan kiriman uang yang menerima kartu dan mengirim ke rekening bank di Indonesia. Mastercard di rekeningnya sendiri adalah kartu debit untuk belanja, jadi halamannya menyebut bahwa kartu tidak diterima langsung

## Di `main` (PR #27, build 316), menunggu dicoba di HP: tombol layar "Cara bermain" terpotong saat tegak (permintaan pemilik 2026-12-29 19:22)
**Cabang:** `claude/project-thread-fea60l`, sudah memuat bahasa Inggris (PR #28). Hanya `Panel.kt` dan deret tombol di `PanelPanduan.kt`; tidak ada teks layar baru.

Penyebab: tinggi panelnya dihitung dari tinggi layar penuh, padahal saat HP tegak sistem menaruh jendelanya di bawah lubang kamera. Bagian bawahnya, tempat tombolnya, jadi keluar layar. Saat mendatar lubang kamera ada di samping, jadi tidak terasa.

- [x] Tinggi panel mengikuti ruang yang diberikan sistem, juga bila bilah tombol HP tampak
- [x] Ukurannya dihitung lagi bila HP diputar saat panelnya terbuka (dulu tombolnya ikut keluar layar)
- [x] Di layar sempit (360 dp) tulisan "Sebelumnya" mengecil, tidak lagi pecah dua baris
- [x] Diperiksa lewat Robolectric, tegak dan mendatar, di ukuran HP pemilik dan HP kecil
- [x] Disatukan dengan bahasa Inggris: catatan rilis dua bahasa, dan tombolnya diperiksa dalam kedua bahasa
- [x] Layar lain dengan panel yang sama diperiksa: Pengaturan dan Statistik pas saat dibuka
- [x] APK dirakit di PR
- [x] Digabung ke `main` atas pilihan pemilik (20:03, "Bersama bahasa Inggris"); rilis `uji` diperiksa
- [ ] Dicoba di HP

Ditemukan, belum diperbaiki (sudah begitu sebelumnya): Statistik yang dibuka saat mendatar lalu HP diputar tegak terpotong di kanan, karena dua kolomnya tidak disusun ulang. Di HP kecil (640 dp) yang mendatar, Statistik juga terpotong sedikit di kanan.

## Selesai: melepas repositori dari jaringan fork (permintaan pemilik 2026-12-29 18:57)
**Cabang:** `claude/project-thread-3iwv98`, hanya catatan. Dilepas sesudah PR #25 dan bahasa Inggris masuk `main`, karena tidak bisa dibatalkan. Cadangan dan alatnya di berkas proyek, `cadangan-kedatuan/` (cara pakainya di `BACA.md` di sana).

Yang ditemukan:
- Tombol **Leave fork network** menghapus semua PR, komentar, wiki, dan bintang (dokumentasi GitHub). Nasib rilis, rahasia, Pages, dan nomor run tidak didokumentasikan.
- **GitHub Support** pernah melepas repositori lain dengan PR, komentar, rilis beserta berkasnya, dan bintang tetap utuh ([KuchiSofts/thoron#306](https://github.com/KuchiSofts/thoron/pull/306), 2026-12-28). Ini satu contoh, bukan jaminan.
- **Bahaya:** nomor build = 200 + nomor run Actions. Kalau nomor run mulai lagi dari 1, build baru lebih kecil daripada yang terpasang dan pembaruan tidak bisa dipasang. Jadi sesudah dilepas, jangan menggabungkan apa pun ke `main` sampai nomor itu diperiksa.
- PR #48 di `bhinneka45` sudah digabung pemiliknya (2026-12-29 04:38), jadi tidak terpengaruh.

- [x] Skrip cadangan (git, rilis dan APK, PR, pengaturan) dan pemeriksanya, dicoba: 67 ref dan 24 berkas rilis cocok
- [x] Pemilik memilih **tombol Leave fork network** (19:07), sesudah diberi tahu bahwa PR, komentar, dan bintang hilang permanen
- [x] Cadangan akhir dibuat sesudah PR #24 sampai #28 di `main` (build 316), langsung sesudah commit catatan ini. **Sejak ini jangan mendorong apa pun ke `main` sampai pemeriksaan di bawah selesai**
- [x] Dilepas oleh pemilik lewat tombol (20:18)
- [x] Diperiksa: `fork: false` dan ID repositori tetap. Tidak ada yang hilang: 73 ref, 28 PR beserta isinya, 23 rilis dengan 29 berkas, dan 2 bintang sama dengan cadangan. Situs, tombol pembaruan, dan alihan alamat lama hidup; Pages diterbitkan ulang dengan berhasil; nomor run Actions berlanjut (117)
- [x] Rahasia kunci rilis masih terpasang: build manual 317 di cabang ini (tidak menerbitkan rilis) lulus dan sidik jari kuncinya sama dengan build 316
- [x] `main` boleh diubah lagi
- [x] `AGENTS.md` diperbarui (tidak lagi berupa fork)

## Di `main` (PR #28, build 314), menunggu dicoba di HP: pilihan bahasa Inggris (permintaan pemilik 2026-12-29 18:42)
**Cabang:** `claude/project-thread-46ln1f`, sudah berisi `main` dengan PR #25 dan #26. Pemilik menyetujui urutannya: bahasa Inggris terbit dulu, baru repositori dicadangkan dan dilepas dari fork (18:57).

Rancangan:
- Kedua bahasa ditulis berdampingan di kodenya: `dwi("Kayu", "Wood")`, jadi teks baru selalu diisi dua bahasa sekaligus.
- Bahasa adalah pilihan tiap HP. Tidak ikut ke simpanan, sidik jari permainan, atau pesan room, jadi pemain berbahasa berbeda bisa main bersama dan modul server tidak berubah.
- Suara orang tetap berbahasa Indonesia. Nama kerajaan, tempat, dan satuan khas tetap memakai nama aslinya.

- [x] Pilihan bahasa di Pengaturan, diingat HP, langsung berlaku
- [x] Teks `inti/`: bangunan, satuan, alasan, kerajaan, tuah, panduan, petunjuk, pesan room
- [x] Teks `app/`: semua layar, tombol, dan pemberitahuan
- [x] Uji yang menagih terjemahan untuk setiap teks baru
- [x] Nama pemilik di teks asal-usul: Az-Har Muhamad Nayif (yourbestregard), di game, README, dan situs (permintaan pemilik 18:48)
- [x] Dipotret lewat Robolectric, tegak dan mendatar
- [x] README dan situs tersedia dalam bahasa Inggris juga (permintaan pemilik 18:46), catatan rilis, `AGENTS.md`
- [x] Foto, video, dan animasi permainan berbahasa Inggris untuk README dan situs Inggris
- [x] APK dirakit di PR #28
- [x] Digabung ke `main` (2026-12-29 19:43) sesuai urutan yang disetujui pemilik (18:57); rilis `uji` beserta `perubahan_en.txt`, sertifikat APK, arsip `build-314`, dan `situs/en.html` diperiksa
- [ ] Dicoba di HP

## Di `main` (PR #26, build 308), menunggu dicoba di HP: tombol Peta sekali tekan (permintaan pemilik 2026-12-29 18:44)
**Cabang:** `claude/project-thread-k83g6j`, dari `main`. Hanya `TampilanWilayah` dan `PetaBesar`; tidak ada teks layar baru, jadi tidak mengganggu cabang bahasa Inggris dan PR #25.

Penyebab: petanya dibuka saat jari menyentuh tombol, lalu saat jari diangkat, angkatan itu dibaca sebagai ketukan di dalam peta dan menutupnya lagi.

- [x] Tombol Peta terbuka saat jari diangkat, seperti tombol lain
- [x] Peta ditutup dengan tombol "Tutup" (atau tombol kembali HP); ketukan di tempat kosong tidak lagi menutupnya. Mengetuk tempat di peta atau nama kerajaan tetap membawa pemain ke sana
- [x] Diperiksa lewat Robolectric, tegak dan mendatar
- [x] APK dirakit di PR, digabung ke `main` atas persetujuan pemilik (2026-12-29 18:57); rilis `uji` diperiksa
- [ ] Dicoba di HP

## Di `main` (PR #25, build 310), menunggu dicoba di HP: cheat diperbarui (permintaan pemilik 2026-12-29 18:09)
**Cabang:** `claude/project-thread-s77vww`. Cheat tetap hanya untuk main sendiri, tidak di room. Bersinggungan dengan `claude/project-thread-kp3dq5` (tanpa musik) hanya di layar Pengaturan. `Keadaan.VERSI` naik menjadi 16; simpanan lama tetap terbuka.

- [x] Kata sandi `yourbestregard`, papan ketiknya huruf, cukup diketik sekali selama game terbuka
- [x] Tombol "Tambah unit" dihapus
- [x] Tetap ada: sumber daya tak terbatas, bangun gratis
- [x] Baru dari permintaan: bangun instan, latih instan
- [x] Baru dari ide Claude: zaman dan tempaan instan, batas penduduk dilonggarkan, buka seluruh peta, kebal, tuah selalu siap, tombol pulihkan semua
- [x] Ikut tersimpan bersama permainannya, simpanan lama tetap terbuka, uji
- [x] Dipotret lewat Robolectric, catatan rilis
- [x] Cabang tanpa musik disatukan ke sini supaya terbit sekali (pilihan pemilik 2026-12-29 18:19)
- [x] APK dirakit di PR #25
- [x] Digabung ke `main`: sempat ditunda pemilik (2026-12-29 18:42), lalu ia menyetujui urutan "terbitkan dulu cheat, game tanpa musik, tombol peta, dan bahasa Inggris" (18:57)
- [ ] Dicoba di HP

## Di `main` (PR #24 lewat PR #25, build 310), menunggu dicoba di HP: game tanpa musik (permintaan pemilik 2026-12-29 18:05)
**Cabang:** `claude/project-thread-kp3dq5`. Suara selain musik tetap ada. Musik di video situs sudah dihapus terpisah lewat PR #23.

- [x] Musik latar dihapus: dua berkas lagunya, pemutarnya, dan pilihan "Musik latar" di bagian audio
- [x] Nada pendek yang dimainkan alat musik diganti bunyi yang bukan musik, sesuai pilihan pemilik (18:07): menang, kalah, zaman baru, bangunan dan pasukan jadi, diserang di Sriwijaya, tuah siap, tuah dilepas, perisai, pemulihan, mantra dukun dan lepasnya, menyusup, dan kemarau tiba
- [x] Bagian musik di `tools/buat_suara.py` dihapus
- [x] Aturan tanpa musik masuk `AGENTS.md` dan `CLAUDE.md`; README, situs, `ASET.md`, `RANCANGAN.md`, catatan rilis
- [x] Dicoba lewat Robolectric: Pengaturan tegak dan mendatar, dan semua kejadian punya bunyi di kedua rumpun
- [x] APK dirakit di PR #25
- [x] Digabung ke `main` bersama cheat baru (`claude/project-thread-s77vww`), pilihan pemilik 2026-12-29 18:19, supaya cukup sekali memperbarui
- [ ] Dicoba di HP, terutama apakah sorak dan bunyi barunya enak didengar (dibuat tanpa bisa didengarkan)

## Di `main` (PR #23), selesai: visual gameplay untuk README dan situs (permintaan pemilik 2026-12-29 17:25)
**Cabang:** `claude/project-thread-kqg37n`. Semuanya direkam dari aplikasi asli (build sesudah PR #22, jadi tanpa wajah), bukan gambar rekaan. Hanya `README.md` dan `situs/` yang berubah; kode game tidak disentuh.

- [x] Adegan dari permainan asli: kota siang dan malam, pertempuran, laut, tuah candi, peta, layar tegak dan mendatar. Kotanya tumbuh sendiri selama sekitar 21 menit permainan; barisan di pertempuran, laut, dan tuah ditambahkan supaya ramai
- [x] Video 29 detik untuk situs (`kedatuan.mp4`, 5,3 MB, tanpa musik atas permintaan pemilik 2026-12-29 18:05, baru diunduh saat terlihat) dan animasi 13 detik untuk README (`cuplikan.webp`, 3,4 MB)
- [x] Bagian "Cuplikan" di README dan situs, serta gambar pratinjau saat tautan situs dibagikan (`pratinjau.jpg`, 1280 × 640, juga cocok untuk *Social preview* GitHub)
- [x] Situs diperiksa di lebar 1280 dan 390 piksel: semua gambar termuat, video berputar saat terlihat dan berhenti saat ditinggalkan
- [x] PR #23 dibuka
- [x] Digabung ke `main` atas pilihan pemilik (2026-12-29 18:13); situs dan README yang terbit sudah diperiksa

## Di `main` (PR #22, build 297), menunggu dicoba di HP: semua karakter tanpa wajah (permintaan pemilik 2026-12-29 13:56)
**Cabang:** `claude/project-thread-anfn1s`. Prinsip pemilik: makhluk hidup tidak digambar utuh. Yang dihilangkan: mata, alis, hidung, mulut, dan kumis, pada orang maupun hewan (hewan adalah tafsiran Claude dari "makhluk hidup"). Yang tetap: bentuk kepala, rambut, janggut, tutup kepala, dan ciri jenis hewannya (belalai, gading, tanduk, telinga, moncong, paruh), supaya tiap satuan dan arah hadapnya masih mudah dikenali.

- [x] Skrip gambar: warga, perempuan, anak, prajurit dan satuan lain, satuan khas, datu, telik sandi, dukun, tabib
- [x] Skrip gambar: ternak, gajah, kuda, rusa, harimau, anjing, ikan
- [x] Benda yang bermata: haluan kapal, kepala balok pendobrak, tongkat dukun, lambang tuah, kancing kekang kuda
- [x] Tanda samaran telik sandi yang digambar game (`LukisSandi`)
- [x] Semua gambar dibuat ulang; hanya berkas yang berubah yang diganti
- [x] Gambar di situs
- [x] Aturan ini masuk `AGENTS.md`, catatan rilis
- [x] Diperiksa di tampilan game lewat Robolectric
- [x] APK dirakit di PR, digabung ke `main` atas pilihan pemilik (2026-12-29 17:16)
- [ ] Dicoba di HP

## Di `main` (PR #21, build 295): package name `id.kedatuan.game` (permintaan pemilik 2026-12-29 12:57, dipilih 13:05)
**Cabang:** `claude/project-thread-szxhhv`. Yang diganti hanya `applicationId`; `namespace` dan paket kode `id.aon.*` tidak terlihat pemain dan tetap. Belum ada aplikasi bernama itu di Play Store (diperiksa 2026-12-29).

- [x] `applicationId` diganti, beserta ujinya
- [x] Pemain build 293 ke bawah diberi tahu lewat tombol pembaruannya bahwa ini aplikasi baru: `catatan.txt` di rilis `uji` selalu diawali pemberitahuan itu, dan aplikasi baru membaca `perubahan.txt`
- [x] README, situs, catatan rilis, dan `AGENTS.md`
- [x] Digabung ke `main` atas pilihan pemilik (2026-12-29 13:10); rilis `uji` diperiksa: package name, kunci tanda tangan, dan kedua berkas catatannya benar
- [ ] Dicoba di HP

## Di `main` (PR #19, build 288), sebagian sudah dicoba pemilik di HP: tahap 28, editor peta dan peta komunitas (permintaan pemilik 2026-12-28 18:14)
**Cabang:** `claude/project-thread-wp5avb`, PR #19, dari `main` sesudah PR #15 dan **sudah berisi cabang PR #17 dan PR #18**. Urutan menggabungkan: PR #17, PR #18, lalu PR #19, supaya ketiganya terbit bersama. Berjalan bersamaan dengan tahap 27 (unit baru), tim dan diplomasi, dan usulan tampilan. Menyentuh `Peta`, `Susunan`, `Persiapan`, `Simpanan`, `jaringan/`, `server/`, layar sebelum bermain, dan layar room. `Keadaan.VERSI` tidak dinaikkan: petanya ditulis di kepala simpanan.

Rancangan:
- Peta buatan (`PetaBuatan`) = medan tiap petak, endapan, kampung, dan 2 sampai 16 titik muncul yang umum. Isinya ditulis ringkas menjadi satu teks, sama di HP, simpanan, dan server.
- Standar minimum diperiksa di HP dan di server: ukuran, jarak antar titik, tanah lapang di titik, kayu, makanan, emas, dan batu di sekitar tiap titik, dan semua titik bisa saling didatangi lewat darat atau laut. Editor punya tombol untuk melengkapi yang kurang.
- Server menyimpan peta sebagai berkas dan langsung menyiarkannya; pembuatnya bisa memperbarui dan menghapus miliknya. Peta yang pernah diunduh tersimpan di HP dan bisa dimainkan tanpa internet. **Modul server berubah dan harus dipasang ulang di Altare.**
- Di peta selain Nusantara tiap pemain memilih titik munculnya sendiri; titik bot boleh diatur, dan yang belum diatur diisi sendiri.

- [x] 28a `inti/`: `PetaBuatan`, pemeriksa, pelengkap, pembangkit, titik muncul di susunan permainan, simpanan, uji
- [x] 28b Beberapa peta bawaan buatan Claude, terinspirasi gaya peta Age of Empires 2, diuji dengan bot
- [x] 28c Server dan jaringan: menyimpan, mendaftar, mengunduh, memperbarui, dan menghapus peta; peta dan titik di room; uji
- [x] 28d Layar editor: kuas, cermin, urungkan, periksa, coba main, simpan, kirim
- [x] 28e Memilih peta dan titik muncul di main sendiri dan di room
- [x] 28f Panduan, README, situs, catatan rilis; dipotret lewat Robolectric, portrait dan landscape
- [x] 28g Disatukan dengan tahap 27 dan 29: tim dan titik muncul dipilih bersama, diingat, dan disimpan; 516 uji lulus
- [x] APK gabungan dirakit di PR #19 (85 MB), bersama tahap 27 dan 29
- [x] Disatukan sekali lagi sesudah unit tabib (27e) selesai di PR #18; 526 uji lulus
- [x] APK dengan unit tabib dirakit di PR #19 (86 MB)
- [x] Digabung atas izin pemilik (2026-12-29 12:22), bersama tahap 27 dan 29; terbit sekali sebagai build 288
- [x] Modul server baru dipasang pemilik di Altare (2026-12-29 12:36; `/health` memuat `"peta":0`, berkasnya sama persis dengan `server/nusantara`). Peta pertama dari HP sudah tersimpan (`"peta":1`)
- [x] Dicoba di HP oleh pemilik (laporan 2026-12-29 12:51): membuat peta, mengirimnya, dan melihatnya di tab Komunitas berhasil
- [ ] Dicoba di HP: room dengan peta komunitas memakai dua HP

## Di `main` (PR #17, build 288), menunggu dicoba di HP: tahap 29, tim, perdamaian, dan statistik (permintaan pemilik 2026-12-28 18:14)
**Cabang:** `claude/project-thread-morqr2`, dari `main` sesudah PR #15. Berjalan bersamaan dengan unit baru (tahap 27), peta komunitas, dan usulan tampilan; yang bersinggungan: layar sebelum bermain dan layar room, `Susunan`/`Persiapan`, `Keadaan` (versi simpanan), `Perintah`, `Komputer`.

Rancangan:
- Sebelum mulai, tiap kerajaan **Netral** (sendiri, melawan semua) atau di **Tim A sampai H**. Yang setim tidak saling menyerang, saling membuka gerbang, berbagi pandangan, dan menang bersama.
- Pilihan **Boleh berganti tim** (bawaannya mati). Bila menyala: damai diajukan satu pihak dan berlaku sesudah pihak lain setuju; bermusuhan cukup dinyatakan satu pihak dan berlaku 30 detik kemudian, supaya pasukan di dalam kota sahabat tidak menyerang tiba-tiba.
- Bot ikut mengajukan, menerima, dan menolak damai menurut keadaannya, tetapi tidak mau berdamai dengan lawan terakhirnya.
- Di room, tim diatur pemilik room lewat pilihan permainan yang sudah diteruskan server, jadi modul server di Altare tidak perlu dipasang ulang.
- [x] 29a `inti/`: tim, hubungan antar kerajaan, kemenangan bersama, damai dan bermusuhan, simpanan, uji
- [x] 29b Komputer: membela sekutu, tidak mengincarnya, dan memutuskan damai
- [x] 29c Memilih tim di main sendiri dan di room
- [x] 29d Tombol dan layar statistik, tawaran damai di layar, layar akhir per tim
- [x] 29e Panduan, README, situs, catatan rilis; dipotret lewat Robolectric, portrait dan landscape
- [x] APK dirakit di PR #17 (84 MB), 454 uji lulus. Pemilik memilih menunggu unit baru (tahap 27) dan editor peta (tahap 28), lalu ketiganya terbit bersama (2026-12-28 19:00)
- [ ] Dicoba di HP

## Selesai, menunggu dicoba di HP: tahap 27, telik sandi, anjing penjaga, dukun, dan tabib (permintaan pemilik 2026-12-28 18:14)
**Cabang:** `claude/project-thread-livhfg`, PR #18, dari `main` sesudah PR #15 dan **sudah berisi cabang tim dan perdamaian (PR #17)**. Urutan menggabungkan: PR #17, PR #18, lalu editor peta (tahap 28), supaya ketiganya terbit bersama. Simpanan versi 15.

- [x] 27a `inti/`: aturan telik sandi (menyamar, menyusup), anjing penjaga (mencium, menerkam, paling banyak 5), dukun (merapal, mengendalikan satu orang), penangkalnya, simpanan, uji
- [x] 27b Komputer memakai dan melawan ketiganya menurut tingkatnya; angka diseimbangkan lewat simulasi
- [x] 27c Gambar, bunyi, tampilan (samaran, garis sihir, pemberitahuan), panduan, README, catatan rilis; dipotret lewat Robolectric, portrait dan landscape
- [x] 27d Disatukan dengan tahap 29: sekutu mengenali telik sandi, tidak bisa disusupi atau disihir, dan berbagi penciuman anjing serta hasil mengintip; 498 uji lulus
- [x] 27e **Tabib** (permintaan pemilik 2026-12-29 05:30), dilatih di balai tabib, paling banyak 3, tidak bisa menyerang:
  - orang sendiri sejauh 4 petak darinya kebal dari mantra dukun, juga jauh dari kota
  - selama ia berhenti, yang terluka di sekitarnya pulih sesudah pertempuran reda, lebih lambat daripada di balai tabib
  - berdiri beberapa detik di dekat orang sendiri yang dikendalikan dukun membebaskannya
  - bot melatih dan memakainya; angkanya diseimbangkan lewat simulasi supaya dukun tetap berguna
  - gambar, tampilan, panduan, README, situs, catatan rilis; dipotret lewat Robolectric, portrait dan landscape; 508 uji lulus
- [x] Digabung ke `main` lewat PR #18 (2026-12-29 12:25), bersama tahap 28 dan 29; terbit sebagai build 288
- [ ] Dicoba di HP

## Di `main` (PR 16, build 291), sudah dicoba pemilik di HP: tahap 30, gaya Lontar (dipilih pemilik 2026-12-28 18:45)
**Cabang:** `claude/project-thread-szxhhv`, di PR 16 bersama nama dan ikon baru; pemilik memilih menunggu gaya ini selesai sebelum PR-nya digabung (19:03). Contohnya di kanvas usulan (tautannya di bagian berikut) dan `/mnt/project-files/usulan-gaya/gaya-lontar.jpg`. Tahap 27, 28, dan 29 dikerjakan thread lain; layar barunya ikut berganti rupa sendiri selama memakai `Gaya`, `Perabot`, dan `Panel`.

**2026-12-29 05:31:** pemilik memilih PR 16 (nama, ikon, dan gaya Lontar) digabung paling akhir, sesudah PR 17, 18 (termasuk Tabib), dan 19. Isinya sudah selesai di cabangnya; sekarang cabang itu digabungkan dengan `claude/project-thread-wp5avb` (sudah berisi PR 17 dan 18) dan semua layar barunya disesuaikan di sana, jadi cabang lain tidak perlu mengubah warnanya sendiri.

- [x] Ikon baru, terbit bersama nama baru
- [x] 30a Dasar bersama: warna di `Gaya`, ubin daun lontar, huruf Yatra One dan Mukta (OFL, catat di `ASET.md`), `Perabot`, `Panel`, dan semua dialog
- [x] 30b Layar awal, persiapan, dan main bersama
- [x] 30c Layar permainan (`Hud`, `Minimap`, kartu, regu), tegak dan mendatar
- [x] 30d Warna tanah, laut, jalan, dan pohon (dibakar ke gambarnya oleh `tools/buat_gambar.py tanah`)
- [x] 30e Situs, panduan, foto lewat Robolectric, dan beban gambarnya
- [x] APK dirakit di PR 16
- [x] Kode PR #17, #18 (sampai `e3717745`), dan #19 sudah disatukan ke cabang ini, dan semua layar barunya memakai gaya Lontar: pilihan peta dan titik muncul, tim, statistik dan damai, room, editor peta, serta tanda telik sandi, anjing penjaga, dan dukun. `Gaya.EMAS`, `Gaya.DASAR`, dan `sudut` pada `Gaya.panel` dan `Perabot.latar` sengaja tidak ada lagi, supaya layar yang belum disesuaikan gagal dirakit dan tidak terbit dengan tulisan yang tidak terbaca
- [x] Unit Tabib (tahap 27e, PR #18 `827ea6e9`) disatukan dan disesuaikan
- [x] Digabung ke `main` lewat PR 16 (2026-12-29 12:34) dan terbit sebagai build 291, paling akhir sesudah PR #17, #18, dan #19 sesuai pilihan pemilik (05:31)
- [x] Dicoba pemilik di HP, build 291 (2026-12-29 12:55): "lancar saat zoom out, tulisan nyaman dibaca"

## Usulan gaya tampilan dan nama baru (permintaan pemilik 2026-12-28 18:14)
**Cabang:** `claude/project-thread-szxhhv`. Nama sudah dipilih pemilik (2026-12-28 18:43): **Kedatuan**. Gaya sudah dipilih (18:45): **Lontar**, dikerjakan sebagai tahap 30 di bawah. Ikon sudah dipilih (18:50): **jung dan matahari** di daun lontar.

Kanvas contohnya: https://claude.ai/artifact/WhE5rZxeadyypxjuSyjFB6 (pribadi, milik pemilik).

- [x] Tiga arah gaya beserta gambar contoh, portrait dan landscape, digambar dari sprite game sendiri:
  - **Songket** (disarankan): kain tenun bertepi pucuk rebung, warnanya mengikuti kerajaan pemain
  - **Andesit**: batu candi dan perunggu, panel samping saat mendatar seperti Red Alert 2
  - **Lontar**: bilah lontar terang bertulisan tinta, paling sedikit menutupi peta
- [x] Nama baru, dicari dulu di Play, App Store, dan Steam: **Kedatuan** (disarankan), **Wanua**, **Panji Nusantara**. Ditolak: Dwipantara (sudah ada "Dwipantara: Strategi Kerajaan" di Play). Merek terdaftar (DJKI) belum diperiksa
- [x] Ikon game baru untuk tiap gaya (permintaan tambahan 2026-12-28 18:18): candi benang emas (Songket), Kala (Andesit), jung dan matahari (Lontar)
- [x] Pilihan nama dan gaya dicatat, lalu disusun rencana pengerjaannya. Batas kinerjanya: warna dunia dibakar ke sprite dan lapisan tanah, panel memakai ubin kecil; tanpa kabur (blur), gradien tiap bingkai, atau lapisan tembus pandang selayar penuh. Belum diukur di HP
- [x] Ganti nama menjadi Kedatuan di game (`strings.xml`, layar awal), README, situs, server, judul rilis, dan panduan AI
  - Tidak diganti: paket kode `id.aon.*` dan berkas simpanan (`applicationId` semula ikut dipertahankan, lalu diganti atas permintaan pemilik 2026-12-29); "Zaman Kedatuan" di dalam game
  - [x] Berkas APK menjadi `Kedatuan.apk` (diizinkan pemilik 2026-12-28 18:52); rilis `uji` juga memuat salinan bernama lama supaya tombol pembaruan di build 288 ke bawah tetap jalan
  - [x] Alamat repositori diganti (diizinkan pemilik 2026-12-28 18:52), **sesudah tahap 27, 28, dan 29 digabung** supaya cabang yang sedang dikerjakan tidak kehilangan akses. Pemilik sudah mengganti namanya menjadi `Kedatuan` (2026-12-29 12:55); tautan di `Pengaturan.kt`, README, `situs/`, dan `AGENTS.md` sudah diganti. GitHub mengalihkan tautan lama ke yang baru, kecuali alamat situs (`github.io`)
- [x] Teks asal-usul ini dipasang di README, situs, dan bagian Tentang di Pengaturan layar awal (`Tentang.kt`; disetujui pemilik 2026-12-28 18:24):

> **Asal-usul game ini**
>
> **[Nama baru]** berawal sebagai fork dari **Age of Nusantara** karya [bhinneka45](https://github.com/bhinneka45/Era-of-Nusantara). Dari fondasi itulah game ini tumbuh, dan kami berterima kasih atas karya awalnya.
>
> Seiring banyaknya ide baru, pengembangannya berjalan pesat dan perlahan menempuh arah yang berbeda. Agar keduanya mudah dibedakan dan bebas berkembang dengan ciri masing-masing, game ini kini memakai nama sendiri.
>
> **[Nama baru]** dikembangkan secara terpisah oleh Az-Har. Untuk versi aslinya, silakan kunjungi repositori bhinneka45.

## Di `main` (PR #15, build 264), menunggu dicoba di HP: tahap 22-26, kampung sampai tuah candi (permintaan pemilik 2026-12-28 05:09)
**Cabang:** `claude/project-thread-c1opn1`, dari `main` sesudah PR #14. Pemilik meminta semuanya dikerjakan berurutan, jadi tidak berhenti di antara tahap. Digabung atas pilihan pemilik (2026-12-28 12:54). Rancangan: `RANCANGAN.md`.

- [x] 22 Kampung merdeka: direbut dengan pasukan atau dirangkul dengan upeti, memberi hasil terus-menerus; pedagang ke kampung bersahabat, darat dan laut
  - [x] `inti/`: 52 kampung, penguasaan, upeti, berkah, pedagang dan kapal dagang, bot (`Kampung`, `Perantau`), simpanan versi 13, uji
  - [x] Gambar (`tools/gambar_kampung.py`), tampilan, panduan, README, catatan rilis; dipotret lewat Robolectric, portrait dan landscape
- [x] 23 Tambahan kecil: cukai kapal di selat, padewakang Gowa, bot membangun pagar
  - [x] `inti/`: 29 selat dan kapal saudagar (`Cukai`), padewakang, komputer mendirikan dermaga di selat dan memagari kotanya (`JuruPagar`), simpanan, uji
  - [x] Gambar padewakang dan kapal saudagar, bunyi cukai, tampilan, panduan, README, catatan rilis; dipotret lewat Robolectric, portrait dan landscape
- [x] 24 Kabut perang, berburu rusa, penyergapan dengan obor padam, harimau malam, musim hujan dan kemarau
  - [x] `inti/`: `Kabut` (pandangan tiap kerajaan, obor padam), `Rimba` (rusa dan harimau), `Musim`, komputer berburu dan mengendap di malam hari, simpanan, uji
  - [x] Gambar (`tools/gambar_satwa.py`), hujan, sungai keruh, kabut di layar, minimap, dan peta besar, bunyi, pilihan kabut di main sendiri dan di room (`Pilihan`, `Aturan`), panduan, README, catatan rilis; dipotret lewat Robolectric, portrait dan landscape
  - [x] Modul server baru dipasang pemilik di Altare (2026-12-28 17:24; `/health` memuat `"aturan":true`, berkasnya sama persis dengan `server/nusantara`). Pilihan kabut, datu, dan tuah di room belum dicoba di HP
- [x] 25 Cara menang lain: mode Lindungi Datu, grafik dan gelar di layar akhir
  - [x] `inti/`: `Datu` (semangat, runtuh bila gugur, berlindung), `Riwayat` (catatan, titik kekuatan, `Gelar`), komputer menjaga dan mengincar datu, perang yang berlarut diselesaikan, simpanan, uji
  - [x] Gambar (`tools/gambar_datu.py`), tombol datu, `LayarAkhir`, panduan, README, catatan rilis; dipotret lewat Robolectric, portrait dan landscape
- [x] 26 Tuah candi 21 kerajaan, dengan hitung mundur yang terlihat semua pemain
  - [x] 26a aturan, komputer, simpanan, dan perintahnya (`Tuah.kt`, `JuruTuah.kt`)
  - [x] 26b gambar (`tools/gambar_tuah.py`), bunyi, tombol, cara mengarahkan, hitung mundur, tampilan di medan (`LukisTuah`), panduan, README, catatan rilis; dipotret lewat Robolectric, portrait dan landscape
- [x] Situs diperbarui untuk semua tahap ini (enam kartu fitur baru, lambang tuah di kartu 21 kerajaan, kendali, dan catatan rilis)
- [x] APK dirakit (88 MB) dan digabung atas izin pemilik
- [ ] Dicoba di HP

Tiap tahap: `inti/` beserta uji, bot ikut memakainya, `app/`, panduan, README, situs, catatan rilis, dan pemeriksaan lewat Robolectric. Ditunda atas permintaan pemilik: bangunan keajaiban, musik tiap kerajaan, tiga pusaka, sumpah setia.

## Di `main` (PR #13, build 252), menunggu dicoba di HP: sinkron dengan repositori asal `bhinneka45` (permintaan pemilik 2026-12-28 00:55)
**Cabang:** `claude/project-thread-96rwhu`, dari `main` sesudah PR #11. Menyentuh `Kota`, `Permainan` (bangunan, pekerjaan warga, pegawai istana), `TataKota`, `Keadaan`, `Perintah`/`Penyuruh`, `Panduan`, `TampilanWilayah`, dan `tools/buat_gambar.py`. Sudah berisi PR #12 (pesan chat saat bermain dan darah unit baru), supaya keduanya tidak bentrok dan urutan penggabungannya bebas.

Repositori asal menambah 97 commit sejak fork (`06ba90b`), termasuk PR #37 dari sini yang sudah digabungnya. Riwayatnya digabung ke sini supaya fork tidak lagi tertinggal, tetapi isinya dipilih satu per satu.

Diambil dan disesuaikan (21 kerajaan, main bersama, simpanan):
- [x] Logika semuanya di `inti/` (`Dagang`, `Penataan`, `Keseharian`, `TugasIstana`; simpanan versi 12) beserta 33 uji
- [x] Alun-alun di depan candi: lantai dan hiasan menurut zaman, tempat berkumpul warga baru
- [x] Pasar: jual beli kayu, makanan, dan batu dengan emas; harga naik turun; tutup malam hari; ada pedagang dan pengunjung
- [x] Bangunan bisa dibongkar (separuh bahan kembali) dan dipindahkan (dibangun ulang, 30% lebih murah)
- [x] Puing bisa dibersihkan warga, dan oleh tukang istana dengan sendirinya
- [x] Rancangan bangunan bisa diseret, dengan kotak hijau dan merah penunjuk letak
- [x] Tombol menempatkan warga menganggur atau yang bertugas ke sebuah bangunan
- [x] Kabar warga menganggur beserta sebabnya
- [x] Tukang istana: menyapu alun-alun, menimba sumur kotor, membuat jalan di jalur yang ramai dilewati; bersama pegawai menggiring ternak saat malam
- [x] Penduduk mengobrol dengan gerakan tangan; ada anak perempuan; menyapu hanya di halaman rumah dan tanah kosong
- [x] Orang tidak menembus sumur; penghuni yang tidur keluar hidup-hidup saat rumahnya roboh
- [x] Obor: dinyalakan saat mulai gelap, tidak menimpa gambar bangunan, apinya tidak tembus di depan pohon dan bangunan
- [x] Panduan, README, situs, catatan rilis
- [x] Dijalankan dan dipotret lewat Robolectric, portrait dan landscape
- [x] APK dirakit (66 MB)
- [ ] Dicoba di HP

Tidak diambil karena di sini sudah ada dengan cara lain: jembatan lengkung, jalan sampai pintu, dan penataan ulang jalan; titik kumpul; memilih semua yang sejenis; tulisan anak dewasa; gambar WebP; kunci rilis di workflow; pesan yang tidak tertutup minimap; darah warga baru (cabang `claude/project-thread-iwgrlp`). Bangunan rapat tanpa jarak juga tidak diambil: pemilik meminta tetap ada ruang antar bangunan (2026-12-27). Pemecahan `Permainan.kt` tidak diambil supaya tidak bentrok dengan cabang yang sedang berjalan.

Pull request ke `bhinneka45`:
- [x] Cabang `claude/project-thread-96rwhu` disiapkan: isi `main`, ditambah satu commit yang mempertahankan tautan, tempat rilis, nomor build, `PERMINTAAN.md`, dan `PROGRES.md` milik repositori asal. Jangan diubah sampai PR-nya selesai
- [x] Diajukan pemilik 2026-12-28 05:00 sebagai PR #48 di sana (Claude tidak punya izin menulis di sana)
- [ ] Diputuskan pemilik `bhinneka45`

Di `main` (PR #14, build 254): sungai yang sering direnangi diberi jembatan dan jalan yang lama sepi dibongkar, diambil dari enam commit baru repositori asal sampai `9efd42d2`. 359 uji lulus.
- [x] Digabung atas pilihan pemilik (2026-12-28 04:51), APK 66 MB terbit
- [ ] Dicoba di HP

## Di `main` (PR #12, build 252), menunggu dicoba di HP: pesan chat tampil jelas di layar saat bermain (permintaan pemilik 2026-12-28 00:46)
**Cabang:** `claude/project-thread-x0rmj8`, dari `main` sesudah PR #11. Terbit dalam satu PR dan satu build dengan darah unit baru dari `claude/project-thread-iwgrlp`. Server tidak berubah.

Sejak build 243 pesan yang datang sudah melayang 8 detik di kiri atas, tetapi hurufnya kecil dan rupanya sama dengan pesan permainan biasa, tertutup peta besar, dan yang datang selagi sambungan terputus sebentar tidak ditampilkan. Rencana:
- [x] Pesan tampil besar dan berbeda dari pesan permainan, dengan nama pengirimnya, utuh tanpa perlu membuka chat
- [x] Lamanya mengikuti panjang pesan; tampil juga di atas peta besar dan sesudah tersambung lagi; pesan yang diketuk membuka obrolan untuk membalas
- [x] Aplikasi asli dijalankan lewat Robolectric dengan server dan dua pemain lain: pemain (portrait) dan penonton (landscape), pesan panjang, peta besar, dan sambungan yang terputus 40 detik
- [ ] Dicoba di HP

## Di `main` (PR #12, build 252), menunggu dicoba di HP: darah unit penuh saat baru dibuat (permintaan pemilik 2026-12-28 00:46)
**Cabang:** `claude/project-thread-iwgrlp`. Hanya menyentuh `Permainan.daftarkan` dan ujinya; pesan chat yang tampil saat bermain dikerjakan di cabang `claude/project-thread-x0rmj8`, supaya terbit dalam satu build.

Penyebab: sejak zaman Kedatuan, unit baru langsung diberi tingkat zamannya, tetapi nyawanya masih nyawa zaman Wanua. Kini tingkat dan nyawanya diatur di satu tempat, `Permainan.daftarkan`.
- [x] Semua unit baru (barak, candi, dermaga, istana, anak yang tumbuh dewasa) bernyawa penuh menurut zaman dan kerajaannya
- [x] Uji untuk semua jenis satuan di semua zaman, termasuk kapal dan satuan khas (`KhasTest.semuaUnitBaruDarahnyaPenuh`)
- [ ] Dicoba di HP

## Di `main` (PR #11, build 248), sudah dicoba pemilik di HP: tahap 21, unit khas tiap kerajaan (permintaan pemilik 2026-12-27 17:50)
**Cabang:** `claude/project-thread-5zhizx`, dimulai lagi dari `main` sesudah kapal (PR #9) dan menu Main bersama (PR #10) masuk; PR #11. Menyentuh `inti/` (`Khas.kt` baru; `Pasukan`, `Kelebihan`, `Permainan`, `Komputer`, `Armada`, `Keadaan`, `Panduan`), skrip gambar `tools/gambar_khas.py`, dan layar yang menampilkan satuan (`Postur.kt` baru). Tidak menyentuh `server/` dan layar room.

Rancangan (improvisasi Claude atas izin pemilik, boleh diubah):
- Tiap kerajaan punya **satu** satuan khas, dilatih di barak (atau dermaga) sejak zaman Kedatuan. Yang lain tetap sama untuk semua, jadi pemain lama tidak perlu belajar ulang.
- Tiap satuan khas punya **golongan** (prajurit, pemanah, pendekar, gajah, atau lancaran). Untung-rugi melawan satuan lain dan kelebihan kerajaan mengikuti golongannya, jadi penangkalnya mudah ditebak.
- Tiap satuan khas punya **satu kemampuan** yang tidak dimiliki yang lain; angkanya sedikit lebih baik dan harganya sekitar seperempat sampai separuh lebih mahal daripada golongannya.
- Daftar lengkap, dasar sejarahnya, dan mana yang rekaan ada di `RANCANGAN.md`, tahap 21.
- [x] 21a `inti/`: 21 satuan, golongan, kemampuan, latihan menurut kerajaan, simpanan, beserta ujinya
- [x] 21b Komputer melatih dan memakainya
- [x] 21c Gambar tiap satuan khas: delapan arah, berjalan, menyerang, dan gugur
- [x] 21d `app/`: barak, dermaga, layar memilih kerajaan (juga di room), tanda racun dan tertahan, lembing, damak, dan tempuling bertali
- [x] 21e Panduan, README, situs, catatan rilis
- [x] 21f Keseimbangan disimulasikan; diperiksa lewat Robolectric portrait dan landscape
- [x] APK dirakit di PR #11 (59 MB)
- [x] Dicoba di HP oleh pemilik (build 248, laporan 2026-12-28 00:54): satuan khas cukup mudah dikenali; keseimbangannya dianggap sudah oke untuk sekarang

Keseimbangan dilihat lagi seiring banyaknya permainan (kata pemilik). Yang paling perlu diperhatikan: penunggang jara dan tubarani, karena keduanya sengaja menang tipis melawan penangkalnya.

## Di `main` (PR #9 lewat PR #10, build 243), sudah dicoba pemilik di HP: tahap 20, kapal angkut dan kapal perang (permintaan pemilik 2026-12-27 17:50)
**Cabang:** `claude/project-thread-5zhizx`. Kawasan bangun dan stats unit darat dikerjakan di cabang lain; layar room dan chat di `claude/project-thread-x0rmj8`. Cabang ini menyentuh `inti/` (berkas baru `Perairan`, `Pelayaran`, `Armada`; sambungannya di `Permainan`, `Pasukan`, `Komputer`, `Keadaan`, `Peta`, `Nusantara`), perintah baru di `Perintah`/`Penyuruh`, tampilan permainan, dan skrip gambar.

PR #9, sudah berisi PR #8 (kawasan bangun dan stats terhadap bangunan) supaya keduanya terbit dalam satu build. Cetbang jung perang memakai patokan yang sama: pengali 1 terhadap bangunan, sedikit di bawah gajah.

Rancangan:
- Semua laut lepas di peta tersambung. Kapal berlayar lurus dan menjauhi karang; danau tidak dihitung.
- **Dermaga** (120 kayu) berdiri di air di tepi pantai kota: melatih kapal, tempat nelayan mengantar ikan, dan memperbaiki kapal di dekatnya.
- **Perahu nelayan** mengambil ikan dari gerombolan ikan di laut. **Jung** mengangkut 12 orang (gajah dihitung dua) dan tidak bersenjata. **Lancaran** kapal perang cepat berisi pemanah (Kedatuan). **Jung perang** lamban, bercetbang, jarak jauh, merobohkan bangunan pesisir (Kemaharajaan). Lancaran unggul atas jung perang, jung perang unggul atas bangunan.
- Naik: pilih orang, ketuk jung; keduanya bertemu di pantai terdekat. Mendarat: pilih jung, ketuk daratan. Kapal yang karam dekat pantai: penumpangnya berenang ke darat dengan separuh nyawa; di laut lepas ikut tenggelam.
- Komputer membangun dermaga, menangkap ikan, mengirim gelombang lewat laut dengan kawalan, dan menjemput pasukannya.
- [x] 20a `inti/`: laut dan jalur kapal, dermaga, ikan, naik dan turun, pertempuran laut, karam, simpanan, perintah baru, beserta ujinya
- [x] 20b Komputer berlayar, mendarat di pulau lain, dan menjaga lautnya
- [x] 20c Gambar kapal delapan arah, dermaga, dan ikan
- [x] 20d `app/`: tombol, tampilan kapal dan penumpang, peta kecil, bunyi
- [x] 20e Panduan, README, situs, catatan rilis; kalimat "kapal belum ada" dihapus
- [x] 20f Diperiksa lewat Robolectric portrait dan landscape, APK dirakit di PR
- [x] Dicoba di HP oleh pemilik (build 248, laporan 2026-12-28 00:54): naik dan turun kapal terasa mudah

Belum ada laporan khusus tentang letak dermaga, volume cetbang, dan kelancaran saat banyak kapal tampak.

Tahap 21 (unit khas) sudah termasuk permintaan pemilik 2026-12-27 17:50, jadi langsung dilanjutkan di cabang terpisah.

## Di `main` (PR #10, build 243), sudah dicoba pemilik di HP: menu Main bersama dan chat (permintaan pemilik 2026-12-27 17:50)
**Cabang:** `claude/project-thread-x0rmj8`. Kawasan bangun dan stats unit dikerjakan di cabang lain, begitu juga kapal dan unit baru; cabang ini hanya menyentuh `server/`, `inti/.../jaringan/`, layar room, layar sebelum bermain (bagian yang dipakai bersama dipisah ke berkas sendiri), dan tombol chat di permainan.

Rancangan: tiap kerajaan di room punya satu dari tiga keadaan yang diatur pemilik room: boleh dipilih pemain, dimainkan bot (dengan tingkatnya), atau tidak ikut. Slot pemain dihitung terpisah, dan yang masuk memilih kerajaannya sendiri. Chat lewat server, terpisah dari giliran permainan, jadi tidak memengaruhi hitungannya. **Modul server berubah dan harus dipasang ulang di Altare**; modul baru tetap melayani build 234.
- [x] Server: slot pemain, kerajaan yang boleh dipilih, mengeluarkan orang dari room, chat, beserta ujinya
- [x] `inti/`: pesan dan aturan room yang baru, beserta ujinya
- [x] Layar nama, daftar room, dan buat room yang baru
- [x] Layar room yang mirip layar "Main sendiri"
- [x] Chat di room dan di dalam permainan
- [x] Panduan, README, situs, catatan rilis
- [x] Dicoba di emulator, portrait dan landscape
- [x] Modul server baru dipasang pemilik di Altare (2026-12-27 18:55; `/health` memuat `"nusantara":{"versi":2,"kursi":32`)
- [x] Dicoba pemilik di HP: "room dan chat lancar" (2026-12-28 00:46)

## Di `main` (PR #8, build 239), menunggu dicoba pemilik: kawasan bangun yang meluas dan stats unit terhadap bangunan (permintaan pemilik 2026-12-27 17:50)
**Cabang:** `claude/project-thread-iwgrlp`, digabung Claude atas permintaan pemilik (2026-12-27 18:47). Kapal dan unit baru di cabang `claude/project-thread-5zhizx` memakai patokan angka dari sini.

Rancangan: (1) tiap bangunan yang sudah jadi (selain pagar dan menara) membuka tanah 10 petak di sekitarnya, bersambung dari kota; kawasan kerajaan lain tetap tertutup, dan 20 petak di sekitar pusat kota selalu milik sendiri. (2) Bangunan lebih kokoh dan ikut menguat tiap zaman, daya gempur tiap satuan diatur ulang, sehingga gajah tetap yang terbaik merobohkan bangunan tetapi tidak dalam dua hantaman.
- [x] Nyawa bangunan dan daya gempur tiap satuan, disimulasikan
- [x] Kawasan bangun yang meluas (`Kawasan.kt`), berlaku juga untuk komputer dan main bersama
- [x] Batas kawasan di layar mengikuti bentuknya (`BatasKawasan.kt`), diperiksa dengan menjalankan aplikasi asli lewat Robolectric
- [x] Uji, panduan, README, situs, catatan rilis
- [ ] Dicoba di HP

Simpanan lama (versi 8) tetap bisa dibuka; semua bangunannya dianggap utuh. **Belum dicoba di HP.**

## Di `main` (PR #5, build 231), menunggu dicoba pemilik: tahap 19, seluruh Nusantara (permintaan pemilik 2026-12-27 11:45)
**Cabang:** `claude/project-thread-5zhizx`, digabung Claude atas permintaan pemilik (2026-12-27 14:00). Sesudah ini berhenti dan minta konfirmasi sebelum tahap 20 (kapal). Rancangan: `RANCANGAN.md`, tahap 19-21. Multiplayer (PR #7) sudah di `main` juga: tahap 20 berangkat dari sana, dan setiap perintah baru dari layar lewat `Penyuruh`.

Aturan yang dipegang bersama cabang multiplayer: `Susunan` berisi daftar `Peserta` (kerajaan, manusia atau komputer, tingkat); nomor pihak = urutan di daftar itu; hitungan `inti` harus sama persis di setiap HP. Kerajaan kalah saat bangunan pusatnya roboh; yang terakhir berdiri menang.
- [x] 19a `inti/`: banyak kerajaan sekaligus, perintah atas nama pihak mana pun, hitungan yang sama di semua HP, simpanan utuh, sidik jari keadaan (`cap`)
- [x] 19b `inti/`: peta seluruh Nusantara dan daftar kerajaan menurut sejarah, dengan kelebihannya
- [x] 19c Komputer melawan banyak kerajaan; kecepatan hitung diukur
- [x] 19d Bangunan pusat, rumah, istana, dan pakaian khas tiap kerajaan; gambar diubah ke WebP supaya APK tidak membengkak
- [x] 19e `app/`: layar sebelum bermain (mode, peserta, kerajaan sendiri, tingkat bot), peta kecil, tampilan banyak kerajaan
- [x] 19f Panduan "Cara bermain", README, situs, catatan rilis, APK dirakit di PR (sekitar 36 MB)

Belum ada kapal: kerajaan di pulau lain baru bisa didatangi di tahap 20.

Yang perlu dilihat saat dicoba di HP: kelancaran dengan 21 kerajaan sekaligus, terutama saat zoom out dan saat melompat ke kota lain (sprite dimuat dan diwarnai saat pertama tampak).

## Di `main` (PR #6), menunggu dicoba pemilik: panduan cara main (permintaan pemilik 2026-12-27 11:45)
**Cabang:** `claude/project-thread-2qvt0a`, digabung Claude atas permintaan pemilik (2026-12-27 12:16). Hanya menjelaskan game yang ada sekarang (build 216). Peta seluruh Nusantara, kerajaan lain, kapal, layar pengaturan sebelum bermain, dan multiplayer dikerjakan di cabang lain; panduannya ditambah sesudah fiturnya ada.
- [x] Isi panduan di `inti/` (`Panduan.kt`, 14 bab): cara menang dan kalah, langkah awal, kendali, layar, sumber daya, bangunan, pasukan, zaman, kota, pertahanan, menyerang, tingkat lawan, kalau bingung, istilah. Angkanya diambil dari kode; bangunan, satuan, dan tingkat baru muncul sendiri
- [x] Layar "Cara bermain" di layar awal dan di menu jeda (`PanelPanduan.kt`)
- [x] Petunjuk 11 langkah di dalam permainan (`Pemandu.kt`, `KartuPemandu.kt`): tempat yang perlu diketuk dilingkari dan kamera bergeser ke sana, bisa ditutup dan dinyalakan lagi. Permainan yang tersimpan sebelum ada fitur ini tidak diganggu
- [x] Layar akhir menyebut sebab menang atau kalah; saran untuk pemula di pilihan tingkat
- [x] 8 uji baru, README, situs, catatan rilis

Untuk cabang lain (peta Nusantara, kerajaan, kapal, layar pengaturan, multiplayer): sesudah fiturnya jadi, perbarui `Panduan.kt`, terutama bab "Langkah awal" (memilih kerajaan) dan "Menang dan kalah" (bila lawannya lebih dari satu), serta nama gambar kerajaan baru di `Cuplikan.kt`.

Tampilannya diperiksa dengan menjalankan aplikasi asli di komputer lewat Robolectric (portrait dan landscape). **Belum dicoba di HP.**

## Di `main` (PR #7), sudah dicoba pemilik dengan dua HP: multiplayer online (permintaan pemilik 2026-12-27 11:45)
**Cabang:** `claude/project-thread-x0rmj8`. Peta Nusantara, kerajaan, kapal, dan layar persiapan dikerjakan di cabang `claude/project-thread-5zhizx`. Digabung Claude atas persetujuan pemilik (2026-12-27 14:10), terbit sebagai build 234.

Rancangan: lockstep. Server hanya mengurus room dan meneruskan perintah; setiap HP menjalankan `inti` yang sama dengan langkah tetap, bot ikut dihitung di tiap HP. Berkas baru saja: `server/`, `inti/.../jaringan/`, dan layar room di `app/`.
- [x] Server room: daftar room, bergabung sebagai pemain atau spectator, bot, mulai, giliran perintah, tersambung lagi
- [x] Sambungan dari game ke server dan pengatur giliran, beserta ujinya
- [x] Layar daftar room dan layar persiapan room (dicoba di emulator Android 11 dengan server percobaan)
- [x] Room menerima sampai 32 kerajaan (peta Nusantara punya 21); peta dimuat di utas latar supaya layar tidak membeku
- [x] Perintah pemain dijalankan di `Permainan` sungguhan (`DuniaPermainan`), dan layar menyuruh lewat satu kelas (`Penyuruh`), baik main sendiri maupun bersama
- [x] Tombol "Main bersama" membuka daftar room; permainan bersama tanpa jeda, kecepatan, dan cheat; penonton bisa berganti kerajaan; terputus lalu kembali
- [x] Bab "Main bersama" di panduan, README, catatan rilis
- [x] Dicoba dari game di emulator Android 11 dengan server percobaan di komputer: membuat room, lawan online ditambah bot, memberi perintah, putus lalu kembali, game ditutup lalu dibuka lagi, kalah, menonton, selesai, main lagi; portrait dan landscape
- [x] Program terpasang di server Altare (`/health` memuat `nusantara`, dilihat 2026-12-27 14:02)
- [x] Server Altare memakai versi terbaru, 32 kursi (dipasang pemilik 2026-12-27 14:07; berkasnya sama persis dengan `server/nusantara`)
- [x] Dicoba pemilik lewat server Altare dengan dua HP: berjalan dengan baik (2026-12-27). Dari komputer Claude tidak bisa, karena jaringannya tidak meneruskan WebSocket

## Di `main` (PR #4, build 216), sudah dicoba pemilik: karakter unit, damage unit bertumpuk, dan kawasan bangun (permintaan pemilik 2026-12-27 08:48)
**Cabang:** `claude/project-thread-iwgrlp`, digabung Claude atas permintaan pemilik (2026-12-27 09:51). Diminta sebelum tahap 19; tahap 19-23 belum dipilih.
- [x] Tiap unit punya kecepatan jalan, kecepatan serang, dan karakter sendiri; tampak di keterangan unit
- [x] Serangan satu sasaran hanya melukai satu orang dan tidak terbuang saat lawan bertumpuk; serangan area mengenai semua yang bertumpuk menurut jaraknya
- [x] Bangunan hanya boleh di kawasan dekat candi (`Permainan.JARI_KAWASAN` 20 petak, pagar dan menara +2), dengan batas yang tampak di peta; berlaku juga untuk komputer
- [x] Keseimbangan disimulasikan, uji ditambah, README dan catatan rilis, APK dirakit di PR

Belum dicoba di HP. Lumbung ikut aturan kawasan, jadi tidak bisa lagi didirikan di samping tambang yang jauh dari candi.

## Di `main` (PR #3, build 212), sudah dicoba pemilik (pagar, kentongan, kota berpagar oke): orang tidak menumpuk dan tahap 18, pertahanan kota (permintaan pemilik 2026-12-27 05:56)
**Cabang:** `claude/project-thread-57ffdl`, digabung Claude atas permintaan pemilik (2026-12-27 07:14). Rancangan: `RANCANGAN.md`, tahap 18.
- [x] Orang yang berhenti (diam, bekerja, bertempur) tidak berdiri di titik yang sama; saat berjalan boleh berpapasan
- [x] Menara jaga yang memanah, lebih kuat bila diisi orang
- [x] Pagar kayu, benteng bata, dan gerbang yang terbuka sendiri untuk kawan; ditarik dengan jari
- [x] Kentongan: semua warga berlindung, ketuk lagi untuk kembali bekerja
- [x] Balai tabib yang menyembuhkan
- [x] Komputer membangun pertahanan dan bisa menembusnya (menara, balai tabib, kentongan; komputer belum membuat pagar)
- [x] Sprite, tampilan, README, catatan rilis, APK dirakit di PR

## Di `main` (PR #2, build 208), sudah dicoba pemilik: tahap 17, pasukan dan komando (dipilih pemilik 2026-12-27 04:36)
**Cabang:** `claude/project-thread-57ffdl`, digabung Claude atas permintaan pemilik (2026-12-27 05:16). Rancangan: `RANCANGAN.md`.

Prajurit yang sudah ada ternyata bertombak dan berperisai, jadi satuan baru "tombak" diganti **Pendekar** (pedang, tanpa perisai). Prajurit mengalahkan Pemanah dan Gajah, Pemanah mengalahkan Pendekar, Pendekar mengalahkan Prajurit.
- [x] 17a `inti/`: titik kumpul, regu 1-3, serang sambil jalan, daftar warga menganggur, pulih, pangkat
- [x] 17b `inti/`: Pemanah, Pendekar, Gajah, antrean campuran, Bengkel dengan tiga ilmu
- [x] Komputer memakai semuanya; keseimbangan disimulasikan
- [x] Sprite satuan dan bengkel, bunyi panah
- [x] `app/`: tombol, panah, tanda pangkat, bendera kumpul. Tampilannya diperiksa lewat tiruan `android.graphics` di komputer, lalu dicoba pemilik di HP: tombol regu nyaman, pasukan banyak lancar, pertempuran baik
- [x] README, situs, catatan rilis, APK dirakit di PR

Tahap berikutnya (usulan, belum dipilih): 19 kampung/pasar/pusaka, 20 jati diri kerajaan, 21 kabut/malam/musim, 22 kisah dan cara menang, 23 kapal.

## Di PR #1: perbaikan temuan dan rilis dari repositori ini (permintaan pemilik 2026-12-26 22:36)
**Cabang:** `claude/project-thread-t3ya5g`. Pemilik yang menggabungkan.
- [x] Tautan, tombol pembaruan, dan situs menuju `yourbestregard/Era-of-Nusantara`; nomor build = 200 + nomor run
- [x] APK dirakit `assembleRelease` (tanpa mode debug); tanpa rahasia kunci tidak diterbitkan
- [x] Ekonomi lawan: pekerja dipindah dari persediaan yang berlebih, kelebihan kayu jadi sawah, batu untuk istana. Simulasi 30 menit: keempat tingkat mendirikan istana dan mencapai Kemaharajaan
- [x] Lag zoom out: potongan tanah dibuat di utas latar, jalan digambar menyatu di potongan itu, gambar alam dimuat lebih dulu, minimap disusun bertahap. **Belum diukur di HP**
- [x] Lawan yang tidur tidak bisa diketuk atau diserang, dan tidak tampak di minimap
- [x] Jembatan lengkung: satu gambar per pasangan arah (`jembatan_A_B`), persimpangan `jembatan_cabang_N`
- [x] Jalan sampai depan pintu; rumah awal digeser dari depan tangga candi
- [x] Tukang membongkar ruas lama sesudah semua ruas baru jadi (`Kota.petakUsang`)
- [x] Tulisan "Anak telah dewasa!" (`Bunyi.DEWASA`)
- [x] README sesuai keadaan sekarang

Pemilik (2026-12-26 23:00): rahasia kunci terpasang, Actions dan Pages menyala, dan PR #1 boleh digabungkan Claude sesudah APK berhasil dirakit. Menunggu pemilik: menghapus game lama sekali, lalu mencoba di HP (lag zoom out, jembatan, jalan ke pintu).

## Tinjauan kondisi game (permintaan pemilik 2026-12-26 22:17)
**Cabang:** `claude/project-thread-t3ya5g`, repositori `yourbestregard/era-of-nusantara` (fork dari `bhinneka45/Era-of-Nusantara`). Hanya meninjau; kode game tidak diubah.

Diperiksa: 133 uji `inti` lulus; semua sprite yang disusun `Gambar.Rupa` ada berkasnya; simulasi 25-45 menit tanpa macet, simpan dan pulihkan utuh. Tampilan tidak dijalankan, dan APK tidak dirakit di lingkungan ini.

Temuan, diperbaiki di bagian atas:
- [x] Fork ini belum punya build, rilis, atau situs; cabang `jalan-pintu` dan `kabar-dewasa` tidak ikut tersalin.
- [x] Tombol pembaruan (`Pengaturan.RILIS`), README, dan situs masih menuju `bhinneka45`. `versionCode` memakai nomor run, yang di fork mulai lagi dari 1 (di bawah 139), dan rahasia kunci rilis tidak ikut fork: APK dari sini tidak bisa menimpa game yang sudah terpasang.
- [x] APK rilis dirakit dengan `assembleDebug` (debuggable). Dugaan, belum diukur: ikut menyebabkan lag saat zoom out. Pada zoom terjauh ada sampai sekitar 700 sprite alam per bingkai, sedangkan logika hanya sekitar 0,1 ms per langkah di komputer.
- [x] Ekonomi lawan timpang: sesudah kebunnya cukup, `Komputer.butuh` memberi makanan bobot 1 dan kayu 3. Bila pemain bertahan, kayu lawan menumpuk (Sedang: 3.474 di menit 45) sementara makanannya hampir nol; pasukannya hanya 3-9, Mudah tidak pernah naik zaman.
- [x] Lawan tingkat Sedang tidak pernah membangun istana dalam simulasi 45 menit: batunya berhenti di 30 (perlu 100).
- [x] Malam hari, `TampilanWilayah.musuhDi` tidak melewati lawan yang tidur: ketukan bisa mengenai orang yang tidak tampak, tertulis "menyerang", lalu perintahnya batal.
- [x] README ketinggalan: tiga tingkat kesulitan, bonus modal Sulit, 82 uji.

## Selesai di PR #1: jembatan lengkung tersambung, jalan sampai pintu, tukang menata ulang jalan (permintaan pemilik 2026-12-26 21:38)
**Cabang:** `jalan-pintu`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; cabang itu tidak ikut ke fork, jadi dikerjakan ulang di PR #1.
- [x] Jembatan yang melengkung/berbelok tersambung tanpa bagian terpotong, bentuknya lebih luwes
- [x] Tukang terus bekerja: menghapus jalan lama atau dobel, membuat jalur lebih pendek dan ruas baru; tidak ada dua jalan berdampingan
- [x] Jalan sampai tepat di depan pintu (tengah pagar) tiap bangunan

## Di `main` (PR #34): jam bermain di kanan, istana dan pegawai kerajaan (permintaan pemilik 2026-12-26 11:46)
**Cabang:** `istana` (PR #34), sejak 2026-12-26 17:03 dilanjutkan `session_01HjhGdTpkzErcG5YYHCnT59` atas permintaan pemilik (token sesi 01LW habis); sesi lain jangan mengerjakan ini. Pemilik yang menggabungkan.
- [x] 1. Tulisan "Lama bermain" dihapus, sisa waktunya saja, di sisi kanan
- [x] 2. Gedung istana (dibangun warga, khas tiap kerajaan, berubah tiap zaman, memberi buff, juga untuk lawan)
- [x] 3. Pegawai istana (jumlah naik tiap zaman): menarik pajak, menyalakan obor, patroli siang dan malam di sekitar bangunan dekat candi, ikut bertahan. Warga langsung pulang saat malam
- [x] 4. Jalan tidak lagi muncul sendiri: dibuat pegawai istana
- [x] 5. Jembatan dibuat pegawai istana bila jalan terputus sungai

Tambahan pemilik 2026-12-26 12:37, dikerjakan bersama tahap 4: pengganti pegawai gugur tiap 60 detik; pajak sedikit lebih kecil; pegawai sedikit lebih lemah dari prajurit; pegawai memperbaiki bangunan sendiri.

Tambahan pemilik 2026-12-26 15:58:
- [x] Pegawai berpatroli membawa buku catatan; pedang tersarung di pinggang
- [x] Pajak hanya siang hari, dengan menemui perempuan penghuni rumah; bergiliran 2-3 rumah per hari
- [x] Malam berpatroli membawa obor; bila musuh mendekat mencabut pedang
- [x] Pegawai gratis, datang satu orang tiap 1 menit (tidak sekaligus), tidak memakan tempat tinggal, menyetor pajak ke istana (16:15)
- [x] (16:57) Jembatan didesain ulang agar realistis; orang memilih jalan dan jembatan daripada berenang
- [x] (16:57) Pegawai tukang berseragam dan beralat sendiri: membuat jalan dan sumur, 1/2/3 orang, bersembunyi di istana bila ada serangan, diganti 30 detik
- [x] (16:57) Pegawai biasa membuka buku catatan hanya saat menagih pajak

## Di `main` (PR #33): kunci rilis dan pembaruan lewat browser (2026-12-26)
**Cabang:** `jeda-sedang`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`. Pemilik yang menggabungkan ke `main`.
- [x] Kunci rilis rahasia (dikirim ke pemilik, tidak masuk repositori); workflow memakainya dari GitHub Secrets
- [x] Tombol pembaruan membuka APK di browser; pemasang dalam game dan izinnya dihapus
- [x] Rahasia `KUNCI_RILIS` dan `SANDI_KUNCI` terpasang; build manual 51896697482 bertanda tangan kunci rilis. Setelah digabung, game lama harus dihapus sekali

## Di `main` (PR #33): jeda pikir Sedang 1,5 detik (2026-12-26)
**Cabang:** `jeda-sedang`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`.
- [x] Ubah nilai dan tabel di website

## Di `main`: tombol unduh website langsung mengunduh APK (2026-12-26)
**Cabang:** `situs-rilis`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; langsung ke `main`.
- [x] Tombol Beta dan Stabil menuju berkas APK

## Selesai di PR #1: tulisan saat anak dewasa (permintaan pemilik 2026-12-25 22:40)
**Cabang:** `kabar-dewasa`, sesi `session_01HjhGdTpkzErcG5YYHCnT59`. Dikerjakan ulang di PR #1.
- [x] Tulisan di layar saat ada anak menjadi dewasa, seperti peringatan diserang

Pemilik 2026-12-25: lag zoom out dilewati dulu (sudah cukup nyaman); jembatan dan kapal nanti.

## Di `main`: tombol Beta dan Stabil di website, urutan rilis (permintaan pemilik 2026-12-25 22:03)
**Cabang:** `situs-rilis`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; langsung ke `main`.
- [x] Cocokkan isi website dengan repositori
- [x] Tombol Beta ke `releases/tag/uji`, tombol Stabil ke `releases/tag/stabil`
- [x] `build-N` baru menjadi pre-release (workflow). Rilis lama tidak diubah: sesi ini tidak diizinkan mengubah rilis
- [ ] `build-99` diganti nama `build-099` (perlu pemilik; sesi ini tidak diizinkan mengubah rilis)
- [x] Cara menerbitkan rilis stabil dicatat

## Di `main`: sinkronisasi website resmi dan halaman unduh Beta (permintaan pemilik 2026-12-25)
**Cabang:** `main` (hanya `situs/` dan berkas `.md`; tidak menyentuh kode game `inti/`, `app/`, atau workflow APK).
- [x] Sinkronkan konten `situs/index.html` dengan kode terbaru (`Komputer.kt`, `Permainan.kt`, `LamaMain.kt`, `catatan_rilis.txt`)
- [x] Arahkan semua tombol unduh di website ke halaman GitHub Releases (`https://github.com/bhinneka45/Era-of-Nusantara/releases`) dengan keterangan **Beta**, tanpa menautkan langsung ke berkas `.apk` tertentu
- [x] Perbaiki pengurutan arsip build di `situs/script.js` agar selalu menampilkan `build-N` tertinggi
- [x] Siapkan slot komentar HTML (`SLOT TOMBOL STABIL`) dan gaya `.btn-stable` di `situs/` serta panduan bagi AI berikutnya di `AGENTS.md` dan `PROGRES.md`

Tombol Stabil sudah terpasang; cara menerbitkan rilis stabil ada di `AGENTS.md` bagian "Rilis Beta dan Stabil".

## Di `main`: jam dalam game dan pengatur kecepatan (permintaan pemilik 2026-12-25)
Dikerjakan di `main` (Antigravity).
- [x] Fungsi `jamHari` di `inti/LamaMain.kt` (siang 06:00–18:00, malam 18:00–06:00) beserta uji di `AntarmukaTest.kt`
- [x] Jam `JJ:MM` tampil di tengah bar atas, berdampingan dengan `siang`/`malam` dan lama permainan
- [x] Tombol kecepatan `||` (pause), `▶` (1x), `2×`, `3×` di bawah bar atas; `perbarui` dijalankan per langkah normal (`repeat(kecepatan)`) agar tetap stabil

## Di `main`: waktu anak tumbuh 10 menit dan menunggu di depan candi (permintaan pemilik 2026-12-25)
Langsung ke `main` atas permintaan pemilik (Antigravity).
- [x] `DETIK_TUMBUH` diubah dari 4 menit (`240f`) menjadi 10 menit (`600f`)
- [x] Anak yang tumbuh menjadi warga langsung berdiri di depan candi (`petakKeluar(s.candi)`)
- [x] Warga pemain hasil tumbuh dewasa ditandai `baru = true`, sehingga tidak pulang tidur/meronda saat malam sampai diberi pekerjaan
- [x] Uji di `PagarTest.kt` ditambahkan

## Di `main` (PR #32): jalan bersih, cuci, gembala, dan hasil ternak (permintaan pemilik 2026-12-25 18:29)
**Cabang:** `jalan-bersih-gembala`, sesi `session_01HjhGdTpkzErcG5YYHCnT59`; digabung ke `main` oleh Antigravity (PR #32).
- [x] Tunggul dan tanaman di jalan hilang sendiri
- [x] Perempuan mencuci di tanah atau rumput, bukan di jalan
- [x] Gembala mendatangi ternak dan menggiringnya sampai masuk kandang
- [x] Total hasil kandang lebih banyak: ayam +20%, domba +35%, kerbau +50% (pilihan pemilik)
- [x] Warga yang baru dilatih saat malam tetap di sekitar candi

Pemilik melaporkan 2026-12-25: bersihkan tunggul sudah dicoba di HP dan oke.

## Di `main`: jeda warga menganggur dan bersihkan tunggul (permintaan pemilik 2026-12-25 18:03)
**Cabang:** `bersihkan-tunggul`, sesi `session_01HjhGdTpkzErcG5YYHCnT59`; langsung ke `main`.
- [x] Warga menganggur baru membantu sendiri setelah sekitar 1 menit
- [x] Pemain bisa menyuruh warga membersihkan tunggul pohon dan bekas semak buah; yang dibersihkan tidak tumbuh lagi

## Di `main`: tampilan jalan dan jalan cepat (permintaan pemilik 2026-12-25)
**Cabang:** `obor-sumur` (PR #29). **Diambil alih** `session_01LWUWLYgSe3X1puSGNN3BBs` atas permintaan pemilik (2026-12-25 12:45); sesi lain jangan mengerjakan bagian ini.
- [x] Jalan bertekstur, realistis sesuai zaman, menyatu dengan lingkungan
- [x] Warga memilih lewat jalan bila lebih dekat (lebih cepat), dan berjalan jauh lebih cepat di jalan

## Di `main`: kesulitan Sandbox dan Sangat Sulit (permintaan pemilik 2026-12-25 15:57)
**Cabang:** `kesulitan-baru`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; langsung ke `main`.
- [x] Sandbox: tanpa musuh, bermain bebas
- [x] Sangat Sulit: musuh jauh lebih agresif dan cepat berkembang

## Di `main`: kesulitan murni lewat kecerdasan AI (permintaan pemilik 2026-12-25 16:11)
**Cabang:** `ai-cerdas`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; langsung ke `main`.
- [x] Semua tingkat: modal dan kecepatan sama dengan pemain
- [x] AI makin pintar sesuai tingkat
- [x] Sandbox: kerajaan lawan tidak ada sama sekali, termasuk bangunan

## Di `main`: candi sebagai tujuan lawan, strategi bertahap (permintaan pemilik 2026-12-25 16:19)
**Cabang:** `incar-candi`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; langsung ke `main`.
- [x] Semua tingkat (kecuali Sandbox) bertujuan merobohkan candi; strategi bertahap sesuai tingkat

## Di `main`: revisi sasaran lawan dan perbaikan bangunan (permintaan pemilik 2026-12-25 16:26)
**Cabang:** `perbaikan-bangunan`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; langsung ke `main`.
- [x] Selain Sangat Sulit: bangunan terdekat dulu, akhirnya candi. Sangat Sulit: langsung candi
- [x] Warga bisa memperbaiki bangunan rusak yang belum runtuh

## Di `main`: ringkas bagian pembaruan (permintaan pemilik 2026-12-25 16:37)
**Cabang:** `pembaruan-ringkas`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; langsung ke `main`.
- [x] Bagian pembaruan: tombol saja; bila ada pembaruan tampilkan perubahan build terbaru dan tombol unduh

## Di `main`: kecepatan jalan (permintaan pemilik 2026-12-25 16:46)
**Cabang:** `kecepatan-jalan`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`; langsung ke `main`.
- [x] Di jalan: kecepatan normal (tidak seperti berlari); di tanah/rumput: pelan

## Di `main`: air, sumur, dan berenang (permintaan pemilik 2026-12-25 16:57)
**Cabang:** `air-dan-renang`; langsung ke `main`. **Diambil alih** `session_01HjhGdTpkzErcG5YYHCnT59` atas permintaan pemilik (2026-12-25 17:33, sesi sebelumnya kehabisan token); sesi lain jangan mengerjakan bagian ini.
- [x] Perempuan mengambil air di sumber terdekat (sumur atau sungai), di sungai hanya dari tepi tanpa menyeberang
- [x] Sumur tradisional beratap sederhana, tanpa batu di pinggir
- [x] Semua orang (perempuan, anak, warga, prajurit) berenang di sungai, bukan berjalan

## Status sekarang
- **Di `main`:** tahap 1 sampai 9, audio per kerajaan, suara kerbau, dan logo baru.
- **Tahap 10 dan 11** (kandang ayam dan domba, pintu kandang oleh warga, keterangan, menu bangun berikon): di `main` (PR #22, rilis `uji` build 85), menunggu dicoba.
- **Sudah dicoba pemilik (laporan 2026-12-24, build 80):** tampilan, grafis, ladang, pembangunan 3 tahap, minimap, semua suara dan slider volume, simpan dan lanjutkan, menu jeda, naik zaman, tingkat kesulitan, tumbuh ulang, dan tombol pembaruan: **oke**.
- **Ditunda:** masih lag saat zoom out, terutama saat digeser (sudah dicoba setelah PR #23).
- Tiap build di `main` diarsipkan sebagai rilis `build-N`. APK terbaru: https://github.com/yourbestregard/Kedatuan/releases/tag/uji
- Suara untuk tahap 10: `ternak_ayam_0.ogg` dan `ternak_domba_0.ogg` sudah tersedia (dimuat otomatis bila `Bunyi` bernama `TERNAK_AYAM` dan `TERNAK_DOMBA`).

## Sedang dikerjakan: obor dan sumur (permintaan pemilik 2026-12-25)
**Cabang:** `obor-sumur`, sesi `session_01HjhGdTpkzErcG5YYHCnT59`.
- [x] Obor hanya di persimpangan jalan dan di depan bangunan, tidak di tengah jalan
- [x] Beberapa sumur; perempuan mencuci dan mengambil air di sumur atau sungai (bukan laut)

Pemilik melaporkan 2026-12-25: seluruh aspek sampai build ini sudah dicoba di HP dan oke.

## Perbaikan senja (permintaan pemilik 2026-12-25)
**Cabang:** `perbaikan-senja`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`.
- [x] Warga tidak mematung saat malam tiba
- [x] Lawan tidak diberi kerja malam hari; kandang lawan dijaga; pintu kebun tertutup malam

## Selesai (PR #27): tahap 14-16 (kehidupan kota)
Ditulis sebelum eksekusi, 2026-12-24. **Cabang:** `tahap-14-kehidupan-kota`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`.
- [x] 14: kokok ayam pagi; warga ronda berobor lalu tidur
- [x] 15: perempuan dan anak-anak; anak tumbuh jadi warga tiap 4 menit
- [x] 16: jalan otomatis dari candi dan obor batu

Lulus 93 uji lokal (termasuk warga, peternak, dan penambang melanjutkan pekerjaan sesudah pagi); sudah di `main` (PR #27); belum dicoba di HP.

**Titipan untuk tahap 14 (permintaan pemilik, 2026-12-24 20:01, dicatat sesi `session_01HjhGdTpkzErcG5YYHCnT59`):** malam hari semua warga pulang ke rumah dan tidak ada yang beraktivitas di luar, kecuali prajurit. Sesi itu tidak mengerjakannya supaya tidak bentrok; hanya memperbaiki gambar pintu kandang di cabang `pintu-malam`.

## Selesai (PR #25): tahap 13 (siang dan malam)
Ditulis sebelum eksekusi, 2026-12-24. **Cabang:** `tahap-13-siang-malam`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`.
- [x] Siklus siang dan malam
- [x] Siang hewan keluar (satu tetap di dalam); malam warga bertongkat menggiring masuk
- [x] Warga tidak tertahan mengambil hasil saat hewan di luar
- [x] Muatan telur dan daging

Siang 150 detik, malam 90 detik. Tanpa teks "Ayo masuk" (permintaan pemilik). Lulus 85 uji lokal; digabung pemilik ke `main` (build 93); belum dicoba di HP.

## Selesai: penataan README dan website resmi
Ditulis 2026-12-24. **Cabang:** `main` (tidak menyentuh kode game `inti/`, `app/`, atau workflow APK).
- [x] Tata ulang `README.md` agar lengkap, rapi, dan mudah dibaca pemain maupun pengembang
- [x] Buat website statis di `situs/` dengan tombol unduh APK langsung dari GitHub Releases (`uji`), catatan rilis otomatis, dan penjelasan lengkap gim
- [x] Tambahkan workflow `.github/workflows/pages.yml` untuk menerbitkan `situs/` ke GitHub Pages

## Selesai (PR #24): tahap 12 (penataan antarmuka)
Cabang `tahap-12-antarmuka`, sesi `session_01HjhGdTpkzErcG5YYHCnT59`.
- [x] Satu panel Pengaturan untuk layar awal dan dalam permainan (audio dan cheat di keduanya, pembaruan hanya di layar awal); gaya dialog diseragamkan
- [x] Bar sumber daya ringkas berikon, menu bangun kecil satu baris, tombol dan minimap lebih ringkas
- [x] Penanda lama permainan
- [x] Penanda kekuatan kedua kerajaan (hitungan di `inti/` dengan uji)

## PR #23: lag saat zoom out, sudah lancar di HP pemilik (build 291, 2026-12-29)
Cabang `lag-zoom`, sesi `session_01HjhGdTpkzErcG5YYHCnT59`. Hanya bagian menggambar.
- [x] Sprite digambar sebatas bagian yang berisi (tepi tembus pandang dilewati)
- [x] Tanah memakai potongan lama saat tingkat zoom berganti, tanpa hiasan untuk gambar sementara

## Selesai (PR #22): tahap 11 (keterangan bangunan dan pintu kandang)
Ditulis sebelum eksekusi, 2026-12-24. **Cabang:** `tahap-11-pintu` (lanjutan `tahap-10-kandang`, PR #21 belum digabung), sesi `session_01LWUWLYgSe3X1puSGNN3BBs`.
- [x] Kartu keterangan bangunan: biaya, lama bangun, hasil
- [x] Menu bangun bergambar ikon dan nama; ketuk ikon memunculkan manfaat dan biaya
- [x] Pintu kandang hanya dibuka dan ditutup warga (tidak sendiri): warga yang keluar acak meninggalkannya terbuka atau menutupnya; bisa juga disuruh
- [x] Hewan keluar saat pintu terbuka, berkeliaran, lalu pulang

Menutup saat hewan di luar: warga memanggil dan menunggu di pintu. Uji lokal inti lulus.

## Selesai (PR #22): tahap 10 (kandang ayam dan kandang domba)
Ditulis sebelum eksekusi, 2026-12-24. **Cabang:** `tahap-10-kandang`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`. Menyentuh suara hanya untuk bunyi kandang (atas permintaan pemilik).
- [x] Tombol Peternakan membuka pilihan: Kandang Kerbau, Kandang Ayam, Kandang Domba
- [x] Kandang ayam dan domba: bangunan terpisah, berpagar dan berpintu
- [x] Ayam dan domba bergerak dan beranimasi
- [x] Suara terpisah: kerbau (lenguhan), ayam, domba

Angka (pilihan AI, boleh diubah): ayam 50 kayu, 20 dtk, isi 250, panen 1.2; domba 80 kayu + 10 batu, 25 dtk, isi 400, panen 1.5. Uji lokal inti 76 lulus. Suara ayam dan domba memakai `ternak_ayam_0` dan `ternak_domba_0` dari PR #19.

## Selesai (PR #18): tahap 9 (ladang lebih hidup dan tahap pembangunan)
Ditulis sebelum eksekusi, 2026-12-24. **Cabang:** `tahap-9-ladang`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`. Tidak menyentuh suara.
- [x] Sawah lebih realistis (petak tak seragam, pematang, air berlumpur, rumpun padi beberapa umur)
- [x] Kebun didesain ulang; berpagar dengan pintu terbuka, warga keluar masuk lewat pintu (aturan jalur di `inti/`)
- [x] Peternakan didesain ulang; berpintu, hanya kerbau (ayam dihapus), kerbau bergerak dan beranimasi
- [x] Pembangunan tampil dalam 3 tahap

Uji lokal inti 75 lulus. Build dicek lewat CI pada PR; Digabung atas persetujuan pemilik; sudah dicoba (2026-12-24).

## Selesai (PR #11): tahap 7 (minimap, air, tingkat kesulitan, peta Nusantara)
Ditulis sebelum eksekusi, 2026-12-23. **Cabang:** `tahap-7-minimap-air`, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`. Tidak menyentuh suara (dipegang sesi `01HjhGdT`, cabang `suara-asli`). Digabung atas persetujuan pemilik; sudah dicoba (2026-12-24).

- [x] Tingkat kesulitan lawan: Mudah, Sedang, Sulit; dipilih saat permainan baru, ikut tersimpan
- [x] Minimap di layar wilayah: medan, bangunan, unit, kotak pandangan; ketuk untuk pindah
- [x] Animasi air (laut dan sungai)
- [x] Grafis layar peta Nusantara
- [x] Build PR berhasil; catatan diperbarui
- [x] Dicoba di HP oleh pemilik

## Selesai (PR #13, #14, #17): tahap 8 (grafis lebih tajam dan detail)
Ditulis sebelum eksekusi, 2026-12-23, sesi `session_01LWUWLYgSe3X1puSGNN3BBs`. Permintaan: cari aset bebas lisensi dulu dan pakai yang cocok; sisanya digambar ulang; bertahap. Tidak menyentuh suara. PR #11 (tahap 7) sudah di `main`.

- [x] Cari aset bebas lisensi (CC0 atau setara), catat sumber dan lisensinya, laporkan ke pemilik
  - Cocok: tekstur dasar rumput `Grass 5.png` (LuminousDragonGames, CC0, github.com/zuujis-cc0/opengameart-texture-14, folder `10-seamless-grass-textures-that-are-2048-x-2048`); batu `decoration/nature/rock_single_*` dari KayKit Medieval Hexagon Pack (CC0, github.com/KayKit-Game-Assets/KayKit-Medieval-Hexagon-Pack-1.0).
  - Tidak cocok: bangunan KayKit (Eropa), pohonnya (cemara), gunungnya (bentuk heksagon), tekstur foto rumput. Pohon tropis, bangunan, dan unit digambar sendiri.
  - Contoh tanah (dasar + rumpun rumput, bunga, kerikil) sudah ditunjukkan ke pemilik; disetujui pemilik.
- [x] 8a (selesai, cabang `tahap-8a-tajam`, di `main`): pertajam (resolusi 2x, sprite dimuat saat dipakai, batas zoom) dan tanah berumput (dasar `Grass 5`, rumpun, bunga, kerikil)
- [x] 8b (selesai, cabang `tahap-8b-alam`, lanjutan `tahap-8a-tajam`, di `main`): variasi pohon tropis, kelapa, semak, batu, dan gunung
- [x] 8c (selesai, di `main`): detail bangunan (atap sirap, dinding papan dan anyaman, candi bata, relief, arca) dan unit (wajah, warga sipil dibedakan dari prajurit, jasad prajurit tersendiri); disetujui pemilik, sudah dicoba (2026-12-24)
  - Contoh rumah Sriwijaya dan prajurit sudah ditunjukkan. Gaya: atap sirap berbaris, dinding papan berukir, jendela berkisi, umpak batu; prajurit berwajah, kain songket, gelang, rumbai tombak.
  - Permintaan pemilik: warga sipil harus jelas beda dari prajurit, dan pakaiannya sesuai sejarah. Contoh pertama (kemeja, sarung bergaris, caping) dinilai terlalu modern. Contoh kedua: bertelanjang dada, kain polos dililit dan disimpul, sanggul, ikat kepala warna kerajaan, tanpa emas.
  - Sumber: Zhu Fan Zhi (1225) menyebut raja Sanfoqi berbalut kain polos; Daoyi Zhilue (1349) menyebut laki-laki dan perempuan bersanggul, berbaju pendek biru, dan melilitkan kain.

## Selesai (PR #10): tahap 6
- [x] `inti/`: berkas simpanan (dengan uji), sisa waktu tunas ikut tersimpan
- [x] `app/`: simpan otomatis, lanjutkan setelah aplikasi ditutup, menu jeda, menu utama
- [x] Build PR berhasil; catatan diperbarui
- [x] Dicoba di HP oleh pemilik

## Laporan rencana: Tahap 2b (sumber daya)
Ditulis sebelum eksekusi, 2026-12-22. **Cabang:** `tahap-2b-sumber-daya` (draft PR ke `main`).

### Cara melanjutkan (untuk agent lain)
1. `git fetch && git checkout tahap-2b-sumber-daya`, baca bagian ini.
2. Kerjakan butir pertama yang belum dicentang. Setiap butir selesai: centang, commit, push.
3. Jangan gabungkan ke `main` sebelum pemilik setuju (push ke `main` menimpa rilis `uji`).

### Hasil penelitian
- Tahap 1, 2a, dan revisi grafis sudah ada di `main`; build terakhir (`9b8d8cf`) berhasil. Revisi grafis belum dicoba pemilik.
- Tahap berikutnya menurut rencana: 2b. Permintaan "lanjutkan" ditafsirkan sebagai konfirmasi untuk 2b saja.
- Workflow hanya berjalan di `main`, jadi kode PR tidak bisa dibuktikan terkompilasi.
- Gradle tidak bisa mengunduh plugin di lingkungan AI (Maven ditolak), jadi uji `inti/` perlu cara lokal sendiri.
- Simpan keadaan hanya memuat kamera dan posisi warga; harus diperluas untuk sumber daya.

### Rancangan
- **Kayu:** petak hutan yang berpohon. Habis: petak menjadi dataran.
- **Makanan, emas, batu:** semak buah, tambang emas, tambang batu. Ada di dekat kedua ibu kota dan tersebar di peta. Menghalangi jalan sampai habis.
- **Alur:** pilih warga, ketuk sumber daya; warga berjalan ke sebelahnya, mengumpulkan sampai muatan 10, mengantar ke candi ibu kota, lalu kembali. Sumber habis: cari sejenis di dekatnya. Ketuk tanah: berhenti dan berjalan (muatan tetap dibawa; dibuang bila ganti jenis).
- **Tampilan:** jumlah kayu, makanan, emas, batu di bagian atas; sprite baru dari `tools/buat_gambar.py`.
- **Di luar tahap ini:** bangunan baru, melatih unit, AI Melayu, air bergerak, suara.
- Angka (muatan, laju, isi sumber) adalah nilai awal; pemilik boleh minta diubah.

### Daftar kerja
- [x] Skrip uji lokal `tools/uji_lokal.sh`
- [x] Workflow juga berjalan untuk PR (uji dan rakit saja, tanpa menerbitkan rilis)
- [x] `inti/`: sumber daya, tugas mengumpulkan, antar ke candi, simpan/pulihkan, beserta uji
- [x] Sprite semak buah, emas, batu
- [x] `app/`: gambar sumber daya, ketuk untuk mengumpulkan, tampilan jumlah
- [x] Build PR berhasil; catatan diperbarui
- [x] Dicoba di HP oleh pemilik

## Laporan rencana: tombol perbarui di dalam game
Permintaan pemilik 2026-12-22; dikerjakan di cabang dan PR yang sama dengan tahap 2b.

- Repo publik, jadi aplikasi mengunduh langsung dari rilis `uji` **tanpa token** (jangan pernah menanam token di APK).
- Workflow menambahkan `versi.txt` (nomor build = `versionCode`) ke rilis.
- Layar Nusantara: tombol **Pengaturan** → periksa, unduh, lalu pasang lewat `PackageInstaller` (Android tetap meminta persetujuan pengguna).
- Baru berfungsi penuh setelah PR digabung ke `main`, karena rilis `uji` hanya dibuat dari sana.

- [x] `inti/`: baca dan bandingkan versi, beserta uji
- [x] `app/`: Pengaturan, unduh, pasang, izin
- [x] Workflow menerbitkan `versi.txt`; build PR berhasil
- [x] Dicoba di HP oleh pemilik

## Laporan rencana: tahap 2c (perbaikan dari pemilik)
Ditulis sebelum eksekusi, 2026-12-22. **Cabang:** `tahap-2c-peta-animasi` (draft PR ke `main`). Cara melanjutkan sama seperti tahap 2b: kerjakan butir pertama yang belum dicentang, commit, push. Jangan gabungkan tanpa persetujuan pemilik.

### Keadaan
PR #1 sudah digabung; rilis `uji` build 19 berisi `versi.txt`, jadi tombol perbarui bisa dipakai.

### Rancangan
- **Peta:** 120 x 120 menjadi 180 x 180 petak; ibu kota Melayu dipindah ke Dharmasraya (hulu Batanghari). Jarak antar-ibu kota dari sekitar 18 menjadi sekitar 54 petak. Sungai, Toba, dan Bukit Barisan ikut diskalakan.
- **Gunung:** tiap petak gunung berisi batu, sebagian emas (tampak berurat kuning). Ditambang dari tepinya; petak yang habis menjadi dataran dan bisa dilalui.
- **Animasi:** menebang (kapak), menambang (beliung), memetik; berjalan memikul muatan sesuai jenisnya; menaruh di depan candi dengan tulisan "+10".
- **Skala:** pohon dan kelapa dipertinggi, rumah dan candi diperkecil, sehingga pohon lebih tinggi daripada rumah.
- **Keterlihatan:** warga yang tertutup pohon atau gunung tetap tampak sebagai bayangan tembus.

### Daftar kerja
- [x] `inti/`: peta baru, gunung sebagai sumber, gabung daratan saat gunung terbuka, jeda menaruh, beserta uji
- [x] Sprite: animasi, gunung emas, skala baru
- [x] `app/`: pakai animasi, "+10", bayangan warga, ketuk gunung
- [x] Pratinjau sprite diperiksa; build PR berhasil
- [x] Dicoba di HP oleh pemilik

## Selesai (PR #3): frame rate dan tahap 3
Mulai 2026-12-22 oleh Claude Sonnet 5.6. **Cabang:** `tahap-3-bangunan` (sudah digabung).

### Frame rate
Dugaan penyebab (belum bisa diukur di HP): ratusan gambar tanah digambar ulang tiap bingkai, alokasi teks/daftar tiap bingkai, alokasi besar saat mencari jalur, waktu gerak tidak mengikuti vsync, animasi hanya 4 bingkai.
- [x] Tanah digambar ke potongan tersimpan, digambar ulang hanya bila berubah
- [x] Alokasi per bingkai dan per pencarian jalur dikurangi
- [x] Gerak memakai waktu `Choreographer`; minta refresh rate tertinggi
- [x] Animasi jalan dan kerja menjadi 8 bingkai

### Tahap 3 (angka adalah nilai awal)
| Bangunan | Biaya | Fungsi |
|---|---|---|
| Candi (sudah ada) | - | melatih warga (50 makanan); menampung 10 penduduk |
| Rumah | 30 kayu | +5 penduduk (maksimum 50) |
| Lumbung | 60 kayu | tempat antar hasil tambahan |
| Barak | 100 kayu, 50 batu | melatih prajurit (60 makanan, 20 emas) |

Stok awal 100 kayu dan 100 makanan. Prajurit bisa dipilih dan digerakkan; bertarung baru di tahap 4. Melayu tetap diam (tahap 5).
- [x] `inti/`: bangunan, penempatan, pembangunan, antrean latih, batas penduduk, simpan/pulihkan, uji
- [x] Sprite: lumbung, barak, fondasi, prajurit, animasi membangun
- [x] `app/`: menu bangun dan latih, pratinjau letak, bilah kemajuan, penduduk
- [x] Build PR berhasil; catatan diperbarui
- [x] Sungai: tidak menimpa bangunan ibu kota, tersambung sampai laut (ada uji)
- [x] Dicoba di HP oleh pemilik

## Selesai (PR #4): tahap 4 (pertempuran)
Ditulis sebelum eksekusi, 2026-12-22, Claude Sonnet 5.6. **Cabang:** `tahap-4-pertempuran` (sudah digabung).

- Melayu mendapat warga, prajurit, candi, dan rumah yang bisa diserang. Mereka hanya membalas bila diserang atau didekati prajurit; membangun dan menyerang sendiri baru di tahap 5.
- Ketuk lawan atau bangunannya untuk menyerang. Prajurit diam otomatis melawan musuh yang dekat.
- Darah (bilah nyawa), mati, bangunan roboh menjadi puing dan jalannya terbuka.
- Menang dan kalah belum (tahap 5).
- [x] `inti/`: pihak, nyawa, serang, balas, mati, roboh, simpan/pulihkan, uji
- [x] Sprite: serang, prajurit Melayu, jasad, puing
- [x] `app/`: ketuk untuk menyerang, bilah nyawa, tampilan lawan
- [x] Build PR berhasil; catatan diperbarui
- [x] Dicoba di HP oleh pemilik

## Selesai (PR #9): tahap 5 (lawan komputer) dan tumbuh kembali
Ditulis sebelum eksekusi, 2026-12-22, Claude Sonnet 5.6. **Cabang:** `tahap-5-lawan` (draft PR ke `main`). Agent lain: lanjutkan di cabang itu. Jangan gabungkan tanpa persetujuan pemilik.

- Lawan komputer mulai setara dengan pemain: mengumpulkan sumber daya, membangun, melatih, lalu menyerang bergelombang (serangan pertama tidak sebelum 7 menit).
- Menang bila candi lawan roboh, kalah bila candi sendiri roboh.
- Pemain memilih Sriwijaya atau Melayu; lawannya yang satu lagi.
- Pohon dan semak tumbuh lagi: **diambil alih tahap 4b** (akan masuk `main`), jangan dikerjakan ulang. Gabungkan `main` ke cabang tahap 5 sebelum menyentuh `inti/`.
- [x] `inti/`: dua pihak setara, komputer, menang/kalah, pengejaran tidak tersentak, simpan/pulihkan, 62 uji lulus
- [x] Sprite: animasi kerja Melayu, lumbung dan barak Melayu, tempur 12 bingkai, jatuh
- [x] `app/`: pilih kerajaan, layar menang/kalah, gambar kedua pihak, peringatan diserang, kilatan kena pukul; komputer berhenti saat aplikasi tidak tampak
- [x] Build PR berhasil; catatan diperbarui
- [x] Dicoba di HP oleh pemilik

## Selesai (PR #5): tumbuh ulang dan pangan (tahap 4b)
Ditulis sebelum eksekusi, 2026-12-22, Claude Sonnet 5.6. **Cabang:** `tahap-4b-pangan` (sudah digabung).

- Semak buah dan pohon yang habis menjadi tunas, lalu tumbuh lagi di tempat yang sama (ditunda bila ada unit atau bangunan).
- Gunung (emas dan batu) tidak pernah habis; tambang di luar gunung tetap bisa habis.
- Kebun, sawah, peternakan: digarap warga (ketuk dengan warga terpilih), makanannya tidak habis, diantar ke candi atau lumbung.
- [x] `inti/`: tumbuh ulang, gunung tak habis, ladang, simpan/pulihkan, uji
- [x] Sprite: tunas, semak gundul, kebun, sawah, peternakan
- [x] `app/`: tombol bangunan dua baris, garap ladang, gambar tunas
- [x] Build berhasil, digabung ke `main`, catatan dirapikan
- [x] Dicoba di HP oleh pemilik

Angka awal: semak tumbuh lagi 90 detik, pohon 150 detik. Kebun 40 kayu (laju 1x), sawah 70 kayu (1,4x), peternakan 100 kayu dan 20 batu (1,8x). Karena gunung tidak habis, gunung juga tidak bisa lagi dibuka menjadi jalan.

## Selesai (PR #6): revisi 4b (tahap 4c)
Ditulis sebelum eksekusi, 2026-12-23, Claude Sonnet 5.6. **Cabang:** `tahap-4c-revisi` (sudah digabung).

- Tunas semak dan pohon: 420 detik.
- Petak gunung (emas, batu): 2500, lalu habis dan terbuka jadi dataran.
- Ladang punya persediaan (kebun 200, sawah 350, peternakan 500). Kosong: warga penggarap otomatis mengisi ulang (setengah biaya kayu dipotong sendiri; menunggu bila kayu kurang), lalu panen lagi.
- [x] `inti/` dan uji
- [x] Sprite ladang kosong
- [x] `app/`
- [x] Build PR berhasil (PR #6); catatan diperbarui
- [x] Isi ulang otomatis; digabung ke `main`
- [x] Dicoba di HP oleh pemilik

## Selesai (PR #7): kerja di dalam ladang (tahap 4d)
Ditulis sebelum eksekusi, 2026-12-23, Claude Sonnet 5.6. **Cabang:** `tahap-4d-ladang` (sudah digabung).

- Ladang tidak lagi menghalangi jalan (tetap tidak bisa ditimpa bangunan); penggarap berdiri di petak dalam ladang.
- Isi ulang gratis, lamanya tetap (kebun 20, sawah 25, peternakan 30 detik) selama ada yang mengurus; warga tampak mencangkul atau memberi pakan.
- [x] `inti/` dan uji
- [x] Teduhan peternakan sebagai gambar terpisah
- [x] `app/`
- [x] Build PR berhasil (PR #7); catatan diperbarui
- [x] Digabung ke `main`
- [x] Dicoba di HP oleh pemilik

## Selesai (PR #8): cheat dan catatan rilis (tahap 4e)
Ditulis sebelum eksekusi, 2026-12-23, Claude Sonnet 5.6. **Cabang:** `tahap-4e-cheat` (sudah digabung).

- Pengaturan, tombol Cheat (sandi 1234, atas permintaan pemilik): saklar sumber tak terbatas dan bangun gratis; tombol +5 warga dan +5 prajurit (melewati batas rumah, maksimum 100 unit).
- `app/src/main/assets/catatan_rilis.txt`: dibawa di APK dan diterbitkan sebagai `catatan.txt` di rilis.
- [x] `inti/` dan uji
- [x] `app/` dan workflow
- [x] Build PR berhasil (PR #8); catatan diperbarui
- [x] Digabung ke `main`; `catatan.txt` terbit di rilis
- [ ] Dicoba di HP oleh pemilik

## Rencana

### Tahap 1: peta dan kamera
- [x] Peta Nusantara 192 x 74 petak (laut, pantai, dataran, hutan, gunung)
- [x] Penanda 7 kerajaan
- [x] Geser, cubit zoom, ketuk untuk info
- [x] Portrait dan landscape
- [x] APK otomatis lewat GitHub Actions
- [x] Dicoba di HP oleh pemilik

### Tahap 2a: wilayah Sumatera dan warga
- [x] Peta Nusantara punya tombol untuk bermain di Sumatera
- [x] Peta Sumatera 120 x 120 petak: Bukit Barisan, Danau Toba, sungai Musi, Batanghari, Kampar
- [x] Ibu kota Sriwijaya (pemain) dan Melayu (calon lawan)
- [x] 6 warga: pilih satu, blok banyak, pilih semua, seret ke tujuan
- [x] Cari jalur A*; sungai dan hutan memperlambat
- [x] Dicoba di HP oleh pemilik

### Tahap grafis
- [x] Tampilan isometrik di layar wilayah (peta Nusantara masih gaya lama)
- [x] Sprite warga 8 arah dengan animasi jalan; pohon, kelapa, gunung, rumah panggung, candi
- [x] Tekstur tanah dan tepian halus; skala orang simbolis
- [x] Dicoba di HP oleh pemilik
- [x] Revisi: gunung, pohon, bangunan diperbesar
- [x] Bangunan dan pakaian berbeda untuk Sriwijaya dan Melayu; 5 warga Melayu (diam, belum bisa diperintah)
- Air bergerak dan grafis layar Nusantara: selesai di tahap 7

### Catatan sejarah untuk desain (rekaan yang terinspirasi, bukan rekonstruksi)
- Sriwijaya: stupa bata ramping dari Stupa Mahligai (Muara Takus); rumah panggung gaya limas (bentuk limas yang dikenal sekarang berasal dari masa lebih kemudian); kain merah berbenang emas, bertelanjang dada.
- Melayu: candi bata berteras dari Muaro Jambi (atap ijuk rekaan); rumah beratap lengkung gaya Kajang Lako (juga lebih kemudian); kain panjang hijau, destar putih.
- Bukti pakaian dan rumah abad ke-7 sampai 13 sangat terbatas.

### Tahap 2b: sumber daya
- [x] Kumpulkan kayu, makanan, emas, batu (antar ke candi, pindah otomatis bila sumber habis)
- [x] Tampilan jumlah sumber daya
- [x] Dicoba di HP oleh pemilik

### Tahap 3: bangunan
- [x] Rumah (batas penduduk), barak, lumbung
- [x] Melatih warga dan prajurit

### Tahap 4: pertempuran
- [x] Menyerang, darah, mati, merobohkan bangunan

### Tahap 5: lawan komputer
- [x] AI membangun dan menyerang
- [x] Menang dan kalah, pilih kerajaan

### Tahap 6: polesan
- [x] 6a: menu dan simpan game
- [x] 6b: suara
- [x] 6c: naik zaman

## Keputusan
- Permainan berlangsung di peta per wilayah kerajaan, bukan di seluruh Nusantara. Peta Nusantara menjadi layar pemilihan wilayah. Peta yang lebih besar dipertimbangkan setelah semua tahap selesai.

## Keputusan terbuka
- Fitur kapal direncanakan pemilik (2026-12-24); rancangan dan tahapnya belum dibahas.
- Belum ditentukan (usulan ada di `RANCANGAN.md`): bonus tiap kerajaan, apakah antarpulau butuh kapal (dan di tahap berapa).
- Kerajaan yang ditandai berasal dari zaman berbeda; ini disengaja sebagai game, bukan peta sejarah.

## Kendala yang pernah dihadapi
| Kendala | Penyelesaian |
|---|---|
| Repositori memakai SHA-256, `actions/checkout@v4` gagal ("couldn't find remote ref") | Clone manual di workflow. Jangan diganti kembali ke `actions/checkout`. |
| Lingkungan kerja AI tidak punya Android SDK dan tidak bisa mengunduh paket | APK dibangun di GitHub Actions. Logika `inti/` bisa diuji lokal dengan `kotlin-compiler-embeddable` dari folder `lib` Gradle. |
| Rilis gagal di `main`: "no git remotes found" (kode diambil lewat `git fetch` tanpa remote) | `GH_REPO` diisi pada langkah penerbitan. Langkah ini tidak diuji oleh build PR; cek hasil build `main` setelah menggabungkan. |
| `gh release view` (GraphQL) ditolak di sesi Claude Code | Pakai `gh api repos/yourbestregard/era-of-nusantara/releases/tags/uji`. |
| PR tidak dirakit sesudah push: GitHub melewatkan kirimannya, sehingga PR #19 tertinggal di commit lama (2026-12-28 23:44) | Sesudah push, cocokkan `gh api repos/yourbestregard/era-of-nusantara/pulls/N --jq .head.sha` dengan `git rev-parse HEAD`. Bila berbeda, build-nya belum berjalan; kiriman berikutnya menyusulkannya. |

## Keterbatasan yang diketahui
- Perang dua komputer yang sama kuat, tanpa campur tangan pemain, bisa berlangsung lebih dari dua jam begitu kota keduanya penuh; mereka tetap saling menyerang. Diukur 2026-12-28 dengan Lindungi Datu: 4 dari 19 perang tingkat Sulit dan Sangat sulit dengan telik sandi, anjing, dan dukun, 1 dari 16 tanpa ketiganya. Mengurangi anjing atau dukunnya saat perang berlarut sudah dicoba dan tidak membantu.
- Lag saat zoom out dikerjakan lagi di PR #1 (2026-12-26; pemilik memastikan lagnya di Motorola Edge 60 Fusion), belum dicoba di HP. Riwayat: (laporan pemilik 2026-12-24, Poco X8 Pro Max). PR #23 belum cukup (dicoba pemilik di build 87): masih lag, terutama saat digeser dalam keadaan zoom out. Ditunda; penyebab belum diukur, ukur dulu sebelum mengubah lagi.
- AI belum bisa menjalankan tampilan di HP atau emulator; pengujian tampilan dilakukan pemilik.
- Garis pantai disederhanakan; pulau kecil banyak yang tidak ada.
- Simpan game hanya satu tempat (otomatis). Simpanan dibuang bila bentuk datanya berubah di versi baru (`VERSI_SIMPAN`).

## Catatan kerja (terbaru di atas)
- **2026-12-29** (Claude Opus 5.6): Mode bangun dan objek terpilih lebih jelas. `Permainan.lahanBangun` menggantikan `petakSah` dan menandai seluruh tanah kota; dengan `Pandangan` hanya petak di layar yang dihitung (sekitar 1 milidetik di komputer untuk 1.681 petak), jadi thread lumbung di luar zona bisa memakainya untuk seluruh peta. Orang yang sedang berjalan tidak dihitung supaya tandanya tidak berkedip, dan orang lawan yang tidak tampak tidak dibocorkan; ceklisnya tetap memakai `bisaBangun`, dan alasannya kini menyebut bila yang menghalangi hanya orang. Warnanya digambar di tanah, di bawah bangunan dan pohon (sempat dicoba di atasnya: seluruh kota tampak kemerahan), sebagai persegi yang digabung, bukan bitmap satu piksel per petak, karena bitmap itu tergambar kabur di batas petaknya. Letak ceklis dan silang di `TombolRancangan`; di garis pagar yang lebar keduanya turun ke bawah garis supaya ujungnya tetap bisa ditarik. Tombol Lepaskan dan Urung milik tuah candi tetap di bawah karena bukan bangunan. Garis tepi (`GarisTepi`, `Siluet`) dibuat sekali per gambar dan perbesaran, dengan jatah 4 milidetik tiap bingkai. 560 uji `inti` lulus; game aslinya dipotret lewat Robolectric, tegak dan mendatar, siang dan malam, dekat dan jauh. Belum dicoba di HP, termasuk kelancarannya.
- **2026-12-29** (Claude Opus 5.6): Warga menganggur, jumlah pengumpul, dan pilihannya di Pengaturan, di cabang `claude/project-thread-8da2br`. Aturannya di `Senggang.kt`; rancangannya di bagian teratas berkas ini. Muatan yang jenisnya lain kini disetor dulu bagi semua warga, juga warga bot; sebelumnya hilang. Pilihannya perintah room baru (`CARI_KERJA`), dan simpanan naik ke versi 17 (versi lama tetap terbuka). Bar atas saat tegak lebih tinggi 6 dp supaya memuat angkanya. 560 uji lulus. Diperiksa lewat Robolectric: tegak, mendatar, layar 360 dp, dan bahasa Inggris; di room dengan server lokal, hanya kerajaan yang mengubah pilihannya yang berubah, di kedua HP, tanpa selisih. Alatnya di berkas proyek, `alat/robolectric/uji35`. Langkah berikutnya: digabung atas persetujuan pemilik, lalu dicoba di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Usulan sepuluh unit baru dalam tiga paket ditulis di `RANCANGAN.md`; menunggu pilihan pemilik. Kode tidak berubah. Kuda, tameng, dan bedil diadu di salinan kode, satu pertarungan tiap pasangan; tujuh lainnya belum dicoba karena memerlukan aturan baru.
- **2026-12-29** (Claude Opus 5.6): PR #31 (tampilan saat HP diputar) digabung atas pilihan pemilik dan terbit sebagai build 323. Diperiksa: `Kedatuan.apk`, salinannya, dan arsip `build-323` sama persis, sertifikat kuncinya sama dengan build 316, `versi.txt` berisi 323, dan `perubahan.txt` serta `perubahan_en.txt` memuat barisnya. Langkah berikutnya: pemilik mencobanya di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Tampilan tetap pas saat HP diputar selagi terbuka. Sebabnya: `MainActivity` tidak dibuat ulang saat diputar, sedangkan lebar jendela `Panel` dihitung dalam piksel dari ukuran layar saat dibuka, dan kabar perputaran ke jendela dialog tidak dijamin Android (dugaan, tidak bisa dipastikan tanpa HP). Sekarang jendelanya selebar layar dan kotaknya diukur di `onMeasure` dari ruang yang ada; `MainActivity.onConfigurationChanged` memanggil `Panel.diputar`. Tinggi jendelanya sengaja `WRAP_CONTENT` (yang setinggi layar meminta semua ruangnya lewat bingkainya), karena jendela yang `MATCH_PARENT` dua arah dianggap layar penuh oleh Android dan bisa memunculkan lagi bilah sistem. Statistik membagi kartunya ke satu atau dua kolom menurut ruang itu. `LayarBersiap` dan `LayarEditor` memeriksa arah layar saat tampil lagi, sebab layar yang sedang tertutup (misalnya room selagi pemilik memilih peta) tidak dikabari. Editor peta tetap memperlihatkan seluruh peta. Panel baru cukup memakai `Panel.tampil`; jangan menghitung ukuran dari `displayMetrics` saat dibuka. Diperiksa di Robolectric dengan letak jendela Android 15: 26 tampilan, dua arah, dua ukuran layar, dengan dan tanpa kabar ke dialognya. Kode lama, di ukuran HP pemilik: Statistik, isian nama, editor peta, dan room yang tertutup selagi diputar selalu berbeda; Cara bermain dan obrolan berbeda bila dialognya tidak dikabari. Di layar 360 dp: 6 dari 9 panel, atau semuanya bila tidak dikabari. Kode baru sama semua, dan di ukuran HP pemilik panel yang baru dibuka tidak berubah sepiksel pun dari build 316. Alatnya di berkas proyek, `alat/robolectric/uji34`. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): PR #29 dan #30 (halaman "Dukung Kedatuan" dan keterangan Mastercard) digabung atas permintaan pemilik; kedua halaman di situs sama persis dengan di `main`, dan tombol Sponsor sudah dilihat pemilik di GitHub. PR #29 ikut merakit build 320 yang isi gamenya sama dengan build 316: `Kedatuan.apk`, salinannya, dan arsip `build-320` sama persis, dan `versi.txt` berisi 320. PR #30 tidak merakit APK.
- **2026-12-29** (Claude Opus 5.6): Halaman "Dukung Kedatuan" di situs (`dukung.html` dan `support.html`), dituju tombol Sponsor lewat `.github/FUNDING.yml` dan ditautkan dari kaki situs serta README. Kode bank 028 dicocokkan dengan [artikel OCBC](https://www.ocbc.id/en/article/2026/07/27/kode-bank-ocbc); nomor dan nama disalin persis dari pesan pemilik. Diperiksa di Chromium pada lebar 320, 412, 915, dan 1366 piksel: tidak ada yang keluar layar, tombol salin menyalin nomor yang benar, dan semua tautan dalam situs hidup. Dua uji baru di `TentangTest`. Game tidak berubah, tetapi menggabungkannya tetap merakit build baru karena ujinya ada di `inti/`. Langkah berikutnya: digabung atas pilihan pemilik, lalu tombol Sponsor diperiksa di GitHub; bila belum tampak, pemilik menyalakannya di Settings, Features, Sponsorships.
- **2026-12-29** (Claude Opus 5.6): Repositori dilepas dari jaringan fork oleh pemilik. Dokumentasi GitHub menyebut PR, komentar, dan bintang akan hilang, tetapi ternyata semuanya utuh dan ID repositorinya tetap. Dibandingkan dengan cadangan yang dibuat beberapa menit sebelumnya: ref git, isi PR, dan sidik jari semua berkas rilis sama. Build 317 dan Pages 23 dijalankan dengan tangan untuk memastikan Actions, kunci rilis, dan situs tetap jalan; build 317 tidak diterbitkan, jadi rilis terakhir tetap 316. Tidak ada yang perlu dipasang lagi. Cadangannya tetap di berkas proyek, `cadangan-kedatuan/`.
- **2026-12-29** (Claude Opus 5.6): PR #27 (tombol layar "Cara bermain") digabung atas pilihan pemilik dan terbit sebagai build 316. Diperiksa: `Kedatuan.apk`, salinannya, dan arsip `build-316` sama persis, sertifikat kuncinya sama dengan build 314, `versi.txt` berisi 316, dan `perubahan.txt` serta `perubahan_en.txt` memuat barisnya. Langkah berikutnya: pemilik mencobanya di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Tombol layar "Cara bermain" tidak lagi terpotong saat tegak. Jendela panel yang setinggi layar kini `MATCH_PARENT` dengan jarak 12 dp di atas dan bawah, bukan `heightPixels - 24 dp`, jadi sistem sendiri yang mengurangi lubang kamera dan bilah tombol. Robolectric tidak mengenal lubang kamera, maka letak jendelanya dihitung dengan `WindowLayout` milik Android 15: kode lama menghasilkan tombol terpotong di tempat yang sama dengan tangkapan layar pemilik (atas tombol di piksel 2641, di tangkapan layar sekitar 2651), kode baru memuat semuanya. Alatnya di berkas proyek, `alat/robolectric/uji33/`. `inti/` tidak berubah. Langkah berikutnya: digabung atas persetujuan pemilik, lalu dicoba di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Pilihan bahasa Inggris. Sekitar 1.600 pasang teks ditulis berdampingan di kodenya (`Bahasa.kt`), jadi tidak ada berkas terjemahan yang bisa tertinggal; `BahasaTest` membaca semua sumber `inti/` dan `app/` dan gagal bila ada teks pemain yang belum berpasangan. Bahasa tidak masuk simpanan, sidik jari, atau pesan room, dan pesan server diterjemahkan di HP, jadi server di Altare tidak perlu dipasang ulang dan dua HP berbeda bahasa tetap sejalan (diuji). Di layar awal, tombol Pengaturan diberi keterangan "Language" supaya yang tidak bisa berbahasa Indonesia menemukannya. README dan situs punya halaman Inggris (`README.en.md`, `situs/en.html`), dengan foto dan video yang direkam ulang dari game berbahasa Inggris pada adegan yang sama. `apk.yml` menerbitkan `perubahan_en.txt`. Diperiksa lewat Robolectric dalam bahasa Inggris, tegak dan mendatar: layar awal, pengaturan, panduan, persiapan, permainan, statistik, layar akhir, room, dan editor peta. Langkah berikutnya: digabung atas izin pemilik, lalu dicoba di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): PR #25 (cheat baru, berisi juga PR #24: game tanpa musik) digabung atas persetujuan pemilik dan terbit sebagai build 310. Diperiksa: `Kedatuan.apk`, salinannya, dan arsip `build-310` sama persis, sertifikat kuncinya sama dengan build 308, `versi.txt` berisi 310, dan `perubahan.txt` memuat kedua barisnya. Langkah berikutnya: pemilik mencobanya di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): PR #26 (tombol Peta) digabung atas persetujuan pemilik dan terbit sebagai build 308. Diperiksa: `Kedatuan.apk`, salinannya, dan arsip `build-308` sama persis, dan `perubahan.txt` memuat barisnya. Langkah berikutnya: pemilik mencobanya di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Cheat diperbarui di cabang `claude/project-thread-s77vww`. Isinya satu enum `Cheat` di `inti/`, disimpan sebagai satu angka di tiap kerajaan (simpanan versi 16; versi lama tetap terbuka beserta dua cheat lamanya). Dengan bangun instan warga tidak disuruh datang, jadi pekerjaannya tidak terputus, kecuali untuk ladang yang langsung digarap. Cheat tetap tidak ada di room, jadi tidak lewat `Penyuruh`. `tambahPasukan` kini hanya untuk uji. 535 uji lulus; menunya dicoba lewat Robolectric di layar tegak dan mendatar. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Game tanpa musik. Pemutar musik (`MediaPlayer`) hilang dari `Suara`; `Suara.rumpun` tinggal menentukan tanda bunyi. `Suara` kini dibuat di `onCreate`, karena dulu ikut termuat lewat pemutar musik. Tanda kejadian dibuat ulang oleh `tanda()` di `tools/buat_suara.py` tanpa rekaman: ketukan batang kayu (Sriwijaya) dan bambu (Melayu), debap langkah, dan sorak orang banyak yang tidak selaras. Kerajaan lain runtuh kini berbunyi bangunan roboh, bukan bunyi zaman baru, karena bunyi itu sekarang sorak. Diperiksa lewat spektrogram: garis nada yang bertingkat sudah tidak ada. `tuah_kutukan`, `tuah_amuk`, dan `tuah_badai` tidak memuat musik dan berkasnya tidak diganti; menjalankan skripnya lagi menghasilkan acakan yang sedikit lain. Assets berkurang 2,3 MB.
- **2026-12-29** (Claude Opus 5.6): Tombol Peta sekali tekan. Di `TampilanWilayah`, peta besar kini dibuka di `selesai` (jari diangkat di tombol yang sama), bukan saat jari turun. Di `PetaBesar.ketuk`, ketukan di tempat kosong tidak lagi menutup, dan "Tutup" serta nama kerajaan baru berlaku bila jari turun dan diangkat di tempat yang sama. Diperiksa dengan sentuhan sungguhan di aplikasi asli lewat Robolectric, tegak dan mendatar: kode lama gagal pada tekan singkat, kode baru lulus ke-13 pemeriksaannya (`alat/robolectric/uji32/` di berkas proyek). `inti/` tidak berubah. Langkah berikutnya: pemilik memilih digabung atau tidak. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): PR #23 digabung atas pilihan pemilik, dengan squash supaya versi video yang bermusik tidak masuk riwayat `main`. Diperiksa sesudahnya: berkas yang disajikan situs sama persis dengan yang di repositori, video berputar tanpa jalur suara, semua gambar termuat di lebar 1280 dan 390 piksel, dan README memuat semua gambarnya. Tidak ada build baru karena kode game tidak berubah. Tulisan "Musik Daerah" di situs masih ada dan dikerjakan di cabang game tanpa musik.
- **2026-12-29** (Claude Opus 5.6): Visual gameplay untuk README dan situs. Semuanya direkam dari aplikasi asli lewat Robolectric dengan gambar tanpa wajah (PR #22), bukan gambar rekaan. Alat perekam dan penyusunnya disimpan di berkas proyek (`alat/robolectric/cuplikan/`), supaya bisa direkam ulang saat tampilan game berubah. Kode game tidak disentuh, jadi tidak ada build baru; situs terbit sendiri begitu PR-nya digabung. Videonya semula bermusik; musiknya dibuang atas permintaan pemilik tanpa menyandikan ulang gambarnya.
- **2026-12-29** (Claude Opus 5.6): PR #22 digabung atas pilihan pemilik dan terbit sebagai build 297. Diperiksa sesudahnya: `Kedatuan.apk` dan salinannya sama persis, sertifikat kuncinya sama dengan build 295, ke-17.181 berkas gambarnya sama dengan yang di repositori, dan situs memuat gambar baru (`pages.yml` dijalankan dengan tangan karena berkas yang berubah lebih dari 300). Langkah berikutnya: pemilik memperbarui game lewat tombolnya dan melihatnya di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Semua orang dan hewan tanpa wajah. Yang diubah skripnya, lalu semua gambar orang, hewan, dan kapal dibuat ulang dan dibandingkan satu per satu dengan yang lama: 11.975 berkas berubah, ukuran dan titik kakinya (`jangkar.txt`) tetap, dan yang berbeda hanya kepala dan haluan. Moncong putih, moncong merah muda, loreng dahi, dan kancing kekang kuda ikut dihapus karena dari jauh masih terbaca sebagai wajah atau mata; kuda tunggang kini memakai pita kekang. Lambang tuah, kepala balok pendobrak, dan tongkat dukun tidak bermata lagi, dan tanda telik sandi (`LukisSandi.tudung`) menjadi tudung kosong. Gambar di situs disusun ulang dari sprite baru dengan letak yang sama. Aturannya di `AGENTS.md`, "Tanpa wajah". Dua kesalahan lama di skrip dibetulkan: `buat_gambar.py` tanpa argumen berhenti di `kebun` karena ada dua fungsi bernama `tanah`, dan `gambar_kota.py` tanpa argumen berhenti karena menganggap kampung merdeka sebuah kerajaan. Permainan, kota, datu, tuah, telik sandi, layar awal, dan panduan dipotret lewat Robolectric. Langkah berikutnya: pemilik memilih digabung atau tidak. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): PR #21 digabung atas pilihan pemilik dan terbit sebagai build 295, build pertama bernama `id.kedatuan.game`. Diperiksa: `Kedatuan.apk` dan salinannya sama persis, sidik jari kuncinya sama dengan build sebelumnya, `catatan.txt` diawali pemberitahuan pindah, dan situs memuat cara pindahnya. Langkah berikutnya: pemilik memasangnya di HP. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Package name menjadi `id.kedatuan.game`. Hanya `applicationId`; kode tetap `id.aon.*`. Akibat bagi pemain: aplikasinya terpasang di samping yang lama; permainan tersimpan, pengaturan, peta buatan, dan kunci HP tidak ikut, jadi peta komunitas yang dikirim dari aplikasi lama tidak bisa diperbarui atau dihapus dari yang baru (server mengenali pembuat dari kunci itu). Aplikasi lama (build 293 ke bawah) akan terus menawarkan pembaruan, maka `catatan.txt` yang dibacanya selalu diawali pemberitahuan pindah; aplikasi baru membaca `perubahan.txt`. Build 293 diperiksa: rilis `uji` dan situs sudah menunjuk ke repositori `Kedatuan`. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Semua tautan mengikuti nama repositori baru, `yourbestregard/Kedatuan`: tombol pembaruan, README, situs (sekarang di https://yourbestregard.github.io/Kedatuan/), dan panduan AI. Tautan ke repositori asal `bhinneka45/Era-of-Nusantara` tetap. Diperiksa: alamat unduhan lama masih dialihkan GitHub, jadi build 291 ke bawah tetap bisa memperbarui; alamat situs lama sudah tidak ada. Sesi Claude yang memakai nama lama tetap harus menulis nama lama di `gh api`.
- **2026-12-29** (Claude Opus 5.6): PR 16 digabung ke `main` dan terbit sebagai build 291. Diperiksa sesudahnya: rilis `uji` memuat `Kedatuan.apk` dan salinannya `AgeOfNusantara.apk` yang sama persis, sidik jari kuncinya sama dengan build 288, dan situsnya sudah bernama Kedatuan tanpa gambar rusak. Langkah berikutnya: pemilik mencoba di HP, lalu mengganti nama repositori di Settings GitHub, baru tautan di `Pengaturan.kt`, README, `situs/`, dan `AGENTS.md` disesuaikan. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Gaya Lontar disatukan dengan tahap 27, 28, dan 29. Tombol dan cap kini lewat `Perabot.warnai` dan `isiCap`, jadi warna tulisannya selalu mengikuti warna latarnya. Bilah atas dan palet editor berada di atas bilah daun; "Terima damai" hijau di kartu maupun di layar statistik. Baris panjang di kartu bangunan, pesan, dan keterangan permainan tersimpan disambung ke baris berikutnya, tidak lagi dikecilkan sampai sulit dibaca. Nama panjang di tombol bergambar ("Pengawal Batanghari", "Zaman Kemaharajaan") ditulis dua baris. Peta buatan di layar persiapan tidak lagi terpotong saat mendatar. Tabib (tahap 27e) ikut disatukan; panduan, kartu balai tabib, dan lingkarannya di medan sudah terbaca tanpa diubah. 526 uji `inti/` lulus; semua layar dipotret tegak dan mendatar di komputer. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): PR #17, #18, dan #19 digabung ke `main` atas izin pemilik dan terbit sekali sebagai build 288; dua penggabungan pertama ditandai `[skip ci]` supaya rilis `uji` tidak sempat berisi sebagian saja. Sesudah PR #17 masuk, GitHub menganggap PR #18 dan #19 bentrok karena riwayatnya bersilang, padahal git di sini menggabungkannya bersih; menggabungkan `main` ke cabangnya membereskannya. Isi `main` sama dengan yang diuji di PR #19 (526 uji), selain satu baris catatan. Modul server peta belum terpasang di Altare. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Unit tabib (PR #18) disatukan ke cabang editor peta; hanya catatan yang bentrok. Komputer tingkat Sulit memainkan lagi kesembilan peta dengan tabib: tujuh selesai dalam 13 sampai 38 menit permainan, Simpang Sungai dan Gugus Pulau belum selesai di menit ke-50 walau sudah ada kerajaan yang runtuh. Layar persiapan, simpan dan lanjutkan, serta room dua pemain diperiksa lagi lewat Robolectric, portrait dan landscape, tanpa selisih. 526 uji `inti/` lulus. Belum dicoba di HP.
- **2026-12-29** (Claude Opus 5.6): Tahap 27e, tabib. Aturannya di `Pengobatan.kt`: kekebalan ditanyakan `Sihir.kebal`, lama didampingi disimpan di `Warga.bebas` (masih simpanan versi 15), dan lepasnya memakai `Kejadian` yang sudah ada (`SIHIR_LEPAS` dengan `jumlah = 1`), jadi tidak ada `Perintah` atau bunyi baru. Selama didampingi, orang yang dikendalikan dan kerajaannya sendiri tidak bisa saling melawan (`gencatan`), termasuk menara. Bila pasukan dan tabib terpilih bersama lalu orang yang disihir diketuk, hanya tabib yang berangkat. Tombol Pasukan mengikutkan tabib, dan saat menyerang ia berhenti 4,5 petak di belakang sasaran. Komputer Sulit ke atas baru melatihnya sesudah mengenal dukun lawan (`JuruSandi.waspada`). Pertarungan percobaan (168 kali): tabib menghapus keuntungan dukun dengan biaya kira-kira sama dan sedikit merugikan bila lawan tidak punya dukun; angkanya di `RANCANGAN.md`. Tujuh perang antarkomputer berakhir seperti sebelumnya, satu di antaranya tetap belum selesai sesudah dua jam. Belum dicoba di HP.
- **2026-12-28** (Claude Opus 5.6): Tahap 30, gaya Lontar. Semua warna, huruf, dan panel diambil dari `Gaya`; urat daunnya ubin 8 KB yang diulang. Layar awal menjadi naskah lontar diam (`LayarAwal`); peta kota yang bisa digeser di sana dihapus karena isinya sama dengan peta di layar persiapan, begitu juga `Kamera` yang hanya dipakai olehnya. Saat mendatar dua bilah atas menyatu dan deret tombol bangunan berhenti sebelum tombol regu. Merah kini hanya untuk satu pilihan utama. Tepi hutan di dataran memakai bayangan (`tepi_teduh_*`), jadi garis lurus di sambungannya hilang; bayangan 21 bangunan pusat yang terpotong lurus juga diperbaiki. Dipotret lewat Robolectric tegak dan mendatar: layar awal, pengaturan, panduan, persiapan, room, obrolan, permainan siang dan malam, kartu bangunan, memindahkan, datu, tuah, peta besar, dan layar akhir. Beban gambar di komputer (400×890 dp, median 9 putaran): satu bingkai 37,8 ms sebelum dan 39,3 ms sesudah, perekaman perintah gambarnya 1,0 dan 1,1 ms; **belum diukur di HP**. 431 uji `inti/` lulus (dua uji `Kamera` ikut dihapus). Situs memakai warna, huruf, dan urat daun yang sama; diperiksa di lebar 1280 dan 390 piksel tanpa gambar rusak atau geser ke samping.
- **2026-12-28** (Claude Opus 5.6): Ikon baru, jung dan matahari di daun lontar (`tools/buat_logo.py`): ikon adaptif dua lapis yang aman dipotong bulat, lapisan satu warna untuk HP yang mewarnai ikon mengikuti tema, serta lambang di layar awal dan situs. Belum dilihat di HP.
- **2026-12-28** (Claude Opus 5.6): Nama game menjadi Kedatuan. Nama dan teks asal-usul di `inti/Tentang.kt`; `TentangTest` memeriksa nama di `strings.xml` dan kalimat yang sama di README dan situs. `applicationId` dan simpanan tetap bernama lama supaya versi yang terpasang bisa diperbarui; rilis `uji` memuat `Kedatuan.apk` dan salinannya bernama lama. Komentar kepala `server/nusantara/index.js` dibiarkan supaya sama persis dengan yang terpasang di Altare. 433 uji `inti/` lulus; layar awal dan Pengaturan dipotret lewat Robolectric, tegak dan mendatar; situs diperiksa di lebar 1280 dan 390 piksel.
- **2026-12-28** (Claude Opus 5.6): Tahap 28 disatukan dengan tahap 27 dan 29 (cabang PR #18, yang berisi PR #17). Simpanan tetap versi 15. `Peserta` kini menyimpan `tim` dan `titik`; peringatan lawan yang harus diseberangi laut menghitung daratan peta buatannya dan melewati yang setim. Satu kesalahan ditemukan dan dibetulkan: `Susunan.bagikan` menyusun kerajaan menurut urutan ditempatkan, bukan urutan peserta, sehingga permainan yang dimuat dari simpanan berbeda sidik jarinya bila bot di tengah daftar ditempatkan game. Baris kerajaan di layar persiapan kini menyebut titik yang akan dipilihkan game ("Titik 1, otomatis"), sama dengan yang tampak di peta. Komputer tingkat Sulit memainkan lagi kesembilan peta dengan satuan baru, delapan di antaranya dalam dua tim: tujuh selesai dalam 13 sampai 37 menit permainan; Simpang Sungai dan Gugus Pulau belum selesai di menit ke-50. Layar persiapan, room, editor, dan permainannya dipotret ulang lewat Robolectric, portrait dan landscape. 516 uji `inti/` lulus; server tidak berubah sejak 42 ujinya lulus. Belum dicoba di HP.
- **2026-12-28** (Claude Opus 5.6): Tahap 27 disatukan dengan tahap 29 (cabang PR #17). Simpanan menjadi versi 15 (14 = tim, 15 = telik sandi dan dukun); versi 8 sampai 14 tetap terbaca (simpanan 13 dan 14 sungguhan sudah dicoba terbuka dan berlanjut). Terhadap sekutu: samaran hanya menipu yang bermusuhan, penciuman anjing dan hasil mengintip ikut dibagi, penyusupan batal bila keduanya sudah berdamai, dan orang yang disihir kembali begitu berdamai. Dua kesalahan ditemukan dan dibetulkan. Pertama, dukun yang korbannya lepas karena berdamai mengira masih memegangnya (`Sihir.lepaskan`). Kedua, penjaga komputer yang bertemu lawan jauh dari posnya mengincarnya lalu melepasnya lagi di setiap langkah, sehingga kedua pihak diam berhadapan dan kotanya dianggap terkepung terus; kini penjaga hanya mengincar yang boleh dikejarnya atau yang sudah dalam jangkauannya (`Permainan.diLuarPos`), selain itu pulang. Uji barunya gagal pada kode lama. 498 uji `inti/` lulus; layarnya dipotret ulang lewat Robolectric, portrait dan landscape. Belum dicoba di HP.
- **2026-12-28** (Claude Opus 5.6): Tahap 27, tampilannya. Ketiga satuan digambar sekali untuk semua kerajaan (`tools/gambar_sandi.py`, 448 gambar, 1,2 MB), kain merahnya diwarnai `RupaKerajaan.pewarnaMerah`. Siapa yang tampak sebagai siapa selalu ditanyakan ke `Permainan.pemilikTampak`, juga oleh minimap; penonton dan yang sudah kalah melihat yang sebenarnya. Tanda samaran, cahaya mantra, tulisan bangunan yang dikacaukan, dan panel mengintip ada di `LukisSandi`. Pasukan yang disuruh memeriksa prajurit mencurigakan kini mengikutinya bila ia berjalan (`Warga.memeriksa`) dan langsung menyerang begitu dikenali. Bunyinya dibuat tanpa rekaman (`tools/buat_suara.py sandi`). 469 uji `inti/` lulus; dipotret lewat Robolectric, portrait dan landscape. Belum dicoba di HP.
- **2026-12-28** (Claude Opus 5.6): Tahap 27, logikanya. Tiga satuan `khusus` di `Pasukan.kt` dengan batas jumlah (`Latihan.batas`); mereka tidak ikut `berbaris` (gelombang komputer, merebut kampung, naik pangkat). `Sandi.kt`: telik sandi dianggap bukan lawan selama `Warga.tersamar(nomor)`, dan menyusup lewat perintah menyerang bangunan yang sudah ada, jadi tidak ada `Perintah` baru. `Sihir.kt`: `Warga.pihak` kini bisa berganti; pemilik aslinya di `Warga.asal`, dan pergantiannya selalu dilakukan sesudah semua orang bergerak supaya daftar unit tidak berubah di tengah jalan. `JuruSandi.kt` menjalankannya untuk komputer. Lawan atau bukan kini ditanyakan ke `Permainan.bermusuhan`. "Biksu" di usulan belum ada di game, jadi pelindung dari sihir adalah balai tabib. Simpanan versi 14; versi 8 sampai 13 tetap terbaca. Komputer Sulit ke atas kini boleh membangun balai tabib tanpa istana sejak Kemaharajaan, sebab istananya sering baru jadi sesudah 35 menit. Angkanya dari simulasi: dukun seharga 170 seimbang dalam regu kecil, unggul melawan gajah dan pemanah, dan kalah oleh gerombolan prajurit seharga sama.
- **2026-12-28** (Claude Opus 5.6): Tahap 29, tampilannya. Tim dipilih lewat tombol berwarna di daftar kerajaan dan di kartunya (`RupaTim`), dengan pilihan sekaligus: Semua netral, Dua tim, Semua melawanku, dan di room Pemain lawan bot. Tombol statistik ada di sebelah lama bermain dan membuka `PanelStatistik`, yang diperbarui terus selama permainan berjalan; layar lebar memakai dua kolom. Tawaran damai tampil sebagai kartu di kiri atas (`TampilanWilayah.gambarTawaran`). Bila damai akan mengakhiri permainan, pemain ditanya dulu. Garis nyawa sekutu biru, mengetuk sekutu tidak lagi menyerangnya, dan baris atas hanya menampilkan lawan. Yang kerajaannya runtuh tetapi timnya masih bertarung melihat "Runtuh", bukan "Kalah", dan ikut menang bila timnya menang. Dipotret lewat Robolectric di layar tegak dan mendatar; belum dicoba di HP, dan tim di room belum dicoba dengan dua HP.
- **2026-12-28** (Claude Opus 5.6): Tahap 29, logikanya. Kebenarannya ada di `Hubungan.kawan` (satu bit tiap kerajaan yang berdamai, dua arah); tim hanya sebutannya. Semua yang dulu bertanya "bukan milikku?" kini bertanya `Permainan.bermusuhan(a, b)`: sasaran, gerbang (`Peta.dibukakan`), kabut (pandangan dibagi dengan menulis bit sekutu), tuah, kampung, cukai, dan syarat menang. Permusuhan yang dinyatakan baru berlaku 30 detik kemudian; tawaran damai hangus sesudah 60 detik dan yang ditolak menunggu 90 detik. Komputernya di `JuruDamai` (menjawab, mengajukan, mengingkari, membantu sekutu). Simpanan versi 14; versi 13 sudah dicoba terbuka dan berlanjut. Di room, tim dititipkan di pilihan yang sudah diteruskan server (`TimRoom`), jadi server tidak perlu dipasang ulang. Prajurit penjaga komputer yang hanya lewat tidak lagi memindahkan pos jaganya saat berdesakan (`Permainan.menepi`).
- **2026-12-28** (Claude Opus 5.6): Tahap 28, editor peta dan peta komunitas. Halaman "Peta buatan" (`LayarPeta`) memuat peta bawaan, kiriman pemain, dan buatan sendiri; `LayarEditor` dengan `KanvasEditor` menggambar petanya sama seperti di permainan bila dekat, dan satu bitmap miring bila jauh supaya tetap lancar. Jari kedua yang menyusul dalam 0,22 detik membatalkan goresan, jadi mencubit tidak meninggalkan coretan. Pekerjaan yang belum disimpan ditulis ke draf 0,5 detik sesudah tiap perubahan. Isi peta di server tidak pernah berubah: memperbarui peta memberinya kode baru, sehingga HP yang menyimpan isi lama tidak berselisih di room. Peta ditulis di kepala simpanan (`AONP`), jadi `Keadaan.VERSI` tetap. Danau tidak bisa dilayari (kapal hanya berjalan di laut terluas), maka syarat "saling terjangkau" juga hanya menghitung laut terluas. Bot tingkat Sulit memainkan kesembilan peta bawaan: tujuh selesai dalam 13 sampai 46 menit permainan, Simpang Sungai dan Rawa Seribu Kubangan belum selesai di menit ke-50 walau sudah ada kerajaan yang runtuh. Diperiksa dengan aplikasi asli lewat Robolectric, portrait dan landscape: melukis, mencubit, melengkapi, mengirim ke server lokal, draf, main sendiri, simpan dan lanjutkan, serta room berisi dua pemain di peta komunitas yang diunduh pemain kedua (tanpa selisih). 455 uji `inti` dan 42 uji server lulus. Belum dicoba di HP, dan modul server baru belum dipasang di Altare; sebelum itu tab Komunitas dan peta di room belum bisa dipakai.
- **2026-12-28** (Claude Opus 5.6): Usulan gaya tampilan, nama, dan ikon baru selesai dibuat sebagai gambar contoh, menunggu pilihan pemilik. Hanya catatan yang berubah; kode, nama, dan tautan belum disentuh.
- **2026-12-28** (Claude Opus 5.6): Situs mengikuti tahap 22 sampai 26, diperiksa di lebar 1280 dan 390 piksel tanpa gambar rusak atau geser ke samping. `/health` modul server kini memuat `"aturan":true`, jadi bisa dilihat apakah server sudah meneruskan pilihan permainan; 32 uji server lulus. Modulnya disiapkan untuk dipasang pemilik di Altare. APK sekarang 88 MB (dari 66 MB), terutama karena gambar datu, kampung, dan kawanan liar.
- **2026-12-28** (Claude Opus 5.6): Tahap 26, tampilannya. Semua rupa tuah digambar `LukisTuah` dari gumpalan bergradasi, garis, dan lambang kerajaannya yang rebah di tanah, jadi tidak perlu sprite baru selain lambang dan kawanan liar. Geraknya mengikuti `TuahAktif.umur`, bukan jam HP, sehingga berhenti saat dijeda. Daerahnya hanya tampak bila tuahnya sendiri atau pusatnya sedang terlihat; hitung mundur dan kabar pelepasannya tampil untuk semua. Selagi membidik (`TampilanWilayah.bidikan`), ketukan di peta memindah sasaran, dan perintahnya baru dikirim lewat `Penyuruh.tuah` saat Lepaskan ditekan. Tombol samping kini tujuh; di layar yang pendek sisanya pindah ke deret kedua di sebelah kirinya. Belum dicoba di HP.
- **2026-12-28** (Claude Opus 5.6): Tahap 26, logikanya. Lima jenis tuah (`JenisTuah`) dibagi ke 21 kerajaan (`Tuah`); `Kesaktian` mengisi dan menjalankannya, `JuruTuah` memakainya untuk komputer. Pengaruhnya dibaca di tempat yang sama dengan satuan khas (`seranganKhas`, `tahananKhas`, `laju`, `gempur`, `lukaMenara`). Bangunan pusat dan datu paling parah tersisa satu nyawa, jadi tuah tidak pernah menjatuhkan kerajaan sendirian. Perintah barunya `TUAH`; isinya ikut simpanan versi 13. Saat mengukur perang antarkomputer ditemukan dua penyebab perang antarpulau yang tidak pernah selesai: kapal lawan yang mondar-mandir di lepas pantai dianggap mengepung kota, dan gelombang berikutnya menunggu pasukan sebanyak yang tidak muat di kota yang sudah penuh. Keduanya dibetulkan di `Komputer.serbu` dan `bela`. Perang yang berimbang (Pajajaran lawan Majapahit, Bima lawan Pasai) masih bisa lebih dari 90 menit bila tidak ada pemain, tetapi terus saling menyerang.
- **2026-12-28** (Claude Opus 5.6): Tahap 25. Datu adalah `Warga` berjenis `DATU` (`Pihak.datu`), tidak memakan tempat tinggal dan tidak terhitung sebagai pasukan yang diserbukan komputer. Runtuhnya kerajaan diperiksa di `Permainan.majukan` sebelum unit mati dihapus. Ia boleh masuk bangunan pusat lewat perintah `ISI_MENARA` dan `KOSONGKAN_MENARA` yang sudah ada, jadi tidak ada perintah baru. Titik grafik dicatat tiap 10 detik dan dirapatkan dua kali lipat sesudah 120 titik (`Riwayat`), jadi simpanan permainan panjang tetap kecil. Garis grafik yang warnanya mirip digambar putus-putus dan namanya juga ditulis di dekat garisnya, sebab 21 warna kerajaan tidak mungkin semuanya mudah dibedakan. Uji 15 perang komputer: sebagian perang setingkat dulu tidak selesai dalam 90 menit karena penyerbunya datang satu per satu; sesudah gelombangnya dihimpun (menit ke-25, tingkat Sulit ke atas) semuanya selesai dalam 11 sampai 55 menit. 424 uji lulus. Belum dicoba di HP.
- **2026-12-28** (Claude Opus 5.6): Tahap 24, tampilannya. Kabut dan air keruh digambar `Selubung` (`Cuaca.kt`): satu piksel tiap petak yang dibesarkan dengan matriks isometrik dan disaring halus, jadi hanya satu gambar tiap bingkai. Yang boleh tampak selalu ditanyakan ke `Permainan.tampak/terlihat/dikenal`, juga untuk minimap, panah, api, dan bunyi. Pilihan sebelum bermain memakai `Pilihan` (enum) dan `Aturan`: menambah pilihan cukup menambah isi enumnya di belakang; layar persiapan, room, server, simpanan, dan ingatan HP mengikuti sendiri. Server lama tidak mengirim `aturan`, dan layar room memberitahukannya kepada pemilik room. Kawanan rusa sebisanya tidak ditempatkan di antara gunung, dan hewan yang tertutup pohon tampak tembus. 413 uji lulus. Belum dicoba di HP.
- **2026-12-28** (Claude Opus 5.6): Tahap 24, logikanya. Pandangan dihitung ulang tiap 0,5 detik permainan untuk semua kerajaan sekaligus (satu bit per kerajaan di tiap petak, sekitar 0,1 ms untuk 21 kerajaan), sebab komputer dan obor padam memakainya juga; jadi ikut hitungan dan sama di semua HP. Layar bertanya lewat `Permainan.tampak`, `terlihat`, dan `dikenal`. Hewan liar memakai `Warga` berpihak `ALAM` (-1) di daftar tersendiri (`Permainan.satwa`), tidak ikut `Kisi`, supaya tidak terhitung sebagai lawan; semua `pihak[w.pihak]` yang bisa menyentuhnya sudah dijaga. Bangkai rusa sumber makanan yang tidak menutup jalan (`Peta.bangkaiDi`). Sungai yang meluap tidak ditutup sama sekali, hanya sangat mahal di pencarian jalan, lambat, dan melukai, supaya tidak ada yang terkurung. Sekalian dibetulkan: warga yang terkurung pagar di antara pohon melangkah keluar, dan petak pagar yang terkepung pohon tidak lagi menghentikan `JuruPagar` selamanya.
- **2026-12-28** (Claude Opus 5.6): Tahap 23, logikanya. Letak kapal saudagar hanya fungsi waktu (`Saudagar.letak`), jadi tidak ikut simpanan dan selalu sama di semua HP; yang disimpan hanya kapal kerajaan mana yang sudah membayar di tiap dermaga. Komputer memagari kotak inti kotanya sedikit demi sedikit menurut kayu yang ada, tidak sekaligus; menara keduanya menunggu bengkel, sebab pagar memakai kayu yang sama. `JenisUnit.khas(kode)` hanya mengembalikan satuan untuk berperang; `semuaKhas(kode)` termasuk kapal dagang khas.
- **2026-12-28** (Claude Opus 5.6): Tahap 22, kampung merdeka. Letak dan hasil 52 kampung ada di `Nusantara.GUGUS`; tanah 9×9 petaknya dibersihkan saat peta dibuat dan tidak bisa dibangun siapa pun. Aturannya di `Kampung.kt` (penguasaan, upeti, berkah, pedagang), komputernya di `Perantau.kt`. Pemain berjalan lewat perintah baru `UPETI` dan `BERDAGANG`, jadi berlaku juga di main bersama. `Keadaan.VERSI` menjadi 13; simpanan lama tetap terbuka dengan peta tanpa kampung (`Nusantara.buat(berkampung = false)`), sebab hutannya sudah terlanjur berbeda. Penduduk kampung hanya hiasan di `LukisKampung`, tidak dihitung di `inti/`.
- **2026-12-28** (Claude Opus 5.6): Jembatan di sungai yang sering direnangi (`Kota.rencanakanJembatan`) dan pemendekan jalan ramai yang sepi (`Kota.pangkas`), diambil dari `bhinneka45`. Ukuran sepinya jejak yang sudah luntur habis (6 menit atau lebih tidak dilewati, menurut seramai apa dulunya), karena jejak ikut tersimpan; di sana memakai jam terakhir yang tidak tersimpan, dan itu akan membuat HP yang baru tersambung kembali berselisih. Riwayat `bhinneka45` ikut digabung sampai `9efd42d2`.
- **2026-12-28** (Claude Opus 5.6): PR #13 (sinkron dengan `bhinneka45`, berisi juga PR #12) digabung ke `main` atas pilihan pemilik (04:45); build 252 terbit dan situs diperbarui. Cabang untuk pull request ke `bhinneka45` disiapkan.
- **2026-12-28** (Claude Opus 5.6): Sinkron dengan `bhinneka45`. Riwayatnya digabung dengan isi tetap milik kita (`git merge -s ours`), lalu yang belum ada di sini ditulis ulang di atas kode 21 kerajaan: alun-alun (4×5 petak di samping pusat kota, gambarnya khas tiap kerajaan), pasar, memindahkan dan membongkar bangunan, puing, mengirim warga dari kartu bangunan, menyeret rancangan, kabar warga menganggur, tugas tukang, percakapan penduduk, dan obor. Semua perintahnya lewat `Penyuruh`, jadi berlaku juga di main bersama; HP dengan build lama tidak melihat room build baru. Simpanan menjadi versi 12, versi 8 sampai 11 tetap terbuka (kota lama mendapat alun-alun bila tempatnya kosong). Gambar baru 1.196 berkas dari `tools/gambar_kota.py`. Dua uji lama dibetulkan: `ServerTest` sesekali gagal di komputer sibuk karena tidak menunggu pemain kedua terlihat, dan `KhasTest.komputerMelatihSatuanKhasnya` dulu lulus juga bila kerajaannya kalah; sekarang bahannya dicukupkan dan semua 21 kerajaan harus benar-benar melatih satuan khasnya.
- **2026-12-28** (Claude Opus 5.6): Pesan yang datang selama bermain bersama tampil besar di kiri atas (`Hud.gambarUcapan`): nama pengirim, isi utuh sampai beberapa baris, bingkai emas, masuk dari tepi kiri, di atas semua yang lain; selagi peta besar terbuka letaknya di kiri bawah. Paling tinggi 240 dp supaya kotanya tetap terlihat. Lamanya `Obrolan.lamaTampil` (8 detik ditambah 1 detik tiap 20 huruf). Yang datang selagi terputus ikut tampil begitu tersambung lagi (`Obrolan.ganti`). Server tidak berubah. Darah unit baru yang penuh dari cabang `claude/project-thread-iwgrlp` digabung ke cabang ini.
- **2026-12-28** (Claude Opus 5.6): Darah unit baru. `samakanTingkat` hanya menambah nyawa bila tingkat unit berbeda dari zaman kerajaannya, sedangkan unit baru sudah diberi tingkat zaman tanpa tambahan nyawanya. Karena itu unit yang dibuat sejak Kedatuan lahir kurang darah, di semua kerajaan termasuk komputer. Uji barunya melatih semua satuan di 21 kerajaan pada tiga zaman; gagal sebelum perbaikan, lulus sesudahnya. Bentuk simpanan tidak berubah. Belum dicoba di HP.
- **2026-12-28** (Claude Opus 5.6): Mencatat hasil tes pemilik di HP (build 248) untuk tahap 20 dan 21: naik dan turun kapal mudah, satuan khas cukup mudah dikenali, keseimbangan dianggap oke untuk sekarang. Tahap berikutnya belum dipilih.
- **2026-12-27** (Claude Opus 5.6): PR #11 (satuan khas tiap kerajaan) digabung ke `main` atas permintaan pemilik (2026-12-27 19:53). Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): Tahap 21, satuan khas tiap kerajaan. Kemampuannya di `Khas.kt` (satu objek tiap satuan, dibaca `Permainan` saat menyerang, terluka, dan berjalan); satuannya di belakang `JenisUnit` dan `Latihan`, dan `JenisUnit.golongan` menentukan untung-rugi, kelebihan kerajaan, kerapatan, serta cara komputer memakainya. `Permainan.latihan(b)` mengembalikan yang boleh dilatih pemilik bangunan itu, jadi jangan memakai `Bangunan.latihan` untuk tombol. `Keadaan.VERSI` menjadi 11; simpanan versi 8 sampai 10 tetap bisa dibuka. Diadu dengan biaya sama: tiap satuan khas mengalahkan golongannya sendiri, dan penangkal golongannya tetap menang kecuali terhadap tubarani dan penunggang jara, yang memang dibuat untuk itu. Komputer Sulit dengan 21 kerajaan melatih satuan khasnya sejak menit 8-14 (kora-kora sekitar menit 20); yang ditemukan dan diperbaiki: komputer menimbun makanan sampai kehabisan kayu, kini petaninya dialihkan. Gambarnya dari `tools/gambar_khas.py`, langsung berwarna kerajaannya, WebP mutu 80 (15 MB). 321 uji `inti` lulus. Tampilan diperiksa di aplikasi asli lewat Robolectric. Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): PR #10 (menu Main bersama dan chat, berisi juga kapal dari PR #9) digabung ke `main` atas permintaan pemilik, rilis `uji` build 243. Gabungannya dicoba di emulator: dermaga, jung, dan naik kapal berjalan bersama chat, melawan pemain JVM, tanpa selisih. Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): Cabang kapal (PR #9) digabung ke cabang main bersama (PR #10) atas pilihan pemilik, supaya keduanya terbit dalam satu build. Bentroknya hanya di berkas catatan; 293 uji `inti` lulus sesudah disatukan. Modul server versi 2 sudah terpasang di Altare dan tidak berubah karena kapal.
- **2026-12-27** (Claude Opus 5.6): Menu Main bersama dan obrolan dicoba di emulator melawan pemain JVM: sebagai pemilik room, pemain lain, dan penonton, portrait dan landscape, sampai permainan selesai dan kembali ke room; tidak pernah berselisih. Yang ditemukan dan diperbaiki: papan ketik menutupi tempat menulis (`Panel.tampilUntukMengetik` menyusut mengikutinya; semua dialog kini naik di atas papan ketik), obrolan di dalam permainan dibuat pendek supaya kotanya tetap terlihat, dan "Isi sisanya dengan bot" kini menyisakan kerajaan terbuka secukupnya untuk slot kosong. 267 uji `inti` dan 32 uji server lulus. Protokol server naik ke 2, jadi modul di Altare harus dipasang ulang; modul baru tetap melayani build 234.
- **2026-12-27** (Claude Opus 5.6): PR #8 (kawasan bangun yang meluas dan stats terhadap bangunan) digabung ke `main` atas permintaan pemilik, rilis `uji` build 239. Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): Tahap 20a-20e, kapal. Laut dihitung sekali per peta (`Perairan`); jalur kapal memakai `Pencari` yang sama dengan orang darat, dengan biaya lebih mahal di dekat karang dan tepi. Naik dan turun kapal adalah perintah baru `NAIK_KAPAL` dan `TURUN_KAPAL` di `Perintah.Jenis`, jadi ikut berjalan di permainan bersama; `Keadaan.VERSI` menjadi 10; simpanan versi 8 dan 9 tetap bisa dibuka. Kapal menghadap delapan arah, digambar `tools/gambar_kapal.py`. Yang ditemukan saat simulasi: komputer tidak pernah berlayar karena kayunya habis untuk bangunan lain, jadi sekarang ia menyisihkan kayu (`Armada.butuhKayu`) dan melatih jung sebelum perahu nelayan. Sesudah digabung dengan PR #8 jungnya masih terlambat (sampai menit ke-22) karena kayunya dipakai bangunan lain dan latihan berhenti selagi menabung untuk naik zaman; kini jung pertama didahulukan (`Armada.menungguJung`) dan jadi di menit ke-6 sampai ke-13 di semua tingkat, lalu mendarat sekitar menit ke-9 sampai ke-14. Hitungan dengan 21 kerajaan di komputer: rata-rata 0,2-0,5 milidetik tiap langkah. 293 uji lulus; tampilannya diperiksa lewat Robolectric, portrait dan landscape. Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): Kawasan bangun dan stats terhadap bangunan. Dulu seekor gajah merobohkan rumah dalam 2 hantaman dan barak dalam 3; lima prajurit merobohkan candi dalam 21 detik. Kini di Kemaharajaan tanpa tempaan: seekor gajah 12 hantaman (24 detik) untuk rumah, 22 (46 detik) untuk barak, 100 untuk candi; lima gajah 4, 9, dan 42 detik; lima prajurit 15, 31, dan 144 detik. Pengalinya di `JenisUnit.gempur`, nyawanya di `JenisBangunan` dikali `Zaman.kokoh`. Angka antarunit tidak diubah, jadi urutan saling mengalahkan tetap. Simulasi empat tingkat: waktu serangan pertama komputer sama, kemenangannya atas pemain yang hanya bertahan mundur sekitar 1 sampai 7 menit (sekali malah lebih cepat 2 menit). 21 komputer sekaligus tetap sekitar 1 md tiap langkah. Perbaikan 8 nyawa per detik, 3 selagi diserang; tanda `terancam` kini juga reda sebelum ada istana. Komputer mencari lahan sampai 32 petak bila tanah intinya penuh, dan hanya yang bisa didatangi lewat darat.
- **2026-12-27** (Claude Opus 5.6): PR #7 (multiplayer) digabung ke `main` atas persetujuan pemilik, rilis `uji` build 234. Belum dicoba lewat server Altare maupun di HP.
- **2026-12-27** (Claude Opus 5.6): PR #5 masuk `main` dan digabung ke cabang multiplayer tanpa bentrok; 259 uji `inti` lulus. Pemilik memasang program room versi terbaru di server Altare (`/health` memuat `"kursi":32`). Permainan lewat server itu belum pernah dicoba.
- **2026-12-27** (Claude Opus 5.6): Multiplayer dicoba di emulator melawan pemain JVM yang memakai `inti` yang sama; tidak pernah berselisih. Yang ditemukan dan diperbaiki: pemenang sekarang dikabarkan di langkah itu juga (dulu pemain lain bisa menunggu lebih dari 20 detik), sambungan yang mati diam-diam diketahui dalam 6 detik, HP lambat bisa menyusul (jatah hitung ikut lamanya bingkai), layar room tidak digambar ulang tiap giliran, tombol selesai di papan ketik meneruskan, dan yang kalah diberi tahu pemenangnya. `server/` tidak berubah, jadi `nusantara-server.zip` tetap sama.
- **2026-12-27** (Claude Opus 5.6): Multiplayer tersambung ke permainan. `TampilanWilayah` menerima `Permainan` jadi dan `Bersama?`; bila ada, waktunya diatur `MainBersama` dan perintahnya dikirim lewat server. Perintah baru dari layar harus ditambahkan di `Perintah.Jenis`, `Perintah.jalankan`, dan `Penyuruh`; memanggil `Permainan` langsung dari layar akan membuat HP lain berselisih. `DuniaPermainanTest` memberi tiga HP ribuan perintah acak dan membandingkan `cap()`. Permainan bersama tidak menyentuh simpanan permainan sendiri. Kerajaan di pulau berbeda belum bisa saling menyerang sampai ada kapal, jadi room menampilkan peringatan.
- **2026-12-27** (Claude Opus 5.6): Multiplayer, persiapan untuk peta besar. `MainBersama.buat` boleh selesai belakangan (`siap`), jadi `Bersama` memuat permainan di utas latar dan `LayarRoom` menampilkan "Menyiapkan peta…". Batas server `KURSI_MAKS` 16 menjadi 32, terlihat di `/health` (`kursi`), sehingga versi server yang terpasang bisa dibedakan. Perintah kentongan membawa keadaan yang diminta, bukan membalik, supaya ketukan ganda tidak saling membatalkan.
- **2026-12-27** (Claude Opus 5.6): Tahap 19d-19e. Layar sebelum bermain (`LayarPersiapan`, aturannya di `inti/Persiapan.kt`, pilihan terakhir diingat), peta besar di dalam permainan (`PetaBesar`), dan peta kecil yang kini hanya memuat sekitar kamera. Pemain yang kalah bisa menonton kerajaan lain; keadaan itu ikut tersimpan. `RupaKerajaan` menentukan gambar dan warna: bangunan pusat, rumah, istana, lumbung, dan barak tiap kerajaan punya sprite sendiri (`tools/gambar_kerajaan.py`), sedangkan orang, menara, benteng, gerbang, bengkel, dan balai tabib memakai sprite Sriwijaya atau Melayu yang kainnya diwarnai saat dimuat (`Pewarna`), supaya APK tidak membengkak. Semua sprite kini WebP mutu 90 (75 MB menjadi 25 MB). Titik sambung untuk multiplayer: `MainActivity.mainBersama()`. Diperiksa dengan menjalankan aplikasi asli di komputer lewat Robolectric, portrait dan landscape: layar awal, persiapan, permainan 21 kerajaan, kota tiap kerajaan, peta besar, kalah lalu menonton, simpan dan lanjutkan. 228 uji `inti` lulus. Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): Tahap 19b-19c. `inti/Nusantara.kt`: peta 756 x 320 petak dengan 21 kota; tiap gugus pulau punya skala sendiri dan garis pantai dalam bujur-lintang. Hutan menipis di dekat kota dan kayu, emas, serta batu di sekitarnya dicukupkan supaya adil: tiap kerajaan yang bermain sendirian (komputer Sulit) mencapai Kedatuan pada 400-581 detik dan Kemaharajaan pada 811-921 detik. 21 komputer sekaligus sekitar 0,2-0,3 md tiap langkah di komputer, jadi semua kerajaan boleh ikut (`DaftarKerajaan.MAKS_PESERTA`). Peta Sumatera lama kini hanya untuk uji. Kecepatan di HP belum diukur.
- **2026-12-27** (Claude Opus 5.6): Tahap 19a. `Permainan` kini memegang sebanyak apa pun `Pihak` dari `Susunan`; tiap perintah punya versi atas nama pihak (`berangkatkan`, `suruhBangun`, `latih(b, l)`, ...) dan versi untuk layar yang memakai `sudut`. Hitungannya sama persis di semua HP: `Hitung.kt` (jarak, arah, dan `Acak` sendiri), urutan orang dan bangunan menurut `id`, dan `Keadaan.kt` menulis seluruh keadaan sehingga yang dipulihkan berjalan sama (`KeadaanTest`). `cap()` = sidik jari untuk membandingkan dua HP. Supaya kuat untuk peta besar: `Kisi` (orang per kotak 8x8) dan `Daratan` (satu peta daratan untuk semua pihak, gerbang dihubungkan per pemilik, diperbarui sebagian). Simpanan lama tidak bisa dibuka lagi. `Kesulitan.SANDBOX` diganti bermain tanpa lawan. 201 uji lulus.
- **2026-12-27** (Claude Opus 5.6): Panduan cara main. Isinya data di `inti/Panduan.kt` (`Bab` dan `Butir`), layarnya `PanelPanduan`; `PanduanTest` gagal bila ada bangunan, satuan, tempaan, zaman, atau tingkat yang belum disebut. `Pemandu` hanya mengamati `Permainan` dan tidak mengubahnya; kemajuan petunjuk disimpan di pengaturan HP, bukan di berkas simpanan, jadi format simpanan tidak berubah. Judul `Panel` kini diam di atas saat isinya digulir. Aplikasi asli bisa dijalankan tanpa HP lewat Robolectric 4.14.1 (jar `android-all` dari cermin Maven Central milik Google, `aapt` dari apt); alatnya tidak dimasukkan ke repositori. 201 uji `inti` lulus. Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): PR #4. Angka laju dan jeda tiap satuan di `inti/Pasukan.kt`, semuanya berbeda; adu berbiaya setara di Kedatuan dan Kemaharajaan tetap mengikuti urutan saling mengalahkan. Di `Permainan`: `akanGugur` dan `lawanSejangkau` (panah dan ayunan tidak terbuang; 16 pemanah lawan 12 orang setitik dulu 68 dari 106 panah sia-sia, kini 3 dari 31), `injak` menurut jarak, `pulihSerang` (ganti sasaran tidak mempercepat serangan), dan `diKawasan` (dipakai pemain, pagar, dan komputer). Radius 20 petak dipilih karena kedua kota masih muat sedikitnya 24 bangunan berjarak satu petak, dan dua candi berjarak 47 petak. Simulasi empat tingkat: waktu serangan pertama komputer tidak berubah. 193 uji lulus. Tampilan diperiksa lewat tiruan `android.graphics` di komputer, belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): Tahap 18 selesai. Logika di `inti/Pertahanan.kt` (rencana pagar, gerbang, menara, berlindung) dan `Permainan` (`terhalang`, `penghalang`, `mendekat`: lawan hanya menjebol pagar yang benar-benar menghalangi, lalu melanjutkan sasarannya). Pagar tidak bisa menutup jalan (petaknya jadi gerbang) dan melewati petak yang tidak terjangkau warga. Orang yang baru dilatih kini keluar di petak yang tersambung dengan candi (dulu bisa terjebak di celah hutan). Simpanan lama tetap terbaca; tanda baru: -9 (berlindung), -10 (di dalam bangunan). Komputer belum membuat pagar, hanya menara (1/2/3 menurut tingkat), balai tabib, dan kentongan. Simulasi: penyerang tidak ada yang macet di kota berpagar, putaran terlama sekitar 7 ms. Sprite: `python3 tools/buat_gambar.py pertahanan` (5 detik, menambah 2,5 MB); bunyi: `python3 tools/buat_suara.py kentongan`. 181 uji `inti` lulus. Pesan singkat (`Hud.gambarPesan`) kini berhenti di tepi minimap dan jadi dua baris bila panjang; kabar "Kita diserang!" turun di bawahnya. Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): Orang yang berhenti tidak lagi menumpuk (`Kerapatan`, `Permainan.renggangkan`). Petak tujuan dibagikan tanpa memakai petak orang lain, yang senggang menepi ke petak kosong, yang bekerja atau bertarung bergeser tanpa meninggalkan tugasnya, dan pengeroyok yang datang dari titik yang sama menyebar. Pencari jalur kini satu untuk tiap pihak (persiapan gerbang). Simulasi 14 menit di Sedang dan Sangat Sulit: tidak ada pasangan yang menumpuk lebih dari 2 detik; urutan saling mengalahkan tidak berubah. Belum dicoba di HP.
- **2026-12-27** (Claude Opus 5.6): Tahap 17 selesai di PR #2. `inti/Pasukan.kt` memuat angka tiap satuan, tempaan, dan pangkat; simulasi biaya setara memastikan urutan saling mengalahkan berlaku di Kedatuan dan Kemaharajaan. Serangan pertama komputer sama cepat atau lebih cepat dari sebelumnya. Komputer berhenti melatih demi menabung biaya tempaan hanya bila pasukannya sudah 12 dan kotanya tidak diserang, supaya serangannya tidak tertunda. Simpanan lama tetap terbaca; tanda baru di `simpan`: -5 (tempaan), -6 (sedang ditempa), -7 (titik kumpul), -8 (tunggul bersih, sebelumnya terbaca kembali sebagai jalan). Sprite baru: `python3 tools/buat_gambar.py satuan` (sekitar 1,5 menit), menambah sekitar 13 MB. `tools/uji_lokal.sh` bisa menyaring nama uji. 158 uji `inti` lulus. Belum dicoba di HP.
- **2026-12-26** (Claude Opus 5.6): Menulis `RANCANGAN.md` (usulan tahap 17-23 dari Age of Empires II ditambah ide sendiri). Hanya catatan; kode tidak berubah. Jarak kampung di rancangan dihitung dengan `Jalur` pada peta Sumatera.
- **2026-12-26** (Claude Opus 5.6): Semua temuan tinjauan dan pekerjaan tertunda dikerjakan di PR #1. 140 uji `inti` lulus, `app/` lolos pemeriksaan tipe terhadap `android-all`, simulasi 30 menit di empat tingkat tanpa macet. APK belum dirakit (SDK tidak terjangkau di sini) dan belum dicoba di HP. `tools/uji_lokal.sh` kini menjalankan uji bersamaan.
- **2026-12-26** (Claude Opus 5.6): Meninjau kondisi game di fork `yourbestregard`; hanya catatan yang berubah. Temuan di bagian "Tinjauan kondisi game".
- **2026-12-26** (Claude Sonnet 5.6, sesi 01Hj): PR #34 digabung ke `main` atas permintaan pemilik; CI berhasil, terbit sebagai `uji` dan `build-139`. Belum dicoba di HP.
- **2026-12-26** (Claude Sonnet 5.6, sesi 01Hj): Cabang `istana`, permintaan 16:57. Jembatan kayu jadi sprite (`jembatan_0..7`, separuh ruas per arah); di `Jalur` berenang dihitung 4x lebih mahal, dan rute tanpa berenang tidak lagi memotong sudut sungai. Tukang (`Warga.tukang`, 1/2/3 menurut zaman, datang/diganti 30 detik, tidak bertarung) mengambil alih jalan, jembatan, dan sumur (10 detik; tidak muncul sendiri lagi, ikut disimpan); bersembunyi di istana saat ada serangan (keluar 8 detik sesudah reda) dan juga malam hari (pilihan saya, menunggu pendapat pemilik). Buku catatan hanya dibuka 2,5 detik saat menagih. 133 uji lulus. Belum dicoba di HP.
- **2026-12-26** (Claude Sonnet 5.6, sesi 01LW): Pegawai datang satu orang tiap 60 detik (dulu 15). Banyaknya ikut disimpan (`TANDA_PEGAWAI`) agar sesudah dimuat tidak menunggu dari nol. Gratis, tanpa tempat tinggal, dan setor pajak di istana sudah berlaku sebelumnya. Belum dicoba di HP.
- **2026-12-26** (Claude Sonnet 5.6, sesi 01LW): Cabang `istana`, tahap 4-5 dan tambahan pemilik. Jalan tidak otomatis: pegawai (indeks genap) membuatnya satu petak tiap 1,5 detik, jembatan 4 detik; jalan ikut disimpan (pasangan petak, -1 di ekor data). Pajak 4/6/8 emas per rumah, 2-3 rumah per hari, diterima dari `Insan` perempuan. Pegawai 50/67/84 nyawa, daya 6/8/10, diganti 60 detik, memperbaiki bangunan. Sprite lontar, obor, pedang. Komputer mendahulukan prajurit setelah 12 warga. 127 uji lulus. Belum dicoba di HP.
- **2026-12-26** (Claude Sonnet 5.6): Cabang `istana`, tahap 3: `Warga.pegawai` (2/4/6), `aturPegawai` dan `tugasPegawai` di `Permainan` (pajak 5/7/9 emas per rumah tiap 60 detik, obor sejak 15 detik sebelum malam, ronda bangunan sejauh 12 petak dari candi, hadang lawan 5 petak darinya). Tidak memakan tempat tinggal, tidak disimpan. Tanpa istana, warga meronda seperti dulu. Komputer juga mendapat pegawai. Belum dicoba di HP. Berikutnya tahap 4 (jalan dibuat pegawai).
- **2026-12-26** (Claude Sonnet 5.6): Cabang `istana`, tahap 2: `JenisBangunan.ISTANA` (di akhir daftar, aman untuk simpanan), buff `Pihak.lajuKerja` +5/10/15% dan penduduk +3/6/9 di atas batas rumah, komputer membangunnya sejak Kedatuan, enam sprite `istana_*`. Belum dicoba di HP. Berikutnya tahap 3 (pegawai istana).
- **2026-12-26** (Claude Sonnet 5.6): Cabang `istana`, tahap 1: lama bermain jadi angka saja di kanan, sejajar tombol kecepatan. Belum dicoba di HP.
- **2026-12-26** (Claude Sonnet 5.6): Cabang `jeda-sedang`. Kunci rilis RSA 4096 dibuat dan diserahkan ke pemilik (tidak di repositori). `apk.yml` memakainya di `main` bila rahasia ada. Pembaruan membuka APK di browser; `HasilPasang` dan `REQUEST_INSTALL_PACKAGES` dihapus. Belum dicoba di HP.
- **2026-12-26** (Claude Sonnet 5.6): Cabang `situs-rilis`, langsung ke `main`. Website: Beta ke `releases/tag/uji`, Stabil ke `releases/tag/stabil` (nonaktif sampai rilisnya ada). `apk.yml` menerbitkan `build-N` sebagai pre-release. Mengubah rilis lewat API ditolak (403).
- **2026-12-25** (Antigravity): Menambahkan `situs/**` dan `.github/workflows/pages.yml` ke `paths-ignore` di `.github/workflows/apk.yml` supaya perubahan website saja tidak lagi memicu build ulang APK atau menimpa rilis `uji`. Run APK sebelumnya (`51798297402`) dan run Pages (`51798297358`) sudah selesai dengan status berhasil.
- **2026-12-25** (Antigravity): Menyinkronkan website resmi (`situs/index.html`, `situs/style.css`, `situs/script.js`) dengan kode terbaru di `main`: menambah fitur siang–malam/jam/kecepatan, kehidupan kota & jalan otomatis, berenang di sungai, bersihkan tunggul, perbaikan bangunan, bonus hasil kandang, serta memperbarui tabel AI menjadi 5 mode (`Sandbox`, `Mudah`, `Sedang`, `Sulit`, `Sangat Sulit`) tanpa bonus modal/kecepatan. Semua tombol unduh diarahkan ke halaman GitHub Releases (`https://github.com/bhinneka45/Era-of-Nusantara/releases`) dengan label **Beta**, pengurutan `build-N` di `script.js` diperbaiki secara numerik (sebelumnya `build-99` muncul di atas `build-123`), fallback metadata diperbarui (`Build 123`, `±43,0 MB`, `25 Des 2026`), serta disiapkan komentar `SLOT TOMBOL STABIL` dan gaya `.btn-stable` untuk AI berikutnya bila build stabil sudah dirilis. Di-push ke `main` (deploy otomatis lewat `pages.yml`).
- **2026-12-25** (Antigravity): Memindahkan tampilan waktu lama bermain (`Lama bermain · m:dd`) ke bawah deret tombol kecepatan (`Hud.gambarKecepatan`). Tengah bar atas kembali ringkas: jam `JJ:MM` dan `siang`/`malam`. Belum dicoba di HP.
- **2026-12-25** (Antigravity): Menambahkan `jamHari()` di `inti/LamaMain.kt` (06:00–18:00 siang, 18:00–06:00 malam, dengan uji di `AntarmukaTest.kt`), menampilkan jam di tengah bar atas bersama `siang`/`malam` dan lama bermain, serta menambahkan tombol kecepatan `||` (jeda), `▶` (1×), `2×`, `3×` di `Hud.kt` dan `TampilanWilayah.kt`. `putaran` menjalankan `repeat(kecepatan)` dengan langkah `dt` normal. Belum dicoba di HP.
- **2026-12-25** (Antigravity): `DETIK_TUMBUH` diubah dari `240f` (4 menit) menjadi `600f` (10 menit). `tumbuhDewasa` menempatkan warga baru di `petakKeluar(s.candi)` dan memberi `w.baru = s.nomor == PEMAIN` agar tidak pulang tidur/meronda saat malam kecuali sudah diberi pekerjaan. Uji `PagarTest.anakTumbuhJadiWargaDanDigantiAnakBaru` diperluas. Langsung di-push ke `main`.
- **2026-12-25** (Antigravity): Mengambil alih dan menggabungkan PR #32 (`jalan-bersih-gembala`) ke `main` atas persetujuan pemilik, merapikan status di `PROGRES.md` dan `PERMINTAAN.md`, serta menghapus cabang kosong `jalan-rapi`. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `jalan-bersih-gembala`. `Kota.aspal` memanggil `Peta.bersihkan`; kelapa tidak digambar di jalan. Cucian tidak di `calonJalan`. `Kawanan.tutup` tidak lagi memanggil pulang: gembala mendatangi tiap hewan (`giring`) lalu mengikutinya (`Permainan.giringTernak`). `isi` kandang 750/300/540. Uji pintu tampak kini menunggu kandang terisi. Warga hasil latihan yang belum pernah diperintah (`Warga.baru`, tidak disimpan) tidak meronda atau tidur. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `bersihkan-tunggul`, langsung ke `main`. `DETIK_DIAM` 6 menjadi 60. Ketuk tunggul atau bekas semak dengan warga terpilih memunculkan "Bersihkan"/"Biarkan"; `suruhBersihkan` memberi satu petak per warga (yang lain di sekitarnya, `JARI_BERSIH`). `Peta.bersihkan` menghapus tunas; disimpan sebagai waktu tunas -1. Tugas bersih-bersih sendiri tidak disimpan. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `air-dan-renang`, diteruskan dari sesi lain. Perempuan memilih tepi air terdekat dari rumah yang bisa dicapai tanpa sungai (`Jalur.cari(tanpaSungai)`). Sumur digambar ulang (tiang bambu, atap rumbia, tanpa batu). Orang di sungai digambar setengah badan dengan riak (`TampilanWilayah.orang`), tetap berenang pelan walau ada jalan; gambar jalan putus di sungai. Toleransi `makinSulitMakinCepatMenyerang` jadi 45 detik karena peka terhadap acak kota. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `kecepatan-jalan`, langsung ke `main`. Jalan `LAJU_DI_JALAN` 1,8 petak/detik, di luar jalan 1,2 (`Jalur.LAJU_JALAN` 1,5); perempuan dan anak ikut. Sekalian memperbaiki `tempati` yang memakai ukuran `jenis.setengah` untuk rumah awal saat memuat simpanan. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `pembaruan-ringkas`, langsung ke `main`. `Pengaturan` tidak lagi menampilkan catatan rilis; saat ada pembaruan menampilkan `catatan.txt`, yang kini dibuat CI hanya berisi baris baru build itu (catatan penuh di `catatan_lengkap.txt`). Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `perbaikan-bangunan`, langsung ke `main`; menggantikan tahapan warga-barak-candi dari `incar-candi`. Sangat Sulit langsung ke candi; tingkat lain bangunan terdekat, lalu candi setelah waktu dua kali `seranganPertama`. Perbaikan bangunan gratis: `Bangunan.rusak`, `Permainan.perbaiki` (4 nyawa/detik per warga, maks `TUKANG_PERBAIKAN` 3), perintah ketuk, bantuan warga menganggur, dan komputer. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `incar-candi`, langsung ke `main`. `Komputer.tahapSerangan`: Mudah langsung ke candi; Sedang gelombang 1 bangunan terdekat lalu candi; Sulit dan Sangat Sulit warga, barak, lalu candi (Sangat Sulit langsung ke candi bila pemain lengah). Candi terhalang: bangunan terdekat dirobohkan dulu. Uji: semua tingkat mengalahkan pemain yang diam. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `ai-cerdas`, langsung ke `main`. `Kesulitan` tidak lagi memberi bonus modal atau kecepatan. Perilaku AI (`Komputer`): `membela` (Sedang ke atas), `imbangi` dan `incarWarga` (Sulit ke atas), `cerdik` (Sangat Sulit: serbuan saat pemain lengah, mundur lewat `Warga.mundur`, incar barak). Sandbox membuang bangunan lawan dari peta (`hapusLawan`, `Peta.singkirkan`). Tanpa simulasi AI lawan AI atas permintaan pemilik; belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `kesulitan-baru`, digabung ke `main` atas perintah pemilik (sesudah PR #29). `Kesulitan.SANDBOX` (tanpa unit dan warga lawan; kota tetangga tinggal bangunan kosong yang tidak bisa diserang) dan `SANGAT_SULIT` (serangan sejak 3 menit, gelombang 6 sampai 24, warga 20, kerja 1,7x). Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `obor-sumur` (PR #29). Jalan digambar sebagai tanah padat bertekstur batu kali (`buat_jalan` menjadi `jalan.png`, `TampilanWilayah.gambarJalan`) dengan bahu lembut, rumput, dan kerikil di tepi. Pencarian rute (`Jalur.LAJU_JALAN` 1,8) memilih jalan bila waktu tempuhnya lebih singkat; semua orang 1,8x lebih cepat di jalan (`Peta.jalanTanah`, diisi `Kota`). Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `obor-sumur`. Obor di tepi persimpangan (3 sambungan atau lebih) dan di samping jalan masuk tiap bangunan jadi (`Kota.tata`). Sumur 1 + rumah/3, paling banyak `MAKS_SUMUR` (3). Perempuan mencuci dan menimba di sumur atau tepi sungai dalam `JARI_AIR`. Sprite baru `sumur`, `air_`, `timba_`. Uji di `JalanTest`. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Cabang `jalan-rapi` digabung ke `main` atas perintah pemilik (termasuk PR #26). Jalan disusun sebagai satu jaringan (`Kota.periksa/susun/cariRute`): tiap bangunan menyambung ke jalan terdekat, pohon ditebang bila memutar lebih jauh (`HARGA_POHON`), tidak ada petak 2x2, petak tertimpa bangunan dibuang lalu disambung lagi seketika, tunas tidak tumbuh di jalan. Uji di `JalanTest`. Belum dicoba di HP.
- **2026-12-25** (Claude Sonnet 5.6): Hasil coba pemilik: cahaya obor diredupkan; saat malam warga menyetor muatan berapa pun isinya (`setorMalam`), lalu meronda di sekitar rumah (`JARI_RONDA`). Pemilik menyetujui PR #27 digabung.
- **2026-12-25** (Claude Sonnet 5.6): Permintaan pemilik: warga pemain yang menganggur `DETIK_DIAM` (6 detik) otomatis membantu membangun, lalu mengumpulkan sumber terdekat (`Permainan.bantu`, hanya siang; aktif lewat `bantuOtomatis` dari aplikasi). Di PR #27.
- **2026-12-25** (Claude Sonnet 5.6): Tahap 14-16 di `tahap-14-kehidupan-kota`: ronda dan tidur (`Permainan.ronda`), `inti/Kota.kt` (perempuan, anak, jalan, obor batu; tidak disimpan, dibuat ulang saat dimuat), tumbuh dewasa tiap `DETIK_TUMBUH`, kokok (`Bunyi.KOKOK`, ESC-50 CC0).
- **2026-12-24** (Claude Sonnet 5.6): Gambar pintu kandang tidak lagi terbuka karena orang di dekatnya; hanya saat dibuka, atau siang hari saat penggarap/pengurus pintunya lewat (`Permainan.pintuTampak`, ada uji). Cabang `pintu-malam`, digabung ke `main`; belum dicoba di HP.
- **2026-12-24** (Claude Sonnet 5.6): Tahap 13 di `tahap-13-siang-malam`: `Permainan.malam/gelap`, pintu dibuka pagi dan digiring masuk malam (`jagaKandang`), `Warga.asalMuatan`, sprite `gembala_`, `halau_`, `bawa_telur/daging`. Jam tetap berjalan saat diam (bingkai 200 ms). Jam tidak disimpan terpisah: ikut `waktu`.
- **2026-12-24** (Antigravity): Menata ulang `README.md`, membuat website resmi di `situs/` (penjelasan lengkap gim, perbandingan kerajaan interaktif, ensiklopedia 9 bangunan dengan sprite asli, tombol unduh APK & catatan rilis langsung dari GitHub Releases), serta menambahkan `.github/workflows/pages.yml` untuk deploy otomatis ke GitHub Pages.
- **2026-12-24** (Claude Sonnet 5.6): Tahap 12 di cabang `tahap-12-antarmuka`: `Gaya`, `Hud`, `Panel` baru; Pengaturan disatukan; menu bangun satu baris; lama permainan dan `Permainan.kekuatan` (unit: (nyawa + daya x 5) / 5, bangunan jadi: ketahanan / 50, zaman: 50). Tata letak hanya dicek lewat gambar tiruan di komputer; belum dicoba di HP.
- **2026-12-24** (Claude Sonnet 5.6): Perbaikan lag zoom out di cabang `lag-zoom`: sprite digambar sebatas bagian berisi, tanah meminjam potongan lama saat zoom berganti. Digabung ke `main` atas persetujuan pemilik; belum diukur atau dicoba di HP.
- **2026-12-24** (Claude Sonnet 5.6): Mencatat hasil tes pemilik (build 80): 15 butir oke, lag saat zoom out. Entri lama yang menyebut "belum dicoba di HP" adalah keadaan saat ditulis.
- **2026-12-24** (Claude Sonnet 5.6): Logo baru (usulan 1, Jung Sriwijaya): ikon adaptif dan lambang di layar utama (`tools/buat_logo.py`), disetujui pemilik, di `main` (PR #20). Belum dicoba di HP.
- **2026-12-24** (Claude Sonnet 5.6): Bunyi ternak peternakan kini kerbau saja (lenguhan sapi diturunkan nadanya); rekaman ayam dan domba dipisah menjadi `ternak_ayam_0` dan `ternak_domba_0` untuk tahap 10. Disetujui pemilik, di `main` (PR #19). Belum dicoba di HP.
- **2026-12-24** (Claude Sonnet 5.6): Tanda bunyi per kerajaan (rekaman gamelan tidak dipakai lagi), musik berhenti saat menang/kalah, slider volume, di cabang `audio-kerajaan`; disetujui pemilik, di `main`. Belum didengar atau dicoba di HP.
- **2026-12-24** (Claude Sonnet 5.6): Musik Sriwijaya diganti (irama inang rekaan; suling, gambus, harpa, rebab diwakili psalteri gesek, genta, simbal, rebana, marwas, gong). Contoh disetujui pemilik, digabung ke `main`. Alat mengacu relief Borobudur (perkiraan, bukan bukti dari Sriwijaya). Tanda bunyi masih memakai rekaman gamelan. Belum dicoba di HP.
- **2026-12-23** (Claude Sonnet 5.6): Suara diganti rekaman asli (lihat `ASET.md`), bunyi ternak, musik gamelan pelog (Sriwijaya) dan zapin (Melayu; gambus, marwas, suling diwakili strumstick, darbuka, recorder) di cabang `suara-asli`. Komposisinya rekaan, bukan catatan sejarah. AI tidak bisa mendengar: mutu bunyi belum dinilai siapa pun. Belum dicoba di HP.
- **2026-12-23** (Claude Sonnet 5.6): 6b (suara buatan sendiri dan musik) dan 6c (tiga zaman: +0,2 kecepatan kerja, warga +5 nyawa/+1 daya, prajurit +20 nyawa/+3 daya tiap zaman; komputer naik zaman mulai menit 8 dan 15) di cabang `tahap-6a-simpan-menu` (PR #10). 70 uji `inti` lulus. Belum dicoba di HP.
- **2026-12-23** (Claude Sonnet 5.6): Tahap 6a di cabang `tahap-6a-simpan-menu`: simpan otomatis (tiap 60 detik dan saat aplikasi ditinggalkan), tombol "Lanjutkan permainan", menu jeda, sisa waktu tunas tersimpan. 65 uji `inti` lulus. Belum dicoba di HP.
- **2026-12-23** (Claude Sonnet 5.6): Tahap 4e digabung ke `main` (PR #8), rilis `uji` build 46. 56 uji `inti` lulus. Belum dicoba di HP.
- **2026-12-23** (Claude Sonnet 5.6): Tahap 4d digabung ke `main` (PR #7), rilis `uji` build 43. 52 uji `inti` lulus. Belum dicoba di HP.
- **2026-12-23** (Claude Sonnet 5.6): Revisi 4c digabung ke `main` (PR #6), rilis `uji` build 40. 52 uji `inti` lulus. Belum dicoba di HP. Angka 4b di bagian bawah yang soal waktu tumbuh dan gunung sudah diganti oleh 4c.
- **2026-12-23** (Claude Sonnet 5.6): Tahap 4b digabung ke `main` (PR #5), rilis `uji` build 35. 50 uji `inti` lulus. Belum dicoba di HP.
- **2026-12-22** (Claude Sonnet 5.6): Memeriksa perubahan dari sesi lain: hanya penggabungan PR #4, tanpa perubahan kode tambahan. Build `main` berhasil, rilis `uji` build 33. Catatan disamakan dengan kode.
- **2026-12-22** (Claude Sonnet 5.6): Tahap 4 di cabang `tahap-4-pertempuran` (PR draf). Melayu punya 5 warga, 4 prajurit, candi, dan 2 rumah yang bisa diserang; hanya membalas. Belum ada menang/kalah (tahap 5). 44 uji `inti` lulus. Belum dicoba di HP. Jangan digabung tanpa persetujuan pemilik.
- **2026-12-22** (Claude Sonnet 5.6): Perbaikan sungai dan posisi ibu kota, catatan dirapikan, PR #3 digabung atas persetujuan pemilik. 36 uji `inti` lulus.
- **2026-12-22** (Claude Sonnet 5.6): PR #2 digabung atas persetujuan pemilik; rilis `uji` terbit. Berikutnya: tunggu hasil coba di HP, lalu konfirmasi tahap 3.
- **2026-12-22** (Claude Sonnet 5.6): Tahap 2c selesai di PR #2. 26 uji `inti` lulus, build PR berhasil. Tampilan belum dicoba di HP. Langkah berikut: tunggu persetujuan pemilik untuk menggabungkan, lalu cek build `main`.
- **2026-12-22** (Claude Sonnet 5.6): Tombol perbarui di Pengaturan, di PR #1. 23 uji `inti` lulus, build PR berhasil. Uji coba: pasang APK PR, gabungkan, lalu tekan "Periksa pembaruan" (build `main` bernomor lebih tinggi). Catatan untuk rilis resmi: perlu kunci tanda tangan baru, karena sandi kunci uji ada di repo publik.
- **2026-12-22** (Claude Sonnet 5.6): Tahap 2b selesai di PR #1. 21 uji `inti` lulus; uji dan rakit APK di GitHub Actions berhasil. Langkah berikut: pemilik mencoba APK dari artefak Actions PR; bila setuju, gabungkan (menimpa rilis `uji`), lalu minta konfirmasi tahap 3.
- **2026-12-22** (Claude Sonnet 5.6): Menulis laporan rencana tahap 2b. Belum ada perubahan kode.
- **2026-12-22** (Claude Sonnet 5.6): Revisi skala dan ciri kerajaan. Uji `inti` lulus secara lokal.
- **2026-12-22** (Claude Sonnet 5.6): Tahap grafis. Bangunan ibu kota kini menghalangi jalan. 15 uji `inti` lulus secara lokal.
- **2026-12-22** (Claude Sonnet 5.6): Tahap 2a. Uji `inti` lulus secara lokal. Belum ada warga Melayu maupun AI.
- **2026-12-22** (Claude Sonnet 5.6): menambah `PERMINTAAN.md`; mencatat keputusan peta per wilayah. Belum ada perubahan kode.
- **2026-12-22** (Claude Sonnet 5.6): menambah `AGENTS.md` dan `PROGRES.md`.
- **2026-12-22** (Claude Sonnet 5.6): Tahap 1. Uji `inti` lulus secara lokal, build APK di GitHub berhasil.
# Rencana pengembangan tambahan (dari usulan adaptasi AoE II dan RA2/Yuri's Revenge)

Dicatat: 2027-01-01
Pengecualian: #7, #8 (batas waktu+skor), #9, #10, #12, #13, #16, #18, #19, #21, #26 ditunda.
Item #8 hanya mengambil "Tombol Menyerah", bukan batas waktu dengan skor.

## Gelombang 1: Cepat terasa, risiko kecil

### A1 + A2: Sikap Pasukan + Tombol Hentikan dan Serang Petak (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX` (diganti oleh pelaksana), dari `main`.

Rancangan:
- Tiga sikap: Agresif (perilaku sekarang), Bertahan (mengejar dalam radius kecil lalu kembali), Jaga Posisi (tidak bergerak mengejar, jarak jauh hanya menyerang dari tempat).
- Tiga tombol kecil di kartu pasukan terpilih, bukan panel baru.
- Sikap adalah bagian keadaan simulasi, dijalankan lewat `Penyuruh` dan `Perintah`, ikut simpanan `Keadaan`, dicek `cap()`.
- Kelas baru jangan memakai `Postur` (sudah dipakai untuk ukuran badan sprite), misal `SikapPasukan.kt`.
- `Komputer` ikut memakai: pemanah di belakang prajurit memakai Bertahan/Jaga Posisi, penjaga pangkalan tidak mengejar terlalu jauh.
- Tombol Hentikan membatalkan perintah aktif. Digabung dengan Sikap Jaga Posisi gives kontrol presisi.
- Serang Petak: pemanah, lancaran, jung perang, dan cetbang darat bisa diperintah menembak titik tanah tertentu. Hanya untuk unit yang menyerang dari jarak jauh.

- [ ] Sikap Pasukan di `inti/`: Agresif, Bertahan, Jaga Posisi
- [ ] Tombol Hentikan di kartu pasukan terpilih
- [ ] Tombol Serang Petak untuk unit jarak jauh
- [ ] `Komputer` memakai sikap
- [ ] Uji simulasi `inti/` dan `cap()`
- [ ] Simpanan dan room tidak berubah
- [ ] Gambar tanpa wajah, bunyi tanpa musik
- [ ] Panduan, "Cara bermain", README, dan situs dua bahasa; catatan rilis
- [ ] Dipotret lewat Robolectric, tegak dan mendatar
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### A8 (dari #8): Tombol Menyerah di menu jeda (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Cek ketersediaan Menyerah di menu jeda. Bila belum ada, tambahkan dengan dialog konfirmasi.
- Kerajaannya runtuh menjadi kalah, pemain boleh terus menonton atau keluar.
- Dalam multiplayer ini perintah lockstep.
- Tidak mengubah aturan bawaan "tanpa batas waktu dan tanpa seri"; ini hanya opsi tambahan.

- [ ] Cek tombol Menyerah di menu jeda
- [ ] Tambahkan tombol dengan dialog konfirmasi bila belum ada
- [ ] Keruntuhan kerajaan = kalah, otonomi menonton atau keluar
- [ ] Multiplayer: perintah lockstep
- [ ] Uji, catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### A3 + A4: Antrean Perintah Berurutan + Patroli Rute (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Tombol Rute: ketuk, lalu titik A, B, C. Pasukan jalan ke A, menyerang di B, berjaga di C.
- Batasi 5 titik per unit. Titik rute ikut keadaan simulasi dan perintah lockstep.
- Tampilan garis putus-putus tipis dengan nomor urut kecil, warna `Gaya` (`TALI` atau `AKSEN`), tanpa lapisan layar penuh.
- Patroli: titik A dan B, bolak-balik, melawan musuh di sepanjang rute, kembali ke jalurnya.
- Dibangun di atas mekanisme antrean perintah.

- [ ] Antrean perintah berurutan (Mode Rute) di `inti/`
- [ ] Tampilan garis putus-putus dengan nomor urut
- [ ] Batasi 5 titik per unit
- [ ] Patroli Rute (A–B–A)
- [ ] Uji simulasi dan lockstep
- [ ] Panduan, "Cara bermain", catatan rilis dua bahasa
- [ ] Dipotret lewat Robolectric, tegak dan mendatar
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### A5: Baris Depan dan Baris Belakang Otomatis (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Rombongan campuran menyerang sambil berjalan ke satu titik: garis depan di sisi terdekat musuh, jarak jauh di belakang dalam jangkauan serang.
- Opsional: Formasi Rapat (mudah digerakkan bersama, rawan area damage) dan Renggang (aman dari area, perpindahan lebih lambat).
- Harus diuji dengan ratusan unit dan dipakai `Komputer` sebelum rilis. Risiko unit saling menghalangi di pintu gerbang/tikungan sempit.

- [ ] Logika formasi baris depan/belakang di `inti/`
- [ ] Opsi Formasi Rapat / Renggang
- [ ] Uji dengan ratusan unit + `Komputer`
- [ ] Panduan dan catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### A6: Modal Perang (Deathmatch) dan Pertempuran Kilat (Turbo) (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Modal Perang: mulai di zaman Kedatuan dengan persediaan besar (mis. 1.000 makanan, 1.000 kayu, 500 emas, 500 batu). Fokus langsung ke tentara, armada, dan pengepungan.
- Pertempuran Kilat/Turbo: pengumpulan, konstruksi, latihan, riset lebih cepat (mis. 1,75× atau 2×). Kerusakan serangan tidak digandakan.
- Dibuat sebagai preset di `Aturan`/`Persiapan`, dipilih di layar sebelum bermain maupun room.
- `Komputer` perlu urutan pembangunan khusus saat modal melimpah.

- [ ] Preset Modal Perang di `Aturan`/`Persiapan`
- [ ] Preset Pertempuran Kilat/Turbo (pengali kecepatan, tidak digandakan kerusakan)
- [ ] Urutan pembangunan `Komputer` untuk modal melimpah
- [ ] Uji simulasi
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

## Gelombang 2: Kedalaman strategi dan peta

### C11: Upeti antar Pemain (Tribute) (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Mengirim makanan, kayu, emas, atau batu kepada kerajaan lain yang sedang damai atau setim.
- Tombol di kartu Pasar atau panel statistik kerajaan.
- Pajak pengiriman 10% dan batas jumlah per pengiriman.
- Masuk ke simulasi sebagai perintah `Penyuruh` agar lockstep tetap sama.
- Bot ikut memakai secara wajar (setim dengan emas berlebih membantu sekutu yang kekurangan).

- [ ] Perintah Upeti antar Pemain di `inti/`
- [ ] Tombol di kartu Pasar / panel statistik
- [ ] Pajak 10% dan batas pengiriman
- [ ] Bot logika tribute
- [ ] Uji simulasi dan lockstep
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### C14: Ping Taktis di Peta dan Minimap (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Tombol tanda cepat: Serang/Kumpul di sini, Pertahankan di sini, Musuh terlihat di sini, Butuh bantuan.
- Lingkaran berdenyut tampil beberapa detik di medan dan minimap hanya untuk pengirim dan sekutunya.
- Pesan jaringan hanya kode jenis tanda dan koordinat, bukan teks `dwi`. Label diterjemahkan di masing-masing HP.
- Bot sekutu boleh menanggapi secara deterministik di `inti/`, dibatasi akal sehat (perhitungan kekuatan).

- [ ] Sistem ping taktis di `inti/`
- [ ] Tampilan lingkaran berdenyut di medan dan minimap
- [ ] Pesan jaringan: kode jenis + koordinat
- [ ] Respons bot sekutu deterministik
- [ ] Uji simulasi dan lockstep
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### C15: Pilihan Tampilan Warna (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Pengaturan tampilan di HP masing-masing, tidak dikirim ke simulasi.
- Warna Kerajaan (sekarang), Warna Tim, atau Sekutu–Musuh (diri sendiri hijau, sekutu biru, musuh merah, netral kelabu).
- Berbeda dengan garis tepi (`GarisTepi`/`Siluet`) yang muncul pada objek yang dipilih/disentuh.
- Uji lewat tangkapan Robolectric supaya pewarnaan ulang kain tidak membuat pakaian dan detail senjata menyatu.

- [ ] Opsi tampilan warna di Pengaturan (HP lokal)
- [ ] Tiga mode: Kerajaan, Tim, Sekutu–Musuh
- [ ] Uji Robolectric: warna tidak menyelimuti detail senjata/pakaian
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### D17: Urai Emas dan Batu Intan di Titik Rebutan (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Variasi petak gunung: uraian emas dengan warna lebih pekat/berkilau lewat skrip `tools/`.
- Kandungan lebih besar (mis. 5.000 per petak dibanding 2.500) atau laju ambil lebih cepat.
- Generator menaruhnya di tempat tidak aman: dekat lembah tengah, mulut selat, atau tanah antara dua kerajaan.
- Pemain mengambil keputusan: tambang jauh yang aman atau ladang emas pusat dengan pengawalan pasukan.

- [ ] Variasi petak gunung uraian emas/batu di generator peta
- [ ] Kandungan lebih besar / laju ambil lebih cepat
- [ ] Penempatan di tempat strategis (tidak di samping Candi awal)
- [ ] Uji generator peta dan `StandarPeta`
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### E20: Preset "Perang Tuah" dan "Tanpa Tuah" (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Pengali lama pengisian tuah di `Aturan`.
- Standar: 6 menit (sekarang). Perang Tuah: 2,5–3 menit. Perang Murni: tuah mati.
- Aba-aba 4 detik tetap ada supaya penghindaran tetap mungkin dan adil.
- `Komputer` sudah bisa memakai dan menghindari tuah, pastikan tidak mengirit tuah terlalu lama saat mode aktif.

- [ ] Pengali lama pengisian tuah di `Aturan`
- [ ] Preset Perang Tuah (2,5–3 menit) dan Perang Murni (mati)
- [ ] Aba-aba 4 detik tetap berlaku
- [ ] `Komputer` penyesuaian waktu iring tuah
- [ ] Uji simulasi
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### E22: Sabotase Gerbang oleh Telik Sandi (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Telik sandi menyusup ke gerbang (kayu maupun bata) → gerbang terbuka paksa dan tidak dapat ditutup selama 25 detik.
- Pemilik gerbang menerima peringatan jelas dan suara non-musik (kentongan/besi), serta penanda visual pada gerbang.
- Kontra yang sudah tersedia: anjing penjaga (6 petak), pasukan memeriksa (4 petak), menara (5 petak), penjaga dekat gerbang.
- **Catatan penting:** Dukun/Tabib/Anjing belum dicoba pemilik di HP (build 288). Uji existing tahap 27 dulu sebelum menambah beban keseimbangan baru. Jangan tambah efek pikiran baru untuk Dukun.

- [ ] Target gerbang baru untuk Telik Sandi
- [ ] Gerbang terbuka paksa 25 detik, tidak bisa ditutup
- [ ] Peringatan pemilik gerbang + suara non-musik + penanda visual
- [ ] Uji keseimbangan dengan kontra yang ada
- [ ] Pastikan tahap 27 (dukun/tabib/anjing) sudah diuji HP dulu
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### E23 (Opsional): Elang Pengintai (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Bukan pesawat. Kemampuan lepas satu kali dari Menara/Candi dengan pengisian waktu.
- Terbang lurus ke titik tujuan melintasi gunung dan laut, membuka kabut kecil di sekitarnya selama penerbangan singkat, lalu kembali/lenyap.
- Biayanya besar: jalur terbang berbeda dari `Jalur` darat/laut, perlu gambar bayangan dan penumpukan kedalaman isometrik di `app`, interaksi dengan kabut, aturan apakah bisa diserang pemanah.
- Kerjakan hanya jika ide lain sudah matang.

- [ ] Rancangan detail elang pengintai (hanya jika ide lain matang)
- [ ] Jalur terbang dan gambar bayangan di `app`
- [ ] Interaksi kabut dan aturan serang pemanah
- [ ] Uji performa dan isometrik depth
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

## Gelombang 3: Fondasi besar dan jangka panjang

### F24: Kepribadian Bot (Gaya Strategi, Bukan Curang) (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Pilihan Gaya Bot per slot lawan: Seimbang (bawaan), Penyerbu Darat, Penguasa Laut, Kubu dan Bandar.
- Modal dan kecepatan kerja sama dengan pemain; kecerdasan dan gaya strategi yang berbeda.
- Disimpan dalam `Aturan`/`Susunan` (ikut permainan tersimpan dan room). Dibaca `Komputer`, `Armada`, `Perantau`, `JuruPagar`.
- Melankan nilai ulang 21 kerajaan × 9 peta × kombinasi lawan tanpa menambah unit baru.

- [ ] Opsi Gaya Bot di `Aturan`/`Susunan`
- [ ] Logika gaya di `Komputer`, `Armada`, `Perantau`, `JuruPagar`
- [ ] Simpanan dan room ikut menyimpan gaya bot
- [ ] Uji simulasi
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### F25: Koordinasi Serangan Sekutu dan Pertolongan Bot (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Bot yang satu tim berperang bersama: sepakat menyerang satu target yang sama, mengumpulkan pasukan dulu sebelum bergerak serentak.
- Bila Candi/kota sekutu diserang besar, bot mengirim sebagian pasukan untuk membantu bila dirinya sendiri tidak sedang terancam runtuh.
- Komunikasi koordinasi murni lewat keadaan deterministik di `inti/`, bukan `Random`.
- Padukan dengan Ping Taktis (#C14): pemain manusia bisa ikut menentukan target.

- [ ] Koordinasi target serang lintas kerajaan sekutu di `inti/`
- [ ] Pertolongan bot saat sekutu diserang besar
- [ ] Deterministik, tanpa `Random`
- [ ] Integrasi dengan Ping Taktis
- [ ] Uji simulasi dan lockstep
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### G27: Rekaman dan Putar Ulang Pertandingan (Replay) (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Multiplayer memakai lockstep dan simulasi deterministik `inti/`. Semua HP menjalankan hitungan yang sama dari keadaan awal dan perintah yang sama.
- Berkas replay lokal menyimpan: nomor build/versi logika, peta/seed, titik muncul, kerajaan, tingkat/gaya bot, `Aturan` awal, dan daftar `Perintah` pemain dengan nomor giliran/tick.
- Pemutar: jalan 1×, 2×, 3×, jeda, lihat sudut pandang kerajaan mana pun, lompat ke menit tertentu (checkpoint `Keadaan` otomatis tiap 1–2 menit), verifikasi integritas dengan `cap()`.
- Batasi kompatibilitas replay pada build yang sama.

- [ ] Format berkas replay lokal
- [ ] Rekam daftar Perintah pemain dengan tick
- [ ] Pemutar replay: 1×/2×/3×, jeda, lihat sudut pandang kingdom
- [ ] Checkpoint `Keadaan` otomatis tiap 1–2 menit
- [ ] Verifikasi integritas `cap()`
- [ ] Batasi kompatibilitas pada build yang sama
- [ ] Uji determinisme dan reproduksi bug
- [ ] Catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### G28: Penanda Peristiwa pada Grafik Layar Akhir (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Tambahkan titik penanda di atas garis waktu grafik kekuatan dari `Riwayat`: naik zaman, serangan besar pertama, tuah candi dilepas, kampung berpindah pihak, bangunan pusat roboh.
- Ketuk penanda untuk melihat satu baris keterangan dua bahasa.

- [ ] Titik penanda di grafik layar akhir
- [ ] Daftar peristiwa: naik zaman, serang besar, tuah, kampung, bangunan pusat roboh
- [ ] Ketuk penanda → keterangan dua bahasa
- [ ] Data dari `Riwayat` yang sudah ada
- [ ] Uji, catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### G29: Lapisan Informasi pada Peta Besar (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Tombol Peta membuka peta Nusantara dengan pilihan lapisan: Pemilik Kampung, Selat dan Cukai, Sumber Daya yang Pernah Dilihat, Kotak Pandangan Kamera Saat Ini.
- Patuhi kabut secara ketat: tidak menampilkan unit musuh yang tidak terlihat, tidak menampilkan sumber daya baru di tempat yang belum pernah dilihat.

- [ ] Opsi lapisan di Tombol Peta
- [ ] Lapisan Pemilik Kampung, Selat dan Cukai, Sumber Daya Pernah Dilihat, Kotak Kamera
- [ ] Patuhi kabut perang secara ketat
- [ ] Uji, catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### G30: Penanda Kamera Lokal (Bookmark Lokasi) (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Tiga tombol atau tahan minimap untuk menyimpan dan melompat ke lokasi: Basis 1 (Candi), Basis 2 (kota perluasan), Garis Depan.
- Disimpan hanya sebagai keadaan tampilan di HP untuk permainan yang sedang berjalan. Tidak masuk `Keadaan`, tidak dikirim ke room.

- [ ] Tiga slot bookmark kamera di minimap
- [ ] Simpan dan lompat ke lokasi (Basis 1, Basis 2, Garis Depan)
- [ ] Hanya keadaan tampilan di HP, tidak masuk `Keadaan`/room
- [ ] Uji, catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

### G31: Riwayat Pertandingan Lokal dan Pencapaian Kosmetik (permintaan pemilik 2027-01-01)
**Cabang usulan:** `claude/project-thread-XXXXXX`, dari `main`.

Rancangan:
- Disimpan sepenuhnya di HP, tanpa akun dan tanpa internet.
- Riwayat pertandingan: puluhan permainan terakhir (tanggal, kerajaan, peta, lawan, lama, hasil, gelar).
- Pencapaian lokal: menang dengan 21 kerajaan, menang tanpa tuah, menang dengan mayoritas kampung, menang perang laut besar, menang peta buatan tertentu.
- Hadiah hanya hiasan lontar, pigura nama, atau gelar profil di layar lokal. Tidak ada bonus serangan/kecepatan/sumber daya permanen.

- [ ] Riwayat pertandingan lokal di HP
- [ ] Pencapaian kosmetik (hiasan lontar, pigura nama, gelar profil)
- [ ] Tidak ada bonus permanen yang mengganggu keadilan
- [ ] Tidak perlu akun/internet
- [ ] Uji, catatan rilis dua bahasa
- [ ] APK dirakit di PR
- [ ] Digabung ke `main` atas persetujuan pemilik
- [ ] Dicoba di HP

## Feedback pemilik (2027-01-01): catatan yang dikerjakan menyusul

Feedback pemilik dicatat dulu di sini, dikerjakan menyusul setelah rencana di atas selesai tiap tahap (satu tahap satu waktu).

### 1. Warga dan sumber daya
- Indikator aktivitas pada sprite warga: kapak saat menebang, keranjang kosong saat mengumpulkan buah (bukan hanya saat membawa), karung saat menambang, karung emas dan batu dibedakan.
- Bar sumber daya menampilkan jumlah warga per aktivitas (menebang, makanan, batu, emas, dan lainnya).
- Statistik unit yang dipilih, termasuk jumlah sumber daya yang dibawa warga.
- Perintah manual menyetor: pilih warga lalu ketuk Lumbung/Candi, atau tombol khusus menyetor muatan.
- Penyetoran bisa dari sisi mana pun, seperti mekanik menyerang.
- Perpendek waktu tunggu perilaku otomatis: warga menganggur segera bekerja; yang membawa sumber daya segera menyetor.

### 2. Pelatihan, riset, dan antrean
- Pembatalan antrean pelatihan dan riset dengan pengembalian 100% sumber daya.
- Tampilan antrean pelatihan: isi dan urutan.
- Beberapa Bengkel: riset lebih dari satu item bersamaan, atau waktu riset dipercepat.
- Beberapa Barak: perlu dikonfirmasi di kode apakah melatih unit berbeda bersamaan sudah memungkinkan.

### 3. Seleksi dan regu
- Setelah box selection, satu tombol per jenis unit terpilih untuk memilih ulang jenis itu.
- Unit bisa dikeluarkan dari regu.

### 4. Bangunan
- Perlonggar jarak antar bangunan (hemat ruang) dengan jaminan tidak menghalangi spawn point.
- Ganti nama "Bengkel" menjadi "Pandai Besi".

### 5. Pembaruan versi
- Saat game dibuka, periksa versi terbaru otomatis; bila ada, tampilkan saran pembaruan.

### 6. Bug
- Kapal yang diperintahkan menyerang kapal bergerak maju-mundur di tempat (temuan tinjauan yang tercatat di `PROGRES.md`, dirinci di sini).
