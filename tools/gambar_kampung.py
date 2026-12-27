#!/usr/bin/env python3
"""Kampung merdeka dan yang berdagang dengannya: balai, hasil bumi, panji, pedagang, kapal dagang, dan kapal saudagar asing.

Balainya beratap khas daerahnya dan hasil buminya berbeda di tiap kampung; rumahnya memakai gambar rumah
kerajaan terdekat. Pakaian pedagang dan layar kapalnya diwarnai game menurut kerajaannya.
Dari akar repositori: python3 tools/gambar_kampung.py [awal nama ...], sekitar setengah menit untuk semuanya
"""
import math, multiprocessing, os, random, sys
import numpy as np

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from PIL import Image

from buat_gambar import KELUAR, JALAN, PAKAIAN, R, UBIN_L, UBIN_T, Model, derau_halus, kerbau, papan, render, tempelkan, tulis, warga, warnai
from gambar_kapal import KAYU, LAYAR, MUDA, TALI, TUA, Lambung, alas, awak, kemudi, panji as panji_kapal, rumah_geladak, tanja, ukiran_haluan
from gambar_kapal import LOGAM as LOGAM_KAPAL
from gambar_kerajaan import EMAS, GELAP, IJUK, pasang_atap
from gambar_khas import WARNA
from gambar_kota import _guci, _karung, _keranjang, gaya, panji

BELACU = (226, 214, 184)        # kain polos kampung yang belum dirangkul siapa pun

# ---------- hasil bumi tiap kampung: (ragam, warna) ----------
# tampah = hasil yang dijemur, kayu = balok, bongkah = batu atau logam, karung = beras dan sejenisnya.
BARANG = {
    'haru': ('tampah', (214, 196, 150)), 'barus': ('tampah', (240, 240, 236)), 'tanahdatar': ('dulang', (250, 204, 60)),
    'muaratakus': ('bongkah', (186, 96, 64)), 'muarojambi': ('obat', (96, 140, 70)), 'bengkulu': ('karung', (222, 192, 110)),
    'pasemah': ('gajah', None), 'lampung': ('tampah', (222, 172, 84)), 'bangka': ('bongkah', (186, 194, 204)),
    'kedah': ('besi', None), 'tumasik': ('guci', (84, 130, 160)),
    'banten': ('tampah', (58, 48, 44)), 'cirebon': ('ikan', None), 'jepara': ('kapal', None), 'pacitan': ('bongkah', (132, 140, 128)),
    'madura': ('tampah', (246, 246, 246)), 'blambangan': ('karung', (232, 202, 116)),
    'sambas': ('dulang', (250, 204, 60)), 'mentaya': ('rotan', (206, 164, 92)), 'tewah': ('kayu', (96, 62, 44)),
    'berau': ('tampah', (238, 226, 204)), 'brunei': ('tampah', (236, 240, 240)), 'belitung': ('besi', None),
    'jembrana': ('kerbau', None), 'bayan': ('karung', (196, 120, 74)), 'seran': ('kayu', (172, 74, 48)),
    'dompu': ('guci', (206, 146, 56)), 'manggarai': ('rotan', (164, 96, 56)), 'ende': ('kelapa', (150, 104, 62)),
    'lamalera': ('kapal', None), 'kodi': ('kayu', (214, 178, 122)), 'amanuban': ('kayu', (220, 184, 126)),
    'lautem': ('tampah', (232, 196, 92)), 'toraja': ('kerbau', None), 'kaili': ('kelapa', (150, 104, 62)),
    'gorontalo': ('dulang', (250, 204, 60)), 'minahasa': ('karung', (240, 232, 206)), 'banggai': ('besi', None),
    'buton': ('kapal', None), 'tidore': ('tampah', (120, 62, 42)), 'tobelo': ('karung', (238, 214, 190)),
    'weda': ('tampah', (226, 180, 96)), 'bacan': ('tampah', (124, 64, 44)), 'buru': ('obat', (120, 156, 96)),
    'ambon': ('tampah', (120, 62, 42)), 'banda': ('tampah', (206, 108, 52)), 'dore': ('tampah', (236, 160, 52)),
    'asmat': ('ukiran', (126, 78, 50)), 'baliem': ('karung', (176, 84, 96)), 'sentani': ('bongkah', (96, 122, 116)),
    'marind': ('karung', (238, 214, 190)), 'aru': ('tampah', (232, 234, 244)),
}


# ---------- balai ----------
def balai_kampung(kode):
    """Balai musyawarah: panggung terbuka beratap khas daerah [kode], di halaman tanah padat."""
    m, g = Model(), gaya(kode)
    acak = random.Random(31)
    kayu = (134, 96, 60)
    for x in (-0.72, 0, 0.72):
        for y in (-0.5, 0.5):
            m.kerucut(x, y, 0, 0.09, 0.07, 0.07, (150, 144, 132), 8)
            m.batang((x, y, 0.05), (x, y, 0.84), 0.042, warnai(kayu, 0.85), 8)
    m.kotak(-0.86, -0.62, 0.2, 0.86, 0.62, 0.27, warnai(kayu, 1.1))
    papan(m, -0.86, -0.62, 0.86, 0.62, 0.2, 0.27, warnai(kayu, 1.1), acak)
    for s in (-1, 1):       # pagar rendah berukir; sisi depan terbuka di tangganya
        m.batang((-0.84, s * 0.6, 0.44), (0.84, s * 0.6, 0.44), 0.022, g['ukir'], 6)
        for k in range(9): m.batang((-0.8 + k * 0.2, s * 0.6, 0.27), (-0.8 + k * 0.2, s * 0.6, 0.44), 0.014, kayu, 5)
    m.batang((-0.84, -0.6, 0.44), (-0.84, 0.6, 0.44), 0.022, g['ukir'], 6)
    m.kotak(-0.5, -0.34, 0.27, 0.4, 0.34, 0.285, (196, 164, 104))       # tikar pandan
    m.kotak(-0.44, -0.28, 0.285, 0.34, 0.28, 0.29, (214, 186, 128))
    for i in range(2): m.kotak(0.86 + i * 0.11, -0.2, 0, 0.97 + i * 0.11, 0.2, 0.17 - i * 0.075, (150, 144, 132))
    jenis = {'kubah': 'piramida', 'rendah': 'limasan', 'menara': 'lancip', 'baileo': 'piramida', 'sasadu': 'piramida'}.get(g['atap'], g['atap'])
    atap = Model()
    pasang_atap(atap, jenis, 0.62, 0.5, 0.0, dict(g, lapis=0), acak, g['w'], 0.8)
    tempelkan(m, atap, 0, 0, 0.84, 1.36, 0.95 if jenis != 'lancip' else 0.62)
    # kentongan kayu tergantung di sudut depan
    m.batang((0.72, 0.5, 0.78), (0.9, 0.62, 0.78), 0.016, kayu, 5)
    m.batang((0.9, 0.62, 0.74), (0.9, 0.62, 0.44), 0.05, (112, 74, 46), 9)
    m.kotak(0.945, 0.605, 0.5, 0.955, 0.635, 0.68, (34, 24, 18))
    return m

def panji_merdeka():
    m = Model()
    m.kerucut(0, 0, 0, 0.08, 0.06, 0.07, (150, 144, 134), 8)
    panji(m, 0, 0, 1.03, BELACU, (150, 112, 66))
    return m


def halaman(ragam):
    """Tanah padat di antara balai, rumah, dan tumpukan hasil bumi. Letak bendanya sama dengan LetakKampung.TAPAK.
    Gambarnya separuh ketajaman yang lain: tanah polos, dan luasnya sembilan petak."""
    petak = 9.6
    lebar, tinggi = int(petak * UBIN_L), int(petak * UBIN_T)
    acak = np.random.default_rng(60 + ragam)
    py, px = np.mgrid[0:tinggi, 0:lebar].astype(np.float32)
    a, b = (px - lebar / 2) / (UBIN_L / 2), (py - tinggi / 2) / (UBIN_T / 2)
    x, y = (a + b) / 2, (b - a) / 2
    n = max(lebar, tinggi)
    def derau(sel):
        return derau_halus(acak, n, sel)[:tinggi, :lebar]
    jauh = np.full(x.shape, 9.0, np.float32)
    def ruas(x0, y0, x1, y1, r):
        """Jarak ke tepi jalur selebar 2r dari titik ke titik."""
        dx, dy = x1 - x0, y1 - y0
        t = np.clip(((x - x0) * dx + (y - y0) * dy) / max(dx * dx + dy * dy, 1e-6), 0, 1)
        np.minimum(jauh, np.hypot(x - x0 - t * dx, y - y0 - t * dy) - r, out=jauh)
    ruas(-0.4, 0, 1.2, 0, 1.75)
    ruas(0.2, -3.7, 1.8, -3.7, 0.95); ruas(-3.7, 3.2, -2.3, 3.2, 0.95); ruas(-3.7, -2.7, -2.3, -2.7, 0.95)
    ruas(2.8, 2.8, 3.0, 3.0, 0.95)
    for t in ((2.4, 2.4, 2.4, -2.6), (2.4, -2.6, 1.2, -3.4), (-2.2, -2.2, -1.2, -1.0), (-2.2, 2.7, -1.0, 1.2), (-1.6, 1.9, 2.6, 2.0)): ruas(*t, 0.58)
    kabur = derau(34) * 0.55 + derau(9) * 0.35
    alfa = np.clip((0.16 - jauh + kabur) / 0.42, 0, 1)
    terang = 0.98 + 0.2 * derau(48) + 0.14 * derau(6) + acak.normal(0, 0.025, x.shape)
    warna = np.array((168, 136, 92), np.float32)[None, None] * terang[..., None]
    bintik = acak.random(x.shape) > 0.996
    warna[bintik] *= 0.72
    gambar = np.dstack([np.clip(warna, 0, 255), alfa * 235]).astype(np.uint8)
    return Image.fromarray(gambar, 'RGBA')


# ---------- hasil bumi ----------
def _tampah(m, x, y, isi, acak, r=0.21, z=0.0):
    """Nyiru anyaman berisi hasil yang dijemur."""
    m.kerucut(x, y, z + 0.01, r * 0.9, r, 0.035, (178, 138, 78), 16)
    m.kerucut(x, y, z + 0.035, r * 0.86, r * 0.84, 0.012, warnai(isi, 0.86), 16)
    for i in range(60):
        a, d = i * 2.4, r * 0.78 * math.sqrt(i / 60)
        m.bola(x + d * math.cos(a), y + d * math.sin(a), z + 0.05, 0.02, 0.02, 0.014, warnai(isi, acak.uniform(0.8, 1.18)), 5, 4)

def barang_kampung(kode):
    """Tumpukan hasil bumi kampung [kode], selebar satu petak."""
    ragam, w = BARANG[kode]
    m, acak = Model(), random.Random(kode)
    if ragam == 'tampah':
        for x, y in ((-0.24, -0.2), (0.24, -0.22), (0.0, 0.2)): _tampah(m, x, y, w, acak)
        _keranjang(m, -0.36, 0.26, w, 0.14)
        _karung(m, 0.38, 0.2, w)
    elif ragam == 'dulang':     # dulang pendulang dan guci berisi emas urai
        _tampah(m, -0.2, -0.2, w, acak, 0.24); _tampah(m, 0.26, -0.1, (120, 110, 100), acak, 0.2)
        for x, y, b in ((-0.3, 0.26, 0.9), (0.02, 0.3, 1.1), (0.34, 0.28, 0.85)):
            _guci(m, x, y, (156, 92, 60), b); m.bola(x, y, 0.25 * b, 0.055 * b, 0.055 * b, 0.035, w, 8, 5)
    elif ragam == 'guci':
        for x, y, b in ((-0.3, -0.24, 1.2), (0.06, -0.28, 0.95), (0.34, -0.12, 1.1), (-0.22, 0.2, 1.0), (0.14, 0.18, 1.25)): _guci(m, x, y, warnai(w, acak.uniform(0.85, 1.15)), b)
    elif ragam == 'karung':
        for x, y in ((-0.28, -0.22), (0.02, -0.26), (0.3, -0.16), (-0.14, 0.06), (0.16, 0.08)): _karung(m, x, y, w)
        _keranjang(m, -0.3, 0.32, w, 0.15); _keranjang(m, 0.2, 0.36, w, 0.13)
    elif ragam == 'kelapa':
        for x, y, z in ((-0.26, -0.2, 0), (0.0, -0.24, 0), (0.26, -0.16, 0), (-0.14, 0.04, 0), (0.12, 0.05, 0), (-0.12, -0.12, 0.17), (0.12, -0.1, 0.17), (0.0, 0.0, 0.17), (0.0, -0.08, 0.32)):
            m.bola(x, y, z + 0.1, 0.12, 0.11, 0.1, warnai(w, acak.uniform(0.8, 1.2)), 10, 7)
        _keranjang(m, 0.32, 0.3, (240, 236, 224), 0.15); _karung(m, -0.32, 0.3, (240, 236, 224))
    elif ragam in ('kayu', 'rotan'):
        r = 0.075 if ragam == 'kayu' else 0.045
        lapis = ((5, 0), (4, 1), (3, 2)) if ragam == 'kayu' else ((8, 0), (7, 1), (6, 2), (5, 3))
        for n, t in lapis:
            for k in range(n):
                y, z = (k - (n - 1) / 2) * r * 2.05, r + t * r * 1.75
                d = acak.uniform(-0.04, 0.04)
                m.batang((-0.46 + d, y, z), (0.46 + d, y, z), r, warnai(w, acak.uniform(0.85, 1.15)), 9)
                m.kerucut(0.462 + d, y, z - 0.002, 0.001, 0.001, 0.002, w, 3)
                m.bola(0.46 + d, y, z, 0.012, r * 0.82, r * 0.82, warnai(w, 1.5), 8, 5)
        for x in (-0.3, 0.28): m.batang((x, -0.42, 0.02), (x, 0.42, 0.02), 0.03, TUA, 6)
        if ragam == 'rotan':
            for x in (-0.24, 0.24): m.batang((x, -0.2, 0.36), (x, 0.2, 0.36), 0.02, (120, 40, 34), 6)
    elif ragam == 'bongkah':
        for x, y, z, r in ((-0.24, -0.18, 0, 0.17), (0.06, -0.24, 0, 0.18), (0.3, -0.06, 0, 0.15), (-0.12, 0.12, 0, 0.17), (0.16, 0.14, 0, 0.16), (-0.02, -0.06, 0.17, 0.16), (0.12, 0.02, 0.17, 0.13)):
            c = warnai(w, acak.uniform(0.85, 1.15))
            m.kotak(x - r, y - r * 0.7, z, x + r, y + r * 0.7, z + 0.16, c)
            m.kotak(x - r * 0.92, y - r * 0.62, z + 0.16, x + r * 0.92, y + r * 0.62, z + 0.175, warnai(c, 1.2))
        m.batang((0.42, 0.3, 0.0), (0.3, 0.1, 0.42), 0.02, (126, 88, 50), 6)       # beliung bersandar
        m.batang((0.22, 0.14, 0.42), (0.38, 0.06, 0.4), 0.024, (150, 152, 160), 6)
    elif ragam == 'obat':       # rak jamu, guci, dan lumpang
        for x in (-0.38, 0.38):
            for y in (-0.36, -0.12): m.batang((x, y, 0), (x, y, 0.56), 0.02, KAYU, 6)
        for z in (0.2, 0.42):
            m.kotak(-0.4, -0.38, z, 0.4, -0.1, z + 0.025, MUDA)
            for k in range(5):
                x = -0.3 + k * 0.15
                if (k + (z > 0.3)) % 2: m.kerucut(x, -0.24, z + 0.025, 0.045, 0.05, 0.1, ((150, 86, 56), (90, 120, 110), (206, 176, 120))[k % 3], 9)
                else: m.bola(x, -0.24, z + 0.07, 0.06, 0.06, 0.05, warnai(w, acak.uniform(0.8, 1.2)), 8, 5)
        for k in range(6): m.batang((-0.34 + k * 0.135, -0.24, 0.56), (-0.34 + k * 0.135, -0.24, 0.45), 0.022, warnai(w, acak.uniform(0.7, 1.2)), 5)   # daun dijemur
        m.batang((-0.4, -0.24, 0.56), (0.4, -0.24, 0.56), 0.016, KAYU, 5)
        m.kerucut(-0.2, 0.2, 0, 0.1, 0.13, 0.16, (142, 142, 140), 12); m.kerucut(-0.2, 0.2, 0.15, 0.1, 0.1, 0.012, warnai(w, 0.8), 12)
        m.batang((-0.2, 0.2, 0.14), (-0.1, 0.26, 0.42), 0.026, (126, 88, 50), 7)
        _tampah(m, 0.22, 0.2, w, acak, 0.22)
    elif ragam == 'besi':       # tungku tanah liat, landasan, dan batang besi
        tanah = (170, 110, 74)
        m.kerucut(-0.18, -0.14, 0, 0.27, 0.17, 0.44, tanah, 14); m.kerucut(-0.18, -0.14, 0.44, 0.18, 0.15, 0.05, warnai(tanah, 0.7), 14)
        m.kerucut(-0.18, -0.14, 0.485, 0.12, 0.12, 0.01, (240, 120, 40), 12)
        m.kotak(0.03, -0.2, 0.02, 0.1, -0.06, 0.16, (250, 150, 50)); m.kotak(0.04, -0.24, 0.0, 0.12, -0.02, 0.03, warnai(tanah, 0.6))
        m.kerucut(0.3, 0.1, 0, 0.12, 0.11, 0.17, (112, 78, 50), 10)
        m.kotak(0.18, 0.02, 0.17, 0.44, 0.18, 0.25, (92, 96, 106)); m.batang((0.42, 0.1, 0.22), (0.52, 0.1, 0.23), 0.03, (92, 96, 106), 7)
        for t in range(3):
            for k in range(4 - t): m.batang((-0.34 + t * 0.05 + k * 0.1, 0.2, 0.035 + t * 0.06), (-0.34 + t * 0.05 + k * 0.1, 0.46, 0.035 + t * 0.06), 0.035, (134, 138, 150), 4)
    elif ragam == 'kapal':      # lambung perahu di atas galangan
        l = Lambung(1.25, 0.42, 0.26, 0.2, 0.2, 0.6)
        b = Model(); l.gambar(b, (176, 126, 76), 14, 4, 0.45)
        for u in (0.25, 0.4, 0.55, 0.7): b.batang(l.titik(u, -1, 0.9), l.titik(u, 1, 0.9), 0.022, TUA, 6)
        tempelkan(m, b, 0, 0, 0.12)
        for x in (-0.36, 0.0, 0.36):
            m.batang((x, -0.32, 0.05), (x, 0.32, 0.05), 0.045, TUA, 7)
            for s in (-1, 1): m.batang((x, s * 0.34, 0.0), (x, s * 0.17, 0.3), 0.02, KAYU, 5)
        for k in range(4): m.batang((-0.3 + k * 0.02, 0.4 + k * 0.05, 0.03), (0.4 + k * 0.02, 0.4 + k * 0.05, 0.03), 0.026, MUDA, 6)
    elif ragam == 'ikan':       # jemuran ikan dan tempayan terasi
        for y in (-0.36, 0.04):
            for x in (-0.4, 0.4): m.batang((x, y, 0), (x, y, 0.46), 0.02, KAYU, 6)
            m.batang((-0.44, y, 0.44), (0.44, y, 0.44), 0.014, KAYU, 5)
            for k in range(9): m.bola(-0.36 + k * 0.09, y, 0.36, 0.028, 0.016, 0.07, (198, 186, 160), 6, 5)
        for x, b in ((-0.28, 1.0), (0.04, 1.15), (0.34, 0.9)): _guci(m, x, 0.32, (128, 74, 58), b)
    elif ragam == 'ukiran':     # tiang leluhur berukir
        for x, y, t in ((-0.24, -0.12, 1.15), (0.06, 0.02, 1.4), (0.32, 0.14, 1.0)):
            m.batang((x, y, 0), (x, y, t), 0.055, w, 9)
            for k in range(int(t / 0.2)):
                z = 0.12 + k * 0.2
                m.bola(x + 0.05, y, z, 0.045, 0.07, 0.07, ((236, 228, 208), (176, 56, 40), warnai(w, 0.7))[k % 3], 8, 6)
                m.bola(x + 0.02, y, z + 0.1, 0.07, 0.03, 0.02, (236, 228, 208), 7, 4)
            m.kerucut(x, y, t, 0.06, 0.01, 0.14, (176, 56, 40), 7)
        for k in range(3): m.batang((-0.4, 0.3 + k * 0.08, 0.045), (0.3, 0.36 + k * 0.08, 0.045), 0.045, warnai(w, acak.uniform(0.85, 1.2)), 8)
    elif ragam == 'kerbau':
        k = kerbau(makan=0.2); k.putar(-0.5); tempelkan(m, k, 0.02, -0.06, 0, 1.0, 1.0)
        m.batang((-0.42, 0.3, 0), (-0.42, 0.3, 0.42), 0.028, KAYU, 6); m.batang((-0.42, 0.3, 0.34), (0.3, -0.3, 0.26), 0.007, TALI, 4)
        for i in range(26):
            a = i * 2.4; m.batang((0.34, 0.32, 0.0), (0.34 + 0.13 * math.cos(a), 0.32 + 0.13 * math.sin(a), 0.16 + 0.04 * (i % 3)), 0.012, (132, 156, 62), 4)
    elif ragam == 'gajah':      # rengga, kain pelana, dan pakan tebu di tempat pawang gajah
        for k in range(11):
            a = k * 0.57
            m.batang((-0.3 + 0.03 * k, -0.34, 0.03 + 0.045 * (k % 3)), (-0.2 + 0.03 * k, 0.26, 0.03 + 0.045 * (k % 3)), 0.026, (150, 172, 84) if k % 2 else (176, 150, 92), 6)
        for x in (0.2, 0.42):
            for y in (-0.3, 0.1): m.batang((x, y, 0), (x, y, 0.42), 0.02, KAYU, 6)
        m.kotak(0.16, -0.34, 0.24, 0.46, 0.14, 0.28, (150, 98, 54))
        for y in (-0.33, 0.13): m.batang((0.16, y, 0.4), (0.46, y, 0.4), 0.016, EMAS, 5)
        m.segiempat((0.462, -0.3, 0.28), (0.462, 0.1, 0.28), (0.47, 0.1, 0.06), (0.47, -0.3, 0.06), (172, 56, 46))
        for k in range(5): m.batang((0.47, -0.28 + k * 0.09, 0.06), (0.47, -0.28 + k * 0.09, 0.0), 0.012, EMAS, 4)
        m.kerucut(0.1, 0.4, 0, 0.17, 0.19, 0.13, (132, 92, 52), 12); m.kerucut(0.1, 0.4, 0.11, 0.165, 0.165, 0.012, (120, 170, 190), 12)
    return m


# ---------- pedagang ----------
def pedagang(kerajaan, fase=0, isi=False):
    """Pedagang bercaping dengan pikulan dua bakul; isi = membawa pulang barang dagangan."""
    m = warga(fase, kerajaan, pikul=True)
    kain = PAKAIAN[kerajaan][0]
    langkah = 2 * math.pi * (fase - 1) / JALAN
    naik = 0 if fase == 0 else 0.012 * abs(math.sin(langkah))
    ayun = 0 if fase == 0 else 0.02 * math.sin(2 * langkah)
    # rompi dan ikat pinggang berwarna kerajaan, supaya jelas milik siapa
    m.kerucut(0, 0, 0.232 + naik, 0.08, 0.094, 0.1, kain, 12)
    m.kerucut(0, 0, 0.222 + naik, 0.087, 0.086, 0.022, EMAS if kerajaan == 'sriwijaya' else (214, 214, 224), 12)
    m.kerucut(0, 0, 0.458 + naik, 0.07, 0.068, 0.016, kain, 12)
    m.kerucut(0, 0, 0.468 + naik, 0.13, 0.01, 0.078, (214, 180, 108), 14)
    # bambu pikulan melengkung karena bebannya
    y, z = -0.09, 0.372 + naik
    lengkung = [(x, z + 0.012 - 0.32 * x * x * (1.25 if isi else 0.7)) for x in (-0.36, -0.24, -0.12, 0, 0.12, 0.24, 0.36)]
    for (a, za), (b, zb) in zip(lengkung, lengkung[1:]): m.batang((a, y, za), (b, y, zb), 0.014, (196, 164, 92), 6)
    for s in (-1, 1):
        x, atas = s * 0.35, lengkung[0][1]
        bx, bz = x + ayun, 0.07 + naik
        for k in range(4):
            a = k * math.pi / 2 + 0.6
            m.batang((x, y, atas), (bx + 0.085 * math.cos(a), y + 0.085 * math.sin(a), bz + 0.1), 0.005, TALI, 3)
        m.kerucut(bx, y, bz, 0.07, 0.095, 0.1, (172, 132, 76), 10); m.kerucut(bx, y, bz + 0.092, 0.1, 0.1, 0.018, (126, 92, 48), 10)
        if isi:
            for k, w in enumerate(((236, 188, 70), (196, 74, 50), (240, 232, 214), (120, 70, 46), (84, 130, 160))):
                a = k * 1.26 + s
                m.bola(bx + 0.045 * math.cos(a), y + 0.045 * math.sin(a), bz + 0.13 + 0.015 * (k % 2), 0.042, 0.042, 0.04, w, 7, 5)
        else: m.kerucut(bx, y, bz + 0.095, 0.082, 0.082, 0.004, (92, 66, 36), 10)
    return m


# ---------- kapal dagang ----------
def kapal_dagang(kerajaan, layar=True):
    """Perahu dagang bertiang satu: beratap kajang di tengah, haluannya penuh guci dan karung."""
    m = Model()
    kain = PAKAIAN[kerajaan][0]
    melayu, logam = kerajaan == 'melayu', LOGAM_KAPAL[kerajaan]
    l = Lambung(2.05, 0.74, 0.32, 0.2, 0.24, 0.54)
    l.gambar(m, (170, 122, 74), 18, 5, 0.7)
    for s in (-1, 1):
        for i in range(2, 16):
            d = np.array((0, s * 0.006, 0))
            m.segiempat(l.titik(i / 18, s, 0.82) + d, l.titik((i + 1) / 18, s, 0.82) + d, l.titik((i + 1) / 18, s, 0.95) + d, l.titik(i / 18, s, 0.95) + d, kain)
    ukiran_haluan(m, l, logam, kain, melayu)
    kemudi(m, l)
    # kajang: atap melengkung dari daun nipah
    z = l.z(-0.35)
    n = 9
    for i in range(6):
        a, b = -0.74 + i * 0.13, -0.74 + (i + 1) * 0.13
        for k in range(n):
            p, q = math.pi * k / n, math.pi * (k + 1) / n
            w = warnai((176, 142, 84), 0.94 + 0.09 * ((i + k) % 2))
            m.segiempat((a, 0.27 * math.cos(p), z + 0.08 + 0.27 * math.sin(p)), (b, 0.27 * math.cos(p), z + 0.08 + 0.27 * math.sin(p)),
                        (b, 0.27 * math.cos(q), z + 0.08 + 0.27 * math.sin(q)), (a, 0.27 * math.cos(q), z + 0.08 + 0.27 * math.sin(q)), w)
    for x in (-0.74, 0.04):
        for k in range(n):
            p, q = math.pi * k / n, math.pi * (k + 1) / n
            m.batang((x, 0.27 * math.cos(p), z + 0.08 + 0.27 * math.sin(p)), (x, 0.27 * math.cos(q), z + 0.08 + 0.27 * math.sin(q)), 0.02, TUA, 5)
    tanja(m, 0.24, l.z(0.24), 1.6, 1.3, 0.9, kain, layar, tiang=0.028)
    for x, y, jenis, w in ((0.46, 0.17, 'guci', (84, 130, 160)), (0.44, -0.16, 'guci', (156, 92, 60)), (0.62, 0.02, 'karung', (232, 202, 116)),
                           (0.6, 0.2, 'karung', (120, 62, 42)), (0.62, -0.18, 'karung', (206, 108, 52)), (0.76, 0.08, 'guci', (206, 176, 120)), (0.76, -0.08, 'guci', (128, 74, 58))):
        b = Model(); _guci(b, 0, 0, w, 0.8) if jenis == 'guci' else _karung(b, 0, 0, w)
        tempelkan(m, b, x, y, l.z(x) + 0.005, 0.72, 0.8)
    awak(m, -0.88, 0.02, l.z(-0.88) + 0.02, kerajaan)
    awak(m, 0.12, -0.2, l.z(0.12), kerajaan, 0.6)
    panji_kapal(m, -0.98, 0, l.tepi(0.03), 0.5, kain, logam, 0.9)
    return m, l


# ---------- kapal saudagar asing yang melintasi selat ----------
def _penumpang(m, x, y, z, baju, tutup, serban=False, hadap=0.0):
    """Saudagar berjubah: bertudung kerucut (Cina) atau berserban (Arab dan Gujarat)."""
    b = Model()
    b.kerucut(0, 0, 0, 0.1, 0.055, 0.24, baju, 10); b.kerucut(0, 0, 0.13, 0.082, 0.08, 0.022, warnai(baju, 0.6), 10)
    for s in (-1, 1): b.batang((0, s * 0.06, 0.22), (0.07, s * 0.05, 0.13), 0.022, baju, 6)
    b.bola(0, 0, 0.29, 0.045, 0.045, 0.052, (206, 156, 116), 9, 7)
    if serban: b.bola(0, 0, 0.33, 0.06, 0.06, 0.035, tutup, 9, 6)
    else: b.kerucut(0, 0, 0.32, 0.095, 0.01, 0.06, tutup, 12)
    b.putar(hadap)
    tempelkan(m, b, x, y, z, 1.0, 1.0)

def _bilah_layar(m, x, kaki, tinggi, lebar, t, warna, serong=0.62):
    """Layar jung Cina: tikar berbilah bambu mendatar, tepi luarnya melengkung seperti kipas."""
    m.batang((x, 0, kaki), (x, 0, tinggi), 0.032, TUA, 8)
    m.kerucut(x, 0, tinggi, 0.034, 0.01, 0.05, EMAS, 8)
    c, s = math.cos(serong), math.sin(serong)
    n = 7
    def di(u, v):
        jauh = (u - 0.22) * lebar * (0.82 + 0.3 * math.sin(math.pi * (0.2 + 0.72 * v)))
        isi = 0.09 * math.sin(math.pi * u)
        return np.array((x + 0.03 + isi * c - jauh * s, jauh * c - isi * s * 0.4, tinggi * 0.95 - t + t * v + 0.16 * (u - 0.22) * lebar * (v - 0.2)))
    for j in range(n):
        for i in range(6):
            m.segiempat(di(i / 6, j / n), di((i + 1) / 6, j / n), di((i + 1) / 6, (j + 1) / n), di(i / 6, (j + 1) / n), warnai(warna, (1.0 if j % 2 else 1.12) - 0.03 * (i % 2)))
    for j in range(n + 1):
        for i in range(6): m.batang(di(i / 6, j / n), di((i + 1) / 6, j / n), 0.014, (96, 62, 38), 5)
        if j: m.batang(di(1, j / n), (x - lebar * 0.72, 0, kaki + 0.2), 0.004, TALI, 3)

def jung_cina():
    """Jung dari negeri Cina: haluan dan buritan persegi yang menjulang, tiga layar tikar berbilah."""
    m = Model()
    badan, merah = (118, 66, 44), (176, 48, 40)
    l = Lambung(2.75, 0.94, 0.4, 0.34, 0.5, 0.36)
    l.gambar(m, badan, 20, 6, 0.74)
    for s in (-1, 1):
        for i in range(1, 19):
            d = np.array((0, s * 0.006, 0))
            m.segiempat(l.titik(i / 20, s, 0.8) + d, l.titik((i + 1) / 20, s, 0.8) + d, l.titik((i + 1) / 20, s, 0.95) + d, l.titik(i / 20, s, 0.95) + d, merah if i % 3 else (232, 224, 206))
        e = l.titik(0.93, s, 0.6)
        m.bola(*e, 0.06, 0.022, 0.06, (242, 240, 232), 10, 7); m.bola(e[0] + 0.01, e[1] + s * 0.016, e[2], 0.03, 0.014, 0.03, (24, 20, 20), 8, 6)
    # papan persegi di haluan dan buritan, ciri lambung jung
    h, b = l.titik(1, 0, 1), l.titik(0, 0, 1)
    for p, arah, tinggi, separuh in ((h, 1, 0.26, 0.2), (b, -1, 0.42, 0.26)):
        m.segiempat(p + (0.02 * arah - 0.05 * arah, -separuh, -tinggi), p + (0.02 * arah - 0.05 * arah, separuh, -tinggi), p + (0.07 * arah, separuh, 0.06), p + (0.07 * arah, -separuh, 0.06), merah if arah < 0 else warnai(badan, 1.2))
        for s in (-1, 1): m.segiempat(p + (-0.34 * arah, s * separuh * 1.35, -0.12), p + (0.02 * arah, s * separuh, -tinggi * 0.8), p + (0.07 * arah, s * separuh, 0.06), p + (-0.34 * arah, s * separuh * 1.35, 0.02), warnai(badan, 1.05))
        m.batang(p + (0.07 * arah, -separuh, 0.06), p + (0.07 * arah, separuh, 0.06), 0.022, EMAS, 6)
    m.bola(b[0] - 0.05, 0, b[2] - 0.14, 0.03, 0.1, 0.1, EMAS, 10, 8)
    m.segiempat((b[0] + 0.02, 0.012, 0.5), (b[0] - 0.2, 0.012, 0.44), (b[0] - 0.16, 0.012, -0.02), (b[0] + 0.06, 0.012, -0.02), KAYU)
    rumah_geladak(m, -1.12, -0.5, 0.29, l.z(-0.8), 0.24, (166, 60, 46), (70, 92, 84), True, EMAS)
    _bilah_layar(m, 0.86, l.z(0.86), 1.42, 0.82, 0.78, (184, 104, 60))
    _bilah_layar(m, 0.14, l.z(0.14), 2.02, 1.3, 1.22, (176, 92, 52))
    _bilah_layar(m, -0.86, l.z(-0.86) + 0.3, 1.62, 0.72, 0.7, (184, 104, 60))
    for x, y, jenis, w in ((0.46, 0.2, 'guci', (84, 130, 170)), (0.5, -0.2, 'guci', (214, 226, 228)), (0.36, -0.02, 'guci', (84, 130, 170)), (-0.2, 0.24, 'karung', (206, 172, 112)), (-0.22, -0.24, 'guci', (96, 140, 110))):
        g = Model(); _guci(g, 0, 0, w, 0.8) if jenis == 'guci' else _karung(g, 0, 0, w)
        tempelkan(m, g, x, y, l.z(x) + 0.005, 0.8, 0.85)
    _penumpang(m, 0.62, 0.02, l.z(0.62), (58, 92, 140), (214, 180, 108), hadap=0.4); _penumpang(m, -1.24, 0, l.z(-1.2) + 0.04, (150, 44, 44), (40, 34, 34))
    panji_kapal(m, -1.3, 0.12, l.tepi(0.02), 0.6, merah, EMAS, 1.0)
    return m, l

def dhow():
    """Dhow dari Teluk Persia dan Gujarat: haluan panjang meruncing, buritan tinggi, dua layar segitiga putih."""
    m = Model()
    l = Lambung(2.65, 0.78, 0.34, 0.34, 0.5, 0.56)
    l.gambar(m, (128, 84, 52), 20, 6, 0.72)
    for s in (-1, 1):
        for i in range(1, 19):
            d = np.array((0, s * 0.006, 0))
            m.segiempat(l.titik(i / 20, s, 0.82) + d, l.titik((i + 1) / 20, s, 0.82) + d, l.titik((i + 1) / 20, s, 0.95) + d, l.titik(i / 20, s, 0.95) + d, (44, 118, 112) if i % 2 else (232, 220, 188))
    h, b = l.titik(1, 0, 1), l.titik(0, 0, 1)
    m.batang(h + (-0.06, 0, -0.04), h + (0.3, 0, 0.16), 0.036, TUA, 7); m.bola(h[0] + 0.32, 0, h[2] + 0.18, 0.04, 0.03, 0.04, EMAS, 8, 6)
    m.segiempat(b + (0.04, -0.22, -0.36), b + (0.04, 0.22, -0.36), b + (-0.07, 0.27, 0.08), b + (-0.07, -0.27, 0.08), (44, 118, 112))
    for y in (-0.13, 0.0, 0.13):
        m.bola(b[0] - 0.035, y, b[2] - 0.08, 0.025, 0.04, 0.055, EMAS, 8, 6); m.bola(b[0] - 0.05, y, b[2] - 0.08, 0.02, 0.026, 0.04, (40, 30, 26), 8, 6)
    m.segiempat((b[0] + 0.02, 0.012, 0.44), (b[0] - 0.16, 0.012, 0.4), (b[0] - 0.1, 0.012, -0.02), (b[0] + 0.1, 0.012, -0.02), KAYU)
    # geladak buritan berpagar
    z = l.z(-0.95) + 0.12
    m.kotak(-1.26, -0.28, z, -0.66, 0.28, z + 0.03, MUDA)
    for s in (-1, 1):
        m.batang((-1.26, s * 0.28, z + 0.14), (-0.66, s * 0.28, z + 0.14), 0.014, TUA, 5)
        for x in (-1.24, -1.04, -0.84, -0.66): m.batang((x, s * 0.28, z), (x, s * 0.28, z + 0.14), 0.012, TUA, 5)
    def layar(x, kaki, tinggi, besar):
        """Layar segitiga pada satu andang-andang panjang yang miring."""
        m.batang((x, 0, kaki), (x + 0.05, 0, tinggi), 0.032, TUA, 8)
        a, u = np.array((x + 0.62 * besar, -0.16 * besar, kaki + 0.24)), np.array((x - 0.5 * besar, 0.2 * besar, tinggi + 0.34 * besar))
        ujung = np.array((x - 0.66 * besar, 0.46 * besar, kaki + 0.3))
        m.batang(a + (a - u) * 0.05, u + (u - a) * 0.05, 0.026, MUDA, 7)
        n = 10
        def di(s, t):       # s sepanjang andang-andang, t menuju sudut bawah belakang
            p = a + (u - a) * s; q = a + (ujung - a) * s
            return p + (q - p) * t + np.array((0.05, 0.14, 0)) * besar * math.sin(math.pi * t) * math.sin(math.pi * min(1, s * 0.9))
        for i in range(n):
            for j in range(6):
                m.segiempat(di(i / n, j / 6), di((i + 1) / n, j / 6), di((i + 1) / n, (j + 1) / 6), di(i / n, (j + 1) / 6), warnai((240, 232, 212), 0.95 + 0.09 * (i % 2)))
        m.batang(ujung, (x - 0.7 * besar, 0.05, kaki + 0.12), 0.005, TALI, 3)
    layar(0.34, l.z(0.34), 1.5, 1.35); layar(-0.6, z, 1.36, 0.86)
    for x, y, jenis, w in ((0.04, 0.2, 'karung', (232, 202, 146)), (0.0, -0.18, 'karung', (170, 110, 66)), (0.6, 0.12, 'guci', (150, 96, 62)), (0.62, -0.12, 'karung', (206, 176, 120)), (-0.24, 0.02, 'guci', (60, 130, 126))):
        g = Model(); _guci(g, 0, 0, w, 0.8) if jenis == 'guci' else _karung(g, 0, 0, w)
        tempelkan(m, g, x, y, l.z(x) + 0.005, 0.8, 0.85)
    _penumpang(m, 0.18, 0.04, l.z(0.18), (226, 220, 204), (240, 238, 230), True, 0.5); _penumpang(m, -1.02, 0, z + 0.03, (150, 60, 50), (236, 226, 196), True)
    panji_kapal(m, -1.2, 0.16, z + 0.03, 0.58, (44, 118, 112), EMAS, 1.0)
    return m, l


# ---------- keluaran ----------
UKURAN = {
    'balai': dict(lebar=290, tinggi=250, ax=130, ay=176, bayang=1.8),
    'panji': dict(lebar=80, tinggi=128, ax=34, ay=108, bayang=0.2, derau=5),
    'barang': dict(lebar=144, tinggi=168, ax=72, ay=122, bayang=0.8, derau=5),
    'pedagang': dict(lebar=88, tinggi=80, ax=44, ay=60, bayang=0.3, derau=0),
    'kapal': dict(lebar=250, tinggi=256, ax=125, ay=180, derau=0),
    'asing': dict(lebar=310, tinggi=290, ax=155, ay=200, derau=0),
}

def daftar():
    """(nama, pembuat, argumen, arah, ukuran)."""
    t = [(f'balai_kampung_{k}', 'balai_kampung', (k,), 0, 'balai') for k in WARNA]
    t += [('panji_merdeka', 'panji_merdeka', (), 0, 'panji')]
    t += [(f'barang_{k}', 'barang_kampung', (k,), 0, 'barang') for k in BARANG]
    for k in PAKAIAN:
        for a in range(8):
            for i, isi in enumerate(('pedagang', 'pedagang_penuh')):
                t += [(f'{isi}_{k}_{f}_{a}', 'pedagang', (k, f, i > 0), a, 'pedagang') for f in range(JALAN + 1)]
            t += [(f'kapal_dagang_{k}_{f}_{a}', 'kapal_dagang', (k, f), a, 'kapal') for f in range(2)]
    for a in range(8): t += [(f'saudagar_{i}_{a}', buat, (), a, 'asing') for i, buat in enumerate(('jung_cina', 'dhow'))]
    return t

def _satu(t):
    nama, buat, argumen, arah, ukuran = t
    u = UKURAN[ukuran]
    m = globals()[buat](*argumen)
    lambung = None
    if ukuran in ('kapal', 'asing'): m, lambung = m
    m.putar(arah * math.pi / 4)
    gambar = render(m, **u)
    if lambung:
        dasar = alas(u['lebar'], u['tinggi'], u['ax'], u['ay'], lambung.garis_air, arah * math.pi / 4)
        dasar.alpha_composite(gambar)
        gambar = dasar
    tulis(gambar, nama)
    return f"{nama} {u['ax'] * R} {u['ay'] * R} {gambar.width} {gambar.height}"

if __name__ == '__main__':
    saring = tuple(sys.argv[1:]) or ('',)
    with multiprocessing.Pool() as kolam:
        baru = kolam.map(_satu, [t for t in daftar() if t[0].startswith(saring)], chunksize=2)
    for i in range(3):
        if not f'halaman_kampung_{i}'.startswith(saring): continue
        g = halaman(i)
        g.save(f'{KELUAR}/halaman_kampung_{i}.webp', quality=78, alpha_quality=70, method=6)
        baru.append(f'halaman_kampung_{i} {g.width * R // 2} {g.height * R // 2} {g.width * R} {g.height * R}')
    nama = {b.split()[0] for b in baru}
    lama = open(f'{KELUAR}/jangkar.txt').read().splitlines()
    open(f'{KELUAR}/jangkar.txt', 'w').write('\n'.join([b for b in lama if b.split()[0] not in nama] + baru) + '\n')
    print(f'{len(baru)} gambar')
