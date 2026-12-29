'use strict';
// Peta komunitas: diterima dari pemain, diperiksa, dan langsung bisa diunduh siapa pun, tanpa ada yang
// mendatanya. Satu berkas JSON per peta, di folder di luar modul ini supaya tidak ikut terhapus saat
// modulnya diperbarui. Syarat minimumnya sama dengan StandarPeta.kt di gamenya; bila satu berubah, ubah
// keduanya (ServerTest di inti/ membandingkan putusannya).
const fs = require('node:fs');
const path = require('node:path');
const { createHash, randomInt } = require('node:crypto');
const { inflateSync } = require('node:zlib');
const { Galat, rapikan } = require('./ruang.js');

const PETA_MAKS = 3000;
const MILIK_MAKS = 40;          // peta per HP
const HALAMAN = 30;
const ISI_MAKS = 30_000;        // huruf
const KEMBANG_MAKS = 256 * 1024;
const JEDA_KIRIM = 10_000;      // antara dua kiriman dari HP yang sama
const JUDUL_MAKS = 28;
const PEMBUAT_MAKS = 20;
const HURUF = 'abcdefghjkmnpqrstuvwxyz23456789';
const KODE = /^[a-z0-9]{8}$/;

// ---- Standar minimum ----

const S = { SISI_MIN: 64, SISI_MAKS: 200, KELIPATAN: 8, TITIK_MIN: 2, TITIK_MAKS: 16, TEPI: 12, JARAK_TITIK: 36, KERING: 7, JARI: 18,
  LAHAN: 450, KAMPUNG_MAKS: 12, JAUH_KOTA: 23, JAUH_KAMPUNG: 13, TANAH_KAMPUNG: 4, PESISIR: 24, LAUT_MIN: 200 };
const BAHAN = { kayu: [60, 'pohon'], makanan: [6, 'semak makanan'], emas: [8, 'emas'], batu: [6, 'batu'] };
const LAUT = new Set(['L', 'I']);
const TAMBANG = { H: 'kayu', M: 'makanan', E: 'emas', B: 'batu' };

/** Sama dengan Peta.acak di gamenya, termasuk pembulatan 32 bitnya. */
function acak(x, y) {
  let h = (Math.imul(x, 374761393) + Math.imul(y, 668265263)) | 0;
  h = Math.imul(h ^ (h >>> 13), 1274126177);
  return (h ^ (h >>> 16)) & 0x7fffffff;
}
const gunungEmas = (x, y) => acak(Math.trunc(x / 3) + 91, Math.trunc(y / 3) + 17) % 100 < 25;

const jarak = (a, b) => Math.hypot(a.x - b.x, a.y - b.y);

/** Uraikan isi peta; melempar Galat bila rusak. */
function baca(isi) {
  const rusak = () => new Galat('Isi petanya rusak');
  if (typeof isi !== 'string' || !isi || isi.length > ISI_MAKS || !/^[A-Za-z0-9+/]+=*$/.test(isi)) throw rusak();
  let ruas;
  try { ruas = inflateSync(Buffer.from(isi, 'base64'), { maxOutputLength: KEMBANG_MAKS }).toString('latin1').split(';'); } catch { throw rusak(); }
  if (ruas.length !== 6 || ruas[0] !== '1') throw rusak();
  const [lebar, tinggi] = [Number(ruas[1]), Number(ruas[2])];
  for (const n of [lebar, tinggi]) if (!Number.isInteger(n) || n < S.SISI_MIN || n > S.SISI_MAKS || n % S.KELIPATAN) throw rusak();
  const daftar = (t, pola) => (t ? t.split(' ') : []).map((k) => { if (!pola.test(k)) throw rusak(); return k.split(','); });
  const titik = daftar(ruas[3], /^\d{1,3},\d{1,3}$/).map(([x, y]) => ({ x: +x, y: +y }));
  const kampung = daftar(ruas[4], /^[a-z0-9_]{1,32},\d{1,3},\d{1,3}$/).map(([kode, x, y]) => ({ kode, x: +x, y: +y }));
  if (titik.length > S.TITIK_MAKS || kampung.length > S.KAMPUNG_MAKS || new Set(kampung.map((k) => k.kode)).size !== kampung.length) throw rusak();
  const dalam = (p, tepi) => p.x >= tepi && p.y >= tepi && p.x < lebar - tepi && p.y < tinggi - tepi;
  if (!titik.every((t) => dalam(t, S.TEPI)) || !kampung.every((k) => dalam(k, S.TANAH_KAMPUNG))) throw rusak();
  if (!/^(\d{0,5}[DHGSLPMEBI])+$/.test(ruas[5])) throw rusak();
  const petak = new Array(lebar * tinggi);
  let i = 0;
  for (const [, n, huruf] of ruas[5].matchAll(/(\d*)([A-Z])/g)) {
    const banyak = Math.max(1, Number(n || 1));
    if (i + banyak > petak.length) throw rusak();
    petak.fill(huruf, i, i + banyak);
    i += banyak;
  }
  if (i !== petak.length) throw rusak();
  return { lebar, tinggi, titik, kampung, petak };
}

/** Kekurangan pertama peta ini, atau null bila memenuhi standar minimum. */
function kekurangan(p) {
  const { lebar, tinggi, titik, petak } = p;
  const huruf = (x, y) => (x >= 0 && y >= 0 && x < lebar && y < tinggi ? petak[y * lebar + x] : 'L');
  if (titik.length < S.TITIK_MIN) return `Perlu paling sedikit ${S.TITIK_MIN} titik muncul`;
  for (const [i, t] of titik.entries()) {
    const sebut = `titik muncul ${i + 1}`;
    if (titik.some((u) => u !== t && jarak(t, u) < S.JARAK_TITIK)) return `Titik muncul ${i + 1} terlalu dekat dengan titik lain`;
    for (let y = -S.KERING; y <= S.KERING; y++) for (let x = -S.KERING; x <= S.KERING; x++) {
      if (LAUT.has(huruf(t.x + x, t.y + y)) || huruf(t.x + x, t.y + y) === 'S') return `Ada air di ${sebut}`;
    }
    let lahan = 0;
    const banyak = { kayu: 0, makanan: 0, emas: 0, batu: 0 };
    for (let dy = -S.JARI; dy <= S.JARI; dy++) for (let dx = -S.JARI; dx <= S.JARI; dx++) {
      if (dx * dx + dy * dy > S.JARI * S.JARI) continue;
      const [x, y] = [t.x + dx, t.y + dy];
      const h = huruf(x, y);
      if ('DHMEB'.includes(h)) lahan++;
      if (Math.abs(dx) <= S.KERING && Math.abs(dy) <= S.KERING) continue;
      const s = h === 'G' ? (gunungEmas(x, y) ? 'emas' : 'batu') : TAMBANG[h];
      if (s) banyak[s]++;
    }
    if (lahan < S.LAHAN) return `Lahan di ${sebut} terlalu sempit`;
    for (const [s, [perlu, nama]] of Object.entries(BAHAN)) if (banyak[s] < perlu) return `Kurang ${nama} di dekat ${sebut}`;
  }
  if (terpisah(p)) return 'Ada titik muncul yang tidak bisa didatangi dari titik lain';
  for (const k of p.kampung) {
    if (titik.some((t) => jarak(t, k) < S.JAUH_KOTA) || p.kampung.some((l) => l !== k && jarak(l, k) < S.JAUH_KAMPUNG)) return 'Ada kampung yang terlalu dekat dengan titik muncul atau kampung lain';
  }
  return null;
}

/** Ada titik yang tidak bisa didatangi dari titik pertama, lewat darat maupun lewat laut terluas. */
function terpisah({ lebar, tinggi, titik, petak }) {
  const n = petak.length;
  const laut = (i) => LAUT.has(petak[i]);
  const darat = (i) => 'DHSP'.includes(petak[i]);
  const nomor = new Int32Array(n).fill(-1);
  const antre = new Int32Array(n);
  const isi = (awal, baru, sama) => {
    let depan = 0, belakang = 0;
    antre[belakang++] = awal;
    nomor[awal] = baru;
    while (depan < belakang) {
      const q = antre[depan++];
      const x = q % lebar;
      for (const d of [-1, 1, -lebar, lebar]) {
        const r = q + d;
        if (r < 0 || r >= n || (d === -1 && x === 0) || (d === 1 && x === lebar - 1) || nomor[r] >= 0 || !sama(r)) continue;
        nomor[r] = baru;
        antre[belakang++] = r;
      }
    }
    return belakang;
  };
  let berikut = 0, samudra = -1, luas = S.LAUT_MIN - 1;
  for (let i = 0; i < n; i++) {
    if (nomor[i] >= 0) continue;
    if (laut(i)) {
      const l = isi(i, berikut, laut);
      if (l > luas) { luas = l; samudra = berikut; }
      berikut++;
    } else if (darat(i)) isi(i, berikut++, darat);
  }
  const pulau = (t) => nomor[t.y * lebar + t.x];
  const berpantai = (t) => {
    if (samudra < 0) return false;
    for (let dy = -S.PESISIR; dy <= S.PESISIR; dy++) for (let dx = -S.PESISIR; dx <= S.PESISIR; dx++) {
      const [x, y] = [t.x + dx, t.y + dy];
      if (dx * dx + dy * dy > S.PESISIR * S.PESISIR || x < 1 || y < 1 || x >= lebar - 1 || y >= tinggi - 1) continue;
      const i = y * lebar + x;
      if (nomor[i] === pulau(t) && [i - 1, i + 1, i - lebar, i + lebar].some((j) => nomor[j] === samudra)) return true;
    }
    return false;
  };
  const pesisir = new Set(titik.filter(berpantai).map(pulau));
  return titik.some((t) => pulau(t) !== pulau(titik[0]) && !(pesisir.has(pulau(t)) && pesisir.has(pulau(titik[0]))));
}

// ---- Penyimpanan ----

const sidik = (t) => createHash('sha256').update(t).digest('hex');

/** Kunci HP tidak pernah disimpan, hanya sidiknya. */
function pemilikDari(kunci) {
  if (typeof kunci !== 'string' || !/^[A-Za-z0-9]{16,64}$/.test(kunci)) throw new Galat('Tanda pengenal tidak sah');
  return sidik(`peta:${kunci}`);
}

class GudangPeta {
  constructor({ folder = process.env.NUSANTARA_PETA || path.resolve(__dirname, '..', 'nusantara-peta'), kini = Date.now, catat = () => {} } = {}) {
    this.folder = folder;
    this.kini = kini;
    this.catat = catat;
    /** kode -> keterangan tanpa isinya; isinya dibaca dari berkas saat diminta. */
    this.peta = new Map();
    this.kotor = new Set();
    this.kirimanTerakhir = new Map();
    this.muat();
  }

  muat() {
    let nama;
    try {
      nama = fs.readdirSync(this.folder);
    } catch (e) {
      // Belum ada foldernya berarti belum ada yang mengirim.
      if (e.code !== 'ENOENT') this.catat(`folder peta tidak bisa dibuka: ${e.message}`);
      return;
    }
    for (const n of nama) {
      if (!n.endsWith('.json')) continue;
      try {
        const { isi, ...p } = JSON.parse(fs.readFileSync(path.join(this.folder, n), 'utf8'));
        if (KODE.test(p.kode) && n === `${p.kode}.json` && typeof isi === 'string') this.peta.set(p.kode, p);
      } catch (e) {
        this.catat(`peta ${n} dilewati: ${e.message}`);
      }
    }
  }

  berkas(kode) { return path.join(this.folder, `${kode}.json`); }

  tulis(p, isi) {
    fs.mkdirSync(this.folder, { recursive: true });
    const sementara = `${this.berkas(p.kode)}.baru`;
    fs.writeFileSync(sementara, JSON.stringify({ ...p, isi }));
    fs.renameSync(sementara, this.berkas(p.kode));
  }

  isi(kode) {
    try { return JSON.parse(fs.readFileSync(this.berkas(kode), 'utf8')).isi; } catch { return null; }
  }

  /** Keterangan dan isi peta [kode], atau null. */
  ambil(kode) {
    const p = this.peta.get(kode);
    const isi = p && this.isi(kode);
    return isi ? { kode, judul: p.judul, pembuat: p.pembuat, titik: p.titik, isi } : null;
  }

  daftar({ urut, cari, lewati, kunci, milik }) {
    const aku = kunci === undefined ? null : pemilikDari(kunci);
    const kata = rapikan(cari, 40, '').toLowerCase();
    const semua = [...this.peta.values()].filter((p) => (!milik || p.pemilik === aku)
      && (!kata || p.judul.toLowerCase().includes(kata) || p.pembuat.toLowerCase().includes(kata)));
    semua.sort((a, b) => (urut === 'ramai' ? b.dimainkan - a.dimainkan : 0) || b.dibuat - a.dibuat || (a.kode < b.kode ? -1 : 1));
    const mulai = Number.isInteger(lewati) && lewati > 0 ? lewati : 0;
    return {
      t: 'peta_daftar', jumlah: semua.length, lewati: mulai,
      isi: semua.slice(mulai, mulai + HALAMAN).map((p) => ({
        kode: p.kode, judul: p.judul, pembuat: p.pembuat, lebar: p.lebar, tinggi: p.tinggi, titik: p.titik, dimainkan: p.dimainkan, milik: p.pemilik === aku,
      })),
    };
  }

  /**
   * Terima peta baru, atau gantikan peta [ganti] milik orang yang sama. Yang diperbarui mendapat kode baru,
   * supaya HP yang sudah menyimpan isi lamanya tidak salah pakai.
   */
  kirim({ kunci, judul, pembuat, isi, ganti }) {
    const pemilik = pemilikDari(kunci);
    const t = this.kini();
    if (t - (this.kirimanTerakhir.get(pemilik) ?? -Infinity) < JEDA_KIRIM) throw new Galat('Tunggu beberapa detik sebelum mengirim lagi');
    const nama = rapikan(judul, JUDUL_MAKS, '');
    const oleh = rapikan(pembuat, PEMBUAT_MAKS, '');
    if ([...nama].length < 3) throw new Galat('Judul peta paling sedikit 3 huruf');
    if ([...oleh].length < 2) throw new Galat('Isi nama pembuat petanya');
    const p = baca(isi);
    const kurang = kekurangan(p);
    if (kurang) throw new Galat(kurang);
    const lama = ganti ? this.peta.get(ganti) : undefined;
    if (lama && lama.pemilik !== pemilik) throw new Galat('Hanya pembuatnya yang bisa memperbarui peta itu');
    const cap = sidik([p.lebar, p.tinggi, JSON.stringify(p.titik), JSON.stringify(p.kampung), p.petak.join('')].join(';'));
    const kembar = [...this.peta.values()].find((q) => q.cap === cap && q !== lama);
    if (kembar) throw new Galat(`Peta yang sama sudah ada: ${kembar.judul} oleh ${kembar.pembuat}`);
    if (!lama) {
      if (this.peta.size >= PETA_MAKS) throw new Galat('Tempat peta di server sudah penuh');
      if ([...this.peta.values()].filter((q) => q.pemilik === pemilik).length >= MILIK_MAKS) throw new Galat(`Paling banyak ${MILIK_MAKS} peta per HP. Hapus yang lama dulu`);
    }
    let kode;
    do kode = Array.from({ length: 8 }, () => HURUF[randomInt(HURUF.length)]).join(''); while (this.peta.has(kode));
    const baru = {
      kode, judul: nama, pembuat: oleh, lebar: p.lebar, tinggi: p.tinggi, titik: p.titik.length,
      dimainkan: lama?.dimainkan ?? 0, dibuat: t, pemilik, cap,
    };
    try {
      this.tulis(baru, isi);
    } catch (e) {
      this.catat(`peta tidak tersimpan: ${e.message}`);
      throw new Galat('Server tidak bisa menyimpan peta, coba lagi nanti');
    }
    this.peta.set(kode, baru);
    if (lama) this.buang(lama.kode);
    if (this.kirimanTerakhir.size > 1000) this.kirimanTerakhir.clear();
    this.kirimanTerakhir.set(pemilik, t);
    this.catat(`peta ${kode} "${nama}" diterima, sekarang ${this.peta.size}`);
    return { t: 'peta_terkirim', kode, judul: nama, pembuat: oleh };
  }

  hapus({ kunci, kode }) {
    const p = this.peta.get(kode);
    if (p && p.pemilik !== pemilikDari(kunci)) throw new Galat('Hanya pembuatnya yang bisa menghapus peta itu');
    if (p) this.buang(kode);
    return { t: 'peta_terhapus', kode: String(kode) };
  }

  buang(kode) {
    this.peta.delete(kode);
    this.kotor.delete(kode);
    try { fs.unlinkSync(this.berkas(kode)); } catch (e) { this.catat(`peta ${kode} tidak terhapus: ${e.message}`); }
  }

  /** Sebuah permainan dimulai di peta ini. Ditulis berkala, bukan tiap kali. */
  dimainkan(kode) {
    const p = this.peta.get(kode);
    if (!p) return;
    p.dimainkan++;
    this.kotor.add(kode);
  }

  simpan() {
    for (const kode of this.kotor) {
      const isi = this.isi(kode);
      try { if (isi) this.tulis(this.peta.get(kode), isi); } catch (e) { this.catat(`peta ${kode} tidak tersimpan: ${e.message}`); }
    }
    this.kotor.clear();
  }
}

module.exports = { GudangPeta, baca, kekurangan };
