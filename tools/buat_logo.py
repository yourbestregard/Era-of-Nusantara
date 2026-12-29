#!/usr/bin/env python3
"""Membuat ikon dan lambang Kedatuan: jung dan matahari di atas daun lontar (perlu playwright + Chromium).

Jalankan dari akar repositori: python3 tools/buat_logo.py
Kalau Chromium sudah ada di tempat lain, isi alamatnya di variabel lingkungan CHROMIUM.
"""
import os
from playwright.sync_api import sync_playwright

RES = 'app/src/main/res/drawable-nodpi'
TINTA, LAYAR, MERAH, TALI, DAUN, TEPI = '#3a2212', '#f4e2b2', '#9e2b20', '#6d1f17', '#e5cb8d', '#c29d57'

# Gambarnya disusun di kotak 512 x 512, yaitu bagian ikon yang tampak di HP.
# Tiap layar: keempat sudutnya, lalu bilah bambunya. Layar belakang lebih dulu.
LAYAR_JUNG = (
    ((118, 134, 262, 96, 282, 246, 136, 278), ((124, 182, 268, 146), (130, 228, 275, 194))),
    ((246, 76, 408, 34, 432, 220, 272, 260), ((253, 122, 414, 82), (259, 168, 420, 130), (265, 214, 426, 176))),
)
LAMBUNG = 'M58 268C96 330 150 336 200 336h150c60 0 88-30 112-82 8 74-28 146-98 152H176C110 400 66 340 58 268z'
TIANG = 'M196 92h14v270h-14zM312 56h14v306h-14z'


def daun():
    """Bilah-bilah lontar yang diikat tali merah; melebar ke luar kotak karena HP menggeser latar ikon."""
    s = f'<rect x="-128" y="-128" width="768" height="768" fill="{TALI}"/>'
    for atas, tinggi in ((-222, 182), (-30, 182), (162, 182), (354, 182), (546, 182)):
        s += (f'<rect x="-128" y="{atas}" width="768" height="{tinggi}" fill="{DAUN}"/>'
              f'<path d="M-128 {atas + tinggi - 7}H640" stroke="{TEPI}" stroke-width="10"/>')
    return s


def layar(isi, garis):
    s = ''
    for sudut, bilah in LAYAR_JUNG:
        s += (f'<polygon points="{" ".join(map(str, sudut))}" fill="{isi}" stroke="{garis}" stroke-width="12" '
              'stroke-linejoin="round"/>')
        s += ''.join(f'<path d="M{a} {b}L{c} {d}" stroke="{garis}" stroke-width="8"/>' for a, b, c, d in bilah)
    return s


def ombak(warna):
    return ''.join(f'<path d="M{x} 446q32-26 64 0t64 0" fill="none" stroke="{warna}" stroke-width="12" '
                   'stroke-linecap="round"/>' for x in (64, 192, 320))


def jung():
    return (f'<circle cx="256" cy="226" r="142" fill="{MERAH}"/><path d="{TIANG}" fill="{TINTA}"/>'
            + layar(LAYAR, TINTA) + f'<path d="{LAMBUNG}" fill="{TINTA}"/>'
            f'<path d="M96 340c70 22 260 24 336-16" fill="none" stroke="{DAUN}" stroke-width="9" stroke-linecap="round"/>'
            + ombak(TINTA))


def polos():
    """Satu warna, untuk HP yang mewarnai ikon mengikuti temanya; garis layarnya menjadi celah."""
    celah = f'<mask id="c"><rect width="512" height="512" fill="#fff"/>{layar("#fff", "#000")}</mask>'
    return (celah + f'<path d="{TIANG}{LAMBUNG}" fill="#fff" mask="url(#c)"/><g mask="url(#c)">'
            + layar('#fff', 'none') + '</g>' + ombak('#fff'))


def svg(isi, sisi, kotak):
    return f'<svg xmlns="http://www.w3.org/2000/svg" width="{sisi}" height="{sisi}" viewBox="{kotak}">{isi}</svg>'


def ikon(isi):
    """Lapisan ikon adaptif: hanya 2/3 bagian tengahnya yang tampak."""
    return svg(isi, 432, '-128 -128 768 768')


def aman(isi):
    """Diperkecil supaya tidak terpotong di HP yang ikonnya bulat."""
    return f'<g transform="translate(256 256) scale(.85) translate(-256 -246)">{isi}</g>'


def lambang(sisi):
    potong = '<clipPath id="k"><rect width="512" height="512" rx="112"/></clipPath>'
    return svg(potong + f'<g clip-path="url(#k)">{daun()}{jung()}</g>', sisi, '0 0 512 512')


HASIL = (
    (f'{RES}/ikon_latar.png', ikon(daun()), 432),
    (f'{RES}/ikon_depan.png', ikon(aman(jung())), 432),
    (f'{RES}/ikon_polos.png', ikon(aman(polos())), 432),
    ('app/src/main/assets/logo.png', lambang(192), 192),
    ('situs/aset/logo.png', lambang(192), 192),
)

if __name__ == '__main__':
    with sync_playwright() as p:
        peramban = p.chromium.launch(executable_path=os.environ.get('CHROMIUM'))
        for berkas, gambar, sisi in HASIL:
            hal = peramban.new_page(viewport={'width': sisi, 'height': sisi})
            hal.set_content(f'<body style="margin:0">{gambar}</body>')
            hal.screenshot(path=berkas, omit_background=True)
            hal.close()
        peramban.close()
