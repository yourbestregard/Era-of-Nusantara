#!/usr/bin/env python3
"""Telik sandi, dukun, tabib, dan anjing penjaga.

Satu gambar untuk semua kerajaan: kainnya merah Sriwijaya, lalu diganti game menjadi warna pemiliknya
(`RupaKerajaan.pewarnaMerah`). Dukunnya diilhami tongkat dan kalung taring para datu dan balian; susunannya
rekaan. Tabibnya memercikkan air dengan seikat daun, seperti orang menepung tawar. Telik sandi yang sedang menyamar tidak punya gambar sendiri: ia digambar sebagai prajurit lawannya.
Dari akar repositori: python3 tools/gambar_sandi.py [awal nama ...], sekitar setengah menit untuk semuanya
"""
import math, multiprocessing, os, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from buat_gambar import JALAN, KELUAR, R, REBAH, Model, kurva, render, warnai
from gambar_khas import EMAS, GADING, HITAM, PUTIH, ROTAN, WARNA, orang, tergeletak

KAIN = WARNA['sriwijaya']
MALAM = (52, 48, 60)
SIHIR = 8       # bingkai satu putaran merapal
RAWAT = 8       # bingkai satu putaran memercikkan air
GIGIT = 8       # bingkai satu gigitan; 0 = giginya mengenai lawan

def merunduk(m, condong):
    """Badan condong ke depan, kaki tetap di tempatnya."""
    m.tri = [(p + np.array([1, 0, 0]) * (p[:, 2:3] - 0.17).clip(0) * condong, w) for p, w in m.tri]
    return m

# ---------- telik sandi ----------
TELIK = dict(bawah='celana', atas='baju', kepala='ikat', senjata='kosong', gerak='pukul', logam=(120, 116, 128), gelap=True, kain=KAIN)

def telik(fase=0, rebah=0.0):
    """Berpakaian gelap, mukanya tertutup kain, berjalan mengendap sambil merapatkan selimutnya."""
    langkah = 2 * math.pi * (fase - 1) / JALAN if fase else 0
    z = 0.012 * abs(math.sin(langkah)) if fase else 0
    ayun = 0.07 * math.cos(langkah) if fase else 0
    m = orang(TELIK, fase, tangan=((0.11 - ayun * 0.6, -0.075, 0.27 + z), (0.105, 0.02, 0.3 + z)))
    kz = 0.395 + z
    # kain penutup muka: hanya matanya yang tampak
    m.kerucut(0.004, 0, kz - 0.062, 0.058, 0.07, 0.05, KAIN, 14); m.bola(0.03, 0, kz - 0.03, 0.044, 0.056, 0.032, KAIN, 12, 7)
    m.batang((-0.06, 0.02, kz - 0.02), (-0.12, 0.05, kz - 0.12), 0.016, KAIN)
    # selimut gelap dari bahu sampai lutut, tepinya sewarna kerajaannya
    k = 0.03 * math.sin(langkah) if fase else 0.01
    n = 9
    for i in range(n):
        a, b = (math.radians(75 + 210 * j / n) for j in (i, i + 1))
        titik = lambda s, r, t, geser=0.0: (r * math.cos(s) - geser, r * 1.06 * math.sin(s), t)
        m.segiempat(titik(a, 0.082, 0.345 + z), titik(b, 0.082, 0.345 + z), titik(b, 0.125, 0.22 + z, 0.012), titik(a, 0.125, 0.22 + z, 0.012), MALAM)
        w = warnai(MALAM, 0.82 if i % 2 else 1.0)
        m.segiempat(titik(a, 0.125, 0.22 + z, 0.012), titik(b, 0.125, 0.22 + z, 0.012), titik(b, 0.145, 0.095, 0.03 + k), titik(a, 0.145, 0.095, 0.03 + k), w)
        m.batang(titik(a, 0.145, 0.095, 0.03 + k), titik(b, 0.145, 0.095, 0.03 + k), 0.009, KAIN, 5)
    merunduk(m, 0.34)
    return tergeletak(m, rebah) if rebah else m

# ---------- dukun ----------
DUKUN = dict(bawah='kain', atas='jubah', kepala='polos', senjata='kosong', gerak='pukul', logam=EMAS, kain=KAIN, hias=('taring',), kulit=(168, 112, 76))
# Merapal: (saat, tongkat terangkat, tangan kiri terjulur, tangan kiri naik)
RAPAL = ((0, 1.0, 1.0, 0.0), (0.25, 0.86, 0.85, 1.0), (0.5, 1.0, 1.0, 0.2), (0.75, 0.86, 0.85, -0.8), (1, 1.0, 1.0, 0.0))

def tongkat(m, h, condong, naik):
    """Tongkat berukir sepanjang badan; di puncaknya tengkorak burung, bulu enggang, dan batu hijau."""
    d = np.array((math.sin(condong), 0, math.cos(condong)))
    h = np.array(h, float)
    bawah, atas = h - d * (h[2] / d[2] - 0.01 - naik), h + d * 0.33
    m.batang(bawah, atas, 0.015, (104, 68, 42), 7)
    for k in range(4): m.bola(*(h + d * (0.1 + 0.055 * k)), 0.022, 0.022, 0.019, (134, 90, 54) if k % 2 else (84, 54, 36), 7, 5)
    m.bola(*(atas + d * 0.02), 0.04, 0.036, 0.036, GADING, 10, 7); m.kerucut(atas[0] + 0.035, atas[1], atas[2] + 0.005, 0.02, 0.004, 0.02, (222, 176, 80), 6)
    for s in (-1, 1): m.bola(*(atas + d * 0.026 + (0.027, s * 0.02, 0)), 0.011, 0.011, 0.012, HITAM, 6, 4)
    m.bola(*(atas + d * 0.066), 0.02, 0.02, 0.024, (90, 226, 150), 8, 6)
    for k in range(-2, 3):      # bulu enggang
        p = atas + (-0.02, k * 0.012, 0.03); q = p + (-0.05, k * 0.05, 0.13 - abs(k) * 0.022)
        m.batang(p, p + (q - p) * 0.6, 0.012, PUTIH, 5); m.batang(p + (q - p) * 0.6, q, 0.013, HITAM if k % 2 == 0 else PUTIH, 5)
    for s in (-1, 1): m.batang(atas - d * 0.03, atas - d * 0.03 + (-0.02, s * 0.045, -0.1), 0.013, KAIN, 5)

def dukun(fase=0, sihir=None, rebah=0.0):
    """Orang tua berambut putih yang membungkuk pada tongkatnya; [sihir] = saat (0..1) dalam satu putaran merapal."""
    langkah = 2 * math.pi * (fase - 1) / JALAN if fase else 0
    z = 0.012 * abs(math.sin(langkah)) if fase else 0
    ayun = 0.05 * math.cos(langkah) if fase else 0
    if sihir is None: angkat, kanan, kiri = 0.0, (0.15 - ayun * 0.6, -0.12, 0.3 + z), (0.04 + ayun, 0.13, 0.2 + z)
    else:
        angkat, julur, ombak = kurva(RAPAL, sihir)
        kanan, kiri = (0.1, -0.15, 0.3 + 0.11 * angkat), (0.09 + 0.13 * julur, 0.09, 0.36 + 0.035 * ombak)
    m = orang(DUKUN, fase, tangan=(kanan, kiri))
    kz = 0.395 + z
    uban, putih = (206, 204, 206), (232, 230, 230)
    m.bola(-0.016, 0, kz + 0.022, 0.074, 0.076, 0.056, uban, 12, 8)
    goyang = 0.012 * math.sin(langkah)
    for k in range(9):          # rambut panjang di punggung dan janggut
        y = (k - 4) * 0.017
        m.batang((-0.048 + 0.0012 * (k - 4) ** 2, y, kz + 0.02), (-0.085 - goyang, y * 1.25, kz - 0.15 + 0.01 * (k % 3)), 0.016, uban if k % 2 else putih, 5)
    for k in range(5): m.batang((0.05, (k - 2) * 0.015, kz - 0.035), (0.082 + goyang, (k - 2) * 0.008, kz - 0.13 + 0.014 * abs(k - 2)), 0.014, putih, 5)
    m.kerucut(0, 0, kz + 0.018, 0.079, 0.077, 0.028, KAIN, 14); m.kerucut(0, 0, kz + 0.016, 0.081, 0.081, 0.008, EMAS, 14)
    for k in (-1, 0, 1): m.batang((0.05, k * 0.03, kz + 0.035), (0.055 - goyang, k * 0.06, kz + 0.15 - abs(k) * 0.02), 0.012, HITAM if k == 0 else PUTIH, 5)
    m.bola(0.08, 0, kz + 0.034, 0.012, 0.018, 0.016, (90, 226, 150), 7, 5)
    for k in range(-3, 4):      # untai manik besar di atas jubah
        m.bola(0.092 * math.cos(k * 0.3), 0.092 * math.sin(k * 0.3), 0.262 - 0.012 * (3 - abs(k)) + z, 0.014, 0.014, 0.014, (90, 200, 140) if k % 2 else EMAS, 6, 4)
    tongkat(m, kanan, 0.08 if sihir is None else 0.02, 0.16 * angkat)
    merunduk(m, 0.2 if sihir is None else 0.05)
    return tergeletak(m, rebah) if rebah else m

# ---------- tabib ----------
TABIB = dict(bawah='kain', atas='baju', kepala='ikat', senjata='kosong', gerak='pukul', logam=EMAS, kain=KAIN, baju=(238, 232, 214))
DAUN = ((78, 150, 62), (106, 176, 74), (58, 122, 58))
# Memercikkan: (saat, daun maju, daun terangkat, air di udara 0..1); daunnya dicelupkan ke bokor, diangkat, lalu dikibaskan
PERCIK = ((0, 0.0, 0.0, 0.0), (0.2, 0.0, -0.3, 0.0), (0.5, -0.1, 1.0, 0.0), (0.68, 1.0, 0.55, 0.3), (0.85, 0.8, 0.2, 1.0), (1, 0.0, 0.0, 1.0))

def seikat_daun(m, h, condong, panjang=0.13):
    """Daun obat yang digenggam di [h]; [condong] = miringnya ke depan."""
    h = np.array(h, float)
    d = np.array((math.sin(condong), 0, math.cos(condong)))
    m.batang(h - d * 0.03, h + d * 0.05, 0.012, (112, 92, 52), 5)
    for k in range(-2, 3):
        q = h + d * (panjang - abs(k) * 0.018) + (0, k * 0.036, 0)
        m.batang(h + d * 0.03, h + (q - h) * 0.7, 0.012, DAUN[2], 4); m.bola(*(h + (q - h) * 0.82), 0.022, 0.019, 0.032, DAUN[k % 2], 7, 5)

def tabib(fase=0, rawat=None, rebah=0.0):
    """Berbaju putih dengan selempang sewarna kerajaannya, menggendong bakul daun obat dan membawa bokor air;
    [rawat] = saat (0..1) dalam satu putaran memercikkan air."""
    langkah = 2 * math.pi * (fase - 1) / JALAN if fase else 0
    z = 0.012 * abs(math.sin(langkah)) if fase else 0
    ayun = 0.05 * math.cos(langkah) if fase else 0
    air = 0.0
    if rawat is None: kanan, kiri, condong = (0.09 - ayun * 0.8, -0.13, 0.25 + z), (0.13, 0.075, 0.27 + z), 0.35
    else:
        maju, naik, air = kurva(PERCIK, rawat)
        kanan, kiri, condong = (0.17 + 0.09 * maju, -0.05 - 0.02 * naik, 0.33 + 0.13 * naik), (0.17, 0.07, 0.27), 0.5 + 0.9 * maju - 0.5 * naik
    m = orang(TABIB, fase, tangan=(kanan, kiri))
    # selempang dan ikat pinggang lebar sewarna kerajaannya
    for x in (0.086, -0.086): m.batang((x, -0.066, 0.325 + z), (x * 0.95, 0.06, 0.23 + z), 0.026, KAIN, 6)
    m.kerucut(0, 0, 0.21 + z, 0.087, 0.084, 0.034, KAIN, 14)
    m.batang((0.06, 0.06, 0.215 + z), (0.085, 0.085, 0.12 + z), 0.018, KAIN, 5)
    # janggut tipis beruban
    kz = 0.395 + z
    for k in range(3): m.batang((0.054, (k - 1) * 0.014, kz - 0.04), (0.07, (k - 1) * 0.008, kz - 0.085), 0.011, (150, 146, 146), 5)
    # bakul rotan di punggung, penuh daun obat
    m.kerucut(-0.135, 0, 0.19 + z, 0.05, 0.075, 0.13, ROTAN, 12)
    for k in range(3): m.kerucut(-0.135, 0, 0.2 + k * 0.042 + z, 0.057 + k * 0.007, 0.059 + k * 0.007, 0.01, warnai(ROTAN, 0.7), 12)
    m.kerucut(-0.135, 0, 0.312 + z, 0.08, 0.08, 0.014, warnai(ROTAN, 1.15), 12)
    for k in range(9):
        a = k * 2.4; r = 0.02 + 0.045 * (k % 3) / 2
        m.bola(-0.135 + r * math.cos(a), r * math.sin(a), 0.345 + 0.016 * ((k * 2) % 3) + z, 0.032, 0.026, 0.03, DAUN[k % 3], 7, 5)
    for s in (-1, 1): m.batang((-0.1, s * 0.055, 0.31 + z), (0.03, s * 0.075, 0.338 + z), 0.01, warnai(ROTAN, 0.7), 5)
    # bokor kuningan berisi air di tangan kiri
    b = np.array(kiri) + (0.035, -0.012, 0.012)
    m.kerucut(*(b - (0, 0, 0.012)), 0.026, 0.056, 0.04, EMAS, 12); m.kerucut(*(b + (0, 0, 0.026)), 0.049, 0.049, 0.004, (150, 214, 236), 12)
    seikat_daun(m, kanan, condong)
    if 0 < air < 1:             # butir air berjatuhan di depannya
        for k in range(7):
            s = (k - 3) * 0.17
            jauh = 0.3 + 0.16 * air + 0.03 * (k % 3)
            m.bola(jauh * math.cos(s), jauh * math.sin(s) - 0.03, 0.42 - 0.26 * air ** 1.5 + 0.03 * (k % 2), 0.013, 0.013, 0.017, (176, 230, 246), 6, 4)
    if rawat is not None: merunduk(m, 0.12)
    return tergeletak(m, rebah) if rebah else m

# ---------- anjing penjaga ----------
# (saat, badan depan terangkat, kepala terjulur, mulut menganga)
TERKAM = ((0, 0.35, 1.0, 0.35), (0.18, 0.1, 0.7, 0.1), (0.45, 0.0, 0.0, 0.0), (0.72, 0.8, 0.35, 0.9), (0.9, 0.7, 0.9, 1.0), (1, 0.35, 1.0, 0.35))

def anjing(lari=None, gigit=None, duduk=False, rebah=0.0):
    """Anjing kampung cokelat jingga, bertelinga tegak, berekor melingkar, dan berkalung kain. Menghadap +x."""
    m = Model()
    bulu, perut, gelap = (196, 130, 72), (240, 222, 190), (96, 62, 42)
    a = (lari or 0) * math.tau
    naik = 0.06 * max(0.0, math.sin(a)) if lari is not None else 0
    jungkit = 0.045 * math.cos(a) if lari is not None else -0.075 if duduk else 0
    angkat, julur, nganga = kurva(TERKAM, gigit) if gigit is not None else (0, 0, 0.55 if lari is not None else 0)
    tengah = 0.235 + naik - (0.055 if duduk else 0)
    badan = lambda x: tengah + (jungkit if not duduk else 0.075) * x / 0.14
    for x, y, fase in ((0.13, 0.045, 0), (0.13, -0.045, 0.5), (-0.13, 0.05, 0), (-0.13, -0.05, 0.4)):
        pangkal = np.array((x, y, badan(x) - 0.02))
        if lari is not None:
            maju = (0.13 if x > 0 else -0.13) * math.cos(a + fase) - (0.015 if x > 0 else -0.015); atas = 0.8 * naik
        else: maju, atas = 0.0, 0.0
        if x > 0 and gigit is not None: maju, atas = 0.11 * julur, 0.1 * angkat
        if duduk and x < 0:
            kaki = np.array((x + 0.13, y * 1.7, 0.016)); lutut = np.array((x + 0.07, y * 1.8, 0.115)); m.bola(x + 0.03, y * 1.4, 0.09, 0.075, 0.04, 0.07, bulu, 9, 6)
        else:
            kaki = np.array((x + maju, y, 0.016 + atas)); lutut = (pangkal + kaki) / 2 + np.array((0.012 if x > 0 else -0.032, 0, 0.012))
        m.batang(pangkal, lutut, 0.031, bulu, 8); m.batang(lutut, kaki, 0.019, bulu, 7); m.bola(kaki[0] + 0.012, kaki[1], kaki[2], 0.028, 0.02, 0.016, perut, 7, 4)
    b, d = np.array((-0.13, 0, badan(-0.13))), np.array((0.13, 0, badan(0.13)))
    m.batang(b, d, 0.062, bulu, 12); m.bola(*b, 0.07, 0.064, 0.068, bulu, 10, 7); m.bola(*(d + (0.005, 0, 0.0)), 0.08, 0.07, 0.082, bulu, 11, 7)
    m.batang(b + (0.03, 0, 0.024), d + (-0.02, 0, 0.028), 0.05, gelap, 10); m.bola(0.0, 0, badan(0.0) - 0.028, 0.14, 0.05, 0.045, perut, 10, 6); m.bola(*(d + (0.045, 0, -0.022)), 0.045, 0.048, 0.056, perut, 9, 6)
    # leher berkalung kain sewarna kerajaannya, dengan simpul di dada
    k = d + np.array((0.115 + 0.045 * julur, 0, 0.12 - 0.05 * julur + (0.02 * math.sin(a) if lari is not None else 0) + (0.03 if duduk else 0)))
    leher = k - d; arah = leher / np.linalg.norm(leher)
    m.batang(d + (0, 0, 0.02), k - arah * 0.02, 0.05, bulu, 9)
    p = d + leher * 0.42 + (0, 0, 0.012)
    m.batang(p - arah * 0.024, p + arah * 0.024, 0.066, KAIN, 12); m.batang(p + arah * 0.022, p + arah * 0.03, 0.067, EMAS, 12)
    m.segitiga(p + (0.03, -0.045, -0.02), p + (0.03, 0.045, -0.02), p + (0.055, 0, -0.105), KAIN); m.bola(*(p + (0.062, 0, -0.03)), 0.014, 0.014, 0.014, EMAS, 7, 5)
    # kepala
    m.bola(*k, 0.06, 0.056, 0.054, bulu, 11, 8); m.batang(k + (0.02, 0, -0.012), k + (0.098, 0, -0.026), 0.029, bulu, 8); m.bola(*(k + (0.1, 0, -0.027)), 0.027, 0.025, 0.022, perut, 8, 5)
    m.bola(*(k + (0.122, 0, -0.016)), 0.012, 0.014, 0.011, HITAM, 7, 5)
    m.batang(k + (0.03, 0, -0.03 - 0.008 * nganga), k + (0.09, 0, -0.045 - 0.034 * nganga), 0.017, perut, 7)
    if nganga > 0.3: m.batang(k + (0.045, 0, -0.034 - 0.008 * nganga), k + (0.1, 0, -0.042 - 0.02 * nganga), 0.013, (206, 84, 84), 6)
    for s in (-1, 1):
        m.bola(*(k + (0.043, s * 0.029, 0.013)), 0.011, 0.01, 0.012, HITAM, 6, 4); m.bola(*(k + (0.05, s * 0.031, 0.017)), 0.004, 0.004, 0.004, PUTIH, 4, 3)
        dasar, puncak = k + (-0.012, s * 0.034, 0.038), k + (-0.03 - 0.02 * julur, s * 0.05, 0.112 - 0.014 * julur)
        for g, w in ((0.0, bulu), (0.006, gelap)):
            m.segitiga(dasar + (0.026 - g, -s * 0.014, g), dasar + (0.004, s * 0.024 - s * g, -0.008), puncak - (0, 0, g * 2), w); m.segitiga(dasar + (-0.026, 0, 0), dasar + (0.004, s * 0.024, -0.008), puncak, w)
        m.segitiga(dasar + (0.026, -s * 0.014, 0), dasar + (-0.026, 0, 0), puncak, gelap)
    # ekor melingkar ke atas punggung, lurus saat berlari
    kibas = 0.03 * math.sin(a * 2) if lari is not None else 0.0
    ekor = ((-0.055, 0.0, 0.02), (-0.125, kibas, 0.055), (-0.185, kibas * 1.6, 0.1), (-0.225, kibas * 2, 0.16)) if lari is not None else ((-0.055, 0, 0.03), (-0.095, 0.01, 0.1), (-0.07, 0.022, 0.165), (-0.012, 0.028, 0.165))
    e = [b + np.array(q) for q in ekor]
    for i, (q, r) in enumerate(zip(e, e[1:])): m.batang(q, r, 0.025 - 0.003 * i, bulu if i < 2 else perut, 7); m.bola(*r, 0.024 - 0.003 * i, 0.024 - 0.003 * i, 0.024 - 0.003 * i, bulu if i < 1 else perut, 7, 5)
    if angkat:                  # bertumpu pada kaki belakang
        c, s = math.cos(0.6 * angkat), math.sin(0.6 * angkat)
        tegak = lambda p: np.stack([(p[:, 0] + 0.13) * c - (p[:, 2] - 0.02) * s * 0.8 - 0.13, p[:, 1], (p[:, 0] + 0.13) * s + (p[:, 2] - 0.02) * c + 0.02], 1)
        m.tri = [(tegak(p), w) if p[:, 0].max() > -0.06 or p[:, 2].min() > 0.18 else (p, w) for p, w in m.tri]
    if rebah:
        c, s = math.cos(rebah * 1.5), math.sin(rebah * 1.5)
        m.tri = [(np.stack([p[:, 0], (p[:, 1] - 0.05) * c + p[:, 2] * s - 0.1 * rebah, np.maximum(0.0, -(p[:, 1] - 0.05) * s + p[:, 2] * c)], 1), w) for p, w in m.tri]
    return m.skala(0.82, 0.82)

# ---------- keluaran ----------
UKURAN = {
    'telik': dict(lebar=84, tinggi=80, ax=42, ay=66, bayang=0.28, derau=0),
    'dukun': dict(lebar=108, tinggi=112, ax=54, ay=86, bayang=0.3, derau=0),
    'tabib': dict(lebar=96, tinggi=84, ax=48, ay=66, bayang=0.3, derau=0),
    'anjing': dict(lebar=96, tinggi=78, ax=48, ay=54, bayang=0.32, derau=0),
    'roboh': dict(lebar=112, tinggi=96, ax=56, ay=70, bayang=0.28, derau=0),
}

def daftar():
    """(nama, pembuat, argumen, arah, ukuran)."""
    t = []
    for a in range(8):
        for f in range(JALAN + 1):
            t += [(f'telik_sandi_{f}_{a}', 'telik', dict(fase=f), a, 'telik'), (f'dukun_{f}_{a}', 'dukun', dict(fase=f), a, 'dukun'),
                  (f'tabib_{f}_{a}', 'tabib', dict(fase=f), a, 'tabib'),
                  (f'anjing_{f}_{a}', 'anjing', dict(lari=(f - 1) / JALAN) if f else {}, a, 'anjing')]
        t += [(f'serang_dukun_{f}_{a}', 'dukun', dict(sihir=f / SIHIR), a, 'dukun') for f in range(SIHIR)]
        t += [(f'serang_tabib_{f}_{a}', 'tabib', dict(rawat=f / RAWAT), a, 'tabib') for f in range(RAWAT)]
        t += [(f'serang_anjing_{f}_{a}', 'anjing', dict(gigit=f / GIGIT), a, 'anjing') for f in range(GIGIT)]
        t += [(f'anjing_duduk_{a}', 'anjing', dict(duduk=True), a, 'anjing')]
        for j, buat, u in (('telik_sandi', 'telik', 'roboh'), ('dukun', 'dukun', 'roboh'), ('tabib', 'tabib', 'roboh'), ('anjing', 'anjing', 'anjing')):
            t += [(f'rebah_{j}_{f}_{a}' if f < REBAH else f'jasad_{j}_{a}', buat, dict(rebah=(f + 1) / (REBAH + 1)), a, u) for f in range(REBAH + 1)]
    return t

def _satu(t):
    nama, buat, argumen, arah, ukuran = t
    u = UKURAN[ukuran]
    m = globals()[buat](**argumen)
    m.putar(arah * math.pi / 4)
    gambar = render(m, **u)
    gambar.save(f'{KELUAR}/{nama}.webp', quality=80, alpha_quality=80, method=6)
    return f"{nama} {u['ax'] * R} {u['ay'] * R} {gambar.width} {gambar.height}"

if __name__ == '__main__':
    saring = tuple(sys.argv[1:]) or ('',)
    with multiprocessing.Pool() as kolam:
        baru = kolam.map(_satu, [t for t in daftar() if t[0].startswith(saring)], chunksize=4)
    nama = {b.split()[0] for b in baru}
    lama = open(f'{KELUAR}/jangkar.txt').read().splitlines()
    open(f'{KELUAR}/jangkar.txt', 'w').write('\n'.join([b for b in lama if b.split()[0] not in nama] + baru) + '\n')
    print(f'{len(baru)} gambar')
