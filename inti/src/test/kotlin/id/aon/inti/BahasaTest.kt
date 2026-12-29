package id.aon.inti

import id.aon.inti.jaringan.PesanServer
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

/** Setiap tulisan untuk pemain tersedia dalam kedua bahasa, dan bahasanya tidak memengaruhi permainan. */
class BahasaTest {
    private fun <T> inggris(kerja: () -> T): T {
        Bahasa.kini = Bahasa.INGGRIS
        return try { kerja() } finally { Bahasa.kini = Bahasa.INDONESIA }
    }

    private fun berkas(nama: String) = listOf(File(nama), File("../$nama")).firstOrNull { it.exists() }
    private fun kode(nama: String) = berkas(nama)?.walk()?.filter { it.extension == "kt" }?.sortedBy { it.path }?.toList().orEmpty()

    // ---------- membaca kode ----------

    /** Satu teks di kode, dari [awal] sampai [akhir] beserta tanda kutipnya; [polos] = tanpa isi `${}` dan `$nama`. */
    private class Teks(val awal: Int, val akhir: Int, val polos: String)

    /** Semua teks di kode Kotlin [s], termasuk yang ada di dalam `${}` teks lain. */
    private fun teks(s: String): List<Teks> {
        val hasil = mutableListOf<Teks>()
        fun petik(i: Int): Int {
            val polos = StringBuilder()
            var j = i + 1
            while (s[j] != '"') when {
                s[j] == '\\' -> { polos.append(' '); j += 2 }
                s.startsWith("\${", j) -> {
                    var dalam = 1
                    j += 2
                    while (dalam > 0) when (s[j]) {
                        '"' -> j = petik(j)
                        '\'' -> j = s.indexOf('\'', j + if (s[j + 1] == '\\') 3 else 2) + 1
                        else -> { if (s[j] == '{') dalam++ else if (s[j] == '}') dalam--; j++ }
                    }
                    polos.append('X')
                }
                s[j] == '$' && s[j + 1].isLetter() -> { j++; while (s[j].isLetterOrDigit() || s[j] == '_') j++; polos.append('X') }
                else -> polos.append(s[j++])
            }
            hasil.add(Teks(i, j + 1, polos.toString()))
            return j + 1
        }
        var i = 0
        while (i < s.length) i = when {
            s.startsWith("//", i) -> s.indexOf('\n', i).let { if (it < 0) s.length else it }
            s.startsWith("/*", i) -> s.indexOf("*/", i) + 2
            s.startsWith("\"\"\"", i) -> s.indexOf("\"\"\"", i + 3) + 3
            s[i] == '\'' -> s.indexOf('\'', i + if (s[i + 1] == '\\') 3 else 2) + 1
            s[i] == '"' -> petik(i)
            else -> i + 1
        }
        return hasil.sortedBy { it.awal }
    }

    private fun kata(s: String) = Regex("[A-Za-z]+").findAll(s).map { it.value.lowercase() }.toList()

    /** Teks berbahasa Indonesia di [f] yang tidak punya pasangan Inggris, lalu terjemahan yang masih bercampur. */
    private fun periksa(f: File): Pair<List<String>, List<String>> {
        val s = f.readText()
        val semua = teks(s)
        val mulai = semua.associateBy { it.awal }
        val berpasangan = mutableSetOf<Teks>()
        val campur = mutableListOf<String>()
        fun lompat(i: Int): Int { var j = i; while (j < s.length && s[j].isWhitespace()) j++; return j }
        for (t in semua) {
            val sesudah = lompat(t.akhir)
            val kedua = when {
                s.startsWith("en \"", sesudah) -> sesudah + 3
                s.startsWith(",", sesudah) && s.substring(0, t.awal).trimEnd().endsWith("dwi(") -> lompat(sesudah + 1)
                else -> continue
            }
            val pasangan = mulai[kedua] ?: continue
            berpasangan.add(t)
            berpasangan.add(pasangan)
            if (kata(NAMA.fold(pasangan.polos) { p, n -> p.replace(n, "") }).any { it in INDONESIA }) campur.add("${f.name}: ${pasangan.polos}")
        }
        val sendiri = semua.filter { t ->
            val baris = s.substring(s.lastIndexOf('\n', t.awal) + 1, t.awal)
            t !in berpasangan && kata(t.polos).any { it in INDONESIA } &&
                // Satu kata berhuruf kecil adalah kode atau nama berkas.
                (' ' in t.polos.trim() || t.polos.first().isUpperCase()) &&
                // Bagian dari pasangan yang membungkusnya, atau pesan untuk pengembang.
                berpasangan.none { it.awal < t.awal && t.akhir < it.akhir } && BUKAN_UNTUK_PEMAIN.none { it in baris }
        }
        return sendiri.map { "${f.name}: ${it.polos}" } to campur
    }

    @Test fun semuaTulisanBerpasangan() {
        val berkas = kode("inti/src/main/kotlin") + kode("app/src/main/kotlin")
        if (berkas.isEmpty()) return
        val hasil = berkas.filter { it.name != "PesanServer.kt" }.map(::periksa)
        val sendiri = hasil.flatMap { it.first }
        val campur = hasil.flatMap { it.second }
        assertTrue(sendiri.isEmpty(), "Belum ditulis dengan dwi() atau en:\n" + sendiri.joinToString("\n"))
        assertTrue(campur.isEmpty(), "Terjemahan Inggrisnya masih memuat kata Indonesia:\n" + campur.joinToString("\n"))
    }

    @Test fun pemindaiMenemukanYangTertinggal() {
        val f = File.createTempFile("contoh", ".kt")
        f.writeText("""val a = "Kayu untuk rumah"; val b = dwi("Kayu untuk ${'$'}{x("ini")}", "Kayu untuk ini"); val c = "Batu dan kayu" en "Stone and wood"""")
        val (sendiri, campur) = periksa(f)
        f.delete()
        assertEquals(1, sendiri.size, "$sendiri")
        assertEquals(1, campur.size, "$campur")
    }

    // ---------- isi permainan ----------

    private fun isiPermainan(): List<String> = Panduan.bab.flatMap { b -> listOf(b.judul, b.ringkas) + b.butir.flatMap { listOf(it.judul) + it.isi } } +
        Cheat.values().flatMap { listOf(it.nama, it.arti) } + Pilihan.values().flatMap { listOf(it.nama, it.arti) } +
        Kesulitan.values().map { it.nama } + Musim.values().flatMap { listOf(it.nama, it.pengaruh) } + Sumber.values().map { it.nama } +
        DaftarKerajaan.semua.flatMap { listOf(it.pulau, it.masa, it.sejarah) } + Tuah.semua.flatMap { listOf(it.kisah, it.jenis.nama, it.jenis.arti) } +
        Penolakan.values().map { it.teks } + AlasanDiam.values().map { it.teks } + Tentang.asalUsul

    @Test fun isiPermainanBerganti() {
        val asli = isiPermainan()
        val terjemahan = inggris { isiPermainan() }
        assertEquals(asli.size, terjemahan.size)
        for ((a, b) in asli zip terjemahan) if (kata(a).any { it in INDONESIA }) assertNotEquals(a, b)
        assertEquals(asli, isiPermainan(), "kembali ke bahasa Indonesia")
        assertTrue("3,500 health" in terjemahan.joinToString("\n") && "A day lasts 2.5 minutes" in terjemahan.joinToString("\n"))
    }

    /** Batas yang sama dengan PanduanTest: kartu dan panduannya tetap muat dalam bahasa Inggris. */
    @Test fun kalimatInggrisJugaPendek() = inggris {
        assertEquals(Panduan.bab.size, Panduan.bab.map { it.judul }.toSet().size)
        for (b in Panduan.bab) for (u in b.butir) for (k in u.isi) assertTrue(k.isNotBlank() && k.length <= 240, "Terlalu panjang: $k")
        for (l in Langkah.values()) for (k in DaftarKerajaan.semua) assertTrue(l.petunjuk(k.pusat).length <= 135, "Terlalu panjang: ${l.petunjuk(k.pusat)}")
    }

    @Test fun jamakInggris() = inggris {
        assertEquals(listOf("1 villager", "3 villagers", "2 swordsmen", "2 enemies"), listOf(jamak(1, "villager"), jamak(3, "villager"), jamak(2, "swordsman"), jamak(2, "enemy")))
        assertEquals(listOf("4 spearmen", "2 deer", "5 pepadu", "2 jongs"), listOf(JenisUnit.PRAJURIT.sebanyak(4), JenisUnit.RUSA.sebanyak(2), JenisUnit.PEPADU.sebanyak(5), JenisUnit.JUNG.sebanyak(2)))
    }

    // ---------- main bersama dan simpanan ----------

    /** HP yang berbeda bahasa harus menghitung permainan yang sama persis, dan simpanannya bisa dibuka di keduanya. */
    @Test fun bahasaTidakMemengaruhiPermainan() {
        fun main(): Pair<Long, List<Byte>> {
            val susunan = Susunan(
                listOf(Peserta("majapahit", Kendali.KOMPUTER, Kesulitan.SULIT, titik = 0), Peserta("bali", Kendali.KOMPUTER, Kesulitan.SULIT, titik = 1)),
                petaBuatan = PetaBawaan.semua.first(),
            )
            val p = Permainan(susunan.buatPeta(), susunan)
            repeat(4000) { p.perbarui(0.1f) }
            return p.cap() to Simpanan.tulis(floatArrayOf(1f, 2f, 40f), p).toList()
        }
        val (capAsli, simpananAsli) = main()
        val (cap, simpanan) = inggris { main() }
        assertEquals(capAsli, cap)
        assertEquals(simpananAsli, simpanan)
    }

    // ---------- pesan server ----------

    /** Kalimat baru di server yang belum diterjemahkan akan tampil berbahasa Indonesia. */
    @Test fun pesanServerDiterjemahkan() {
        val js = listOf("ruang.js", "index.js", "peta.js").mapNotNull { berkas("server/nusantara/$it") }
        val kalimat = js.flatMap { f ->
            f.readLines().map { it.substringBefore("// ") }.flatMap { l -> Regex("'([^'\n]*)'|`([^`]*)`").findAll(l).map { it.groupValues[1] + it.groupValues[2] } }
        }.filter { ' ' in it && !it.first().isLowerCase() && kata(it.replace(Regex("""\$\{[^}]*}"""), "")).any { k -> k in INDONESIA } }
        if (js.isNotEmpty()) assertTrue(kalimat.size > 40, "hanya ${kalimat.size} kalimat ditemukan")
        inggris {
            val belum = kalimat.map { it.replace(Regex("""\$\{[^}]*}"""), "7") }.filter { PesanServer.terjemah(it) == it }
            assertTrue(belum.isEmpty(), "Belum ada di PesanServer:\n" + belum.joinToString("\n"))
            assertEquals("Not enough berry bushes near starting point 3", PesanServer.terjemah("Kurang semak makanan di dekat titik muncul 3"))
            assertEquals("Budi joined as a player", PesanServer.terjemah("Budi masuk sebagai pemain"))
            assertEquals("kata yang tidak dikenal", PesanServer.terjemah("kata yang tidak dikenal"))
        }
        assertEquals("Budi masuk sebagai pemain", PesanServer.terjemah("Budi masuk sebagai pemain"))
    }

    // ---------- catatan rilis ----------

    /** Sejak bahasa Inggris ada, tiap baris baru di catatan rilis ditulis juga dalam bahasa Inggris. */
    @Test fun catatanRilisDuaBahasa() {
        fun butir(nama: String) = berkas("app/src/main/assets/$nama")?.readLines()?.filter { it.startsWith("- ") }
        val asli = butir("catatan_rilis.txt") ?: return
        val terjemahan = butir("catatan_rilis_en.txt")!!
        val baru = asli.takeWhile { !it.startsWith("- Semua orang dan hewan kini digambar tanpa wajah") }
        assertEquals(baru.size, terjemahan.size, "tambahkan baris yang sama di catatan_rilis_en.txt")
        assertTrue(terjemahan.none { b -> kata(b).any { it in INDONESIA } })
    }

    private companion object {
        /** Kata yang sering dipakai dalam bahasa Indonesia dan tidak ada dalam bahasa Inggris. */
        val INDONESIA = ("yang dan atau untuk dengan tidak kamu kami kita ini itu sudah belum bisa perlu dari pada akan lebih orang lawan warga pasukan bangunan " +
            "kayu makanan emas batu pilih ketuk tekan kerajaan peta permainan zaman musim kota rumah kapal tiap sedang masih hanya semua satu dua " +
            "tim titik kosong siap menunggu selesai kembali tutup buka simpan hapus kirim oleh nama judul pemain penonton tuahnya candi lumbung barak " +
            "detik menit petak nyawa daya tanpa bahan mulai batal ganti keluar masuk").split(" ").toSet()
        /** Nama tempat, dan kata yang sengaja diperkenalkan ke pembaca Inggris. */
        val NAMA = listOf("Telaga Batu", "Candi Agung", "called candi in Indonesian")
        /** Teks di baris seperti ini hanya dibaca pengembang, atau nama berkas. */
        val BUKAN_UNTUK_PEMAIN = listOf("error(", "Rusak(", "require(", "check(", "requireNotNull(", "IOException(", "@", "it != ", "gambar[")
    }
}
