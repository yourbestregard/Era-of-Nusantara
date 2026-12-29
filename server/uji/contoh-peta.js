'use strict';
// Peta kecil yang memenuhi standar minimum, untuk uji. [ubah] boleh mengubah petaknya: (x, y, huruf) => huruf.
const { deflateSync } = require('node:zlib');

const TITIK = [[20, 20], [75, 75]];

function contoh({ ubah = (x, y, h) => h, titik = TITIK, kampung = 'sawu,48,48', sisi = 96 } = {}) {
  let isi = '', lalu = '', banyak = 0;
  const tutup = () => { if (banyak) isi += (banyak > 1 ? banyak : '') + lalu; };
  for (let y = 0; y < sisi; y++) for (let x = 0; x < sisi; x++) {
    let h = 'D';
    for (const [tx, ty] of titik) {
      const [dx, dy] = [x - tx, y - ty];
      if (dy === 9 && Math.abs(dx) < 6) h = 'M';
      if (dy === -9 && Math.abs(dx) < 6) h = 'E';
      if (dx === 9 && Math.abs(dy) < 5) h = 'B';
      if (dx <= -9 && dx > -14 && Math.abs(dy) < 8) h = 'H';
    }
    h = ubah(x, y, h);
    if (h === lalu) banyak++;
    else { tutup(); lalu = h; banyak = 1; }
  }
  tutup();
  const teks = `1;${sisi};${sisi};${titik.map((t) => t.join(',')).join(' ')};${kampung};${isi}`;
  return deflateSync(Buffer.from(teks, 'latin1')).toString('base64');
}

module.exports = { contoh };
