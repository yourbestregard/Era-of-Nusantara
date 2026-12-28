#!/usr/bin/env python3
"""Hewan liar: rusa dan harimau, bangkai rusa, dan warga yang berburu dengan lembing.

Dari akar repositori: python3 tools/gambar_satwa.py [awal nama ...], sekitar setengah menit untuk semuanya
"""
import math, multiprocessing, os, random, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))

from buat_gambar import KELUAR, PAKAIAN, R, Model, kurva, render, tulis, warga, warnai

HITAM = (26, 20, 16)
LARI = 6        # bingkai satu lompatan lari
TERKAM = 8      # bingkai satu terkaman; 0 = cakarnya mengenai mangsa
LEMPAR = 8      # bingkai satu lemparan lembing; 0 = lembing dilepas

# ---------- rusa ----------
def rusa(jantan=True, jalan=None, lari=None, makan=None, rebah=False):
    """Rusa timor menghadap +x; yang jantan bertanduk. jalan/lari/makan = saat (0..1) dalam satu putaran gerak."""
    m = Model()
    bulu = (166, 112, 66) if jantan else (184, 132, 82)
    perut, kaki_, moncong = (226, 200, 160), warnai(bulu, 0.72), (92, 62, 44)
    a = (jalan or 0) * math.tau if lari is None else lari * math.tau
    # Lari berupa lompatan: badan terangkat saat keempat kaki terlipat.
    naik = 0.1 * max(0.0, math.sin(a)) if lari is not None else 0.008 * abs(math.sin(a)) if jalan is not None else 0
    jungkit = 0.055 * math.cos(a) if lari is not None else 0
    for x, y, fase in ((0.15, 0.055, 0), (0.15, -0.055, math.pi), (-0.17, 0.06, math.pi * 1.5), (-0.17, -0.06, math.pi * 0.5)):
        pangkal = np.array((x, y, 0.33 + naik + jungkit * (1 if x > 0 else -1)))
        if lari is not None:        # kaki depan dan belakang membuka lalu melipat berpasangan
            buka = math.cos(a + (0.25 if y > 0 else 0))
            maju = (0.15 if x > 0 else -0.15) * buka - (0.02 if x > 0 else -0.02)
            atas = 0.02 + 0.9 * naik
        else:
            maju = 0 if jalan is None else 0.07 * math.sin(a + fase)
            atas = 0 if jalan is None else 0.045 * max(0, math.cos(a + fase))
        kaki = np.array((x + maju, y, 0.02 + atas))
        lutut = (pangkal + kaki) / 2 + np.array((0.025 if x > 0 else -0.035, 0, 0.01))
        m.batang(pangkal, lutut, 0.034, bulu, 8); m.batang(lutut, kaki, 0.017, kaki_, 7)
        m.kerucut(kaki[0], y, kaki[2] - 0.02, 0.021, 0.017, 0.028, HITAM, 7)
    z = 0.4 + naik
    m.batang((-0.17, 0, z - jungkit), (0.16, 0, z + jungkit), 0.098, bulu, 12)
    m.bola(-0.17, 0, z + 0.004 - jungkit, 0.115, 0.1, 0.11, bulu, 12, 8); m.bola(0.15, 0, z + 0.004 + jungkit, 0.105, 0.094, 0.11, bulu, 12, 8)
    m.bola(0, 0, z - 0.036, 0.2, 0.082, 0.078, perut, 12, 7)
    if not jantan:                  # totol muda di punggung
        for i in range(12):
            s = 1 if i % 2 else -1
            m.bola(-0.2 + 0.034 * i, s * (0.066 + 0.02 * (i % 3 == 0)), z + 0.066 + jungkit * (-1 + i / 6), 0.012, 0.012, 0.012, perut, 6, 4)
    m.bola(-0.275, 0, z + 0.03 - jungkit, 0.036, 0.022, 0.05, warnai(bulu, 0.7), 8, 5); m.bola(-0.285, 0, z + 0.01 - jungkit, 0.026, 0.02, 0.038, (240, 232, 214), 8, 5)
    kunyah = 0 if makan is None else 0.012 * math.sin(makan * math.tau)
    k = np.array((0.39, 0.0, 0.1 + kunyah)) if makan is not None else np.array((0.33 if lari is None else 0.38, 0, 0.65 + naik * 0.7 + jungkit))
    bahu = np.array((0.19, 0, z + 0.05 + jungkit))
    m.batang(bahu, k + (-0.03, 0, 0), 0.055, bulu, 9); m.bola(*bahu, 0.07, 0.066, 0.075, bulu, 10, 6)
    turun = -0.055 if makan is None else -0.045
    m.bola(*k, 0.056, 0.046, 0.047, bulu, 10, 7); m.batang(k + (0.015, 0, -0.005), k + (0.105, 0, turun), 0.03, bulu, 8); m.bola(*(k + (0.112, 0, turun - 0.004)), 0.027, 0.025, 0.024, moncong, 8, 5)
    for s in (-1, 1):
        m.bola(*(k + (0.03, s * 0.04, 0.012)), 0.011, 0.009, 0.011, HITAM, 6, 4)
        m.bola(*(k + (-0.03, s * 0.07, 0.025)), 0.02, 0.042, 0.018, warnai(bulu, 0.85), 8, 5)
        if not jantan: continue
        tanduk = (206, 178, 136)
        t = [k + (-0.01, s * 0.028, 0.04), k + (-0.065, s * 0.085, 0.13), k + (-0.05, s * 0.135, 0.235), k + (0.005, s * 0.13, 0.31)]
        for i, r in enumerate((0.015, 0.012, 0.009)): m.batang(t[i], t[i + 1], r, tanduk, 6)
        m.batang(t[0] + (0, 0, 0.02), t[0] + (0.06, s * 0.025, 0.075), 0.009, tanduk, 5)      # cabang depan
        m.batang(t[2], t[2] + (-0.055, s * 0.012, 0.06), 0.008, tanduk, 5)                    # cabang belakang
    if rebah:                       # terbaring miring ke +y
        m.tri = [(np.stack([p[:, 0], 0.3 - p[:, 2] * 0.92, np.maximum(0.0, p[:, 1] + 0.1)], 1), w) for p, w in m.tri]
    return m

def bangkai(tahap):
    """Rusa buruan: utuh, atau tinggal kulit dan rusuknya sesudah sebagian besar dagingnya diangkut."""
    if tahap == 0: return rusa(rebah=True)
    m, acak = Model(), random.Random(5)
    kulit, tulang = (150, 98, 58), (232, 222, 200)
    m.bola(-0.02, 0.02, 0.01, 0.25, 0.13, 0.028, warnai(kulit, 0.85), 14, 6); m.bola(-0.16, 0.0, 0.03, 0.09, 0.09, 0.045, kulit, 10, 6)
    m.batang((-0.18, 0.0, 0.055), (0.2, 0.0, 0.05), 0.014, tulang, 6)
    for i in range(6):              # rusuk melengkung
        x = -0.08 + 0.045 * i
        t = [(x, 0.0, 0.055), (x + 0.012, 0.05, 0.105), (x + 0.016, 0.105, 0.075), (x + 0.012, 0.13, 0.03)]
        for p, q in zip(t, t[1:]): m.batang(p, q, 0.008, tulang, 5)
    m.bola(0.27, -0.03, 0.045, 0.055, 0.042, 0.042, kulit, 9, 6); m.batang((0.28, -0.03, 0.045), (0.36, -0.045, 0.03), 0.026, kulit, 7)
    for s, dy in ((1, 0.05), (-1, -0.09)):
        t = [np.array((0.25, -0.03 + s * 0.02, 0.08)), np.array((0.17, dy, 0.15)), np.array((0.1, dy + s * 0.05, 0.2))]
        m.batang(t[0], t[1], 0.012, (206, 178, 136), 6); m.batang(t[1], t[2], 0.009, (206, 178, 136), 5)
    for _ in range(3):
        x, y = acak.uniform(-0.2, 0.1), acak.uniform(0.12, 0.2); m.batang((x, y, 0.014), (x + 0.1, y + 0.03, 0.014), 0.01, tulang, 5)
    return m

# ---------- harimau ----------
# (saat, badan depan terangkat 0..1, cakar terjulur 0..1, mulut menganga 0..1)
GERAK_TERKAM = ((0, 0.25, 1.0, 1.0), (0.2, 0.05, 0.5, 0.5), (0.5, 0.0, 0.0, 0.2), (0.78, 0.9, 0.35, 0.8), (1, 0.25, 1.0, 1.0))

def harimau(jalan=None, lari=None, terkam=None, rebah=0.0):
    """Harimau menghadap +x. terkam = saat (0..1) dalam satu terkaman, rebah = 0..1 roboh ke samping."""
    m = Model()
    bulu, perut, loreng = (222, 134, 46), (244, 230, 204), (40, 26, 18)
    a = (jalan or 0) * math.tau if lari is None else lari * math.tau
    naik = 0.07 * max(0.0, math.sin(a)) if lari is not None else 0.008 * abs(math.sin(a)) if jalan is not None else 0
    jungkit = 0.05 * math.cos(a) if lari is not None else 0
    angkat, julur, nganga = kurva(GERAK_TERKAM, terkam) if terkam is not None else (0, 0, 0.5 if lari is not None else 0)
    def badan(x):                   # titik tengah punggung menurut x
        return 0.3 + naik + jungkit * x / 0.2
    for x, y, fase in ((0.2, 0.075, 0), (0.2, -0.075, math.pi), (-0.2, 0.08, math.pi * 1.5), (-0.2, -0.08, math.pi * 0.5)):
        pangkal = np.array((x, y, badan(x) - 0.03))
        if lari is not None:
            maju = (0.17 if x > 0 else -0.17) * math.cos(a + (0.3 if y > 0 else 0))
            atas = 0.03 + 0.8 * naik
        else:
            maju = 0 if jalan is None else 0.09 * math.sin(a + fase)
            atas = 0 if jalan is None else 0.04 * max(0, math.cos(a + fase))
        if x > 0 and terkam is not None: maju, atas = 0.17 * julur, 0.12 * julur + 0.05 * angkat
        kaki = np.array((x + maju, y, 0.03 + atas))
        lutut = (pangkal + kaki) / 2 + np.array((0.02 if x > 0 else -0.05, 0, 0.015))
        m.batang(pangkal, lutut, 0.052, bulu, 9); m.batang(lutut, kaki, 0.034, bulu, 8)
        m.bola(kaki[0] + 0.02, y, kaki[2] - 0.004, 0.05, 0.036, 0.028, perut, 9, 5)
        for f in (0.25, 0.75): m.batang(lutut + (kaki - lutut) * f, lutut + (kaki - lutut) * (f + 0.1), 0.0365, loreng, 8)
        if x > 0 and julur > 0.3:   # cakar
            for g in (-0.018, 0, 0.018): m.batang((kaki[0] + 0.055, y + g, kaki[2]), (kaki[0] + 0.088, y + g, kaki[2] - 0.016), 0.006, (250, 246, 232), 4)
    m.batang((-0.2, 0, badan(-0.2)), (0.2, 0, badan(0.2)), 0.106, bulu, 14)
    m.bola(-0.2, 0, badan(-0.2), 0.12, 0.108, 0.112, bulu, 12, 8); m.bola(0.2, 0, badan(0.2) + 0.006, 0.12, 0.112, 0.12, bulu, 12, 8)
    m.bola(0, 0, badan(0) - 0.045, 0.24, 0.085, 0.074, perut, 12, 7)
    # loreng melingkari punggung dan lambung
    for i in range(10):
        x = -0.27 + 0.057 * i
        for s in (-1, 1):
            r = 0.111 if abs(x) < 0.2 else 0.113
            sudut = [math.pi / 2 - s * u for u in (0.12 + 0.12 * (i % 2), 0.75, 1.3 + 0.2 * (i % 2))]
            t = [(x + 0.016 * j, r * math.cos(u), badan(x) + (0.004 if x > 0.12 else 0) + r * math.sin(u)) for j, u in enumerate(sudut)]
            for (p, q), tebal in zip(zip(t, t[1:]), (0.014, 0.009)): m.batang(p, q, tebal, loreng, 5)
    # kepala: menunduk saat mengintai, terjulur saat berlari dan menerkam
    k = np.array((0.38 + 0.03 * julur, 0, badan(0.2) + 0.055 + 0.02 * math.sin(a)))
    m.batang((0.22, 0, badan(0.2) + 0.03), k - (0.02, 0, 0), 0.086, bulu, 10)
    m.bola(*k, 0.09, 0.088, 0.084, bulu, 12, 8)
    for s in (-1, 1):
        m.bola(*(k + (0.005, s * 0.062, -0.026)), 0.052, 0.042, 0.048, perut, 9, 6)          # pipi
        m.bola(*(k + (0.088, s * 0.02, -0.022)), 0.036, 0.026, 0.024, perut, 8, 5)           # moncong
        m.bola(*(k + (0.072, s * 0.036, 0.024)), 0.013, 0.012, 0.012, (238, 206, 70), 6, 4); m.bola(*(k + (0.082, s * 0.037, 0.024)), 0.006, 0.006, 0.008, HITAM, 6, 4)
        m.bola(*(k + (-0.03, s * 0.062, 0.072)), 0.018, 0.026, 0.028, warnai(bulu, 0.8), 8, 5); m.bola(*(k + (-0.018, s * 0.062, 0.072)), 0.012, 0.016, 0.018, perut, 6, 4)
        for f in (0.0, 0.03): m.batang(k + (0.05 - f, s * 0.014, 0.068), k + (0.012 - f, s * (0.052 + f * 0.5), 0.072 - f * 0.3), 0.007, loreng, 4)
        m.batang(k + (0.0, s * 0.086, 0.0), k + (-0.02, s * 0.08, -0.05), 0.009, loreng, 4)
    m.bola(*(k + (0.12, 0, -0.008)), 0.014, 0.016, 0.011, (196, 96, 84), 7, 5)
    m.bola(*(k + (0.07, 0, -0.05 - 0.035 * nganga)), 0.046, 0.034, 0.018, perut, 8, 5)       # rahang bawah
    if nganga > 0.3:
        m.bola(*(k + (0.076, 0, -0.042 - 0.014 * nganga)), 0.04, 0.028, 0.02 * nganga, (150, 44, 40), 8, 5)
        for s in (-1, 1): m.batang(k + (0.112, s * 0.017, -0.034), k + (0.112, s * 0.016, -0.062), 0.006, (252, 248, 236), 4)
    # ekor panjang bergelang
    kibas = 0.07 * math.sin(a) if terkam is None else 0.09 * math.sin((terkam or 0) * math.tau)
    e = [np.array(p) for p in ((-0.3, 0, badan(-0.2) + 0.03), (-0.4, kibas * 0.4, badan(-0.2) - 0.02), (-0.49, kibas, badan(-0.2) + 0.0), (-0.55, kibas * 1.5, badan(-0.2) + 0.09))]
    for i, (p, q) in enumerate(zip(e, e[1:])):
        m.batang(p, q, 0.021 - 0.003 * i, bulu, 7); m.batang(p + (q - p) * 0.55, p + (q - p) * 0.75, 0.0235 - 0.003 * i, loreng, 7)
    m.bola(*e[-1], 0.018, 0.018, 0.022, loreng, 7, 5)
    if angkat:                      # bertumpu pada kaki belakang
        c, s = math.cos(0.55 * angkat), math.sin(0.55 * angkat)
        def tegak(p):
            x, z = p[:, 0] + 0.22, p[:, 2] - 0.04
            return np.stack([x * c - z * s * 0.85 - 0.22, p[:, 1], x * s + z * c + 0.04], 1)
        m.tri = [(tegak(p), w) if p[:, 0].max() > -0.1 or p[:, 2].min() > 0.24 else (p, w) for p, w in m.tri]
    if rebah:
        c, s = math.cos(rebah * 1.5), math.sin(rebah * 1.5)
        m.tri = [(np.stack([p[:, 0], (p[:, 1] - 0.08) * c + p[:, 2] * s - 0.14 * rebah, np.maximum(0.0, -(p[:, 1] - 0.08) * s + p[:, 2] * c)], 1), w) for p, w in m.tri]
    return m.skala(0.96, 0.96)

# ---------- pemburu ----------
# (saat, tangan kanan x, y, z, condong lembing). Saat 0 = lembing dilepas, lalu mengambil yang baru dari bahu dan membidik.
LONTAR = ((0, 0.19, -0.05, 0.36, 0.1), (0.18, 0.13, -0.08, 0.24, 0.1), (0.42, -0.02, -0.13, 0.3, 0.9), (0.62, -0.09, -0.12, 0.47, 0.25), (0.86, -0.12, -0.12, 0.47, 0.18), (1, 0.19, -0.05, 0.36, 0.1))

def pemburu(kerajaan, saat):
    """Warga melempar lembing ke rusa; dua lembing cadangan tersandang di punggungnya."""
    x, y, z, condong = kurva(LONTAR, saat)
    m = warga(0, kerajaan, letak=((x, y, z), (0.14 - 0.5 * max(0.0, x), 0.12, 0.33)))
    kayu, besi = (142, 98, 56), (214, 218, 226)
    def lembing(tengah, arah_, panjang=0.3):
        arah_ = np.array(arah_, float) / np.linalg.norm(arah_)
        t = np.array(tengah, float)
        m.batang(t - arah_ * panjang, t + arah_ * panjang, 0.009, kayu, 5); m.batang(t + arah_ * panjang, t + arah_ * (panjang + 0.07), 0.012, besi, 5)
    for dy in (-0.03, 0.02): lembing((-0.105, dy, 0.33), (-0.12, dy * 3, 1), 0.23)
    m.batang((0.07, 0.06, 0.25), (-0.09, -0.05, 0.35), 0.012, (110, 76, 46), 5)
    if 0.3 < saat < 1: lembing((x + 0.04, y, z + 0.015), (math.cos(condong), 0.12, math.sin(condong)))
    return m

# ---------- keluaran ----------
UKURAN = {
    'rusa': dict(lebar=110, tinggi=122, ax=55, ay=92, bayang=0.45, derau=4),
    'bangkai': dict(lebar=120, tinggi=80, ax=60, ay=46, derau=4),
    'harimau': dict(lebar=150, tinggi=120, ax=75, ay=80, bayang=0.6, derau=4),
    'pemburu': dict(lebar=100, tinggi=92, ax=48, ay=70, bayang=0.3, derau=0),
}

def daftar():
    """(nama, pembuat, argumen, arah, ukuran)."""
    t = [(f'bangkai_{i}_{a}', 'bangkai', dict(tahap=i), a * 2, 'bangkai') for i in range(2) for a in range(4)]
    for a in range(8):
        for i in range(2):
            t += [(f'rusa_{i}_{gerak}_{f}_{a}', 'rusa', {'jantan': i == 0, gerak: f / n}, a, 'rusa') for gerak, n in (('jalan', 8), ('lari', LARI), ('makan', 4)) for f in range(n)]
            t += [(f'rusa_{i}_diam_{a}', 'rusa', dict(jantan=i == 0), a, 'rusa')]
        t += [(f'harimau_{gerak}_{f}_{a}', 'harimau', {gerak: f / n}, a, 'harimau') for gerak, n in (('jalan', 8), ('lari', LARI), ('terkam', TERKAM)) for f in range(n)]
        t += [(f'harimau_diam_{a}', 'harimau', {}, a, 'harimau')]
        t += [(f'harimau_rebah_{f}_{a}', 'harimau', dict(rebah=(f + 1) / 4), a, 'harimau') for f in range(4)]
        for k in PAKAIAN: t += [(f'buru_{k}_{f}_{a}', 'pemburu', dict(kerajaan=k, saat=f / LEMPAR), a, 'pemburu') for f in range(LEMPAR)]
    return t

def _satu(t):
    nama, buat, argumen, arah, ukuran = t
    u = UKURAN[ukuran]
    m = globals()[buat](**argumen)
    m.putar(arah * math.pi / 4)
    gambar = render(m, **u)
    tulis(gambar, nama)
    return f"{nama} {u['ax'] * R} {u['ay'] * R} {gambar.width} {gambar.height}"

if __name__ == '__main__':
    saring = tuple(sys.argv[1:]) or ('',)
    with multiprocessing.Pool() as kolam:
        baru = kolam.map(_satu, [t for t in daftar() if t[0].startswith(saring)], chunksize=4)
    nama = {b.split()[0] for b in baru}
    lama = open(f'{KELUAR}/jangkar.txt').read().splitlines()
    open(f'{KELUAR}/jangkar.txt', 'w').write('\n'.join([b for b in lama if b.split()[0] not in nama] + baru) + '\n')
    print(f'{len(baru)} gambar')
