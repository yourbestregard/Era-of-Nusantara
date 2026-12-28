#!/usr/bin/env python3
"""Tuah candi: lambang tuah tiap kerajaan, serta kawanan gajah dan kuda liar.

Lambangnya medali berbingkai emas di atas warna kerajaannya; isinya diilhami nama tuahnya (lihat
RANCANGAN.md, tahap 26). Pengaruhnya di medan digambar game sendiri di LukisTuah.kt.
Dari akar repositori: python3 tools/gambar_tuah.py [awal nama ...], sekitar setengah menit untuk semuanya
"""
import math, multiprocessing, os, sys
from PIL import Image, ImageChops, ImageDraw, ImageFilter

sys.path.insert(0, os.path.dirname(os.path.abspath(__file__)))
from buat_gambar import JALAN, KELUAR, R, gajah, render, warnai
from gambar_khas import BERKUDA, WARNA, kuda

EMAS, EMAS_TUA, GADING, HITAM = (240, 196, 84), (150, 104, 34), (250, 240, 214), (24, 18, 20)
S = 640          # digambar sebesar ini, lalu diperkecil
JADI = 144


def putar(titik, sudut, pusat=(0, 0)):
    c, s = math.cos(sudut), math.sin(sudut)
    return [(pusat[0] + (x - pusat[0]) * c - (y - pusat[1]) * s, pusat[1] + (x - pusat[0]) * s + (y - pusat[1]) * c) for x, y in titik]


def cermin(titik):
    """Separuh kanan bentuk setangkup dijadikan utuh."""
    return titik + [(-x, y) for x, y in reversed(titik)]


def lengkung(a, b, c, n=16):
    """Titik-titik kurva dari a ke c yang ditarik ke arah b."""
    return [tuple((1 - t) ** 2 * p + 2 * t * (1 - t) * q + t * t * r for p, q, r in zip(a, b, c)) for t in (i / n for i in range(n + 1))]


class Lukisan:
    """Bidang -1..1 dengan y ke bawah."""

    def __init__(self):
        self.g = Image.new('RGBA', (S, S), (0, 0, 0, 0))
        self.d = ImageDraw.Draw(self.g)

    def _p(self, titik): return [((x + 1) * S / 2, (y + 1) * S / 2) for x, y in titik]

    def bidang(self, titik, warna, tepi=HITAM, tebal=0.03):
        p = self._p(titik)
        self.d.polygon(p, fill=warna)
        if tebal: self.d.line(p + p[:2], fill=tepi, width=round(tebal * S / 2), joint='curve')

    def garis(self, titik, warna, tebal, tepi=None):
        p = self._p(titik)
        for w, t in ((tepi, tebal + 0.05), (warna, tebal)):
            if w is None: continue
            self.d.line(p, fill=w, width=round(t * S / 2), joint='curve')
            r = t * S / 4
            for x, y in (p[0], p[-1]): self.d.ellipse((x - r, y - r, x + r, y + r), fill=w)

    def bulat(self, x, y, rx, ry=None, warna=EMAS, tepi=HITAM, tebal=0.03):
        ry = rx if ry is None else ry
        (a, b), (c, e) = self._p([(x - rx, y - ry), (x + rx, y + ry)])
        self.d.ellipse((a, b, c, e), fill=warna, outline=tepi if tebal else None, width=round(tebal * S / 2))


# ---------- isi medali ----------
def telaga_batu(l):
    """Batu prasasti berpundak, dinaungi tujuh kepala naga."""
    for i in (0, 6, 1, 5, 2, 4, 3):
        a = math.radians(-90 + (i - 3) * 21)
        x, y = 0.66 * math.cos(a) * 0.92, 0.12 + 0.72 * math.sin(a)
        l.garis([(x * 0.45, 0.05), (x, y)], (206, 156, 60), 0.15, HITAM)
        l.bidang(putar([(x - 0.1, y + 0.06), (x - 0.11, y - 0.08), (x - 0.04, y - 0.14), (x, y - 0.22), (x + 0.04, y - 0.14), (x + 0.11, y - 0.08), (x + 0.1, y + 0.06), (x, y + 0.13)], a + math.pi / 2, (x, y)), EMAS)
        for s in (-1, 1): l.bulat(*putar([(x + s * 0.045, y - 0.03)], a + math.pi / 2, (x, y))[0], 0.022, warna=(170, 24, 30), tebal=0)
    l.bidang(cermin([(0, -0.24), (0.2, -0.2), (0.34, -0.06), (0.36, 0.55)]), (150, 146, 150))
    for i in range(5): l.garis([(-0.24, 0.0 + i * 0.1), (0.24 - 0.09 * (i % 2), 0.0 + i * 0.1)], (84, 80, 88), 0.032)
    l.bidang(cermin([(0.44, 0.55), (0.5, 0.68)]), (122, 116, 124))


def kepala_gajah(l):
    for s in (-1, 1):
        l.bidang([(s * x, y) for x, y in ((0.2, -0.42), (0.52, -0.52), (0.74, -0.3), (0.7, 0.06), (0.46, 0.26), (0.26, 0.1))], (128, 120, 124))
        l.bidang([(s * x, y) for x, y in ((0.3, -0.3), (0.5, -0.36), (0.6, -0.2), (0.54, 0.02), (0.38, 0.1))], (186, 146, 140), tebal=0)
    l.bidang(cermin([(0, -0.6), (0.14, -0.64), (0.29, -0.5), (0.32, -0.1), (0.2, 0.18)]), (156, 148, 150))
    l.garis([(0, 0.0), (0.0, 0.3), (0.05, 0.5), (0.2, 0.62), (0.32, 0.5)], (156, 148, 150), 0.19, HITAM)
    for i in range(3): l.garis([(-0.07, 0.12 + 0.12 * i), (0.07, 0.12 + 0.12 * i)], (104, 96, 102), 0.022)
    for s in (-1, 1):
        l.garis([(s * 0.18, 0.12), (s * 0.27, 0.34), (s * 0.46, 0.42), (s * 0.6, 0.3)], GADING, 0.09, HITAM)
        l.bulat(s * 0.17, -0.2, 0.05, warna=HITAM, tebal=0); l.bulat(s * 0.185, -0.215, 0.018, warna=GADING, tebal=0)


def angin_layar(l):
    """Layar jung yang robek diterpa angin barat."""
    l.bidang([(-0.52, 0.34), (0.5, 0.34), (0.32, 0.58), (-0.34, 0.58)], (142, 92, 52))
    l.garis([(-0.04, 0.34), (-0.04, -0.56)], (110, 72, 42), 0.06, HITAM)
    l.bidang(lengkung((-0.04, -0.52), (0.62, -0.3), (0.42, 0.22)) + [(-0.04, 0.24)], (206, 70, 48))
    for i in range(3): l.garis(lengkung((-0.02, -0.3 + i * 0.18), (0.3, -0.3 + i * 0.18), (0.42, -0.18 + i * 0.16), 8), (250, 224, 180), 0.03)
    for y, x in ((-0.44, -0.2), (-0.16, -0.26), (0.12, -0.2)):
        l.garis([(-0.78, y), (x - 0.12, y)] + lengkung((x - 0.12, y), (x + 0.1, y - 0.02), (x + 0.04, y - 0.12), 8) + lengkung((x + 0.04, y - 0.12), (x - 0.06, y - 0.16), (x - 0.08, y - 0.08), 6), (226, 240, 246), 0.055)
    l.garis([(-0.7, 0.68)] + [(x / 10, 0.68 - 0.06 * (x % 2)) for x in range(-6, 8)], (120, 190, 222), 0.07)


def kabuyutan(l):
    """Punden berundak dengan batu tegak, dan kujang di depannya."""
    for i, w in enumerate((0.72, 0.54, 0.36)):
        l.bidang([(-w, 0.62 - i * 0.18), (-w + 0.06, 0.44 - i * 0.18), (w - 0.06, 0.44 - i * 0.18), (w, 0.62 - i * 0.18)], warnai((132, 142, 120), 0.8 + i * 0.12))
    for x, t in ((-0.22, 0.34), (0.22, 0.34)): l.bidang([(x - 0.07, 0.1), (x - 0.05, 0.1 - t), (x, 0.04 - t), (x + 0.05, 0.1 - t), (x + 0.07, 0.1)], (164, 166, 160))
    bilah = lengkung((0.02, 0.28), (-0.3, 0.02), (-0.1, -0.3)) + lengkung((-0.1, -0.3), (0.0, -0.52), (0.26, -0.7)) + lengkung((0.26, -0.7), (0.12, -0.46), (0.2, -0.34), 8) + [(0.1, -0.28), (0.19, -0.18), (0.09, -0.12), (0.17, -0.02)] + lengkung((0.17, -0.02), (0.08, 0.1), (0.12, 0.28), 8)
    l.bidang(bilah, (220, 226, 236))
    for x, y in ((0.03, -0.22), (0.02, -0.08), (0.03, 0.06)): l.bulat(x, y, 0.03, warna=HITAM, tebal=0)
    l.garis([(0.07, 0.3), (0.1, 0.56)], (120, 74, 42), 0.11, HITAM)


def candi(l, x=0.0, y=0.0, k=1.0, w=(176, 168, 164)):
    """Candi ramping Prambanan."""
    def b(t, w): l.bidang([(x + a * k, y + c * k) for a, c in t], w, tebal=0.028)
    b([(-0.4, 0.62), (-0.36, 0.44), (0.36, 0.44), (0.4, 0.62)], warnai(w, 0.75)); b([(-0.28, 0.44), (-0.26, 0.1), (0.26, 0.1), (0.28, 0.44)], w)
    for i in range(4):
        a, t = 0.27 - i * 0.062, 0.1 - i * 0.15
        b([(-a, t), (-a + 0.04, t - 0.14), (a - 0.04, t - 0.14), (a, t)], warnai(w, 1.08 - 0.07 * (i % 2)))
    b([(-0.06, -0.48), (0, -0.74), (0.06, -0.48)], w); b([(-0.08, 0.44), (-0.08, 0.24), (0, 0.16), (0.08, 0.24), (0.08, 0.44)], (54, 40, 44))


def seribu_candi(l):
    for x, k in ((-0.52, 0.5), (0.52, 0.5), (-0.32, 0.66), (0.32, 0.66)): candi(l, x, 0.22, k, (136, 118, 116))
    candi(l, 0, 0.02, 1.0, (212, 180, 142))


def surya(l):
    """Surya Majapahit: delapan sinar."""
    for i in range(16):
        a = math.tau * i / 16
        p, t = (0.74, 0.11) if i % 2 == 0 else (0.56, 0.08)
        l.bidang(putar([(0.28, -t), (p, 0), (0.28, t)], a), EMAS if i % 2 == 0 else (222, 140, 50))
    l.bulat(0, 0, 0.36, warna=(172, 40, 62)); l.bulat(0, 0, 0.25, warna=EMAS)
    for i in range(8): l.bulat(0.3 * math.cos(math.tau * i / 8), 0.3 * math.sin(math.tau * i / 8), 0.035, warna=GADING, tebal=0)
    l.bidang(putar([(0.17, 0), (0.05, 0.05), (0, 0.17), (-0.05, 0.05), (-0.17, 0), (-0.05, -0.05), (0, -0.17), (0.05, -0.05)], 0), (172, 40, 62), tebal=0)


def tirta(l):
    """Pancuran batu dan bunga teratai."""
    l.bidang([(-0.6, -0.5), (0.6, -0.5), (0.6, -0.12), (-0.6, -0.12)], (158, 150, 138))
    for x in (-0.38, 0, 0.38):
        l.garis([(x, -0.22), (x, 0.42)], (150, 220, 244), 0.11); l.garis([(x - 0.02, -0.2), (x - 0.02, 0.4)], (240, 252, 255), 0.035)
        l.bulat(x, -0.3, 0.12, 0.11, warna=(118, 110, 102)); l.bulat(x, -0.26, 0.05, 0.045, warna=HITAM, tebal=0)
    l.bulat(0, 0.5, 0.68, 0.17, warna=(66, 158, 198)); l.bulat(0, 0.48, 0.52, 0.1, warna=(130, 206, 232), tebal=0)
    for a in (-60, 60, -30, 30, 0):
        l.bidang(putar([(0, 0.5), (0.09, 0.3), (0, 0.1), (-0.09, 0.3)], math.radians(a), (0, 0.5)), (246, 170, 196) if a else (252, 208, 222))


def rinjani(l):
    """Gunung berdanau di dalam tameng ende."""
    l.bidang(cermin([(0, -0.72), (0.56, -0.6), (0.62, 0.1), (0.36, 0.52), (0, 0.76)]), (150, 92, 50))
    l.bidang(cermin([(0, -0.58), (0.44, -0.49), (0.49, 0.06), (0.29, 0.41), (0, 0.6)]), (122, 178, 214))
    l.bidang([(-0.47, 0.12), (-0.12, -0.34), (-0.02, -0.24), (0.1, -0.36), (0.47, 0.12), (0.29, 0.41), (0, 0.6), (-0.29, 0.41)], (76, 104, 84))
    l.bidang([(-0.12, -0.34), (-0.02, -0.24), (0.1, -0.36), (0.22, -0.2), (0.08, -0.1), (0.0, -0.18), (-0.1, -0.08), (-0.24, -0.19)], GADING, tebal=0)
    l.bulat(0, 0.24, 0.24, 0.08, warna=(70, 160, 200), tebal=0.02)


def kepala_kuda(l, bulu, surai, hias=None):
    leher = [(-0.62, 0.66)] + lengkung((-0.62, 0.66), (-0.56, -0.2), (-0.1, -0.5)) + [(-0.06, -0.72), (0.08, -0.52)] + lengkung((0.08, -0.52), (0.34, -0.36), (0.62, 0.0)) + lengkung((0.62, 0.0), (0.66, 0.16), (0.5, 0.2), 6) + lengkung((0.5, 0.2), (0.3, 0.12), (0.14, 0.08)) + lengkung((0.14, 0.08), (0.06, 0.3), (0.22, 0.66))
    l.bidang(leher, bulu)
    for i in range(6):
        f = i / 5
        x, y = -0.08 - 0.46 * f, -0.54 + 0.84 * f ** 1.4
        l.bidang([(x + 0.1, y - 0.08), (x - 0.3, y - 0.06 + 0.1 * (i % 2)), (x - 0.02, y + 0.16)], surai, tebal=0.02)
    l.bulat(0.16, -0.28, 0.05, warna=HITAM, tebal=0); l.bulat(0.175, -0.295, 0.018, warna=GADING, tebal=0); l.bulat(0.54, 0.04, 0.03, warna=HITAM, tebal=0)
    if hias:
        l.garis([(0.0, -0.4), (0.06, 0.02), (0.2, 0.06)], hias, 0.06); l.garis([(0.3, -0.24), (0.24, 0.08)], hias, 0.06)
        for x, y in ((0.0, -0.4), (0.26, -0.02)): l.bulat(x, y, 0.06, warna=EMAS)


def kuda_bima(l): kepala_kuda(l, (150, 88, 50), (40, 28, 26), (206, 44, 44))
def kuda_sandel(l): kepala_kuda(l, (232, 212, 178), (150, 96, 58))


def pusaran(l):
    """Arus berpusar di antara dua pulau."""
    for s in (-1, 1): l.bidang([(s * 0.8, 0.0), (s * 0.66, -0.4), (s * 0.5, -0.56), (s * 0.34, -0.3), (s * 0.22, 0.0)], (74, 120, 78))
    l.bulat(0, 0.22, 0.72, 0.46, warna=(30, 104, 142))
    for k, w in ((0, (226, 246, 250)), (1, (120, 204, 226))):
        t = []
        for i in range(60):
            f = i / 59; a = f * math.tau * 1.9 + k * math.pi
            t.append(((0.66 * (1 - f)) * math.cos(a), 0.22 + 0.42 * (1 - f) * math.sin(a)))
        l.garis(t, w, 0.065)


def belak(l):
    """Piringan emas belak dan bulan sabit, perhiasan keramat di Timor."""
    l.garis(lengkung((-0.42, -0.62), (0, -0.98), (0.42, -0.62)), (196, 60, 50), 0.06, HITAM)
    l.bulat(0, 0.1, 0.56, warna=(236, 186, 70)); l.bulat(0, 0.1, 0.44, warna=(214, 154, 46), tebal=0.02); l.bulat(0, 0.1, 0.13, warna=GADING)
    for i in range(12): l.bulat(0.5 * math.cos(math.tau * i / 12), 0.1 + 0.5 * math.sin(math.tau * i / 12), 0.03, warna=(120, 76, 24), tebal=0)
    for i in range(6):
        a = math.tau * i / 6 + 0.52
        l.bidang([(x, y + 0.1) for x, y in putar([(0.18, -0.06), (0.39, 0), (0.18, 0.06)], a)], (150, 40, 36), tebal=0)
    l.bidang(lengkung((-0.62, -0.5), (0, 0.06), (0.62, -0.5)) + lengkung((0.62, -0.5), (0, -0.28), (-0.62, -0.5)), GADING)


def ipoh(l):
    """Daun ipoh, getahnya, dan dua damak sumpit."""
    for s in (-1, 1):
        l.garis([(s * 0.64, 0.62), (-s * 0.5, -0.56)], (206, 170, 104), 0.045, HITAM)
        l.bidang(putar([(-s * 0.5, -0.56), (-s * 0.5 - 0.07, -0.44), (-s * 0.5 + 0.07, -0.44)], -s * 0.76, (-s * 0.5, -0.5)), (214, 220, 230)); l.bulat(s * 0.62, 0.6, 0.09, warna=(240, 236, 220))
    l.bidang(lengkung((0, -0.7), (0.56, -0.16), (0, 0.42)) + lengkung((0, 0.42), (-0.56, -0.16), (0, -0.7)), (86, 150, 60))
    l.garis([(0, -0.6), (0, 0.36)], (190, 226, 120), 0.035)
    for i in range(4):
        for s in (-1, 1): l.garis([(0, -0.3 + i * 0.16), (s * (0.2 - 0.02 * i), -0.44 + i * 0.16)], (190, 226, 120), 0.024)
    for x, y, r in ((0, 0.62, 0.1), (-0.2, 0.52, 0.06), (0.2, 0.54, 0.06)):
        l.bidang(lengkung((x, y - r * 2), (x + r * 1.5, y + r * 0.6), (x, y + r)) + lengkung((x, y + r), (x - r * 1.5, y + r * 0.6), (x, y - r * 2)), (178, 96, 214))


def pagar_ulin(l):
    for i, x in enumerate((-0.6, -0.36, -0.12, 0.12, 0.36, 0.6)):
        t = -0.42 - 0.14 * (1 - abs(x))
        l.bidang([(x - 0.115, 0.62), (x - 0.115, t), (x, t - 0.2), (x + 0.115, t), (x + 0.115, 0.62)], (138, 82, 52) if i % 2 else (116, 66, 44))
    for y in (-0.16, 0.34): l.bidang([(-0.74, y - 0.055), (0.74, y - 0.055), (0.74, y + 0.055), (-0.74, y + 0.055)], (206, 156, 74))
    l.bidang([(0, -0.14), (0.24, 0.09), (0, 0.32), (-0.24, 0.09)], EMAS); l.bidang([(0, -0.02), (0.12, 0.09), (0, 0.2), (-0.12, 0.09)], (176, 60, 104), tebal=0.02)


def kepala_lembu(l):
    """Lembu bertanduk emas di depan yupa."""
    l.bidang([(-0.15, -0.1), (-0.15, -0.66), (0, -0.78), (0.15, -0.66), (0.15, -0.1)], (150, 146, 150))
    for s in (-1, 1):
        l.bidang([(s * x, y) for x, y in lengkung((0.2, -0.22), (0.78, -0.2), (0.62, -0.68)) + lengkung((0.62, -0.68), (0.56, -0.36), (0.18, -0.38))], EMAS)
        l.bidang([(s * x, y) for x, y in ((0.24, -0.12), (0.6, -0.1), (0.52, 0.1), (0.28, 0.08))], (170, 120, 84))
    l.bidang(cermin([(0, -0.36), (0.24, -0.32), (0.3, 0.02), (0.2, 0.4), (0.22, 0.56), (0.1, 0.7), (0, 0.72)]), (226, 200, 168))
    l.bidang(cermin([(0, 0.4), (0.18, 0.42), (0.2, 0.56), (0.1, 0.68), (0, 0.7)]), (176, 124, 104), tebal=0)
    for s in (-1, 1): l.bulat(s * 0.17, -0.02, 0.05, warna=HITAM, tebal=0); l.bulat(s * 0.08, 0.56, 0.032, warna=HITAM, tebal=0)
    l.bidang([(0, -0.24), (0.08, -0.12), (0, 0.02), (-0.08, -0.12)], (196, 40, 44), tebal=0.02)


def benteng(l):
    """Bastion bata Somba Opu."""
    l.bidang([(-0.72, 0.62), (-0.6, -0.1), (0.6, -0.1), (0.72, 0.62)], (190, 98, 66))
    for i in range(5):
        x = -0.6 + i * 0.3
        l.bidang([(x - 0.1, -0.08), (x - 0.1, -0.32), (x + 0.1, -0.32), (x + 0.1, -0.08)], (206, 112, 76))
    for b in range(4):
        y = 0.04 + b * 0.15; w = 0.61 + 0.025 * b
        l.garis([(-w, y), (w, y)], (128, 56, 40), 0.018)
        for k in range(6): x = -0.5 + k * 0.2 + 0.1 * (b % 2); l.garis([(x, y), (x, y + 0.13)], (128, 56, 40), 0.018)
    l.bidang([(-0.16, 0.62), (-0.16, 0.28)] + lengkung((-0.16, 0.28), (0, 0.06), (0.16, 0.28)) + [(0.16, 0.62)], (52, 34, 34))
    l.garis([(0, -0.3), (0, -0.78)], (120, 80, 48), 0.04, HITAM); l.bidang([(0.02, -0.76), (0.44, -0.66), (0.02, -0.5)], EMAS)


def badik_pamor(l):
    def bilah(f):
        t, u = [], []
        for i in range(25):
            s = i / 24; y = 0.34 - s * 1.08; g = 0.07 * math.sin(s * math.tau * 2.4) * (0.3 + s); w = f * 0.125 * (1 - s) ** 0.55 + 0.004
            t.append((g - w, y)); u.append((g + w, y))
        return t + u[::-1]
    l.bidang(bilah(1.35), (198, 206, 220)); l.bidang(bilah(0.72), (120, 128, 146), tebal=0)
    for k in range(5):
        y = 0.2 - k * 0.19; g = 0.07 * math.sin((0.34 - y) / 1.08 * math.tau * 2.4) * (0.3 + (0.34 - y) / 1.08)
        l.garis([(g - 0.05, y), (g, y - 0.05), (g + 0.05, y)], (244, 248, 252), 0.024)
    l.bidang([(-0.36, 0.3), (0.26, 0.24), (0.3, 0.34), (0.06, 0.42), (-0.2, 0.42)], EMAS)
    l.garis([(0, 0.44), (0.02, 0.58), (0.16, 0.7)], (120, 70, 40), 0.15, HITAM)
    for x, y, r in ((-0.52, -0.3, 0.05), (0.5, -0.1, 0.05), (0.46, -0.5, 0.035), (-0.46, 0.1, 0.035)):
        l.bidang([(x, y - r * 2.4), (x + r * 0.6, y - r * 0.6), (x + r * 2.4, y), (x + r * 0.6, y + r * 0.6), (x, y + r * 2.4), (x - r * 0.6, y + r * 0.6), (x - r * 2.4, y), (x - r * 0.6, y - r * 0.6)], (255, 236, 170), tebal=0)


def awan(l, w=(92, 100, 122), y=-0.3):
    for x, d, r in ((-0.42, 0.04, 0.24), (0.42, 0.06, 0.22), (-0.14, -0.12, 0.3), (0.2, -0.1, 0.26), (0, 0.1, 0.26)): l.bulat(x, y + d, r, r * 0.8, warna=w, tebal=0.03)
    for x, d, r in ((-0.42, 0.04, 0.2), (0.42, 0.06, 0.18), (-0.14, -0.1, 0.25), (0.2, -0.08, 0.21), (0, 0.1, 0.23)): l.bulat(x, y + d, r, r * 0.76, warna=warnai(w, 1.18), tebal=0)


def petir(l, x, y, k=1.0):
    l.bidang([(x + a * k, y + b * k) for a, b in ((0.06, 0), (-0.16, 0.3), (-0.02, 0.3), (-0.12, 0.62), (0.18, 0.2), (0.04, 0.2), (0.16, 0))], (255, 226, 96))


def gapi(l):
    """Badai di atas gunung api Gamalama."""
    l.bidang([(-0.78, 0.6), (-0.16, -0.14), (0.16, -0.14), (0.78, 0.6)], (72, 104, 78)); l.bidang([(-0.16, -0.14), (0.16, -0.14), (0.26, 0.0), (0.08, 0.1), (0, 0.0), (-0.1, 0.12), (-0.26, 0.0)], (214, 92, 46), tebal=0)
    awan(l, (84, 92, 116), -0.38); petir(l, -0.42, -0.12, 0.9); petir(l, 0.46, -0.1, 0.8)
    l.garis([(-0.7, 0.68)] + [(x / 10, 0.68 - 0.05 * (x % 2)) for x in range(-6, 8)], (150, 214, 236), 0.06)


def sasadu(l):
    """Rumah adat sasadu yang beratap rendah."""
    for x in (-0.5, -0.24, 0.24, 0.5): l.garis([(x, 0.1), (x, 0.52)], (134, 88, 52), 0.075, HITAM)
    l.bidang([(-0.36, 0.42), (0.36, 0.42), (0.36, 0.5), (-0.36, 0.5)], (176, 120, 70)); l.bulat(0, 0.36, 0.14, 0.1, warna=(250, 232, 180))
    for x in (-0.2, 0.2): l.bulat(x, 0.4, 0.06, 0.05, warna=(214, 90, 56))
    l.bidang(cermin([(0, -0.66), (0.26, -0.6), (0.36, -0.3), (0.78, 0.2), (0.6, 0.24)]), (196, 158, 90))
    for i in range(4): y = -0.4 + i * 0.16; w = 0.3 + max(0, y + 0.3) * 0.86; l.garis([(-w, y), (w, y)], (134, 98, 50), 0.026)
    for s in (-1, 1): l.garis([(s * 0.26, -0.6), (s * 0.42, -0.74)], (214, 60, 48), 0.05, HITAM)
    l.garis([(-0.76, 0.6), (0.76, 0.6)], (120, 150, 80), 0.08)


def beringin(l):
    """Beringin Nunusaku dengan tiga sungai di akarnya."""
    for x, y, r in ((-0.46, -0.16, 0.28), (0.46, -0.16, 0.28), (-0.22, -0.42, 0.3), (0.24, -0.42, 0.3), (0, -0.24, 0.34)): l.bulat(x, y, r, r * 0.86, warna=(46, 102, 66))
    for x, y, r in ((-0.48, -0.2, 0.18), (0.44, -0.2, 0.18), (-0.22, -0.48, 0.2), (0.24, -0.48, 0.2), (0, -0.3, 0.24)): l.bulat(x, y, r, r * 0.8, warna=(84, 150, 88), tebal=0)
    l.bidang([(-0.14, -0.02), (0.14, -0.02), (0.16, 0.3), (0.34, 0.5), (0, 0.42), (-0.34, 0.5), (-0.16, 0.3)], (120, 84, 60))
    for x in (-0.44, -0.3, 0.3, 0.44): l.garis([(x, 0.0), (x * 0.96, 0.36)], (150, 112, 80), 0.028)
    for s in (-1, 1): l.bulat(s * 0.07, 0.14, 0.045, 0.06, warna=(236, 255, 190), tebal=0)
    for x in (-0.5, 0, 0.5): l.garis([(x * 0.4, 0.46), (x * 0.9, 0.58), (x, 0.74)], (110, 200, 232), 0.08)


def ombak(l):
    """Ombak besar Teluk Berau di bawah awan petir."""
    awan(l, (76, 80, 98), -0.44); petir(l, 0.36, -0.24, 0.85)
    l.bidang([(-0.8, 0.62)] + lengkung((-0.8, 0.62), (-0.66, -0.2), (-0.1, -0.24)) + lengkung((-0.1, -0.24), (0.22, -0.2), (0.24, 0.08), 10) + lengkung((0.24, 0.08), (0.06, -0.06), (-0.06, 0.12), 10) + lengkung((-0.06, 0.12), (-0.04, 0.44), (0.76, 0.4)) + [(0.76, 0.62)], (38, 128, 168))
    l.garis(lengkung((-0.7, 0.4), (-0.56, -0.08), (-0.12, -0.12)), (150, 220, 238), 0.055); l.garis(lengkung((-0.5, 0.5), (-0.4, 0.14), (-0.16, 0.08)), (150, 220, 238), 0.045)
    for x, y, r in ((0.24, 0.1, 0.07), (0.14, -0.1, 0.08), (0.0, -0.2, 0.08), (0.3, -0.02, 0.05), (0.34, 0.2, 0.04)): l.bulat(x, y, r, warna=(244, 252, 255), tebal=0)


ISI = {
    'pasai': angin_layar, 'melayu': kepala_gajah, 'sriwijaya': telaga_batu, 'pajajaran': kabuyutan, 'mataram': seribu_candi, 'majapahit': surya, 'bali': tirta,
    'selaparang': rinjani, 'bima': kuda_bima, 'umalulu': kuda_sandel, 'larantuka': pusaran, 'wehali': belak, 'tanjungpura': ipoh, 'dipa': pagar_ulin,
    'kutai': kepala_lembu, 'gowa': benteng, 'luwu': badik_pamor, 'ternate': gapi, 'jailolo': sasadu, 'sahulau': beringin, 'onin': ombak,
}


def medali(kode):
    w = WARNA[kode]
    dasar = Lukisan()
    dasar.bulat(0, 0, 0.99, warna=HITAM, tebal=0); dasar.bulat(0, 0, 0.96, warna=EMAS_TUA, tebal=0); dasar.bulat(0, 0, 0.93, warna=EMAS, tebal=0)
    for i in range(24): dasar.bulat(0.885 * math.cos(math.tau * i / 24), 0.885 * math.sin(math.tau * i / 24), 0.022, warna=EMAS_TUA, tebal=0)
    dasar.bulat(0, 0, 0.84, warna=HITAM, tebal=0)
    # Dasarnya terang di atas dan gelap di bawah, supaya isinya menonjol.
    lapis = Image.new('L', (S, S)); ImageDraw.Draw(lapis).ellipse((S * 0.09, S * 0.09, S * 0.91, S * 0.91), fill=255)
    kilau = Image.linear_gradient('L').resize((S, S))
    atas, bawah = Image.new('RGBA', (S, S), (*warnai(w, 0.95), 255)), Image.new('RGBA', (S, S), (*warnai(w, 0.34), 255))
    dasar.g.paste(Image.composite(bawah, atas, kilau), (0, 0), lapis)
    isi = Lukisan()
    ISI[kode](isi)
    isi = isi.g.resize((round(S * 0.86),) * 2, Image.LANCZOS)
    letak = Image.new('RGBA', (S, S)); letak.paste(isi, (round(S * 0.07),) * 2)
    letak.putalpha(ImageChops.multiply(letak.getchannel('A'), lapis))
    bayang = Image.new('RGBA', (S, S), (0, 0, 0, 0)); bayang.putalpha(letak.getchannel('A').filter(ImageFilter.GaussianBlur(S * 0.02)).point(lambda a: a * 6 // 10))
    dasar.g.alpha_composite(bayang); dasar.g.alpha_composite(letak)
    return dasar.g.resize((JADI, JADI), Image.LANCZOS)


BESAR = dict(lebar=166, tinggi=146, ax=83, ay=116, bayang=0.8, derau=0)


def daftar():
    t = [(f'tuah_{k}', 'medali', dict(kode=k), 0, None) for k in ISI]
    for a in range(8):
        for f in range(JALAN):
            t += [(f'liar_gajah_{f}_{a}', 'gajah', dict(kerajaan=None, jalan=f / JALAN), a, BESAR)]
            t += [(f'liar_kuda_{k}_{f}_{a}', 'kuda', dict(kode=k, jalan=f / JALAN, liar=True), a, BERKUDA) for k in ('bima', 'umalulu')]
    return t


def _satu(t):
    nama, buat, argumen, arah, u = t
    m = globals()[buat](**argumen)
    if u is None: gambar, (ax, ay) = m, (JADI // 2, JADI // 2)
    else:
        m.putar(arah * math.pi / 4)
        gambar, (ax, ay) = render(m, **u), (u['ax'] * R, u['ay'] * R)
    gambar.save(f'{KELUAR}/{nama}.webp', quality=88 if u is None else 80, alpha_quality=90, method=6)
    return f'{nama} {ax} {ay} {gambar.width} {gambar.height}'


if __name__ == '__main__':
    saring = tuple(sys.argv[1:]) or ('',)
    with multiprocessing.Pool() as kolam:
        baru = kolam.map(_satu, [t for t in daftar() if t[0].startswith(saring)], chunksize=4)
    nama = {b.split()[0] for b in baru}
    lama = open(f'{KELUAR}/jangkar.txt').read().splitlines()
    open(f'{KELUAR}/jangkar.txt', 'w').write('\n'.join([b for b in lama if b.split()[0] not in nama] + baru) + '\n')
    print(f'{len(baru)} gambar')
