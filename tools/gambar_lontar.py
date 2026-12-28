#!/usr/bin/env python3
"""Pembuat bahan antarmuka gaya lontar di app/src/main/assets/lontar/ (perlu numpy dan Pillow).

daun.webp        ubin urat daun lontar 512x256 yang menyambung di keempat tepinya, latar semua panel
gores_peta.webp  peta Nusantara digores dengan tinta, dari tools/aset/nusantara.webp
gores_jung.webp  jung Sriwijaya digores dengan tinta, dari spritenya

Pakai: python3 tools/gambar_lontar.py [awal nama ...]
"""
import sys
from pathlib import Path

import numpy as np
from PIL import Image, ImageFilter

ASET = Path(__file__).parent.parent / 'app/src/main/assets'
HASIL = ASET / 'lontar'
DAUN = (229, 203, 141)
TINTA = (58, 34, 18)


def simpan(gambar, nama, mutu):
    HASIL.mkdir(parents=True, exist_ok=True)
    gambar.save(HASIL / f'{nama}.webp', quality=mutu, method=6)
    print(nama, gambar.size, (HASIL / f'{nama}.webp').stat().st_size, 'bita')


def buram(a, jari):
    return np.asarray(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)).filter(ImageFilter.GaussianBlur(jari)), dtype=float)


def daun():
    acak = np.random.RandomState(5)
    lebar, tinggi = 512, 256

    def serat(jari):
        """Derau yang direntangkan mendatar, menyambung di tepi, rata-rata nol."""
        a = np.tile(acak.rand(tinggi, lebar) * 255, (3, 3)).astype(np.uint8)
        a = np.asarray(Image.fromarray(a).filter(ImageFilter.BoxBlur(jari)), dtype=np.float32)[tinggi:2 * tinggi, lebar:2 * lebar]
        return (a - a.mean()) / a.std()

    a = np.array(DAUN, np.float32) + (serat((26, 0))[..., None] * 6 + serat((60, 3))[..., None] * 6) * np.array([1, 1, 0.9])
    for _ in range(26):  # bintik pendek searah serat
        y, x, n = acak.randint(tinggi), acak.randint(lebar), acak.randint(3, 14)
        a[y, np.arange(x, x + n) % lebar] -= 34
    simpan(Image.fromarray(np.clip(a, 0, 255).astype(np.uint8)), 'daun', 82)


def tinta(pekat):
    a = np.zeros(pekat.shape + (4,), np.uint8)
    a[..., :3] = TINTA
    a[..., 3] = np.clip(pekat, 0, 255)
    return Image.fromarray(a)


def gores_peta():
    asal = Image.open(Path(__file__).parent / 'aset/nusantara.webp').convert('RGB')
    a = np.asarray(asal).astype(int)
    darat = ((a[..., 2] <= a[..., 0] + 18) | (a[..., 1] > a[..., 2] + 6)).astype(np.uint8) * 255
    darat = np.asarray(Image.fromarray(darat).filter(ImageFilter.MedianFilter(5)))
    dekat = buram(darat, 2.2)
    pantai = np.clip(1 - np.abs(dekat - 128) / 95, 0, 1) * 255
    # Dua garis ombak yang makin samar mengikuti pantainya.
    ombak = np.maximum(np.clip(1 - np.abs(buram(darat, 9) - 52) / 9, 0, 1) * 150, np.clip(1 - np.abs(buram(darat, 17) - 30) / 3.4, 0, 1) * 90)
    terang = buram(np.asarray(asal.convert('L')), 1)
    y, x = np.mgrid[0:a.shape[0], 0:a.shape[1]]
    arsir = ((x + y) % 9 < 2.2) & (dekat > 170) & (terang < np.median(terang[darat > 0]) - 2)
    pekat = np.maximum(np.maximum(pantai, np.where(dekat < 128, ombak, 0)), arsir * 120.0)
    kecil = Image.fromarray(pekat.astype(np.uint8)).resize((1560, 451), Image.LANCZOS)
    simpan(tinta(np.asarray(kecil).astype(float) * 1.25), 'gores_peta', 70)


def gores_jung():
    s = Image.open(ASET / 'gambar/jung_sriwijaya_1_7.webp').convert('RGBA')
    s = s.crop(s.getchannel('A').point(lambda v: 255 if v > 200 else 0).getbbox())
    luas = Image.new('RGBA', (s.width + 16, s.height + 16))
    luas.paste(s, (8, 8))
    q = np.asarray(luas.resize((luas.width * 2, luas.height * 2), Image.LANCZOS)).astype(float)
    tutup = q[..., 3]
    terang = np.where(tutup > 120, q[..., :3] @ np.array([0.3, 0.55, 0.15]), 255)
    sekitar = buram(terang, 7)
    # Garis di tempat yang lebih gelap daripada sekitarnya, arsir di bagian yang gelap, lalu garis luarnya.
    garis = np.clip((sekitar - buram(terang, 1.1) - 5) * 9, 0, 255)
    y, x = np.mgrid[0:garis.shape[0], 0:garis.shape[1]]
    garis = np.maximum(garis, ((y + x * 0.35) % 8 < 2.6) * (sekitar < 96) * (tutup > 120) * 190)
    tepi = np.clip(1 - np.abs(buram((tutup > 120) * 255.0, 2) - 128) / 110, 0, 1) * 255
    garis = np.maximum(garis, tepi)
    garis[tutup < 20] = np.minimum(garis, tepi)[tutup < 20]
    g = Image.fromarray(garis.astype(np.uint8))
    g = g.resize((900, round(g.height * 900 / g.width)), Image.LANCZOS)
    simpan(tinta(np.asarray(g).astype(float) * 1.15), 'gores_jung', 70)


if __name__ == '__main__':
    pilih = sys.argv[1:] or ['']
    for buat in (daun, gores_peta, gores_jung):
        if any(buat.__name__.startswith(p) for p in pilih):
            buat()
