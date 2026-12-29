package id.aon.game

import android.app.Activity
import android.content.Context
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import id.aon.inti.DaftarKerajaan
import id.aon.inti.Kesulitan
import id.aon.inti.Panduan
import id.aon.inti.Persiapan
import id.aon.inti.PetaBuatan
import id.aon.inti.StandarPeta
import id.aon.inti.Susunan
import id.aon.inti.dwi

/**
 * Layar sebelum bermain: main sendiri atau bersama, petanya, kerajaan sendiri, kerajaan yang dimainkan
 * komputer dan tingkatnya, dan di peta buatan titik munculnya. Aturannya ada di [Persiapan]; pilihan
 * terakhir diingat HP.
 */
class LayarPersiapan(
    layar: Activity,
    /** Ada permainan tersimpan yang akan diganti. */
    private val adaLama: Boolean,
    koleksi: KoleksiPeta,
    private val mulai: (Susunan) -> Unit,
    private val bersama: () -> Unit,
    private val gantiPeta: () -> Unit,
    val kembali: () -> Unit,
) : LayarBersiap(layar) {
    private val ingatan = layar.getSharedPreferences("persiapan", Context.MODE_PRIVATE)
    private val pilihan = Persiapan.dari(ingatan.getString("terakhir", null)) { kode ->
        // Buatan sendiri bisa saja disunting lagi sampai tidak memenuhi syarat.
        koleksi.cari(kode)?.takeIf(StandarPeta::lulus)
    }
    /** Kerajaan yang keterangannya sedang ditampilkan. */
    private var dilihat = pilihan.saya

    private val tempat = wadah()
    private val peta = PetaPilih(layar) { lihat(it) }
    /** Pengganti [peta] di peta buatan: titik muncul yang bebas dipilih, dan deret kerajaannya. */
    private val petaTitik = PetaTitik(layar) { ketukTitik(it) }
    private val petunjuk = alat.teks("", 13f, Gaya.AKSEN, tebal = true).apply {
        gravity = Gravity.CENTER
        setPadding(px(6), px(4), px(6), px(6))
    }
    private val deret = deretKerajaan { lihat(it) }
    private val mode = deretMode(bersama = false) { bersama() }
    private val rincian = wadah()
    private val cepat = lembar()
    private val daftar = lembar()
    private val aturan = lembar()
    private val bingkai = berbingkai(tempat, peta, petaTitik, petunjuk, deret)

    init {
        tata()
        segarkan()
    }

    override fun kepala() = kepala(dwi("‹ Kembali", "‹ Back"), dwi("Permainan baru", "New game"), "") { kembali() }
    override fun satuKolom() = listOf<View>(mode) to listOf<View>(bingkai, rincian, cepat, daftar, aturan)
    override fun duaKolom() =
        if (pilihan.peta == null) listOf<View>(mode, bingkai, cepat, aturan) to listOf<View>(rincian, daftar)
        // Petanya persegi dan lebih tinggi: pilihan modenya mengalah supaya titiknya langsung tampak.
        else listOf<View>(bingkai, cepat, aturan) to listOf<View>(mode, rincian, daftar)

    /** Bermain di [p]; null = Nusantara. */
    fun pakaiPeta(p: PetaBuatan?) {
        pilihan.pakaiPeta(p)
        dilihat = pilihan.saya
        tata()
        segarkan()
    }

    /** Tulis ulang semua bagian sesudah pilihan berubah. */
    private fun segarkan() {
        tempat.removeAllViews()
        tempat.addView(kartuPeta(pilihan.peta, ganti = gantiPeta))
        isiRincian()
        isiCepat()
        isiDaftar()
        aturan.removeAllViews()
        alat.aturan(aturan, pilihan.aturan) { p, nyala -> ubah { pilihan.aturan = pilihan.aturan.dengan(p, nyala) } }
        isiKaki()
        val buatan = pilihan.peta
        peta.visibility = if (buatan == null) View.VISIBLE else View.GONE
        for (v in listOf(petaTitik, petunjuk, deret)) v.visibility = if (buatan == null) View.GONE else View.VISIBLE
        if (buatan == null) peta.tampilkan(dilihat, ::peran) else {
            isiTitik(buatan)
            deret.tampilkan(dilihat, ::peran)
        }
        ingatan.edit().putString("terakhir", pilihan.tulis()).apply()
    }

    private fun peran(kode: String) = when (kode) {
        pilihan.saya -> PetaNusantara.Peran.SAYA
        in pilihan.lawan -> PetaNusantara.Peran.IKUT
        else -> PetaNusantara.Peran.TIDAK_IKUT
    }

    /** Siapa di titik mana. Lawan yang belum ditempatkan tampak di titik yang akan dipilihkan game. */
    private fun isiTitik(p: PetaBuatan) {
        val sudah = pilihan.saya in pilihan.titik
        val letak = if (sudah) pilihan.susunan().letak else pilihan.titik
        val penghuni = letak.entries.associate { (kode, n) -> n to kode }
        petaTitik.tampilkan(p, letak[dilihat] ?: -1) { n ->
            penghuni[n].let { PetaTitik.Isi(it, if (it == null) PetaNusantara.Peran.TERBUKA else peran(it)) }
        }
        val nama = DaftarKerajaan.nama(dilihat)
        petunjuk.text = when {
            !sudah -> dwi("Ketuk titik di peta tempat ${DaftarKerajaan.nama(pilihan.saya)} muncul", "Tap a point on the map where ${DaftarKerajaan.nama(pilihan.saya)} starts")
            dilihat == pilihan.saya -> dwi("${nama} muncul di titik ${pilihan.titik.getValue(dilihat) + 1}. Ketuk titik lain untuk pindah.", "$nama starts at point ${pilihan.titik.getValue(dilihat) + 1}. Tap another point to move it.")
            dilihat in pilihan.lawan -> dwi("Ketuk titik untuk memindahkan $nama", "Tap a point to move $nama")
            pilihan.lawan.size < pilihan.lawanMaks -> dwi("Ketuk titik untuk menaruh $nama sebagai lawan", "Tap a point to place $nama as an opponent")
            else -> dwi("Semua titik sudah terisi. Keluarkan satu lawan untuk menaruh $nama.", "All points are taken. Remove an opponent to place $nama.")
        }
    }

    /** Titik diketuk: tempat muncul sendiri didahulukan, lalu kerajaan yang sedang dilihat ditaruh di sana. */
    private fun ketukTitik(n: Int) {
        val penghuni = pilihan.diTitik(n)
        when {
            pilihan.saya !in pilihan.titik -> { dilihat = pilihan.saya; pilihan.tempatkan(pilihan.saya, n) }
            dilihat == pilihan.saya || dilihat in pilihan.lawan -> pilihan.tempatkan(dilihat, n)
            penghuni != null || pilihan.lawan.size >= pilihan.lawanMaks -> dilihat = penghuni ?: return
            else -> { pilihan.tambahLawan(dilihat); pilihan.tempatkan(dilihat, n) }
        }
        segarkan()
    }

    private fun lihat(kode: String) {
        dilihat = kode
        segarkan()
    }

    private fun ubah(aksi: () -> Unit) {
        aksi()
        segarkan()
    }

    /** Kerajaan yang sedang dilihat: gambar, sejarah, kelebihan, dan dua tombolnya. */
    private fun isiRincian() {
        val p = DaftarKerajaan.dari(dilihat)!!
        rincian.removeAllViews()
        val kotak = kartuKerajaan(dilihat)
        rincian.addView(kotak)
        val lawan = p.kode in pilihan.lawan
        val dimana = if (pilihan.peta == null) dwi("di peta", "on the map") else dwi("di deret atas", "in the row above")
        if (p.kode == pilihan.saya || lawan) kotak.addView(barisTim(p.kode))
        if (p.kode == pilihan.saya) {
            kotak.addView(alat.teks(dwi("Kerajaan ini kamu mainkan. Ketuk kerajaan lain $dimana untuk memilihnya.", "You are playing this kingdom. Tap another kingdom $dimana to choose it."), 12.5f, Gaya.AKSEN).apply {
                setPadding(0, px(8), 0, 0)
            })
        } else if (!lawan && pilihan.lawan.size >= pilihan.lawanMaks) alat.tombol(dwi("Mainkan kerajaan ini", "Play this kingdom"), utama = true, wadah = kotak) { ubah { pilihan.mainkan(p.kode) } }
        else alat.deret(kotak, listOf(dwi("Mainkan kerajaan ini", "Play this kingdom"), if (lawan) dwi("Keluarkan", "Remove") else dwi("Ikutkan sebagai bot", "Add as bot")), nyala = 0) {
            ubah { if (it == 0) pilihan.mainkan(p.kode) else if (lawan) pilihan.buangLawan(p.kode) else pilihan.tambahLawan(p.kode) }
        }
    }

    private fun pilihTim(kode: String) = RupaTim.pilih(layar, DaftarKerajaan.nama(kode), pilihan.tim(kode)) { ubah { pilihan.aturTim(kode, it) } }

    private fun barisTim(kode: String) = LinearLayout(layar).apply {
        gravity = Gravity.CENTER_VERTICAL
        setPadding(0, px(4), 0, 0)
        val hubungan = when {
            kode == pilihan.saya -> dwi("Timmu", "Your team")
            kode in pilihan.musuh -> dwi("Bermusuhan denganmu", "Your enemy")
            else -> dwi("Setim denganmu", "On your team")
        }
        addView(alat.teks(hubungan, 13.5f, Gaya.AKSEN, tebal = true), LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        RupaTim.tombol(alat, this, DaftarKerajaan.nama(kode), pilihan.tim(kode), 84) { pilihTim(kode) }
    }

    private fun isiCepat() {
        cepat.removeAllViews()
        alat.bagian(dwi("Pilih kerajaan sekaligus", "Choose several kingdoms at once"), cepat)
        if (pilihan.peta != null) alat.deret(cepat, listOf(dwi("Penuhi semua titik", "Fill all points"), dwi("Tanpa lawan", "No opponents"))) { ubah { if (it == 0) pilihan.penuhiTitik() else pilihan.tanpaLawan() } }
        else alat.deret(cepat, listOf(dwi("Sepulau", "Same island"), dwi("Semua kerajaan", "All kingdoms"), dwi("Tanpa lawan", "No opponents"))) {
            ubah {
                when (it) {
                    0 -> pilihan.semuaSepulau()
                    1 -> pilihan.semuaKerajaan()
                    else -> pilihan.tanpaLawan()
                }
            }
        }
        if (pilihan.lawan.isEmpty()) return
        alat.bagian(dwi("Tingkat semua bot", "Difficulty of all bots"), cepat)
        val tingkat = Kesulitan.values()
        val sama = pilihan.lawan.values.toSet().singleOrNull()
        alat.deret(cepat, tingkat.map { it.nama }, nyala = tingkat.indexOf(sama), ukuran = 12f) { ubah { pilihan.aturSemuaTingkat(tingkat[it]) } }
        cepat.addView(alat.teks(
            if (sama == null) dwi("Tingkat tiap bot berbeda, lihat di daftar.", "The bots have different difficulties, see the list.")
            else dwi("Serangan pertama paling cepat setelah ${(sama.seranganPertama / 60).toInt()} menit.", "The first attack comes after ${(sama.seranganPertama / 60).toInt()} minutes at the earliest."), 12f, Gaya.REDUP,
        ).apply { setPadding(0, px(5), 0, 0) })
        alat.bagian(dwi("Tim", "Teams"), cepat)
        alat.deret(cepat, listOf(dwi("Semua netral", "All neutral"), dwi("Dua tim", "Two teams"), dwi("Semua melawanku", "All against me")), ukuran = 12f) {
            ubah {
                when (it) {
                    0 -> pilihan.semuaNetral()
                    1 -> pilihan.duaTim()
                    else -> pilihan.lawanBersatu()
                }
            }
        }
        cepat.addView(alat.teks(dwi("${RupaTim.ARTI} Ketuk tim di daftar untuk mengganti satu kerajaan.", "${RupaTim.ARTI} Tap a team in the list to change one kingdom."), 12f, Gaya.REDUP).apply { setPadding(0, px(5), 0, 0) })
    }

    /** Siapa saja yang bermain. Ketuk namanya untuk melihat, ketuk tingkatnya untuk mengganti. */
    private fun isiDaftar() {
        daftar.removeAllViews()
        alat.bagian(dwi("Yang bermain (${pilihan.lawan.size + 1}${pilihan.peta?.let { " dari ${it.titik.size} titik" } ?: ""})", "Playing (${pilihan.lawan.size + 1}${pilihan.peta?.let { " of ${it.titik.size} points" } ?: ""})"), daftar)
        baris(pilihan.saya, dwi("Kamu", "You"), utama = true, null)
        val tingkat = Kesulitan.values()
        for ((kode, t) in pilihan.lawan) baris(kode, t.nama, utama = false) {
            pilihan.aturTingkat(kode, tingkat[(t.ordinal + 1) % tingkat.size])
        }
        daftar.addView(alat.teks(
            if (pilihan.lawan.isEmpty()) Panduan.SARAN_PEMULA
            else dwi("Yang lain dimainkan komputer (bot). Ketuk tim atau tingkatnya untuk mengganti. ${Panduan.SARAN_PEMULA}", "The others are played by the computer (bots). Tap a team or difficulty to change it. ${Panduan.SARAN_PEMULA}"), 12f, Gaya.REDUP,
        ).apply { setPadding(0, px(8), 0, 0) })
    }

    /** Tempat munculnya di peta buatan, sama dengan yang tampak di peta. */
    private fun keteranganTitik(kode: String): String {
        pilihan.titik[kode]?.let { return dwi("Titik ${it + 1}", "Point ${it + 1}") }
        if (kode == pilihan.saya) return dwi("Belum memilih titik", "No point chosen")
        if (pilihan.saya !in pilihan.titik) return dwi("Titik otomatis", "Automatic point")
        return pilihan.susunan().letak[kode]?.let { dwi("Titik ${it + 1}, otomatis", "Point ${it + 1}, automatic") } ?: dwi("Titik otomatis", "Automatic point")
    }

    private fun baris(kode: String, keterangan: String, utama: Boolean, ganti: (() -> Unit)?) {
        val p = DaftarKerajaan.dari(kode)!!
        val b = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
        b.addView(titik(kode))
        val nama = wadah().apply {
            gravity = Gravity.CENTER_VERTICAL
            minimumHeight = px(44)
            setOnClickListener { lihat(kode) }
        }
        nama.addView(alat.teks(p.nama, 15f, if (utama) Gaya.AKSEN else Gaya.TEKS, tebal = kode == dilihat))
        nama.addView(alat.teks(if (pilihan.peta == null) p.pulau else keteranganTitik(kode), 11.5f, Gaya.REDUP))
        b.addView(nama, LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        if (pilihan.lawan.isNotEmpty()) RupaTim.tombol(alat, b, p.nama, pilihan.tim(kode)) { pilihTim(kode) }
        fun kecil(t: TextView, lebar: Int) = LayoutParams(px(lebar), px(36)).also {
            it.marginStart = px(6)
            t.layoutParams = it
            t.setPadding(0, 0, 0, 0)
            t.textSize = 12f
        }
        if (ganti != null) {
            kecil(alat.tombol(keterangan, wadah = b) { ubah(ganti) }, 88)
            kecil(alat.tombol("✕", wadah = b) { ubah { pilihan.buangLawan(kode) } }.apply { contentDescription = dwi("Keluarkan ${p.nama}", "Remove ${p.nama}") }, 40)
        } else b.addView(
            alat.teks(keterangan, 13f, Gaya.AKSEN, tebal = true).apply { gravity = Gravity.CENTER },
            // Selebar tombol tingkat dan silang di baris lain, supaya tombol timnya sejajar.
            LayoutParams(px(140), ViewGroup.LayoutParams.WRAP_CONTENT),
        )
        daftar.addView(b, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = px(2) })
    }

    private fun isiKaki() {
        kaki.removeAllViews()
        val alasan = pilihan.alasanTidakBisaMulai()
        val catatan = listOfNotNull(alasan?.let { "$it." } ?: pilihan.peringatan(), dwi("Permainan yang tersimpan akan diganti.", "Your saved game will be replaced.").takeIf { adaLama })
        if (catatan.isNotEmpty()) kaki.addView(alat.teks(catatan.joinToString(" "), 12f, Gaya.TERANG).apply {
            gravity = Gravity.CENTER
            setPadding(px(22), px(6), px(22), 0)
        })
        val n = pilihan.musuh.size
        val sekutu = pilihan.lawan.size - n
        val susunan = when {
            n == 0 -> dwi(" tanpa lawan", " without opponents")
            sekutu == 0 -> dwi(" melawan $n kerajaan", " against $n ${if (n == 1) "kingdom" else "kingdoms"}")
            else -> dwi(" dan $sekutu sekutu melawan $n", " and $sekutu ${if (sekutu == 1) "ally" else "allies"} against $n")
        }
        alat.tombol(dwi("Mulai: ${DaftarKerajaan.nama(pilihan.saya)}$susunan", "Start: ${DaftarKerajaan.nama(pilihan.saya)}$susunan"), utama = true, wadah = kaki) {
            mulai(pilihan.susunan())
        }.apply {
            textSize = 16f
            if (alasan != null) alat.matikan(this)
            minHeight = px(48)
        }
    }
}
