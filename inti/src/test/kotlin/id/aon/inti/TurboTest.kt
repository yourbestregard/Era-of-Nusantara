package id.aon.inti

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TurboTest {
    private fun permainan(turbo: Boolean) = Permainan(
        Sumatera.buat(),
        Susunan(listOf(Peserta("sriwijaya", Kendali.MANUSIA), Peserta("melayu", Kendali.PENJAGA)), 0, aturan = Aturan().dengan(Pilihan.TURBO, turbo)),
    )

    private fun maju(p: Permainan, detik: Int) = repeat(detik * 10) { p.perbarui(0.1f) }

    @Test fun pilihanTurboMenyala() {
        assertTrue(permainan(true).turbo)
        assertTrue(!permainan(false).turbo)
        assertEquals(2f, permainan(true).kecepatanTurbo)
        assertEquals(1f, permainan(false).kecepatanTurbo)
    }

    @Test fun naikZamanDuaKaliLebihCepat() {
        val biasa = permainan(false)
        val cepat = permainan(true)
        for (p in listOf(biasa, cepat)) p.pihak[0].stok[Sumber.MAKANAN.ordinal] = 1000
        for (p in listOf(biasa, cepat)) p.pihak[0].stok[Sumber.EMAS.ordinal] = 500
        assertTrue(biasa.naikZaman() && cepat.naikZaman())
        // Kedatuan butuh 40 detik; Turbo selesai ~20 detik.
        maju(biasa, 21)
        maju(cepat, 21)
        assertEquals(Zaman.WANUA, biasa.zaman)
        assertEquals(Zaman.KEDATUAN, cepat.zaman)
        // Yang biasa belum, yang turbo sudah jauh di depan.
        assertTrue(biasa.kemajuanZaman < cepat.kemajuanZaman)
    }

    @Test fun bekerjaDuaKaliLebihCepat() {
        val biasa = permainan(false)
        val cepat = permainan(true)
        val wBiasa = biasa.warga.first()
        val wCepat = cepat.warga.first()
        maju(biasa, 2)
        maju(cepat, 2)
        // Per detik yang sama, lama kerja turbo mendekati dua kali.
        assertTrue(wCepat.lamaKerja > wBiasa.lamaKerja * 1.5f, "biasa=${wBiasa.lamaKerja} cepat=${wCepat.lamaKerja}")
    }

    @Test fun kerusakanSeranganTidakTurun() {
        val biasa = permainan(false)
        val cepat = permainan(true)
        val a = Warga(0f, 0f, JenisUnit.PRAJURIT, 0)
        val b = Warga(1f, 0f, JenisUnit.GAJAH, 0)
        // Kerusakan lewat Permainan.kerusakan tidak bergantung pada Turbo.
        assertEquals(biasa.kerusakan(a, b), cepat.kerusakan(a, b))
    }
}
