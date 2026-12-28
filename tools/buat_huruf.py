#!/usr/bin/env python3
"""Pembuat huruf game di app/src/main/assets/huruf/ dari dua keluarga huruf berlisensi SIL OFL 1.1.

Sumbernya (tidak disimpan di repositori), diunduh ke satu folder:
  https://github.com/google/fonts/raw/main/ofl/mukta/Mukta-Medium.ttf
  https://github.com/google/fonts/raw/main/ofl/mukta/Mukta-ExtraBold.ttf
  https://github.com/google/fonts/raw/main/ofl/yatraone/YatraOne-Regular.ttf

Pakai: python3 tools/buat_huruf.py <folder>      (perlu fonttools)

Yang diubah dari aslinya: hanya huruf Latin yang dibawa (aslinya sekitar 400 KB per berkas), badannya
dibesarkan sepersembilan supaya setinggi huruf bawaan Android pada ukuran yang sama, dan jarak
barisnya dirapatkan karena aslinya disediakan untuk aksara Dewanagari. Namanya diganti supaya tidak
dikira huruf aslinya. Huruf yang tidak ada di sini (mis. ★ dan ✕) diambil Android dari huruf bawaannya.
"""
import sys
from pathlib import Path

from fontTools import subset
from fontTools.ttLib import TTFont

HASIL = Path(__file__).parent.parent / 'app/src/main/assets/huruf'
SUMBER = {'isi': 'Mukta-Medium.ttf', 'tebal': 'Mukta-ExtraBold.ttf', 'judul': 'YatraOne-Regular.ttf'}
LATIN = [*range(0x20, 0x7F), *range(0xA0, 0x180), *range(0x2010, 0x2027), 0x2030, 0x2032, 0x2033, 0x2039, 0x203A, 0x20AC, 0x2212, 0x2248]


def buat(nama, asal):
    pilihan = subset.Options()
    pilihan.layout_features = ['kern', 'mark', 'ccmp', 'liga']
    pilihan.name_IDs = ['*']
    pilihan.hinting = False
    huruf = TTFont(asal)
    pemilih = subset.Subsetter(pilihan)
    pemilih.populate(unicodes=LATIN)
    pemilih.subset(huruf)
    huruf['head'].unitsPerEm = badan = 900
    naik, turun = round(badan * 0.95), round(badan * 0.27)
    h, o = huruf['hhea'], huruf['OS/2']
    h.ascent, h.descent, h.lineGap = naik, -turun, 0
    o.sTypoAscender, o.sTypoDescender, o.sTypoLineGap = naik, -turun, 0
    o.usWinAscent, o.usWinDescent = naik, turun
    for catatan in huruf['name'].names:
        if catatan.nameID in (1, 3, 4, 6, 16):
            catatan.string = f'Kedatuan{nama.capitalize()}'
    HASIL.mkdir(parents=True, exist_ok=True)
    huruf.save(HASIL / f'{nama}.ttf')
    print(nama, (HASIL / f'{nama}.ttf').stat().st_size, 'bita')


if __name__ == '__main__':
    if len(sys.argv) != 2:
        sys.exit(__doc__)
    for nama, berkas in SUMBER.items():
        buat(nama, Path(sys.argv[1]) / berkas)
