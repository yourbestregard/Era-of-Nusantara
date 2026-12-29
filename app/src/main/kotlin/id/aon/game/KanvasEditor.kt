package id.aon.game

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import id.aon.inti.JenisBangunan
import id.aon.inti.KameraIso
import id.aon.inti.LetakKampung
import id.aon.inti.Medan
import id.aon.inti.Peta
import id.aon.inti.PotretJalan
import id.aon.inti.Rancangan
import id.aon.inti.StandarPeta
import id.aon.inti.Sumber
import id.aon.inti.Ubin
import kotlin.math.hypot
import id.aon.inti.Dwi
import id.aon.inti.en

/** Yang dikerjakan satu jari di kanvas editor. [ubin] null = bukan kuas. */
enum class AlatEditor(nama: Dwi, val ubin: Ubin? = null) {
    GESER("Geser" en "Move"), TANAH("Tanah" en "Land", Ubin.TANAH), HUTAN("Hutan" en "Forest", Ubin.HUTAN), GUNUNG("Gunung" en "Mountain", Ubin.GUNUNG),
    SUNGAI("Sungai" en "River", Ubin.SUNGAI), LAUT("Laut" en "Sea", Ubin.LAUT), SEMAK("Semak" en "Bushes", Ubin.SEMAK), EMAS("Emas" en "Gold", Ubin.EMAS),
    BATU("Batu" en "Stone", Ubin.BATU), IKAN("Ikan" en "Fish", Ubin.IKAN), TITIK("Titik muncul" en "Starting point"), KAMPUNG("Kampung" en "Village"),
    ;

    val nama by nama
}

/**
 * Peta yang sedang disunting, digambar sama seperti di permainan. Satu jari memakai [alat], dua jari
 * selalu menggeser dan memperbesar. Dilihat dari jauh, petanya digambar sederhana supaya tetap lancar.
 */
class KanvasEditor(
    konteks: Context, private val gambar: Gambar, private val rancangan: Rancangan,
    /** Titik muncul atau kampung yang sudah ada diketuk. */
    private val titikDiketuk: (Int) -> Unit, private val kampungDiketuk: (Int) -> Unit,
    private val kabar: (String) -> Unit,
    /** Isi rancangan berubah, atau goresannya selesai. */
    private val berubah: () -> Unit,
) : View(konteks) {
    var alat = AlatEditor.GESER
    /** Lebar kuas dalam petak, selalu ganjil. */
    var garis = 3

    private val peta = rancangan.kanvas
    private val dp = resources.displayMetrics.density
    private val lukis = Lukis(dp)
    private val kamera = KameraIso(peta.lebar, peta.tinggi)
    private val tanah = LapisTanah(peta, gambar, { PotretJalan.kosong(peta) }) { postInvalidate() }
    private val catGambar = Paint(Paint.FILTER_BITMAP_FLAG or Paint.DITHER_FLAG)
    private val kotak = RectF()
    private val bentuk = Path()

    /** Peta sederhana untuk dilihat dari jauh. */
    private val jauh = Bitmap.createBitmap(peta.lebar, peta.tinggi, Bitmap.Config.ARGB_8888)
    private val piksel = IntArray(peta.lebar * peta.tinggi)
    private var jauhUsang = true
    private val miring = Matrix()
    private val nilaiMiring = FloatArray(9)

    // ---- Sentuhan ----

    /** Petak di bawah jari selagi menggores, untuk bayangan kuasnya. */
    private var jariX = -1
    private var jariY = -1
    private var menggores = false
    private var mulaiGores = 0L
    /** Dua jari sudah menyentuh: jari yang tersisa tidak melukis sampai semuanya diangkat. */
    private var duaJari = false
    private var tengahX = 0f
    private var tengahY = 0f
    private var tekanX = 0f
    private var tekanY = 0f
    private var tergeser = false

    private val cubit = ScaleGestureDetector(konteks, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(d: ScaleGestureDetector): Boolean {
            kamera.perbesar(d.scaleFactor, d.focusX, d.focusY)
            invalidate()
            return true
        }
    })

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (w == 0 || h == 0) return
        // Yang sedang melihat seluruh peta tetap melihat seluruhnya sesudah HP diputar.
        val utuh = oldw == 0 || kamera.skala <= kamera.skalaMin * 1.001f
        val muat = minOf(w.toFloat() / (peta.lebar + peta.tinggi), h * 2f / (peta.lebar + peta.tinggi)) * 0.96f
        kamera.aturLayar(w.toFloat(), h.toFloat(), minOf(muat, 14 * dp), 48 * dp)
        if (utuh) lihatSemua()
    }

    fun lihatSemua() {
        kamera.atur(peta.lebar / 2f, peta.tinggi / 2f, kamera.skalaMin)
        invalidate()
    }

    /** Dekatkan ke petak (x, y), mis. titik muncul yang bahannya kurang. */
    fun lihat(x: Int, y: Int) {
        kamera.atur(x + 0.5f, y + 0.5f, maxOf(kamera.skala, AMBANG_DEKAT * dp))
        invalidate()
    }

    /** Dipanggil sesudah isi rancangan diubah dari luar, mis. diurungkan. */
    fun segarkan() {
        jauhUsang = true
        invalidate()
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        cubit.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                duaJari = false
                tergeser = false
                tekanX = e.x
                tekanY = e.y
                tengahX = e.x
                tengahY = e.y
                if (alat.ubin != null) mulaiMenggores(e.x, e.y)
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                if (menggores) berhentiMenggores(batal = SystemClock.uptimeMillis() - mulaiGores < SALAH_SENTUH)
                duaJari = true
                catatTengah(e, -1)
            }
            MotionEvent.ACTION_POINTER_UP -> catatTengah(e, e.actionIndex)
            MotionEvent.ACTION_MOVE -> {
                if (hypot(e.x - tekanX, e.y - tekanY) > 8 * dp) tergeser = true
                if (menggores) for (i in 0..e.historySize) if (i < e.historySize) goreskan(e.getHistoricalX(i), e.getHistoricalY(i)) else goreskan(e.x, e.y)
                else if (duaJari || alat.ubin == null && tergeser) {
                    val x = tengahX
                    val y = tengahY
                    catatTengah(e, -1)
                    kamera.geser(tengahX - x, tengahY - y)
                    invalidate()
                }
            }
            MotionEvent.ACTION_UP -> {
                if (menggores) berhentiMenggores(batal = false)
                else if (!duaJari && !tergeser) ketuk(e.x, e.y)
                performClick()
            }
            MotionEvent.ACTION_CANCEL -> if (menggores) berhentiMenggores(batal = true)
        }
        return true
    }

    override fun performClick() = super.performClick()

    /** Titik tengah semua jari selain nomor [kecuali]. */
    private fun catatTengah(e: MotionEvent, kecuali: Int) {
        var x = 0f
        var y = 0f
        var n = 0
        for (i in 0 until e.pointerCount) if (i != kecuali) { x += e.getX(i); y += e.getY(i); n++ }
        if (n > 0) { tengahX = x / n; tengahY = y / n }
    }

    private fun petakX(px: Float, py: Float) = kotlin.math.floor(kamera.kePetaX(px, py)).toInt()
    private fun petakY(px: Float, py: Float) = kotlin.math.floor(kamera.kePetaY(px, py)).toInt()

    private fun mulaiMenggores(px: Float, py: Float) {
        menggores = true
        mulaiGores = SystemClock.uptimeMillis()
        jariX = petakX(px, py)
        jariY = petakY(px, py)
        rancangan.mulaiLangkah()
        rancangan.kuas(jariX, jariY, alat.ubin!!, garis)
        segarkan()
    }

    private fun goreskan(px: Float, py: Float) {
        val x = petakX(px, py)
        val y = petakY(px, py)
        if (x == jariX && y == jariY) return
        rancangan.garis(jariX, jariY, x, y, alat.ubin!!, garis)
        jariX = x
        jariY = y
        segarkan()
    }

    private fun berhentiMenggores(batal: Boolean) {
        menggores = false
        if (batal) rancangan.batalkanLangkah() else rancangan.selesaiLangkah()
        segarkan()
        berubah()
    }

    private fun ketuk(px: Float, py: Float) {
        val x = petakX(px, py)
        val y = petakY(px, py)
        val t = rancangan.titikDi(x, y)
        val k = rancangan.kampungDi(x, y)
        if (t >= 0) return titikDiketuk(t)
        if (k >= 0) return kampungDiketuk(k)
        val alasan = when (alat) {
            AlatEditor.TITIK -> rancangan.taruhTitik(x, y)
            AlatEditor.KAMPUNG -> rancangan.taruhKampung(x, y)
            else -> return
        }
        if (alasan != null) kabar(alasan) else {
            segarkan()
            berubah()
        }
    }

    // ---- Gambar ----

    override fun onDraw(c: Canvas) {
        c.drawColor(LUAR)
        val dekat = kamera.skala >= AMBANG_DEKAT * dp
        if (dekat) gambarDekat(c) else gambarJauh(c)
        for (k in rancangan.kampung) tandaiKampung(c, k.x, k.y, k.letak, dekat)
        rancangan.titik.forEachIndexed { i, t -> tandaiTitik(c, t.x, t.y, i + 1) }
        if (menggores) for ((x, y) in rancangan.kembar(jariX, jariY)) wajik(c, x - garis / 2f + 0.5f, y - garis / 2f + 0.5f, garis.toFloat(), Color.argb(230, 255, 240, 190), 1.5f)
        if (dekat && alat == AlatEditor.IKAN) postInvalidateDelayed(120)
    }

    private fun gambarJauh(c: Canvas) {
        if (jauhUsang) {
            LukisanPeta.isi(jauh, piksel) { x, y -> rancangan.ubin(x, y) ?: Ubin.LAUT }
            jauhUsang = false
        }
        val s = kamera.skala
        nilaiMiring[0] = s; nilaiMiring[1] = -s; nilaiMiring[2] = kamera.keLayarX(0f, 0f)
        nilaiMiring[3] = s / 2; nilaiMiring[4] = s / 2; nilaiMiring[5] = kamera.keLayarY(0f, 0f)
        nilaiMiring[6] = 0f; nilaiMiring[7] = 0f; nilaiMiring[8] = 1f
        miring.setValues(nilaiMiring)
        catGambar.isFilterBitmap = s > 4 * dp
        c.drawBitmap(jauh, miring, catGambar)
        catGambar.isFilterBitmap = true
        // Perubahannya sudah tergambar di sini; tanah yang rinci menyusul saat didekatkan.
    }

    private fun gambarDekat(c: Canvas) {
        tanah.gambar(c, kamera)
        tutupiLuar(c)
        val zoom = kamera.skala * 2 / Gambar.PETAK
        for ((i, k) in rancangan.kampung.withIndex()) sprite(c, gambar["halaman_kampung_${i % 3}"], k.x + 0.5f, k.y + 0.5f, zoom)
        // Dari belakang ke depan, sedikit melebihi layar supaya pohon di tepinya ikut tampak.
        val lebih = kamera.skala * 5
        val dAwal = maxOf(0, (kamera.kePetaX(0f, 0f) + kamera.kePetaY(0f, 0f)).toInt() - 2)
        val dAkhir = minOf(peta.lebar + peta.tinggi - 2, (kamera.kePetaX(0f, height + lebih) + kamera.kePetaY(0f, height + lebih)).toInt())
        val sAwal = (kamera.kePetaX(0f, 0f) - kamera.kePetaY(0f, 0f)).toInt() - 2
        val sAkhir = (kamera.kePetaX(width.toFloat(), 0f) - kamera.kePetaY(width.toFloat(), 0f)).toInt() + 2
        for (d in dAwal..dAkhir) for (s in sAwal..sAkhir) {
            if ((d + s) and 1 != 0) continue
            val x = (d + s) / 2
            val y = (d - s) / 2
            if (rancangan.diPeta(x, y)) benda(c, x, y, zoom)
        }
        for (k in rancangan.kampung) for (b in k.letak.benda.sortedBy { it.x + it.y }) sprite(c, when (b.gambar) {
            "balai" -> gambar["balai_kampung_${k.letak.rupa}"]
            "barang" -> gambar["barang_${k.kode}"]
            else -> gambar.gedung(JenisBangunan.RUMAH, RupaKerajaan.dari(k.letak.rupa), if (b.gambar == "rumah_1") 1 else 0)
        }, b.x + 0.5f, b.y + 0.5f, zoom)
    }

    /** Laut di luar tepi peta digelapkan, supaya batasnya jelas. */
    private fun tutupiLuar(c: Canvas) {
        bentuk.rewind()
        bentuk.fillType = Path.FillType.INVERSE_WINDING
        jejak(0f, 0f, peta.lebar.toFloat(), peta.tinggi.toFloat())
        lukis.cat.style = Paint.Style.FILL
        lukis.cat.color = LUAR
        c.drawPath(bentuk, lukis.cat)
        bentuk.fillType = Path.FillType.WINDING
    }

    /** Pohon, tambang, semak, dan ikan, dengan letak dan ragam yang sama seperti di permainan. */
    private fun benda(c: Canvas, x: Int, y: Int, zoom: Float) {
        val medan = peta.medan(x, y)
        val sumber = peta.sumberDi(x, y)
        val acak = Peta.acak(x + 7, y + 13)
        val ragam = acak / 100
        val gunung = medan == Medan.GUNUNG
        val s = when {
            medan == Medan.LAUT -> if (sumber == null) return else gambar.ikan[ragam % gambar.ikan.size].let { it[((SystemClock.uptimeMillis() / 210 + acak) % it.size).toInt()] }
            gunung && (x + y) % 2 == 0 && acak % 100 < 80 -> (if (sumber == Sumber.EMAS) gambar.gunungEmas else gambar.gunung).let { it[ragam % it.size] }
            gunung -> (if (sumber == Sumber.EMAS) gambar.emas else gambar.batu)[ragam % 3]
            sumber == Sumber.MAKANAN -> gambar.semak[ragam % gambar.semak.size]
            sumber == Sumber.EMAS -> gambar.emas[ragam % gambar.emas.size]
            sumber == Sumber.BATU -> gambar.batu[ragam % gambar.batu.size]
            sumber == Sumber.KAYU -> gambar.pohon[ragam % gambar.pohon.size]
            medan == Medan.PANTAI && acak % 100 < 18 -> gambar.kelapa[ragam % gambar.kelapa.size]
            else -> return
        }
        val gx = if (gunung || medan == Medan.LAUT) 0f else (acak / 7 % 25 - 12) / 100f
        val gy = if (gunung || medan == Medan.LAUT) 0f else (acak / 181 % 25 - 12) / 100f
        sprite(c, s, x + 0.5f + gx, y + 0.5f + gy, zoom)
    }

    private fun sprite(c: Canvas, s: Gambar.Sprite, x: Float, y: Float, zoom: Float) {
        val kiri = kamera.keLayarX(x, y) - s.jangkarX * zoom
        val atas = kamera.keLayarY(x, y) - s.jangkarY * zoom
        if (kiri > width || atas > height || kiri + s.lebar * zoom < 0 || atas + s.tinggi * zoom < 0) return
        val b = s.bitmap
        val isi = s.isi
        val sx = s.lebar * zoom / b.width
        val sy = s.tinggi * zoom / b.height
        kotak.set(kiri + isi.left * sx, atas + isi.top * sy, kiri + isi.right * sx, atas + isi.bottom * sy)
        c.drawBitmap(b, isi, kotak, catGambar)
    }

    private fun jejak(x: Float, y: Float, lebar: Float, tinggi: Float) {
        bentuk.moveTo(kamera.keLayarX(x, y), kamera.keLayarY(x, y))
        bentuk.lineTo(kamera.keLayarX(x + lebar, y), kamera.keLayarY(x + lebar, y))
        bentuk.lineTo(kamera.keLayarX(x + lebar, y + tinggi), kamera.keLayarY(x + lebar, y + tinggi))
        bentuk.lineTo(kamera.keLayarX(x, y + tinggi), kamera.keLayarY(x, y + tinggi))
        bentuk.close()
    }

    /** Garis tepi sebidang tanah persegi mulai dari petak (x, y). */
    private fun wajik(c: Canvas, x: Float, y: Float, sisi: Float, warna: Int, tebal: Float) {
        bentuk.rewind()
        jejak(x, y, sisi, sisi)
        val cat = lukis.cat
        cat.style = Paint.Style.STROKE
        cat.strokeWidth = tebal * dp
        cat.color = warna
        c.drawPath(bentuk, cat)
        cat.style = Paint.Style.FILL
    }

    private fun bidang(c: Canvas, x: Int, y: Int, jari: Int, warna: Int) {
        val sisi = jari * 2 + 1f
        bentuk.rewind()
        jejak((x - jari).toFloat(), (y - jari).toFloat(), sisi, sisi)
        lukis.cat.color = Color.argb(46, Color.red(warna), Color.green(warna), Color.blue(warna))
        c.drawPath(bentuk, lukis.cat)
        wajik(c, (x - jari).toFloat(), (y - jari).toFloat(), sisi, warna, 1.5f)
    }

    /** Tanah kota yang selalu lapang di sekitar titik muncul, dan nomornya. */
    private fun tandaiTitik(c: Canvas, x: Int, y: Int, nomor: Int) {
        bidang(c, x, y, StandarPeta.JARI_KERING, Gaya.TALI)
        val px = kamera.keLayarX(x + 0.5f, y + 0.5f)
        val py = kamera.keLayarY(x + 0.5f, y + 0.5f)
        val r = 13 * dp
        lukis.cat.color = Color.rgb(20, 14, 10)
        c.drawCircle(px, py, r + 2 * dp, lukis.cat)
        lukis.cat.color = Gaya.UTAMA
        c.drawCircle(px, py, r, lukis.cat)
        lukis.tulisan.textSize = 15 * dp
        lukis.tulisan.color = Gaya.TERANG
        c.drawText("$nomor", px, py + 5.4f * dp, lukis.tulisan)
    }

    private fun tandaiKampung(c: Canvas, x: Int, y: Int, letak: LetakKampung, dekat: Boolean) {
        bidang(c, x, y, LetakKampung.JARI_TANAH, Color.WHITE)
        val px = kamera.keLayarX(x + 0.5f, y + 0.5f)
        val py = kamera.keLayarY(x + 0.5f, y + 0.5f)
        if (!dekat) {
            for ((s, w) in listOf(7f * dp to Color.BLACK, 5.2f * dp to Color.WHITE)) {
                lukis.cat.color = w
                lukis.segitiga(c, px - s, py, px + s, py, px, py - s)
                lukis.segitiga(c, px - s, py, px + s, py, px, py + s)
            }
            return
        }
        lukis.tulisan.textSize = 12 * dp
        val atas = py + kamera.skala * 3.4f
        val setengah = lukis.tulisan.measureText(letak.nama) / 2 + 6 * dp
        lukis.cat.color = Color.argb(200, 30, 22, 16)
        c.drawRoundRect(px - setengah, atas, px + setengah, atas + 18 * dp, 9 * dp, 9 * dp, lukis.cat)
        lukis.tulisan.color = Gaya.TERANG
        c.drawText(letak.nama, px, atas + 13 * dp, lukis.tulisan)
    }

    private companion object {
        val LUAR = Color.rgb(28, 66, 72)
        /** Mulai sedekat ini (dp tiap setengah petak) petanya digambar seperti di permainan. */
        const val AMBANG_DEKAT = 11f
        /** Jari kedua yang menyusul secepat ini (milidetik) berarti pemain hendak mencubit, bukan melukis. */
        const val SALAH_SENTUH = 220L
    }
}
