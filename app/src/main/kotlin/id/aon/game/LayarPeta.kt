package id.aon.game

import android.app.Activity
import android.graphics.Bitmap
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
import id.aon.inti.Dwi
import id.aon.inti.dwi
import id.aon.inti.en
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
    enum class Tab(nama: Dwi) {
        BAWAAN("Bawaan" en "Built-in"), KOMUNITAS("Komunitas" en "Community"), BUATANKU("Buatanku" en "My maps");

        val nama by nama
    }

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
    private var memuat = false
    /** Menandai permintaan terakhir, supaya jawaban yang terlambat tidak menimpa. */
    private var permintaan = 0

    init {
        tata()
        buka(tab)
    }

    override fun kepala() = kepala(dwi("‹ Kembali", "‹ Back"), if (untukRoom) dwi("Peta untuk room", "Map for the room") else dwi("Peta", "Maps"), "") { kembali() }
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
        if (!untukRoom) alat.tombol(dwi("Buat peta baru", "Create a new map"), utama = true, wadah = kaki) { urusan.buatBaru { r -> sunting(r, r.jadi(pembuat = koleksi.pembuat)) } }.apply {
            textSize = 16f
            minHeight = px(48)
        }
        if (t == Tab.KOMUNITAS || t == Tab.BUATANKU && untukRoom) minta(dariAwal = true)
        susunDaftar()
    }

    /** Buka editor. Pekerjaan lama yang belum disimpan tidak boleh tertimpa diam-diam. */
    private fun sunting(r: Rancangan, asal: PetaBuatan, draf: Boolean = false) {
        val lama = koleksi.gudang.draf
        if (draf || lama == null) return bukaEditor(r, asal)
        val panel = Panel(layar, dwi("Ada peta yang belum disimpan", "There is an unsaved map"))
        panel.isi.addView(panel.teks(dwi("\"${lama.judul.ifEmpty { "Peta tanpa judul" }}\" belum disimpan. Kalau membuka peta lain, perubahannya dibuang.", "\"${lama.judul.ifEmpty { "Untitled map" }}\" has not been saved. If you open another map, its changes are discarded."), 13.5f))
        panel.tombol(dwi("Lanjutkan yang belum disimpan", "Continue the unsaved one"), utama = true) { panel.tutup(); bukaEditor(lama.rancangan(), lama) }
        panel.tombol(dwi("Buang dan buka yang ini", "Discard and open this one")) { panel.tutup(); koleksi.gudang.draf = null; bukaEditor(r, asal) }
        panel.tombol(dwi("Batal", "Cancel")) { panel.tutup() }
        panel.tampil()
    }

    private fun susunTab() {
        pilihTab.removeAllViews()
        alat.deret(pilihTab, Tab.values().map { it.nama }, nyala = tab.ordinal, ukuran = 14f) { if (it != tab.ordinal) buka(Tab.values()[it]) }
        pilihTab.addView(alat.teks(when (tab) {
            Tab.BAWAAN -> dwi("Ada di dalam game, bisa dimainkan tanpa internet.", "Included in the game, playable without internet.")
            Tab.KOMUNITAS -> dwi("Kiriman para pemain. Yang sudah pernah dimainkan bisa dibuka lagi tanpa internet.", "Sent in by players. Maps you have played before can be opened again without internet.")
            Tab.BUATANKU -> if (untukRoom) dwi("Peta buatanmu yang sudah dikirim ke komunitas.", "Your maps that you have sent to the community.") else dwi("Tersimpan di HP ini. Kirim ke komunitas supaya bisa dimainkan orang lain.", "Saved on this phone. Send them to the community so others can play them.")
        }, 12.5f, Gaya.TERANG).apply { gravity = Gravity.CENTER; setPadding(px(22), px(8), px(22), px(4)) })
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
        val isian = alat.isian(dwi("Cari judul atau pembuat", "Search title or author"), kataCari, 28, EditorInfo.IME_ACTION_SEARCH) { cari(it) }
        baris.addView(isian, LayoutParams(0, WRAP_CONTENT, 1f))
        alat.kecil(baris, dwi("Cari", "Search"), 64) { cari(isian) }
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
        keadaan = dwi("Memuat…", "Loading…")
        memuat = true
        val u = urut
        val c = kataCari
        val lewati = isi.size
        val milik = tab == Tab.BUATANKU
        koleksi.jalankan({ it.daftar(u, if (milik) "" else c, lewati, milik) }, { alasan ->
            if (ini == permintaan) { keadaan = alasan; memuat = false; susunDaftar() }
        }) { h ->
            if (ini != permintaan) return@jalankan
            isi.addAll(h.isi.filter { b -> isi.none { it.kode == b.kode } })
            jumlah = h.jumlah
            keadaan = ""
            memuat = false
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
        kartu(null, "Nusantara", dwi("Peta utama game", "The game's main map"), dwi("21 kerajaan di tempat aslinya · ${ukuranPeta(Nusantara.LEBAR, Nusantara.TINGGI)}", "21 kingdoms in their real places · ${ukuranPeta(Nusantara.LEBAR, Nusantara.TINGGI)}")) { rincian(null, null) }
        val kode = PetaBawaan.RESEP.map { PetaBuatan.BAWAAN + it.kode }
        for ((i, r) in PetaBawaan.RESEP.withIndex()) {
            kartu(kode[i], r.judul, r.gaya.arti, dwi("${r.titik} titik muncul · ${ukuranPeta(r.sisi, r.sisi)}", "${r.titik} starting points · ${ukuranPeta(r.sisi, r.sisi)}")) { bukaRincian(kode[i], null) }
        }
        gambarkan(kode)
    }

    private fun daftarBuatanku() {
        val milik = koleksi.gudang.milik()
        koleksi.gudang.draf?.let { d ->
            val k = kartu(null, d.judul.ifEmpty { dwi("Peta tanpa judul", "Untitled map") }, dwi("Belum disimpan", "Not saved yet"), dwi("Ketuk untuk melanjutkan menyunting", "Tap to continue editing"), LukisanPeta.dari(d)) { sunting(d.rancangan(), d, draf = true) }
            k.background = alat.latar(Gaya.TOMBOL, Gaya.AKSEN)
        }
        if (milik.isEmpty() && koleksi.gudang.draf == null) return kosong(dwi("Belum ada peta buatanmu.\nKetuk \"Buat peta baru\" untuk mulai melukis.", "You have no maps of your own yet.\nTap \"Create a new map\" to start painting."))
        for (m in milik) {
            val p = m.peta
            val lulus = StandarPeta.lulus(p)
            kartu(
                p.kode, p.sebutan, if (m.terkirim != null) dwi("Sudah dikirim ke komunitas", "Sent to the community") else if (lulus) dwi("Siap dimainkan", "Ready to play") else dwi("Belum memenuhi standar", "Does not meet the requirements yet"),
                dwi("${p.titik.size} titik muncul · ${ukuranPeta(p.lebar, p.tinggi)}", "${p.titik.size} starting points · ${ukuranPeta(p.lebar, p.tinggi)}"), LukisanPeta.dari(p),
            ) { rincian(p, null) }
        }
    }

    private fun daftarServer() {
        for (r in isi) kartuServer(r)
        gambarkan(isi.map { it.kode })
        when {
            memuat -> kosong(keadaan)
            keadaan.isNotEmpty() -> {
                kosong(keadaan)
                alat.tombol(dwi("Coba lagi", "Try again"), wadah = daftar) { minta(dariAwal = false); susunDaftar() }
                if (isi.isEmpty() && !untukRoom) daftarUnduhan()
            }
            isi.isEmpty() -> kosong(when {
                tab == Tab.BUATANKU -> dwi("Belum ada petamu di komunitas.\nBuat dan kirim dulu lewat menu Peta di layar awal.", "None of your maps are in the community yet.\nCreate and send one from the Maps menu on the start screen.")
                kataCari.isNotEmpty() -> dwi("Tidak ada peta yang cocok dengan \"$kataCari\".", "No map matches \"$kataCari\".")
                else -> dwi("Belum ada kiriman.\nJadilah yang pertama mengirim peta.", "Nothing here yet.\nBe the first to send a map.")
            })
            isi.size < jumlah -> alat.tombol(dwi("Tampilkan lagi (${jumlah - isi.size})", "Show more (${jumlah - isi.size})"), wadah = daftar) { minta(dariAwal = false); susunDaftar() }
        }
    }

    private fun kartuServer(r: RingkasPeta) = kartu(
        r.kode, r.sebutan, dwi("Oleh ${r.pembuat}", "By ${r.pembuat}") + if (r.milik) dwi(" (kamu)", " (you)") else "",
        dwi("${r.titik} titik muncul · ${ukuranPeta(r.lebar, r.tinggi)}", "${r.titik} starting points · ${ukuranPeta(r.lebar, r.tinggi)}") + if (r.dimainkan > 0) dwi(" · dimainkan ${r.dimainkan}×", " · played ${r.dimainkan}×") else "",
    ) { bukaRincian(r.kode, r) }

    /** Tanpa internet: yang pernah diunduh masih bisa dimainkan sendiri. */
    private fun daftarUnduhan() {
        val ada = koleksi.gudang.unduhan().filter { kataCari.isEmpty() || it.judul.contains(kataCari, true) || it.pembuat.contains(kataCari, true) }
        if (ada.isEmpty()) return
        alat.bagian(dwi("Tersimpan di HP ini", "Saved on this phone"), daftar, Gaya.TERANG)
        for (p in ada) kartu(p.kode, p.sebutan, dwi("Oleh ${p.pembuat}", "By ${p.pembuat}"), dwi("${p.titik.size} titik muncul · ${ukuranPeta(p.lebar, p.tinggi)}", "${p.titik.size} starting points · ${ukuranPeta(p.lebar, p.tinggi)}"), LukisanPeta.dari(p)) { rincian(p, null) }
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
            background = alat.latar(Gaya.PANEL)
            setPadding(px(10), px(8), px(12), px(8))
            setOnClickListener { ketuk() }
        }
        val g = bingkaiPeta(layar, alat, gambar)
        if (kode != null) kecil[kode] = g
        else if (gambar == null) LapisTanah.diLatar { PetaNusantara.lukisan.let { b -> post { g.setImageBitmap(b) } } }
        k.addView(g, LayoutParams(px(64), px(64)).apply { marginEnd = px(12) })
        val t = wadah()
        t.addView(UrusanPeta.satuBaris(alat.teks(judul, 16f, tebal = true)))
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
        urusan.kabar(dwi("Mengunduh peta…", "Downloading the map…"))
        koleksi.pakai(kode, urusan::kabar) { if (isAttachedToWindow) rincian(it, r) }
    }

    /** Peta lebih besar beserta semua yang bisa dilakukan dengannya. [r] = datanya di server bila dibuka dari sana. */
    private fun rincian(p: PetaBuatan?, r: RingkasPeta?) {
        val panel = Panel(layar, p?.sebutan ?: "Nusantara")
        if (p != null) {
            panel.isi.addView(PetaTitik(layar, 300).apply { tampilkan(p) }, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            val bahan = listOfNotNull(
                dwi("Oleh ${p.pembuat}", "By ${p.pembuat}").takeIf { p.pembuat.isNotEmpty() }, dwi("${p.titik.size} titik muncul", "${p.titik.size} starting points"), ukuranPeta(p.lebar, p.tinggi),
                dwi("${p.kampung.size} kampung merdeka", "${p.kampung.size} free ${if (p.kampung.size == 1) "village" else "villages"}").takeIf { p.kampung.isNotEmpty() },
            )
            panel.isi.addView(panel.teks(bahan.joinToString(" · "), 13f, Gaya.REDUP).apply { gravity = Gravity.CENTER; setPadding(0, px(6), 0, 0) })
        } else {
            val g = bingkaiPeta(layar, alat, null)
            LapisTanah.diLatar { PetaNusantara.lukisan.let { b -> post { g.setImageBitmap(b) } } }
            panel.isi.addView(g, LayoutParams(MATCH_PARENT, px(150)))
            panel.isi.addView(panel.teks(keteranganPeta(null), 13f, Gaya.REDUP).apply { gravity = Gravity.CENTER; setPadding(0, px(6), 0, 0) })
        }
        fun aksi(judul: String, utama: Boolean = false, kerja: () -> Unit) = panel.tombol(judul, utama) { panel.tutup(); kerja() }
        aksi(if (untukRoom) dwi("Pakai di room ini", "Use in this room") else dwi("Mainkan", "Play"), utama = true) {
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
                aksi(dwi("Sunting", "Edit")) { sunting(p.rancangan(), p) }
                val terkirim = koleksi.gudang.milik(p.kode)?.terkirim
                aksi(if (terkirim == null) dwi("Kirim ke komunitas", "Send to the community") else dwi("Perbarui di komunitas", "Update in the community")) { urusan.kirim(p) { if (isAttachedToWindow && tab == Tab.BUATANKU) buka(tab) } }
            }
            if (p.lokal || p.bawaan) aksi(dwi("Sunting salinannya", "Edit a copy")) {
                sunting(p.rancangan(), p.dengan(PetaBuatan.LOKAL, dwi("Salinan ${p.judul}", "Copy of ${p.sebutan}").take(PetaBuatan.PANJANG_JUDUL), koleksi.pembuat))
            }
            if (p.lokal) aksi(dwi("Hapus", "Delete")) { tanyaHapus(p, koleksi.gudang.milik(p.kode)?.terkirim) }
            else if (r?.milik == true) aksi(dwi("Hapus dari komunitas", "Delete from the community")) { tanyaHapus(p, r.kode) }
        }
        panel.tombol(dwi("Tutup", "Close")) { panel.tutup() }
        panel.tampil(420)
    }

    private fun tanyaHapus(p: PetaBuatan, terkirim: String?) {
        val panel = Panel(layar, dwi("Hapus \"${p.judul}\"?", "Delete \"${p.sebutan}\"?"))
        panel.isi.addView(panel.teks(dwi("Yang sudah dihapus tidak bisa dikembalikan.", "Deleted maps cannot be recovered."), 13f, Gaya.REDUP))
        fun dariServer(sesudah: () -> Unit) = koleksi.jalankan({ it.hapus(terkirim!!) }, urusan::kabar) {
            koleksi.lupakanUnduhan(terkirim!!)
            sesudah()
            urusan.kabar(dwi("Peta sudah dihapus dari komunitas", "The map was deleted from the community"))
            buka(tab)
        }
        if (p.lokal) {
            panel.tombol(dwi("Hapus dari HP ini", "Delete from this phone"), utama = true) {
                panel.tutup()
                koleksi.gudang.hapus(p.kode)
                buka(tab)
            }
            if (terkirim != null) panel.tombol(dwi("Hapus dari komunitas saja", "Delete from the community only")) { panel.tutup(); dariServer { koleksi.gudang.simpan(p, null) } }
            if (terkirim != null) panel.tombol(dwi("Hapus dari keduanya", "Delete from both")) { panel.tutup(); dariServer { koleksi.gudang.hapus(p.kode) } }
        } else panel.tombol(dwi("Hapus dari komunitas", "Delete from the community"), utama = true) {
            panel.tutup()
            dariServer { koleksi.gudang.milik().filter { it.terkirim == terkirim }.forEach { koleksi.gudang.simpan(it.peta, null) } }
        }
        panel.tombol(dwi("Batal", "Cancel")) { panel.tutup() }
        panel.tampil()
    }
}
