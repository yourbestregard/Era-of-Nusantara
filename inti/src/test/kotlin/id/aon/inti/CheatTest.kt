package id.aon.inti

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class CheatTest {
    @Test fun sumberTakTerbatasTidakMemotongStok() {
        val p = Permainan(Sumatera.buat(), modalKayu = 0, modalMakanan = 0)
        p.sumberTakTerbatas = true
        assertEquals(Permainan.STOK_CHEAT, p.stok(Sumber.EMAS))
        assertTrue(p.latih(p.candi))
        p.sumberTakTerbatas = false
        assertEquals(0, p.stok(Sumber.MAKANAN))
        assertEquals(0, p.stok(Sumber.EMAS))
    }

    @Test fun bangunGratis() {
        val p = Permainan(Sumatera.buat(), modalKayu = 0)
        p.pilihSemua()
        assertTrue(p.alasanTidakBisaBangun(JenisBangunan.BARAK) != null)
        p.bangunGratis = true
        assertEquals(null, p.alasanTidakBisaBangun(JenisBangunan.BARAK))
        val c = p.candi
        val b = (3..14).firstNotNullOf { r -> p.bangun(JenisBangunan.BARAK, c.x, c.y + r) }
        assertTrue(!b.selesai)
        assertEquals(0, p.stok(Sumber.KAYU))
        assertEquals(0, p.stok(Sumber.BATU))
    }

    /** Dua kerajaan yang bermusuhan di peta sungguhan, dengan semua pilihan menyala. */
    private fun berdua(aturan: Aturan = Aturan(), vararg cheat: Cheat) = Permainan(
        Nusantara.buat(), Susunan(listOf("sriwijaya", "melayu").map { Peserta(it, Kendali.MANUSIA) }, aturan = aturan),
    ).also { p -> for (c in cheat) p.aturCheat(c, true) }

    /** Letakkan [jenis] di dekat candi, dikerjakan semua warga. */
    private fun Permainan.letakkan(jenis: JenisBangunan): Bangunan {
        pilihSemua()
        val (x, y) = letakTerdekat(jenis, candi.x, candi.y + 4)!!
        return bangun(jenis, x, y)!!
    }

    private fun Permainan.taruh(jenis: JenisUnit, x: Float, y: Float, nomor: Int) =
        Warga(x, y, jenis, nomor).also { tambah(it); it.posX = x; it.posY = y }

    @Test fun bangunInstanTanpaMenyuruhWarga() {
        val p = Permainan(Sumatera.buat())
        p.bangunGratis = true
        // Yang sudah telanjur dibangun ikut langsung jadi begitu cheatnya dinyalakan.
        val lama = p.letakkan(JenisBangunan.LUMBUNG)
        p.perbarui(0.1f)
        assertTrue(!lama.selesai && p.warga.all { it.proyek === lama })
        p.aturCheat(Cheat.BANGUN, true)
        p.perbarui(0.1f)
        assertTrue(lama.selesai && p.warga.none { it.proyek != null || it.membangun })
        // Rumah berdiri pada langkah berikutnya, warganya tetap di tempat, dan daya tampungnya langsung bertambah.
        val muat = p.kapasitas
        val rumah = p.letakkan(JenisBangunan.RUMAH)
        assertTrue(p.warga.none { it.proyek != null })
        p.perbarui(0.1f)
        assertTrue(rumah.selesai && !p.peta.bisaDilalui(rumah.x, rumah.y))
        assertEquals(muat + Permainan.PER_RUMAH, p.kapasitas)
        assertEquals(1, p.kejadian.count { it.bunyi == Bunyi.BANGUNAN_SELESAI })
        // Ladang langsung digarap, dan kandangnya langsung berpagar dan berisi.
        val kandang = p.letakkan(JenisBangunan.PETERNAKAN)
        p.perbarui(0.1f)
        assertTrue(kandang.selesai && p.warga.any { it.ladang === kandang })
        repeat(300) { p.perbarui(0.1f) }
        assertTrue(kandang.kawanan != null && kandang.isi < kandang.jenis.isi)
        p.aturCheat(Cheat.BANGUN, false)
        val biasa = p.letakkan(JenisBangunan.RUMAH)
        p.perbarui(0.1f)
        assertTrue(!biasa.selesai)
    }

    @Test fun pagarInstanLangsungMenutupJalan() {
        val p = Permainan(Sumatera.buat())
        p.bangunGratis = true
        p.aturCheat(Cheat.BANGUN, true)
        p.pilihSemua()
        val r = (4..14).firstNotNullOf { d -> p.rencanaPagar(JenisBangunan.PAGAR, p.candi.x - 3, p.candi.y + d, p.candi.x + 3, p.candi.y + d).takeIf { it.ruas.size >= 5 } }
        assertTrue(p.bangunPagar(r))
        p.perbarui(0.1f)
        val pagar = p.bangunan.filter { it.jenis.dinding }
        assertEquals(r.ruas.size, pagar.size)
        assertTrue(pagar.all { it.selesai && (it.jenis.gerbang || !p.peta.bisaDilalui(it.x, it.y)) })
        assertEquals(1, p.kejadian.count { it.bunyi == Bunyi.BANGUNAN_SELESAI })
        assertTrue(p.warga.none { it.proyek != null })
    }

    @Test fun latihInstanSampaiBatasPenduduk() {
        val p = Permainan(Sumatera.buat(), pilihan = 0)
        p.sumberTakTerbatas = true
        p.aturCheat(Cheat.LATIH, true)
        val awal = p.penduduknya
        assertTrue(p.latih(p.candi) && p.latih(p.candi))
        p.perbarui(0.1f)
        p.perbarui(0.1f)
        assertEquals(awal + 2, p.penduduknya)
        assertEquals(0, p.candi.antrean)
        // Rumahnya penuh; batas yang dilonggarkan menerima lagi.
        while (p.latih(p.candi)) p.perbarui(0.1f)
        assertEquals("Penduduk penuh, bangun rumah", p.alasanTidakBisaLatih(p.candi))
        p.aturCheat(Cheat.PENDUDUK, true)
        assertEquals(Permainan.KAPASITAS_CHEAT, p.kapasitas)
        repeat(30) { p.latih(p.candi); p.perbarui(0.1f) }
        assertTrue(p.penduduknya > 35, "${p.penduduknya}")
        // Lawannya tidak ikut.
        assertTrue(p.kapasitas(1) < Permainan.KAPASITAS_MAKS)
    }

    @Test fun zamanDanTempaanInstan() {
        val p = Permainan(Sumatera.buat())
        for (c in listOf(Cheat.SUMBER, Cheat.GRATIS, Cheat.BANGUN, Cheat.RISET)) p.aturCheat(c, true)
        assertTrue(p.naikZaman())
        p.perbarui(0.1f)
        assertEquals(Zaman.KEDATUAN, p.zaman)
        p.letakkan(JenisBangunan.BENGKEL)
        p.perbarui(0.1f)
        assertTrue(p.tempa(Ilmu.BILAH))
        p.perbarui(0.1f)
        assertEquals(1, p.tingkatIlmu(Ilmu.BILAH))
        assertEquals(null, p.tempa)
        assertTrue(p.naikZaman())
        p.perbarui(0.1f)
        assertEquals(Zaman.KEMAHARAJAAN, p.zaman)
    }

    @Test fun petaTerbukaHanyaUntukPemain() {
        val p = berdua()
        p.perbarui(0.1f)
        assertTrue(p.musuh.none { p.tampak(it) } && p.bangunanMusuh.none { p.tampak(it) })
        p.aturCheat(Cheat.PETA, true)
        assertTrue(p.musuh.all { p.tampak(it) } && p.bangunanMusuh.all { p.tampak(it) } && p.dikenal(1f, 1f))
        assertTrue(p.warga.none { p.tampak(it, 1) } && !p.tanpaKabut(1))
        // Dimatikan lagi: yang belum pernah didatangi kembali gelap.
        p.aturCheat(Cheat.PETA, false)
        assertTrue(p.musuh.none { p.tampak(it) } && !p.dikenal(1f, 1f))
    }

    @Test fun kebalTidakTerlukaDanTidakTersihir() {
        val p = berdua(cheat = arrayOf(Cheat.KEBAL))
        val (x, y) = p.candi.x + 0.5f to p.candi.y + 3.5f
        val milikku = p.taruh(JenisUnit.PRAJURIT, x, y, 0)
        val lawan = p.taruh(JenisUnit.PRAJURIT, x + 1f, y, 1)
        val dukun = p.taruh(JenisUnit.DUKUN, x + 3f, y, 1)
        assertTrue(!p.sihir.bisa(dukun, milikku))
        dukun.nyawa = 0
        repeat(50) { p.lukaiUntukUji(milikku, lawan) }
        repeat(50) { p.gempur(p.candi, lawan) }
        p.lukaiOlehTuah(milikku, 500f, 1)
        p.gempurOlehTuah(p.candi, 500f, 1)
        assertEquals(milikku.nyawaPenuh, milikku.nyawa)
        assertEquals(p.candi.nyawaPenuh, p.candi.nyawa)
        // Lawannya tetap bisa dikalahkan.
        repeat(50) { if (lawan.nyawa > 0) p.lukaiUntukUji(lawan, milikku) }
        assertTrue(lawan.nyawa <= 0)
        p.aturCheat(Cheat.KEBAL, false)
        p.gempur(p.candi, p.taruh(JenisUnit.PRAJURIT, x + 1f, y, 1))
        assertTrue(p.candi.nyawa < p.candi.nyawaPenuh)
    }

    @Test fun tuahBisaDilepasBerkaliKali() {
        val p = berdua(cheat = arrayOf(Cheat.TUAH))
        p.perbarui(0.1f)
        assertEquals(null, p.sisaTuah())
        p.pihak[0].zaman = Zaman.KEMAHARAJAAN
        repeat(2) {
            p.perbarui(0.1f)
            assertEquals(null, p.alasanTidakBisaTuah())
            assertTrue(p.kesaktian.lepaskan(p.pihak[0], p.candi.x, p.candi.y + 5))
        }
    }

    @Test fun pulihkanSemuaTanpaMenghidupkanYangGugur() {
        val p = Permainan(Sumatera.buat())
        val (a, b) = p.warga
        a.nyawa = 1
        a.racun = 5f
        b.nyawa = 0
        p.candi.nyawa = 10
        val lawan = p.musuh.first().also { it.nyawa = 1 }
        assertEquals(2, p.pulihkanSemua())
        assertEquals(a.nyawaPenuh, a.nyawa)
        assertEquals(0f, a.racun)
        assertEquals(0, b.nyawa)
        assertEquals(p.candi.nyawaPenuh, p.candi.nyawa)
        assertEquals(1, lawan.nyawa)
        assertEquals(0, p.pulihkanSemua())
    }

    @Test fun hanyaYangBergunaDitawarkan() {
        assertEquals(Cheat.values().toList(), berdua().cheatTersedia)
        assertEquals(Cheat.values().toList() - Cheat.PETA - Cheat.TUAH, berdua(Aturan.POLOS).cheatTersedia)
    }

    @Test fun cheatTersimpan() {
        for (c in Cheat.values()) {
            val p = Permainan(Sumatera.buat())
            p.aturCheat(c, true)
            val q = Permainan(Sumatera.buat())
            assertTrue(q.pulihkan(p.simpan()))
            assertEquals(listOf(c), Cheat.values().filter(q::cheat))
            assertEquals(p.cap(), q.cap())
            q.aturCheat(c, false)
            assertTrue(Cheat.values().none(q::cheat))
        }
    }
}
