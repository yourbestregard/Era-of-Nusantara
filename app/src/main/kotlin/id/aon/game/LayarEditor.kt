package id.aon.game

import android.app.Activity
import android.content.res.Configuration
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.WindowInsets
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import id.aon.inti.Cermin
import id.aon.inti.Medan
import id.aon.inti.PetaBuatan
import id.aon.inti.Rancangan
import id.aon.inti.StandarPeta
import id.aon.inti.dwi

/**
 * Editor peta: palet kuas, kanvas, dan tombol untuk memeriksa, mencoba, menyimpan, dan mengirim. Aturan
 * melukisnya ada di [Rancangan]; di sini hanya tombol-tombolnya. Pekerjaan yang belum disimpan ditaruh
 * di draf setiap kali berubah, supaya tidak hilang bila gamenya ditutup sistem.
 */
class LayarEditor(
    private val layar: Activity, private val gambar: Gambar, private val koleksi: KoleksiPeta,
    private val rancangan: Rancangan,
    /** Kode, judul, dan pembuatnya; isinya diabaikan. */
    asal: PetaBuatan,
    /** Mainkan peta yang sudah disimpan ini. */
    private val coba: (PetaBuatan) -> Unit,
    private val kembali: () -> Unit,
) : LinearLayout(layar) {
    private val alat = Perabot(layar)
    private val urusan = UrusanPeta(layar, koleksi)
    private fun px(n: Int) = alat.px(n)

    private var kode = asal.kode
    private var judul = asal.judul
    private var pembuat = asal.pembuat
    /** [Rancangan.perubahan] saat terakhir disimpan; -1 = belum pernah. */
    private var tersimpan = if (asal.kode.length > PetaBuatan.LOKAL.length && koleksi.gudang.draf?.kode != asal.kode) rancangan.perubahan else -1

    private val kanvas = KanvasEditor(layar, gambar, rancangan, ::menuTitik, ::menuKampung, urusan::kabar) { berubah() }
    private val kepala = LinearLayout(layar)
    private val palet = LinearLayout(layar).apply { orientation = VERTICAL }
    private val tulisJudul = UrusanPeta.satuBaris(alat.teks("", 15.5f, tebal = true))
    private val tulisKeadaan = UrusanPeta.satuBaris(alat.teks("", 11.5f, Gaya.REDUP))
    private val petunjuk = alat.teks("", 12.5f).apply {
        gravity = Gravity.CENTER
        background = alat.latar(Gaya.PANEL)
        setPadding(px(10), px(5), px(10), px(6))
    }
    private lateinit var tombolUrung: View
    private lateinit var tombolUlang: View
    private lateinit var tombolPeriksa: TextView
    private val bingkai = FrameLayout(layar)
    /** Arah layar saat bagiannya terakhir diletakkan. */
    private var arah = 0

    private val utas = Handler(Looper.getMainLooper())
    private val periksaNanti = Runnable { periksa() }
    private var syarat = emptyList<StandarPeta.Syarat>()
    private var nomorPeriksa = 0

    init {
        setBackgroundColor(Gaya.KAIN)
        bingkai.addView(kanvas, FrameLayout.LayoutParams(MATCH_PARENT, MATCH_PARENT))
        bingkai.addView(petunjuk, FrameLayout.LayoutParams(WRAP_CONTENT, WRAP_CONTENT, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL).apply { setMargins(px(8), 0, px(8), px(8)) })
        val semua = alat.tombol("⛶", wadah = LinearLayout(layar)) { kanvas.lihatSemua() }.apply {
            contentDescription = dwi("Lihat seluruh peta", "See the whole map")
            textSize = 18f
            setPadding(0, 0, 0, 0)
        }
        (semua.parent as ViewGroup).removeView(semua)
        bingkai.addView(semua, FrameLayout.LayoutParams(px(44), px(44), Gravity.TOP or Gravity.END).apply { setMargins(0, px(8), px(8), 0) })
        susunKepala()
        kanvas.alat = if (rancangan.titik.isEmpty()) AlatEditor.TANAH else AlatEditor.GESER
        tata(resources.configuration)
        perbarui()
        periksa()
    }

    private val mendatar get() = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private fun tata(k: Configuration) {
        arah = k.orientation
        removeAllViews()
        fun lepas(v: View) = v.also { (it.parent as? ViewGroup)?.removeView(it) }
        susunPalet(k.orientation == Configuration.ORIENTATION_LANDSCAPE)
        if (k.orientation == Configuration.ORIENTATION_LANDSCAPE) {
            orientation = HORIZONTAL
            addView(ScrollView(layar).apply { isVerticalScrollBarEnabled = false; addView(lepas(palet)) }, LayoutParams(px(180), MATCH_PARENT))
            addView(LinearLayout(layar).apply {
                orientation = VERTICAL
                addView(lepas(kepala), LayoutParams(MATCH_PARENT, WRAP_CONTENT))
                addView(lepas(bingkai), LayoutParams(MATCH_PARENT, 0, 1f))
            }, LayoutParams(0, MATCH_PARENT, 1f))
        } else {
            orientation = VERTICAL
            addView(lepas(kepala), LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            addView(lepas(bingkai), LayoutParams(MATCH_PARENT, 0, 1f))
            addView(lepas(palet), LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        }
    }

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        @Suppress("DEPRECATION")
        setPadding(insets.systemWindowInsetLeft, insets.systemWindowInsetTop, insets.systemWindowInsetRight, insets.systemWindowInsetBottom)
        return super.onApplyWindowInsets(insets)
    }

    override fun onConfigurationChanged(baru: Configuration) {
        super.onConfigurationChanged(baru)
        tata(baru)
        perbarui()
    }

    /** Selama tidak tampil, mis. saat petanya dicoba, layar ini tidak dikabari bahwa HP diputar. */
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        val k = resources.configuration
        if (arah != k.orientation) dispatchConfigurationChanged(k)
    }

    // ---- Kepala ----

    private fun susunKepala() {
        kepala.gravity = Gravity.CENTER_VERTICAL
        kepala.background = alat.latar(Gaya.PANEL)
        kepala.setPadding(px(2), px(5), px(8), px(7))
        fun ikon(tulisan: String, arti: String, aksi: () -> Unit) = alat.kecil(kepala, tulisan, 38, aksi = aksi).apply {
            contentDescription = arti
            textSize = 17f
        }
        ikon("‹", dwi("Kembali", "Back")) { keluar() }
        kepala.addView(LinearLayout(layar).apply {
            orientation = VERTICAL
            setPadding(px(8), 0, 0, 0)
            addView(tulisJudul)
            addView(tulisKeadaan)
            contentDescription = dwi("Ubah judul dan nama pembuat", "Change title and author")
            setOnClickListener { ubahJudul() }
        }, LayoutParams(0, WRAP_CONTENT, 1f))
        tombolUrung = ikon("↶", dwi("Urungkan", "Undo")) { if (rancangan.urungkan()) { kanvas.segarkan(); berubah() } }
        tombolUlang = ikon("↷", dwi("Ulangi", "Redo")) { if (rancangan.ulangi()) { kanvas.segarkan(); berubah() } }
        tombolPeriksa = alat.kecil(kepala, dwi("Periksa", "Check"), 76) { tampilkanSyarat() }
        alat.kecil(kepala, dwi("Menu", "Menu"), 52, utama = true) { menu() }
    }

    /** Sesudah isinya berubah: tombol, draf, dan pemeriksaan standarnya menyusul. */
    private fun berubah() {
        perbarui()
        utas.removeCallbacks(periksaNanti)
        utas.postDelayed(periksaNanti, JEDA_PERIKSA)
    }

    private val sudahDisimpan get() = tersimpan == rancangan.perubahan

    private fun perbarui() {
        tulisJudul.text = judul.ifEmpty { dwi("Tanpa judul", "Untitled") }
        tulisKeadaan.text = dwi("${ukuranPeta(rancangan.lebar, rancangan.tinggi)} · ${rancangan.titik.size} titik", "${ukuranPeta(rancangan.lebar, rancangan.tinggi)} · ${rancangan.titik.size} ${if (rancangan.titik.size == 1) "point" else "points"}") + if (sudahDisimpan) dwi(" · tersimpan", " · saved") else ""
        tombolUrung.aktif(rancangan.bisaUrung)
        tombolUlang.aktif(rancangan.bisaUlang)
        val a = kanvas.alat
        petunjuk.text = when {
            a == AlatEditor.GESER -> dwi("Geser peta dengan satu jari. Ketuk titik muncul atau kampung untuk mengaturnya.", "Move the map with one finger. Tap a starting point or village to edit it.")
            a == AlatEditor.TITIK -> dwi("Ketuk peta untuk menaruh titik muncul. Kerajaan mana pun boleh memilihnya.", "Tap the map to place a starting point. Any kingdom may choose it.")
            a == AlatEditor.KAMPUNG -> dwi("Ketuk peta untuk menaruh kampung merdeka. Boleh juga tanpa kampung.", "Tap the map to place a free village. Villages are optional.")
            a == AlatEditor.IKAN -> dwi("Ikan hanya bisa ditaruh di laut.", "Fish can only be placed in the sea.")
            else -> dwi("Usap dengan satu jari untuk melukis, dua jari untuk menggeser dan memperbesar.", "Swipe with one finger to paint, two fingers to move and zoom.")
        }
    }

    private fun View.aktif(nyala: Boolean) {
        isEnabled = nyala
        alpha = if (nyala) 1f else 0.4f
    }

    // ---- Palet ----

    private fun susunPalet(tegakLurus: Boolean) {
        palet.removeAllViews()
        palet.background = alat.latar(Gaya.PANEL)
        palet.setPadding(px(5), px(4), px(5), px(7))
        val perBaris = if (tegakLurus) 3 else 6
        for (deret in AlatEditor.values().toList().chunked(perBaris)) {
            val baris = LinearLayout(layar)
            for (a in deret) {
                val nyala = a == kanvas.alat
                val b = LinearLayout(layar).apply {
                    orientation = VERTICAL
                    gravity = Gravity.CENTER
                    background = alat.latar(if (nyala) Gaya.UTAMA else Gaya.TOMBOL)
                    contentDescription = a.nama
                    setOnClickListener { kanvas.alat = a; kanvas.invalidate(); tata(resources.configuration); perbarui() }
                    addView(IkonAlat(layar, a, gambar, nyala), LayoutParams(px(34), px(27)))
                    addView(alat.teks(if (a == AlatEditor.TITIK) dwi("Titik", "Point") else a.nama, if (a.nama.length > 7) 9.5f else 11f, if (nyala) Gaya.TERANG else Gaya.TEKS, tebal = true).apply { maxLines = 1; gravity = Gravity.CENTER })
                }
                baris.addView(b, LayoutParams(0, px(50), 1f).apply { setMargins(px(2), px(2), px(2), px(2)) })
            }
            palet.addView(baris, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        }
        fun pilihan(judul: String, wadah: LinearLayout, lebar: Int) = wadah.addView(alat.teks(judul, 12f, Gaya.REDUP), LayoutParams(px(lebar), WRAP_CONTENT).apply { marginStart = px(4) })
        val kuas = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
        val cermin = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
        val dipakai = kanvas.alat.ubin != null
        pilihan(dwi("Kuas", "Brush"), kuas, 34)
        for (g in LEBAR_KUAS) alat.kecil(kuas, "$g", if (tegakLurus) 26 else 34, utama = kanvas.garis == g && dipakai, nyala = dipakai) {
            kanvas.garis = g
            tata(resources.configuration)
        }.apply { contentDescription = dwi("Kuas selebar $g petak", "Brush $g tiles wide"); (layoutParams as MarginLayoutParams).apply { marginStart = px(3); height = px(34) } }
        pilihan(dwi("Cermin", "Mirror"), cermin, 42)
        alat.kecil(cermin, rancangan.cermin.nama, 104, utama = rancangan.cermin != Cermin.TIDAK) { pilihCermin() }.apply { layoutParams.height = px(34) }
        if (tegakLurus) {
            palet.addView(kuas, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            palet.addView(cermin, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = px(3) })
        } else palet.addView(LinearLayout(layar).apply {
            gravity = Gravity.CENTER_VERTICAL
            addView(kuas, LayoutParams(0, WRAP_CONTENT, 1f))
            addView(cermin)
        }, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
    }

    private fun pilihCermin() {
        val panel = Panel(layar, dwi("Cermin", "Mirror"))
        panel.isi.addView(panel.teks(dwi("Yang kamu lukis ikut dilukis di sisi lain, supaya semua pemain mendapat tanah yang sama.", "What you paint is also painted on the other side, so every player gets the same land."), 13f, Gaya.REDUP))
        for (c in Cermin.values()) if (c != Cermin.EMPAT || rancangan.lebar == rancangan.tinggi) panel.tombol(c.nama, utama = c == rancangan.cermin) {
            rancangan.cermin = c
            panel.tutup()
            tata(resources.configuration)
        }
        panel.tampil(320)
    }

    // ---- Titik muncul dan kampung ----

    private fun menuTitik(nomor: Int) {
        val panel = Panel(layar, dwi("Titik muncul ${nomor + 1}", "Starting point ${nomor + 1}"))
        panel.isi.addView(panel.teks(dwi("Tempat satu kerajaan memulai permainan.", "Where one kingdom begins the game."), 13f, Gaya.REDUP))
        panel.tombol(dwi("Hapus titik ini", "Delete this point"), utama = true) { panel.tutup(); rancangan.buangTitik(nomor); kanvas.segarkan(); berubah() }
        panel.tombol(dwi("Batal", "Cancel")) { panel.tutup() }
        panel.tampil(320)
    }

    private fun menuKampung(nomor: Int) {
        val k = rancangan.kampung[nomor].letak
        val panel = Panel(layar, dwi("Kampung ${k.nama}", "Village of ${k.nama}"))
        panel.isi.addView(panel.teks(dwi("Penghasil ${k.barang}. Kerajaan yang merangkulnya mendapat ${k.hasil}.", "Produces ${k.barang}. The kingdom that befriends it receives ${k.hasil}."), 13f, Gaya.REDUP))
        panel.tombol(dwi("Ganti dengan kampung lain", "Replace with another village"), utama = true) { panel.tutup(); rancangan.gantiKampung(nomor); kanvas.segarkan(); berubah(); menuKampung(nomor) }
        panel.tombol(dwi("Hapus kampung ini", "Delete this village")) { panel.tutup(); rancangan.buangKampung(nomor); kanvas.segarkan(); berubah() }
        panel.tombol(dwi("Selesai", "Done")) { panel.tutup() }
        panel.tampil(340)
    }

    // ---- Memeriksa ----

    /** Periksa standarnya di utas latar; hasilnya tampak di tombol Periksa. */
    private fun periksa() {
        val ini = ++nomorPeriksa
        val p = jadi()
        val belum = !sudahDisimpan && rancangan.perubahan > 0
        LapisTanah.diLatar {
            val hasil = StandarPeta.periksa(p)
            // Dimampatkan di sini supaya menyimpannya nanti hanya sekejap.
            if (belum) p.isi
            utas.post {
                if (ini != nomorPeriksa) return@post
                tandaiSyarat(hasil)
                if (belum && !sudahDisimpan) simpanDraf(p)
            }
        }
    }

    private fun tandaiSyarat(hasil: List<StandarPeta.Syarat>) {
        syarat = hasil
        val kurang = hasil.count { !it.terpenuhi }
        tombolPeriksa.text = if (kurang == 0) dwi("✓ Lengkap", "✓ Complete") else dwi("$kurang kurang", "$kurang missing")
        alat.warnai(tombolPeriksa, if (kurang == 0) Perabot.SIAP else Perabot.JINGGA)
    }

    private fun tampilkanSyarat() {
        utas.removeCallbacks(periksaNanti)
        ++nomorPeriksa
        tandaiSyarat(StandarPeta.periksa(jadi()))
        urusan.tampilkanSyarat(syarat, ::lengkapi)
    }

    private fun lengkapi() {
        rancangan.lengkapi()
        kanvas.segarkan()
        berubah()
        val sisa = StandarPeta.periksa(jadi()).filter { !it.terpenuhi }
        urusan.kabar(if (sisa.isEmpty()) dwi("Semua syarat terpenuhi", "All requirements are met") else dwi("Masih perlu kamu perbaiki: ${sisa.joinToString(", ") { it.nama.lowercase() }}", "You still need to fix: ${sisa.joinToString(", ") { it.nama.lowercase() }}"))
        sisa.firstOrNull()?.kurang?.firstOrNull()?.let { rancangan.titik.getOrNull(it) }?.let { kanvas.lihat(it.x, it.y) }
    }

    // ---- Menyimpan ----

    private fun jadi() = rancangan.jadi(kode, judul, pembuat)

    private fun simpanDraf(p: PetaBuatan) = try { koleksi.gudang.draf = p } catch (_: java.io.IOException) { }

    /** Dipanggil saat aplikasinya ditinggalkan. */
    fun amankan() { if (!sudahDisimpan && rancangan.perubahan > 0) simpanDraf(jadi()) }

    private fun simpan(p: PetaBuatan): PetaBuatan? = try {
        koleksi.gudang.simpan(p, koleksi.gudang.milik(p.kode)?.terkirim).also(::terimaSimpanan)
    } catch (_: java.io.IOException) {
        urusan.kabar(dwi("Gagal menyimpan. Periksa ruang kosong di HP", "Could not save. Check the free space on your phone"))
        null
    }

    private fun terimaSimpanan(p: PetaBuatan) {
        kode = p.kode
        judul = p.judul
        pembuat = p.pembuat
        tersimpan = rancangan.perubahan
        koleksi.gudang.draf = null
        perbarui()
    }

    /** Simpan, menanyakan judul dan pembuatnya bila belum ada, lalu [lanjut]. */
    private fun simpanLalu(lanjut: (PetaBuatan) -> Unit) {
        if (judul.isNotEmpty() && pembuat.isNotEmpty()) simpan(jadi())?.let(lanjut)
        else urusan.tanyaJudul(jadi(), dwi("Simpan", "Save")) { p -> simpan(p)?.let(lanjut) }
    }

    private fun ubahJudul() = urusan.tanyaJudul(jadi(), dwi("Simpan", "Save")) { p -> if (simpan(p) != null) urusan.kabar(dwi("Tersimpan di Buatanku", "Saved in My maps")) }

    private fun menu() {
        val panel = Panel(layar, dwi("Menu editor", "Editor menu"))
        fun pilihan(tulisan: String, utama: Boolean = false, aksi: () -> Unit) = panel.tombol(tulisan, utama) { panel.tutup(); aksi() }
        pilihan(dwi("Simpan", "Save"), utama = true) { simpanLalu { urusan.kabar(dwi("Tersimpan di Buatanku", "Saved in My maps")) } }
        pilihan(dwi("Coba main", "Try it out")) {
            val hasil = StandarPeta.periksa(jadi())
            if (hasil.any { !it.terpenuhi }) urusan.tampilkanSyarat(hasil, ::lengkapi) else simpanLalu(coba)
        }
        pilihan(dwi("Kirim ke komunitas", "Send to the community")) {
            val hasil = StandarPeta.periksa(jadi())
            if (hasil.any { !it.terpenuhi }) urusan.tampilkanSyarat(hasil, ::lengkapi)
            else urusan.kirim(jadi(), ::terimaSimpanan)
        }
        pilihan(dwi("Ubah judul dan pembuat", "Change title and author")) { ubahJudul() }
        pilihan(dwi("Keluar dari editor", "Leave the editor")) { keluar() }
        panel.tombol(dwi("Lanjut menyunting", "Keep editing")) { panel.tutup() }
        panel.tampil(340)
    }

    /** Tombol kembali. Yang belum disimpan ditanyakan dulu. */
    fun keluar() {
        if (sudahDisimpan || rancangan.perubahan == 0 && koleksi.gudang.draf == null) return tutup()
        val panel = Panel(layar, dwi("Simpan petanya dulu?", "Save the map first?"))
        panel.tombol(dwi("Simpan lalu keluar", "Save and leave"), utama = true) { panel.tutup(); simpanLalu { tutup() } }
        panel.tombol(dwi("Keluar tanpa menyimpan", "Leave without saving")) { panel.tutup(); buang() }
        panel.tombol(dwi("Lanjut menyunting", "Keep editing")) { panel.tutup() }
        panel.tampil(340)
    }

    private fun buang() {
        tersimpan = rancangan.perubahan
        nomorPeriksa++
        koleksi.gudang.draf = null
        tutup()
    }

    private fun tutup() {
        utas.removeCallbacks(periksaNanti)
        kembali()
    }

    private companion object {
        val LEBAR_KUAS = intArrayOf(1, 3, 5, 9)
        /** Milidetik sesudah perubahan terakhir sampai petanya diperiksa. */
        const val JEDA_PERIKSA = 500L
    }
}

/** Gambar kecil satu alat di palet editor. */
private class IkonAlat(konteks: android.content.Context, private val alat: AlatEditor, private val gambar: Gambar, private val nyala: Boolean) : View(konteks) {
    private val cat = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
    private val tujuan = RectF()
    private val bentuk = Path()

    override fun onDraw(c: Canvas) {
        val l = width.toFloat()
        val t = height.toFloat()
        when (alat) {
            AlatEditor.GESER -> panah(c, l / 2, t / 2, t * 0.46f)
            AlatEditor.TITIK -> {
                cat.color = Color.rgb(20, 14, 10)
                c.drawCircle(l / 2, t / 2, t * 0.46f, cat)
                cat.color = Gaya.TALI
                c.drawCircle(l / 2, t / 2, t * 0.38f, cat)
                cat.color = Color.rgb(20, 14, 10)
                cat.textAlign = Paint.Align.CENTER
                cat.typeface = Huruf.TEBAL
                cat.textSize = t * 0.56f
                c.drawText("1", l / 2, t * 0.7f, cat)
            }
            AlatEditor.TANAH -> ubin(c, Medan.DATARAN)
            AlatEditor.SUNGAI -> ubin(c, Medan.SUNGAI)
            AlatEditor.LAUT -> ubin(c, Medan.LAUT)
            AlatEditor.HUTAN -> sprite(c, gambar.pohon[0])
            AlatEditor.GUNUNG -> sprite(c, gambar.gunung[0])
            AlatEditor.SEMAK -> sprite(c, gambar.semak[0])
            AlatEditor.EMAS -> sprite(c, gambar.emas[0])
            AlatEditor.BATU -> sprite(c, gambar.batu[0])
            AlatEditor.IKAN -> sprite(c, gambar.ikan[0][4])
            AlatEditor.KAMPUNG -> sprite(c, gambar["balai_kampung_majapahit"])
        }
    }

    private fun ubin(c: Canvas, m: Medan) {
        val b = gambar.petak[m.ordinal][0]
        val s = minOf(width.toFloat() / b.width, height.toFloat() / b.height)
        tujuan.set((width - b.width * s) / 2, (height - b.height * s) / 2, (width + b.width * s) / 2, (height + b.height * s) / 2)
        c.drawBitmap(b, null, tujuan, cat)
    }

    private fun sprite(c: Canvas, sp: Gambar.Sprite) {
        val isi = sp.isi
        val s = minOf(width.toFloat() / isi.width(), height.toFloat() / isi.height())
        tujuan.set((width - isi.width() * s) / 2, (height - isi.height() * s) / 2, (width + isi.width() * s) / 2, (height + isi.height() * s) / 2)
        c.drawBitmap(sp.bitmap, isi, tujuan, cat)
    }

    /** Empat panah menjauh dari tengah. */
    private fun panah(c: Canvas, x: Float, y: Float, r: Float) {
        cat.color = if (nyala) Gaya.TERANG else Gaya.TEKS
        for (i in 0 until 4) {
            c.save()
            c.rotate(i * 90f, x, y)
            c.drawRect(x - r * 0.1f, y - r * 0.7f, x + r * 0.1f, y, cat)
            bentuk.rewind()
            bentuk.moveTo(x, y - r)
            bentuk.lineTo(x - r * 0.32f, y - r * 0.6f)
            bentuk.lineTo(x + r * 0.32f, y - r * 0.6f)
            bentuk.close()
            c.drawPath(bentuk, cat)
            c.restore()
        }
    }
}
