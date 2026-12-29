# Aset dan lisensi

Sprite di `app/src/main/assets/gambar/` dibuat sendiri oleh `tools/buat_gambar.py`, `tools/gambar_kerajaan.py`, `tools/gambar_kota.py`, `tools/gambar_kapal.py`, `tools/gambar_kampung.py`, `tools/gambar_satwa.py`, `tools/gambar_datu.py`, `tools/gambar_tuah.py`, `tools/gambar_sandi.py`, dan `tools/gambar_khas.py` (lisensi mengikuti proyek). Orang dan hewannya sengaja tanpa wajah (lihat `AGENTS.md`); aset dari luar juga harus begitu. Satu aset gambar dari luar:

| Berkas | Dipakai untuk | Sumber | Pembuat | Lisensi |
|---|---|---|---|---|
| `tools/aset/rumput.jpg` (asal `Grass 5.png`) | tekstur dasar tanah berumput | https://github.com/zuujis-cc0/opengameart-texture-14 | LuminousDragonGames | CC0 1.0 |

`app/src/main/assets/lontar/` (urat daun lontar, goresan peta dan jung) dibuat sendiri oleh `tools/gambar_lontar.py`.
`situs/aset/cuplikan/` direkam dari permainannya sendiri. Videonya tanpa suara.

## Huruf
Dibuat dari dua keluarga huruf bebas oleh `tools/buat_huruf.py`: hanya huruf Latin yang dibawa, ukurannya disesuaikan, dan namanya diganti. Teks lisensi aslinya ikut di `app/src/main/assets/huruf/`.

| Berkas | Dipakai untuk | Sumber | Pembuat | Lisensi |
|---|---|---|---|---|
| `isi.ttf`, `tebal.ttf` (asal Mukta Medium dan ExtraBold) | semua tulisan di game | https://github.com/google/fonts/tree/main/ofl/mukta | Girish Dalvi, Ek Type | SIL OFL 1.1 |
| `judul.ttf` (asal Yatra One) | judul dan nama game | https://github.com/google/fonts/tree/main/ofl/yatraone | The Yatra Project Authors | SIL OFL 1.1 |

## Suara
Dirakit oleh `tools/buat_suara.py` (dipotong, dicampur, diubah tinggi nada). Game ini sengaja tanpa musik (lihat `AGENTS.md`); suara dari luar juga tidak boleh memuat musik. Rekaman mentah tidak disimpan di repositori. Bunyi panah (`panah_N.ogg`), kentongan (`kentongan_0.ogg`, `kentongan_aman_0.ogg`), laut (`cetbang_N.ogg`, `jaring_N.ogg`, `karam_N.ogg`), uang cukai (`cukai_N.ogg`), auman harimau (`harimau_N.ogg`), guntur (`musim_0.ogg`), hujan (`hujan_0.ogg`), tuah candi (`tuah_*_0.ogg`), tonggeret (`kemarau_0.ogg`), tanda kejadian (`menang_*`, `kalah_*`, `zaman_*`, `bangunan_selesai_*`, `unit_jadi_*`, dan `diserang_sriwijaya_0.ogg`), serta telik sandi, anjing penjaga, dan dukun (`susup_0.ogg`, `telik_terbongkar_0.ogg`, `gonggong_N.ogg`, `sihir_0.ogg`, `sihir_lepas_0.ogg`) dibuat sendiri tanpa rekaman (lisensi mengikuti proyek).

| Dipakai untuk | Sumber | Pembuat | Lisensi |
|---|---|---|---|
| Kentongan tanda diserang (`diserang_melayu_0.ogg`) dan ketukan pilih (`pilih_0.ogg`) | https://github.com/sgossner/VCSL | Versilian Studios dan penyumbang | CC0 1.0 |
| Efek kerja, tempur, roboh | https://github.com/lavenderdotpet/CC0-Public-Domain-Sounds (paket Kenney, 80-CC0-RPG-SFX, 80-CC0-creature-sfx-2, 100-CC0-wood-metal-SFX, 75-cc0-breaking-falling-hit-sfx) | Kenney, rubberduck, dan lain-lain | CC0 1.0 |
| Kokok ayam pagi (`kokok_0.ogg`) | https://github.com/karolpiczak/ESC-50 klip `4-164859-A` (asal: freesound.org/s/164859 oleh bob58) | bob58 | CC0 1.0 |
| Kandang kerbau (lenguhan sapi yang diturunkan nadanya), kandang ayam, kandang domba | https://github.com/DJWoodZ/Animal-Sounds (asal freesound: josephsardin, Rudmer_Rotteveel, sandeepkurissery) | DJ WoodZ | CC0 1.0 |
