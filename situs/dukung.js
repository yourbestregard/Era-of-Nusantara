(function () {
  "use strict";

  // Tombol salin di dukung.html dan support.html. Tulisannya ada di halamannya masing-masing.
  const nomor = document.getElementById("nomorRekening");
  const tombol = document.getElementById("salinRekening");
  const kabar = document.getElementById("kabarSalin");
  const semula = tombol.textContent;
  let pewaktu = 0;

  function kabari(teks) {
    tombol.textContent = teks;
    kabar.textContent = teks;
    clearTimeout(pewaktu);
    pewaktu = setTimeout(() => {
      tombol.textContent = semula;
      kabar.textContent = "";
    }, 2500);
  }

  if (!navigator.clipboard) return; // tanpa izin menyalin, nomornya tetap bisa dipilih sendiri
  tombol.hidden = false;
  tombol.addEventListener("click", () => {
    navigator.clipboard
      .writeText(nomor.textContent.trim())
      .then(() => kabari(tombol.dataset.tersalin))
      .catch(() => kabari(tombol.dataset.gagal));
  });
})();
