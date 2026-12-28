package id.aon.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import id.aon.inti.KameraIso
import id.aon.inti.Medan
import id.aon.inti.Musim
import id.aon.inti.Permainan
import id.aon.inti.hujan
import id.aon.inti.musim
import id.aon.inti.tanpaKabut
import kotlin.math.abs
import kotlin.math.floor

/**
 * Warna tembus pandang tiap petak, dihaluskan di antara petak yang bersebelahan. Satu piksel = satu
 * petak, dan bitmapnya hanya mencakup yang tampak di layar.
 */
private class Selubung(private val kamera: KameraIso) {
    private var bitmap: Bitmap? = null
    private var piksel = IntArray(0)
    private val cat = Paint(Paint.FILTER_BITMAP_FLAG)
    private val matriks = Matrix()
    var x0 = 0; private set
    var y0 = 0; private set
    var lebar = 0; private set
    var tinggi = 0; private set

    /** Ikuti kamera. true bila petak yang dicakup berubah, jadi semuanya perlu diwarnai lagi. */
    fun ikuti(c: Canvas): Boolean {
        val w = c.width.toFloat()
        val h = c.height.toFloat()
        val kiri = lantai(kamera.kePetaX(0f, 0f)) - LANGKAH
        val atas = lantai(kamera.kePetaY(w, 0f)) - LANGKAH
        val l = lantai(kamera.kePetaX(w, h)) + 2 * LANGKAH - kiri
        val t = lantai(kamera.kePetaY(0f, h)) + 2 * LANGKAH - atas
        if (kiri == x0 && atas == y0 && l == lebar && t == tinggi) return false
        x0 = kiri
        y0 = atas
        if (l != lebar || t != tinggi) {
            lebar = l
            tinggi = t
            piksel = IntArray(l * t)
            bitmap = Bitmap.createBitmap(l, t, Bitmap.Config.ARGB_8888)
        }
        return true
    }

    /** Warnai semua petak yang dicakup. */
    inline fun warnai(warna: (Int, Int) -> Int) {
        for (i in piksel.indices) piksel[i] = warna(x0 + i % lebar, y0 + i / lebar)
        bitmap?.setPixels(piksel, 0, lebar, 0, 0, lebar, tinggi)
    }

    fun gambar(c: Canvas) {
        val s = kamera.skala
        matriks.setValues(floatArrayOf(
            s, -s, kamera.keLayarX(x0.toFloat(), y0.toFloat()),
            s / 2, s / 2, kamera.keLayarY(x0.toFloat(), y0.toFloat()),
            0f, 0f, 1f,
        ))
        c.drawBitmap(bitmap ?: return, matriks, cat)
    }

    private fun lantai(n: Float) = floor(n / LANGKAH).toInt() * LANGKAH

    private companion object { const val LANGKAH = 8 }
}

/** Tanah yang belum didatangi gelap sama sekali; yang ditinggalkan meredup. Tepinya memudar pelan. */
internal class LapisKabut(private val permainan: Permainan, kamera: KameraIso) {
    private val peta = permainan.peta
    private val selubung = Selubung(kamera)
    /** Pekatnya kabut di tiap petak sekarang, 0..255. */
    private val pekat = IntArray(peta.lebar * peta.tinggi)
    private var urutan = -1
    private var pihak = -1
    private var memudar = false

    private fun tujuan(x: Int, y: Int) = when {
        permainan.kabut.terlihat(x, y, pihak) -> 0
        permainan.kabut.pernah(x, y, pihak) -> DITINGGALKAN
        else -> 255
    }

    fun gambar(c: Canvas) {
        if (permainan.tanpaKabut()) return
        // Baru dibuka, atau pindah ke tempat lain: langsung tampak seperti seharusnya.
        val langsung = selubung.ikuti(c) || pihak != permainan.sudut
        pihak = permainan.sudut
        if (langsung || memudar || urutan != permainan.kabut.urutan) {
            urutan = permainan.kabut.urutan
            memudar = false
            selubung.warnai { x, y ->
                // Di luar peta mengikuti petak di tepinya.
                val px = x.coerceIn(0, peta.lebar - 1)
                val py = y.coerceIn(0, peta.tinggi - 1)
                val i = py * peta.lebar + px
                val ke = tujuan(px, py)
                val beda = ke - pekat[i]
                if (beda != 0) {
                    if (langsung || abs(beda) <= LAJU) pekat[i] = ke
                    else {
                        pekat[i] += if (beda > 0) LAJU else -LAJU
                        memudar = true
                    }
                }
                pekat[i] shl 24 or WARNA
            }
        }
        selubung.gambar(c)
    }

    companion object {
        const val WARNA = 0x080C16
        /** Pekatnya di tempat yang pernah dilihat. */
        const val DITINGGALKAN = 112
        private const val LAJU = 14
    }
}

/** Hujan yang turun, dan sungai yang meluap keruh selama musimnya. */
internal class Hujan(private val permainan: Permainan, kamera: KameraIso, private val dp: Float) {
    private val peta = permainan.peta
    private val keruh = Selubung(kamera)
    private var luap = -1f
    private var terpakai = -1
    private val titik = FloatArray(4 * TETES)
    private val cat = Paint(Paint.ANTI_ALIAS_FLAG).apply { strokeCap = Paint.Cap.ROUND }

    /** 0..1: seberapa deras sungainya, untuk riaknya. */
    val deras get() = luap.coerceIn(0f, 1f)

    /** Air keruh di atas sungai; digambar tepat sesudah tanahnya. */
    fun sungai(c: Canvas) {
        val ke = if (permainan.musim == Musim.HUJAN) 1f else 0f
        luap = if (luap < 0f) ke else luap + (ke - luap).coerceIn(-0.004f, 0.004f)
        val tingkat = (luap * 16).toInt()
        val pindah = tingkat > 0 && keruh.ikuti(c)
        if (tingkat == 0) return
        if (pindah || tingkat != terpakai) keruh.warnai { x, y ->
            if (x in 0 until peta.lebar && y in 0 until peta.tinggi && peta.medan(x, y) == Medan.SUNGAI) Color.argb(tingkat * 11, 152, 104, 46) else 0x0098682E
        }
        terpakai = tingkat
        keruh.gambar(c)
    }

    /** Tetes yang jatuh di atas semuanya, dan percikannya di tanah. */
    fun turun(c: Canvas, jam: Long) {
        val lebat = permainan.hujan
        if (lebat <= 0f) return
        val w = c.width.toFloat()
        val h = c.height.toFloat()
        c.drawColor(Color.argb((lebat * 38).toInt(), 46, 62, 84))
        val panjang = 17 * dp
        for (lapis in 0..1) {
            // Lapis kedua lebih dekat: lebih panjang, lebih cepat, dan lebih jarang.
            val n = ((if (lapis == 0) TETES else TETES / 2) * lebat).toInt()
            val p = panjang * (1f + 0.7f * lapis)
            val lama = 620 - 170 * lapis
            for (i in 0 until n) {
                val putaran = jam + i * 7919L * (lapis + 1)
                val f = (putaran % lama) / lama.toFloat()
                val acak = ((putaran / lama * 48271 + i * 16807L) and 0xffff) / 65535f
                val x = acak * (w + h * MIRING) + (1f - f) * h * MIRING - h * MIRING
                val y = f * (h + p) - p + (i % 7) * p * 0.3f
                titik[i * 4] = x
                titik[i * 4 + 1] = y
                titik[i * 4 + 2] = x - p * MIRING
                titik[i * 4 + 3] = y + p
            }
            cat.style = Paint.Style.FILL
            cat.strokeWidth = (1f + 0.5f * lapis) * dp
            cat.color = Color.argb((96 - 26 * lapis), 206, 224, 240)
            c.drawLines(titik, 0, n * 4, cat)
        }
        cat.style = Paint.Style.STROKE
        cat.strokeWidth = dp
        for (i in 0 until (PERCIK * lebat).toInt()) {
            val putaran = jam + i * 5381L
            val f = (putaran % 420) / 420f
            val acak = (putaran / 420 * 69621 + i * 40503L) and 0xffffff
            val x = (acak and 0xfff) / 4095f * w
            val y = (acak shr 12) / 4095f * h
            val r = (1.5f + 4f * f) * dp
            cat.color = Color.argb((120 * (1 - f)).toInt(), 214, 230, 244)
            c.drawOval(x - r, y - r / 2, x + r, y + r / 2, cat)
        }
    }

    private companion object {
        const val TETES = 190
        const val PERCIK = 46
        /** Condongnya tetes ke kiri tiap satuan turun. */
        const val MIRING = 0.2f
    }
}
