package id.aon.game

import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.util.LruCache
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.widget.HorizontalScrollView
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import id.aon.inti.DaftarKerajaan
import id.aon.inti.PetaBuatan
import id.aon.inti.Ubin
import id.aon.inti.dwi

/** Gambar peta buatan dari atas, satu piksel tiap petak: untuk daftar peta, layar persiapan, dan editor. */
object LukisanPeta {
    private val tersimpan = LruCache<String, Bitmap>(80)
    private val EMAS = Color.rgb(248, 206, 48)
    private val BATU = Color.rgb(214, 214, 210)
    private val SEMAK = Color.rgb(196, 70, 92)
    private val IKAN = Color.rgb(150, 206, 226)

    fun dari(p: PetaBuatan): Bitmap = tersimpan["${p.kode} ${p.isi.hashCode()}"] ?: buat(p.lebar, p.tinggi, p::ubin).also { tersimpan.put("${p.kode} ${p.isi.hashCode()}", it) }

    fun buat(lebar: Int, tinggi: Int, ubin: (Int, Int) -> Ubin): Bitmap =
        Bitmap.createBitmap(lebar, tinggi, Bitmap.Config.ARGB_8888).also { isi(it, IntArray(lebar * tinggi), ubin) }

    /** Lukis ulang [ke]; [piksel] = larik kerja sebesar petanya. */
    fun isi(ke: Bitmap, piksel: IntArray, ubin: (Int, Int) -> Ubin) {
        val l = ke.width
        for (y in 0 until ke.height) for (x in 0 until l) piksel[y * l + x] = when (ubin(x, y)) {
            Ubin.EMAS -> EMAS
            Ubin.BATU -> BATU
            Ubin.SEMAK -> SEMAK
            Ubin.IKAN -> IKAN
            else -> PetaNusantara.warna(x, y) { a, b -> ubin(a, b).medan }
        }
        ke.setPixels(piksel, 0, l, 0, 0, l, ke.height)
    }
}

/** Peta buatan dengan titik munculnya yang bernomor; ketuk satu titik untuk memilihnya. Paling tinggi [tinggiMaks] dp dan setengah layar. */
class PetaTitik(konteks: Context, private val tinggiMaks: Int = 360, private val ketuk: ((Int) -> Unit)? = null) : View(konteks) {
    /** Kerajaan di sebuah titik; [kode] null = masih kosong. */
    class Isi(val kode: String?, val peran: PetaNusantara.Peran, val nama: String? = null)

    private val dp = resources.displayMetrics.density
    private val lukis = Lukis(dp)
    private var peta: PetaBuatan? = null
    private var lukisan: PetaNusantara? = null
    private var titik = emptyList<PetaNusantara.Titik>()
    private var dilihat = -1

    fun tampilkan(p: PetaBuatan, dilihat: Int = -1, isi: (Int) -> Isi = { KOSONG }) {
        if (peta?.lebar != p.lebar || peta?.tinggi != p.tinggi) {
            lukisan = PetaNusantara(dp, lukis, p.lebar, p.tinggi)
            aturLetak()
            requestLayout()
        }
        peta = p
        this.dilihat = dilihat
        titik = p.titik.mapIndexed { i, t ->
            val k = isi(i)
            PetaNusantara.Titik(
                t.x + 0.5f, t.y + 0.5f, k.kode?.let { k.nama ?: DaftarKerajaan.nama(it) } ?: "", k.kode?.let { RupaKerajaan.dari(it).warna } ?: BEBAS, k.peran, i + 1,
            )
        }
        contentDescription = dwi("Peta ${p.judul} dengan ${p.titik.size} titik muncul", "Map ${p.sebutan} with ${p.titik.size} starting points")
        invalidate()
    }

    override fun onMeasure(lebar: Int, tinggi: Int) {
        val l = MeasureSpec.getSize(lebar)
        val p = peta
        setMeasuredDimension(l, if (p == null) 0 else minOf(l * p.tinggi / p.lebar, (tinggiMaks * dp).toInt(), resources.displayMetrics.run { heightPixels * (if (widthPixels > heightPixels) 40 else 47) / 100 }) + (8 * dp).toInt())
    }

    // Tingginya mengikuti tinggi layar, jadi diukur lagi saat HP diputar walau lebarnya tetap.
    override fun onConfigurationChanged(baru: Configuration) {
        super.onConfigurationChanged(baru)
        requestLayout()
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) = aturLetak()
    private fun aturLetak() { lukisan?.atur(4 * dp, 4 * dp, width - 4 * dp, height - 4 * dp) }

    override fun onDraw(c: Canvas) {
        val p = peta ?: return
        val l = lukisan ?: return
        l.gambar(c, LukisanPeta.dari(p), titik, dilihat) {
            for (k in p.kampung) {
                val x = l.keLayarX(k.x + 0.5f)
                val y = l.keLayarY(k.y + 0.5f)
                for ((s, w) in listOf(4.2f * dp to Color.BLACK, 3f * dp to Color.WHITE)) {
                    lukis.cat.color = w
                    lukis.segitiga(c, x - s, y, x + s, y, x, y - s)
                    lukis.segitiga(c, x - s, y, x + s, y, x, y + s)
                }
            }
        }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        val tekan = ketuk ?: return false
        if (e.actionMasked == MotionEvent.ACTION_UP) {
            val i = lukisan?.kena(titik, e.x, e.y) ?: -1
            if (i >= 0) tekan(i)
            performClick()
        }
        return true
    }

    override fun performClick() = super.performClick()

    private companion object {
        val BEBAS = Color.rgb(62, 50, 40)
        val KOSONG = Isi(null, PetaNusantara.Peran.TERBUKA)
    }
}

/**
 * Semua kerajaan dalam satu deret yang digeser ke samping. Dipakai bila petanya bukan Nusantara, sebab
 * kerajaannya tidak punya tempat sendiri untuk diketuk.
 */
class DeretKerajaan(konteks: Context, private val alat: Perabot, private val gambar: (String, (Bitmap?) -> Unit) -> Unit, ketuk: (String) -> Unit) : HorizontalScrollView(konteks) {
    private class Butir(val kotak: LinearLayout, val nama: TextView, val tanda: View)
    private val isi = LinkedHashMap<String, Butir>()
    private var terakhir = ""

    init {
        isHorizontalScrollBarEnabled = false
        val baris = LinearLayout(konteks)
        for (p in DaftarKerajaan.semua) {
            val b = LinearLayout(konteks).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER_HORIZONTAL
                setPadding(alat.px(4), alat.px(6), alat.px(4), alat.px(6))
                setOnClickListener { ketuk(p.kode) }
                contentDescription = p.nama
            }
            val g = ImageView(konteks).apply { scaleType = ImageView.ScaleType.FIT_CENTER }
            gambar(p.kode) { g.setImageBitmap(it) }
            b.addView(g, LinearLayout.LayoutParams(alat.px(52), alat.px(46)))
            val bawah = LinearLayout(konteks).apply { gravity = Gravity.CENTER }
            val tanda = alat.bulatan(RupaKerajaan.dari(p.kode).warna)
            bawah.addView(tanda, LinearLayout.LayoutParams(alat.px(10), alat.px(10)).apply { marginEnd = alat.px(4) })
            val nama = alat.teks(p.nama, 11.5f).apply { maxLines = 1 }
            bawah.addView(nama)
            b.addView(bawah)
            baris.addView(b, LinearLayout.LayoutParams(alat.px(92), LinearLayout.LayoutParams.WRAP_CONTENT).apply { marginEnd = alat.px(6) })
            isi[p.kode] = Butir(b, nama, tanda)
        }
        addView(baris)
    }

    fun tampilkan(dilihat: String, peran: (String) -> PetaNusantara.Peran) {
        for ((kode, b) in isi) {
            val r = peran(kode)
            val ikut = r == PetaNusantara.Peran.SAYA || r == PetaNusantara.Peran.IKUT
            val isi = if (kode == dilihat) Gaya.UTAMA else if (ikut) Gaya.TOMBOL else Gaya.MATI
            b.kotak.background = alat.latar(isi)
            b.kotak.alpha = if (r == PetaNusantara.Peran.TIDAK_IKUT && kode != dilihat) 0.62f else 1f
            b.nama.setTextColor(if (r == PetaNusantara.Peran.SAYA && kode != dilihat) Gaya.AKSEN else Gaya.diAtas(isi))
            b.nama.typeface = if (ikut) Huruf.TEBAL else Huruf.ISI
        }
        if (dilihat != terakhir) {
            terakhir = dilihat
            isi[dilihat]?.kotak?.let { k -> post { smoothScrollTo(letak(k), 0) } }
        }
    }

    /** Geseran yang menaruh [k] di tengah. */
    private fun letak(k: View) = k.left - (width - k.width) / 2

    /** Yang dipilih kembali ke tengah saat HP diputar. */
    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w != oldw && oldw > 0) isi[terakhir]?.kotak?.let { k -> post { scrollTo(letak(k), 0) } }
    }
}

/** Ukuran peta dalam petak, tidak terpotong di ujung baris. */
fun ukuranPeta(lebar: Int, tinggi: Int) = "$lebar\u00a0×\u00a0$tinggi"

/** Gambar kecil peta di dalam bingkai. */
fun bingkaiPeta(konteks: Context, alat: Perabot, gambar: Bitmap?) = ImageView(konteks).apply {
    background = GradientDrawable().apply {
        setColor(PetaNusantara.LAUT)
        cornerRadius = alat.px(4).toFloat()
        setStroke(alat.px(1), Gaya.BINGKAI)
    }
    val t = alat.px(2)
    setPadding(t, t, t, t)
    setImageBitmap(gambar)
    scaleType = ImageView.ScaleType.FIT_CENTER
}
