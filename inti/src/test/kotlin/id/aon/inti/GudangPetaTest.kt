package id.aon.inti

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GudangPetaTest {
    private fun sementara(uji: (File, GudangPeta) -> Unit) {
        val f = File.createTempFile("gudang", "").also { it.delete() }
        try { uji(f, GudangPeta(f)) } finally { f.deleteRecursively() }
    }

    private fun peta(benih: Int) = PembangkitPeta.buat(GayaPeta.PADANG, 96, 2, benih).jadi(judul = "Peta $benih", pembuat = "Az")

    @Test fun `buatan sendiri disimpan, ditimpa, dan dihapus`() = sementara { f, g ->
        assertTrue(g.milik().isEmpty())
        val a = g.simpan(peta(1))
        val b = g.simpan(peta(2))
        assertNotEquals(a.kode, b.kode)
        assertTrue(a.lokal)
        g.simpan(peta(3).dengan(kode = a.kode), terkirim = "abc")
        val lagi = GudangPeta(f)
        assertEquals(2, lagi.milik().size)
        assertEquals("Peta 3" to "abc", lagi.milik(a.kode)!!.let { it.peta.judul to it.terkirim })
        assertNull(lagi.milik(b.kode)!!.terkirim)
        assertEquals(peta(3).isi, lagi.cari(a.kode)!!.isi)
        lagi.hapus(a.kode)
        assertNull(lagi.cari(a.kode))
    }

    @Test fun `unduhan diingat dan peta bawaan selalu ada`() = sementara { _, g ->
        g.ingat(peta(4).dengan(kode = "k4"))
        assertEquals("Peta 4", g.cari("k4")!!.judul)
        assertEquals(listOf("k4"), g.unduhan().map { it.kode })
        assertEquals("Claude", g.cari("bawaan-duel")!!.pembuat)
        assertNull(g.cari("bawaan-entah"))
        assertNull(g.cari("../buatanku/x"))
    }

    @Test fun `berkas rusak dilewati dan draf bisa dibuang`() = sementara { f, g ->
        val a = g.simpan(peta(1))
        File(f, "buatanku/${a.kode}.peta").writeText("rusak")
        assertTrue(g.milik().isEmpty())
        g.draf = Rancangan(96, 96).jadi(judul = "Belum jadi")
        assertEquals("Belum jadi", g.draf!!.judul)
        g.draf = null
        assertNull(g.draf)
    }
}
