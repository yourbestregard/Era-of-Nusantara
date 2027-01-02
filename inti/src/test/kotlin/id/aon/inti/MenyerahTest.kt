package id.aon.inti

import id.aon.inti.jaringan.Perintah
import id.aon.inti.jaringan.jalankan
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class MenyerahTest {
    private val jawa = listOf("mataram", "pajajaran", "majapahit")

    private fun permainan(
        kode: List<String> = jawa, saya: Int = 0,
    ) = Permainan(
        Nusantara.buat(),
        Susunan(kode.mapIndexed { i, k -> Peserta(k, Kendali.MANUSIA, Kesulitan.SEDANG, 0) }, saya),
    )

    private fun Permainan.suruh(nomor: Int, jenis: Perintah.Jenis, vararg angka: Int) =
        Perintah(jenis, emptyList(), *angka).jalankan(this, nomor)

    @Test fun menyerahMenjadikanKalah() {
        val p = permainan()
        p.suruh(0, Perintah.Jenis.MENYERAH)
        assertTrue(p.kalah(0))
        assertTrue(!p.kalah(1) && !p.kalah(2))
    }

    @Test fun menyerahSekaliSaja() {
        val p = permainan()
        p.suruh(0, Perintah.Jenis.MENYERAH)
        p.suruh(0, Perintah.Jenis.MENYERAH)
        assertTrue(p.kalah(0))
    }

    @Test fun yangSudahRuntuhTidakBisaMenyerah() {
        val p = permainan()
        // Kerajaan 1 sudah runtuh.
        p.suruh(1, Perintah.Jenis.MENYERAH)
        assertTrue(p.kalah(1))
        // Perintah menyerah untuk yang sudah kalah tidak mengubah hasil.
        p.suruh(1, Perintah.Jenis.MENYERAH)
        assertTrue(p.kalah(1))
        // Yang masih berdiri dianggap hidup; menyerahnya satu tidak langsung menyudahi bila masih ada lawan.
        assertFalse(p.kalah(0))
    }

    @Test fun menyerahMenyisakanPemenangDiAkher() {
        val p = permainan(jawa, saya = 1)
        p.suruh(0, Perintah.Jenis.MENYERAH)
        p.suruh(2, Perintah.Jenis.MENYERAH)
        p.suruh(1, Perintah.Jenis.MENYERAH)
        // Semua kalah, tidak ada yang menang: hasil null.
        assertTrue(p.kalah(0) && p.kalah(1) && p.kalah(2))
        assertEquals(null, p.hasil)
    }

    @Test fun menyerahMengakhiriPermainanJikaSisaSudahSatu() {
        val p = permainan(jawa, saya = 0)
        p.suruh(1, Perintah.Jenis.MENYERAH)
        p.suruh(2, Perintah.Jenis.MENYERAH)
        // Kerajaan 0 masih berdiri dan tidak ada lawan lagi: menang, hasil terisi.
        assertTrue(!p.kalah(0))
        assertTrue(p.hasil != null)
        assertTrue(p.menang(0))
    }
}
