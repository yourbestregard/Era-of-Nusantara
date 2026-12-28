#!/usr/bin/env python3
"""Penguasa 21 kerajaan untuk pilihan Lindungi Datu, beserta payung kebesarannya.

Pakaian dan mahkotanya diilhami arca, catatan, dan pusaka daerahnya; susunannya rekaan (lihat RANCANGAN.md,
tahap 25). Kainnya langsung berwarna kerajaannya, seperti satuan khas. Pembawa payungnya memakai gambar pegawai istana.
Dari akar repositori: python3 tools/gambar_datu.py [kode kerajaan atau awal nama ...], sekitar lima menit untuk semuanya
"""
import math, multiprocessing, os, sys

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
import buat_gambar
from buat_gambar import JALAN, R, REBAH, Model, render, warnai
from gambar_khas import EMAS, GADING, PERAK, WARNA, orang, tergeletak

BESAR = 1.13    # sedikit lebih besar daripada prajurit, supaya mudah ditemukan
TEBAS = 8       # bingkai satu tebasan
KEBESARAN = ('jubah_raja', 'kalung')
GELAP = (158, 104, 70)

def raja(bawah, atas, kepala, senjata, hias=KEBESARAN, **k):
    return dict(dict(bawah=bawah, atas=atas, kepala=kepala, senjata=senjata, gerak='pukul', logam=EMAS, hias=hias), **k)

DATU = {
    'pasai': raja('celana', 'jubah', 'serban', 'pedang'),
    'melayu': raja('kain', 'zirah', 'kirita', 'keris'),
    'sriwijaya': raja('kain', 'zirah', 'kirita', 'pedang', KEBESARAN + ('subang',)),
    'pajajaran': raja('kain', 'zirah', 'mahkota', 'kujang'),
    'mataram': raja('kain', 'telanjang', 'kirita', 'pedang', KEBESARAN + ('subang',), gemuk=1.08),
    'majapahit': raja('kain', 'zirah', 'kirita', 'keris'),
    'bali': raja('poleng', 'zirah', 'kirita', 'keris', KEBESARAN + ('subang',)),
    'selaparang': raja('kain', 'baju', 'tajuk', 'keris'),
    'bima': raja('kain', 'baju', 'salokoa', 'keris'),
    'umalulu': raja('tenun', 'telanjang', 'tanduk', 'parang', kulit=(164, 108, 74)),
    'larantuka': raja('tenun', 'telanjang', 'tajuk', 'parang', KEBESARAN + ('taring',), kulit=GELAP),
    'wehali': raja('tenun', 'telanjang', 'tanduk', 'kelewang', KEBESARAN + ('taring',), logam=PERAK, kulit=GELAP),
    'tanjungpura': raja('kain', 'rompi', 'mahkota', 'keris'),
    'dipa': raja('kain', 'zirah', 'mahkota', 'mandau'),
    'kutai': raja('kain', 'zirah', 'kirita', 'mandau', KEBESARAN + ('subang',)),
    'gowa': raja('celana', 'baju', 'salokoa', 'keris'),
    'luwu': raja('kain', 'baju', 'tajuk', 'pedang'),
    'ternate': raja('celana', 'jubah', 'cendrawasih', 'pedang'),
    'jailolo': raja('celana', 'jubah', 'cendrawasih', 'parang', kulit=(160, 106, 72)),
    'sahulau': raja('cawat', 'telanjang', 'berang', 'parang', KEBESARAN + ('taring', 'daun'), kulit=(140, 92, 62)),
    'onin': raja('rumbai', 'telanjang', 'cendrawasih', 'parang', KEBESARAN + ('lukis',), logam=GADING, kulit=(104, 70, 50)),
}
# Banyak susun payungnya.
SUSUN = {'majapahit': 3, 'sriwijaya': 3, 'bali': 3, 'mataram': 2, 'melayu': 2, 'kutai': 2, 'pajajaran': 2, 'ternate': 2, 'gowa': 2}

def datu(kode, fase=0, serang=None, rebah=0.0):
    m = orang(dict(DATU[kode], kain=WARNA[kode]), fase, serang)
    if rebah: m = tergeletak(m, rebah)
    m.tri = [(p * BESAR, w) for p, w in m.tri]
    return m

def payung(kode):
    """Payung kebesaran; titik asalnya di kaki pembawanya."""
    m, kain = Model(), WARNA[kode]
    n = SUSUN.get(kode, 1)
    m.batang((0, 0, 0.2), (0, 0, 0.92), 0.013, (206, 160, 70), 7)
    for k in range(n):
        z, r = 0.78 + k * 0.1, 0.27 - k * 0.075
        for i in range(16):
            a, b = i * math.tau / 16, (i + 1) * math.tau / 16
            p = lambda s, j, t: (j * math.cos(s), j * math.sin(s), z + t)
            w = kain if i % 2 else warnai(kain, 0.84)
            m.segiempat(p(a, r, 0), p(b, r, 0), p(b, r * 0.55, 0.055), p(a, r * 0.55, 0.055), w)
            m.segitiga(p(a, r * 0.55, 0.055), p(b, r * 0.55, 0.055), (0, 0, z + 0.1), warnai(w, 1.08))
            m.batang(p(a, r, 0), p(b, r, 0), 0.012, EMAS, 5)
            m.batang(p(a, r, 0), p(a, r * 1.01, -0.035), 0.008, EMAS if i % 2 else kain, 4)     # rumbai
            m.batang(p(a, r * 0.55, 0.057), p(b, r * 0.55, 0.057), 0.007, EMAS, 4)
    atas = 0.88 + (n - 1) * 0.1
    m.bola(0, 0, atas + 0.012, 0.022, 0.022, 0.022, EMAS, 8, 6); m.kerucut(0, 0, atas + 0.028, 0.014, 0.002, 0.045, EMAS, 7)
    return m

POSE = dict(lebar=100, tinggi=100, ax=50, ay=82, bayang=0.31, derau=0)
ADEGAN = dict(lebar=136, tinggi=118, ax=68, ay=92, bayang=0.31, derau=0)
PAYUNG = dict(lebar=84, tinggi=140, ax=42, ay=126, bayang=0.0, derau=0)

def daftar(kode):
    """(nama, pembuat, argumen, arah, ukuran) semua gambar penguasa [kode]."""
    t = [(f'payung_{kode}', 'payung', dict(kode=kode), 0, PAYUNG)]
    for a in range(8):
        t += [(f'datu_{kode}_{f}_{a}', 'datu', dict(kode=kode, fase=f), a, POSE) for f in range(JALAN + 1)]
        t += [(f'serang_datu_{kode}_{i}_{a}', 'datu', dict(kode=kode, serang=i / TEBAS), a, ADEGAN) for i in range(TEBAS)]
        t += [(f'rebah_datu_{kode}_{f}_{a}' if f < REBAH else f'jasad_datu_{kode}_{a}', 'datu', dict(kode=kode, rebah=(f + 1) / (REBAH + 1)), a, ADEGAN) for f in range(REBAH + 1)]
    return t

def _satu(t):
    nama, buat, argumen, hadap, u = t
    m = globals()[buat](**argumen)
    m.putar(hadap * math.pi / 4)
    gambar = render(m, **u)
    gambar.save(f'{buat_gambar.KELUAR}/{nama}.webp', quality=76, alpha_quality=80, method=6)
    return f"{nama} {u['ax'] * R} {u['ay'] * R} {gambar.width} {gambar.height}"

def main():
    minta = sys.argv[1:] or list(DATU)
    tugas = [t for k in DATU for t in daftar(k) if k in minta or t[0].startswith(tuple(minta))]
    with multiprocessing.Pool() as kolam:
        baris = kolam.map(_satu, tugas, chunksize=6)
    berkas = f'{buat_gambar.KELUAR}/jangkar.txt'
    baru = {b.split(' ')[0]: b for b in baris}
    lama = [b for b in open(berkas).read().split('\n') if b and b.split(' ')[0] not in baru]
    with open(berkas, 'w') as f: f.write('\n'.join(lama + list(baru.values())) + '\n')
    print(f'{len(baru)} gambar')

if __name__ == '__main__':
    main()
