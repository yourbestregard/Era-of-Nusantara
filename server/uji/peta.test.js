'use strict';
const test = require('node:test');
const assert = require('node:assert/strict');
const fs = require('node:fs');
const os = require('node:os');
const path = require('node:path');
const { deflateSync } = require('node:zlib');
const { GudangPeta, baca, kekurangan } = require('../nusantara/peta.js');
const { Galat } = require('../nusantara/ruang.js');
const { contoh } = require('./contoh-peta.js');

const kunci = (h) => h.repeat(20);

function gudang(t, isi = {}) {
  const folder = fs.mkdtempSync(path.join(os.tmpdir(), 'peta-'));
  t.after(() => fs.rmSync(folder, { recursive: true, force: true }));
  const jam = { t: 1_000_000 };
  const buat = () => new GudangPeta({ folder, kini: () => (jam.t += 20_000), ...isi });
  return { folder, jam, buat, g: buat() };
}

const kiriman = (lain = {}) => ({ kunci: kunci('a'), judul: 'Padang Uji', pembuat: 'Ayu', isi: contoh(), ...lain });
/** Peta sah yang berbeda-beda: satu petak hutan di tempat lain. */
const beda = (n) => contoh({ ubah: (x, y, h) => (x === 40 + n && y === 2 ? 'H' : h) });

test('peta contoh memenuhi standar, dan tiap kekurangan ketahuan', () => {
  const kurang = (o) => kekurangan(baca(contoh(o)));
  assert.equal(kurang(), null);
  assert.match(kurang({ titik: [[20, 20]] }), /2 titik muncul/);
  assert.match(kurang({ titik: [[20, 20], [40, 40]] }), /terlalu dekat/);
  assert.match(kurang({ ubah: (x, y, h) => (x === 22 && y === 22 ? 'S' : h) }), /air/);
  for (const [huruf, nama] of [['H', /pohon/], ['M', /semak/], ['E', /emas/], ['B', /batu/]]) assert.match(kurang({ ubah: (x, y, h) => (h === huruf ? 'D' : h) }), nama);
  assert.match(kurang({ ubah: (x, y, h) => (h === 'D' && Math.hypot(x - 20, y - 20) > 11 ? 'G' : h) }), /Lahan/);
  assert.match(kurang({ ubah: (x, y, h) => (x + y === 96 || x + y === 97 ? 'G' : h) }), /tidak bisa didatangi/);
  assert.match(kurang({ kampung: 'sawu,30,30' }), /kampung/);
});

test('terpisah laut boleh bila keduanya dekat laut yang sama, danau kecil tidak', () => {
  const selat = (lebar) => contoh({ ubah: (x, y, h) => (Math.abs(x + y - 95) < lebar ? 'L' : h), kampung: '' });
  assert.equal(kekurangan(baca(selat(26))), null);
  assert.match(kekurangan(baca(selat(6))), /tidak bisa didatangi/); // lautnya terlalu jauh untuk dermaga
  const kolam = contoh({ ubah: (x, y, h) => (x + y === 96 || x + y === 97 ? 'G' : Math.abs(x - 46) < 3 && Math.abs(y - 40) < 3 ? 'L' : h), kampung: '' });
  assert.match(kekurangan(baca(kolam)), /tidak bisa didatangi/);
});

test('isi yang rusak atau berlebihan ditolak', () => {
  const bungkus = (t) => deflateSync(Buffer.from(t)).toString('base64');
  const buruk = [
    undefined, 7, '', 'bukan base64!', 'AAAA', contoh().slice(0, 50), 'A'.repeat(40_000),
    bungkus('1;96;96;20,20 75,75;;9215D'), bungkus('1;96;96;20,20 75,75;;9217D'), bungkus('1;96;96;20,20 75,75;;9216Z'),
    bungkus('2;96;96;20,20 75,75;;9216D'), bungkus('1;97;96;20,20 75,75;;9312D'), bungkus('1;4000;4000;20,20 75,75;;D'),
    bungkus('1;96;96;1,1 75,75;;9216D'), bungkus('1;96;96;20,20 75,75;a,40,40 a,60,40;9216D'), bungkus('1;96;96;20,20 75,75;;99999999D'),
    bungkus(`1;96;96;20,20 75,75;;${'D'.repeat(400_000)}`),
  ];
  for (const isi of buruk) assert.throws(() => baca(isi), Galat, String(isi).slice(0, 30));
});

test('peta yang dikirim langsung terdaftar dan tetap ada sesudah server dinyalakan ulang', (t) => {
  const d = gudang(t);
  const { kode } = d.g.kirim(kiriman({ judul: '  Padang\n Uji ', pembuat: 'Ayu' }));
  assert.match(kode, /^[a-z0-9]{8}$/);
  d.g.dimainkan(kode);
  d.g.dimainkan(kode);
  d.g.simpan();
  const g2 = d.buat();
  const [p] = g2.daftar({ kunci: kunci('a') }).isi;
  assert.deepEqual(p, { kode, judul: 'Padang Uji', pembuat: 'Ayu', lebar: 96, tinggi: 96, titik: 2, dimainkan: 2, milik: true });
  assert.equal(g2.daftar({}).isi[0].milik, false);
  assert.deepEqual(g2.ambil(kode), { kode, judul: 'Padang Uji', pembuat: 'Ayu', titik: 2, isi: contoh() });
  assert.equal(g2.ambil('../../etc'), null);
  // Kunci HP tidak ikut tertulis di server.
  assert.ok(!fs.readFileSync(path.join(d.folder, `${kode}.json`), 'utf8').includes(kunci('a')));
  assert.deepEqual(fs.readdirSync(d.folder), [`${kode}.json`]);
});

test('hanya pembuatnya yang memperbarui dan menghapus', (t) => {
  const { g } = gudang(t);
  const { kode } = g.kirim(kiriman());
  g.dimainkan(kode);
  assert.throws(() => g.hapus({ kunci: kunci('b'), kode }), /Hanya pembuatnya/);
  assert.throws(() => g.kirim(kiriman({ kunci: kunci('b'), isi: beda(1), ganti: kode })), /Hanya pembuatnya/);
  const baru = g.kirim(kiriman({ judul: 'Padang Baru', isi: beda(1), ganti: kode })).kode;
  assert.notEqual(baru, kode);
  assert.equal(g.ambil(kode), null);
  assert.deepEqual(g.daftar({}).isi.map((p) => [p.judul, p.dimainkan]), [['Padang Baru', 1]]);
  // Hanya judulnya yang diganti: isinya sama dengan miliknya sendiri, jadi boleh.
  const lagi = g.kirim(kiriman({ judul: 'Padang Lagi', isi: beda(1), ganti: baru })).kode;
  g.hapus({ kunci: kunci('a'), kode: lagi });
  assert.equal(g.daftar({}).jumlah, 0);
  assert.equal(g.hapus({ kunci: kunci('a'), kode: lagi }).t, 'peta_terhapus');
});

test('kembaran, judul kosong, peta kurang, dan kiriman beruntun ditolak', (t) => {
  const { g, jam } = gudang(t);
  g.kirim(kiriman());
  assert.throws(() => g.kirim(kiriman({ kunci: kunci('b') })), /sudah ada: Padang Uji oleh Ayu/);
  assert.throws(() => g.kirim(kiriman({ judul: ' \n ', isi: beda(1) })), /Judul/);
  assert.throws(() => g.kirim(kiriman({ pembuat: '', isi: beda(1) })), /nama pembuat/);
  assert.throws(() => g.kirim(kiriman({ isi: contoh({ titik: [[20, 20]] }) })), /titik muncul/);
  assert.throws(() => g.kirim(kiriman({ kunci: 'pendek', isi: beda(1) })), /pengenal/);
  g.kirim(kiriman({ isi: beda(1) }));
  jam.t -= 19_000;
  assert.throws(() => g.kirim(kiriman({ isi: beda(2) })), /Tunggu/);
});

test('daftar dicari, diurutkan, dan dibagi per halaman', (t) => {
  const { g } = gudang(t);
  const kode = [];
  for (let i = 0; i < 35; i++) kode.push(g.kirim(kiriman({ kunci: kunci('abcd'[i % 4]), judul: `Peta ${i}`, pembuat: i % 2 ? 'Bima' : 'Ayu', isi: beda(i) })).kode);
  const satu = g.daftar({});
  assert.deepEqual([satu.jumlah, satu.isi.length, satu.isi[0].judul], [35, 30, 'Peta 34']);
  assert.deepEqual(g.daftar({ lewati: 30 }).isi.map((p) => p.judul), ['Peta 4', 'Peta 3', 'Peta 2', 'Peta 1', 'Peta 0']);
  g.dimainkan(kode[7]);
  assert.equal(g.daftar({ urut: 'ramai' }).isi[0].judul, 'Peta 7');
  assert.equal(g.daftar({ cari: 'bIMa' }).jumlah, 17);
  assert.equal(g.daftar({ cari: 'peta 12' }).jumlah, 1);
  assert.equal(g.daftar({ milik: true, kunci: kunci('a') }).jumlah, 9);
  assert.equal(g.daftar({ milik: true }).jumlah, 0);
});
