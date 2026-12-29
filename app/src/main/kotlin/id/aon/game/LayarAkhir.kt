package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import id.aon.inti.Gelar
import id.aon.inti.Permainan
import id.aon.inti.dwi
import id.aon.inti.lamaMain
import id.aon.inti.menang
import id.aon.inti.tim
import kotlin.math.ceil

/**
 * Layar sesudah permainan berakhir: hasilnya, gelar pemain, grafik kekuatan tiap kerajaan dari awal
 * sampai akhir, dan apa saja yang dikerjakan masing-masing. Satu kolom saat tegak, dua kolom saat mendatar.
 */
class LayarAkhir(private val lukis: Lukis, private val hud: Hud, private val permainan: Permainan, private val dp: Float) {
    /** [tekanan] = kerajaan yang ditonjolkan: milik pemain, atau pemenangnya bagi penonton. */
    class Isi(
        val judul: String, val warnaJudul: Int, val kabar: String, val sebab: String,
        val tekanan: Int, val penonton: Boolean, val nama: (Int) -> String, val tombol: List<Pair<RectF, String>>,
    )

    private val panel = RectF()
    private val tabel = RectF()
    private val jalur = Path()
    private var gulir = 0f
    private var gulirMaks = 0f

    fun diTabel(x: Float, y: Float) = tabel.contains(x, y)
    fun geser(dy: Float) { gulir = (gulir + dy).coerceIn(0f, gulirMaks) }

    fun gambar(c: Canvas, lebar: Float, tinggi: Float, atas: Float, isi: Isi) {
        lukis.cat.color = Color.argb(150, 0, 0, 0)
        c.drawRect(0f, 0f, lebar, tinggi, lukis.cat)
        val datar = lebar > tinggi
        val setengah = minOf(lebar - 16 * dp, (if (datar) 900 else 560) * dp) / 2
        // Tingginya secukupnya isi: saat tegak, judul, grafik, tabel, lalu tombol.
        val perluTabel = (TINGGI_KEPALA + permainan.banyakPihak * TINGGI_BARIS) * dp
        val penuh = if (datar) 520 * dp else ((if (isi.penonton) 84 else 125) + TINGGI_GRAFIK + 10 + 52 + TEPI) * dp + perluTabel
        val ruangnya = tinggi - 8 * dp - atas
        val puncak = atas + maxOf(0f, ruangnya - penuh) / 2
        panel.set(lebar / 2 - setengah, puncak, lebar / 2 + setengah, puncak + minOf(ruangnya, penuh))
        Gaya.panel(c, lukis.cat, panel, dp)
        val kiri = panel.left + TEPI * dp
        val kanan = panel.right - TEPI * dp
        val bawah = panel.bottom - TEPI * dp
        val tengah = if (datar) panel.left + panel.width() * 0.47f else kanan
        // Judul, kabar, dan gelar.
        val ruang = tengah - kiri
        val x = (kiri + tengah) / 2
        var y = panel.top + (if (datar) 30 else 36) * dp
        hud.tulis(c, isi.judul, x, y, if (datar) 24f else 28f, isi.warnaJudul, lebar = ruang, huruf = Huruf.JUDUL)
        y += 20 * dp
        hud.tulis(c, isi.kabar, x, y, 13f, Gaya.TEKS, lebar = ruang)
        y += 16 * dp
        hud.tulis(c, isi.sebab, x, y, 11f, Gaya.REDUP, lebar = ruang)
        if (!isi.penonton) {
            val gelar = Gelar.dari(permainan, isi.tekanan)
            y += 26 * dp
            hud.tulis(c, dwi("Gelarmu: ${gelar.nama}", "Your title: ${gelar.nama}"), x, y, 17f, Gaya.AKSEN, lebar = ruang, tebal = true)
            y += 15 * dp
            hud.tulis(c, gelar.sebab, x, y, 11f, Gaya.TEKS, lebar = ruang)
        }
        y += 12 * dp
        // Tombol di paling bawah: di bawah tabel saat mendatar.
        val awalTombol = if (datar) tengah + 14 * dp else kiri
        val celah = 8 * dp
        val satu = (kanan - awalTombol - celah * (isi.tombol.size - 1)) / isi.tombol.size
        for ((i, t) in isi.tombol.withIndex()) {
            val (r, judul) = t
            r.set(awalTombol + i * (satu + celah), bawah - 44 * dp, awalTombol + i * (satu + celah) + satu, bawah)
            val dasar = if (i == 0) Gaya.UTAMA else Gaya.TOMBOL
            hud.gambarTombol(c, r, dasar)
            hud.tulis(c, judul, r.centerX(), r.centerY() + 5 * dp, 14f, Gaya.diAtas(dasar), lebar = r.width() - 8 * dp, tebal = true)
        }
        val urutan = urutan()
        if (datar) {
            grafik(c, RectF(kiri, y, tengah, bawah), isi, urutan)
            tabel(c, RectF(awalTombol, panel.top + TEPI * dp, kanan, bawah - 52 * dp), isi, urutan)
        } else {
            // Tabel secukupnya; sisanya untuk grafik, paling tidak sepertiga layar.
            val sisa = bawah - 52 * dp - y
            val bawahGrafik = y + maxOf(minOf(sisa - perluTabel - 10 * dp, TINGGI_GRAFIK * dp), minOf(sisa * 0.45f, 230 * dp))
            grafik(c, RectF(kiri, y, tengah, bawahGrafik), isi, urutan)
            tabel(c, RectF(kiri, bawahGrafik + 10 * dp, kanan, bawah - 52 * dp), isi, urutan)
        }
    }

    /** Para pemenang dan yang masih berdiri dulu, menurut kekuatannya; lalu yang paling lama bertahan. */
    private fun urutan() = (0 until permainan.banyakPihak).sortedWith(
        compareByDescending<Int> { permainan.menang(it) }.thenByDescending { permainan.kekuatan(it) }.thenByDescending { permainan.catatan(it).runtuh },
    )

    /** Garis kekuatan tiap kerajaan. Yang berwarna hanya [Isi.tekanan] dan beberapa yang terkuat; selebihnya kelabu. */
    private fun grafik(c: Canvas, r: RectF, isi: Isi, urutan: List<Int>) {
        if (r.height() < 60 * dp) return
        val catatan = urutan.associateWith { permainan.catatan(it).kekuatan }
        val berwarna = listOf(isi.tekanan) + urutan.filter { it != isi.tekanan }.sortedByDescending { catatan.getValue(it).maxOrNull() ?: 0 }.take(BERWARNA - 1)
        hud.tulis(c, dwi("Kekuatan dari waktu ke waktu", "Strength over time"), r.left, r.top + 11 * dp, 12f, Gaya.TEKS, Paint.Align.LEFT, tebal = true)
        // Warna yang mirip dengan garis sebelumnya digambar putus-putus.
        val putus = berwarna.filterIndexed { i, n -> berwarna.take(i).any { mirip(warna(it), warna(n)) } }.toSet()
        val bawah = keterangan(c, r, isi, berwarna, putus, urutan.size > berwarna.size)

        val puncak = catatan.values.maxOf { it.maxOrNull() ?: 0 }
        val jarak = langkah(puncak / 3f)
        val batas = maxOf(jarak, jarak * ceil(puncak / jarak.toFloat()).toInt())
        val lama = maxOf(permainan.waktu, 1f)
        val x0 = r.left + 34 * dp
        val x1 = r.right - 6 * dp
        val y0 = bawah - 18 * dp
        val y1 = r.top + 24 * dp
        fun x(detik: Float) = x0 + (x1 - x0) * (detik / lama).coerceIn(0f, 1f)
        fun y(n: Int) = y0 - (y0 - y1) * n / batas
        val cat = lukis.cat
        cat.strokeWidth = maxOf(1f, dp * 0.75f)
        for (n in 0..batas step jarak) {
            cat.color = GARIS
            c.drawLine(x0, y(n), x1, y(n), cat)
            hud.tulis(c, ribuan(n), x0 - 5 * dp, y(n) + 3.5f * dp, 9.5f, Gaya.REDUP, Paint.Align.RIGHT)
        }
        val menit = langkah(maxOf(1f, lama / 60f / 4.5f))
        for (m in 0..(lama / 60f).toInt() step menit) {
            val rata = if (m == 0) Paint.Align.LEFT else if (x(m * 60f) > x1 - 16 * dp) Paint.Align.RIGHT else Paint.Align.CENTER
            hud.tulis(c, if (m == 0) dwi("0 menit", "0 min") else "$m", x(m * 60f), y0 + 13 * dp, 9.5f, Gaya.REDUP, rata)
        }

        cat.style = Paint.Style.STROKE
        cat.strokeJoin = Paint.Join.ROUND
        cat.strokeCap = Paint.Cap.ROUND
        // Yang ditonjolkan digambar terakhir, supaya tidak tertutup.
        for (n in urutan.filter { it !in berwarna } + berwarna.reversed()) {
            val titik = catatan.getValue(n)
            if (titik.isEmpty()) continue
            val runtuh = permainan.catatan(n).runtuh
            jalur.rewind()
            jalur.moveTo(x(0f), y(titik[0]))
            for (i in 1 until titik.size) {
                val saat = i * permainan.selangRiwayat
                if (runtuh >= 0f && saat >= runtuh) break
                jalur.lineTo(x(saat), y(titik[i]))
            }
            jalur.lineTo(x(if (runtuh >= 0f) runtuh else lama), y(if (runtuh >= 0f) 0 else permainan.kekuatan(n)))
            cat.color = if (n in berwarna) warna(n) else LAIN
            cat.strokeWidth = (if (n == isi.tekanan) 3f else if (n in berwarna) 2f else 1.2f) * dp
            if (n in putus) cat.pathEffect = garisPutus
            c.drawPath(jalur, cat)
            cat.pathEffect = null
        }
        cat.style = Paint.Style.FILL
        // Titik akhir: bulat = masih berdiri, silang = runtuh.
        for (n in berwarna.reversed()) {
            val runtuh = permainan.catatan(n).runtuh
            val px = x(if (runtuh >= 0f) runtuh else lama)
            val py = y(if (runtuh >= 0f) 0 else permainan.kekuatan(n))
            cat.color = Gaya.PANEL
            c.drawCircle(px, py, 6 * dp, cat)
            cat.color = warna(n)
            if (runtuh < 0f) { c.drawCircle(px, py, 4 * dp, cat); continue }
            cat.strokeWidth = 2 * dp
            for (s in intArrayOf(-1, 1)) c.drawLine(px - 3.2f * dp, py - s * 3.2f * dp, px + 3.2f * dp, py + s * 3.2f * dp, cat)
        }
        // Namanya juga ditulis di dekat garisnya, di tempat pertama yang belum terisi nama lain.
        val terisi = ArrayList<RectF>()
        lukis.tulisan.setShadowLayer(3 * dp, 0f, 0f, Gaya.PANEL)
        for (n in berwarna) {
            val nama = permainan.kerajaanDari(n).nama
            val titik = catatan.getValue(n)
            val akhir = permainan.catatan(n).runtuh.let { if (it >= 0f) (it / permainan.selangRiwayat).toInt() else titik.size - 1 }.coerceIn(0, maxOf(0, titik.size - 1))
            if (titik.isEmpty()) continue
            lukis.tulisan.textSize = 10.5f * dp
            val setengah = lukis.tulisan.measureText(nama) / 2 + 2 * dp
            for (k in floatArrayOf(1f, 0.8f, 0.6f, 0.4f)) {
                val i = (akhir * k).toInt()
                val px = x(i * permainan.selangRiwayat).coerceIn(x0 + setengah, maxOf(x0 + setengah, x1 - setengah))
                val py = y(titik[i]) - 7 * dp
                val kotak = RectF(px - setengah, py - 10 * dp, px + setengah, py + 3 * dp)
                if (kotak.top < y1 - 8 * dp || terisi.any { RectF.intersects(it, kotak) }) continue
                terisi.add(kotak)
                hud.tulis(c, nama, px, py, 10.5f, Gaya.TEKS, tebal = n == isi.tekanan)
                break
            }
        }
        lukis.tulisan.clearShadowLayer()
    }

    private val garisPutus = DashPathEffect(floatArrayOf(7 * dp, 5 * dp), 0f)

    /** Nama garis di bawah grafik; mengembalikan tepi atasnya. */
    private fun keterangan(c: Canvas, r: RectF, isi: Isi, berwarna: List<Int>, putus: Set<Int>, adaLain: Boolean): Float {
        val nama = berwarna.map { warna(it) to permainan.kerajaanDari(it).nama + if (it == isi.tekanan && !isi.penonton) dwi(" (kamu)", " (you)") else "" } +
            (if (adaLain) listOf(LAIN to dwi("kerajaan lain", "other kingdoms")) else emptyList()) + (0 to dwi("× runtuh", "× fell"))
        lukis.tulisan.textSize = 11 * dp
        val letak = ArrayList<Pair<Float, Int>>()
        var x = 0f
        var baris = 0
        for ((warna, n) in nama) {
            val lebar = lukis.tulisan.measureText(n) + (if (warna == 0) 14 else 32) * dp
            if (x > 0f && x + lebar > r.width()) { x = 0f; baris++ }
            letak.add(x to baris)
            x += lebar
        }
        val atas = r.bottom - (baris + 1) * 16 * dp
        for ((i, isinya) in nama.withIndex()) {
            val (warna, n) = isinya
            val px = r.left + letak[i].first
            val py = atas + letak[i].second * 16 * dp + 12 * dp
            if (warna != 0) {
                lukis.cat.color = warna
                if (berwarna.getOrNull(i) in putus) for (k in 0..1) c.drawRect(px + k * 8.5f * dp, py - 5.5f * dp, px + (k * 8.5f + 5.5f) * dp, py - 2.5f * dp, lukis.cat)
                else c.drawRoundRect(px, py - 5.5f * dp, px + 14 * dp, py - 2.5f * dp, 1.5f * dp, 1.5f * dp, lukis.cat)
            }
            hud.tulis(c, n, px + (if (warna == 0) 0 else 18) * dp, py, 11f, Gaya.TEKS, Paint.Align.LEFT)
        }
        return atas
    }

    private fun tabel(c: Canvas, r: RectF, isi: Isi, urutan: List<Int>) {
        tabel.set(r)
        val kolom = KOLOM.size
        val lebarNama = maxOf(r.width() - kolom * 58 * dp, minOf(136 * dp, r.width() * 0.4f))
        val satu = (r.width() - lebarNama) / kolom
        fun kanan(i: Int) = r.left + lebarNama + (i + 1) * satu - 6 * dp
        for ((i, k) in KOLOM.withIndex()) hud.tulis(c, k, kanan(i), r.top + 12 * dp, 10f, Gaya.REDUP, Paint.Align.RIGHT, lebar = satu - 4 * dp)
        hud.tulis(c, dwi("Kerajaan", "Kingdom"), r.left + 6 * dp, r.top + 12 * dp, 10f, Gaya.REDUP, Paint.Align.LEFT)
        val atas = r.top + TINGGI_KEPALA * dp
        val tinggi = TINGGI_BARIS * dp
        gulirMaks = maxOf(0f, urutan.size * tinggi - (r.bottom - atas))
        gulir = gulir.coerceIn(0f, gulirMaks)
        c.save()
        c.clipRect(r.left, atas, r.right, r.bottom)
        for ((i, n) in urutan.withIndex()) {
            val y = atas + i * tinggi - gulir
            if (y > r.bottom || y + tinggi < atas) continue
            val catatan = permainan.catatan(n)
            if (n == isi.tekanan) {
                lukis.cat.color = Color.argb(130, 252, 240, 206)
                c.drawRoundRect(r.left, y + dp, r.right, y + tinggi - dp, 3 * dp, 3 * dp, lukis.cat)
            }
            lukis.cat.color = GARIS
            if (i > 0) c.drawRect(r.left, y, r.right, y + maxOf(1f, dp * 0.5f), lukis.cat)
            lukis.cat.color = warna(n)
            c.drawCircle(r.left + 11 * dp, y + 12.5f * dp, 4.5f * dp, lukis.cat)
            val ruang = lebarNama - 24 * dp
            val tanda = hud.tandaTim(c, permainan.tim(n), r.left + 20 * dp + ruang, y + 12.5f * dp)
            hud.tulis(c, isi.nama(n), r.left + 20 * dp, y + 16 * dp, 12.5f, Gaya.TEKS, Paint.Align.LEFT, ruang - if (tanda > 0f) tanda + 4 * dp else 0f, tebal = true)
            val akhir = when {
                permainan.menang(n) -> dwi("menang", "won")
                catatan.runtuh < 0f -> dwi("masih berdiri", "still standing")
                permainan.datuGugur(n) -> dwi("datu gugur ${lamaMain(catatan.runtuh)}", "datu fell ${lamaMain(catatan.runtuh)}")
                else -> dwi("runtuh ${lamaMain(catatan.runtuh)}", "fell ${lamaMain(catatan.runtuh)}")
            }
            hud.tulis(c, "${Gelar.dari(permainan, n).nama} · $akhir", r.left + 20 * dp, y + 29 * dp, 9.5f, Gaya.REDUP, Paint.Align.LEFT, ruang)
            val angka = intArrayOf(catatan.jumlahTerkumpul, catatan.mengalahkan, catatan.gugur, catatan.merobohkan, catatan.kampung)
            for ((k, a) in angka.withIndex()) hud.tulis(c, ribuan(a), kanan(k), y + 21 * dp, 12f, Gaya.TEKS, Paint.Align.RIGHT, satu - 4 * dp)
        }
        c.restore()
        if (gulirMaks <= 0f) return
        // Batang gulir tipis, supaya jelas masih ada yang di bawah.
        val ruang = r.bottom - atas
        val panjang = ruang * ruang / (ruang + gulirMaks)
        val y = atas + (ruang - panjang) * gulir / gulirMaks
        lukis.cat.color = Gaya.BINGKAI
        c.drawRoundRect(r.right - 2.5f * dp, y, r.right, y + panjang, 1.5f * dp, 1.5f * dp, lukis.cat)
    }

    private val warnaGaris = HashMap<Int, Int>()
    private fun warna(nomor: Int) = warnaGaris.getOrPut(nomor) { pekat(RupaKerajaan.dari(permainan.kerajaanDari(nomor).kode).warna) }

    companion object {
        private const val TEPI = 14
        private const val TINGGI_KEPALA = 18
        private const val TINGGI_BARIS = 34
        private const val TINGGI_GRAFIK = 340
        /** Paling banyak sekian garis yang diberi warna; lebih dari itu sulit dibedakan. */
        private const val BERWARNA = 4
        private val GARIS = Color.rgb(186, 152, 96)
        private val LAIN = Color.rgb(168, 140, 98)
        private val KOLOM get() = listOf(dwi("Hasil", "Result"), dwi("Kalahkan", "Defeated"), dwi("Gugur", "Lost"), dwi("Robohkan", "Razed"), dwi("Kampung", "Villages"))

        /** 12.345 */
        fun ribuan(n: Int) = if (n < 1000) "$n" else "${n / 1000}.${(n % 1000).toString().padStart(3, '0')}"

        /** Jarak garis bantu yang bulat (1, 2, atau 5 kali sepuluhan) di sekitar [n]. */
        private fun langkah(n: Float): Int {
            var puluhan = 1
            while (true) {
                for (k in intArrayOf(1, 2, 5)) if (k * puluhan >= n) return k * puluhan
                puluhan *= 10
            }
        }

        private fun cahaya(w: Int): Double {
            fun s(n: Int) = (n / 255.0).let { if (it <= 0.03928) it / 12.92 else Math.pow((it + 0.055) / 1.055, 2.4) }
            return 0.2126 * s(Color.red(w)) + 0.7152 * s(Color.green(w)) + 0.0722 * s(Color.blue(w))
        }

        private fun mirip(a: Int, b: Int): Boolean {
            val r = Color.red(a) - Color.red(b)
            val g = Color.green(a) - Color.green(b)
            val biru = Color.blue(a) - Color.blue(b)
            return 2 * r * r + 4 * g * g + 3 * biru * biru < 130 * 130
        }

        /** [warna] kerajaan, digelapkan seperlunya supaya garisnya terbaca di atas daun. */
        fun pekat(warna: Int): Int {
            var w = warna
            while ((cahaya(Gaya.PANEL) + 0.05) / (cahaya(w) + 0.05) < 3.2) w = Color.rgb(Color.red(w) * 11 / 12, Color.green(w) * 11 / 12, Color.blue(w) * 11 / 12)
            return w
        }
    }
}
