package id.aon.inti

import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TentangTest {
    private fun baca(nama: String) = listOf(File(nama), File("../$nama")).firstOrNull { it.exists() }?.readText()

    /** Nama di bawah ikon HP ditulis terpisah di sumber daya Android, jadi mudah tertinggal. */
    @Test
    fun namaDiHpSamaDenganDiGame() {
        val isi = baca("app/src/main/res/values/strings.xml") ?: return
        assertEquals(Tentang.NAMA, Regex("""name="app_name">([^<]*)<""").find(isi)?.groupValues?.get(1))
    }

    /** Nama lain berarti aplikasi lain di HP: pembaruan tidak menimpa, dan permainan tersimpan tertinggal. */
    @Test
    fun pengenalAplikasiTetap() {
        val isi = baca("app/build.gradle.kts") ?: return
        assertEquals("id.kedatuan.game", Regex("""applicationId = "([^"]*)"""").find(isi)?.groupValues?.get(1))
    }

    /** Build 293 ke bawah aplikasi yang berbeda; tombol pembaruannya harus terus menyebutkannya. */
    @Test
    fun aplikasiLamaDiberiTahuPindah() {
        val alur = baca(".github/workflows/apk.yml") ?: return
        val awal = Regex("""grep -m1 '\^([^']*)'""").find(alur)!!.groupValues[1]
        assertTrue(baca("app/src/main/assets/catatan_rilis.txt")!!.lines().any { it.startsWith(awal) }, "catatan rilis tanpa: $awal")
    }

    /** README dan situs menceritakan asal-usul yang sama dengan di dalam game. */
    @Test
    fun asalUsulSamaDiReadmeDanSitus() {
        fun polos(s: String) = s.replace(Regex("<[^>]*>"), "").replace(Regex("""\[([^\]]*)]\([^)]*\)"""), "$1")
            .replace("**", "").replace(Regex("""\s+"""), " ")
        for (nama in listOf("README.md", "situs/index.html")) {
            val isi = baca(nama) ?: continue
            for (kalimat in Tentang.asalUsul) assertTrue(kalimat in polos(isi), "$nama: $kalimat")
            assertTrue(Tentang.ASAL in isi, "$nama tidak menautkan game asalnya")
        }
    }
}
