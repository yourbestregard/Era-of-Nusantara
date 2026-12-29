# Kedatuan

**Baca `AGENTS.md`, `PERMINTAAN.md`, dan `PROGRES.md` sebelum mulai, dan perbarui `PROGRES.md` setiap ada perubahan; catat permintaan pemilik di `PERMINTAAN.md`.**

@AGENTS.md

Game strategi real-time orisinal untuk Android, bertema kerajaan Nusantara.

## Aturan
- Semua teks di game ditulis dalam bahasa Indonesia dan Inggris sekaligus, lewat `dwi("...", "...")` atau `"..." en "..."` (rinciannya di `AGENTS.md`). Suara orang tetap berbahasa Indonesia.
- Gambar dan suara diutamakan buatan sendiri; aset berlisensi bebas boleh (catat di `ASET.md`). Jangan menyalin aset game lain.
- Orang dan hewan selalu digambar tanpa wajah (prinsip pemilik; rinciannya di `AGENTS.md`).
- Tanpa musik, juga pada tanda kejadian, video, dan situs (prinsip pemilik; rinciannya di `AGENTS.md`).
- Harus jalan di mode portrait dan landscape.
- Logika game di `inti/` (Kotlin murni, wajib ada uji); tampilan di `app/`.
- Kerjakan per tahap, lalu berhenti dan minta konfirmasi.

## Uji dan build
`gradle :inti:test :app:assembleRelease` (dijalankan GitHub Actions; APK ada di Releases `uji`).
`app/uji.keystore` hanya untuk build uji, jangan dipakai untuk rilis resmi.
