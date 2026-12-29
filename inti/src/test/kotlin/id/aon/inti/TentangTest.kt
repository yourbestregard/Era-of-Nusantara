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
        for (nama in listOf("README.md", "situs/index.html", "README.en.md", "situs/en.html")) {
            val isi = baca(nama) ?: continue
            for (kalimat in Tentang.ASAL_USUL.map { if ("en" in nama.split('.', '/')) it.inggris else it.indonesia }) assertTrue(kalimat in polos(isi), "$nama: $kalimat")
            assertTrue(Tentang.ASAL in isi, "$nama tidak menautkan game asalnya")
        }
    }

    /** Halaman Inggrisnya berisi bagian, kartu, dan tabel yang sama banyak; yang mengubah satu halaman harus mengubah pasangannya. */
    @Test
    fun halamanInggrisLengkap() {
        fun sama(asli: String, inggris: String, vararg pola: String) {
            val a = baca(asli) ?: return
            val b = baca(inggris)!!
            for (p in pola) assertEquals(Regex(p, RegexOption.MULTILINE).findAll(a).count(), Regex(p, RegexOption.MULTILINE).findAll(b).count(), "$asli dan $inggris berbeda: $p")
        }
        sama("README.md", "README.en.md", "^#+ ", "^\\| ", "^- ", "^\\d\\. ", "^> ", "<img ")
        sama("situs/index.html", "situs/en.html", "<section ", "<article ", "<li>", "<tr>", "<h[1-4]", "class=\"control-row\"", "<p>", "<img ")
        sama("situs/dukung.html", "situs/support.html", "<section ", "<li>", "<h[1-4]", "<dt ", "<p[ >]", "<strong>", "<img ")
    }

    /** Rekening yang salah berarti uang orang terkirim ke tempat lain: kedua halaman harus menulis bank, kode, nomor, dan nama yang sama. */
    @Test
    fun rekeningSamaDiKeduaHalaman() {
        fun rekening(nama: String) = baca(nama)?.let { isi -> Regex("""<dd [^>]*>([^<]*)</dd>""").findAll(isi).map { it.groupValues[1] }.toList() }
        val asli = rekening("situs/dukung.html") ?: return
        assertEquals(4, asli.size)
        assertEquals(asli, rekening("situs/support.html"))
        for (nama in listOf("situs/dukung.html", "situs/support.html")) for (isi in listOf(asli[0], asli[1], asli[3]))
            assertTrue("<strong>$isi</strong>" in baca(nama)!!, "$nama: langkahnya tidak menyebut $isi")
    }

    /** Tombol Sponsor di GitHub dan tautan di situs serta README menuju halaman yang memang ada. */
    @Test
    fun tombolSponsorMenujuHalamanDukungan() {
        val isi = baca(".github/FUNDING.yml") ?: return
        val alamat = "https://yourbestregard.github.io/Kedatuan/"
        val halaman = Regex("""custom: \["$alamat([^"]*)"]""").find(isi)!!.groupValues[1]
        assertTrue(baca("situs/$halaman") != null, "tidak ada situs/$halaman")
        for ((nama, tujuan) in listOf("README.md" to "${alamat}dukung.html", "README.en.md" to "${alamat}support.html", "situs/index.html" to "\"dukung.html\"", "situs/en.html" to "\"support.html\""))
            assertTrue(tujuan in baca(nama)!!, "$nama tidak menautkan $tujuan")
    }
}
