package id.aon.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import id.aon.inti.Medan
import id.aon.inti.Nusantara
import id.aon.inti.Peta
import kotlin.math.hypot

/**
 * Gambar seluruh peta permainan dari atas, utara di atas, dengan tanda tiap kerajaan. Dipakai layar
 * sebelum bermain dan [PetaBesar] di dalam permainan. [lebar] dan [tinggi] = ukuran petanya dalam petak;
 * bawaannya Nusantara.
 */
class PetaNusantara(private val dp: Float, private val lukis: Lukis, private val lebar: Int = Nusantara.LEBAR, private val tinggi: Int = Nusantara.TINGGI) {
    /** Satu kerajaan di peta. [nomor] ditulis di tandanya bila lebih dari nol: titik muncul di peta buatan. */
    class Titik(val x: Float, val y: Float, val nama: String, val warna: Int, val peran: Peran, val nomor: Int = 0)
    /** TERBUKA = di room, boleh dipilih pemain tetapi belum ada yang mengambilnya. */
    enum class Peran { SAYA, IKUT, TERBUKA, TIDAK_IKUT, RUNTUH }

    /** Tempat petanya di layar, selalu berbanding sama dengan aslinya. */
    val kotak = RectF()
    private val catPeta = Paint(Paint.FILTER_BITMAP_FLAG)
    private val label = RectF()
    private val terpakai = ArrayList<RectF>()

    /** Taruh petanya sebesar mungkin di tengah [ruang]. */
    fun atur(kiri: Float, atas: Float, kanan: Float, bawah: Float) {
        val s = minOf((kanan - kiri) / lebar, (bawah - atas) / tinggi)
        val l = s * lebar / 2
        val t = s * tinggi / 2
        val x = (kiri + kanan) / 2
        val y = (atas + bawah) / 2
        kotak.set(x - l, y - t, x + l, y + t)
    }

    fun keLayarX(x: Float) = kotak.left + x * kotak.width() / lebar
    fun keLayarY(y: Float) = kotak.top + y * kotak.height() / tinggi
    fun kePetaX(x: Float) = (x - kotak.left) * lebar / kotak.width()
    fun kePetaY(y: Float) = (y - kotak.top) * tinggi / kotak.height()

    /** Titik terdekat dari sentuhan, atau -1 bila terlalu jauh. */
    fun kena(titik: List<Titik>, x: Float, y: Float): Int {
        fun jarak(t: Titik) = hypot(keLayarX(t.x) - x, keLayarY(t.y) - y)
        val i = titik.indices.minByOrNull { jarak(titik[it]) } ?: return -1
        return if (jarak(titik[i]) < 30 * dp) i else -1
    }

    /** [lapisan] digambar di atas [dasar], di bawah semua titik. */
    fun gambar(c: Canvas, dasar: Bitmap?, titik: List<Titik>, dipilih: Int, lapisan: () -> Unit = {}) {
        val cat = lukis.cat
        cat.color = LAUT
        c.drawRect(kotak, cat)
        if (dasar != null) c.drawBitmap(dasar, null, kotak, catPeta)
        lapisan()
        for ((i, t) in titik.withIndex()) {
            val x = keLayarX(t.x)
            val y = keLayarY(t.y)
            val besar = when {
                t.nomor > 0 -> 10f
                t.peran == Peran.SAYA -> 7f
                t.peran == Peran.IKUT || t.peran == Peran.TERBUKA -> 5.5f
                else -> 4f
            } * dp
            if (i == dipilih) {
                cat.color = Color.argb(120, 255, 236, 160)
                c.drawCircle(x, y, besar + 6 * dp, cat)
            }
            cat.color = if (t.peran == Peran.SAYA) Color.rgb(255, 224, 96) else Color.rgb(20, 14, 10)
            c.drawCircle(x, y, besar + 1.5f * dp, cat)
            cat.color = if (t.peran == Peran.TIDAK_IKUT || t.peran == Peran.RUNTUH) Color.rgb(150, 146, 136) else t.warna
            c.drawCircle(x, y, besar, cat)
            if (t.nomor > 0) {
                lukis.tulisan.typeface = Huruf.TEBAL
                lukis.tulisan.textSize = 12.5f * dp
                // Warna kerajaan ada yang hampir putih, mis. Bali.
                val terang = Color.red(cat.color) + Color.green(cat.color) + Color.blue(cat.color) > 560
                lukis.tulisan.color = if (terang) Color.rgb(20, 14, 10) else Color.WHITE
                if (!terang) lukis.tulisan.setShadowLayer(1.5f * dp, 0f, 0f, Color.BLACK)
                c.drawText("${t.nomor}", x, y + 4.3f * dp, lukis.tulisan)
                lukis.tulisan.clearShadowLayer()
                lukis.tulisan.typeface = Huruf.ISI
            } else if (t.peran == Peran.TERBUKA) {
                cat.color = Color.rgb(250, 244, 226)
                c.drawCircle(x, y, besar * 0.5f, cat)
            }
            if (t.peran == Peran.RUNTUH) {
                cat.color = Color.rgb(200, 40, 30)
                cat.strokeWidth = 2 * dp
                c.drawLine(x - besar, y - besar, x + besar, y + besar, cat)
                c.drawLine(x - besar, y + besar, x + besar, y - besar, cat)
            }
        }
        // Namanya: yang penting dulu, dan yang tidak muat dilewati supaya tidak bertumpuk.
        terpakai.clear()
        for (t in titik) {
            val x = keLayarX(t.x)
            val y = keLayarY(t.y)
            val r = if (t.nomor > 0) 10 * dp else 4 * dp
            terpakai.add(RectF(x - r, y - r, x + r, y + r))
        }
        val urut = titik.indices.sortedBy { if (it == dipilih) -1 else titik[it].peran.ordinal }
        for (i in urut) nama(c, titik[i], i == dipilih)
    }

    private fun nama(c: Canvas, t: Titik, dipilih: Boolean) {
        if (t.nama.isEmpty()) return
        val sela = if (t.nomor > 0) 12 * dp else 8 * dp
        val tulisan = lukis.tulisan
        tulisan.textSize = (if (dipilih) 10.5f else 9f) * dp
        val x = keLayarX(t.x)
        val y = keLayarY(t.y)
        val setengah = tulisan.measureText(t.nama) / 2 + 4 * dp
        val tinggi = 14 * dp
        // Di bawah titiknya; bila sudah terpakai dicoba di atas, kanan, kiri, lalu serong.
        for (letak in 0..7) {
            val atas = when (letak) {
                0, 4, 5 -> y + sela
                1, 6, 7 -> y - sela - tinggi
                else -> y - tinggi / 2
            }
            val tengah = when (letak) {
                2 -> x + setengah + sela
                3 -> x - setengah - sela
                4, 6 -> x + setengah - 6 * dp
                5, 7 -> x - setengah + 6 * dp
                else -> x
            }
            val kiri = (tengah - setengah).coerceIn(kotak.left, maxOf(kotak.left, kotak.right - 2 * setengah))
            label.set(kiri, atas, kiri + 2 * setengah, atas + tinggi)
            if (label.bottom > kotak.bottom + 3 * dp || label.top < kotak.top - 3 * dp || terpakai.any { RectF.intersects(it, label) }) continue
            terpakai.add(RectF(label))
            lukis.cat.color = when {
                t.peran == Peran.SAYA -> Gaya.UTAMA
                t.peran == Peran.IKUT || t.peran == Peran.TERBUKA || dipilih -> Gaya.TOMBOL
                else -> Gaya.MATI
            }
            lukis.cat.alpha = if (t.peran == Peran.TIDAK_IKUT && !dipilih) 200 else 245
            c.drawRoundRect(label, 3 * dp, 3 * dp, lukis.cat)
            lukis.cat.alpha = 255
            tulisan.color = if (t.peran == Peran.SAYA) Gaya.TERANG else Gaya.TEKS
            c.drawText(t.nama, label.centerX(), label.bottom - 3.5f * dp, tulisan)
            return
        }
    }

    companion object {
        val LAUT = Color.rgb(58, 126, 132)

        /** Lukisan medannya, satu piksel tiap petak. Butuh sekejap, jadi disiapkan di utas latar. */
        val lukisan: Bitmap get() = pembuat.value
        val siap get() = pembuat.isInitialized()
        private val pembuat = lazy {
            val peta = Nusantara.buat()
            val piksel = IntArray(peta.lebar * peta.tinggi)
            for (y in 0 until peta.tinggi) for (x in 0 until peta.lebar) piksel[y * peta.lebar + x] = warna(x, y, peta::medan)
            Bitmap.createBitmap(piksel, peta.lebar, peta.tinggi, Bitmap.Config.ARGB_8888)
        }

        /** Warna petak (x, y) dilihat dari atas; [medan] juga ditanya untuk petak di sekitarnya. */
        fun warna(x: Int, y: Int, medan: (Int, Int) -> Medan): Int {
            val m = medan(x, y)
            fun laut(dx: Int, dy: Int) = medan(x + dx, y + dy) == Medan.LAUT
            val dasar = when (m) {
                Medan.LAUT -> {
                    // Makin dekat daratan makin dangkal.
                    val jauh = (1..5).firstOrNull { r -> !laut(r, 0) || !laut(-r, 0) || !laut(0, r) || !laut(0, -r) } ?: 6
                    return Color.rgb(58 + (6 - jauh) * 12, 126 + (6 - jauh) * 13, 132 + (6 - jauh) * 9)
                }
                Medan.PANTAI -> intArrayOf(240, 220, 166)
                Medan.DATARAN -> intArrayOf(170, 178, 90)
                Medan.HUTAN -> intArrayOf(106, 130, 58)
                Medan.GUNUNG -> intArrayOf(156, 134, 102)
                Medan.SUNGAI -> intArrayOf(112, 182, 176)
            }
            // Lereng barat laut terang dan tenggara gelap, seperti peta relief.
            val lereng = if (m != Medan.GUNUNG) 0 else (if (medan(x - 1, y - 1) != Medan.GUNUNG) 34 else 0) -
                (if (medan(x + 1, y + 1) != Medan.GUNUNG) 34 else 0)
            val n = Peta.acak(x, y) % 13 - 6 + lereng
            return Color.rgb((dasar[0] + n).coerceIn(0, 255), (dasar[1] + n).coerceIn(0, 255), (dasar[2] + n).coerceIn(0, 255))
        }
    }
}
