package id.aon.game

import android.content.res.AssetManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.BitmapShader
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PixelFormat
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.graphics.drawable.Drawable

/**
 * Warna dan bentuk bersama seluruh antarmuka: bilah daun lontar bertulisan tinta, diikat tali di atas
 * kain merah. Tulisan di atas warna gelap memakai [TERANG]; [diAtas] memilihkannya.
 */
object Gaya {
    /** Daun lontar, latar semua bilah; digambar beserta uratnya. */
    val PANEL = Color.rgb(229, 203, 141)
    /** Kain pembungkusnya, latar layar penuh. */
    val KAIN = Color.rgb(109, 31, 23)
    val BINGKAI = Color.rgb(138, 100, 48)
    /** Sisi bawah bilah yang kena bayang. */
    private val BAYANG = Color.rgb(123, 88, 41)
    /** Tali emas dan tepi tombol merah. */
    val TALI = Color.rgb(224, 172, 78)
    /** Tinta. */
    val TEKS = Color.rgb(58, 34, 18)
    val REDUP = Color.rgb(107, 74, 34)
    /** Judul kecil dan hal yang ditonjolkan di atas daun. */
    val AKSEN = Color.rgb(142, 36, 25)
    val TERANG = Color.rgb(251, 233, 189)
    val UTAMA = Color.rgb(158, 43, 32)
    /** Tombol dan kartu di atas daun: lebih muda daripada daunnya. */
    val TOMBOL = Color.rgb(244, 226, 180)
    val MATI = Color.rgb(207, 184, 134)
    val HIJAU = Color.rgb(44, 95, 69)
    val KITA = Color.rgb(28, 90, 134)
    val LAWAN = Color.rgb(158, 43, 32)

    private const val SUDUT = 4f
    private val catDaun = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private var urat: Bitmap? = null
    private var kerapatan = 0f

    /** Muat urat daun dan hurufnya. Sebelum itu panel berwarna polos dan hurufnya bawaan HP. */
    fun siapkan(aset: AssetManager) {
        if (urat != null) return
        urat = aset.open("lontar/daun.webp").use { BitmapFactory.decodeStream(it) }
        Huruf.muat(aset)
    }

    /** Warna tulisan yang terbaca di atas [latar]. */
    fun diAtas(latar: Int) = if (Color.red(latar) * 3 + Color.green(latar) * 6 + Color.blue(latar) < 1200) TERANG else TEKS

    fun tepi(isi: Int) = if (isi == UTAMA) TALI else BINGKAI

    /** Satu bilah seluas [r]; sisi bawahnya yang gelap menjorok 2 dp ke luar. [alfa] untuk memudarkannya. */
    fun panel(c: Canvas, cat: Paint, r: RectF, dp: Float, isi: Int = PANEL, bingkai: Int = tepi(isi), alfa: Int = 255) {
        val sudut = SUDUT * dp
        cat.style = Paint.Style.FILL
        cat.color = BAYANG
        cat.alpha = alfa
        c.drawRoundRect(r.left, r.top + 2 * dp, r.right, r.bottom + 2 * dp, sudut, sudut, cat)
        val daun = urat
        if (isi == PANEL && daun != null) {
            if (kerapatan != dp) {
                kerapatan = dp
                // Ubinnya dua piksel tiap dp, jadi tetap tajam tanpa dibesarkan banyak.
                catDaun.shader = BitmapShader(daun, Shader.TileMode.REPEAT, Shader.TileMode.REPEAT)
                    .apply { setLocalMatrix(Matrix().apply { setScale(dp / 2, dp / 2) }) }
            }
            catDaun.alpha = alfa
            c.drawRoundRect(r, sudut, sudut, catDaun)
        } else {
            cat.color = isi
            if (alfa < 255) cat.alpha = alfa
            c.drawRoundRect(r, sudut, sudut, cat)
        }
        cat.style = Paint.Style.STROKE
        cat.strokeWidth = dp
        cat.color = bingkai
        cat.alpha = alfa
        c.drawRoundRect(r, sudut, sudut, cat)
        cat.alpha = 255
        cat.style = Paint.Style.FILL
    }

    /** Lubang tali di kedua ujung bilah [r]. */
    fun lubang(c: Canvas, cat: Paint, r: RectF, dp: Float, jari: Float = 3f, masuk: Float = 9f) {
        cat.color = TEKS
        c.drawCircle(r.left + masuk * dp, r.centerY(), jari * dp, cat)
        c.drawCircle(r.right - masuk * dp, r.centerY(), jari * dp, cat)
    }
}

/** Huruf seluruh game; sumbernya di ASET.md. Tanda yang tidak dimilikinya diambil dari huruf HP. */
object Huruf {
    var ISI: Typeface = Typeface.DEFAULT
        private set
    var TEBAL: Typeface = Typeface.DEFAULT_BOLD
        private set
    /** Untuk judul dan angka besar. */
    var JUDUL: Typeface = Typeface.DEFAULT_BOLD
        private set

    fun muat(aset: AssetManager) {
        ISI = Typeface.createFromAsset(aset, "huruf/isi.ttf")
        TEBAL = Typeface.createFromAsset(aset, "huruf/tebal.ttf")
        JUDUL = Typeface.createFromAsset(aset, "huruf/judul.ttf")
    }
}

/** [Gaya.panel] sebagai latar view. [lubang] = bilah berlubang tali di kedua ujungnya. */
class Bilah(private val dp: Float, private val isi: Int, private val bingkai: Int, private val lubang: Boolean = false) : Drawable() {
    private val cat = Paint(Paint.ANTI_ALIAS_FLAG)
    private val kotak = RectF()

    override fun draw(c: Canvas) {
        // Garis tepi dan sisi bawahnya harus muat di dalam batas view.
        kotak.set(bounds)
        kotak.inset(dp / 2, dp / 2)
        kotak.bottom -= 2 * dp
        Gaya.panel(c, cat, kotak, dp, isi, bingkai)
        if (lubang) Gaya.lubang(c, cat, kotak, dp, 4f, 13f)
    }

    override fun setAlpha(alfa: Int) {}
    override fun setColorFilter(saringan: ColorFilter?) {}
    @Deprecated("Tidak dipakai lagi oleh Android")
    override fun getOpacity() = PixelFormat.TRANSLUCENT
}
