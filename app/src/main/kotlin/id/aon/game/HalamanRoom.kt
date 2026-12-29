package id.aon.game

import android.app.Activity
import android.graphics.Color
import android.text.SpannableStringBuilder
import android.text.Spanned
import android.text.TextUtils
import android.text.style.ForegroundColorSpan
import android.text.style.RelativeSizeSpan
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import id.aon.inti.Aturan
import id.aon.inti.DaftarKerajaan
import id.aon.inti.Kesulitan
import id.aon.inti.Persiapan
import id.aon.inti.PetaBuatan
import id.aon.inti.Tim
import id.aon.inti.dwi
import id.aon.inti.jaringan.AturanRoom
import id.aon.inti.jaringan.IsiRuang
import id.aon.inti.jaringan.Izin
import id.aon.inti.jaringan.Kursi
import id.aon.inti.jaringan.Orang
import id.aon.inti.jaringan.RingkasPeta
import id.aon.inti.jaringan.Ubahan
import id.aon.inti.jaringan.peringatan

/**
 * Isi room sebelum bermain, disusun seperti layar "Main sendiri": peta, keterangan kerajaan, dan daftar
 * kerajaannya, ditambah pemain, penonton, dan obrolan. Pemilik room menentukan kerajaan yang boleh
 * dipilih, bot, dan banyaknya slot; pemain lain memilih kerajaannya sendiri.
 */
class HalamanRoom(
    layar: Activity,
    private val bersama: Bersama,
    /** Kerajaan yang keterangannya sedang ditampilkan. */
    private var dilihat: String,
    private val koleksi: KoleksiPeta,
    private val gantiPeta: () -> Unit,
    private val obrolan: () -> Unit,
    private val keluar: () -> Unit,
) : LayarBersiap(layar) {
    private lateinit var r: IsiRuang
    private lateinit var aku: Orang
    private val server get() = bersama.server

    private val tempat = wadah()
    private val peta = PetaPilih(layar) { lihat(it) }
    private val petaTitik = PetaTitik(layar) { ketukTitik(it) }
    private val petunjuk = alat.teks("", 13f, Gaya.AKSEN, tebal = true).apply {
        gravity = Gravity.CENTER
        setPadding(px(6), px(4), px(6), px(6))
    }
    private val deret = deretKerajaan { lihat(it) }
    /** Isi [IsiRuang.peta]; null selama diunduh. */
    private var buatan: PetaBuatan? = null
    private var gagalUnduh = false
    private var diunduh = ""
    private val tanda = alat.teks("", 11.5f, Gaya.REDUP).apply { gravity = Gravity.CENTER }
    private val rincian = wadah()
    private val orang = lembar()
    private val cepat = lembar()
    private val daftar = lembar()
    private val aturan = lembar()
    private val bingkai = berbingkai(tempat, peta, petaTitik, petunjuk, deret, tanda)
    private val barisObrolan = LinearLayout(layar)
    private var kepalaKini = ""
    private var tertata = false
    /** Tingkat untuk bot yang baru ditambahkan. */
    private var tingkat = Kesulitan.SEDANG
    /** Tim yang baru diganti pemilik room dan belum dijawab server, supaya ketukan berikutnya tidak menimpanya. */
    private val timBaru = HashMap<String, Int>()
    private val timKini get() = if (r.akuTuan) r.tim + timBaru else r.tim

    init {
        // Bentuknya sama dengan titik di peta: berlubang, penuh, dan kelabu.
        tanda.text = SpannableStringBuilder().apply {
            for ((bentuk, warna, arti) in listOf(Triple("◉", TITIK_IKUT, dwi("boleh dipilih", "open")), Triple("●", TITIK_IKUT, dwi("dimainkan", "played")), Triple("●", TITIK_KOSONG, dwi("tidak ikut", "not playing")))) {
                append(if (isEmpty()) "" else "     ")
                val awal = length
                append(bentuk, ForegroundColorSpan(warna), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                setSpan(RelativeSizeSpan(1.5f), awal, length, Spanned.SPAN_EXCLUSIVE_EXCLUSIVE)
                append(" $arti")
            }
        }
        tanda.setPadding(0, px(4), 0, px(6))
    }

    private fun bawahJudul() = when {
        !bersama.tersambung -> dwi("Terputus, menyambung lagi…", "Disconnected, reconnecting…")
        r.akuTuan -> dwi("Kamu pemilik room ini", "You are the host of this room")
        else -> dwi("Pemilik: ${r.orang.firstOrNull { it.id == r.tuan }?.nama ?: ""}", "Host: ${r.orang.firstOrNull { it.id == r.tuan }?.nama ?: ""}")
    }

    override fun kepala() = kepala(dwi("‹ Keluar", "‹ Leave"), r.nama, bawahJudul()) { keluar() }
    override fun satuKolom() = emptyList<View>() to listOf<View>(bingkai, rincian, orang, cepat, daftar, aturan)
    override fun duaKolom() = listOf<View>(bingkai, rincian, cepat, aturan) to listOf<View>(orang, daftar)

    fun segarkan() {
        r = bersama.ruang ?: return
        aku = r.aku ?: return
        timBaru.entries.removeAll { (kode, t) -> !r.akuTuan || tim(kode, r.tim) == t }
        // Yang baru masuk langsung diperlihatkan kerajaan yang masih bisa ia ambil.
        if (!tertata && !r.akuTuan && r.kursiku == null) r.kursi.firstOrNull(::bebas)?.let { dilihat = it.kerajaan }
        tertata = true
        if (r.bermain) {
            kepalaKini = ""
            return tampilkanBerjalan()
        }
        // Kerangkanya hanya dipasang ulang bila judulnya berubah, supaya letak gulirnya tetap.
        val judul = "${r.nama}\n${bawahJudul()}\n${r.peta != null}"
        if (kepalaKini != judul) {
            kepalaKini = judul
            tata()
        }
        isiPeta()
        isiRincian()
        isiOrang()
        isiCepat()
        isiDaftar()
        isiAturan()
        isiKaki()
    }

    private fun peran(kode: String) = kursi(kode).let { k ->
        when {
            k == null -> PetaNusantara.Peran.TIDAK_IKUT
            k.orang == r.saya -> PetaNusantara.Peran.SAYA
            k.bot || k.orang != 0 -> PetaNusantara.Peran.IKUT
            else -> PetaNusantara.Peran.TERBUKA
        }
    }

    // ---- Peta dan titik muncul ----

    private fun isiPeta() {
        val p = r.peta
        ambilPeta(p)
        val isi = buatan
        tempat.removeAllViews()
        // Server lama hanya mengenal Nusantara, jadi tidak ada yang bisa dipilih.
        if (r.kenalPeta) tempat.addView(kartuPeta(
            isi, p?.sebutan ?: "Nusantara",
            when {
                p == null || isi != null -> keteranganPeta(isi)
                gagalUnduh -> dwi("Gagal mengunduh petanya. Ketuk di sini untuk mencoba lagi.", "The map could not be downloaded. Tap here to try again.")
                else -> dwi("Oleh ${p.pembuat} · sedang diunduh…", "By ${p.pembuat} · downloading…")
            },
            gantiPeta.takeIf { r.akuTuan },
        ).apply { if (gagalUnduh) setOnClickListener { diunduh = ""; segarkan() } })
        peta.visibility = if (p == null) View.VISIBLE else View.GONE
        for (v in listOf(petaTitik, petunjuk, deret)) v.visibility = if (p == null) View.GONE else View.VISIBLE
        if (p == null) return peta.tampilkan(dilihat, ::peran)
        deret.tampilkan(dilihat, ::peran)
        petaTitik.visibility = if (isi == null) View.GONE else View.VISIBLE
        petunjuk.text = petunjukTitik()
        petunjuk.visibility = if (petunjuk.text.isEmpty()) View.GONE else View.VISIBLE
        if (isi == null) return
        petaTitik.tampilkan(isi, kursi(dilihat)?.titik ?: -1) { n ->
            val k = r.kursiDiTitik(n)
            val pemain = k?.let { r.orangDi(it) }?.nama
            PetaTitik.Isi(k?.kerajaan, k?.let { peran(it.kerajaan) } ?: PetaNusantara.Peran.TERBUKA, pemain)
        }
    }

    private fun petunjukTitik(): String {
        val ku = r.kursiku
        val lihat = kursi(dilihat)
        return when {
            aku.penonton && !r.akuTuan -> ""
            r.akuTuan && lihat?.bot == true -> dwi("Ketuk titik untuk menaruh bot ${DaftarKerajaan.nama(dilihat)}", "Tap a point to place the ${DaftarKerajaan.nama(dilihat)} bot")
            ku == null && !aku.penonton -> dwi("Pilih kerajaanmu, lalu ketuk titik munculnya di peta", "Choose your kingdom, then tap its starting point on the map")
            ku == null -> ""
            ku.titik < 0 -> dwi("Ketuk titik di peta tempat ${DaftarKerajaan.nama(ku.kerajaan)} muncul", "Tap a point on the map where ${DaftarKerajaan.nama(ku.kerajaan)} starts")
            else -> dwi("Kamu muncul di titik ${ku.titik + 1}. Ketuk titik kosong untuk pindah.", "You start at point ${ku.titik + 1}. Tap an empty point to move.")
        }
    }

    private fun ketukTitik(n: Int) {
        val di = r.kursiDiTitik(n)
        val lihat = kursi(dilihat)
        when {
            r.akuTuan && lihat?.bot == true && di?.orang ?: 0 == 0 -> server?.pilihTitik(n, dilihat)
            di != null && di.orang != r.saya && !(di.bot && r.kursiku != null) -> lihat(di.kerajaan)
            r.kursiku != null -> server?.pilihTitik(n)
            else -> kabar(dwi("Pilih kerajaanmu dulu", "Choose your kingdom first"))
        }
    }

    private fun kabar(pesan: String) = Toast.makeText(layar, pesan, Toast.LENGTH_SHORT).show()

    /** Isi peta [p] dari HP ini, atau diunduh sekali; hasilnya disegarkan sendiri. */
    private fun ambilPeta(p: RingkasPeta?) {
        if (p == null) { buatan = null; diunduh = ""; gagalUnduh = false; return }
        if (diunduh == p.kode) return
        diunduh = p.kode
        gagalUnduh = false
        buatan = koleksi.cari(p.kode)
        if (buatan == null) koleksi.pakai(p.kode, { if (diunduh == p.kode) { gagalUnduh = true; segarkan() } }) { if (diunduh == p.kode) { buatan = it; segarkan() } }
    }

    private fun tampilkanBerjalan() {
        removeAllViews()
        pasangKepala(kepala(dwi("‹ Keluar", "‹ Leave"), r.nama, dwi("Permainan sedang berjalan", "The game is in progress")) { keluar() })
        addView(
            alat.teks(if (bersama.memuat) dwi("Menyiapkan peta…", "Preparing the map…") else dwi("Menunggu permainan selesai di HP pemain lain…", "Waiting for the game to finish on the other players' phones…"), 16f, Gaya.TERANG).apply { gravity = Gravity.CENTER },
            LayoutParams(MATCH_PARENT, 0, 1f),
        )
    }

    override fun onConfigurationChanged(baru: android.content.res.Configuration) {
        if (r.bermain) return
        super.onConfigurationChanged(baru)
        isiKaki()
    }

    private fun kursi(kode: String) = r.kursi.firstOrNull { it.kerajaan == kode }
    private fun bebas(k: Kursi?) = k != null && !k.bot && k.orang == 0

    private fun lihat(kode: String) {
        dilihat = kode
        segarkan()
    }

    private fun atur(kode: String, izin: Izin, t: Kesulitan = tingkat) {
        if (izin == Izin.BOT) tingkat = t
        if (izin == Izin.TUTUP) aturTim(mapOf(kode to Tim.NETRAL))
        server?.ubah(listOf(Ubahan(kode, izin, if (izin == Izin.BOT) t.kode else 0)))
    }

    private fun tim(kode: String, semua: Map<String, Int> = timKini) = semua[kode] ?: Tim.NETRAL

    /** Server lama tidak menyimpan pilihan, jadi tidak mengenal tim. */
    private val adaTim get() = r.aturan != null

    private fun aturTim(ubah: Map<String, Int>) {
        val beda = ubah.filter { (kode, t) -> t != tim(kode) }
        if (beda.isEmpty()) return
        server?.aturTim(timKini, beda)
        timBaru.putAll(beda)
        segarkan()
    }

    private fun pilihTim(kode: String) = RupaTim.pilih(layar, DaftarKerajaan.nama(kode), tim(kode)) { aturTim(mapOf(kode to it)) }

    /** Tim kerajaan [kode] di sebuah baris: tombol bagi pemilik room, tanda saja bagi yang lain. */
    private fun tandaTim(b: LinearLayout, kode: String, lebar: Int = 52) {
        if (!adaTim) return
        if (r.akuTuan) RupaTim.tombol(alat, b, DaftarKerajaan.nama(kode), tim(kode), lebar) { pilihTim(kode) }
        else if (tim(kode) != Tim.NETRAL) b.addView(RupaTim.cap(alat, tim(kode)), LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { marginStart = px(8) })
    }

    private fun mainkan(kode: String) {
        // Pemilik room boleh langsung mengambil kerajaan yang tadinya bot atau tidak ikut.
        if (r.akuTuan && !bebas(kursi(kode))) atur(kode, Izin.TERBUKA)
        server?.pilihKerajaan(kode)
    }

    // ---- Kerajaan yang sedang dilihat ----

    private fun isiRincian() {
        rincian.removeAllViews()
        val kotak = kartuKerajaan(dilihat)
        rincian.addView(kotak)
        val k = kursi(dilihat)
        val izin = AturanRoom.izin(r.kursi, dilihat)
        val pemakai = k?.let { r.orangDi(it) }
        val keadaan = when {
            pemakai?.id == r.saya -> dwi("Kerajaan ini kamu mainkan.", "You are playing this kingdom.")
            pemakai != null -> dwi("Dimainkan ${pemakai.nama}.", "Played by ${pemakai.nama}.")
            izin == Izin.BOT -> dwi("Dimainkan bot, tingkat ${AturanRoom.tingkat(k!!.tingkat).nama}.", "Played by a bot, ${AturanRoom.tingkat(k!!.tingkat).nama} difficulty.")
            izin == Izin.TERBUKA -> dwi("Boleh dipilih pemain, belum ada yang mengambil.", "Open to players, nobody has taken it yet.")
            else -> dwi("Tidak ikut bermain.", "Not playing.")
        }
        val barisKeadaan = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL; setPadding(0, px(8), 0, 0) }
        barisKeadaan.addView(alat.teks(keadaan, 13f, Gaya.AKSEN, tebal = true), LayoutParams(0, WRAP_CONTENT, 1f))
        if (k != null) tandaTim(barisKeadaan, dilihat, 84)
        kotak.addView(barisKeadaan)
        if (pemakai != null) return
        if (!aku.penonton && (r.akuTuan || izin == Izin.TERBUKA)) alat.tombol(dwi("Mainkan kerajaan ini", "Play this kingdom"), utama = true, wadah = kotak) { mainkan(dilihat) }
        if (!r.akuTuan) return
        val semua = Izin.values()
        alat.deret(kotak, semua.map { it.nama }, nyala = izin.ordinal) { if (semua[it] != izin) atur(dilihat, semua[it]) }
        if (izin != Izin.BOT) return
        val t = Kesulitan.values()
        alat.deret(kotak, t.map { it.nama }, nyala = AturanRoom.tingkat(k!!.tingkat).ordinal, ukuran = 12f) { atur(dilihat, Izin.BOT, t[it]) }
    }

    // ---- Pemain dan penonton ----

    private fun isiOrang() {
        orang.removeAllViews()
        val kepala = LinearLayout(layar).apply { gravity = Gravity.BOTTOM }
        val judul = wadah()
        alat.bagian(dwi("Pemain (${r.pemain.size} dari ${r.slot} slot)", "Players (${r.pemain.size} of ${r.slot} slots)"), judul)
        kepala.addView(judul, LayoutParams(0, WRAP_CONTENT, 1f))
        if (r.akuTuan) {
            kepala.addView(alat.teks(dwi("Slot", "Slots"), 12f, Gaya.REDUP).apply { setPadding(0, 0, 0, px(8)) })
            alat.kecil(kepala, "−", 40, nyala = r.slot > maxOf(1, r.pemain.size)) { server?.aturSlot(r.slot - 1) }.contentDescription = dwi("Kurangi slot pemain", "Remove a player slot")
            alat.kecil(kepala, "+", 40, nyala = r.slot < DaftarKerajaan.MAKS_PESERTA) { server?.aturSlot(r.slot + 1) }.contentDescription = dwi("Tambah slot pemain", "Add a player slot")
        }
        orang.addView(kepala, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = px(8) })
        for (o in r.pemain) kartuPemain(o)
        for (i in 0 until minOf(r.slotKosong, SLOT_TAMPAK)) kartuSlot(if (i == SLOT_TAMPAK - 1) r.slotKosong - i else 1, pertama = i == 0)

        alat.bagian(dwi("Penonton (${r.penonton.size})", "Spectators (${r.penonton.size})"), orang)
        for (o in r.penonton) {
            val b = barisOrang(o, dwi("Menonton", "Watching") + if (o.id == r.tuan) dwi(" · pemilik room", " · host") else "")
            if (o.id != r.saya) tombolKeluarkan(b, o)
        }
        if (!aku.penonton) alat.tombol(dwi("Pindah menjadi penonton", "Become a spectator"), wadah = orang) { server?.gantiPeran(penonton = true) }
        else if (r.slotKosong == 0) orang.addView(alat.teks(dwi("Slot pemain sudah penuh, jadi kamu menonton dulu.", "All player slots are taken, so you are watching for now."), 12f, Gaya.REDUP).apply { setPadding(0, px(6), 0, 0) })
    }

    /** Lencana, nama, dan keterangan; sisanya ditambahkan pemanggil di kanan. */
    private fun barisOrang(o: Orang, bawah: String): LinearLayout {
        val kode = r.kursiDari(o)?.kerajaan
        val b = LinearLayout(layar).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = alat.kartu(if (o.id == r.saya) Gaya.AKSEN else Gaya.BINGKAI)
            setPadding(px(10), px(7), px(10), px(7))
        }
        b.addView(alat.lencanaHuruf(o.nama, kode?.let { RupaKerajaan.dari(it).warna }), LayoutParams(px(36), px(36)).apply { marginEnd = px(10) })
        val nama = wadah()
        nama.addView(alat.teks(o.nama + if (o.id == r.saya) dwi(" (kamu)", " (you)") else "", 15f, tebal = true))
        nama.addView(alat.teks(bawah, 12f, Gaya.REDUP))
        b.addView(nama, LayoutParams(0, WRAP_CONTENT, 1f))
        orang.addView(b, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = px(6) })
        return b
    }

    private fun kartuPemain(o: Orang) {
        val kode = r.kursiDari(o)?.kerajaan
        val b = barisOrang(o, listOfNotNull(dwi("Pemilik room", "Host").takeIf { o.id == r.tuan }, kode?.let(DaftarKerajaan::nama) ?: dwi("Belum memilih kerajaan", "No kingdom chosen yet")).joinToString(" · "))
        b.addView(when {
            !o.hadir -> alat.cap(dwi("Terputus", "Disconnected"), TERPUTUS)
            o.id == r.tuan -> alat.cap(dwi("Pemilik", "Host"), PEMILIK)
            o.siap -> alat.cap(dwi("Siap", "Ready"), Perabot.SIAP)
            else -> alat.cap(if (kode == null) dwi("Memilih", "Choosing") else dwi("Belum siap", "Not ready"), BELUM)
        })
        if (o.id != r.saya) tombolKeluarkan(b, o)
    }

    private fun tombolKeluarkan(b: LinearLayout, o: Orang) {
        if (!r.akuTuan) return
        alat.kecil(b, "✕", 36) {
            val panel = Panel(layar, dwi("Keluarkan ${o.nama}?", "Remove ${o.nama}?"))
            panel.isi.addView(panel.teks(dwi("${o.nama} tidak bisa masuk lagi ke room ini.", "${o.nama} will not be able to join this room again.")))
            panel.tombol(dwi("Keluarkan", "Remove"), utama = true) { server?.keluarkan(o.id); panel.tutup() }
            panel.tombol(dwi("Batal", "Cancel")) { panel.tutup() }
            panel.tampil()
        }.contentDescription = dwi("Keluarkan ${o.nama}", "Remove ${o.nama}")
    }

    /** Slot pemain yang masih kosong; penonton bisa mengisinya. */
    private fun kartuSlot(banyak: Int, pertama: Boolean) {
        val b = LinearLayout(layar).apply {
            gravity = Gravity.CENTER_VERTICAL
            background = alat.kartu(isi = Color.TRANSPARENT).apply { setStroke(px(1).coerceAtLeast(1), Gaya.BINGKAI, 6f * resources.displayMetrics.density, 4f * resources.displayMetrics.density) }
            minimumHeight = px(46)
            setPadding(px(14), px(4), px(10), px(4))
        }
        b.addView(alat.teks(if (banyak > 1) dwi("$banyak slot kosong", "$banyak empty slots") else dwi("Slot kosong", "Empty slot"), 14f, Gaya.REDUP), LayoutParams(0, WRAP_CONTENT, 1f))
        if (aku.penonton && pertama) alat.kecil(b, dwi("Isi slot ini", "Take this slot"), 104, utama = true) { server?.gantiPeran(penonton = false) }
        else b.addView(alat.teks(dwi("Menunggu pemain", "Waiting for a player"), 12f, Gaya.REDUP))
        orang.addView(b, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = px(6) })
    }

    // ---- Susunan kerajaan ----

    private fun isiCepat() {
        cepat.removeAllViews()
        if (!r.akuTuan) return
        alat.bagian(dwi("Kerajaan yang boleh dipilih pemain", "Kingdoms players may choose"), cepat)
        val acuan = r.kursiku?.kerajaan ?: dilihat
        val titik = r.peta?.titik
        if (titik != null) alat.deret(cepat, listOf(dwi("Semua kerajaan", "All kingdoms"), dwi("Tutup yang kosong", "Close empty ones")), ukuran = 12f) {
            server?.ubah(AturanRoom.bukaHanya(r.kursi, if (it == 0) DaftarKerajaan.semua.map { p -> p.kode }.toSet() else emptySet()))
        } else alat.deret(cepat, listOf(dwi("Sepulau", "Same island"), dwi("Semua kerajaan", "All kingdoms"), dwi("Tutup yang kosong", "Close empty ones")), ukuran = 12f) {
            server?.ubah(AturanRoom.bukaHanya(r.kursi, when (it) {
                0 -> Persiapan.sepulau(acuan).toSet() + acuan
                1 -> DaftarKerajaan.semua.map { p -> p.kode }.toSet()
                else -> emptySet()
            }))
        }
        alat.bagian(dwi("Bot", "Bots"), cepat)
        alat.deret(cepat, listOf(if (titik == null) dwi("Isi sisanya dengan bot", "Fill the rest with bots") else dwi("Isi titik sisanya dengan bot", "Fill remaining points with bots"), dwi("Tanpa bot", "No bots")), ukuran = 12f) {
            server?.ubah(when {
                it == 1 -> AturanRoom.tanpaBot(r.kursi)
                titik == null -> AturanRoom.sisanyaBot(r.kursi, r.slot, acuan, tingkat)
                else -> AturanRoom.penuhiTitik(r.kursi, r.slot, titik, tingkat)
            })
        }
        val bot = r.kursi.filter { it.bot }
        if (bot.isNotEmpty()) {
            val t = Kesulitan.values()
            val sama = bot.map { AturanRoom.tingkat(it.tingkat) }.toSet().singleOrNull()
            alat.deret(cepat, t.map { it.nama }, nyala = sama?.ordinal ?: -1, ukuran = 12f) {
                tingkat = t[it]
                server?.ubah(AturanRoom.tingkatSemuaBot(r.kursi, t[it]))
            }
        }
        if (adaTim && r.kursi.size > 1) {
            alat.bagian(dwi("Tim", "Teams"), cepat)
            alat.deret(cepat, listOf(dwi("Semua netral", "All neutral"), dwi("Dua tim", "Two teams"), dwi("Pemain lawan bot", "Players vs bots")), ukuran = 12f) {
                aturTim(when (it) {
                    0 -> AturanRoom.semuaNetral()
                    1 -> AturanRoom.duaTim(r.kursi)
                    else -> AturanRoom.pemainLawanBot(r.kursi)
                })
            }
            cepat.addView(alat.teks(RupaTim.ARTI, 12f, Gaya.REDUP).apply { setPadding(0, px(5), 0, 0) })
        }
        cepat.addView(alat.teks(if (titik == null) dwi("Ketuk satu kerajaan di peta untuk mengaturnya sendiri.", "Tap a kingdom on the map to set it individually.") else dwi("Ketuk satu kerajaan di deret atas untuk mengaturnya sendiri.", "Tap a kingdom in the row above to set it individually."), 12f, Gaya.REDUP).apply { setPadding(0, px(6), 0, 0) })
    }

    private fun isiDaftar() {
        daftar.removeAllViews()
        alat.bagian(dwi("Kerajaan di room ini (${r.kursi.size})", "Kingdoms in this room (${r.kursi.size})"), daftar)
        if (r.kursi.isEmpty()) daftar.addView(alat.teks(dwi("Belum ada kerajaan yang dibuka pemilik room.", "The host has not opened any kingdoms yet."), 13f, Gaya.REDUP))
        for (k in r.kursi.sortedBy { if (it.orang != 0) 0 else if (it.bot) 2 else 1 }) barisKerajaan(k)
    }

    private fun barisKerajaan(k: Kursi) {
        val p = DaftarKerajaan.dari(k.kerajaan) ?: return
        val b = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
        b.addView(titik(p.kode))
        val nama = wadah().apply { setOnClickListener { lihat(p.kode) } }
        nama.addView(alat.teks(p.nama, 15f, if (k.orang == r.saya) Gaya.AKSEN else Gaya.TEKS, tebal = p.kode == dilihat))
        nama.addView(alat.teks(when {
            r.peta == null -> p.pulau
            k.titik >= 0 -> dwi("Titik ${k.titik + 1}", "Point ${k.titik + 1}")
            k.bot -> dwi("Titik otomatis", "Automatic point")
            k.orang != 0 -> dwi("Belum memilih titik", "No point chosen")
            else -> p.pulau
        }, 11.5f, Gaya.REDUP))
        b.addView(nama, LayoutParams(0, WRAP_CONTENT, 1f))
        val pemakai = r.orangDi(k)
        val t = AturanRoom.tingkat(k.tingkat)
        tandaTim(b, p.kode)
        when {
            pemakai != null -> b.addView(alat.teks(if (pemakai.id == r.saya) dwi("Kamu", "You") else pemakai.nama, 13f, Gaya.AKSEN, tebal = true).apply {
                maxLines = 1
                maxWidth = px(if (r.akuTuan) 158 else 130)
                ellipsize = TextUtils.TruncateAt.END
                setPadding(px(10), 0, 0, 0)
                // Selebar kedua tombol di baris lain, supaya timnya berbaris lurus.
                if (r.akuTuan) { width = px(112 + 40 + 6); gravity = Gravity.CENTER }
            })
            k.bot && r.akuTuan -> alat.kecil(b, dwi("Bot: ${t.nama}", "Bot: ${t.nama}"), 112) { atur(p.kode, Izin.BOT, Kesulitan.values()[(t.ordinal + 1) % Kesulitan.values().size]) }
            k.bot -> b.addView(alat.teks(dwi("Bot, ${t.nama}", "Bot, ${t.nama}"), 13f, Gaya.REDUP).apply { setPadding(px(10), 0, 0, 0) })
            aku.penonton -> b.addView(alat.teks(dwi("Boleh dipilih", "Open"), 12f, Gaya.REDUP).apply { setPadding(px(10), 0, 0, 0) })
            else -> alat.kecil(b, dwi("Mainkan", "Play"), if (r.akuTuan) 112 else 84, utama = r.kursiku == null) { mainkan(p.kode) }
        }
        if (r.akuTuan && pemakai == null) alat.kecil(b, "✕", 40) { atur(p.kode, Izin.TUTUP) }.contentDescription = dwi("Keluarkan ${p.nama}", "Remove ${p.nama}")
        b.minimumHeight = px(44)
        daftar.addView(b, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = px(2) })
    }

    /** Diatur pemilik room, terlihat oleh semua. Server lama tidak mengenalnya: yang berlaku bawaannya. */
    private fun isiAturan() {
        aturan.removeAllViews()
        val berlaku = r.aturan
        alat.aturan(aturan, berlaku ?: Aturan(), if (r.akuTuan && berlaku != null) { p, nyala -> server?.aturPilihan(p, nyala) } else null)
        if (r.akuTuan && berlaku == null) aturan.addView(alat.teks(dwi("Server ini belum bisa menyimpan pilihan, jadi berlaku bawaannya.", "This server cannot store game options yet, so the defaults apply."), 12f, Gaya.REDUP).apply { setPadding(0, px(6), 0, 0) })
    }

    // ---- Obrolan dan tombol mulai ----

    private fun isiKaki() {
        kaki.removeAllViews()
        val alasan = r.alasanTidakBisaMulai()
        val kurangKerajaan = r.kursi.count { !it.bot } < r.pemain.size && r.akuTuan
        val catatan = listOfNotNull(
            dwi("Kerajaan yang boleh dipilih lebih sedikit daripada pemainnya.", "There are fewer open kingdoms than players.").takeIf { kurangKerajaan },
            r.peringatan(buatan),
            alasan?.let { "$it." }.takeIf { r.akuTuan || aku.siap },
            r.belumMemilih?.let { "$it." }.takeIf { !r.akuTuan && !aku.penonton && !aku.siap },
            dwi("Kamu menonton. Permainannya tampil begitu dimulai.", "You are watching. The game appears as soon as it starts.").takeIf { aku.penonton && !r.akuTuan },
        )
        if (catatan.isNotEmpty()) kaki.addView(alat.teks(catatan.joinToString(" "), 12f, Gaya.TERANG).apply {
            gravity = Gravity.CENTER
            setPadding(px(22), px(6), px(22), 0)
        })
        val b = LinearLayout(layar).apply { orientation = if (mendatar) HORIZONTAL else VERTICAL }
        kaki.addView(b, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        fun ukuran(kiri: Int = 0) = if (mendatar) LayoutParams(0, px(46), 1f).apply { topMargin = px(7); marginStart = px(kiri) } else LayoutParams(MATCH_PARENT, px(46)).apply { topMargin = px(7) }
        (barisObrolan.parent as? LinearLayout)?.removeView(barisObrolan)
        b.addView(barisObrolan, ukuran())
        segarkanObrolan()
        val tombol = when {
            r.akuTuan -> alat.tombol(dwi("Mulai bermain", "Start playing"), utama = true, wadah = b) { server?.mulaiMain() }.apply { aktif(alasan == null) }
            aku.penonton -> null
            else -> alat.tombol(if (aku.siap) dwi("Batal siap", "Not ready") else dwi("Siap", "Ready"), utama = !aku.siap, wadah = b) { server?.siap(!aku.siap) }.apply { aktif(aku.siap || r.belumMemilih == null) }
        }
        tombol?.layoutParams = ukuran(kiri = 8)
        tombol?.textSize = 16f
    }

    private fun Button.aktif(nyala: Boolean) { if (!nyala) alat.matikan(this) }

    /** Ucapan terakhir dan banyaknya yang belum dibaca; ketuk untuk membuka obrolannya. */
    fun segarkanObrolan() {
        barisObrolan.removeAllViews()
        barisObrolan.apply {
            gravity = Gravity.CENTER_VERTICAL
            background = alat.latar(Gaya.PANEL)
            setPadding(px(12), 0, px(10), 0)
            contentDescription = dwi("Buka obrolan", "Open chat")
            setOnClickListener { obrolan() }
        }
        barisObrolan.addView(IkonObrolan(layar), LayoutParams(px(24), px(24)).apply { marginEnd = px(8) })
        val u = bersama.obrolan.isi.lastOrNull()
        val tulisan = if (u == null) dwi("Obrolan: sapa pemain lain di sini", "Chat: say hello to the other players here") else if (u.kabar) u.tampil else dwi("${if (u.dari == r.saya) "Kamu" else u.nama}: ${u.isi}", "${if (u.dari == r.saya) "You" else u.nama}: ${u.isi}")
        barisObrolan.addView(alat.teks(tulisan, 13.5f, if (u == null || u.kabar) Gaya.REDUP else Gaya.TEKS).apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }, LayoutParams(0, WRAP_CONTENT, 1f))
        val belum = bersama.belumDibaca
        if (belum > 0) barisObrolan.addView(alat.cap(dwi("$belum baru", "$belum new"), Gaya.UTAMA))
    }

    private companion object {
        /** Slot kosong yang digambar satu-satu; sisanya digabung di baris terakhir. */
        const val SLOT_TAMPAK = 3
        val PEMILIK = Color.rgb(128, 88, 22)
        val BELUM = Color.rgb(107, 84, 58)
        val TERPUTUS = Gaya.UTAMA
        val TITIK_IKUT = Color.rgb(36, 112, 60)
        val TITIK_KOSONG = Color.rgb(122, 108, 88)
    }
}
