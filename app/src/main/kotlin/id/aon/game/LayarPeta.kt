package id.aon.game

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import id.aon.inti.Nusantara
import id.aon.inti.PetaBawaan
import id.aon.inti.PetaBuatan
import id.aon.inti.Rancangan
import id.aon.inti.StandarPeta
import id.aon.inti.jaringan.LayananPeta
import id.aon.inti.jaringan.RingkasPeta

/**
 * Semua peta yang bisa dimainkan: bawaan game, kiriman pemain lain, dan buatan sendiri. Dibuka dari
 * layar awal, atau dari layar sebelum bermain untuk mengganti petanya.
 */
class LayarPeta(
    layar: Activity,
    private val koleksi: KoleksiPeta,
    /** Untuk room: hanya peta yang bisa diunduh semua pemainnya, dan tanpa editor. */
    private val untukRoom: Boolean,
    private var tab: Tab = Tab.BAWAAN,
    /** Dipanggil dengan peta yang dipilih; null = Nusantara. */
    private val pakai: (PetaBuatan?) -> Unit,
    /** Buka editor; kode peta barunya [PetaBuatan.LOKAL] saja. */
    private val bukaEditor: (Rancangan, PetaBuatan) -> Unit,
    val kembali: () -> Unit,
) : LayarBersiap(layar) {
    enum class Tab(val nama: String) { BAWAAN("Bawaan"), KOMUNITAS("Komunitas"), BUATANKU("Buatanku") }

    private val urusan = UrusanPeta(layar, koleksi)
    private val pilihTab = wadah()
    private val saring = wadah()
    private val daftar = wadah()
    private val kecil = HashMap<String, ImageView>()

    private var urut = LayananPeta.Urut.BARU
    private var kataCari = ""
    private var isi = ArrayList<RingkasPeta>()
    private var jumlah = 0
    private var keadaan = ""
    /** Menandai permintaan terakhir, supaya jawaban yang terlambat tidak menimpa. */
    private var permintaan = 0

    init {
        tata()
        buka(tab)
    }

    override fun kepala() = kepala("‹ Kembali", if (untukRoom) "Peta untuk room" else "Peta", "") { kembali() }
    override fun satuKolom() = listOf<View>(pilihTab, saring) to listOf<View>(daftar)
    override fun duaKolom() = listOf<View>(pilihTab, saring) to listOf<View>(daftar)

    private fun buka(t: Tab) {
        tab = t
        isi.clear()
        jumlah = 0
        keadaan = ""
        permintaan++
        susunTab()
        susunSaring()
        kaki.removeAllViews()
        if (!untukRoom) alat.tombol("Buat peta baru", utama = true, wadah = kaki) { urusan.buatBaru { r -> sunting(r, r.jadi(pembuat = koleksi.pembuat)) } }.apply {
            textSize = 16f
            minHeight = px(48)
            background = alat.latar(Gaya.UTAMA, 10, Gaya.EMAS)
        }
        if (t == Tab.KOMUNITAS || t == Tab.BUATANKU && untukRoom) minta(dariAwal = true)
        susunDaftar()
    }

    /** Buka editor. Pekerjaan lama yang belum disimpan tidak boleh tertimpa diam-diam. */
    private fun sunting(r: Rancangan, asal: PetaBuatan, draf: Boolean = false) {
        val lama = koleksi.gudang.draf
        if (draf || lama == null) return bukaEditor(r, asal)
        val panel = Panel(layar, "Ada peta yang belum disimpan")
        panel.isi.addView(panel.teks("\"${lama.judul.ifEmpty { "Peta tanpa judul" }}\" belum disimpan. Kalau membuka peta lain, perubahannya dibuang.", 13.5f))
        panel.tombol("Lanjutkan yang belum disimpan", utama = true) { panel.tutup(); bukaEditor(lama.rancangan(), lama) }
        panel.tombol("Buang dan buka yang ini") { panel.tutup(); koleksi.gudang.draf = null; bukaEditor(r, asal) }
        panel.tombol("Batal") { panel.tutup() }
        panel.tampil()
    }

    private fun susunTab() {
        pilihTab.removeAllViews()
        alat.deret(pilihTab, Tab.values().map { it.nama }, nyala = tab.ordinal, ukuran = 14f) { if (it != tab.ordinal) buka(Tab.values()[it]) }
        pilihTab.addView(alat.teks(when (tab) {
            Tab.BAWAAN -> "Ada di dalam game, bisa dimainkan tanpa internet."
            Tab.KOMUNITAS -> "Kiriman para pemain. Yang sudah pernah dimainkan bisa dibuka lagi tanpa internet."
            Tab.BUATANKU -> if (untukRoom) "Peta buatanmu yang sudah dikirim ke komunitas." else "Tersimpan di HP ini. Kirim ke komunitas supaya bisa dimainkan orang lain."
        }, 12f, Gaya.REDUP).apply { setPadding(px(2), px(7), px(2), px(4)) })
    }

    private fun susunSaring() {
        saring.removeAllViews()
        if (tab != Tab.KOMUNITAS) return
        val baris = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
        fun cari(e: EditText) {
            tutupPapanKetik(e)
            kataCari = e.text.toString().trim()
            minta(dariAwal = true)
            susunDaftar()
        }
        val isian = alat.isian("Cari judul atau pembuat", kataCari, 28, EditorInfo.IME_ACTION_SEARCH) { cari(it) }
        baris.addView(isian, LayoutParams(0, WRAP_CONTENT, 1f))
        alat.kecil(baris, "Cari", 64) { cari(isian) }
        saring.addView(baris, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        val semua = LayananPeta.Urut.values()
        alat.deret(saring, semua.map { it.nama }, nyala = urut.ordinal, ukuran = 12.5f) {
            urut = semua[it]
            susunSaring()
            minta(dariAwal = true)
            susunDaftar()
        }
    }

    private fun minta(dariAwal: Boolean) {
        val ini = ++permintaan
        if (dariAwal) isi.clear()
        keadaan = "Memuat…"
        val u = urut
        val c = kataCari
        val lewati = isi.size
        val milik = tab == Tab.BUATANKU
        koleksi.jalankan({ it.daftar(u, if (milik) "" else c, lewati, milik) }, { alasan ->
            if (ini == permintaan) { keadaan = alasan; susunDaftar() }
        }) { h ->
            if (ini != permintaan) return@jalankan
            isi.addAll(h.isi.filter { b -> isi.none { it.kode == b.kode } })
            jumlah = h.jumlah
            keadaan = ""
            susunDaftar()
        }
    }

    // ---- Daftar ----

    private fun susunDaftar() {
        daftar.removeAllViews()
        kecil.clear()
        when {
            tab == Tab.BAWAAN -> daftarBawaan()
            tab == Tab.BUATANKU && !untukRoom -> daftarBuatanku()
            else -> daftarServer()
        }
    }

    private fun daftarBawaan() {
        kartu(null, "Nusantara", "Peta utama game", "21 kerajaan di tempat aslinya · ${ukuranPeta(Nusantara.LEBAR, Nusantara.TINGGI)}") { rincian(null, null) }
        val kode = PetaBawaan.RESEP.map { PetaBuatan.BAWAAN + it.kode }
        for ((i, r) in PetaBawaan.RESEP.withIndex()) {
            kartu(kode[i], r.judul, r.gaya.arti, "${r.titik} titik muncul · ${ukuranPeta(r.sisi, r.sisi)}") { bukaRincian(kode[i], null) }
        }
        gambarkan(kode)
    }

    private fun daftarBuatanku() {
        val milik = koleksi.gudang.milik()
        koleksi.gudang.draf?.let { d ->
            val k = kartu(null, d.judul.ifEmpty { "Peta tanpa judul" }, "Belum disimpan", "Ketuk untuk melanjutkan menyunting", LukisanPeta.dari(d)) { sunting(d.rancangan(), d, draf = true) }
            k.background = alat.latar(Gaya.TOMBOL, 12, Gaya.EMAS)
        }
        if (milik.isEmpty() && koleksi.gudang.draf == null) return kosong("Belum ada peta buatanmu.\nKetuk \"Buat peta baru\" untuk mulai melukis.")
        for (m in milik) {
            val p = m.peta
            val lulus = StandarPeta.lulus(p)
            kartu(
                p.kode, p.judul, if (m.terkirim != null) "Sudah dikirim ke komunitas" else if (lulus) "Siap dimainkan" else "Belum memenuhi standar",
                "${p.titik.size} titik muncul · ${ukuranPeta(p.lebar, p.tinggi)}", LukisanPeta.dari(p),
            ) { rincian(p, null) }
        }
    }

    private fun daftarServer() {
        for (r in isi) kartuServer(r)
        gambarkan(isi.map { it.kode })
        when {
            keadaan == "Memuat…" -> kosong(keadaan)
            keadaan.isNotEmpty() -> {
                kosong(keadaan)
                alat.tombol("Coba lagi", wadah = daftar) { minta(dariAwal = false); susunDaftar() }
                if (isi.isEmpty() && !untukRoom) daftarUnduhan()
            }
            isi.isEmpty() -> kosong(when {
                tab == Tab.BUATANKU -> "Belum ada petamu di komunitas.\nBuat dan kirim dulu lewat menu Peta di layar awal."
                kataCari.isNotEmpty() -> "Tidak ada peta yang cocok dengan \"$kataCari\"."
                else -> "Belum ada kiriman.\nJadilah yang pertama mengirim peta."
            })
            isi.size < jumlah -> alat.tombol("Tampilkan lagi (${jumlah - isi.size})", wadah = daftar) { minta(dariAwal = false); susunDaftar() }
        }
    }

    private fun kartuServer(r: RingkasPeta) = kartu(
        r.kode, r.judul, "Oleh ${r.pembuat}" + if (r.milik) " (kamu)" else "",
        "${r.titik} titik muncul · ${ukuranPeta(r.lebar, r.tinggi)}" + if (r.dimainkan > 0) " · dimainkan ${r.dimainkan}×" else "",
    ) { bukaRincian(r.kode, r) }

    /** Tanpa internet: yang pernah diunduh masih bisa dimainkan sendiri. */
    private fun daftarUnduhan() {
        val ada = koleksi.gudang.unduhan().filter { kataCari.isEmpty() || it.judul.contains(kataCari, true) || it.pembuat.contains(kataCari, true) }
        if (ada.isEmpty()) return
        alat.bagian("Tersimpan di HP ini", daftar)
        for (p in ada) kartu(p.kode, p.judul, "Oleh ${p.pembuat}", "${p.titik.size} titik muncul · ${ukuranPeta(p.lebar, p.tinggi)}", LukisanPeta.dari(p)) { rincian(p, null) }
    }

    private fun gambarkan(kode: List<String>) = koleksi.gambarkan(kode) { p -> kecil[p.kode]?.setImageBitmap(LukisanPeta.dari(p)) }

    private fun kosong(pesan: String) = daftar.addView(kotak().apply {
        gravity = Gravity.CENTER
        setPadding(px(16), px(28), px(16), px(28))
        addView(alat.teks(pesan, 14f, Gaya.REDUP).apply { gravity = Gravity.CENTER })
    })

    private fun kartu(kode: String?, judul: String, tengah: String, bawah: String, gambar: Bitmap? = null, ketuk: () -> Unit): LinearLayout {
        val k = LinearLayout(layar).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = alat.latar(KOTAK, 12)
            setPadding(px(10), px(8), px(12), px(8))
            setOnClickListener { ketuk() }
        }
        val g = bingkaiPeta(layar, alat, gambar)
        if (kode != null) kecil[kode] = g
        else if (gambar == null) LapisTanah.diLatar { PetaNusantara.lukisan.let { b -> post { g.setImageBitmap(b) } } }
        k.addView(g, LayoutParams(px(64), px(64)).apply { marginEnd = px(12) })
        val t = wadah()
        t.addView(UrusanPeta.satuBaris(alat.teks(judul, 16f, Gaya.EMAS).apply { typeface = Typeface.DEFAULT_BOLD }))
        t.addView(alat.teks(tengah, 12.5f))
        t.addView(alat.teks(bawah, 12f, Gaya.REDUP))
        k.addView(t, LayoutParams(0, WRAP_CONTENT, 1f))
        daftar.addView(k, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = px(7) })
        return k
    }

    // ---- Satu peta ----

    private fun bukaRincian(kode: String, r: RingkasPeta?) {
        val ada = koleksi.cari(kode)
        if (ada != null) return rincian(ada, r)
        urusan.kabar("Mengunduh peta…")
        koleksi.pakai(kode, urusan::kabar) { if (isAttachedToWindow) rincian(it, r) }
    }

    /** Peta lebih besar beserta semua yang bisa dilakukan dengannya. [r] = datanya di server bila dibuka dari sana. */
    private fun rincian(p: PetaBuatan?, r: RingkasPeta?) {
        val panel = Panel(layar, p?.judul ?: "Nusantara")
        if (p != null) {
            panel.isi.addView(PetaTitik(layar, 300).apply { tampilkan(p) }, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            val bahan = listOfNotNull(
                "Oleh ${p.pembuat}".takeIf { p.pembuat.isNotEmpty() }, "${p.titik.size} titik muncul", ukuranPeta(p.lebar, p.tinggi),
                "${p.kampung.size} kampung merdeka".takeIf { p.kampung.isNotEmpty() },
            )
            panel.isi.addView(panel.teks(bahan.joinToString(" · "), 13f, Gaya.REDUP).apply { gravity = Gravity.CENTER; setPadding(0, px(6), 0, 0) })
        } else {
            val g = bingkaiPeta(layar, alat, null)
            LapisTanah.diLatar { PetaNusantara.lukisan.let { b -> post { g.setImageBitmap(b) } } }
            panel.isi.addView(g, LayoutParams(MATCH_PARENT, px(150)))
            panel.isi.addView(panel.teks(keteranganPeta(null), 13f, Gaya.REDUP).apply { gravity = Gravity.CENTER; setPadding(0, px(6), 0, 0) })
        }
        fun aksi(judul: String, utama: Boolean = false, kerja: () -> Unit) = panel.tombol(judul, utama) { panel.tutup(); kerja() }
        aksi(if (untukRoom) "Pakai di room ini" else "Mainkan", utama = true) {
            val syarat = p?.let(StandarPeta::periksa).orEmpty()
            when {
                p != null && syarat.any { !it.terpenuhi } -> urusan.tampilkanSyarat(syarat, null) { sunting(p.rancangan(), p) }
                p == null || p.bawaan || p.lokal -> pakai(p)
                // Diingat di HP supaya bisa dimainkan lagi tanpa internet.
                else -> koleksi.pakai(p.kode, urusan::kabar) { pakai(it) }
            }
        }
        if (p != null && !untukRoom) {
            if (p.lokal) {
                aksi("Sunting") { sunting(p.rancangan(), p) }
                val terkirim = koleksi.gudang.milik(p.kode)?.terkirim
                aksi(if (terkirim == null) "Kirim ke komunitas" else "Perbarui di komunitas") { urusan.kirim(p) { if (isAttachedToWindow && tab == Tab.BUATANKU) buka(tab) } }
            }
            if (p.lokal || p.bawaan) aksi("Sunting salinannya") {
                sunting(p.rancangan(), p.dengan(PetaBuatan.LOKAL, "Salinan ${p.judul}".take(PetaBuatan.PANJANG_JUDUL), koleksi.pembuat))
            }
            if (p.lokal) aksi("Hapus") { tanyaHapus(p, koleksi.gudang.milik(p.kode)?.terkirim) }
            else if (r?.milik == true) aksi("Hapus dari komunitas") { tanyaHapus(p, r.kode) }
        }
        panel.tombol("Tutup") { panel.tutup() }
        panel.tampil(420)
    }

    private fun tanyaHapus(p: PetaBuatan, terkirim: String?) {
        val panel = Panel(layar, "Hapus \"${p.judul}\"?")
        panel.isi.addView(panel.teks("Yang sudah dihapus tidak bisa dikembalikan.", 13f, Gaya.REDUP))
        fun dariServer(sesudah: () -> Unit) = koleksi.jalankan({ it.hapus(terkirim!!) }, urusan::kabar) {
            koleksi.lupakanUnduhan(terkirim!!)
            sesudah()
            urusan.kabar("Peta sudah dihapus dari komunitas")
            buka(tab)
        }
        if (p.lokal) {
            panel.tombol("Hapus dari HP ini", utama = true) {
                panel.tutup()
                koleksi.gudang.hapus(p.kode)
                buka(tab)
            }
            if (terkirim != null) panel.tombol("Hapus dari komunitas saja") { panel.tutup(); dariServer { koleksi.gudang.simpan(p, null) } }
            if (terkirim != null) panel.tombol("Hapus dari keduanya") { panel.tutup(); dariServer { koleksi.gudang.hapus(p.kode) } }
        } else panel.tombol("Hapus dari komunitas", utama = true) {
            panel.tutup()
            dariServer { koleksi.gudang.milik().filter { it.terkirim == terkirim }.forEach { koleksi.gudang.simpan(it.peta, null) } }
        }
        panel.tombol("Batal") { panel.tutup() }
        panel.tampil()
    }

    private companion object {
        val KOTAK = Color.rgb(50, 37, 26)
    }
}
