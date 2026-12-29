package id.aon.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.RectF
import android.os.SystemClock
import id.aon.inti.KameraIso
import id.aon.inti.Siluet
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

/**
 * Garis di sekeliling benda yang dipilih, mengikuti bentuk gambarnya. Garisnya dibuat sekali untuk tiap
 * gambar pada pembesaran sekarang lalu dipakai ulang, jadi tiap bingkai hanya menggambar satu bitmap kecil.
 */
internal class GarisTepi(private val kamera: KameraIso, private val dp: Float) {
    /** Satu gambar penyusun benda, dengan kaki di ([x], [y]) peta. */
    data class Bagian(val gambar: Gambar.Sprite, val x: Float, val y: Float)

    /** Garis yang sudah jadi; ([kiri], [atas]) = letaknya dari kaki benda, dalam piksel pada [besar]. */
    private class Jadi(val bitmap: Bitmap, val kiri: Float, val atas: Float)

    private val satuan = HashMap<Gambar.Sprite, Jadi?>()
    private val susunan = HashMap<List<Bagian>, Jadi?>()
    /** Pembesaran gambar yang sedang disimpan garisnya. */
    private var besar = 0f
    private var tingkat = Int.MIN_VALUE
    private var habis = 0L
    private val cat = Paint(Paint.FILTER_BITMAP_FLAG)
    private val catSalin = Paint(Paint.FILTER_BITMAP_FLAG)
    private val saringan = HashMap<Int, LightingColorFilter>()
    private val kotak = RectF()

    /** Ada garis yang belum sempat dibuat di bingkai ini; layarnya perlu digambar lagi. */
    var tertunda = false
        private set

    /** Dipanggil sekali tiap bingkai sebelum menggambar garis; [zoom] = dari piksel gambar ke layar. */
    fun mulai(zoom: Float) {
        val kini = (ln(zoom) / ln(LANGKAH)).roundToInt()
        // Garis yang disimpan hanya untuk pembesaran di sekitar sekarang; bergeser jauh berarti dibuat ulang.
        if (kini != tingkat || satuan.size > MUAT) {
            tingkat = kini
            besar = minOf(1f, LANGKAH.pow(kini))
            satuan.clear()
            susunan.clear()
        }
        tertunda = false
        habis = SystemClock.elapsedRealtimeNanos() + JATAH
    }

    /** Garis di sekeliling satu gambar dengan kaki di ([x], [y]) peta. [pekat] 0..1 untuk memudarkannya. */
    fun gambar(c: Canvas, s: Gambar.Sprite, x: Float, y: Float, zoom: Float, warna: Int, pekat: Float = 1f) {
        pasang(c, siap(satuan, s) { listOf(Bagian(s, 0f, 0f)) } ?: return, x, y, zoom, warna, pekat)
    }

    /** Satu garis di sekeliling gabungan beberapa gambar, mis. ladang beserta pagarnya. */
    fun gambar(c: Canvas, bagian: List<Bagian>, zoom: Float, warna: Int, pekat: Float = 1f) {
        val kaki = bagian.firstOrNull() ?: return
        if (bagian.size == 1) return gambar(c, kaki.gambar, kaki.x, kaki.y, zoom, warna, pekat)
        pasang(c, siap(susunan, bagian) { bagian.map { Bagian(it.gambar, it.x - kaki.x, it.y - kaki.y) } } ?: return, kaki.x, kaki.y, zoom, warna, pekat)
    }

    private fun <K> siap(simpan: HashMap<K, Jadi?>, kunci: K, bagian: () -> List<Bagian>): Jadi? {
        if (kunci in simpan) return simpan[kunci]
        // Memilih puluhan orang sekaligus dibagi ke beberapa bingkai, supaya layarnya tidak tersendat.
        if (SystemClock.elapsedRealtimeNanos() > habis) {
            tertunda = true
            return null
        }
        return buat(bagian()).also { simpan[kunci] = it }
    }

    private fun pasang(c: Canvas, g: Jadi, x: Float, y: Float, zoom: Float, warna: Int, pekat: Float) {
        val skala = zoom / besar
        val kiri = kamera.keLayarX(x, y) + g.kiri * skala
        val atas = kamera.keLayarY(x, y) + g.atas * skala
        kotak.set(kiri, atas, kiri + g.bitmap.width * skala, atas + g.bitmap.height * skala)
        cat.colorFilter = saringan.getOrPut(warna) { LightingColorFilter(warna, 0) }
        cat.alpha = (255 * pekat).toInt().coerceIn(0, 255)
        c.drawBitmap(g.bitmap, null, kotak, cat)
    }

    private fun buat(bagian: List<Bagian>): Jadi? {
        // Letak tiap gambar terhadap kaki benda; satu petak selebar Gambar.PETAK piksel gambar.
        val letak = bagian.map { b ->
            val isi = b.gambar.isi
            val sx = b.gambar.lebar.toFloat() / b.gambar.bitmap.width * besar
            val sy = b.gambar.tinggi.toFloat() / b.gambar.bitmap.height * besar
            val kiri = ((b.x - b.y) * Gambar.PETAK / 2 - b.gambar.jangkarX) * besar
            val atas = ((b.x + b.y) * Gambar.PETAK / 4 - b.gambar.jangkarY) * besar
            RectF(kiri + isi.left * sx, atas + isi.top * sy, kiri + isi.right * sx, atas + isi.bottom * sy)
        }
        val semua = RectF(letak[0])
        for (r in letak) semua.union(r)
        // Pada pembesaran terbesar gambarnya lebih kecil daripada di layar, jadi garisnya juga.
        val asli = LANGKAH.pow(tingkat)
        val terang = TERANG * dp * besar / asli
        val tebal = terang + GELAP * dp * besar / asli
        val sela = ceil(tebal).toInt() + 2
        val x0 = floor(semua.left) - sela
        val y0 = floor(semua.top) - sela
        val lebar = ceil(semua.right - x0).toInt() + sela
        val tinggi = ceil(semua.bottom - y0).toInt() + sela
        val alas = Bitmap.createBitmap(lebar, tinggi, Bitmap.Config.ARGB_8888)
        val c = Canvas(alas)
        c.translate(-x0, -y0)
        for ((b, r) in bagian.zip(letak)) c.drawBitmap(b.gambar.bitmap, b.gambar.isi, r, catSalin)
        val piksel = IntArray(lebar * tinggi)
        alas.getPixels(piksel, 0, lebar, 0, 0, lebar, tinggi)
        // Bayangan di tanah tembus pandang, jadi tidak ikut dikelilingi.
        val isi = BooleanArray(piksel.size) { piksel[it] ushr 24 > PADAT }
        if (isi.none { it }) return null
        val garis = Siluet.tepi(isi, lebar, tebal)
        val dalam = Siluet.tepi(isi, lebar, terang)
        // Terang di dalam dan gelap di luar, supaya terbaca di atas tanah berwarna apa pun.
        for (i in piksel.indices) {
            val abu = if (garis[i] <= 0f) 0 else (255 * dalam[i] / garis[i]).toInt().coerceIn(0, 255)
            piksel[i] = Color.argb((garis[i] * (if (abu > 0) 255 else 190)).toInt(), abu, abu, abu)
        }
        alas.setPixels(piksel, 0, lebar, 0, 0, lebar, tinggi)
        return Jadi(alas, x0, y0)
    }

    private companion object {
        /** Tebal garis di layar dalam dp: yang berwarna, lalu tepi gelapnya. */
        const val TERANG = 1.8f
        const val GELAP = 0.9f
        /** Piksel setembus ini dianggap bayangan, bukan bendanya. */
        const val PADAT = 120
        /** Selisih pembesaran yang masih memakai garis yang sama. */
        const val LANGKAH = 1.3f
        const val MUAT = 500
        /** Waktu membuat garis baru dalam satu bingkai, nanodetik. */
        const val JATAH = 4_000_000L
    }
}
