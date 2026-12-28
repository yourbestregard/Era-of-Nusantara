package id.aon.inti

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PersiapanTest {
    @Test fun `memainkan kerajaan lawan menukar tempatnya`() {
        val p = Persiapan("sriwijaya", mapOf("melayu" to Kesulitan.SULIT, "pasai" to Kesulitan.MUDAH))
        p.mainkan("melayu")
        assertEquals("melayu", p.saya)
        assertEquals(Kesulitan.SULIT, p.lawan["sriwijaya"])
        assertTrue(!("melayu" in p.lawan))
        p.mainkan("tidak ada")
        assertEquals("melayu", p.saya)
    }

    @Test fun `lawan baru memakai tingkat terakhir`() {
        val p = Persiapan()
        p.aturTingkat("melayu", Kesulitan.SULIT)
        p.tambahLawan("pasai")
        p.tambahLawan("sriwijaya") // kerajaan sendiri diabaikan
        assertEquals(mapOf("melayu" to Kesulitan.SULIT, "pasai" to Kesulitan.SULIT), p.lawan)
        p.aturSemuaTingkat(Kesulitan.MUDAH)
        assertTrue(p.lawan.values.all { it == Kesulitan.MUDAH })
    }

    @Test fun `pilihan cepat dan peringatannya`() {
        val p = Persiapan("majapahit", emptyMap())
        assertTrue("Sandbox" in p.peringatan()!!)
        p.tambahLawan("gowa")
        assertTrue("Jawa" in p.peringatan()!!)
        p.semuaSepulau()
        assertEquals(setOf("pajajaran", "mataram"), p.lawan.keys)
        assertEquals(null, p.peringatan())
        p.semuaKerajaan()
        assertEquals(DaftarKerajaan.semua.size - 1, p.lawan.size)
        assertTrue(p.peringatan() != null)
        assertEquals("majapahit", p.susunan().peserta[0].kerajaan)
        assertEquals(DaftarKerajaan.semua.size, p.susunan().peserta.size)
        p.tanpaLawan()
        assertEquals(1, p.susunan().peserta.size)
    }

    @Test fun `ditulis dan dibaca lagi`() {
        val p = Persiapan("gowa", mapOf("luwu" to Kesulitan.SANGAT_SULIT, "bali" to Kesulitan.SEDANG))
        val q = Persiapan.dari(p.tulis())
        assertEquals("gowa", q.saya)
        assertEquals(p.lawan, q.lawan)
        // Pilihan yang tidak pernah diubah mengikuti bawaannya, juga bila bawaannya kelak berubah.
        assertEquals(Aturan(), q.aturan)
        assertTrue("kabut" !in p.tulis())
        p.aturan = p.aturan.dengan(Pilihan.KABUT, false)
        assertEquals(p.aturan, Persiapan.dari(p.tulis()).aturan)
        assertEquals(p.lawan, Persiapan.dari(p.tulis()).lawan)
        assertEquals(p.aturan, p.susunan().aturan)
        assertEquals("sriwijaya", Persiapan.dari(null).saya)
        assertEquals("sriwijaya", Persiapan.dari("entah:3,,x").saya)
        assertEquals(0, Persiapan.dari("gowa,gowa:1,hilang:2,bali:99").lawan.size)
    }

    @Test fun `pulau yang tertulis sama dengan daratan di peta`() {
        val peta = Nusantara.buat()
        fun pulau(k: Kerajaan): Int {
            for (r in 0..12) for (dy in -r..r) for (dx in -r..r) {
                val p = (k.y.toInt() + dy) * peta.lebar + k.x.toInt() + dx
                if (peta.pulau(p) >= 0) return peta.pulau(p)
            }
            return -1
        }
        for (a in peta.kerajaan) for (b in peta.kerajaan) assertEquals(
            DaftarKerajaan.dari(a.kode)!!.pulau == DaftarKerajaan.dari(b.kode)!!.pulau, pulau(a) == pulau(b), "${a.nama} dan ${b.nama}",
        )
    }

    @Test fun `tim diatur, ditukar, dan diingat`() {
        val p = Persiapan("sriwijaya", mapOf("melayu" to Kesulitan.SULIT, "pasai" to Kesulitan.MUDAH, "bali" to Kesulitan.MUDAH))
        assertEquals(3, p.musuh.size)
        p.aturTim("gowa", 2) // tidak ikut bermain
        assertEquals(0, p.tim("gowa"))
        p.duaTim()
        assertEquals(listOf(1, 2, 1, 2), listOf("sriwijaya", "melayu", "pasai", "bali").map(p::tim))
        assertEquals(listOf("melayu", "bali"), p.musuh)
        assertEquals(listOf(1, 2, 1, 2), p.susunan().peserta.map { it.tim })
        // Berganti kerajaan tidak mengganti tim sendiri; yang digantikan mengambil tim lawannya.
        p.mainkan("melayu")
        assertEquals(1, p.tim("melayu")); assertEquals(2, p.tim("sriwijaya"))
        p.mainkan("gowa")
        assertEquals(1, p.tim("gowa")); assertEquals(0, p.tim("melayu"))
        val q = Persiapan.dari(p.tulis())
        assertEquals(p.susunan().peserta, q.susunan().peserta)
        p.lawanBersatu()
        assertEquals(0, p.tim("gowa"))
        assertTrue(p.lawan.keys.all { p.tim(it) == 1 })
        p.buangLawan("bali"); p.tambahLawan("bali")
        assertEquals(0, p.tim("bali"))
        p.semuaNetral()
        assertTrue("@" !in p.tulis())
        // Tim yang rusak di catatan HP diabaikan.
        assertEquals(0, Persiapan.dari("gowa,luwu:1,@luwu:99,@gowa:x").tim("luwu"))
    }

    @Test fun `peringatan hanya menghitung yang bermusuhan`() {
        val p = Persiapan("majapahit", mapOf("mataram" to Kesulitan.MUDAH, "gowa" to Kesulitan.MUDAH))
        p.aturTim("majapahit", 1); p.aturTim("mataram", 1)
        assertTrue("Jawa" in p.peringatan()!!)
        p.aturTim("gowa", 1)
        assertTrue("setim" in p.peringatan()!!)
    }
}
