package id.aon.game

import android.app.Activity
import android.content.Context
import android.content.res.Configuration
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.WindowInsets
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import id.aon.inti.Contoh
import id.aon.inti.DaftarKerajaan
import id.aon.inti.JenisUnit
import id.aon.inti.Nusantara
import id.aon.inti.PetaBuatan
import id.aon.inti.Tuah
import id.aon.inti.dwi

/**
 * Kerangka semua layar sebelum bermain, sendiri maupun bersama: kepala dengan tombol kembali, isi yang
 * digulir (satu kolom saat tegak, dua kolom saat mendatar), dan kaki yang selalu tampak.
 */
abstract class LayarBersiap(protected val layar: Activity) : LinearLayout(layar) {
    protected val alat = Perabot(layar)
    protected fun px(n: Int) = alat.px(n)
    protected val kaki = wadah()
    private var gulir = emptyList<ScrollView>()

    init {
        orientation = VERTICAL
        setBackgroundColor(Gaya.KAIN)
        setWillNotDraw(false)
    }

    private val catTali = Paint().apply { color = Gaya.TALI }

    /** Dua tali yang mengikat semua bilahnya; tampak di celah antarbilah. */
    override fun onDraw(c: Canvas) {
        for (x in intArrayOf(paddingLeft + px(24), width - paddingRight - px(27))) c.drawRect(x.toFloat(), 0f, x + 3f * px(1), height.toFloat(), catTali)
    }

    /** Isi kolom kiri dan kanan saat mendatar. */
    protected abstract fun duaKolom(): Pair<List<View>, List<View>>
    /** Isi dari atas ke bawah saat tegak; [Pair.first] tidak ikut digulir. */
    protected abstract fun satuKolom(): Pair<List<View>, List<View>>
    protected abstract fun kepala(): View

    protected fun wadah() = LinearLayout(layar).apply { orientation = VERTICAL }

    /** Satu bagian layar di bilahnya sendiri; tidak tampak selama isinya kosong. */
    protected fun lembar(tepi: Int = 12): LinearLayout = Lembar(layar).apply {
        background = alat.latar(Gaya.PANEL)
        setPadding(px(tepi), px(minOf(tepi, 4)), px(tepi), px(tepi))
    }

    private class Lembar(konteks: Context) : LinearLayout(konteks) {
        init { orientation = VERTICAL }
        override fun onMeasure(lebar: Int, tinggi: Int) = if (childCount == 0) setMeasuredDimension(MeasureSpec.getSize(lebar), 0) else super.onMeasure(lebar, tinggi)
    }

    /** Peta beserta keterangannya di satu bilah. */
    protected fun berbingkai(vararg isi: View) = lembar(6).apply {
        setPadding(px(6), px(6), px(6), px(4))
        for (v in isi) addView(v, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    /** Tombol di kiri dan judul di tengah, dengan keterangan kecil bila ada. */
    protected fun kepala(tombol: String, judul: String, bawah: String, tekan: () -> Unit) = LinearLayout(layar).apply {
        gravity = Gravity.CENTER_VERTICAL
        isBaselineAligned = false
        background = alat.latar(Gaya.PANEL, lubang = true)
        setPadding(px(28), px(5), px(28), px(7))
        alat.kecil(this, tombol, 0) { tekan() }.layoutParams = LayoutParams(WRAP_CONTENT, px(40))
        val tengah = wadah()
        tengah.addView(alat.teks(judul, 21f).apply {
            typeface = Huruf.JUDUL
            gravity = Gravity.CENTER
        }, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        if (bawah.isNotEmpty()) tengah.addView(alat.teks(bawah, 12f, Gaya.REDUP).apply { gravity = Gravity.CENTER }, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        addView(tengah, LayoutParams(0, WRAP_CONTENT, 1f).apply { marginStart = px(8) })
    }

    /** Kepala dan bagian yang tidak ikut digulir berjarak sama dari tepi layar. */
    protected fun pasangKepala(kepala: View) = addView(kepala, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { setMargins(px(12), px(8), px(12), 0) })

    /** Pilihan "Main sendiri" atau "Main bersama", sama di kedua layarnya. */
    protected fun deretMode(bersama: Boolean, pindah: () -> Unit) = wadah().also { w ->
        val kini = if (bersama) 1 else 0
        alat.deret(w, listOf(dwi("Main sendiri", "Single player"), dwi("Main bersama", "Multiplayer")), nyala = kini, ukuran = 14f) { if (it != kini) pindah() }
        w.setPadding(0, 0, 0, px(6))
    }

    /** Arah layar saat bagiannya terakhir diletakkan. */
    private var arah = Configuration.ORIENTATION_UNDEFINED

    /** Letakkan semua bagian menurut arah layar. */
    protected fun tata(k: Configuration = resources.configuration) {
        arah = k.orientation
        removeAllViews()
        for (g in gulir) (g.getChildAt(0) as ViewGroup).removeAllViews()
        (kaki.parent as? ViewGroup)?.removeView(kaki)
        fun lepas(v: View) = v.also { (it.parent as? ViewGroup)?.removeView(it) }
        pasangKepala(lepas(kepala()))
        fun kolom(isi: List<View>) = ScrollView(layar).apply {
            isFillViewport = true
            addView(wadah().apply {
                setPadding(px(12), 0, px(12), px(12))
                for (v in isi) addView(lepas(v), LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { if (v is Lembar) topMargin = px(8) })
            })
        }
        if (k.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            val (kiri, kanan) = duaKolom()
            gulir = listOf(kolom(kiri), kolom(kanan))
            val dua = LinearLayout(layar)
            for (g in gulir) dua.addView(g, LayoutParams(0, MATCH_PARENT, 1f))
            addView(dua, LayoutParams(MATCH_PARENT, 0, 1f))
        } else {
            val (tetap, isi) = satuKolom()
            for (v in tetap) addView(lepas(v), LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { marginStart = px(12); marginEnd = px(12) })
            gulir = listOf(kolom(isi))
            addView(gulir[0], LayoutParams(MATCH_PARENT, 0, 1f))
        }
        kaki.setPadding(px(12), 0, px(12), px(10))
        addView(kaki, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    protected val mendatar get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        @Suppress("DEPRECATION")
        setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
        return super.onApplyWindowInsets(insets)
    }

    override fun onConfigurationChanged(baru: Configuration) {
        super.onConfigurationChanged(baru)
        tata(baru)
    }

    /** Yang tidak sedang tampil tidak dikabari saat HP diputar, jadi diperiksa saat tampil lagi. */
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val k = resources.configuration
        if (arah != Configuration.ORIENTATION_UNDEFINED && arah != k.orientation) dispatchConfigurationChanged(k)
    }

    // ---- Kerajaan ----

    /** Kotak berisi gambar bangunan pusat, sejarah, dan kelebihan [kode]; tombolnya ditambahkan pemanggil. */
    protected fun kartuKerajaan(kode: String): LinearLayout {
        val p = DaftarKerajaan.dari(kode)!!
        val kotak = kotak()
        val atas = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
        atas.addView(gambarPusat(kode), LayoutParams(px(84), px(84)).apply { marginEnd = px(12) })
        val judul = wadah()
        judul.addView(alat.teks(p.nama, 21f).apply { typeface = Huruf.JUDUL })
        judul.addView(alat.teks("${p.pulau} · ${p.masa}", 12f, Gaya.REDUP))
        for (k in p.kelebihan.teks) judul.addView(alat.teks("★ $k", 13f, Gaya.AKSEN, tebal = true).apply { setPadding(0, px(3), 0, 0) })
        atas.addView(judul, LayoutParams(0, WRAP_CONTENT, 1f))
        kotak.addView(atas)
        for (j in JenisUnit.semuaKhas(kode)) kotak.addView(satuanKhas(kode, j))
        Tuah.dari(kode)?.let { kotak.addView(tuahCandi(it)) }
        kotak.addView(alat.teks(dwi("${p.sejarah} Bangunan pusatnya: ${p.pusat}.", "${p.sejarah} Its central building: ${p.pusat}."), 12.5f).apply {
            setPadding(0, px(8), 0, 0)
            setLineSpacing(0f, 1.1f)
        })
        return kotak
    }

    /** Semua kerajaan dalam satu deret, untuk peta yang bukan Nusantara. */
    protected fun deretKerajaan(ketuk: (String) -> Unit) = DeretKerajaan(layar, alat, { kode, jadi ->
        val ada = PUSAT[kode]
        if (ada != null) jadi(ada) else LapisTanah.diLatar {
            val b = Cuplikan(layar.assets, kode).pusat()
            post { PUSAT[kode] = b; jadi(b) }
        }
    }, ketuk)

    // ---- Peta ----

    /** Peta tempat bermain beserta tombol menggantinya; [ganti] null = hanya bisa dilihat. [p] null = Nusantara. */
    protected fun kartuPeta(p: PetaBuatan?, judul: String = p?.sebutan ?: "Nusantara", keterangan: String = keteranganPeta(p), ganti: (() -> Unit)?) = LinearLayout(layar).apply {
        gravity = Gravity.CENTER_VERTICAL
        background = alat.kartu()
        setPadding(px(10), px(8), px(10), px(8))
        val kecil = bingkaiPeta(layar, alat, p?.let(LukisanPeta::dari))
        if (p == null && judul == "Nusantara") LapisTanah.diLatar { PetaNusantara.lukisan.let { b -> post { kecil.setImageBitmap(b) } } }
        addView(kecil, LayoutParams(px(if (p == null) 72 else 48), px(48)).apply { marginEnd = px(10) })
        val tulisan = wadah()
        tulisan.addView(alat.teks(dwi("Peta: $judul", "Map: $judul"), 15f, tebal = true))
        tulisan.addView(alat.teks(keterangan, 12f, Gaya.REDUP))
        addView(tulisan, LayoutParams(0, WRAP_CONTENT, 1f))
        if (ganti != null) alat.kecil(this, dwi("Ganti peta", "Change map"), 96) { ganti() }
        layoutParams = LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { bottomMargin = px(6) }
    }

    protected fun keteranganPeta(p: PetaBuatan?) =
        if (p == null) dwi("Seluruh kepulauan, tiap kerajaan di tempat aslinya", "The whole archipelago, every kingdom in its real place") else dwi("Oleh ${p.pembuat} · ${p.titik.size} titik muncul · ${ukuranPeta(p.lebar, p.tinggi)}", "By ${p.pembuat} · ${p.titik.size} starting points · ${ukuranPeta(p.lebar, p.tinggi)}")

    /** Gambar, nama, dan kemampuan satuan khas kerajaan [kode]. */
    private fun satuanKhas(kode: String, j: JenisUnit) = barisKhas(
        KHAS.getOrPut(j) { Cuplikan(layar.assets, kode).ambil(Contoh.Orang(j)) },
        dwi("Satuan khas: ${j.nama}", "Unique unit: ${j.nama}"), dwi("${j.khas!!.asal} Kemampuannya: ${j.khas!!.teks}.", "${j.khas!!.asal} Its ability: ${j.khas!!.teks}."),
    )

    /** Lambang, kisah, dan pengaruh tuah kerajaan ini. */
    private fun tuahCandi(t: Tuah) = barisKhas(
        LAMBANG.getOrPut(t.kode) { layar.assets.open("gambar/tuah_${t.kode}.webp").use { BitmapFactory.decodeStream(it) } },
        dwi("Tuah candi: ${t.nama}", "Sacred power: ${t.nama}"), dwi("${t.kisah} Terbuka di Zaman ${Tuah.ZAMAN.nama}: ${t.jenis.arti}.", "${t.kisah} Unlocks in the ${Tuah.ZAMAN.nama} Age: ${t.jenis.arti}."),
    )

    private fun barisKhas(gambar: Bitmap?, judul: String, isi: String) = LinearLayout(layar).apply {
        gravity = Gravity.CENTER_VERTICAL
        background = alat.kartu()
        setPadding(px(8), px(6), px(10), px(6))
        addView(ImageView(layar).apply {
            setImageBitmap(gambar)
            scaleType = ImageView.ScaleType.FIT_CENTER
        }, LayoutParams(px(60), px(60)).apply { marginEnd = px(10) })
        val tulisan = wadah()
        tulisan.addView(alat.teks(judul, 13.5f, Gaya.AKSEN, tebal = true))
        tulisan.addView(alat.teks(isi, 12.5f).apply { setLineSpacing(0f, 1.08f) })
        addView(tulisan, LayoutParams(0, WRAP_CONTENT, 1f))
        layoutParams = LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = px(8) }
    }

    protected fun gambarPusat(kode: String) = ImageView(layar).apply {
        setImageBitmap(PUSAT.getOrPut(kode) { Cuplikan(layar.assets, kode).pusat() })
        scaleType = ImageView.ScaleType.FIT_CENTER
    }

    protected fun kotak() = wadah().apply {
        background = alat.latar(Gaya.PANEL)
        setPadding(px(12), px(10), px(12), px(12))
        layoutParams = LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = px(8) }
    }

    /** Titik berwarna kerajaannya, sama dengan di peta. */
    protected fun titik(kode: String) = View(layar).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(RupaKerajaan.dari(kode).warna)
            setStroke(px(1), Gaya.TEKS)
        }
        layoutParams = LayoutParams(px(16), px(16)).apply { marginEnd = px(10) }
    }

    /** Peta seluruh Nusantara yang bisa diketuk untuk melihat sebuah kerajaan. */
    protected class PetaPilih(konteks: Context, private val ketuk: (String) -> Unit) : View(konteks) {
        private val dp = resources.displayMetrics.density
        private val lukisan = PetaNusantara(dp, Lukis(dp))
        private var titik = emptyList<PetaNusantara.Titik>()
        private var dilihat = -1

        init {
            LapisTanah.diLatar {
                PetaNusantara.lukisan
                postInvalidate()
            }
        }

        fun tampilkan(dilihat: String, peran: (String) -> PetaNusantara.Peran) {
            titik = Nusantara.KERAJAAN.map { k -> PetaNusantara.Titik(k.x, k.y, k.nama, RupaKerajaan.dari(k.kode).warna, peran(k.kode)) }
            this.dilihat = Nusantara.KERAJAAN.indexOfFirst { it.kode == dilihat }
            invalidate()
        }

        override fun onMeasure(lebar: Int, tinggi: Int) {
            val l = MeasureSpec.getSize(lebar)
            setMeasuredDimension(l, l * Nusantara.TINGGI / Nusantara.LEBAR)
        }

        override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) = lukisan.atur(0f, 0f, w.toFloat(), h.toFloat())

        override fun onDraw(c: Canvas) = lukisan.gambar(c, if (PetaNusantara.siap) PetaNusantara.lukisan else null, titik, dilihat)

        override fun onTouchEvent(e: MotionEvent): Boolean {
            if (e.actionMasked == MotionEvent.ACTION_UP) {
                val i = lukisan.kena(titik, e.x, e.y)
                if (i >= 0) ketuk(Nusantara.KERAJAAN[i].kode)
                performClick()
            }
            return true
        }

        override fun performClick() = super.performClick()
    }

    private companion object {
        /** Gambar bangunan pusat yang sudah pernah dilihat, dipakai semua layar. */
        val PUSAT = HashMap<String, Bitmap?>()
        val KHAS = HashMap<JenisUnit, Bitmap?>()
        val LAMBANG = HashMap<String, Bitmap>()
    }
}
