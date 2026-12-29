package id.aon.game

import android.app.Activity
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Rect
import android.graphics.RectF
import android.os.SystemClock
import android.view.Choreographer
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.ScaleGestureDetector
import android.view.View
import android.view.ViewConfiguration
import android.view.WindowInsets
import id.aon.inti.AlasanDiam
import id.aon.inti.Bangunan
import id.aon.inti.Bunyi
import id.aon.inti.Cukai
import id.aon.inti.Datu
import id.aon.inti.DaftarKerajaan
import id.aon.inti.Dagang
import id.aon.inti.Ilmu
import id.aon.inti.Insan
import id.aon.inti.JenisTuah
import id.aon.inti.JenisUnit
import id.aon.inti.Jiwa
import id.aon.inti.Kegiatan
import id.aon.inti.Kendali
import id.aon.inti.Kejadian
import id.aon.inti.JenisBangunan
import id.aon.inti.KameraIso
import id.aon.inti.Musim
import id.aon.inti.Pintu
import id.aon.inti.Kampung
import id.aon.inti.Ternak
import id.aon.inti.Tim
import id.aon.inti.Tuah
import id.aon.inti.TuahAktif
import id.aon.inti.Latihan
import id.aon.inti.Pangkat
import id.aon.inti.jamHari
import id.aon.inti.kebalSihir
import id.aon.inti.lamaMain
import id.aon.inti.nyawaTampak
import id.aon.inti.pemilikTampak
import id.aon.inti.siasat
import id.aon.inti.Medan
import id.aon.inti.Permainan
import id.aon.inti.Siasat
import id.aon.inti.Peta
import id.aon.inti.PotretJalan
import id.aon.inti.RencanaPagar
import id.aon.inti.Rimba
import id.aon.inti.Satwa
import id.aon.inti.Simpanan
import id.aon.inti.Sumber
import id.aon.inti.Warga
import id.aon.inti.alasanTidakBisaBeli
import id.aon.inti.alasanTidakBisaJual
import id.aon.inti.alasanTanpaNiaga
import id.aon.inti.bisaMenyusup
import id.aon.inti.alasanTidakBisaPindah
import id.aon.inti.alasanTidakBisaTuah
import id.aon.inti.alasanTidakBisaUpeti
import id.aon.inti.bermusuhan
import id.aon.inti.biayaPindah
import id.aon.inti.bisaDidatangi
import id.aon.inti.bisaPadamkanObor
import id.aon.inti.butuhPekerja
import id.aon.inti.calonPekerja
import id.aon.inti.dikenal
import id.aon.inti.hargaBeli
import id.aon.inti.hargaJual
import id.aon.inti.hargaUpeti
import id.aon.inti.hasilBongkar
import id.aon.inti.hasilNiaga
import id.aon.inti.hujan
import id.aon.inti.JARI_PENGOBATAN
import id.aon.inti.jaringan.Obrolan
import id.aon.inti.jaringan.Penyuruh
import id.aon.inti.kampungDi
import id.aon.inti.lamaUtusan
import id.aon.inti.lawanDari
import id.aon.inti.menang
import id.aon.inti.musim
import id.aon.inti.pasarBuka
import id.aon.inti.pekerjaDi
import id.aon.inti.pengaruhTuah
import id.aon.inti.puingDekat
import id.aon.inti.rancanganTuah
import id.aon.inti.satwa
import id.aon.inti.saudagar
import id.aon.inti.selatDi
import id.aon.inti.sisaTuah
import id.aon.inti.tampak
import id.aon.inti.tawaranDamai
import id.aon.inti.terlihat
import id.aon.inti.tim
import id.aon.inti.tuah
import id.aon.inti.tuahAktif
import kotlin.math.roundToInt
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.hypot

/**
 * Layar permainan. Ketuk warga = pilih satu. Tahan lalu seret (atau mode Blok) = pilih banyak.
 * Ketuk tanah, atau seret dari warga terpilih = suruh berjalan. Ke pohon, semak, atau tambang =
 * suruh mengumpulkan; ke kebun, sawah, atau peternakan = suruh menggarap. Dua jari = geser dan zoom. Saat warga terpilih, tombol bangunan muncul:
 * seret gambarnya atau ketuk tanah untuk memindah letaknya, lalu "Letakkan". Ketuk candi atau barak untuk melatih.
 * Ketuk bangunan lain untuk memindahkan, membongkar, atau mengirim warga ke sana; di pasar juga jual beli.
 * Dengan unit terpilih, ketuk unit atau bangunan lawan untuk menyerang. Ketuk dua kali satu unit =
 * pilih semua yang sejenis di layar. Tombol 1-3 di tepi kanan = regu: tahan untuk menyimpan
 * pilihan, ketuk untuk memanggilnya, ketuk dua kali untuk melihat ke sana. Tombol kentongan di
 * bawahnya = semua warga berlindung, ketuk lagi untuk kembali bekerja. Pagar dan benteng ditarik
 * dengan satu jari dari titik ke titik.
 * [bersama] diisi bila bermain dengan pemain lain: waktunya mengikuti server dan tidak bisa dijeda.
 */
class TampilanWilayah(
    context: Context,
    private val gambar: Gambar,
    private val suara: Suara,
    val permainan: Permainan,
    private val menu: () -> Unit,
    private val keluar: () -> Unit,
    private val mainLagi: () -> Unit,
    private val bersama: Bersama? = null,
    private val obrolan: () -> Unit = {},
) : View(context) {
    private enum class Sentuhan { TIDAK, TUNGGU, GESER, KOTAK, TARIK, PAGAR, RANCANGAN, DUA, TOMBOL, SAMPING, MINIMAP }

    /** Semua perintah pemain lewat sini, supaya sama saat bermain sendiri dan bersama. */
    private val suruh = Penyuruh(permainan, bersama?.let { b -> { isi -> b.perintah(isi) } })
    private val peta = permainan.peta
    private val kamera = KameraIso(peta.lebar, peta.tinggi)
    /** Pihak yang dimainkan di HP ini. */
    private val saya get() = permainan.sudut
    private val rupa = List(permainan.banyakPihak) { RupaKerajaan.dari(permainan.kerajaanDari(it).kode) }
    private fun rupaOrang(pihak: Int) = gambar.rupa(rupa[pihak])
    /** Penonton, atau pemain yang kerajaannya sudah runtuh: boleh melihat-lihat, tidak bisa memerintah. */
    private val hanyaLihat get() = permainan.penonton || permainan.kalah(saya)
    /** Meneruskan menonton sesudah kerajaan sendiri runtuh. */
    private var menonton = permainan.penonton
    /** Permainan sudah berakhir bagi pemain di HP ini. */
    val tamat get() = permainan.hasil != null || permainan.kalah(saya) && !menonton
    /** Tidak ada lagi yang perlu dihitung. HP pemain yang kalah tetap ditunggu pemain lain sampai ada pemenang. */
    private val berhenti get() = if (bersama != null) permainan.hasil != null else tamat
    /** Lawan yang ditampilkan di bar atas; -1 = yang terkuat di pulau yang sama. */
    private var lawanDipilih = -1
    private val tombolLagi = RectF()
    private val tombolKePeta = RectF()
    private val tombolTonton = RectF()
    private val tanah = LapisTanah(peta, gambar, permainan::potretJalan) { postInvalidateOnAnimation() }
    private val catGambar = Paint(Paint.FILTER_BITMAP_FLAG)
    /** Kilatan pada unit yang baru terkena pukulan. */
    private val kedip = LightingColorFilter(Color.WHITE, Color.rgb(90, 40, 30))
    private val kotak = RectF()
    private val jalurTapak = Path()
    private val batasKawasan = BatasKawasan(permainan)
    private val dp = resources.displayMetrics.density
    private val lukis = Lukis(dp)
    private val minimap = Minimap(permainan, rupa, dp, lukis)
    private val riak = Riak(dp)
    private val kapal by lazy { LukisKapal(kamera, gambar, ::rupaOrang, ::sprite) { catGambar.alpha = it } }
    private val kota = LukisKota(permainan, gambar, rupa, ::sprite)
    private val desa = LukisKampung(permainan, gambar, rupa, kamera, lukis, dp)
    private val lukisDatu = LukisDatu(gambar, lukis, dp, rupa, ::sprite)
    private val penutup = Penutup(kamera)
    private val kabut = LapisKabut(permainan, kamera)
    private val hujan = Hujan(permainan, kamera, dp)
    private val lukisSatwa = LukisSatwa(permainan, gambar)
    private val lukisSandi by lazy { LukisSandi(permainan, kamera, lukis, hud, dp) }
    private val lukisTuah by lazy { LukisTuah(permainan, kamera, gambar, lukis, hud, dp) }
    private val geserMin = ViewConfiguration.get(context).scaledTouchSlop

    private var sentuhan = Sentuhan.TIDAK
    private var awalX = 0f
    private var awalY = 0f
    private var kiniX = 0f
    private var kiniY = 0f
    private var modeBlok = false
    private var sudahDiatur = false
    private var kameraAwal: FloatArray? = null
    private var waktu = 0L
    private var atasAman = 0f
    private var dewasaSampai = 0L
    /** Sampai kapan kabar bahwa datu kita diserang ditampilkan. */
    private var datuDiserangSampai = 0L
    private var bawahPesan = 0f
    private var pesanSejak = SystemClock.uptimeMillis()
    private var pesan = "Ketuk warga, atau tahan lalu seret untuk memilih banyak"
        set(nilai) {
            field = nilai
            pesanSejak = SystemClock.uptimeMillis()
        }

    private val hud = Hud(dp, lukis)
    private val petaBesar = PetaBesar(permainan, rupa, dp, lukis, hud)
    private val petunjuk = KartuPemandu(context, permainan, dp, lukis, hud, aktif = bersama == null)
    private val namaTombol = listOf("Warga", "Pasukan", "Blok", "Batal")
    private val tombol = List(namaTombol.size) { RectF() }
    /** Di tepi kanan, di bawah minimap: 0 = warga menganggur, 1..3 = regu, lalu [KENTONGAN], [DATU], dan [TUAH]. Kosong = sedang tidak tampil. */
    private val tombolSamping = List(7) { RectF() }
    private var sampingDitekan = -1
    private var ketukTerakhir: Any? = null
    private var saatKetuk = 0L

    /** Satu gambar penyusun ikon, digeser [x], [y] petak dari pusat bangunan. */
    private class Lapis(val gambar: Gambar.Sprite, val x: Float = 0f, val y: Float = 0f)

    /**
     * Tombol di atas baris bawah, isinya mengikuti yang sedang dipilih. [ikon] tidak kosong =
     * tombol bergambar: hanya gambar, [judul], dan [biaya].
     */
    private class Aksi(
        val judul: String,
        val rincian: String,
        val aktif: Boolean,
        val ikon: List<Lapis> = emptyList(),
        val biaya: List<Pair<Sumber, Int>> = emptyList(),
        val bendera: Boolean = false,
        /** Satuan khas kerajaan sendiri. */
        val bintang: Boolean = false,
        /** [biaya] adalah yang didapat, bukan yang dibayar. */
        val untung: Boolean = false,
        val jalankan: () -> Unit,
    ) {
        val kotak = RectF()
    }
    private var aksi = emptyList<Aksi>()
    private var aksiDitekan: Aksi? = null

    private var rencana: JenisBangunan? = null
    /** Kelompok bangunan yang sedang ditampilkan. */
    private enum class Kelompok { UTAMA, KANDANG, PERTAHANAN }
    private var kelompok = Kelompok.UTAMA
    private var rencanaX = 0
    private var rencanaY = 0
    /** Bangunan yang sedang dipindahkan; [rencana] berisi jenisnya. null = [rencana] mendirikan yang baru. */
    private var pindahan: Bangunan? = null
    /** Jarak jari ke tengah rancangan yang sedang diseret. */
    private var pegangX = 0
    private var pegangY = 0
    /** Kedua ujung garis pagar yang sedang ditarik, dan yang akan didirikan di sepanjangnya. */
    private var pangkal: Pair<Int, Int>? = null
    private var ujung: Pair<Int, Int>? = null
    private var garis: RencanaPagar? = null
    private var kampungPilihan: Kampung? = null
    private var gedungPilihan: Bangunan? = null
        set(nilai) {
            field = nilai
            kampungPilihan = null
            aturKumpul = false
            yakinBongkar = false
        }
    /** Tombol Bongkar sudah ditekan sekali: menunggu kepastian. */
    private var yakinBongkar = false
    /** Ketukan berikutnya di peta menjadi titik kumpul [gedungPilihan]. */
    private var aturKumpul = false
    private val kartu = RectF()
    /** Petak yang sedang dibidik untuk tuah; null = tidak sedang membidik. */
    private var bidikan: Pair<Int, Int>? = null

    // Urutan gambar; daftar dipakai ulang tiap bingkai.
    private val urutanUnit = ArrayList<Warga>()
    /** Bangunan semua kerajaan yang tampak di layar. */
    private val semuaGedung = ArrayList<Bangunan>()
    private val satwaTampak = ArrayList<Satwa>()
    private val urutanBenda = ArrayList<Pair<Int, () -> Unit>>()
    private val menurutLetak = Comparator<Warga> { a, b -> (a.x + a.y).compareTo(b.x + b.y) }
    /** Pagar depan dan kerbau, diurutkan bersama unit menurut x + y. */
    private val urutanSela = ArrayList<Pair<Float, () -> Unit>>()

    // Permainan dimajukan seirama layar (vsync), bukan saat menggambar.
    private var berputar = false
    private val catRiak = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        color = Color.rgb(255, 246, 218)
    }
    private val catCahaya = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(0f, 0f, 1f, Color.argb(255, 255, 170, 60), Color.argb(0, 255, 140, 40), Shader.TileMode.CLAMP)
    }
    private var santai = false
    private val putaran = object : Choreographer.FrameCallback {
        override fun doFrame(nanos: Long) {
            if (!berputar) return
            // Main bersama harus mengejar waktu sesungguhnya, jadi bingkai yang lama tidak dipendekkan.
            val maks = if (bersama != null) 1f else if (santai) 0.3f else 0.1f
            val dt = if (waktu == 0L) 0f else ((nanos - waktu) / 1e9f).coerceIn(0f, maks)
            waktu = nanos
            if (bersama != null) {
                bersama.main.majukan(dt) {
                    permainan.kejadian.forEach(::dengar)
                    baruDiam.addAll(permainan.kabarDiam)
                }
                periksaPemain()
                // Selama peta dimuat ulang tidak ada yang bergerak; tenaganya untuk memuat.
                santai = !bersama.main.siap
            } else {
                // Pada 2x/3x, pecah menjadi langkah normal agar gerak, tempur, dan AI tetap stabil.
                repeat(kecepatan) {
                    permainan.perbarui(dt)
                    permainan.kejadian.forEach(::dengar)
                    baruDiam.addAll(permainan.kabarDiam)
                }
                // Tanpa kegiatan, jam siang-malam tetap berjalan dengan bingkai jarang.
                santai = !permainan.adaKegiatan && permainan.insan.all { it.tidur }
            }
            kabariMenganggur()
            suara.hujan(if (berhenti) 0f else permainan.hujan)
            invalidate()
            if (berhenti) berputar = false
            else Choreographer.getInstance().postFrameCallbackDelayed(this, if (santai) 200L else 0L)
        }
    }

    /** Sebab warga yang baru berhenti bekerja, menunggu giliran dikabarkan. */
    private val baruDiam = ArrayList<AlasanDiam>()

    /** Kabarkan sekaligus, sesudah pesan sebelumnya sempat dibaca; selagi menaruh bangunan ditunda. */
    private fun kabariMenganggur() {
        if (hanyaLihat) baruDiam.clear()
        if (baruDiam.isEmpty() || rencana != null || bidikan != null || SystemClock.uptimeMillis() - pesanSejak < LAMA_BACA) return
        val (sebab, n) = baruDiam.groupingBy { it }.eachCount().maxByOrNull { it.value }!!
        val lain = baruDiam.size - n
        pesan = "${if (n == 1) "Seorang" else "$n"} warga menganggur: ${sebab.teks}" + if (lain > 0) " (dan $lain warga lain)" else ""
        baruDiam.clear()
    }

    /** Pengali kecepatan permainan: 0 = jeda, 1 = normal, 2 = 2x, 3 = 3x. */
    var kecepatan = 1
        set(nilai) {
            field = nilai.coerceIn(0, 3)
            if (field == 0) hentikanGerak() else mulaiGerak()
        }

    /** Permainan berhenti selama menu terbuka, kecuali saat bermain bersama. */
    var dijeda = false
        set(nilai) {
            field = nilai
            if (nilai && bersama == null) hentikanGerak() else mulaiGerak()
        }

    /** Kerajaan pemain yang sedang dijalankan komputer karena pemainnya terputus atau keluar. */
    private val digantikan = BooleanArray(permainan.banyakPihak) { diganti(it) }

    private fun diganti(n: Int) = bersama?.namaPemain(n) != null && permainan.kendali(n) == Kendali.KOMPUTER

    private fun periksaPemain() {
        for (n in digantikan.indices) {
            val kini = diganti(n)
            if (kini == digantikan[n]) continue
            digantikan[n] = kini
            if (n == saya && !permainan.penonton || permainan.kalah(n)) continue
            val siapa = "${bersama?.namaPemain(n)} (${permainan.kerajaanDari(n).nama})"
            pesan = if (kini) "$siapa pergi, kerajaannya dimainkan komputer" else "$siapa kembali bermain"
        }
    }

    /** Keadaan permainan bersama, di tempat tombol kecepatan. */
    private fun statusBersama(b: Bersama) = when {
        permainan.hasil != null -> "Permainan selesai"
        !b.tersambung -> "Terputus, menyambung lagi…"
        !b.main.siap -> "Menyamakan permainan…"
        b.main.ditunggu.isNotEmpty() -> "Menunggu ${b.main.ditunggu.joinToString()}…"
        b.main.tersendat -> "Sambungan tersendat…"
        b.main.mengejar -> "Menyusul ${(b.main.kemajuan * 100).toInt()}%…"
        permainan.penonton || permainan.kalah(saya) -> "Menonton"
        else -> "Main bersama"
    }

    /** Tombol kembali HP: true bila yang ditutup hanya peta Nusantara. */
    fun tutupPeta() = petaBesar.terbuka.also {
        petaBesar.terbuka = false
        invalidate()
    }

    fun beriTahu(teks: String) {
        pesan = teks
        invalidate()
    }

    /** Bunyi kerja dan tempur hanya yang tampak di layar; kabar penting selalu terdengar. */
    private fun dengar(k: Kejadian) {
        val milikku = k.pihak == saya
        when (k.bunyi) {
            Bunyi.DISERANG -> {
                suara.bunyikan(k.bunyi)
                minimap.diserang(k.x, k.y)
            }
            Bunyi.MENANG, Bunyi.KALAH, Bunyi.KOKOK -> suara.bunyikan(k.bunyi)
            Bunyi.DEWASA -> if (milikku) {
                suara.bunyikan(k.bunyi)
                dewasaSampai = SystemClock.uptimeMillis() + LAMA_KABAR
                pesan = "Seorang anak telah dewasa dan siap bekerja di pusat kota"
            }
            Bunyi.BANGUNAN_SELESAI, Bunyi.UNIT_JADI -> if (milikku) suara.bunyikan(k.bunyi)
            Bunyi.PANGKAT -> if (milikku) {
                suara.bunyikan(k.bunyi)
                pesan = "Pasukanmu naik pangkat karena berjaya di medan laga"
            }
            Bunyi.KENTONGAN, Bunyi.KENTONGAN_AMAN -> if (milikku || tampak(k)) suara.bunyikan(k.bunyi)
            Bunyi.TEMPA -> if (milikku) {
                suara.bunyikan(k.bunyi)
                pesan = "Tempaan di bengkel selesai"
            }
            Bunyi.ZAMAN -> {
                suara.bunyikan(k.bunyi)
                pesan = if (milikku) "Zaman ${permainan.zaman.nama} tiba, terbuka: ${terbuka()}"
                else "${permainan.kerajaanDari(k.pihak).nama} memasuki Zaman ${permainan.zaman(k.pihak).nama}"
            }
            Bunyi.KERAJAAN_RUNTUH -> {
                suara.bunyikan(k.bunyi)
                val sisa = permainan.lawanDari()
                pesan = (if (permainan.datuGugur(k.pihak)) "${permainan.sebutanDatu(k.pihak)} gugur, kerajaannya runtuh"
                else "Kerajaan ${permainan.kerajaanDari(k.pihak).nama} telah runtuh") + when {
                    permainan.kalah(saya) || sisa.isEmpty() -> ""
                    sisa.none { it in permainan.lawanSedaratan() } -> ", tersisa ${sisa.size} lawan di seberang laut"
                    else -> ", tersisa ${sisa.size} lawan"
                }
            }
            Bunyi.CUKAI -> if (milikku) {
                if (tampak(k)) suara.bunyikan(k.bunyi)
                permainan.bangunanDi(k.x.toInt(), k.y.toInt())?.let { naikkan(it.x + 0.5f, it.y + 0.5f, "+${it.cukaiTerakhir} Emas") }
            }
            Bunyi.CUKAI_DIBAYAR -> if (milikku) {
                naikkan(k.x, k.y, "Bayar cukai", Color.rgb(255, 150, 120))
                // Cukup sekali dijelaskan; sesudahnya tulisan di atas kapalnya sudah cukup.
                if (!tahuCukai) pesan = "Kapalmu membayar cukai di ${permainan.selatDi(k.x.toInt(), k.y.toInt())?.nama ?: "selat"}: robohkan dermaga lawan di sana supaya bebas lewat"
                tahuCukai = true
            }
            Bunyi.KAMPUNG_DIRANGKUL, Bunyi.KAMPUNG_DIREBUT -> permainan.kampungDi(k.x.toInt(), k.y.toInt())?.let { kampung ->
                val nama = kampung.letak.nama
                if (milikku) {
                    suara.bunyikan(k.bunyi)
                    pesan = (if (k.bunyi == Bunyi.KAMPUNG_DIREBUT) "$nama kini memihakmu" else "$nama menerima upetimu") + ": ${kampung.letak.hasil}"
                } else if (tampak(k)) pesan = "$nama kini memihak ${permainan.kerajaanDari(k.pihak).nama}"
            }
            Bunyi.KAMPUNG_DISERANG -> if (milikku) {
                suara.bunyikan(k.bunyi)
                minimap.diserang(k.x, k.y)
                pesan = "${permainan.kampungDi(k.x.toInt(), k.y.toInt())?.letak?.nama} didatangi pasukan lawan!"
            }
            Bunyi.KAMPUNG_LEPAS -> if (milikku) {
                suara.bunyikan(k.bunyi)
                pesan = "${permainan.kampungDi(k.x.toInt(), k.y.toInt())?.letak?.nama} lepas dari kerajaanmu"
            }
            Bunyi.MUSIM -> {
                val musim = permainan.musim
                suara.bunyikan(if (musim == Musim.HUJAN) Bunyi.MUSIM else Bunyi.BANGUNAN_SELESAI)
                pesan = "Musim ${musim.nama.lowercase()} tiba: ${musim.pengaruh}"
            }
            Bunyi.TUAH_SIAP -> if (milikku) {
                suara.bunyikan(k.bunyi)
                pesan = "${permainan.tuah()?.nama} siap! Ketuk lambangnya di tepi kanan, lalu pilih tempatnya"
            } else pesan = "${permainan.kerajaanDari(k.pihak).nama} siap melepas ${permainan.tuah(k.pihak)?.nama}"
            Bunyi.TUAH_DILEPAS -> {
                suara.bunyikan(k.bunyi)
                val mengarah = permainan.bermusuhan(k.pihak, saya) && mengancam(k.pihak)
                if (mengarah) minimap.diserang(k.x, k.y)
                pesan = if (milikku) "${permainan.tuah()?.nama} dilepas!"
                else "${permainan.kerajaanDari(k.pihak).nama} melepas ${permainan.tuah(k.pihak)?.nama}" + if (mengarah) " ke arahmu! Keluar dari daerahnya" else ""
            }
            Bunyi.DAMAI_DIAJUKAN -> if (k.ke == saya) {
                suara.bunyikan(k.bunyi)
                pesan = "${namaPihak(k.pihak)} menawarkan damai"
            } else if (milikku) pesan = "Tawaran damai dikirim ke ${namaPihak(k.ke)}, tunggu jawabannya"
            Bunyi.DAMAI_DITOLAK -> if (k.ke == saya && !permainan.penonton) {
                suara.bunyikan(k.bunyi)
                pesan = "${namaPihak(k.pihak)} ${k.sebab?.teks ?: "tidak menerima tawaran damaimu"}"
            }
            Bunyi.DAMAI -> {
                val lain = lainDari(k)
                if (lain >= 0) suara.bunyikan(k.bunyi)
                pesan = if (lain < 0) "${namaPihak(k.pihak)} dan ${namaPihak(k.ke)} berdamai"
                else "Kamu dan ${namaPihak(lain)} berdamai: gerbang dan pandangan dibagi" + if (permainan.tim() != Tim.NETRAL && permainan.tim() == permainan.tim(lain)) ", kalian ${Tim.nama(permainan.tim())}" else ""
            }
            Bunyi.DAMAI_RETAK -> {
                if (lainDari(k) >= 0) suara.bunyikan(k.bunyi)
                pesan = when (saya.takeIf { !permainan.penonton }) {
                    k.ke -> "${namaPihak(k.pihak)} menyatakan bermusuhan denganmu! Berlaku 30 detik lagi"
                    k.pihak -> "Kamu menyatakan bermusuhan dengan ${namaPihak(k.ke)}, berlaku 30 detik lagi"
                    else -> "${namaPihak(k.pihak)} menyatakan bermusuhan dengan ${namaPihak(k.ke)}"
                }
            }
            Bunyi.BERMUSUHAN -> {
                val lain = lainDari(k)
                if (lain >= 0) suara.bunyikan(k.bunyi)
                pesan = if (lain < 0) "${namaPihak(k.pihak)} dan ${namaPihak(k.ke)} kini bermusuhan" else "Kamu dan ${namaPihak(lain)} kini bermusuhan"
            }
            Bunyi.HARIMAU -> if (milikku) {
                suara.bunyikan(k.bunyi)
                minimap.diserang(k.x, k.y)
                pesan = "Harimau mengaum di dekat kotamu! Kawal wargamu, atau kumpulkan di dekat obor"
            } else if (tampak(k)) suara.bunyikan(k.bunyi)
            Bunyi.SUSUP -> disusupi(k, milikku)
            Bunyi.TELIK_TERBONGKAR -> if (milikku || k.oleh == saya) {
                suara.bunyikan(k.bunyi)
                minimap.diserang(k.x, k.y)
                pesan = if (milikku) "Penyamaran telik sandimu terbongkar! Jauhkan dia, sebentar lagi ia menyamar lagi"
                else "Telik sandi ${permainan.kerajaanDari(k.pihak).nama} ketahuan! Tangkap sebelum ia menyamar lagi"
            }
            Bunyi.GONGGONG -> if (milikku) {
                suara.bunyikan(k.bunyi)
                // Yang tampak jelas cukup digonggongi; yang bersembunyi disebutkan supaya pemiliknya menoleh.
                if (k.satuan != JenisUnit.TELIK_SANDI && (k.jumlah > 0 || !tampak(k) && permainan.diserang <= 0f)) {
                    minimap.diserang(k.x, k.y)
                    pesan = if (k.jumlah > 0) "Anjingmu menggonggong: ada yang mengendap-endap di kegelapan!"
                    else "Anjingmu menggonggong: ${k.satuan?.nama} ${permainan.kerajaanDari(k.oleh).nama} mendekat"
                }
            } else if (tampak(k)) suara.bunyikan(k.bunyi)
            Bunyi.SIHIR -> if (milikku || k.oleh == saya) {
                suara.bunyikan(k.bunyi)
                if (milikku) {
                    minimap.diserang(k.x, k.y)
                    kabarSandi("${k.satuan?.nama?.replaceFirstChar(Char::uppercase)} disihir!")
                }
                pesan = if (milikku) "${sebutSatuan(k)}mu dikendalikan dukun ${permainan.kerajaanDari(k.oleh).nama}! ${if (permainan.warga.any { it.jenis == JenisUnit.TABIB }) "Kirim tabibmu, atau habisi dukunnya" else "Ikuti cahayanya dan habisi dukunnya"}"
                else "Dukunmu kini mengendalikan ${k.satuan?.nama} ${permainan.kerajaanDari(k.pihak).nama}"
            } else if (tampak(k)) suara.bunyikan(k.bunyi)
            Bunyi.SIHIR_LEPAS -> if (milikku || k.oleh == saya) {
                suara.bunyikan(k.bunyi)
                pesan = if (k.jumlah > 0) (if (milikku) "Tabibmu membebaskan ${k.satuan?.nama}mu dari mantra dukun ${permainan.kerajaanDari(k.oleh).nama}" else "Tabib ${permainan.kerajaanDari(k.pihak).nama} membebaskan ${k.satuan?.nama}nya dari dukunmu")
                else if (!permainan.bermusuhan(k.pihak, k.oleh)) "Kedua kerajaan berdamai: ${k.satuan?.nama} ${permainan.kerajaanDari(k.pihak).nama} dikembalikan"
                else if (milikku) "Dukunnya gugur atau berganti sasaran: ${k.satuan?.nama}mu kembali kepadamu"
                else "${sebutSatuan(k)} ${permainan.kerajaanDari(k.pihak).nama} lepas dari dukunmu"
            } else if (tampak(k)) suara.bunyikan(k.bunyi)
            else -> if (tampak(k)) suara.bunyikan(k.bunyi)
        }
    }

    private fun sebutSatuan(k: Kejadian) = k.satuan?.nama.orEmpty().replaceFirstChar(Char::uppercase)

    /** Telik sandi [k] masuk ke bangunan: korbannya selalu diberi tahu siapa pelakunya dan apa akibatnya. */
    private fun disusupi(k: Kejadian, milikku: Boolean) {
        if (!milikku && k.oleh != saya) return
        suara.bunyikan(k.bunyi)
        val gedung = permainan.namaBangunan(k.gedung ?: return, k.pihak)
        val pelaku = permainan.kerajaanDari(k.oleh).nama
        val korban = permainan.kerajaanDari(k.pihak).nama
        if (k.siasat == Siasat.CURI && k.jumlah > 0) naikkan(k.x, k.y, (if (milikku) "-" else "+") + "${k.jumlah} Emas", if (milikku) Color.rgb(255, 130, 100) else Color.rgb(255, 230, 120))
        if (milikku) {
            minimap.diserang(k.x, k.y)
            kabarSandi(when (k.siasat) { Siasat.CURI -> "Emas dicuri!"; Siasat.KACAU -> "Kita dikacaukan!"; else -> "Kita diintip!" })
        }
        pesan = when (k.siasat) {
            Siasat.CURI -> if (milikku) "Emasmu dicuri! Telik sandi $pelaku mengambil ${k.jumlah} emas dari $gedung" else if (k.jumlah == 0) "Telik sandimu masuk ke $gedung $korban, tetapi emasnya habis" else "Telik sandimu mencuri ${k.jumlah} emas dari $gedung $korban"
            Siasat.KACAU -> if (milikku) "$gedung dikacaukan telik sandi $pelaku: berhenti bekerja ${k.jumlah} detik" else "Telik sandimu mengacaukan $gedung $korban selama ${k.jumlah} detik"
            else -> if (milikku) "Telik sandi $pelaku menyusup ke $gedung: ia melihat semua yang kamu lihat selama ${k.jumlah} detik" else "Telik sandimu mengintip dari $gedung $korban: kotanya tampak selama ${k.jumlah} detik"
        }
    }

    /** Kabar singkat di kiri atas, supaya tetap terbaca walau pesannya sudah berganti. */
    private var isiKabarSandi = ""
    private var kabarSandiSampai = 0L

    private fun kabarSandi(isi: String) {
        isiKabarSandi = isi
        kabarSandiSampai = SystemClock.uptimeMillis() + LAMA_KABAR
    }

    private fun namaPihak(n: Int) = permainan.kerajaanDari(n).nama

    /** Kerajaan lain di kabar [k] yang menyangkut kerajaan pemain; -1 = kabar antara dua kerajaan lain. */
    private fun lainDari(k: Kejadian) = if (permainan.penonton) -1 else if (k.pihak == saya) k.ke else if (k.ke == saya) k.pihak else -1

    /** Tulisan yang naik lalu memudar di atas (x, y). */
    private class Naik(val x: Float, val y: Float, val isi: String, val warna: Int, val sejak: Long)
    private val tulisanNaik = ArrayList<Naik>()
    private var tahuCukai = false

    private fun naikkan(x: Float, y: Float, isi: String, warna: Int = Color.rgb(255, 230, 120)) {
        tulisanNaik.add(Naik(x, y, isi, warna, SystemClock.uptimeMillis()))
    }

    private fun gambarNaik(c: Canvas) {
        val jam = SystemClock.uptimeMillis()
        tulisanNaik.removeAll { jam - it.sejak > LAMA_NAIK }
        for (t in tulisanNaik) {
            val f = (jam - t.sejak) / LAMA_NAIK.toFloat()
            val warna = Color.argb((255 * minOf(1f, 2.5f * (1 - f))).toInt(), Color.red(t.warna), Color.green(t.warna), Color.blue(t.warna))
            teks(c, t.isi, kamera.keLayarX(t.x, t.y), kamera.keLayarY(t.x, t.y) - kamera.skala * (1f + 1.4f * f), warna)
        }
    }

    /** Kejadiannya ada di layar dan tidak tertutup kabut. */
    private fun tampak(k: Kejadian) = permainan.terlihat(k.x, k.y) &&
        kamera.keLayarX(k.x, k.y) in 0f..width.toFloat() && kamera.keLayarY(k.x, k.y) in 0f..height.toFloat()

    /** Yang baru bisa dilatih atau didirikan di zaman sekarang. */
    private fun terbuka() = (
        Latihan.values().filter { it.zaman == permainan.zaman && it.milik(permainan.kerajaan.kode) }.map { it.nama } +
            JenisBangunan.values().filter { it.zaman == permainan.zaman && !it.gerbang }.map { it.nama.lowercase() }
        ).joinToString(", ")

    private fun mulaiGerak() {
        if (bersama == null && (dijeda || kecepatan == 0) || !isAttachedToWindow || windowVisibility != VISIBLE || berhenti) return
        if (berputar) {
            // Ada perintah baru saat santai: jangan tunggu bingkai berikutnya.
            if (santai && (permainan.adaKegiatan || permainan.insan.any { !it.tidur })) {
                santai = false
                Choreographer.getInstance().removeFrameCallback(putaran)
                Choreographer.getInstance().postFrameCallback(putaran)
            }
            return
        }
        berputar = true
        santai = false
        waktu = 0L
        Choreographer.getInstance().postFrameCallback(putaran)
    }

    private fun hentikanGerak() {
        berputar = false
        suara.hujan(0f)
        Choreographer.getInstance().removeFrameCallback(putaran)
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        mulaiGerak()
    }

    override fun onDetachedFromWindow() {
        hentikanGerak()
        // Permainannya bisa diganti saat dimuat ulang dari server; panelnya masih menunjuk yang lama.
        statistik?.tutup()
        super.onDetachedFromWindow()
    }

    // Komputer tidak boleh terus bermain saat aplikasi tidak tampak.
    override fun onWindowVisibilityChanged(visibility: Int) {
        super.onWindowVisibilityChanged(visibility)
        if (visibility == VISIBLE) mulaiGerak() else hentikanGerak()
    }

    private val tahan = Runnable {
        if (sentuhan == Sentuhan.TUNGGU && rencana == null && wargaDi(awalX, awalY)?.terpilih != true) {
            sentuhan = Sentuhan.KOTAK
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            invalidate()
        }
    }

    /** Tombol regu yang ditahan menyimpan pilihan sekarang. */
    private val tahanRegu = Runnable {
        if (sentuhan == Sentuhan.SAMPING && sampingDitekan in 1 until KENTONGAN) {
            simpanRegu(sampingDitekan)
            sampingDitekan = -1
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            invalidate()
        }
    }

    private val cubit = ScaleGestureDetector(context, object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
        override fun onScale(d: ScaleGestureDetector): Boolean {
            kamera.perbesar(d.scaleFactor, d.focusX, d.focusY)
            return true
        }
    })

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        if (w == 0 || h == 0) return
        kamera.aturLayar(w.toFloat(), h.toFloat(), 16 * dp, 64 * dp)
        if (!sudahDiatur) {
            val a = kameraAwal
            val kota = permainan.kerajaan
            if (a != null) kamera.atur(a[0], a[1], a[2]) else kamera.atur(kota.x, kota.y + 1f, 40 * dp)
            sudahDiatur = true
        }
    }

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        @Suppress("DEPRECATION")
        atasAman = insets.systemWindowInsetTop.toFloat()
        return super.onApplyWindowInsets(insets)
    }

    // Sebelum layar pernah tampil, kamera belum diatur: simpan posisi yang dipulihkan.
    val letakKamera get() = kameraAwal?.takeIf { !sudahDiatur } ?: floatArrayOf(kamera.pusatX, kamera.pusatY, kamera.skala)

    /** Permainan yang sama dimuat ulang dari server: tempat yang dilihat tidak berpindah. */
    fun teruskan(lama: TampilanWilayah) {
        kameraAwal = lama.letakKamera
        menonton = lama.menonton
        if (!permainan.penonton) return
        permainan.sudut = lama.permainan.sudut
    }

    /** false bila isinya tidak cocok dengan permainan ini. */
    fun pulihkan(isi: Simpanan.Isi): Boolean {
        if (!permainan.pulihkan(isi.data)) return false
        kameraAwal = isi.kamera.takeIf { it.size == 3 }
        petunjuk.lanjutkan()
        // Hanya permainan yang belum tamat yang tersimpan, jadi yang sudah kalah sedang menonton.
        menonton = permainan.penonton || permainan.kalah(saya)
        return true
    }

    private fun layarX(w: Warga) = kamera.keLayarX(w.x, w.y)

    /** Tengah badan warga di layar, sedikit di atas titik kakinya. */
    private fun badanY(w: Warga) = kamera.keLayarY(w.x, w.y) - kamera.skala *
        if (w.jenis.laut) LukisKapal.tengah(w.jenis) else Postur.dari(w.jenis).tengah

    private fun wargaDi(x: Float, y: Float) = terdekat(permainan.warga.filter { !it.tidur && !it.pegawai }, x, y)

    /** Unit yang badannya kena ketuk; gajah, kuda, dan kapal lebih besar, jadi lebih mudah kena. */
    private fun terdekat(unit: List<Warga>, x: Float, y: Float): Warga? {
        fun jarak(w: Warga) = hypot(layarX(w) - x, badanY(w) - y) -
            if (w.jenis.laut) minOf(kamera.skala * LukisKapal.setengahPanjang(w.jenis) * 0.6f, 30 * dp)
            else if (Postur.dari(w.jenis) != Postur.ORANG) minOf(kamera.skala * 0.4f, 24 * dp) else 0f
        return unit.minByOrNull(::jarak)?.takeIf { jarak(it) < 24 * dp }
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (tamat) {
            removeCallbacks(tahan)
            sentuhan = Sentuhan.TIDAK
            if (e.actionMasked == MotionEvent.ACTION_DOWN) {
                awalX = e.x
                awalY = e.y
                kiniY = e.y
            } else if (e.actionMasked == MotionEvent.ACTION_MOVE && layarAkhir.diTabel(awalX, awalY)) {
                // Tabel kerajaan digulir dengan menyeretnya.
                layarAkhir.geser(kiniY - e.y)
                kiniY = e.y
                invalidate()
            }
            if (e.actionMasked == MotionEvent.ACTION_UP) {
                if (hud.tombolObrolan.contains(e.x, e.y) || hud.kotakUcapan.contains(e.x, e.y)) obrolan()
                else if (tombolLagi.contains(e.x, e.y)) mainLagi()
                else if (tombolKePeta.contains(e.x, e.y)) keluar()
                else if (tombolTonton.contains(e.x, e.y)) {
                    menonton = true
                    pesan = "Menonton kerajaan lain. Buka menu untuk keluar"
                    mulaiGerak()
                }
            }
            return true
        }
        if (petaBesar.terbuka) {
            if (e.actionMasked == MotionEvent.ACTION_DOWN) {
                awalX = e.x
                awalY = e.y
            } else if (e.actionMasked == MotionEvent.ACTION_UP) {
                if (hud.kotakUcapan.contains(e.x, e.y)) obrolan() else petaBesar.ketuk(awalX, awalY, e.x, e.y, kamera)
            }
            invalidate()
            return true
        }
        cubit.onTouchEvent(e)
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                petunjuk.disentuh()
                awalX = e.x; awalY = e.y; kiniX = e.x; kiniY = e.y
                val t = if (hud.tombolMenu.contains(e.x, e.y) || hud.tombolObrolan.contains(e.x, e.y) || hud.tombolStatistik.contains(e.x, e.y) || hud.tombolKecepatan.any { it.contains(e.x, e.y) }) namaTombol.size
                else tombol.indexOfFirst { it.contains(e.x, e.y) }
                aksiDitekan = aksi.firstOrNull { it.kotak.contains(e.x, e.y) }
                sampingDitekan = if (t >= 0 || aksiDitekan != null) -1 else tombolSamping.indexOfFirst { it.contains(e.x, e.y) }
                if (sampingDitekan >= 0) {
                    sentuhan = Sentuhan.SAMPING
                    postDelayed(tahanRegu, 450L)
                } else if (t < 0 && aksiDitekan == null && minimap.tombolPeta.contains(e.x, e.y)) {
                    // Terbuka saat jari diangkat; bila sejak disentuh, angkatan jarinya terbaca sebagai ketukan di dalam petanya.
                    sentuhan = Sentuhan.TOMBOL
                } else if (t < 0 && aksiDitekan == null && minimap.kotak.contains(e.x, e.y)) {
                    sentuhan = Sentuhan.MINIMAP
                    minimap.pegang()
                    minimap.pindah(e.x, e.y, kamera)
                } else if (t >= 0 || aksiDitekan != null) {
                    sentuhan = Sentuhan.TOMBOL
                } else {
                    sentuhan = Sentuhan.TUNGGU
                    if (!hanyaLihat) postDelayed(tahan, 300L)
                }
            }
            MotionEvent.ACTION_POINTER_DOWN -> {
                removeCallbacks(tahan)
                removeCallbacks(tahanRegu)
                sentuhan = Sentuhan.DUA
                kiniX = tengahX(e, -1); kiniY = tengahY(e, -1)
            }
            MotionEvent.ACTION_POINTER_UP -> {
                kiniX = tengahX(e, e.actionIndex); kiniY = tengahY(e, e.actionIndex)
            }
            MotionEvent.ACTION_MOVE -> {
                val x = tengahX(e, -1)
                val y = tengahY(e, -1)
                if (sentuhan == Sentuhan.TUNGGU && hypot(x - awalX, y - awalY) > geserMin) {
                    removeCallbacks(tahan)
                    sentuhan = when {
                        hanyaLihat -> Sentuhan.GESER
                        rencana?.dinding == true -> { mulaiGaris(awalX, awalY); Sentuhan.PAGAR }
                        pegangRancangan(awalX, awalY) -> Sentuhan.RANCANGAN
                        rencana != null || bidikan != null -> Sentuhan.GESER
                        wargaDi(awalX, awalY)?.terpilih == true -> Sentuhan.TARIK
                        modeBlok -> Sentuhan.KOTAK
                        else -> Sentuhan.GESER
                    }
                }
                if (sentuhan == Sentuhan.GESER || sentuhan == Sentuhan.DUA) kamera.geser(x - kiniX, y - kiniY)
                if (sentuhan == Sentuhan.MINIMAP) minimap.pindah(x, y, kamera)
                if (sentuhan == Sentuhan.PAGAR) tarikGaris(x, y)
                if (sentuhan == Sentuhan.RANCANGAN) seretRancangan(x, y)
                kiniX = x; kiniY = y
            }
            MotionEvent.ACTION_UP -> {
                removeCallbacks(tahan)
                removeCallbacks(tahanRegu)
                selesai(e.x, e.y)
                sentuhan = Sentuhan.TIDAK
            }
            MotionEvent.ACTION_CANCEL -> {
                removeCallbacks(tahan)
                removeCallbacks(tahanRegu)
                sentuhan = Sentuhan.TIDAK
            }
        }
        if (sentuhan != Sentuhan.MINIMAP) minimap.lepas()
        mulaiGerak()
        invalidate()
        return true
    }

    private fun tengahX(e: MotionEvent, kecuali: Int): Float {
        var j = 0f
        var n = 0
        for (i in 0 until e.pointerCount) if (i != kecuali) { j += e.getX(i); n++ }
        return j / n
    }

    private fun tengahY(e: MotionEvent, kecuali: Int): Float {
        var j = 0f
        var n = 0
        for (i in 0 until e.pointerCount) if (i != kecuali) { j += e.getY(i); n++ }
        return j / n
    }

    private fun selesai(x: Float, y: Float) {
        when (sentuhan) {
            Sentuhan.TOMBOL -> {
                val a = aksiDitekan
                if (a != null) {
                    if (a.kotak.contains(x, y)) a.jalankan()
                } else if (hud.tombolMenu.contains(x, y) && hud.tombolMenu.contains(awalX, awalY)) {
                    menu()
                } else if (hud.tombolObrolan.contains(x, y) && hud.tombolObrolan.contains(awalX, awalY)) {
                    obrolan()
                } else if (hud.tombolStatistik.contains(x, y) && hud.tombolStatistik.contains(awalX, awalY)) {
                    bukaStatistik()
                } else if (minimap.tombolPeta.contains(x, y) && minimap.tombolPeta.contains(awalX, awalY)) {
                    petaBesar.terbuka = true
                } else if (hud.tombolKecepatan.any { it.contains(x, y) && it.contains(awalX, awalY) }) {
                    val k = hud.tombolKecepatan.indexOfFirst { it.contains(x, y) && it.contains(awalX, awalY) }
                    kecepatan = k
                    pesan = when (k) {
                        0 -> "Permainan dijeda"
                        1 -> "Kecepatan normal (1×)"
                        else -> "Kecepatan ${k}×"
                    }
                } else when (tombol.indexOfFirst { it.contains(x, y) && it.contains(awalX, awalY) }) {
                    0 -> { bersihkan(); permainan.pilihYang { !it.prajurit }; pesanPilihan() }
                    1 -> { bersihkan(); pilihPasukan(); pesanPilihan() }
                    2 -> {
                        modeBlok = !modeBlok
                        pesan = if (modeBlok) "Mode Blok: seret satu jari untuk memilih" else "Mode Blok mati"
                    }
                    3 -> { bersihkan(); permainan.batalPilih(); pesan = "Pilihan dibatalkan" }
                }
            }
            Sentuhan.SAMPING -> when {
                sampingDitekan < 0 || !tombolSamping[sampingDitekan].contains(x, y) -> {}
                sampingDitekan == 0 -> wargaMenganggur()
                sampingDitekan == KENTONGAN -> {
                    val berlindung = !permainan.berlindung
                    if (suruh.kentongan()) pesan = if (berlindung) "Kentongan dipukul: warga berlindung. Ketuk lagi bila sudah aman"
                    else "Sudah aman: semua kembali ke pekerjaannya"
                }
                sampingDitekan == DATU -> lihatDatu()
                sampingDitekan == TUAH -> bidikTuah()
                else -> panggilRegu(sampingDitekan)
            }
            // Ucapan yang diketuk dibalas; jangan sampai menjadi perintah ke tempat yang tertutup olehnya.
            Sentuhan.TUNGGU -> if (hud.kotakUcapan.contains(x, y)) obrolan() else ketuk(x, y)
            Sentuhan.KOTAK -> if (hypot(x - awalX, y - awalY) <= geserMin) ketuk(x, y) else {
                val kiri = minOf(awalX, x); val kanan = maxOf(awalX, x)
                val atas = minOf(awalY, y); val bawah = maxOf(awalY, y)
                bersihkan()
                permainan.pilihYang { layarX(it) in kiri..kanan && badanY(it) in atas..bawah }
                pesanPilihan()
            }
            Sentuhan.TARIK -> if (!serangDi(x, y)) jalan(x, y)
            else -> {}
        }
    }

    /** Mulai menarik pagar. Dari ujung garis yang sudah ada berarti memanjangkan atau memindah ujung itu. */
    private fun mulaiGaris(x: Float, y: Float) {
        val t = petakDi(x, y)
        val a = pangkal
        val b = ujung
        fun dekat(u: Pair<Int, Int>?) = u != null && maxOf(abs(u.first - t.first), abs(u.second - t.second)) <= 1
        if (garis != null && !dekat(b) && dekat(a)) { pangkal = b; ujung = a }
        else if (garis == null || !dekat(b)) pangkal = if (garis == null && dekat(a)) a else sambungan(t)
        tarikGaris(x, y)
    }

    private fun tarikGaris(x: Float, y: Float) {
        val t = petakDi(x, y)
        if (t == ujung && garis != null) return
        ujung = t
        susunGaris()
    }

    /** Dekat pagar atau menara sendiri: menyambung tepat ke sana. */
    private fun sambungan(t: Pair<Int, Int>): Pair<Int, Int> {
        val b = permainan.bangunan.filter { it.jenis.pertahanan && !it.runtuh && maxOf(abs(it.x - t.first), abs(it.y - t.second)) <= 1 }
            .minByOrNull { abs(it.x - t.first) + abs(it.y - t.second) } ?: return t
        return b.x to b.y
    }

    private fun susunGaris() {
        val jenis = rencana ?: return
        val (x0, y0) = pangkal ?: return
        val (x1, y1) = ujung ?: return
        val r = permainan.rencanaPagar(jenis, x0, y0, x1, y1)
        garis = r
        val gerbang = if (r.gerbang > 0) " (${r.gerbang} gerbang di atas jalan)" else ""
        val potong = if (r.terpotong) "; yang di luar tanah kota dilewati" else ""
        pesan = permainan.alasanTidakBisaPagar(r) ?: "Tekan Letakkan$gerbang, atau tarik lagi ujungnya$potong"
    }

    /** Jari mulai di atas rancangan bangunan: seretan berikutnya memindah rancangannya, bukan petanya. */
    private fun pegangRancangan(x: Float, y: Float): Boolean {
        bidikan?.let { (bx, by) ->
            val (px, py) = petakDi(x, y)
            pegangX = px - bx
            pegangY = py - by
            return hypot(pegangX + 0f, pegangY + 0f) <= 3f
        }
        val jenis = rencana ?: return false
        val (px, py) = petakDi(x, y)
        // Gambarnya menjulang di atas tapaknya, jadi menyentuh badannya juga boleh.
        val kena = floatArrayOf(0f, 0.7f, 1.4f).any { turun ->
            val (tx, ty) = petakDi(x, y + turun * kamera.skala)
            maxOf(abs(tx - rencanaX), abs(ty - rencanaY)) <= jenis.setengah
        }
        pegangX = px - rencanaX
        pegangY = py - rencanaY
        return kena
    }

    private fun seretRancangan(x: Float, y: Float) {
        val (px, py) = petakDi(x, y)
        if (bidikan != null) bidik(px - pegangX, py - pegangY) else taruhRancangan(px - pegangX, py - pegangY)
    }

    private fun taruhRancangan(px: Int, py: Int) {
        val jenis = rencana ?: return
        // Tepi pantai berkelok, jadi dermaga bergeser sendiri ke letak sah di dekatnya.
        val geser = if (jenis.pesisir) permainan.letakTerdekat(jenis, px, py)?.takeIf { (x, y) -> maxOf(abs(x - px), abs(y - py)) <= 3 } else null
        val x = geser?.first ?: px
        val y = geser?.second ?: py
        if (x == rencanaX && y == rencanaY && sentuhan == Sentuhan.RANCANGAN) return
        rencanaX = x
        rencanaY = y
        pesan = permainan.alasanLetak(jenis, x, y, pindahan) ?: if (pindahan == null) "Tekan Letakkan" else "Tekan Pindahkan"
    }

    /** Jari di tepi layar saat menarik pagar atau rancangan: peta ikut bergeser. */
    private fun geserTepi() {
        if (sentuhan != Sentuhan.PAGAR && sentuhan != Sentuhan.RANCANGAN) return
        val tepi = 36 * dp
        val laju = 5 * dp
        val dx = if (kiniX < tepi) laju else if (kiniX > width - tepi) -laju else 0f
        val dy = if (kiniY < hud.bawah + tepi) laju else if (kiniY > height - tepi) -laju else 0f
        if (dx == 0f && dy == 0f) return
        kamera.geser(dx, dy)
        if (sentuhan == Sentuhan.PAGAR) tarikGaris(kiniX, kiniY) else seretRancangan(kiniX, kiniY)
        postInvalidateOnAnimation()
    }

    /** true bila [benda] yang sama baru saja diketuk juga. */
    private fun ketukDua(benda: Any): Boolean {
        val kini = SystemClock.uptimeMillis()
        val dua = benda == ketukTerakhir && kini - saatKetuk < ViewConfiguration.getDoubleTapTimeout()
        ketukTerakhir = benda.takeIf { !dua }
        saatKetuk = kini
        return dua
    }

    private fun lihatKe(w: Warga) = kamera.atur(w.x, w.y, kamera.skala)

    /** Pilih warga menganggur berikutnya dan lihat ke sana. */
    private fun wargaMenganggur() {
        val semua = permainan.menganggur
        if (semua.isEmpty()) return
        val w = semua[(semua.indexOfFirst { it.terpilih } + 1) % semua.size]
        bersihkan()
        permainan.pilih(w)
        lihatKe(w)
        pesan = if (semua.size > 1) "${semua.size} warga menganggur, ketuk lagi untuk yang berikutnya" else "Satu warga menganggur"
    }

    /** Pilih datu dan lihat ke sana; selagi ia berlindung, bangunan tempatnya yang dipilih. */
    private fun lihatDatu() {
        val d = permainan.datu() ?: return
        bersihkan()
        val tempat = d.didalam
        if (tempat == null) {
            if (d.diKapal != null) permainan.batalPilih() else permainan.pilih(d)
            lihatKe(d.diKapal ?: d)
            if (d.diKapal != null) pesan = "${permainan.sebutanDatu(saya)} sedang di atas kapal" else pesanPilihan()
            return
        }
        permainan.batalPilih()
        gedungPilihan = tempat
        kamera.atur(tempat.x + 0.5f, tempat.y + 0.5f, kamera.skala)
        pesan = "${permainan.sebutanDatu(saya)} berlindung di dalam ${namaGedung(tempat)}"
    }

    private fun simpanRegu(n: Int) {
        val banyak = permainan.simpanRegu(n)
        pesan = if (banyak > 0) "Regu $n: $banyak orang tersimpan" else "Pilih dulu orangnya, lalu tahan untuk menyimpan regu $n"
    }

    private fun panggilRegu(n: Int) {
        val isi = permainan.isiRegu(n)
        if (isi.isEmpty()) return simpanRegu(n)
        bersihkan()
        permainan.pilihRegu(n)
        if (ketukDua(n)) lihatKe(isi[0])
        pesanPilihan()
    }

    private fun bersihkan() {
        urungRencana()
        bidikan = null
        kelompok = Kelompok.UTAMA
        gedungPilihan = null
        tunggulPilihan = null
    }

    // ---- Tuah candi ----

    /** Mulai membidik; bila belum siap, terangkan gunanya dan berapa lama lagi. */
    private fun bidikTuah() {
        val t = permainan.tuah() ?: return
        permainan.alasanTidakBisaTuah()?.let {
            pesan = "$it: ${t.nama}, ${t.jenis.arti}"
            return
        }
        if (bidikan != null) {
            bidikan = null
            pesan = "${t.nama} belum dilepas"
            return
        }
        bersihkan()
        val (x, y) = petakDi(width / 2f, height * 0.45f)
        bidik(x, y)
    }

    private fun bidik(x: Int, y: Int) {
        val ke = x.coerceIn(0, peta.lebar - 1) to y.coerceIn(0, peta.tinggi - 1)
        if (ke == bidikan && sentuhan == Sentuhan.RANCANGAN) return
        bidikan = ke
        pesan = permainan.alasanTidakBisaTuah(ke.first, ke.second)
            ?: if (permainan.tuah()?.jenis == JenisTuah.AMUK) "Ketuk jalur yang akan diterjang, lalu tekan Lepaskan" else "Ketuk tempatnya, lalu tekan Lepaskan"
    }

    private fun lepaskanTuah() {
        val (x, y) = bidikan ?: return
        if (suruh.tuah(x, y)) bidikan = null
        else pesan = permainan.alasanTidakBisaTuah() ?: permainan.alasanTidakBisaTuah(x, y) ?: "Belum bisa dilepas"
    }

    /** Siapa yang akan terkena bila dilepas ke bidikan sekarang; hanya yang tampak yang dihitung. */
    private fun perkiraanTuah(t: TuahAktif): String {
        val merugikan = t.jenis.merugikanLawan
        val orang = (if (merugikan) permainan.musuh else permainan.musuh + permainan.warga)
            .count { permainan.bermusuhan(it.pihak, saya) == merugikan && !it.tidur && permainan.tampak(it) && t.mencakup(it.x, it.y) }
        val gedung = if (t.jenis == JenisTuah.KUTUKAN || t.jenis == JenisTuah.PEMULIHAN) 0 else (0 until permainan.banyakPihak).filter { permainan.bermusuhan(it, saya) == merugikan }
            .sumOf { n -> permainan.bangunan(n).count { !it.runtuh && permainan.tampak(it) && t.mencakup(it.x + 0.5f, it.y + 0.5f) } }
        val siapa = if (merugikan) "lawan" else "orangmu"
        return if (orang + gedung == 0) (if (merugikan) "tidak ada lawan tampak" else "tidak ada orangmu") else listOfNotNull("$orang $siapa".takeIf { orang > 0 }, "$gedung bangunan".takeIf { gedung > 0 }).joinToString(", ")
    }

    /** Ada tuah [dari] (null = lawan mana pun) yang merugikan dan mengenai milik kita. */
    private fun mengancam(dari: Int? = null) = !hanyaLihat && permainan.tuahAktif.any { t ->
        permainan.bermusuhan(t.pihak, saya) && (dari == null || t.pihak == dari) && t.jenis.merugikanLawan &&
            (permainan.warga.any { !it.tidur && t.mencakup(it.x, it.y, 1f) } || permainan.bangunan.any { !it.runtuh && t.mencakup(it.x + 0.5f, it.y + 0.5f, 1f) })
    }

    private fun urungRencana() {
        rencana = null
        pindahan = null
        pangkal = null
        ujung = null
        garis = null
    }

    init {
        LapisTanah.diLatar(gambar::siapkanAlam)
        // Layar yang padam membuat pemain lain menunggu.
        keepScreenOn = bersama != null
        if (permainan.penonton) pesan = "Menonton. Ketuk nama kerajaan di atas untuk berganti kerajaan"
    }

    /** Pasukan darat beserta tabib yang mengiringinya; bila sudah terpilih semua, tekan sekali lagi untuk kapal perang dan jung. */
    private fun pilihPasukan() {
        fun darat(w: Warga) = w.prajurit && !w.jenis.laut && !w.jenis.dagang && (!w.jenis.khusus || w.jenis == JenisUnit.TABIB) && w.jenis != JenisUnit.DATU
        fun armada(w: Warga) = w.jenis.laut && w.jenis != JenisUnit.PERAHU && !w.jenis.dagang
        val terpilih = permainan.warga.filter { it.terpilih }
        val kapal = permainan.warga.any(::armada) && (permainan.warga.none { darat(it) && !it.tidur } || terpilih.isNotEmpty() && terpilih.all(::darat))
        permainan.pilihYang { if (kapal) armada(it) else darat(it) }
    }

    /** "3 orang", atau "2 kapal" bila yang terpilih hanya kapal. */
    private fun sebut(n: Int) = "$n ${if (permainan.warga.all { !it.terpilih || it.jenis.laut }) "kapal" else "orang"}"

    private fun petakDi(x: Float, y: Float) =
        floor(kamera.kePetaX(x, y)).toInt() to floor(kamera.kePetaY(x, y)).toInt()

    /** Bangunan sendiri yang kena ketuk; gambarnya menjulang di atas petaknya. */
    private fun gedungKena(x: Float, y: Float, cari: (Int, Int) -> Bangunan? = permainan::bangunanDi): Bangunan? {
        for (turun in floatArrayOf(0f, 0.7f, 1.4f, 2.1f, 2.8f)) {
            val (px, py) = petakDi(x, y + turun * kamera.skala)
            val b = cari(px, py)
            // Ladang rendah, jadi hanya kena bila diketuk dekat tapaknya.
            val batas = when {
                b == null -> 0f
                b.jenis.dinding -> 0f
                b.jenis.panen > 0f -> 0.7f
                b.jenis == JenisBangunan.MENARA -> 2.8f
                else -> 1.4f
            }
            if (b != null && (turun <= batas || b.jenis == JenisBangunan.CANDI)) return b
            // Sumber tepat di titik ketuk didahulukan daripada bangunan di bawahnya.
            if (turun == 0f && peta.sumberDi(px, py) != null) return null
        }
        return null
    }

    private fun musuhDi(x: Float, y: Float): Warga? =
        terdekat(permainan.musuh.filter { !it.tidur && permainan.tampak(it) }, x, y) // yang tidur di rumah tidak tampak

    private fun gedungMusuh(x: Int, y: Int) = permainan.bangunanMusuhDi(x, y)?.takeIf { permainan.tampak(it) }

    /** Rusa diburu warga atau pasukan yang terpilih, harimau dihadang; tanpa pilihan hanya diterangkan. */
    private fun buruDi(x: Float, y: Float): Boolean {
        val w = terdekat(permainan.satwa.map { it.badan }.filter { it.nyawa > 0 && permainan.tampak(it) }, x, y) ?: return false
        gedungPilihan = null
        val n = if (hanyaLihat) 0 else suruh.serang(w)
        val rusa = w.jenis == JenisUnit.RUSA
        pesan = when {
            n > 0 && rusa -> "${sebut(n)} berburu rusa"
            n > 0 -> "${sebut(n)} menghadang harimau"
            rusa -> "Rusa ${w.nyawa}/${w.nyawaPenuh}: pilih warga, lalu ketuk rusanya untuk berburu ${Rimba.DAGING} makanan"
            else -> "Harimau ${w.nyawa}/${w.nyawaPenuh}: takut pada api dan pasukan, mengincar warga yang sendirian"
        }
        return true
    }

    /** Perintah serang bila (x, y) kena lawan. false bila di situ tidak ada lawan. */
    private fun serangDi(x: Float, y: Float): Boolean {
        val w = musuhDi(x, y)
        if (w == null && buruDi(x, y)) return true
        val b = if (w == null) gedungKena(x, y, ::gedungMusuh) else null
        val menyamar = w != null && menyamar(w)
        val nama = namaPihak(w?.let(permainan::pemilikTampak) ?: b?.pihak ?: return false)
        val sekutu = !hanyaLihat && !permainan.bermusuhan(w?.pihak ?: b!!.pihak, saya)
        gedungPilihan = null
        // Mendatangi sekutu berarti membantunya, bukan menyerangnya.
        if (sekutu && permainan.jumlahTerpilih > 0) {
            jalan(x, y)
            return true
        }
        val n = if (hanyaLihat) 0 else if (w != null) suruh.serang(w) else suruh.serang(b!!)
        if (n == 0 && !hanyaLihat) {
            // Jung tidak bersenjata: penumpangnya didaratkan di dekat sasaran.
            if (permainan.warga.any { it.terpilih && it.penumpang.isNotEmpty() }) {
                jalan(x, y)
                return true
            }
            if (permainan.warga.any { it.terpilih && it.tempur && it.jenis.laut }) {
                pesan = "Terlalu jauh dari laut untuk kapal perang"
                return true
            }
            alasanKhusus(w, b)?.let { pesan = it; return true }
        }
        if (menyamar) {
            // Yang mencurigakan bisa diperiksa; prajurit sungguhan pasti menurut saat diketuk.
            pesan = if (n > 0) "${sebut(n)} mendatangi prajurit $nama yang mencurigakan itu untuk memeriksanya"
            else if (permainan.pemilikTampak(w!!) == saya) "Prajurit ini tidak menurutimu. Pilih pasukan, lalu ketuk dia untuk memeriksanya"
            else permainan.nyawaTampak(w).let { (nyawa, penuh) -> "Prajurit $nama${if (permainan.bermusuhan(permainan.pemilikTampak(w), saya)) "" else " (sekutumu)"}: $nyawa/$penuh" }
            return true
        }
        val telik = permainan.warga.count { it.terpilih && it.jenis == JenisUnit.TELIK_SANDI }
        if (b != null && n > 0 && telik == n) {
            pesan = "${sebut(n)} menyusup ke ${namaGedung(b)} $nama untuk ${LukisSandi.tujuan(permainan.siasat(b)!!)}"
            return true
        }
        if (w != null && n > 0 && permainan.warga.all { !it.terpilih || it.jenis == JenisUnit.DUKUN }) {
            pesan = "Dukunmu mendekati ${w.jenis.nama} $nama untuk mengendalikannya"
            return true
        }
        if (w != null && n > 0 && w.asal == saya && permainan.warga.any { it.terpilih && it.jenis == JenisUnit.TABIB }) {
            pesan = "Tabibmu mendatangi ${w.jenis.nama}mu untuk membebaskannya dari dukun $nama"
            return true
        }
        val sasaran = when {
            w == null -> "${namaGedung(b!!)} $nama"
            else -> "${w.jenis.nama.replaceFirstChar(Char::uppercase)} $nama"
        }
        pesan = if (n > 0) "${sebut(n)} menyerang: $sasaran"
        else "$sasaran${if (sekutu) " (sekutumu)" else ""}: ${w?.nyawa ?: b!!.nyawa}/${w?.nyawaPenuh ?: b!!.nyawaPenuh}"
        return true
    }

    /** Telik sandi lawan ini tampak sebagai prajurit biasa di layar ini. */
    private fun menyamar(w: Warga) = permainan.pemilikTampak(w) != w.pihak

    /** Mengapa telik sandi, dukun, tabib, atau anjing yang terpilih tidak bisa disuruh ke [w] atau [b]; null = tidak ada yang khusus. */
    private fun alasanKhusus(w: Warga?, b: Bangunan?): String? {
        val terpilih = permainan.warga.filter { it.terpilih }
        if (terpilih.isEmpty() || terpilih.any { !it.jenis.khusus }) return null
        val telik = terpilih.firstOrNull { it.jenis == JenisUnit.TELIK_SANDI }
        val dukun = terpilih.any { it.jenis == JenisUnit.DUKUN }
        val tabib = terpilih.any { it.jenis == JenisUnit.TABIB }
        if (b != null) return when {
            telik == null -> if (dukun) "Dukun hanya bisa mengendalikan orang, bukan bangunan" else if (tabib) "Tabib tidak bersenjata: ia hanya mengiringi pasukanmu" else "Anjing tidak bisa merusak bangunan"
            !b.selesai -> "Telik sandi hanya bisa menyusup ke bangunan yang sudah jadi"
            permainan.siasat(b) == null -> "Telik sandi tidak bisa menyusup ke ${b.jenis.nama.lowercase()}: coba pusat kota, lumbung, pasar, barak, rumah, atau istana"
            !permainan.bisaMenyusup(telik, b) -> "Semua jalan ke sana tertutup: cari celah di pagarnya atau tunggu gerbangnya terbuka"
            else -> null
        }
        return when {
            w == null -> null
            dukun && w.jenis == JenisUnit.DATU -> "Datu tidak mempan disihir"
            dukun && w.jenis == JenisUnit.DUKUN -> "Sesama dukun tidak mempan disihir"
            dukun && w.asal >= 0 -> "Orang ini sudah dikendalikan dukun lain"
            dukun && w.jenis.laut -> "Dukun tidak bisa mengendalikan kapal"
            dukun && permainan.kebalSihir(w) -> "${w.jenis.nama.replaceFirstChar(Char::uppercase)} ini dilindungi tabib atau balai tabib di dekatnya: tunggu ia menjauh"
            telik != null -> "Telik sandi tidak bersenjata: ketuk bangunan lawan untuk menyusup"
            tabib && !dukun -> "Tabib tidak bersenjata: ia melindungi dan merawat pasukanmu, serta membebaskan orangmu yang disihir"
            else -> null
        }
    }

    /** Tunggul, bekas semak, atau puing yang diketuk, menunggu pilihan "Bersihkan" atau "Biarkan". */
    private var tunggulPilihan: Pair<Int, Int>? = null

    private fun pilihTunggul(x: Float, y: Float): Boolean {
        val (px, py) = petakDi(x, y)
        if (permainan.warga.none { it.terpilih && !it.prajurit }) return false
        val jenis = peta.tunasDi(px, py)?.takeIf { !peta.adaBangunan(px, py) }
        if (jenis == null && permainan.puingDekat(px, py) == null) return false
        tunggulPilihan = px to py
        gedungPilihan = null
        pesan = "${when (jenis) { null -> "Puing bangunan"; Sumber.KAYU -> "Tunggul pohon"; else -> "Bekas semak" }}: bersihkan atau biarkan?"
        return true
    }

    private fun namaGedung(b: Bangunan) = permainan.namaBangunan(b.jenis, b.pihak)

    private fun ketuk(x: Float, y: Float) {
        tunggulPilihan = null
        if (petunjuk.kena(x, y)) {
            petunjuk.ketuk(x, y)?.let { pesan = it }
            return
        }
        if (kotakTawaran.contains(x, y)) return jawabTawaran(x, y)
        lukisTuah.hitungan.firstOrNull { it.first.contains(x, y) }?.let {
            pesan = lukisTuah.kabar(it.second)
            return
        }
        if (bidikan != null) {
            if (!kartu.contains(x, y)) petakDi(x, y).let { (px, py) -> bidik(px, py) }
            return
        }
        if (rencana != null) {
            val (px, py) = petakDi(x, y)
            if (rencana!!.dinding) {
                // Mengetuk dua titik sama dengan menariknya.
                if (pangkal == null) pangkal = sambungan(px to py)
                ujung = px to py
                return susunGaris()
            }
            return taruhRancangan(px, py)
        }
        if (!aturKumpul && kartu.contains(x, y)) return
        if (hud.diLawan(x, y)) return gantiLawan()
        if (permainan.penonton && hud.diKita(x, y)) return gantiTontonan()
        // Ketukan di bar atas atau deret tombol kecepatan tidak diteruskan ke peta.
        if (y < hud.bawah && x >= hud.kiri && x <= hud.kanan) return
        if (y < hud.bawahKecepatan && x >= hud.kiri && x <= hud.kananKecepatan) return
        if (hud.diJam(x, y)) return
        kampungPilihan = null
        if (hanyaLihat) {
            if (!serangDi(x, y)) kampungKena(x, y)?.let { pesan = "${it.letak.nama}: ${statusKampung(it)}" }
            return
        }
        if (aturKumpul) return taruhKumpul(x, y)
        val w = wargaDi(x, y)
        if (w != null && w.jenis.muat > 0 && permainan.warga.any { it.terpilih && !it.jenis.laut }) {
            gedungPilihan = null
            val n = suruh.naikKapal(w)
            pesan = when {
                n > 0 -> "$n orang menuju jung" + if (permainan.warga.count { it.terpilih && !it.jenis.laut } > n) ", yang lain tidak muat" else ""
                w.isiKapal >= w.jenis.muat -> "Jung ini sudah penuh"
                else -> "Tidak ada pantai untuk naik ke jung ini"
            }
            return
        }
        if (w != null) {
            gedungPilihan = null
            if (ketukDua(w)) {
                permainan.pilihYang { it.jenis == w.jenis && !it.tidur && layarX(it) in 0f..width.toFloat() && badanY(it) in 0f..height.toFloat() }
            } else permainan.pilih(w)
            suara.ketukPilih()
            pesanPilihan()
            return
        }
        if (serangDi(x, y)) return
        val b = gedungKena(x, y)
        if (b == null) {
            kampungKena(x, y)?.let { return ketukKampung(it, x, y) }
            if (permainan.jumlahTerpilih == 0 && ketukSaudagar(x, y)) return
            if (!pilihTunggul(x, y)) jalan(x, y)
        } else if ((!b.selesai || b.rusak) && suruh.lanjutkanBangun(b) > 0) {
            pesan = "${if (b.selesai) "Memperbaiki" else "Melanjutkan"} ${b.jenis.nama.lowercase()}"
        } else if (b.jenis == JenisBangunan.MENARA && b.selesai && permainan.jumlahTerpilih > 0) {
            val n = suruh.isiMenara(b)
            pesan = if (n > 0) "$n orang naik ke menara" else if (b.penghuni >= b.jenis.tampung) "Menara sudah penuh" else "Yang terpilih tidak bisa naik ke menara"
        } else if (b.jenis == JenisBangunan.CANDI && permainan.warga.any { it.terpilih && it.jenis == JenisUnit.DATU } && suruh.isiMenara(b) > 0) {
            pesan = "${permainan.sebutanDatu(saya)} berlindung di dalam ${namaGedung(b)}"
        } else if (b.jenis.dinding && permainan.warga.any { it.terpilih && it.prajurit }) {
            // Pasukan yang dikirim lewat gerbang atau ke dekat pagar tidak kehilangan pilihannya.
            jalan(x, y)
        } else if (!garap(b)) {
            permainan.batalPilih()
            gedungPilihan = b
            pesan = when {
                !b.selesai -> "${namaGedung(b)}: ${(b.kemajuan / b.jenis.lamaBangun * 100).toInt()}% (pilih warga untuk melanjutkan)"
                b.rusak -> "${namaGedung(b)} rusak ${b.nyawa}/${b.nyawaPenuh}: pilih warga untuk memperbaiki"
                b.jenis == JenisBangunan.RUMAH -> "Rumah: menambah ${Permainan.PER_RUMAH} penduduk"
                b.jenis == JenisBangunan.ISTANA -> "Istana: kerja +${(permainan.zaman.bonusIstana * 100).roundToInt()}%, penduduk +${permainan.zaman.pendudukIstana}, pegawai ${permainan.zaman.pegawai}, tukang ${permainan.zaman.tukang}"
                b.jenis == JenisBangunan.BENGKEL -> "Bengkel: pilih yang akan ditempa"
                b.jenis == JenisBangunan.LUMBUNG -> "Lumbung: tempat mengantar hasil"
                b.jenis == JenisBangunan.DERMAGA -> "Dermaga: pilih kapal yang akan dibuat"
                b.jenis == JenisBangunan.PASAR -> if (permainan.pasarBuka()) "Pasar: jual beli barang, atau latih pedagang" else "Pasar tutup di malam hari, buka lagi besok pagi"
                b.sedangDiisi -> "${b.jenis.nama} sedang diisi ulang"
                b.kosong -> "${b.jenis.nama} kosong: pilih warga, ketuk untuk mengisi ulang"
                b.jenis.panen > 0f -> "${b.jenis.nama}: isi ${b.isi}/${b.jenis.isi}"
                else -> namaGedung(b)
            }
        }
    }

    /** Kampung yang balai, rumah, atau hasil buminya kena ketuk. */
    private fun kampungKena(x: Float, y: Float): Kampung? {
        for (turun in floatArrayOf(0f, 0.7f, 1.4f)) {
            val (px, py) = petakDi(x, y + turun * kamera.skala)
            desa.di(px, py)?.takeIf { permainan.dikenal(it.x, it.y) }?.let { return it }
            if (turun == 0f && peta.sumberDi(px, py) != null) return null
        }
        return null
    }

    /** Kapal saudagar asing hanya bisa dilihat; [x], [y] di layar. */
    private fun ketukSaudagar(x: Float, y: Float): Boolean {
        val sk = kamera.skala
        val s = permainan.saudagar.firstOrNull { s ->
            val l = s.letak(permainan.waktu)
            permainan.terlihat(l.x, l.y) && abs(kamera.keLayarX(l.x, l.y) - x) < sk * 1.2f && kamera.keLayarY(l.x, l.y) - y in -sk * 0.5f..sk * 2f
        } ?: return false
        gedungPilihan = null
        pesan = "${if (s.nomor % 2 == 0) "Jung saudagar dari Cina" else "Dhow saudagar dari Teluk Persia"}: membayar ${Cukai.SAUDAGAR} emas tiap melewati dermaga di tepi selat"
        return true
    }

    private fun statusKampung(k: Kampung) = when {
        k.bentrok -> "sedang diperebutkan"
        k.perebut >= 0 -> "sedang dikuasai ${if (k.perebut == saya) "pasukanmu" else permainan.kerajaanDari(k.perebut).nama}, ${(k.kemajuan * 100).toInt()}%"
        k.pemegang < 0 -> "masih merdeka"
        k.pemegang == saya && !permainan.penonton -> "bersahabat denganmu"
        !permainan.penonton && !permainan.bermusuhan(k.pemegang, saya) -> "bersahabat dengan sekutumu, ${namaPihak(k.pemegang)}"
        else -> "memihak ${permainan.kerajaanDari(k.pemegang).nama}"
    }

    /** Pedagang terpilih berdagang ke sana, pasukan menuju ke sana; tanpa pilihan, kampungnya yang dipilih. */
    private fun ketukKampung(k: Kampung, x: Float, y: Float) {
        val nama = k.letak.nama
        val terpilih = permainan.warga.filter { it.terpilih }
        if (terpilih.isNotEmpty() && terpilih.all { it.jenis.dagang }) {
            val n = suruh.berdagang(k)
            pesan = when {
                n > 0 -> "${sebut(n)} berdagang ke $nama"
                k.pemegang != saya -> "$nama belum bersahabat denganmu: kirim upeti atau kuasai dulu"
                terpilih.all { it.jenis.laut } -> "$nama jauh dari laut, perlu pedagang darat"
                else -> "$nama di seberang laut, perlu kapal dagang"
            }
            return
        }
        if (terpilih.isNotEmpty()) {
            jalan(x, y)
            val tempur = terpilih.count { it.tempur && !it.jenis.laut }
            if (tempur > 0 && (k.pemegang < 0 || permainan.bermusuhan(k.pemegang, saya))) pesan = "$tempur orang menuju $nama: bertahan di sana sampai kampungnya memihakmu"
            return
        }
        gedungPilihan = null
        kampungPilihan = k
        pesan = "$nama: ${statusKampung(k)}"
    }

    /** Keterangan [k] di kartunya. */
    private fun ceritaKampung(k: Kampung): List<String> = listOfNotNull(
        "Dikenal karena ${k.letak.barang}",
        "Manfaat: ${k.letak.hasil}",
        "Kampung ini ${statusKampung(k)}",
        when {
            k.pemegang < 0 -> "Kirim upeti, atau tempatkan ${Kampung.REGU} prajurit di dekat balainya selama ${Kampung.LAMA_REBUT.toInt()} detik"
            permainan.bermusuhan(k.pemegang, saya) -> "Tempatkan pasukan di dekat balainya untuk merebutnya"
            k.pemegang != saya -> "Kampung sekutu tidak bisa direbut selama kalian berdamai"
            else -> niagaKampung(k)
        },
        k.sisaUtusan(saya)?.let { "Utusanmu tiba ${it.toInt() + 1} detik lagi" },
    )

    /** Emas sekali jalan bagi pedagang dari pasar atau dermaga terdekat. */
    private fun niagaKampung(k: Kampung): String? {
        val hasil = listOf(JenisUnit.PEDAGANG to JenisBangunan.PASAR, JenisUnit.KAPAL_DAGANG to JenisBangunan.DERMAGA).mapNotNull { (unit, tempat) ->
            val b = permainan.bangunan.filter { it.jenis == tempat && it.selesai && !it.runtuh }.minByOrNull { hypot(it.x - k.x, it.y - k.y) }
            if (b == null || !permainan.bisaDidatangi(unit, k)) null else "${unit.nama} ${hasilNiaga(unit, b.x, b.y, k)} emas"
        }
        return if (hasil.isEmpty()) "Dirikan pasar untuk mengirim pedagang ke sini" else "Sekali jalan: ${hasil.joinToString(", ")}"
    }

    private fun aksiKampung(k: Kampung): List<Aksi> {
        if (k.pemegang == saya) {
            val dagang = permainan.warga.count { it.jenis.dagang }
            return listOf(Aksi("Pilih pedagang", if (dagang == 0) "latih dulu di pasar" else "$dagang pedagang", dagang > 0) {
                bersihkan()
                permainan.pilihYang { it.jenis.dagang }
                pesan = "Ketuk kampung tujuan mereka"
            })
        }
        if (k.pemegang >= 0) return emptyList()
        val alasan = permainan.alasanTidakBisaUpeti(k)
        val harga = permainan.hargaUpeti()
        return listOf(Aksi("Kirim upeti", alasan ?: "$harga emas, ${permainan.lamaUtusan(k).toInt()} detik", alasan == null) {
            pesan = if (suruh.upeti(k)) "Utusan pembawa upeti berangkat ke ${k.letak.nama}" else alasan ?: pesan
        })
    }

    /** Suruh warga terpilih menggarap [b]. false bila perintahnya bukan untuk ladang itu. */
    private fun garap(b: Bangunan): Boolean {
        val n = suruh.garap(b)
        if (n > 0) pesan = "$n warga menggarap ${b.jenis.nama.lowercase()}"
        return n > 0
    }

    private fun pilihRencana(jenis: JenisBangunan) {
        // Keterangannya tetap ditampilkan walau bahannya belum cukup.
        urungRencana()
        rencana = jenis
        // Mulai dari letak sah terdekat dengan tengah layar. Bila pemain sedang melihat tempat jauh,
        // mis. kota lawan, kamera kembali ke kawasan kota sendiri.
        val tengah = petakDi(width / 2f, height / 2f).takeIf { (x, y) -> permainan.diKawasan(jenis, x, y) }
            ?: (permainan.candi.x to permainan.candi.y)
        val (tx, ty) = permainan.letakTerdekat(jenis, tengah.first, tengah.second) ?: tengah
        rencanaX = tx; rencanaY = ty
        val tampak = kamera.keLayarX(tx + 0.5f, ty + 0.5f) in 0f..width.toFloat() &&
            kamera.keLayarY(tx + 0.5f, ty + 0.5f) in hud.bawah..tombol[0].top
        if (!tampak) kamera.atur(tx + 0.5f, ty + 0.5f, kamera.skala)
        if (jenis.dinding) {
            pesan = if (permainan.zaman < jenis.zaman) permainan.alasanTidakBisaBangun(jenis)!!
            else "Tarik dengan satu jari dari titik ke titik; dua jari untuk menggeser peta"
            return
        }
        pesan = permainan.alasanTidakBisaBangun(jenis) ?: when {
            !jenis.pesisir -> "Seret gambarnya atau ketuk tanah untuk memindah, lalu tekan Letakkan"
            permainan.alasanLetak(jenis, tx, ty) == null -> "Seret gambarnya atau ketuk tepi pantai, lalu tekan Letakkan"
            else -> "Tidak ada pantai yang cocok di kawasan kotamu"
        }
    }

    private fun mulaiPindah(b: Bangunan) {
        permainan.alasanTidakBisaPindah(b)?.let { pesan = it; return }
        gedungPilihan = null
        urungRencana()
        rencana = b.jenis
        pindahan = b
        rencanaX = b.x
        rencanaY = b.y
        pesan = "Seret ${b.jenis.nama.lowercase()} atau ketuk tempat barunya, lalu tekan Pindahkan"
    }

    private fun pindahkan(b: Bangunan) {
        if (suruh.pindah(b, rencanaX, rencanaY)) {
            urungRencana()
            pesan = "${b.jenis.nama} dibangun ulang di tempat baru"
        } else pesan = permainan.alasanTidakBisaPindah(b) ?: permainan.alasanLetak(b.jenis, rencanaX, rencanaY, b) ?: "Tidak bisa dipindahkan ke sini"
    }

    private fun letakkan() {
        val jenis = rencana ?: return
        if (jenis.dinding) {
            susunGaris()
            val r = garis ?: return
            val (x0, y0) = pangkal ?: return
            val (x1, y1) = ujung ?: return
            val alasan = permainan.alasanTidakBisaPagar(r)
            if (!suruh.pagar(jenis, x0, y0, x1, y1)) { pesan = alasan ?: "Tidak bisa dibangun di sini"; return }
            pesan = "${r.ruas.size} petak ${jenis.nama.lowercase()} mulai dibangun. Tarik lagi untuk melanjutkan"
            // Ujungnya menjadi pangkal garis berikutnya.
            pangkal = r.ruas.last().let { it.x to it.y }
            ujung = null
            garis = null
            return
        }
        if (suruh.bangun(jenis, rencanaX, rencanaY)) {
            rencana = null
            kelompok = Kelompok.UTAMA
            pesan = "${jenis.nama} mulai dibangun"
        } else {
            pesan = permainan.alasanTidakBisaBangun(jenis) ?: permainan.alasanLetak(jenis, rencanaX, rencanaY)
                ?: "Tidak bisa dibangun di sini"
        }
    }

    private fun latih(b: Bangunan, l: Latihan) {
        val alasan = permainan.alasanTidakBisaLatih(b, l)
        val antrean = b.antrean + 1
        val tujuan = if (l.unit.dagang) permainan.alasanTanpaNiaga(l.unit) else null
        pesan = if (suruh.latih(b, l)) "Melatih ${l.nama} (antrean $antrean): ${tujuan ?: l.unit.keunggulan}" else alasan!!
    }

    private fun tempa(i: Ilmu) {
        val alasan = permainan.alasanTidakBisaTempa(i)
        pesan = if (suruh.tempa(i)) "Menempa ${i.nama.lowercase()}: ${i.manfaat}" else alasan!!
    }

    /** Ketukan di peta sesudah menekan tombol Kumpul. */
    private fun taruhKumpul(x: Float, y: Float) {
        val b = gedungPilihan ?: return
        val (px, py) = sumberKena(x, y) ?: gedungKena(x, y)?.let { it.x to it.y } ?: petakDi(x, y)
        pesan = when {
            !suruh.titikKumpul(b, px, py) -> return beriTahu("Tidak bisa dicapai dari ${b.jenis.nama.lowercase()}, pilih tempat lain")
            abs(px - b.x) <= b.setengahX && abs(py - b.y) <= b.setengahY -> "Titik kumpul dihapus"
            b.jenis == JenisBangunan.CANDI -> "Warga baru akan langsung ke sana"
            b.jenis == JenisBangunan.DERMAGA -> "Kapal baru akan berlayar ke sana"
            else -> "Pasukan baru akan berkumpul di sana"
        }
        aturKumpul = false
    }

    private fun naikZaman() {
        val z = permainan.zamanBerikutnya ?: return
        val alasan = permainan.alasanTidakBisaNaik()
        pesan = if (suruh.naikZaman()) "Menuju Zaman ${z.nama}: unit lebih kuat dan warga lebih cepat" else alasan!!
    }

    private fun ikonHewan(hewan: Ternak, x: Float, y: Float): List<Lapis> {
        val deret = when (hewan) {
            Ternak.KERBAU -> gambar.kerbauMakan
            Ternak.AYAM -> gambar.ayamMakan
            Ternak.DOMBA -> gambar.dombaMakan
        }
        // Dua ekor supaya jelas terbaca sebagai peternakan.
        return listOf(Lapis(deret[0][0], x, y), Lapis(deret[0][3], x - 0.5f, y + 0.5f))
    }

    /** Sepotong pagar yang memanjang, untuk ikon. */
    private fun ikonPagar(j: JenisBangunan): List<Lapis> {
        val d = gambar.dinding(j.bahanKayu, rupa[saya])
        return listOf(Lapis(d.ruas[4]), Lapis(d.tiang), Lapis(d.ruas[0]), Lapis(d.ruas[4], 1f), Lapis(d.tiang, 1f))
    }

    private fun ikon(j: JenisBangunan): List<Lapis> {
        val dasar = listOf(Lapis(gambarJadi(j, saya, 0)))
        if (j.dinding) return ikonPagar(j)
        val hewan = j.ternak ?: return dasar
        return dasar + listOfNotNull(teduhan(j)?.let { Lapis(it) }) + ikonHewan(hewan, 0.6f, 0.1f)
    }

    /** Satuan berdiri menghadap pemain, untuk ikon. */
    private fun diam(j: JenisUnit) =
        rupaOrang(saya).let { r ->
            // Kapal tampak dari samping, jung dengan layar terkembang.
            r.kapal[j]?.let { it[if (it.size == 2) 1 else 0][Postur.arahIkon(j)] } ?: when (j) {
                JenisUnit.WARGA -> r.warga
                JenisUnit.PEDAGANG -> r.pedagang[1]
                else -> r.pasukan.getValue(j).jalan
            }[0][Postur.arahIkon(j)]
        }

    private fun ikonIlmu(i: Ilmu) = listOf(
        Lapis(
            when (i) {
                Ilmu.BILAH -> rupaOrang(saya).pasukan.getValue(JenisUnit.PENDEKAR).jalan[0][0]
                Ilmu.PERISAI -> diam(JenisUnit.PRAJURIT)
                Ilmu.PERKAKAS -> rupaOrang(saya).bangun[0][0]
            },
        ),
    )

    /** Bagian gambar yang berisi (tanpa bayangan tipis), supaya ikon tidak mengecil karena tepi kosong. */
    private val tepiIsi = HashMap<Gambar.Sprite, Rect>()

    private fun isiSprite(s: Gambar.Sprite) = tepiIsi.getOrPut(s) {
        val b = s.bitmap
        val piksel = IntArray(b.width * b.height)
        b.getPixels(piksel, 0, b.width, 0, 0, b.width, b.height)
        val r = Rect(b.width, b.height, 0, 0)
        for (y in 0 until b.height) for (x in 0 until b.width) if (piksel[y * b.width + x] ushr 24 > 120) {
            r.left = minOf(r.left, x); r.top = minOf(r.top, y)
            r.right = maxOf(r.right, x + 1); r.bottom = maxOf(r.bottom, y + 1)
        }
        r
    }

    /** Gambar ikon (lapis demi lapis) sebesar mungkin di dalam [ruang]. */
    private fun gambarIkon(c: Canvas, ikon: List<Lapis>, ruang: RectF) {
        fun letak(l: Lapis): RectF {
            val s = l.gambar
            val isi = isiSprite(s)
            val skalaX = s.lebar.toFloat() / s.bitmap.width
            val skalaY = s.tinggi.toFloat() / s.bitmap.height
            val x = (l.x - l.y) * Gambar.PETAK / 2 - s.jangkarX
            val y = (l.x + l.y) * Gambar.PETAK / 4 - s.jangkarY
            return RectF(x + isi.left * skalaX, y + isi.top * skalaY, x + isi.right * skalaX, y + isi.bottom * skalaY)
        }
        val letak = ikon.map(::letak)
        val semua = RectF(letak[0])
        for (r in letak) semua.union(r)
        val skala = minOf(ruang.width() / semua.width(), ruang.height() / semua.height())
        for ((l, r) in ikon.zip(letak)) {
            val kiri = ruang.centerX() + (r.left - semua.centerX()) * skala
            val atas = ruang.centerY() + (r.top - semua.centerY()) * skala
            kotak.set(kiri, atas, kiri + r.width() * skala, atas + r.height() * skala)
            c.drawBitmap(l.gambar.bitmap, isiSprite(l.gambar), kotak, catGambar)
        }
    }

    private fun susunAksi(): List<Aksi> {
        bidikan?.let { (x, y) ->
            val t = permainan.rancanganTuah(x, y) ?: return@let
            val alasan = permainan.alasanTidakBisaTuah(x, y)
            return listOf(
                Aksi("Lepaskan", if (alasan == null) perkiraanTuah(t) else "tidak bisa di sini", alasan == null) { lepaskanTuah() },
                Aksi("Urung", "simpan dulu", true) { bidikan = null; pesan = "${permainan.tuah()?.nama} belum dilepas" },
            )
        }
        val jenis = rencana
        if (jenis != null && jenis.dinding) {
            val r = garis
            val bangun = if (r == null) null else {
                val biaya = listOfNotNull("${r.kayu} kayu".takeIf { r.kayu > 0 }, "${r.batu} batu".takeIf { r.batu > 0 })
                Aksi("Letakkan", (listOf("${r.ruas.size} petak") + biaya).joinToString(", "), permainan.alasanTidakBisaPagar(r) == null) { letakkan() }
            }
            return listOfNotNull(
                bangun,
                Aksi("Selesai", if (r == null) "kembali" else "garis ini batal", true) { urungRencana(); pesan = "Selesai memagari" },
            )
        }
        pindahan?.let { b ->
            val (kayu, batu) = permainan.biayaPindah(b.jenis)
            val boleh = permainan.bisaBangun(b.jenis, rencanaX, rencanaY, kecuali = b) && permainan.alasanTidakBisaPindah(b) == null
            return listOf(
                Aksi("Pindahkan", bahan(kayu, batu), boleh) { pindahkan(b) },
                Aksi("Urung", "tidak jadi", true) { urungRencana(); gedungPilihan = b; pesan = "${b.jenis.nama} tetap di tempatnya" },
            )
        }
        if (jenis != null) return listOf(
            Aksi(
                "Letakkan", jenis.nama,
                permainan.bisaBangun(jenis, rencanaX, rencanaY) && permainan.alasanTidakBisaBangun(jenis) == null,
            ) { letakkan() },
            Aksi("Urung", "tidak jadi", true) { urungRencana(); pesan = "Batal membangun" },
        )
        val tunggul = tunggulPilihan
        if (tunggul != null) {
            val (tx, ty) = tunggul
            val tunas = peta.tunasDi(tx, ty) != null
            if (tunas || permainan.puingDekat(tx, ty) != null) return listOf(
                Aksi("Bersihkan", if (tunas) "tidak tumbuh lagi" else "pungut puingnya", true) {
                    tunggulPilihan = null
                    val n = suruh.bersihkan(tx, ty)
                    pesan = if (n > 0) "$n warga membersihkan" else "Tidak bisa dicapai"
                },
                Aksi("Biarkan", "warga ke sana", true) {
                    tunggulPilihan = null
                    val n = suruh.jalan(tx, ty)
                    if (n > 0) pesan = "$n orang berjalan"
                },
            )
            tunggulPilihan = null
        }
        kampungPilihan?.let { return aksiKampung(it) }
        val b = gedungPilihan
        if (aturKumpul) return listOf(
            Aksi("Urung", "titik kumpul tetap", true) { aturKumpul = false; pesan = "Titik kumpul tidak diubah" },
        )
        if (b != null && yakinBongkar) return listOf(
            Aksi("Ya, bongkar", permainan.hasilBongkar(b).let { (kayu, batu) -> "kembali ${bahan(kayu, batu)}" }, true) { bongkar(b) },
            Aksi("Urung", "tidak jadi", true) { yakinBongkar = false; pesan = "${b.jenis.nama} tidak jadi dibongkar" },
        )
        if (b != null && b.jenis == JenisBangunan.PASAR && b.selesai) return aksiLatih(b) + aksiPasar() + aksiTata(b, bergambar = true)
        if (b != null && b.kawanan != null) {
            val tutup = b.kawanan?.pintu == Pintu.TERBUKA
            return aksiPekerja(b) + listOf(
                Aksi(if (tutup) "Tutup pintu" else "Buka pintu", "warga ke pintu", true) {
                    pesan = if (suruh.pintu(b)) "Warga menuju pintu kandang" else "Tidak ada warga yang bisa ke pintu"
                },
            ) + aksiTata(b)
        }
        if (b != null && b.jenis.pertahanan) return aksiPekerja(b) + aksiPertahanan(b)
        if (b != null && b.selesai && b.jenis == JenisBangunan.BENGKEL) return Ilmu.values().map { i ->
            val t = permainan.tingkatIlmu(i) + 1
            val ditempa = permainan.tempa == i
            val judul = when {
                ditempa -> "${i.nama} ${(permainan.kemajuanTempa * 100).toInt()}%"
                t > Ilmu.TINGKAT_MAKS -> "${i.nama} penuh"
                else -> "${i.nama} $t"
            }
            val biaya = if (ditempa || t > Ilmu.TINGKAT_MAKS) emptyList() else permainan.biayaTempa(i)
            Aksi(judul, "", permainan.alasanTidakBisaTempa(i) == null, ikonIlmu(i), biaya) { tempa(i) }
        } + aksiTata(b, bergambar = true)
        val latihan = b?.let(permainan::latihan).orEmpty()
        if (b != null && latihan.isNotEmpty() && b.selesai) {
            val daftar = aksiLatih(b).toMutableList()
            val z = permainan.zamanBerikutnya
            if (b.jenis == JenisBangunan.CANDI && z != null) {
                val ikon = listOf(Lapis(gambar.gedung(JenisBangunan.ISTANA, rupa[saya], z.ordinal)))
                daftar.add(
                    if (permainan.sedangNaikZaman) {
                        Aksi("${z.nama} ${(permainan.kemajuanZaman * 100).toInt()}%", "", false, ikon) {
                            pesan = permainan.alasanTidakBisaNaik() ?: pesan
                        }
                    } else {
                        Aksi("Zaman ${z.nama}", "", permainan.alasanTidakBisaNaik() == null, ikon, listOf(Sumber.MAKANAN to z.makanan, Sumber.EMAS to z.emas)) {
                            naikZaman()
                        }
                    },
                )
            }
            permainan.datu()?.takeIf { it.didalam === b }?.let { d ->
                daftar.add(0, Aksi("Datu keluar", "", true, listOf(Lapis(diam(JenisUnit.DATU)))) {
                    suruh.kosongkanMenara(b)
                    bersihkan()
                    permainan.pilih(d)
                    pesan = "${permainan.sebutanDatu(saya)} kembali ke tengah pasukannya"
                })
            }
            daftar.add(Aksi("Kumpul", "", true, bendera = true) {
                aturKumpul = true
                pesan = if (b.jenis == JenisBangunan.CANDI) "Ketuk pohon, tambang, ladang, atau tanah tujuan warga baru"
                else if (b.jenis == JenisBangunan.DERMAGA) "Ketuk laut tempat kapal baru berkumpul"
                else "Ketuk tempat pasukan baru berkumpul"
            })
            return daftar + aksiTata(b, bergambar = true)
        }
        if (b != null) return aksiPekerja(b) + aksiTata(b)
        if (permainan.warga.none { it.terpilih && !it.prajurit }) {
            kelompok = Kelompok.UTAMA
            val isi = permainan.warga.filter { it.terpilih }.flatMap { it.penumpang }
            if (isi.isEmpty()) {
                listOfNotNull(aksiBerlindung(), aksiObor()).let { if (it.isNotEmpty()) return it }
                val dagang = permainan.warga.filter { it.terpilih }.takeIf { it.isNotEmpty() && it.all { w -> w.jenis.dagang } } ?: return emptyList()
                val alasan = dagang.map { it.jenis }.distinct().map { permainan.alasanTanpaNiaga(it) }.let { a -> if (a.any { it == null }) null else a.first() }
                return listOf(Aksi("Berdagang", alasan ?: "ke kampung sahabat", alasan == null) {
                    val n = suruh.berdagang(null)
                    pesan = if (n > 0) "${sebut(n)} berdagang ke kampung sahabat" else alasan ?: pesan
                })
            }
            return listOfNotNull(
                Aksi("Turunkan", "${isi.size} orang di pantai terdekat", true) {
                    pesan = if (suruh.turunkanPenumpang() > 0) "Jung merapat untuk menurunkan penumpangnya" else "Tidak ada pantai untuk merapat"
                },
                aksiObor(),
            )
        }
        val daftar = JenisBangunan.values().filter { it != JenisBangunan.CANDI && !it.gerbang && kelompokDari(it) == kelompok }.map { j ->
            Aksi(j.nama.removePrefix("Kandang "), "", permainan.alasanTidakBisaBangun(j) == null, ikon(j)) { pilihRencana(j) }
        }
        if (kelompok != Kelompok.UTAMA) return daftar + Aksi("Kembali", "bangunan lain", true) { kelompok = Kelompok.UTAMA }
        return daftar + listOf(
            Aksi("Peternakan", "", true, ikonHewan(Ternak.KERBAU, 0f, 0f)) { kelompok = Kelompok.KANDANG; pesan = "Pilih kandang" },
            Aksi("Pertahanan", "", true, ikonPagar(JenisBangunan.BENTENG)) { kelompok = Kelompok.PERTAHANAN; pesan = "Pilih menara, pagar, atau benteng" },
        )
    }

    /** Hanya datu yang terpilih: ia bisa langsung disuruh berlindung ke bangunan pusatnya. */
    private fun aksiBerlindung(): Aksi? {
        if (permainan.warga.singleOrNull { it.terpilih }?.takeIf { it.diKapal == null }?.jenis != JenisUnit.DATU) return null
        val pusat = permainan.candi
        return Aksi("Berlindung", "ke dalam ${permainan.nama(pusat)}", !pusat.runtuh) {
            if (suruh.isiMenara(pusat) > 0) pesan = "${permainan.sebutanDatu(saya)} berjalan ke ${permainan.nama(pusat)} untuk berlindung"
        }
    }

    /** Malam hari pasukan darat bisa memadamkan obornya untuk mengendap; null bila tidak ada yang bisa. */
    private fun aksiObor(): Aksi? {
        if (!permainan.bisaPadamkanObor) return null
        val regu = permainan.warga.filter { it.terpilih && it.tempur && !it.pegawai && !it.jenis.laut && it.jenis != JenisUnit.ANJING }
        if (regu.isEmpty()) return null
        val padam = regu.any { !it.padam }
        return Aksi(if (padam) "Padamkan obor" else "Nyalakan obor", if (padam) "mengendap, menyergap" else "berjalan biasa", true) {
            val n = suruh.obor(padam)
            pesan = if (n == 0) "Tidak ada yang membawa obor"
            else if (padam) "${sebut(n)} mengendap: sulit terlihat, langkahnya lebih pelan, serangan pertama lebih keras"
            else "${sebut(n)} menyalakan obornya"
        }
    }

    private fun aksiLatih(b: Bangunan) = permainan.latihan(b).map { l ->
        Aksi(
            l.nama.replaceFirstChar(Char::uppercase), "", permainan.alasanTidakBisaLatih(b, l) == null, listOf(Lapis(diam(l.unit))),
            permainan.biayaLatih(l), bintang = l.unit.khas != null,
        ) { latih(b, l) }
    }

    private fun bahan(kayu: Int, batu: Int) =
        listOfNotNull("$kayu kayu".takeIf { kayu > 0 }, "$batu batu".takeIf { batu > 0 }).joinToString(", ").ifEmpty { "tanpa bahan" }

    /**
     * Tombol memindahkan dan membongkar [b]. [bergambar] = di samping tombol bergambar: biayanya berupa ikon,
     * dan mengirim warga untuk memperbaikinya cukup satu tombol.
     */
    private fun aksiTata(b: Bangunan, bergambar: Boolean = false): List<Aksi> {
        val perbaiki = if (!bergambar || !b.rusak) emptyList() else listOf(
            Aksi("Perbaiki", "", listOf(true, false).any { permainan.calonPekerja(b, it).isNotEmpty() }, listOf(Lapis(rupaOrang(saya).bangun[0][0]))) {
                pesan = if (suruh.tempatkan(b, true) || suruh.tempatkan(b, false)) "Seorang warga memperbaiki ${b.jenis.nama.lowercase()}" else "Tidak ada warga yang bisa ke sana"
            },
        )
        if (b.jenis == JenisBangunan.CANDI) return perbaiki
        val (kayu, batu) = permainan.biayaPindah(b.jenis)
        val biaya = listOf(Sumber.KAYU to kayu, Sumber.BATU to batu).filter { it.second > 0 }
        val (kembaliKayu, kembaliBatu) = permainan.hasilBongkar(b)
        val kembali = listOf(Sumber.KAYU to kembaliKayu, Sumber.BATU to kembaliBatu).filter { it.second > 0 }
        return perbaiki + listOfNotNull(
            if (b.selesai && !b.jenis.longgar) Aksi("Pindah", bahan(kayu, batu), permainan.alasanTidakBisaPindah(b) == null, biaya = if (bergambar) biaya else emptyList()) { mulaiPindah(b) } else null,
            Aksi("Bongkar", "kembali ${bahan(kembaliKayu, kembaliBatu)}", true, biaya = if (bergambar) kembali else emptyList(), untung = true) {
                yakinBongkar = true
                pesan = "Bongkar ${b.jenis.nama.lowercase()} ini? Bahannya hanya kembali sebagian"
            },
        )
    }

    private fun bongkar(b: Bangunan) {
        if (suruh.bongkar(b)) pesan = "${b.jenis.nama} dibongkar"
        gedungPilihan = null
    }

    /** Tombol mengirim warga ke [b] tanpa memilihnya dulu: yang menganggur, atau yang sedang bekerja di tempat lain. */
    private fun aksiPekerja(b: Bangunan): List<Aksi> {
        if (!permainan.butuhPekerja(b)) return emptyList()
        fun kirim(judul: String, sebutan: String, menganggur: Boolean): Aksi {
            val n = permainan.calonPekerja(b, menganggur).size
            return Aksi(judul, "$n $sebutan", n > 0) {
                pesan = if (suruh.tempatkan(b, menganggur)) "Seorang warga menuju ${b.jenis.nama.lowercase()}" else "Tidak ada warga yang bisa ke sana"
            }
        }
        return listOf(kirim("Kirim warga", "menganggur", true), kirim("Alihkan warga", "sedang bekerja", false))
    }

    /** Jual beli di pasar, berpasangan tiap barang. */
    private fun aksiPasar(): List<Aksi> {
        val barang = listOf(Sumber.KAYU to gambar.pohon[0], Sumber.MAKANAN to gambar.semak[0], Sumber.BATU to gambar.batu[0])
        return barang.flatMap { (s, ikon) ->
            val nama = namaSumber(s).lowercase()
            val tidakJual = permainan.alasanTidakBisaJual(s)
            val tidakBeli = permainan.alasanTidakBisaBeli(s)
            val jual = permainan.hargaJual(s)
            val beli = permainan.hargaBeli(s)
            listOf(
                Aksi("Jual $nama", "", tidakJual == null, listOf(Lapis(ikon)), listOf(Sumber.EMAS to jual), untung = true) {
                    pesan = if (suruh.jual(s)) "${Dagang.PAKET} $nama terjual seharga $jual emas" else tidakJual ?: pesan
                },
                Aksi("Beli $nama", "", tidakBeli == null, listOf(Lapis(ikon)), listOf(Sumber.EMAS to beli)) {
                    pesan = if (suruh.beli(s)) "${Dagang.PAKET} $nama dibeli seharga $beli emas" else tidakBeli ?: pesan
                },
            )
        }
    }

    private fun kelompokDari(j: JenisBangunan) = when {
        j.ternak != null -> Kelompok.KANDANG
        j.pertahanan -> Kelompok.PERTAHANAN
        else -> Kelompok.UTAMA
    }

    /** Tombol untuk pagar, gerbang, atau menara yang sedang dipilih. */
    private fun aksiPertahanan(b: Bangunan) = listOfNotNull(
        if (b.selesai && b.jenis.dinding && !b.jenis.gerbang) {
            Aksi("Jadikan gerbang", permainan.alasanTidakBisaGerbang(b) ?: "langsung jadi", permainan.alasanTidakBisaGerbang(b) == null) {
                pesan = permainan.alasanTidakBisaGerbang(b) ?: "Gerbang terbuka sendiri untuk orang kita"
                if (suruh.gerbang(b)) gedungPilihan = permainan.bangunanDi(b.x, b.y) ?: b
            }
        } else null,
        if (b.penghuni > 0) Aksi("Keluarkan", "${b.penghuni} orang", true) {
            val isi = permainan.warga.filter { it.didalam === b }
            suruh.kosongkanMenara(b)
            gedungPilihan = null
            permainan.pilihYang { it in isi }
            pesanPilihan()
        } else null,
        Aksi("Bongkar", if (b.kemajuan <= 0f) "bahan kembali" else "separuh bahan kembali", true) {
            if (suruh.bongkar(b)) pesan = "${b.jenis.nama} dibongkar"
        },
    )

    /**
     * Petak sumber yang kena ketuk. Gambarnya berdiri di atas petaknya, jadi petak di bawah
     * titik ketuk juga diperiksa (pohon lebih tinggi daripada semak dan batu).
     */
    private fun sumberKena(x: Float, y: Float): Pair<Int, Int>? {
        for (turun in floatArrayOf(0f, 0.3f, 0.7f, 1.2f, 1.8f, 2.5f)) {
            val py = y + turun * kamera.skala
            val px = floor(kamera.kePetaX(x, py)).toInt()
            val ppy = floor(kamera.kePetaY(x, py)).toInt()
            if (!permainan.dikenal(px + 0.5f, ppy + 0.5f)) continue
            val s = peta.sumberDi(px, ppy) ?: continue
            val gunung = peta.medan(px, ppy) == Medan.GUNUNG
            if (turun <= 0.3f || (s == Sumber.KAYU && turun <= 1.8f) || gunung) return px to ppy
        }
        return null
    }

    private fun jalan(x: Float, y: Float) {
        gedungPilihan = null
        val sumber = sumberKena(x, y)
        if (sumber == null) gedungKena(x, y)?.let { if (garap(it)) return }
        if (sumber != null) {
            val (sx, sy) = sumber
            val jenis = peta.sumberDi(sx, sy)!!
            if (peta.ikanDi(sx, sy)) {
                val n = suruh.kumpulkan(sx, sy)
                if (n == 0 && permainan.jumlahTerpilih > 0) suruhJalan(x, y)
                pesan = if (n > 0) "$n perahu menangkap ikan" else "Kawanan ikan: ${peta.sisaDi(sx, sy)} tersisa, ditangkap perahu nelayan"
                return
            }
            if (permainan.warga.none { it.terpilih && !it.prajurit }) {
                if (permainan.jumlahTerpilih > 0) {
                    suruhJalan(x, y)
                    return
                }
                pesan = "${if (peta.bangkaiDi(sx, sy)) "Daging rusa" else namaSumber(jenis)}: ${peta.sisaDi(sx, sy)} tersisa"
                return
            }
            val n = suruh.kumpulkan(sx, sy)
            pesan = if (n > 0) "$n warga mengumpulkan ${if (peta.bangkaiDi(sx, sy)) "daging rusa" else namaSumber(jenis).lowercase()}" else "Tidak bisa dicapai"
            return
        }
        val muatan = permainan.warga.filter { it.terpilih }.sumOf { it.penumpang.size }
        val n = suruhJalan(x, y)
        if (n > 0) {
            val darat = petakDi(x, y).let { (px, py) -> peta.medan(px, py) != Medan.LAUT }
            pesan = when {
                muatan > 0 && darat -> "Berlayar untuk mendaratkan $muatan orang di sana"
                permainan.warga.all { !it.terpilih || it.jenis.laut } -> "$n kapal berlayar"
                else -> "$n orang berjalan"
            }
        }
    }

    private fun suruhJalan(x: Float, y: Float) = petakDi(x, y).let { (px, py) -> suruh.jalan(px, py) }

    private fun namaSumber(s: Sumber) = when (s) {
        Sumber.KAYU -> "Kayu"
        Sumber.MAKANAN -> "Makanan"
        Sumber.EMAS -> "Emas"
        Sumber.BATU -> "Batu"
    }

    private fun angka(n: Float) = n.toString().removeSuffix(".0").replace('.', ',')

    private fun pesanPilihan() {
        val pilihan = permainan.warga.filter { it.terpilih }
        val siapa = JenisUnit.values().map { j -> j to pilihan.count { it.jenis == j } }.filter { it.second > 0 }
            .joinToString(", ") { (j, n) -> "$n ${j.nama}" }
        val satu = pilihan.singleOrNull()
        if (satu != null && satu.jenis == JenisUnit.TELIK_SANDI) {
            pesan = "Telik sandi ${satu.nyawa}/${satu.nyawaPenuh}: ketuk candi, lumbung, atau pasar lawan untuk mencuri, barak untuk mengacau, rumah untuk mengintip"
            return
        }
        if (satu != null && satu.jenis == JenisUnit.TABIB) {
            pesan = "Tabib ${satu.nyawa}/${satu.nyawaPenuh}: menjaga yang di dalam lingkaran. Ketuk orangmu yang disihir untuk membebaskannya"
            return
        }
        if (satu != null && satu.prajurit && !satu.tempur) {
            val isi = if (satu.jenis.muat > 0) ", muatan ${satu.isiKapal}/${satu.jenis.muat}" else ""
            pesan = "${satu.jenis.nama.replaceFirstChar(Char::uppercase)} ${satu.nyawa}/${satu.nyawaPenuh}$isi: ${satu.jenis.keunggulan}"
            return
        }
        if (satu != null && satu.jenis == JenisUnit.DATU) {
            pesan = "${permainan.sebutanDatu(saya)} ${satu.nyawa}/${satu.nyawaPenuh}: ${satu.jenis.keunggulan}"
            return
        }
        if (satu != null && satu.jenis == JenisUnit.DUKUN) {
            pesan = "Dukun ${satu.nyawa}/${satu.nyawaPenuh}: " + (satu.kendalian?.let { "sedang mengendalikan ${it.jenis.nama} ${permainan.kerajaanDari(it.asal).nama}. Ketuk lawan lain untuk berganti" } ?: satu.jenis.keunggulan)
            return
        }
        if (satu != null && satu.asal >= 0) {
            pesan = "${satu.jenis.nama.replaceFirstChar(Char::uppercase)} ${permainan.kerajaanDari(satu.asal).nama} ${satu.nyawa}/${satu.nyawaPenuh}: menurut kepadamu selama dukunmu hidup"
            return
        }
        if (satu != null && satu.prajurit) {
            pesan = "${satu.pangkat.nama} ${satu.jenis.nama}".trim().replaceFirstChar(Char::uppercase) +
                " ${satu.nyawa}/${satu.nyawaPenuh}, daya ${satu.daya} tiap ${angka(satu.jedaSerang)} detik, " +
                "laju ${angka(satu.laju)}×: ${satu.jenis.keunggulan}"
            return
        }
        pesan = if (siapa.isEmpty()) "Tidak ada yang terpilih" else "$siapa terpilih"
    }

    override fun onDraw(c: Canvas) {
        geserTepi()
        gedungPilihan?.let { if (it.runtuh) gedungPilihan = null }
        pindahan?.let { if (it.runtuh || !it.selesai) urungRencana() }
        // Tuahnya bisa tidak lagi siap selagi dibidik, mis. saat perintahnya baru sampai dari server.
        if (bidikan != null && permainan.alasanTidakBisaTuah() != null) bidikan = null
        if (hanyaLihat) lepasPerintah()
        gambarDunia(c)
        if (rencana == null && bidikan == null) petunjuk.gambarPenanda(c, kamera)

        if (sentuhan == Sentuhan.KOTAK) {
            lukis.cat.color = Color.argb(60, 255, 255, 255)
            c.drawRect(minOf(awalX, kiniX), minOf(awalY, kiniY), maxOf(awalX, kiniX), maxOf(awalY, kiniY), lukis.cat)
            lukis.cat.style = Paint.Style.STROKE
            lukis.cat.strokeWidth = 2 * dp
            lukis.cat.color = Color.WHITE
            c.drawRect(minOf(awalX, kiniX), minOf(awalY, kiniY), maxOf(awalX, kiniX), maxOf(awalY, kiniY), lukis.cat)
            lukis.cat.style = Paint.Style.FILL
        }
        if (sentuhan == Sentuhan.TARIK) {
            lukis.cat.color = Color.rgb(255, 230, 120)
            lukis.cat.strokeWidth = 2 * dp
            for (w in permainan.warga) if (w.terpilih) {
                c.drawLine(layarX(w), badanY(w), kiniX, kiniY, lukis.cat)
            }
            c.drawCircle(kiniX, kiniY, 8 * dp, lukis.cat)
        }

        gambarAtas(c)
        val pemenang = permainan.hasil
        if (tamat) {
            gambarHasil(c, pemenang != null && permainan.menang(saya))
            return
        }
        // Di layar lebar minimap muat di samping bar; selain itu di bawah deret kecepatan dan pesan.
        val atasMini = if (width - hud.kanan >= minimap.lebarnya + 10 * dp) atasAman + 6 * dp else hud.bawahKecepatan + 8 * dp
        minimap.atur(width - 6 * dp, atasMini)
        minimap.gambar(c, kamera, width, height)
        val atasTombol = aksi.minOfOrNull { it.kotak.top } ?: tombol[0].top.takeIf { !hanyaLihat } ?: height.toFloat()
        if (petunjuk.gambar(c, kamera, atasAman, minimap.kiri, atasTombol)) postInvalidateOnAnimation()
        var atasKabar = gambarTawaran(c, maxOf(bawahPesan, petunjuk.bawah) + 6 * dp)
        atasKabar = lukisTuah.hitungMundur(c, 6 * dp, minimap.kiri - 6 * dp, atasKabar, SystemClock.uptimeMillis())
        if (permainan.tuahAktif.isNotEmpty() && mengancam()) {
            gambarKabar(c, "Terkena tuah lawan!", Color.rgb(112, 38, 128), atasKabar)
            atasKabar += 32 * dp
        }
        if (permainan.diserang > 0f) {
            gambarKabar(c, "Kita diserang!", Gaya.UTAMA, atasKabar)
            atasKabar += 32 * dp
        }
        permainan.datu()?.let { if (it.kena > 0f) datuDiserangSampai = SystemClock.uptimeMillis() + LAMA_BACA }
        if (SystemClock.uptimeMillis() < datuDiserangSampai) {
            gambarKabar(c, "Datu diserang!", Gaya.UTAMA, atasKabar)
            atasKabar += 32 * dp
        }
        if (SystemClock.uptimeMillis() < kabarSandiSampai) {
            gambarKabar(c, isiKabarSandi, LukisSandi.UNGU, atasKabar)
            atasKabar += 32 * dp
        }
        if (!hanyaLihat) atasKabar = lukisSandi.intipan(c, 6 * dp, minimap.kiri - 6 * dp, atasKabar)
        if (SystemClock.uptimeMillis() < dewasaSampai) {
            gambarKabar(c, "Anak telah dewasa!", Gaya.HIJAU, atasKabar)
            atasKabar += 32 * dp
        }
        if (!hanyaLihat) {
            gambarSamping(c)
            gambarTombol(c)
            gambarKartu(c)
        }
        petaBesar.gambar(c, kamera, minimap, atasAman)
        // Paling atas, supaya ucapan teman tetap terbaca selagi peta besar terbuka; di sana letaknya di bawah petanya.
        if (petaBesar.terbuka) ucapanBaru(c, height - 14 * dp, dariBawah = true) else ucapanBaru(c, atasKabar)
    }

    private var statistik: PanelStatistik? = null

    private fun bukaStatistik() {
        if (statistik != null) return
        statistik = PanelStatistik(context as Activity, permainan, suruh, ::pemain, { !hanyaLihat }) { statistik = null; invalidate() }.also { it.tampilkan() }
    }

    /** Tawaran damai yang menunggu jawaban pemain, dan tempat kartunya di layar. */
    private val kotakTawaran = RectF()
    private val tombolTerima = RectF()
    private val tombolTolak = RectF()
    private var penawar = -1

    /** Yang paling lama menunggu; -1 = tidak ada. */
    private fun penawarDamai() = if (hanyaLihat) -1 else (0 until permainan.banyakPihak).filter { permainan.tawaranDamai(it, saya) > 0f }.minByOrNull { permainan.tawaranDamai(it, saya) } ?: -1

    /** Kartu tawaran damai di kiri atas; mengembalikan tepi bawahnya. */
    private fun gambarTawaran(c: Canvas, atas: Float): Float {
        kotakTawaran.setEmpty()
        penawar = penawarDamai()
        if (penawar < 0) return atas
        val lebar = minOf(minimap.kiri - 12 * dp, 290 * dp)
        kotakTawaran.set(6 * dp, atas, 6 * dp + lebar, atas + 72 * dp)
        Gaya.panel(c, lukis.cat, kotakTawaran, dp)
        lukis.cat.color = rupa[penawar].warna
        c.drawCircle(kotakTawaran.left + 15 * dp, atas + 15.5f * dp, 5.5f * dp, lukis.cat)
        hud.tulis(c, "${namaPihak(penawar)} menawarkan damai", kotakTawaran.left + 27 * dp, atas + 20 * dp, 13.5f, Gaya.AKSEN, Paint.Align.LEFT, lebar - 37 * dp, tebal = true)
        val tengah = kotakTawaran.left + lebar * 0.6f
        tombolTerima.set(kotakTawaran.left + 8 * dp, atas + 29 * dp, tengah - 3 * dp, atas + 64 * dp)
        tombolTolak.set(tengah + 3 * dp, atas + 29 * dp, kotakTawaran.right - 8 * dp, atas + 64 * dp)
        hud.gambarTombol(c, tombolTerima, Perabot.SIAP)
        hud.gambarTombol(c, tombolTolak, Gaya.TOMBOL)
        hud.tulis(c, "Terima (${permainan.tawaranDamai(penawar, saya).toInt() + 1})", tombolTerima.centerX(), tombolTerima.centerY() + 5 * dp, 14f, Gaya.TERANG, lebar = tombolTerima.width() - 8 * dp, tebal = true)
        hud.tulis(c, "Tolak", tombolTolak.centerX(), tombolTolak.centerY() + 5 * dp, 14f, Gaya.TEKS, lebar = tombolTolak.width() - 8 * dp, tebal = true)
        return kotakTawaran.bottom + 6 * dp
    }

    private fun jawabTawaran(x: Float, y: Float) {
        if (penawar < 0) return
        if (tombolTerima.contains(x, y)) PanelStatistik.damai(context as Activity, permainan, suruh, penawar)
        else if (tombolTolak.contains(x, y) && suruh.jawabDamai(penawar, false)) pesan = "Tawaran damai ${namaPihak(penawar)} ditolak"
    }

    /** Ucapan pemain lain tampil sebentar di kiri atas; selengkapnya di tombol obrolan. */
    private fun ucapanBaru(c: Canvas, batasnya: Float, dariBawah: Boolean = false) {
        val baru = bersama?.ucapanBaru().orEmpty()
        val lebar = if (minimap.kotak.right > 0f && !tamat && !dariBawah) minimap.kiri - 12 * dp else width - 12 * dp
        hud.gambarUcapan(c, batasnya, dariBawah, minOf(lebar, 360 * dp), minOf(height * 0.4f, 240 * dp), baru.map { (u, umur) ->
            val nama = if (u.dari == bersama?.ruang?.saya) "Kamu" else if (u.penonton) "${u.nama} (penonton)" else u.nama
            val warna = if (u.kerajaan.isEmpty()) Gaya.REDUP else RupaKerajaan.dari(u.kerajaan).warna
            Hud.Melayang(nama, u.isi, warna, (minOf(umur, Obrolan.lamaTampil(u.isi) - umur) / 250f).coerceIn(0f, 1f))
        })
        // Sesudah permainan berhenti layarnya tidak digambar terus.
        if (tamat && baru.isNotEmpty()) postInvalidateOnAnimation()
    }

    /** Kosongkan semua pilihan dan tombol perintah. */
    private fun lepasPerintah() {
        bersihkan()
        if (permainan.jumlahTerpilih > 0) permainan.batalPilih()
        aksi = emptyList()
        for (t in tombol + tombolSamping) t.setEmpty()
        kartu.setEmpty()
    }

    /** Keterangan bangunan yang dipilih atau sedang direncanakan, di atas tombol aksi. */
    private fun gambarKartu(c: Canvas) {
        kartu.setEmpty()
        if (bidikan != null) {
            val t = permainan.tuah() ?: return
            lukis.tulisan.textSize = 11 * dp
            val ruang = minOf(width - 16 * dp, 360 * dp) - 20 * dp
            return panelKartu(c, t.nama, hud.bungkus(t.jenis.arti.replaceFirstChar(Char::uppercase), ruang, ruang, 3))
        }
        // Selagi memagari, peta di bawah jari jangan tertutup; biayanya ada di tombol.
        if (rencana?.dinding == true && pangkal != null) return
        val k = kampungPilihan
        if (k != null && rencana == null) return panelKartu(c, "Kampung ${k.letak.nama}", ceritaKampung(k))
        val b = gedungPilihan
        val jenis = rencana ?: b?.jenis?.takeIf { !aturKumpul } ?: return
        val baris = ArrayList(jenis.keterangan)
        baris[1] = "Manfaat: ${baris[1]}"
        // Yang sudah berdiri tidak perlu harganya; kartunya jadi tidak menutupi peta di layar lebar.
        if (rencana == null && b?.selesai == true) baris.removeAt(0)
        pindahan?.let {
            val (kayu, batu) = permainan.biayaPindah(jenis)
            baris.clear()
            baris.add("Biaya memindahkan: ${bahan(kayu, batu)} · dibangun ulang ${jenis.lamaBangun.toInt()} detik")
            baris.add("Hijau = boleh di situ, merah = tidak")
        }
        // Di layar lebar kartunya menutupi dermaga dan pasar: cukup manfaatnya. Keunggulan kapal tetap muncul saat dibuat.
        if ((jenis == JenisBangunan.DERMAGA || jenis == JenisBangunan.PASAR) && width > height) baris.subList(baris.indexOfFirst { it.startsWith("Manfaat") } + 1, baris.size).clear()
        if (rencana == null && b != null && b.selesai) permainan.latihan(b).firstOrNull { it.unit.khas != null }?.let { l ->
            // Manfaat barak sudah jelas; barisnya dipakai untuk ini supaya kartunya tidak makin tinggi.
            if (jenis == JenisBangunan.BARAK) baris.removeAt(0)
            baris.add("★ ${l.nama.replaceFirstChar(Char::uppercase)}, satuan khas ${permainan.kerajaan.nama} (${l.zaman.nama}):")
            baris.add(l.unit.keunggulan)
        }
        // Di layar lebar, telik sandi dan anjing cukup diterangkan saat dilatih.
        if (jenis == JenisBangunan.BARAK && width > height) baris.removeAll { i -> Latihan.values().any { it.unit.khusus && i.startsWith("${it.nama}:", ignoreCase = true) } }
        if (jenis == JenisBangunan.DERMAGA) selatDermaga(b.takeIf { rencana == null })?.let(baris::add)
        if (rencana == null && b != null) permainan.pekerjaDi(b).let { if (it > 0) baris.add("Dikerjakan $it warga") }
        rencana?.takeIf { pindahan == null }?.let { r -> permainan.alasanTidakBisaBangun(r)?.let { baris.add("Belum bisa: $it") } }
        if (rencana == null && b != null && b.selesai && jenis == JenisBangunan.MENARA) {
            baris.add(if (b.penghuni == 0) "Kosong: pilih orang, lalu ketuk menara ini" else "Berisi ${b.penghuni} dari ${jenis.tampung} orang")
        }
        if (rencana == null && b != null && b.selesai && jenis.panen > 0f) {
            val pintu = when (b.kawanan?.pintu) {
                Pintu.TERBUKA -> " · pintu terbuka"
                Pintu.PULANG -> " · hewan sedang pulang"
                Pintu.TERTUTUP -> " · pintu tertutup"
                null -> ""
            }
            baris.add(if (b.kosong) "Sekarang kosong: pilih warga, ketuk untuk mengisi" else "Sisa ${b.isi} makanan$pintu")
        }
        panelKartu(c, permainan.namaBangunan(jenis), baris)
    }

    /** Keterangan cukai dermaga [b], atau di tempat dermaga yang sedang direncanakan; null = bukan di tepi selat. */
    private fun selatDermaga(b: Bangunan?): String? {
        val selat = permainan.selatDi(b?.x ?: rencanaX, b?.y ?: rencanaY)?.nama
        return when {
            selat == null -> "Cukai: hanya dermaga di tepi selat yang memungutnya".takeIf { b == null }
            b == null || !b.selesai -> "★ $selat: kapal yang lewat akan membayar cukai"
            else -> "★ $selat: ${b.cukai} emas cukai sudah terkumpul"
        }
    }

    private fun panelKartu(c: Canvas, judul: String, baris: List<String>) {
        val lebar = minOf(width - 16 * dp, (if (width > height) 440 else 360) * dp)
        val ruang = lebar - 16 * dp
        lukis.tulisan.textSize = 12 * dp
        // Yang jauh melebihi kartunya disambung ke baris berikutnya; yang sedikit lebih cukup dikecilkan.
        val tulisan = baris.flatMap { if (lukis.tulisan.measureText(it) > ruang * 1.15f) hud.bungkus(it, ruang, ruang, 3) else listOf(it) }
        val tinggi = (34 + tulisan.size * 16) * dp
        val bawah = (aksi.minOfOrNull { it.kotak.top } ?: tombol[0].top) - 8 * dp
        kartu.set((width - lebar) / 2, bawah - tinggi, (width + lebar) / 2, bawah)
        Gaya.panel(c, lukis.cat, kartu, dp)
        hud.tulis(c, judul, kartu.centerX(), kartu.top + 22 * dp, 18f, Gaya.TEKS, lebar = ruang, huruf = Huruf.JUDUL)
        for ((i, isi) in tulisan.withIndex()) {
            hud.tulis(c, isi, kartu.centerX(), kartu.top + (40 + i * 16) * dp, 12f, Gaya.TEKS, lebar = ruang)
        }
    }

    /** Tulisan kabar penting di kiri atas. */
    private fun gambarKabar(c: Canvas, isi: String, warna: Int, atas: Float) {
        kotak.set(6 * dp, atas, 152 * dp, atas + 27 * dp)
        Gaya.panel(c, lukis.cat, kotak, dp, warna, Gaya.TALI)
        hud.tulis(c, isi, kotak.centerX(), atas + 18.5f * dp, 13f, Gaya.TERANG, lebar = kotak.width() - 10 * dp, tebal = true)
    }

    private val layarAkhir by lazy { LayarAkhir(lukis, hud, permainan, dp) }

    private fun gambarHasil(c: Canvas, menang: Boolean) {
        /** Saat main bersama, nama pemainnya ikut disebut. */
        fun peserta(n: Int) = permainan.kerajaanDari(n).nama.let { k -> bersama?.namaPemain(n)?.let { "$it ($k)" } ?: k }
        fun runtuh(n: Int) = if (permainan.datuGugur(n)) "${permainan.sebutanDatu(n)} telah gugur"
            else "${permainan.namaBangunan(JenisBangunan.CANDI, n)} ${permainan.kerajaanDari(n).nama} telah roboh"
        val pemenang = permainan.hasil
        val juara = (0 until permainan.banyakPihak).filter { permainan.menang(it) }
        val berdiri = juara.filter { !permainan.kalah(it) }
        val teman = juara.filter { it != saya }
        // Kerajaannya runtuh, tetapi timnya masih bertarung.
        val harapan = pemenang == null && !permainan.penonton && permainan.tim() != Tim.NETRAL && (0 until permainan.banyakPihak).any { !permainan.kalah(it) && permainan.tim(it) == permainan.tim() }
        fun sebut(siapa: List<Int>) = if (siapa.size <= 3) siapa.joinToString(" dan ") { peserta(it) } else "${siapa.size} kerajaan"
        val runtuhSemua = (0 until permainan.banyakPihak).count { permainan.kalah(it) }
        val kabar = when {
            permainan.penonton -> "${sebut(berdiri)} menang"
            !menang -> runtuh(saya)
            permainan.kalah(saya) -> "Timmu menang walau kerajaanmu runtuh"
            teman.isNotEmpty() -> "Menang bersama ${sebut(teman)}"
            permainan.banyakPihak == 2 -> runtuh(1 - saya)
            else -> "Semua kerajaan lain telah runtuh"
        }
        val sebab = when {
            permainan.penonton || menang && berdiri.size > 1 -> if (runtuhSemua == 0) "Semua kerajaan sudah berdamai." else if (berdiri.size > 1) "Tidak ada lagi yang bermusuhan." else "Semua kerajaan lain telah runtuh."
            harapan -> "${Tim.nama(permainan.tim())} masih bertarung: tonton sampai selesai, kamu bisa ikut menang."
            menang -> if (permainan.susunan.aturan.datu) "Menang dengan merobohkan pusat lawan atau mengalahkan datunya." else "Bangunan pusat lawan roboh adalah cara menang."
            pemenang != null && (bersama != null || berdiri.size > 1) -> "Pemenangnya ${sebut(berdiri)}."
            else -> "Kiat bertahan ada di menu Cara bermain."
        }
        val pilihan = ArrayList<Pair<RectF, String>>()
        tombolLagi.setEmpty()
        tombolTonton.setEmpty()
        // Saat main bersama, permainan berikutnya dimulai dari room.
        if (bersama == null) pilihan.add(tombolLagi to "Main lagi")
        // Kerajaan lain masih bertarung: pemain yang kalah boleh meneruskan menonton.
        if (pemenang == null) pilihan.add(tombolTonton to "Tonton")
        pilihan.add(tombolKePeta to if (bersama == null) "Keluar" else if (pemenang == null) "Keluar room" else "Kembali ke room")
        val atas = if (bersama != null) hud.bawahKecepatan + 6 * dp else atasAman + 8 * dp
        layarAkhir.gambar(c, width.toFloat(), height.toFloat(), atas, LayarAkhir.Isi(
            if (permainan.penonton) "SELESAI" else if (menang) "MENANG!" else if (harapan) "RUNTUH" else "KALAH", if (menang || permainan.penonton) Gaya.HIJAU else Gaya.AKSEN,
            "$kabar · ${lamaMain(if (pemenang != null && (menang || permainan.penonton)) permainan.waktu else permainan.catatan(saya).runtuh)}", sebab, if (permainan.penonton) pemenang!! else saya, permainan.penonton,
            { bersama?.namaPemain(it)?.let { n -> "$n (${permainan.kerajaanDari(it).nama})" } ?: permainan.kerajaanDari(it).nama }, pilihan,
        ))
        if (bersama == null) return
        // Obrolan tetap bisa dibuka sesudah permainan selesai.
        hud.gambarTombolObrolan(c, bersama.belumDibaca)
        ucapanBaru(c, hud.bawahKecepatan + 6 * dp)
    }

    /** Belah ketupat tapak bangunan berpusat di petak (x, y). */
    private fun tapak(c: Canvas, x: Int, y: Int, r: Int, warna: Int, isi: Boolean) {
        val x0 = (x - r).toFloat(); val x1 = (x + r + 1).toFloat()
        val y0 = (y - r).toFloat(); val y1 = (y + r + 1).toFloat()
        jalurTapak.rewind()
        jalurTapak.moveTo(kamera.keLayarX(x0, y0), kamera.keLayarY(x0, y0))
        jalurTapak.lineTo(kamera.keLayarX(x1, y0), kamera.keLayarY(x1, y0))
        jalurTapak.lineTo(kamera.keLayarX(x1, y1), kamera.keLayarY(x1, y1))
        jalurTapak.lineTo(kamera.keLayarX(x0, y1), kamera.keLayarY(x0, y1))
        jalurTapak.close()
        lukis.cat.color = warna
        lukis.cat.style = if (isi) Paint.Style.FILL else Paint.Style.STROKE
        lukis.cat.strokeWidth = 2 * dp
        c.drawPath(jalurTapak, lukis.cat)
        lukis.cat.style = Paint.Style.FILL
    }

    private fun bilah(
        c: Canvas, x: Float, y: Float, bagian: Float,
        warna: Int = Color.rgb(120, 220, 90), setengah: Float = 24 * dp,
    ) {
        lukis.cat.color = Color.argb(180, 0, 0, 0)
        c.drawRect(x - setengah, y, x + setengah, y + 6 * dp, lukis.cat)
        lukis.cat.color = warna
        val kiri = x - setengah + dp
        c.drawRect(kiri, y + dp, kiri + 2 * (setengah - dp) * bagian.coerceIn(0f, 1f), y + 5 * dp, lukis.cat)
    }

    /** Sprite bangunan yang didirikan selama permainan. */
    private fun gambarGedung(b: Bangunan) = when {
        !b.selesai && b.jenis == JenisBangunan.MENARA -> gambar[if (b.kemajuan < b.jenis.lamaBangun / 2) "fondasi_menara_0" else "fondasi_menara_1"]
        !b.selesai && b.jenis.dinding -> gambar[if (b.jenis.bahanKayu) "fondasi_dinding_0" else "fondasi_dinding_1"]
        !b.selesai && b.jenis == JenisBangunan.DERMAGA ->
            gambar.fondasiDermaga[(b.kemajuan / b.jenis.lamaBangun * 3).toInt().coerceIn(0, 2)][permainan.sisiDermaga(b.x, b.y)]
        b.jenis == JenisBangunan.MENARA -> gambar.gedung(b.jenis, rupa[b.pihak], if (b.penghuni > 0) 1 else 0)
        !b.selesai -> (b.kemajuan / b.jenis.lamaBangun * 3).toInt().coerceIn(0, 2).let {
            if (b.jenis.panen > 0f) gambar.lahan[it] else gambar.fondasi[it]
        }
        b.gambar != null -> gambar[b.gambar!!]
        b.kosong -> gambar["${b.jenis.name.lowercase()}_kosong"]
        else -> gambarJadi(b.jenis, b.pihak, if (b.jenis == JenisBangunan.DERMAGA) permainan.sisiDermaga(b.x, b.y) else (b.x + b.y) and 1)
    }

    /** Bangunan kecil di sudut belakang kandang; null = bukan kandang. */
    private fun teduhan(jenis: JenisBangunan) = when (jenis.ternak) {
        Ternak.KERBAU -> gambar["teduhan"]
        Ternak.AYAM -> gambar["rumah_unggas"]
        Ternak.DOMBA -> gambar["teduh_domba"]
        null -> null
    }

    /** Pertahanan yang sudah berdiri menurut petak dan pihaknya, untuk menyambung ruas pagar. */
    private val petakDinding = HashMap<Int, Bangunan>()

    private fun catatDinding(gedung: List<Bangunan>) {
        petakDinding.clear()
        for (b in gedung) if (b.jenis.pertahanan && b.selesai) petakDinding[b.y * peta.lebar + b.x] = b
    }

    /** Arah tetangga yang disambung; tetangga serong hanya bila tidak sudah tersambung lewat sisinya. */
    private fun sambunganDinding(x: Int, y: Int, ada: (Int, Int) -> Boolean) = PotretJalan.ARAH.indices.filter { i ->
        val (dx, dy) = PotretJalan.ARAH[i]
        ada(x + dx, y + dy) && (dx == 0 || dy == 0 || !ada(x + dx, y) && !ada(x, y + dy))
    }

    /** Satu petak pagar, benteng, atau gerbang: ruas di belakang tiang dulu, lalu yang di depan. */
    private fun gambarDinding(c: Canvas, jenis: JenisBangunan, pihak: Int, x: Int, y: Int, sambung: List<Int>, terbuka: Boolean, zoom: Float) {
        val d = gambar.dinding(jenis.bahanKayu, rupa[pihak])
        // Gerbang mengikuti garis pagarnya; kalau sendirian, melintangi jalan di bawahnya.
        val garis = when {
            !jenis.gerbang -> -1
            else -> (0..3).firstOrNull { it in sambung && it + 4 in sambung } ?: sambung.firstOrNull()?.rem(4)
                ?: if (jalanDi(x + 1, y) || jalanDi(x - 1, y)) 2 else 0
        }
        fun ruas(depan: Boolean) {
            for (i in sambung) {
                val (dx, dy) = PotretJalan.ARAH[i]
                if ((dx + dy > 0) == depan && (garis < 0 || i % 4 != garis)) sprite(c, d.ruas[i], x + 0.5f, y + 0.5f, zoom)
            }
        }
        ruas(false)
        sprite(c, if (garis < 0) d.tiang else d.gerbang[garis][if (terbuka) 1 else 0], x + 0.5f, y + 0.5f, zoom)
        ruas(true)
    }

    private fun gedung(c: Canvas, b: Bangunan, zoom: Float) {
        val s = gambarGedung(b)
        sprite(c, s, b.x + 0.5f, b.y + 0.5f, zoom)
        penutup.catat(s, b.x + 0.5f, b.y + 0.5f)
    }

    /** [lebih] = kelonggaran untuk benda yang lebih lebar daripada bangunan. */
    private fun terlihat(x: Int, y: Int, lebih: Float = 0f) =
        kamera.keLayarX(x + 0.5f, y + 0.5f) in -kamera.skala * (2 + lebih)..width + kamera.skala * (2 + lebih) &&
            kamera.keLayarY(x + 0.5f, y + 0.5f) in -kamera.skala * (2 + lebih)..height + kamera.skala * (3 + lebih)

    private fun jalanDi(x: Int, y: Int) = y * peta.lebar + x in permainan.jalanTanah

    /** Lingkaran jangkauan [jari] petak di tanah. */
    private fun lingkar(c: Canvas, x: Int, y: Int, jari: Float, warna: Int) = lingkar(c, x.toFloat(), y.toFloat(), jari, warna)
    private fun lingkar(c: Canvas, x: Float, y: Float, jari: Float, warna: Int) {
        val px = kamera.keLayarX(x + 0.5f, y + 0.5f)
        val py = kamera.keLayarY(x + 0.5f, y + 0.5f)
        val r = jari * kamera.skala * 1.4142f
        lukis.cat.style = Paint.Style.STROKE
        lukis.cat.strokeWidth = 1.5f * dp
        lukis.cat.color = warna
        c.drawOval(px - r, py - r / 2, px + r, py + r / 2, lukis.cat)
        lukis.cat.style = Paint.Style.FILL
    }

    private fun gambarJadi(jenis: JenisBangunan, pihak: Int, ragam: Int) =
        if (jenis.dinding) gambar.dinding(jenis.bahanKayu, rupa[pihak]).tiang
        else gambar.gedung(jenis, rupa[pihak], when (jenis) {
            JenisBangunan.RUMAH, JenisBangunan.DERMAGA -> ragam
            JenisBangunan.ISTANA, JenisBangunan.PASAR -> permainan.zaman(pihak).ordinal
            else -> 0
        })

    /**
     * Digambar per diagonal dari belakang ke depan (x + y naik), sehingga benda
     * di depan menutupi yang di belakangnya.
     */
    private fun gambarDunia(c: Canvas) {
        c.drawColor(LapisTanah.LAUT)
        val sk = kamera.skala
        val zoom = sk * 2 / Gambar.PETAK // dari piksel gambar ke layar
        tanah.gambar(c, kamera)
        hujan.sungai(c)

        // Rentang diagonal (x+y) dan selisih (x-y) yang terlihat, dengan ruang untuk benda tinggi.
        val tengahD = kamera.pusatX + kamera.pusatY
        val tengahS = kamera.pusatX - kamera.pusatY
        val dAwal = (tengahD - height / sk - 5).toInt().coerceAtLeast(0)
        val dAkhir = (tengahD + height / sk + 11).toInt().coerceAtMost(peta.lebar + peta.tinggi - 2)
        val sAwal = tengahS - width / 2f / sk - 5
        val sAkhir = tengahS + width / 2f / sk + 5

        // Riak di laut dan sungai.
        val jam = SystemClock.uptimeMillis()
        for (d in dAwal..dAkhir) {
            val xAwal = maxOf(0, d - peta.tinggi + 1, ((d + sAwal) / 2).toInt())
            val xAkhir = minOf(peta.lebar - 1, d, ((d + sAkhir) / 2).toInt() + 1)
            for (x in xAwal..xAkhir) {
                val y = d - x
                val m = peta.medan(x, y)
                if (m != Medan.LAUT && m != Medan.SUNGAI) continue
                val acak = Peta.acak(x + 3, y + 5)
                if (m == Medan.LAUT && acak % 3 != 0) continue
                val dx = 0.3f + (acak / 100 % 5) * 0.1f
                riak.tambah(
                    kamera.keLayarX(x + dx, y + 0.5f), kamera.keLayarY(x + dx, y + 0.5f),
                    acak, jam, sk * 0.22f, sk * 0.35f,
                )
                // Sungai yang meluap beriak lebih rapat dan lebih cepat.
                if (m == Medan.SUNGAI && hujan.deras > 0.3f) for (k in 1..2) riak.tambah(
                    kamera.keLayarX(x + 0.33f * k, y + 0.2f + 0.3f * k), kamera.keLayarY(x + 0.33f * k, y + 0.2f + 0.3f * k),
                    acak * (k + 2), jam * 3, sk * 0.3f, sk * 0.9f,
                )
            }
        }
        riak.gambar(c)

        gambarJembatan(c, zoom)
        kota.lantaiAlun(c, zoom)
        desa.lantai({ x, y -> terlihat(x, y, 4f) }) { s, x, y -> sprite(c, s, x, y, zoom) }

        val adaTuah = permainan.tuahAktif.isNotEmpty()

        // Ladang dan lantai pasar rata dengan tanah: digambar paling dulu agar warga tampak di dalamnya.
        semuaGedung.clear()
        for (n in 0 until permainan.banyakPihak) for (b in permainan.bangunan(n)) if (terlihat(b.x, b.y) && permainan.tampak(b)) semuaGedung.add(b)
        // Yang didirikan selama permainan; bangunan awal digambar bersama benda peta.
        val didirikan = semuaGedung.filter { it.gambar == null && !it.runtuh }
        catatDinding(didirikan)
        for (b in didirikan) if (b.jenis.panen > 0f) {
            sprite(c, gambarGedung(b), b.x + 0.5f, b.y + 0.5f, zoom)
        } else if (b.jenis == JenisBangunan.PASAR && b.selesai) kota.lantaiPasar(c, b, zoom)

        if (adaTuah) lukisTuah.tanah(c)
        val bidik = bidikan?.let { (x, y) -> permainan.rancanganTuah(x, y) }
        val bolehBidik = bidikan?.let { (x, y) -> permainan.alasanTidakBisaTuah(x, y) == null } ?: false
        bidik?.let { lukisTuah.rancangan(c, it, bolehBidik, jam) }

        // Lingkaran pilihan dan tapak bangunan digambar di tanah.
        for (w in permainan.warga) if (w.terpilih && !w.tidur) {
            val px = layarX(w)
            val py = kamera.keLayarY(w.x, w.y)
            lukis.cat.style = Paint.Style.STROKE
            lukis.cat.strokeWidth = 2 * dp
            lukis.cat.color = Color.rgb(255, 230, 120)
            val r = lebarTapak(w) * sk
            c.drawOval(px - r, py - r * 0.48f, px + r, py + r * 0.48f, lukis.cat)
            lukis.cat.style = Paint.Style.FILL
        }
        // Sejauh ini pasukan disemangati datunya.
        permainan.datu()?.let { if (it.terpilih && !it.tidur) lingkar(c, it.x - 0.5f, it.y - 0.5f, Datu.JARI, Color.argb(150, 255, 230, 120)) }
        // Sejauh ini tabib melindungi, merawat, dan membebaskan.
        for (w in permainan.warga) if (w.terpilih && w.jenis == JenisUnit.TABIB && !w.tidur) lingkar(c, w.x - 0.5f, w.y - 0.5f, JARI_PENGOBATAN, Color.argb(130, 190, 240, 150))
        gedungPilihan?.let {
            tapak(c, it.x, it.y, it.jenis.setengah, Color.rgb(255, 230, 120), false)
            val jangkau = Color.argb(150, 255, 230, 120)
            if (it.selesai && it.jenis == JenisBangunan.MENARA) lingkar(c, it.x, it.y, permainan.jangkauanMenara(it), jangkau)
            if (it.selesai && it.jenis == JenisBangunan.BALAI_TABIB) lingkar(c, it.x, it.y, Permainan.JARI_TABIB + 1.5f, jangkau)
        }
        kampungPilihan?.let { k ->
            tapak(c, k.letak.x, k.letak.y, 1, Color.rgb(255, 230, 120), false)
            lingkar(c, k.letak.x, k.letak.y, Kampung.JARI, Color.argb(150, 255, 230, 120))
        }
        // Lingkaran merah pada sasaran unit terpilih.
        for (w in permainan.warga) if (w.terpilih) {
            val merah = Color.rgb(240, 80, 60)
            val u = w.incaran
            if (u != null && !permainan.tampak(u)) continue
            if (u != null) {
                val px = layarX(u)
                val py = kamera.keLayarY(u.x, u.y)
                lukis.cat.style = Paint.Style.STROKE
                lukis.cat.strokeWidth = 2 * dp
                lukis.cat.color = merah
                val r = lebarTapak(u) * sk
                c.drawOval(px - r, py - r * 0.48f, px + r, py + r * 0.48f, lukis.cat)
                lukis.cat.style = Paint.Style.FILL
            } else w.incaranGedung?.let { tapak(c, it.x, it.y, it.setengahX, merah, false) }
        }

        // Puing dan jasad rata dengan tanah, jadi digambar sebelum yang berdiri.
        for (b in semuaGedung) if (b.runtuh && !b.puingBersih) {
            // Puing hilang bila petaknya sudah dibangun lagi.
            if (peta.adaBangunan(b.x, b.y)) continue
            val puing = if (b.jenis == JenisBangunan.DERMAGA) gambar.fondasiDermaga[0][permainan.sisiDermaga(b.x, b.y)]
            else gambar[if (b.jenis == JenisBangunan.CANDI) "puing" else if (b.jenis.pertahanan) "puing_dinding" else "puing_rumah"]
            sprite(c, puing, b.x + 0.5f, b.y + 0.5f, zoom)
        }
        // Tempat lama bangunan yang sedang dipindahkan.
        for (n in 0 until permainan.banyakPihak) for (b in permainan.bangunan(n)) if (b.puingDi >= 0 && !b.selesai && !b.runtuh) {
            val x = b.puingDi % peta.lebar
            val y = b.puingDi / peta.lebar
            if (terlihat(x, y) && permainan.tampak(b) && !peta.adaBangunan(x, y)) sprite(c, gambar["puing_rumah"], x + 0.5f, y + 0.5f, zoom)
        }
        for (j in permainan.jenazah) if (terlihat(j.x.toInt(), j.y.toInt()) && permainan.terlihat(j.x, j.y)) {
            if (j.jenis.laut) { kapal.karam(c, j, zoom); continue }
            if (j.jenis.liar) {
                catGambar.alpha = (j.sisa * 255).toInt().coerceIn(0, 255)
                sprite(c, lukisSatwa.roboh(j, ((Permainan.DETIK_JENAZAH - j.sisa) / 0.12f).toInt()), j.x, j.y, zoom)
                continue
            }
            val r = rupaOrang(j.pihak)
            val bingkai = ((Permainan.DETIK_JENAZAH - j.sisa) / 0.12f).toInt()
            // Memudar pada detik terakhir.
            catGambar.alpha = (j.sisa * 255).toInt().coerceIn(0, 255)
            val pasukan = r.pasukan[j.jenis]
            val rebah = pasukan?.rebah ?: r.rebah
            val jasad = pasukan?.jasad ?: r.jasad
            sprite(c, if (bingkai < 3) rebah[bingkai.coerceAtLeast(0)][j.arah] else jasad[j.arah], j.x, j.y, zoom)
        }
        catGambar.alpha = 255

        urutanUnit.clear()
        for (n in 0 until permainan.banyakPihak) for (w in permainan.warga(n)) if (!w.tidur && terlihat(w.x.toInt(), w.y.toInt()) && permainan.tampak(w)) urutanUnit.add(w)
        urutanUnit.sortWith(menurutLetak)
        satwaTampak.clear()
        for (h in permainan.satwa) if (terlihat(h.badan.x.toInt(), h.badan.y.toInt()) && permainan.tampak(h.badan)) satwaTampak.add(h)

        urutanBenda.clear()
        penutup.kosongkan()
        // Bangunan awal; yang sudah runtuh diganti puing.
        for (b in semuaGedung) if (b.gambar != null && !b.runtuh) urutanBenda.add((b.x + b.y) to { gedung(c, b, zoom) })
        for (b in didirikan) {
            if (b.jenis.dinding) {
                // Selagi ditingkatkan, pagar lamanya yang tampak.
                val lama = petakDinding[b.y * peta.lebar + b.x]
                if (!b.selesai) { if (lama == null) urutanBenda.add((b.x + b.y) to { sprite(c, gambarGedung(b), b.x + 0.5f, b.y + 0.5f, zoom) }) }
                else if (terlihat(b.x, b.y)) urutanBenda.add((b.x + b.y) to {
                    val sambung = sambunganDinding(b.x, b.y) { x, y -> petakDinding[y * peta.lebar + x]?.pihak == b.pihak }
                    gambarDinding(c, b.jenis, b.pihak, b.x, b.y, sambung, b.jenis.gerbang && permainan.gerbangTerbuka(b), zoom)
                })
            } else if (b.jenis == JenisBangunan.PASAR && b.selesai) {
                continue // lapaknya digambar satu per satu di antara pengunjungnya
            } else if (b.jenis.panen <= 0f) {
                urutanBenda.add((b.x + b.y) to { gedung(c, b, zoom) })
            } else if (b.selesai) teduhan(b.jenis)?.let { s ->
                urutanBenda.add((b.x + b.y - 2) to { sprite(c, s, b.x + 0.5f, b.y + 0.5f, zoom) })
            }
        }
        urutanBenda.sortBy { it.first }

        urutanSela.clear()
        for (b in didirikan) if (b.selesai && b.jenis.berpagar) {
            pagarDepan(b.x, b.y, permainan.pintuTampak(b)) { s, x, y -> urutanSela.add((x + y) to { sprite(c, s, x, y, zoom) }) }
            if (!b.kosong) b.jenis.ternak?.let { ternak(c, b, it, zoom) }
        }
        kota.berdiri(semuaGedung, { x, y -> terlihat(x, y, 4f) && permainan.dikenal(x + 0.5f, y + 0.5f) }) { s, x, y ->
            urutanSela.add((x + y) to {
                sprite(c, s, x, y, zoom)
                penutup.catat(s, x, y)
            })
        }
        desa.berdiri({ x, y -> terlihat(x, y, 4f) && permainan.dikenal(x + 0.5f, y + 0.5f) }) { s, x, y, menutupi ->
            urutanSela.add((x + y) to {
                sprite(c, s, x, y, zoom)
                if (menutupi) penutup.catat(s, x, y)
            })
        }
        // Sumur, obor batu, perempuan, dan anak-anak ikut diurutkan menurut letaknya.
        for (u in permainan.sumur) if (terlihat(u.x, u.y) && permainan.dikenal(u.x + 0.5f, u.y + 0.5f)) urutanSela.add(
            (u.x + u.y + 1f) to { sprite(c, gambar[if (u.kotor) "sumur_kotor" else "sumur"], u.x + 0.5f, u.y + 0.5f, zoom) },
        )
        for (o in permainan.obor) if (terlihat(o.x.toInt(), o.y.toInt()) && permainan.dikenal(o.x, o.y)) urutanSela.add(
            (o.x + o.y) to { sprite(c, gambar[if (o.kecil) "obor_alun" else "obor_batu"], o.x, o.y, zoom) },
        )
        for (s in permainan.saudagar) {
            val l = s.letak(permainan.waktu)
            if (terlihat(l.x.toInt(), l.y.toInt(), 1f) && permainan.terlihat(l.x, l.y)) urutanSela.add((l.x + l.y) to { kapal.saudagar(c, s, l, zoom) })
        }
        for (i in permainan.insan) if (!i.tidur && terlihat(i.x.toInt(), i.y.toInt()) && (i.pihak == saya || permainan.terlihat(i.x, i.y))) urutanSela.add(
            (i.x + i.y) to { orang(c, rupaInsan(i), i.x, i.y, zoom, if (i.jenis == Jiwa.ANAK) 0.17f else 0.28f, i.arah) },
        )
        for (h in satwaTampak) urutanSela.add((h.badan.x + h.badan.y) to {
            if (h.badan.kena > 0f) catGambar.colorFilter = kedip
            orang(c, lukisSatwa.rupa(h), h.badan.x, h.badan.y, zoom, TENGGELAM, h.badan.arah)
            catGambar.colorFilter = null
        })
        if (adaTuah) lukisTuah.kawanan { s, x, y, pekat ->
            urutanSela.add((x + y) to {
                catGambar.alpha = (255 * pekat).toInt()
                orang(c, s, x, y, zoom, TENGGELAM, 0)
                catGambar.alpha = 255
            })
        }
        urutanSela.sortBy { it.first }
        var sela = 0

        var iu = 0
        var ib = 0
        for (d in 0..peta.lebar + peta.tinggi - 2) {
            while (ib < urutanBenda.size && urutanBenda[ib].first == d) urutanBenda[ib++].second()
            if (d in dAwal..dAkhir) {
                val xAwal = maxOf(0, d - peta.tinggi + 1, ((d + sAwal) / 2).toInt())
                val xAkhir = minOf(peta.lebar - 1, d, ((d + sAkhir) / 2).toInt() + 1)
                for (x in xAwal..xAkhir) tumbuhan(c, x, d - x, zoom)
            }
            while (true) {
                val unit = if (iu < urutanUnit.size) urutanUnit[iu].x + urutanUnit[iu].y else Float.MAX_VALUE
                val lain = if (sela < urutanSela.size) urutanSela[sela].first else Float.MAX_VALUE
                if (minOf(unit, lain) >= d + 2f) break
                if (lain < unit) {
                    urutanSela[sela++].second()
                    continue
                }
                val w = urutanUnit[iu++]
                if (w.kena > 0f) catGambar.colorFilter = kedip
                // Yang mengendap tanpa obor tampak samar bagi kawannya.
                if (w.padam) catGambar.alpha = 165
                if (w.jenis.laut) kapal.gambar(c, w, zoom)
                else if (w.jenis == JenisUnit.DATU && !diSungai(w.x, w.y)) lukisDatu.gambar(c, w, rupa(w), zoom)
                else orang(c, rupa(w), w.x, w.y, zoom, TENGGELAM, w.arah)
                catGambar.alpha = 255
                catGambar.colorFilter = null
                if (berobor(w)) gagangObor(c, w)
            }
        }

        for (w in urutanUnit) kapal.asap(c, w)
        gambarPanah(c)

        // Bayangan tembus: unit sendiri dan hewan liar tetap terlihat di balik pohon, gunung, atau bangunan.
        catGambar.alpha = 100
        for (w in permainan.warga) if (!w.tidur && !w.jenis.laut) orang(c, rupa(w), w.x, w.y, zoom, TENGGELAM, w.arah)
        for (h in satwaTampak) orang(c, lukisSatwa.rupa(h), h.badan.x, h.badan.y, zoom, TENGGELAM, h.badan.arah)
        catGambar.alpha = 255

        if (adaTuah) lukisTuah.atas(c)
        kabut.gambar(c)
        // Malam: dunia diredupkan; tulisan dan bilah di atasnya tetap terang.
        val gelap = permainan.gelap
        if (gelap > 0f) c.drawColor(Color.argb((gelap * 125).toInt(), 8, 16, 58))
        gambarApi(c, zoom)
        if (adaTuah) lukisTuah.cahaya(c, gelap)
        lukisSandi.dibebaskan(c) { x, y -> terlihat(x.toInt(), y.toInt()) }
        lukisSandi.mantra(c, { x, y -> terlihat(x.toInt(), y.toInt()) }, jam)
        hujan.turun(c, jam)
        bidik?.let { lukisTuah.batasRancangan(c, it, bolehBidik, jam) }

        gedungPilihan?.takeIf { it.kumpul >= 0 }?.let { b ->
            val x = b.kumpul % peta.lebar + 0.5f
            val y = b.kumpul / peta.lebar + 0.5f
            lukis.cat.color = Color.argb(150, 255, 230, 120)
            lukis.cat.strokeWidth = 1.5f * dp
            c.drawLine(kamera.keLayarX(b.x + 0.5f, b.y + 0.5f), kamera.keLayarY(b.x + 0.5f, b.y + 0.5f), kamera.keLayarX(x, y), kamera.keLayarY(x, y), lukis.cat)
            bendera(c, kamera.keLayarX(x, y), kamera.keLayarY(x, y), maxOf(sk * 0.9f, 22 * dp))
        }

        // Letak bangunan yang sedang direncanakan.
        rencana?.let { batasKawasan.gambar(c, kamera, it, lukis.cat, 1.5f * dp) }
        garis?.let { r ->
            val ada = r.ruas.mapTo(HashSet()) { it.y * peta.lebar + it.x }
            val hijau = permainan.alasanTidakBisaPagar(r) == null
            for (u in r.ruas) tapak(c, u.x, u.y, 0, if (hijau) Color.argb(90, 90, 230, 90) else Color.argb(110, 230, 70, 60), true)
            catGambar.alpha = 170
            for (u in r.ruas.sortedBy { it.x + it.y }) {
                val sambung = sambunganDinding(u.x, u.y) { x, y -> val t = y * peta.lebar + x; t in ada || petakDinding[t]?.pihak == saya }
                gambarDinding(c, u.jenis, saya, u.x, u.y, sambung, false, zoom)
            }
            catGambar.alpha = 255
        }
        if (rencana?.dinding == true) for (t in listOfNotNull(pangkal, ujung)) {
            lukis.cat.color = Color.rgb(255, 230, 120)
            c.drawCircle(kamera.keLayarX(t.first + 0.5f, t.second + 0.5f), kamera.keLayarY(t.first + 0.5f, t.second + 0.5f), 6 * dp, lukis.cat)
        }
        rencana?.takeIf { !it.dinding }?.let { j ->
            gambarKotakSah(c, j)
            val boleh = permainan.bisaBangun(j, rencanaX, rencanaY, kecuali = pindahan)
            tapak(c, rencanaX, rencanaY, j.setengah, if (boleh) Color.argb(110, 90, 230, 90) else Color.argb(130, 230, 70, 60), true)
            catGambar.alpha = 150
            val s = pindahan?.let(::gambarGedung)
                ?: gambarJadi(j, saya, if (j == JenisBangunan.DERMAGA) permainan.sisiDermaga(rencanaX, rencanaY) else 0)
            if (j == JenisBangunan.MENARA) lingkar(c, rencanaX, rencanaY, permainan.jangkauanMenara(), Color.argb(150, 255, 230, 120))
            // Dermaga di dalam lingkaran ini memungut cukai.
            if (j == JenisBangunan.DERMAGA) for (t in peta.selat) if (hypot(t.x - rencanaX + 0f, t.y - rencanaY + 0f) < 2 * Cukai.JARI) lingkar(c, t.x, t.y, Cukai.JARI, Color.argb(150, 150, 220, 240))
            sprite(c, s, rencanaX + 0.5f, rencanaY + 0.5f, zoom)
            teduhan(j)?.let { sprite(c, it, rencanaX + 0.5f, rencanaY + 0.5f, zoom) }
            if (j.berpagar) pagarDepan(rencanaX, rencanaY, true) { p, x, y -> sprite(c, p, x, y, zoom) }
            catGambar.alpha = 255
        }

        // Kemajuan bangun dan latih.
        for (b in permainan.bangunan) {
            // Pagar banyak ruasnya: bilahnya kecil, dan hanya pada yang sedang dikerjakan.
            if (b.jenis.dinding) {
                if (!b.selesai && b.kemajuan > 0f) bilah(c, kamera.keLayarX(b.x + 0.5f, b.y + 0.5f), kamera.keLayarY(b.x + 0.5f, b.y + 0.5f) - sk * 0.7f, b.kemajuan / b.jenis.lamaBangun, setengah = 11 * dp)
                continue
            }
            val px = kamera.keLayarX(b.x + 0.5f, b.y + 0.5f)
            val py = kamera.keLayarY(b.x + 0.5f, b.y + 0.5f) - sk * 2f
            if (b.jenis == JenisBangunan.MENARA && b.penghuni > 0) teks(c, "${b.penghuni}/${b.jenis.tampung}", px, py - sk * 1.4f, Color.WHITE)
            if (!b.selesai) bilah(c, px, py, b.kemajuan / b.jenis.lamaBangun)
            if (b.sedangDiisi) bilah(c, px, py, b.kemajuanIsi / b.jenis.lamaIsiUlang)
            else if (b.selesai && b.kosong) teks(c, "Kosong", px, py, Color.rgb(255, 230, 120))
            b.dilatih?.let { l ->
                bilah(c, px, py, b.lamaLatih / l.lama)
                teks(c, l.nama + if (b.antrean > 1) " +${b.antrean - 1}" else "", px, py - 4 * dp, Color.WHITE)
            }
        }
        permainan.tempa?.let { i ->
            val b = permainan.bangunan.firstOrNull { it.jenis == JenisBangunan.BENGKEL && it.selesai && !it.runtuh } ?: return@let
            val px = kamera.keLayarX(b.x + 0.5f, b.y + 0.5f)
            val py = kamera.keLayarY(b.x + 0.5f, b.y + 0.5f) - sk * 2f
            bilah(c, px, py, permainan.kemajuanTempa, Color.rgb(255, 160, 70))
            teks(c, i.nama, px, py - 4 * dp, Color.WHITE)
        }

        // Penelitian zaman tampak di atas candi.
        if (permainan.sedangNaikZaman) {
            val c0 = permainan.candi
            val px = kamera.keLayarX(c0.x + 0.5f, c0.y + 0.5f)
            val py = kamera.keLayarY(c0.x + 0.5f, c0.y + 0.5f) - sk * 2f - 28 * dp
            bilah(c, px, py, permainan.kemajuanZaman, Color.rgb(255, 210, 90))
            teks(c, "Zaman ${permainan.zamanBerikutnya?.nama}", px, py - 4 * dp, Color.rgb(255, 230, 120))
        }

        // Kemajuan bangunan lawan yang sedang didirikan.
        for (b in semuaGedung) if (b.pihak != saya && !b.selesai && !b.runtuh && permainan.terlihat(b.x + 0.5f, b.y + 0.5f)) {
            bilah(c, kamera.keLayarX(b.x + 0.5f, b.y + 0.5f), kamera.keLayarY(b.x + 0.5f, b.y + 0.5f) - sk * 2f,
                b.kemajuan / b.jenis.lamaBangun, Color.rgb(235, 140, 60))
        }

        // Bilah nyawa: unit yang terluka atau terpilih, dan bangunan yang rusak.
        val hijau = Color.rgb(120, 220, 90)
        val merahLawan = Color.rgb(235, 80, 60)
        fun warna(pihak: Int) = if (pihak == saya) hijau else if (permainan.bermusuhan(pihak, saya)) merahLawan else BIRU_SEKUTU
        for (w in urutanUnit) if (!w.tidur && (w.nyawa < w.nyawaPenuh || w.terpilih)) {
            bilah(c, layarX(w), kamera.keLayarY(w.x, w.y) - sk * tinggiBadan(w) - 12 * dp,
                w.nyawa.toFloat() / w.nyawaPenuh, warna(permainan.pemilikTampak(w)), 11 * dp)
        }
        for (w in urutanUnit) if (!w.tidur) tandaUnit(c, w)
        for (h in satwaTampak) h.badan.let { w ->
            if (w.nyawa < w.nyawaPenuh) bilah(c, layarX(w), kamera.keLayarY(w.x, w.y) - sk * tinggiBadan(w) - 12 * dp, w.nyawa.toFloat() / w.nyawaPenuh, Color.rgb(236, 176, 80), 11 * dp)
        }
        for (b in semuaGedung) if (!b.runtuh && b.nyawa < b.nyawaPenuh && (b.pihak == saya || permainan.terlihat(b.x + 0.5f, b.y + 0.5f))) {
            val tinggi = when (b.jenis) { JenisBangunan.CANDI -> 3.2f; JenisBangunan.ISTANA -> 2.8f; JenisBangunan.MENARA -> 3.2f; else -> if (b.jenis.dinding) 1.1f else 1.8f }
            bilah(c, kamera.keLayarX(b.x + 0.5f, b.y + 0.5f), kamera.keLayarY(b.x + 0.5f, b.y + 0.5f) - sk * tinggi,
                b.nyawa.toFloat() / b.nyawaPenuh, warna(b.pihak), (if (b.jenis.dinding) 11 else 24) * dp)
        }

        for (b in semuaGedung) if (b.kacau > 0f && !b.runtuh && (b.pihak == saya || permainan.terlihat(b.x + 0.5f, b.y + 0.5f)))
            teks(c, lukisSandi.kacau(b), kamera.keLayarX(b.x + 0.5f, b.y + 0.5f), kamera.keLayarY(b.x + 0.5f, b.y + 0.5f) - sk * 2f - 20 * dp, Color.rgb(214, 170, 255))

        // Tulisan hasil yang naik saat muatan ditaruh.
        for (w in permainan.warga) if (w.lamaTaruh > 0f) {
            val jenis = w.jenisMuatan ?: continue
            val naik = 0.9f + w.lamaTaruh / Permainan.DETIK_TARUH * 0.7f
            if (w.jenis == JenisUnit.PERAHU) {
                teks(c, "+${w.muatan} Ikan", layarX(w), kamera.keLayarY(w.x, w.y) - sk * naik, Color.rgb(255, 230, 120))
                continue
            }
            teks(c, "+${w.muatan} ${when (asal(w)?.ternak) { null -> if (w.berburu) "Daging" else namaSumber(jenis); Ternak.AYAM -> "Telur"; else -> "Daging" }}", layarX(w), kamera.keLayarY(w.x, w.y) - sk * naik, Color.rgb(255, 230, 120))
        }

        gambarNaik(c)

        // Banyak penumpang di atas jung sendiri.
        for (w in permainan.warga) if (w.penumpang.isNotEmpty() && terlihat(w.x.toInt(), w.y.toInt())) {
            teks(c, "${w.isiKapal}/${w.jenis.muat}", layarX(w), kamera.keLayarY(w.x, w.y) - sk * tinggiBadan(w) - 17 * dp, Color.WHITE)
        }

        // Penanda kecil di atas unit terpilih.
        lukis.cat.color = Color.rgb(255, 230, 120)
        for (w in permainan.warga) if (w.terpilih && !w.tidur) {
            val px = layarX(w)
            val py = kamera.keLayarY(w.x, w.y) - sk * tinggiBadan(w)
            lukis.segitiga(c, px - 4 * dp, py - 6 * dp, px + 4 * dp, py - 6 * dp, px, py)
        }
        for (s in peta.selat) if (terlihat(s.x, s.y) && permainan.dikenal(s.x + 0.5f, s.y + 0.5f)) teks(c, s.nama, kamera.keLayarX(s.x + 0.5f, s.y + 0.5f), kamera.keLayarY(s.x + 0.5f, s.y + 0.5f), Color.rgb(176, 222, 240))
        desa.label(c, { x, y -> terlihat(x, y) && permainan.dikenal(x + 0.5f, y + 0.5f) }, { isi, x, y, warna -> teks(c, isi, x, y, warna) }) { x, y, bagian, warna -> bilah(c, x, y, bagian, warna) }
        for (n in 0 until permainan.banyakPihak) {
            val k = permainan.kerajaanDari(n)
            if (!terlihat(k.x.toInt(), k.y.toInt()) || !permainan.dikenal(k.x, k.y)) continue
            val x = kamera.keLayarX(k.x, k.y)
            val y = kamera.keLayarY(k.x, k.y) - sk * 3.8f
            // Titik sewarna pakaiannya, sama dengan di peta kecil.
            lukis.tulisan.textSize = 13 * dp
            val setengah = lukis.tulisan.measureText(k.nama) / 2
            lukis.cat.color = Color.BLACK
            c.drawCircle(x - setengah - 9 * dp, y - 4.5f * dp, 5 * dp, lukis.cat)
            lukis.cat.color = rupa[n].warna
            c.drawCircle(x - setengah - 9 * dp, y - 4.5f * dp, 4 * dp, lukis.cat)
            teks(c, k.nama, x, y, if (permainan.kalah(n)) Color.rgb(190, 178, 156) else if (n == saya) Color.rgb(255, 230, 120) else Color.WHITE)
        }
    }

    private var kotakSah = BooleanArray(0)
    private var kunciKotak = emptyList<Any?>()
    private var saatKotak = 0L

    /**
     * Kotak di sekitar rancangan: hijau bisa menjadi tengah bangunan, merah tidak. Dihitung ulang bila
     * rancangannya bergeser, dan berkala karena orang di petaknya berpindah.
     */
    private fun gambarKotakSah(c: Canvas, jenis: JenisBangunan) {
        val jam = SystemClock.uptimeMillis()
        val kunci = listOf(jenis, pindahan, rencanaX, rencanaY)
        if (kunci != kunciKotak || jam - saatKotak > 250) {
            kunciKotak = kunci
            saatKotak = jam
            kotakSah = permainan.petakSah(jenis, rencanaX, rencanaY, JARI_KOTAK, pindahan)
        }
        val lebar = 2 * JARI_KOTAK + 1
        for (i in kotakSah.indices) {
            val x = rencanaX - JARI_KOTAK + i % lebar
            val y = rencanaY - JARI_KOTAK + i / lebar
            tapak(c, x, y, 0, if (kotakSah[i]) Color.argb(60, 90, 230, 90) else Color.argb(60, 230, 70, 60), true)
        }
    }

    /** Setengah lebar lingkaran pilihan dan letak puncak kepala, dalam satuan lebar petak di layar. */
    private fun lebarTapak(w: Warga) = if (w.jenis.laut) LukisKapal.lebarTapak(w.jenis) else Postur.dari(w.jenis).lebar
    private fun tinggiBadan(w: Warga) = if (w.jenis.laut) LukisKapal.tinggi(w.jenis) else Postur.dari(w.jenis).tinggi

    /** Pangkat berupa siku emas di atas kepala, dan tanda tambah hijau selagi memulihkan diri. */
    private fun tandaUnit(c: Canvas, w: Warga) {
        val x = layarX(w)
        val y = kamera.keLayarY(w.x, w.y) - kamera.skala * tinggiBadan(w) - 15 * dp
        val siku = when (w.pangkat) { Pangkat.BIASA -> 0; Pangkat.HULUBALANG -> 1; Pangkat.SENAPATI -> 2 }
        for (k in 0 until siku) {
            val dasar = y - k * 5 * dp
            for ((warna, tebal) in listOf(Color.argb(200, 40, 26, 8) to 4f, Color.rgb(255, 208, 72) to 2.2f)) {
                lukis.cat.color = warna
                lukis.cat.strokeWidth = tebal * dp
                c.drawLine(x - 6 * dp, dasar, x, dasar - 4 * dp, lukis.cat)
                c.drawLine(x, dasar - 4 * dp, x + 6 * dp, dasar, lukis.cat)
            }
        }
        if (w.jenis == JenisUnit.TELIK_SANDI && !menyamar(w)) lukisSandi.tudung(c, w, x, y + 5 * dp - if (w.terpilih || w.nyawa < w.nyawaPenuh) 7 * dp else 0f, w.pihak == saya, SystemClock.uptimeMillis())
        if (w.asal >= 0) lukisSandi.terkendali(c, w, x, y + 2 * dp, SystemClock.uptimeMillis())
        if (w.jenis == JenisUnit.DATU) lukisDatu.mahkota(c, x, y - 1 * dp, 7 * dp, if (w.pihak == saya) LukisDatu.EMAS else if (permainan.bermusuhan(w.pihak, saya)) Color.rgb(255, 128, 104) else BIRU_SEKUTU)
        else if (w.pihak == saya && permainan.disemangati(w)) {
            // Percik emas kecil di samping kepala: ia sedang disemangati datunya.
            lukis.cat.color = Color.argb((150 + 90 * kotlin.math.sin(SystemClock.uptimeMillis() / 260.0 + w.id)).toInt(), 255, 208, 72)
            lukis.segitiga(c, x + 9 * dp, y + 1 * dp, x + 12 * dp, y - 5 * dp, x + 15 * dp, y + 1 * dp)
        }
        if (w.racun > 0f) {
            // Gelembung racun hijau yang naik bergantian.
            for (k in 0 until 3) {
                val naik = (SystemClock.uptimeMillis() % 900 / 900f + k / 3f) % 1f
                lukis.cat.color = Color.argb((235 * (1 - naik)).toInt(), 150, 220, 60)
                c.drawCircle(x + (k - 1) * 5 * dp, y + (16 - 14 * naik) * dp, (2.6f - naik) * dp, lukis.cat)
            }
        }
        if (w.tertahan > 0f) {
            // Tali tempuling yang membelit lambungnya.
            val r = kamera.skala * lebarTapak(w) * 0.62f
            val ky = kamera.keLayarY(w.x, w.y) - kamera.skala * 0.16f
            catRiak.strokeWidth = maxOf(kamera.skala * 0.035f, 1.5f * dp)
            val warna = catRiak.color
            catRiak.color = Color.rgb(222, 196, 138)
            for (k in 0 until 2) c.drawArc(x - r, ky - r * 0.5f - k * 4 * dp, x + r, ky + r * 0.5f - k * 4 * dp, 8f, 164f, false, catRiak)
            catRiak.color = warna
        }
        val terkena = if (permainan.tuahAktif.isEmpty()) null else permainan.pengaruhTuah(w)
        if (terkena != null) lukisTuah.tanda(c, terkena, x - 13 * dp, y, permainan.waktu + w.id * 0.37f)
        if (w.pulih && w.pihak == saya) {
            val naik = (SystemClock.uptimeMillis() % 1200) / 1200f
            lukis.cat.color = Color.argb((255 * (1 - naik)).toInt(), 130, 235, 110)
            val px = x + 15 * dp
            val py = y + (6 - 10 * naik) * dp
            c.drawRect(px - 4 * dp, py - 1.2f * dp, px + 4 * dp, py + 1.2f * dp, lukis.cat)
            c.drawRect(px - 1.2f * dp, py - 4 * dp, px + 1.2f * dp, py + 4 * dp, lukis.cat)
        }
    }

    /** Anak panah melayang dalam lengkung rendah dari pemanah ke sasarannya. */
    private fun gambarPanah(c: Canvas) {
        val sk = kamera.skala
        for (p in permainan.panah) {
            if (!p.dilepas || !permainan.terlihat(p.x1, p.y1) && !permainan.terlihat(p.x0, p.y0)) continue
            if (p.peluru) { kapal.peluru(c, p); continue }
            if (p.dari == JenisUnit.PELEDANG) { kapal.tempuling(c, p); continue }
            val lempar = Lemparan.dari(p.dari)
            val tinggi = if (p.menara == null) 0.4f else TINGGI_MENARA
            val lengkung = minOf(0.6f, hypot(p.x1 - p.x0, p.y1 - p.y0) * 0.1f)
            fun x(f: Float) = kamera.keLayarX(p.x0 + (p.x1 - p.x0) * f, p.y0 + (p.y1 - p.y0) * f)
            fun y(f: Float) = kamera.keLayarY(p.x0 + (p.x1 - p.x0) * f, p.y0 + (p.y1 - p.y0) * f) -
                sk * (tinggi - (tinggi - 0.28f) * f + lengkung * 4 * f * (1 - f))
            val f = p.fase
            val dx = x(f) - x(f - 0.05f)
            val dy = y(f) - y(f - 0.05f)
            val n = sk * lempar.panjang / hypot(dx, dy).coerceAtLeast(0.01f)
            val ux = x(f)
            val uy = y(f)
            lukis.cat.strokeWidth = maxOf(1.5f * dp, sk * lempar.tebal)
            lukis.cat.color = Color.rgb(96, 62, 30)
            c.drawLine(ux - dx * n, uy - dy * n, ux, uy, lukis.cat)
            if (lempar == Lemparan.LEMBING) {
                lukis.cat.color = Color.rgb(222, 226, 234)
                c.drawLine(ux - dx * n * 0.18f, uy - dy * n * 0.18f, ux, uy, lukis.cat)
                continue
            }
            // Bulu di pangkal anak panah, atau kapas di pangkal damak.
            lukis.cat.color = Color.rgb(246, 240, 226)
            c.drawLine(ux - dx * n, uy - dy * n, ux - dx * n * 0.72f, uy - dy * n * 0.72f, lukis.cat)
        }
    }

    /** Bintang emas penanda satuan khas. */
    private fun bintang(c: Canvas, x: Float, y: Float, jari: Float) {
        for ((r, warna) in listOf(jari * 1.35f to Color.argb(210, 40, 26, 8), jari to Color.rgb(255, 212, 84))) {
            jejakBintang.rewind()
            for (k in 0 until 10) {
                val a = k * Math.PI.toFloat() / 5 - Math.PI.toFloat() / 2
                val n = if (k % 2 == 0) r else r * 0.45f
                val px = x + n * kotlin.math.cos(a)
                val py = y + n * kotlin.math.sin(a)
                if (k == 0) jejakBintang.moveTo(px, py) else jejakBintang.lineTo(px, py)
            }
            jejakBintang.close()
            lukis.cat.color = warna
            c.drawPath(jejakBintang, lukis.cat)
        }
    }
    private val jejakBintang = Path()

    /** Bendera titik kumpul dengan pangkal tiang di (x, y). */
    private fun bendera(c: Canvas, x: Float, y: Float, tinggi: Float) {
        lukis.cat.color = Color.argb(110, 0, 0, 0)
        c.drawOval(x - tinggi * 0.18f, y - tinggi * 0.07f, x + tinggi * 0.18f, y + tinggi * 0.07f, lukis.cat)
        lukis.cat.color = Color.rgb(110, 76, 44)
        c.drawRect(x - tinggi * 0.035f, y - tinggi, x + tinggi * 0.035f, y, lukis.cat)
        lukis.cat.color = Color.rgb(200, 48, 44)
        lukis.segitiga(c, x + tinggi * 0.03f, y - tinggi, x + tinggi * 0.62f, y - tinggi * 0.78f, x + tinggi * 0.03f, y - tinggi * 0.55f)
        lukis.cat.color = LukisDatu.EMAS
        c.drawCircle(x, y - tinggi, tinggi * 0.07f, lukis.cat)
    }

    private fun rupaInsan(i: Insan): Gambar.Sprite {
        val r = rupaOrang(i.pihak)
        val jalan = if (i.berjalan) 1 + (i.tempuh * 14f).toInt() % 8 else 0
        val kerja = (i.lama * 6f).toInt() % 4
        return when {
            i.jenis == Jiwa.ANAK ->
                if (i.kegiatan == Kegiatan.BERMAIN) (if (i.putri) r.mainPutri else r.main)[kerja][i.arah]
                else (if (i.putri) r.putri else r.anak)[jalan][i.arah]
            i.membawaAir -> r.air[jalan][i.arah]
            i.kegiatan == Kegiatan.MENIMBA -> r.timba[kerja][i.arah]
            i.kegiatan == Kegiatan.MENCUCI -> r.cuci[kerja][i.arah]
            i.kegiatan == Kegiatan.MENYAPU -> r.sapu[kerja][i.arah]
            i.berisyarat && !i.berjalan -> r.isyarat[LukisKota.isyarat(i.arah, i.y)][i.arah]
            else -> r.perempuan[jalan][i.arah]
        }
    }

    /**
     * Jembatan kayu di petak jalan yang berada di sungai, dari yang paling belakang: petak yang
     * tersambung ke dua arah memakai satu gambar melengkung, selain itu disusun dari separuh ruas.
     * Jalan di darat sudah tergambar di [tanah].
     */
    private fun gambarJembatan(c: Canvas, zoom: Float) {
        val potret = tanah.potret
        for (t in potret.jembatan) {
            val x = t % peta.lebar
            val y = t / peta.lebar
            val arah = potret.arah(x, y)
            val belok = if (arah.size == 2) gambar.jembatanBelok(arah[0], arah[1]) else null
            if (belok != null) {
                sprite(c, belok, x + 0.5f, y + 0.5f, zoom)
                continue
            }
            val ruas = if (arah.size > 2) gambar.jembatanCabang else gambar.jembatan
            for (d in URUTAN_JEMBATAN) if (d in arah) sprite(c, ruas[d], x + 0.5f, y + 0.5f, zoom)
        }
    }

    /** Api obor batu dan obor peronda, digambar sesudah gelap supaya menyala. */
    private fun gambarApi(c: Canvas, zoom: Float) {
        val sk = kamera.skala
        val jam = SystemClock.uptimeMillis()
        fun api(x: Float, y: Float, tinggi: Float, benih: Int, letak: Float = x + y) {
            val px = kamera.keLayarX(x, y)
            val py = kamera.keLayarY(x, y) - sk * 1.22f * tinggi
            if (px < -sk * 2 || px > width + sk * 2 || py < -sk * 2 || py > height + sk * 2) return
            if (penutup.menutupi(px, py, letak, zoom)) return
            val kedipan = 1f + 0.12f * kotlin.math.sin(jam / 90f + benih * 2.3f)
            c.save()
            c.translate(px, py)
            c.scale(sk * 0.6f * kedipan, sk * 0.6f * kedipan)
            catCahaya.alpha = (20 + 35 * permainan.gelap).toInt()
            c.drawCircle(0f, 0f, 1f, catCahaya)
            c.restore()
            lukis.cat.color = Color.rgb(222, 118, 40)
            c.drawOval(px - sk * 0.05f, py - sk * 0.12f * kedipan, px + sk * 0.05f, py + sk * 0.02f, lukis.cat)
            lukis.cat.color = Color.rgb(240, 196, 92)
            c.drawOval(px - sk * 0.024f, py - sk * 0.06f * kedipan, px + sk * 0.024f, py + sk * 0.01f, lukis.cat)
        }
        for ((i, o) in permainan.obor.withIndex()) if (o.nyala && terlihat(o.x.toInt(), o.y.toInt()) && permainan.terlihat(o.x, o.y)) api(o.x, o.y, if (o.kecil) 0.19f else 0.3f, i)
        for ((i, w) in urutanUnit.withIndex()) if (w.meronda) {
            // Yang sedang mengobrol atau bekerja tidak memegang obornya.
            if (!rupaOrang(w.pihak).memegangObor(rupa(w))) continue
            // Ujung obor di tangan kanan, ikut arah hadap.
            val sudut = w.arah * (Math.PI / 4).toFloat()
            val cs = kotlin.math.cos(sudut)
            val sn = kotlin.math.sin(sudut)
            // Yang berenang lebih rendah, apinya ikut turun.
            val tinggi = if (diSungai(w.x, w.y)) 0.53f - TENGGELAM / 1.22f else 0.53f
            api(w.x + 0.12f * cs + 0.13f * sn, w.y + 0.12f * sn - 0.13f * cs, tinggi, i + 7, w.x + w.y)
        } else if (berobor(w)) {
            val (dx, dy) = tanganObor(w)
            api(w.x + dx, w.y + dy, (tinggiObor(w) + if (diSungai(w.x, w.y)) -TENGGELAM else 0f) / 1.22f, i + 7, w.x + w.y)
        } else if (w.jenis.laut && permainan.gelap > 0.3f) {
            // Pelita di ujung kapal yang menghadap pemain, supaya kapal tampak di laut yang gelap dan tidak tertutup layarnya.
            val sudut = w.arah * (Math.PI / 4).toFloat()
            val jauh = LukisKapal.setengahPanjang(w.jenis) * if (kotlin.math.cos(sudut) + kotlin.math.sin(sudut) > 0.3f) -0.78f else 0.8f
            api(w.x - jauh * kotlin.math.cos(sudut), w.y - jauh * kotlin.math.sin(sudut), if (w.jenis == JenisUnit.PERAHU) 0.3f else 0.62f, i + 3)
        }
        if (permainan.gelap > 0.3f) for (s in permainan.saudagar) s.letak(permainan.waktu).takeIf { permainan.terlihat(it.x, it.y) }?.let { l ->
            val sudut = l.arah * (Math.PI / 4).toFloat()
            val jauh = LukisKapal.SETENGAH_SAUDAGAR * if (kotlin.math.cos(sudut) + kotlin.math.sin(sudut) > 0.3f) -0.8f else 0.8f
            api(l.x - jauh * kotlin.math.cos(sudut), l.y - jauh * kotlin.math.sin(sudut), 0.62f, s.nomor + 5)
        }
        desa.api({ x, y -> terlihat(x, y) }) { x, y, i -> api(x, y, 0.3f, i) }
        if (permainan.gelap > 0.3f) for ((i, b) in semuaGedung.withIndex()) if (b.jenis == JenisBangunan.DERMAGA && b.selesai && !b.runtuh && permainan.terlihat(b.x + 0.5f, b.y + 0.5f)) {
            // Obor di kedua ujung geladak, di sisi laut.
            val (dx, dy) = when (permainan.sisiDermaga(b.x, b.y)) { 0 -> 1f to 0f; 1 -> 0f to 1f; 2 -> -1f to 0f; else -> 0f to -1f }
            for (s in intArrayOf(-1, 1)) api(b.x + 0.5f + dx * 1.12f - s * dy * 1.2f, b.y + 0.5f + dy * 1.12f + s * dx * 1.2f, 0.7f, i + s)
        }
    }

    /** Pasukan yang berjalan di malam hari membawa obor kecil, kecuali bila disuruh memadamkannya. */
    private fun berobor(w: Warga) = permainan.bisaPadamkanObor && (w.tempur && w.jenis != JenisUnit.ANJING || menyamar(w)) && !w.jenis.laut && !w.pegawai && !w.padam

    /** Letak obor pasukan dari titik kakinya: di tangan kiri, sedikit di depan badannya. */
    private fun tanganObor(w: Warga): Pair<Float, Float> {
        val sudut = w.arah * (Math.PI / 4).toFloat()
        val lebar = Postur.dari(w.jenis).lebar * 0.56f
        return 0.08f * kotlin.math.cos(sudut) - lebar * kotlin.math.sin(sudut) to 0.08f * kotlin.math.sin(sudut) + lebar * kotlin.math.cos(sudut)
    }

    /** Tinggi nyalanya dari tanah, dalam setengah lebar petak. */
    private fun tinggiObor(w: Warga) = Postur.dari(w.jenis).tinggi.let { if (it > 1f) it * 0.86f else it }

    private fun gagangObor(c: Canvas, w: Warga) {
        val (dx, dy) = tanganObor(w)
        val x = kamera.keLayarX(w.x + dx, w.y + dy)
        val y = kamera.keLayarY(w.x + dx, w.y + dy) - kamera.skala * (tinggiObor(w) + if (diSungai(w.x, w.y)) -TENGGELAM else 0f)
        lukis.cat.color = Color.rgb(122, 92, 52)
        lukis.cat.strokeWidth = maxOf(kamera.skala * 0.045f, dp)
        c.drawLine(x, y, x, y + kamera.skala * 0.3f, lukis.cat)
    }

    private fun teks(c: Canvas, isi: String, x: Float, y: Float, warna: Int) {
        lukis.tulisan.textSize = 13 * dp
        lukis.tulisan.color = warna
        lukis.tulisan.setShadowLayer(3 * dp, 0f, 0f, Color.BLACK)
        c.drawText(isi, x, y, lukis.tulisan)
        lukis.tulisan.clearShadowLayer()
    }

    /** Asal muatan makanan; muatan dari simpanan lama dikira dari ladang yang digarap. */
    private fun asal(w: Warga) =
        if (w.jenisMuatan == Sumber.MAKANAN) w.asalMuatan ?: w.ladang?.jenis else null

    /** Potongan pagar di sisi depan ladang; pintunya di tengah sisi +x. */
    private inline fun pagarDepan(bx: Int, by: Int, terbuka: Boolean, aksi: (Gambar.Sprite, Float, Float) -> Unit) {
        for (i in -1..1) {
            aksi(gambar[if (i != 0) "pagar_kx" else if (terbuka) "pagar_pintu" else "pagar_pintu_tutup"], bx + 0.5f + 1.45f, by + 0.5f + i * 0.967f)
            aksi(gambar["pagar_ky"], bx + 0.5f + i * 0.967f, by + 0.5f + 1.45f)
        }
    }

    private fun ternak(c: Canvas, b: Bangunan, hewan: Ternak, zoom: Float) {
        val (jalan, makan) = when (hewan) {
            Ternak.KERBAU -> gambar.kerbauJalan to gambar.kerbauMakan
            Ternak.AYAM -> gambar.ayamJalan to gambar.ayamMakan
            Ternak.DOMBA -> gambar.dombaJalan to gambar.dombaMakan
        }
        // Ayam mematuk lebih cepat daripada kerbau dan domba mengunyah.
        val langkah = if (hewan == Ternak.AYAM) 10f else 7f
        val suap = if (hewan == Ternak.AYAM) 7f else 3f
        for (k in b.kawanan?.ekor ?: return) {
            val x = b.x + 0.5f + k.dx
            val y = b.y + 0.5f + k.dy
            val deret = if (k.berjalan) jalan else makan
            val s = deret[(k.lama * if (k.berjalan) langkah else suap).toInt() % deret.size][k.arah]
            urutanSela.add((x + y) to { sprite(c, s, x, y, zoom) })
        }
    }

    /** Gambar unit menurut yang sedang dilakukannya. */
    private fun rupa(w: Warga): Gambar.Sprite {
        if (menyamar(w)) return rupaOrang(permainan.pemilikTampak(w)).pasukan.getValue(JenisUnit.PRAJURIT)
            .jalan[if (w.berjalan) 1 + (w.tempuh * Postur.ORANG.langkah).toInt() % 8 else 0][w.arah]
        val r = rupaOrang(w.pihak)
        val pasukan = r.pasukan[w.jenis]
        val jalan = if (w.berjalan) 1 + (w.tempuh * Postur.dari(w.jenis).langkah).toInt() % 8 else 0
        if (w.menyerang) {
            // Bingkai 0 = hantaman atau panah dilepas, tepat saat lamaSerang kembali ke nol.
            // Dukun merapal terus-menerus selama mantranya dibaca.
            if (w.jenis == JenisUnit.DUKUN) return pasukan!!.serang[(SystemClock.uptimeMillis() / 130 % 8).toInt()][w.arah]
            val deret = pasukan?.serang ?: if (w.melempar) r.buru else if (w.pegawai) r.pegawaiPukul else r.pukul
            return deret[(w.faseSerang * deret.size).toInt().coerceIn(0, deret.size - 1)][w.arah]
        }
        // Tabib yang sedang merawat memercikkan air dengan seikat daun.
        if (w.jenis == JenisUnit.TABIB && w.merawat && !w.berjalan) return pasukan!!.serang[((SystemClock.uptimeMillis() / 150 + w.id * 3) % 8).toInt()][w.arah]
        // Anjing yang berjaga lebih sering duduk daripada berdiri.
        if (w.jenis == JenisUnit.ANJING && !w.berjalan && (SystemClock.uptimeMillis() / 3400 + w.id * 5) % 4 != 0L) return r.anjingDuduk[w.arah]
        if (pasukan != null) return pasukan.jalan[jalan][w.arah]
        if (w.jenis == JenisUnit.PEDAGANG) return r.pedagang[if (w.muatan > 0) 1 else 0][jalan][w.arah]
        if (w.tukang) {
            val ayun = (SystemClock.uptimeMillis() / 170 % 4).toInt()
            return when {
                w.membangun -> r.gali[(w.lamaKerja * 10f).toInt() % 8][w.arah]
                w.menguras -> r.kuras[ayun][w.arah]
                w.menyapu -> r.tukangSapu[ayun][w.arah]
                w.meronda -> r.tukangObor[jalan][w.arah]
                else -> r.tukang[jalan][w.arah]
            }
        }
        if (w.berisyarat && !w.berjalan) return (if (w.pegawai) r.pegawaiBicara else r.bicara)[LukisKota.isyarat(w.arah, w.y)][w.arah]
        // Buku catatan hanya dibuka saat menagih pajak.
        if (w.pegawai && w.lamaTagih > 0f && !w.siaga && !w.berjalan) return r.tagih[w.arah]
        // Pedang dicabut saat menghadang lawan; selain itu obor di malam hari.
        if (w.pegawai) return (if (w.siaga) r.siaga else if (w.meronda) r.pegawaiObor else r.pegawai)[jalan][w.arah]
        val muatan = w.jenisMuatan?.takeIf { w.muatan > 0 }
        val kerja = (w.lamaKerja * 12f).toInt() % 8
        if (w.meronda) return r.ronda[jalan][w.arah]
        if (w.urusPintu != null && !w.inginBuka) {
            return if (w.berjalan) r.gembala[jalan][w.arah]
            else r.halau[(SystemClock.uptimeMillis() / 170 % 4).toInt()][w.arah]
        }
        // Isi keranjang mengikuti asal muatannya.
        val ternak = asal(w)?.ternak
        val daging = w.berburu && muatan == Sumber.MAKANAN
        val bawa = if (ternak == null && !daging) muatan?.let { r.bawa[it.ordinal] }
        else if (ternak == Ternak.AYAM) r.bawaTelur else r.bawaDaging
        val taruh = if (ternak == null && !daging) muatan?.let { r.taruh[it.ordinal] }
        else if (ternak == Ternak.AYAM) r.taruhTelur else r.taruhDaging
        return when {
            muatan != null && w.lamaTaruh > 0f ->
                taruh!![(w.lamaTaruh / Permainan.DETIK_TARUH * 3).toInt().coerceIn(0, 2)][w.arah]
            // Mengisi ulang: mencangkul kebun dan sawah, memberi pakan di kandang.
            w.membangun && w.ladang?.kosong == true ->
                (if (w.ladang?.jenis?.ternak != null) r.petik else r.tambang)[kerja][w.arah]
            // Memungut puing sama geraknya dengan membangun.
            w.membangun || w.bekerja && w.bersihkan >= 0 && peta.tunasDi(w.bersihkan % peta.lebar, w.bersihkan / peta.lebar) == null ->
                r.bangun[kerja][w.arah]
            w.bekerja -> when (
                if (w.bersihkan < 0) w.tugas
                else peta.tunasDi(w.bersihkan % peta.lebar, w.bersihkan / peta.lebar)?.let {
                    if (it == Sumber.KAYU) Sumber.KAYU else Sumber.MAKANAN
                }
            ) {
                Sumber.KAYU -> r.tebang
                Sumber.MAKANAN -> r.petik
                else -> r.tambang
            }[kerja][w.arah]
            muatan != null -> bawa!![jalan][w.arah]
            else -> r.warga[jalan][w.arah]
        }
    }

    private fun tumbuhan(c: Canvas, x: Int, y: Int, zoom: Float) {
        if (!permainan.dikenal(x + 0.5f, y + 0.5f)) return
        if (peta.bangkaiDi(x, y)) return sprite(c, lukisSatwa.bangkai(x, y), x + 0.5f, y + 0.5f, zoom)
        val medan = peta.medan(x, y)
        val sumber = peta.sumberDi(x, y)
        if (medan == Medan.LAUT) {
            if (sumber != null) kapal.ikan(c, x, y, Peta.acak(x + 7, y + 13), zoom)
            return
        }
        if (sumber == null) {
            // Di jalan tidak ada tunggul, semak, atau kelapa.
            if (y * peta.lebar + x in permainan.jalanTanah) return
            val tunas = peta.tunasDi(x, y)
            if (tunas != null) {
                if (!peta.adaBangunan(x, y)) {
                    sprite(c, gambar[if (tunas == Sumber.KAYU) "tunas" else "semak_kosong"], x + 0.5f, y + 0.5f, zoom)
                }
                return
            }
            if (medan != Medan.PANTAI || peta.adaBangunan(x, y)) return
        }
        val acak = Peta.acak(x + 7, y + 13)
        val ragam = acak / 100
        val s = when {
            // Tiap petak gunung tampak sebagai sumber: puncak besar berselang-seling bongkahan.
            medan == Medan.GUNUNG -> {
                val emas = sumber == Sumber.EMAS
                if ((x + y) % 2 == 0 && acak % 100 < 80) {
                    (if (emas) gambar.gunungEmas else gambar.gunung).let { it[ragam % it.size] }
                } else (if (emas) gambar.emas else gambar.batu)[ragam % 3]
            }
            sumber == Sumber.MAKANAN -> gambar.semak[ragam % gambar.semak.size]
            sumber == Sumber.EMAS -> gambar.emas[ragam % gambar.emas.size]
            sumber == Sumber.BATU -> gambar.batu[ragam % gambar.batu.size]
            sumber == Sumber.KAYU -> gambar.pohon[ragam % gambar.pohon.size]
            acak % 100 < 18 -> gambar.kelapa[ragam % gambar.kelapa.size]
            else -> return
        }
        // Digeser sedikit dari tengah petak (tetap untuk petak yang sama) supaya tidak berbaris kaku.
        val gx = if (medan == Medan.GUNUNG) 0f else (acak / 7 % 25 - 12) / 100f
        val gy = if (medan == Medan.GUNUNG) 0f else (acak / 181 % 25 - 12) / 100f
        sprite(c, s, x + 0.5f + gx, y + 0.5f + gy, zoom)
        if (sumber == Sumber.KAYU || sumber == null || medan == Medan.GUNUNG) penutup.catat(s, x + 0.5f + gx, y + 0.5f + gy)
    }

    private fun diSungai(x: Float, y: Float) = peta.medan(x.toInt(), y.toInt()) == Medan.SUNGAI &&
        y.toInt() * peta.lebar + x.toInt() !in permainan.jalanTanah

    /** Sprite orang; di sungai hanya bagian atas badan yang tampak, dengan riak dan cipratan kayuhan. */
    private fun orang(c: Canvas, s: Gambar.Sprite, x: Float, y: Float, zoom: Float, tenggelam: Float, benih: Int) {
        if (!diSungai(x, y)) return sprite(c, s, x, y, zoom)
        val sk = kamera.skala
        val px = kamera.keLayarX(x, y)
        val muka = kamera.keLayarY(x, y) - sk * 0.04f
        val ayun = kotlin.math.sin(SystemClock.uptimeMillis() / 180f + benih)
        c.save()
        c.clipRect(0f, 0f, width.toFloat(), muka)
        c.translate(0f, sk * (tenggelam + 0.015f * ayun))
        sprite(c, s, x, y, zoom)
        c.restore()
        catRiak.strokeWidth = sk * 0.025f
        for ((jari, pekat) in listOf(0.16f to 190, 0.27f to 90)) {
            val r = sk * (jari + 0.02f * ayun)
            catRiak.alpha = pekat
            c.drawOval(px - r, muka - r * 0.42f, px + r, muka + r * 0.42f, catRiak)
        }
        // Cipratan bergantian kiri dan kanan mengikuti kayuhan.
        val sisi = if (ayun > 0f) 1f else -1f
        catRiak.alpha = (220 * abs(ayun)).toInt()
        c.drawCircle(px + sisi * sk * 0.17f, muka - sk * 0.04f, sk * 0.022f, catRiak)
        c.drawCircle(px + sisi * sk * 0.23f, muka, sk * 0.014f, catRiak)
    }

    private fun sprite(c: Canvas, s: Gambar.Sprite, x: Float, y: Float, zoom: Float) {
        val kiri = kamera.keLayarX(x, y) - s.jangkarX * zoom
        val atas = kamera.keLayarY(x, y) - s.jangkarY * zoom
        kotak.set(kiri, atas, kiri + s.lebar * zoom, atas + s.tinggi * zoom)
        if (kotak.right < 0 || kotak.left > width || kotak.bottom < 0 || kotak.top > height) return
        val bitmap = s.bitmap
        val isi = s.isi
        val skalaX = s.lebar * zoom / bitmap.width
        val skalaY = s.tinggi * zoom / bitmap.height
        kotak.set(kiri + isi.left * skalaX, atas + isi.top * skalaY, kiri + isi.right * skalaX, atas + isi.bottom * skalaY)
        c.drawBitmap(bitmap, isi, kotak, catGambar)
    }

    private fun lawanHidup() = permainan.lawanDari()

    /** Lawan terkuat yang sepulau; bila tidak ada, yang terkuat di mana pun. -1 = tanpa lawan. */
    private fun lawanUtama(hidup: List<Int>) =
        (permainan.lawanSedaratan().filter { it in hidup }.ifEmpty { hidup }).maxByOrNull(permainan::kekuatan) ?: -1

    /** Penonton melihat keadaan kerajaan berikutnya. */
    private fun gantiTontonan() {
        val hidup = (0 until permainan.banyakPihak).filter { !permainan.kalah(it) }
        permainan.sudut = hidup.firstOrNull { it > saya } ?: hidup.firstOrNull() ?: return
        lawanDipilih = -1
        val k = permainan.kerajaan
        kamera.atur(k.x, k.y + 1f, kamera.skala)
        pesan = "${k.nama} · ${DaftarKerajaan.dari(k.kode)?.pulau} · ${pemain(saya)}"
    }

    /** Siapa yang memainkan pihak [n]. */
    private fun pemain(n: Int) = bersama?.namaPemain(n)?.takeIf { !digantikan[n] }?.let { "dimainkan $it" }
        ?: "komputer tingkat ${permainan.kesulitan(n).nama}"

    /** Ketuk nama lawan di bar atas untuk melihat lawan berikutnya. */
    private fun gantiLawan() {
        val hidup = lawanHidup()
        if (hidup.size < 2) return
        val kini = lawanDipilih.takeIf { it in hidup } ?: lawanUtama(hidup)
        lawanDipilih = hidup[(hidup.indexOf(kini) + 1) % hidup.size]
        val k = permainan.kerajaanDari(lawanDipilih)
        pesan = "${k.nama} · ${DaftarKerajaan.dari(k.kode)?.pulau} · ${pemain(lawanDipilih)}"
    }

    private fun gambarAtas(c: Canvas) {
        val stok = Sumber.values().map { if (permainan.sumberTakTerbatas) "∞" else permainan.stok(it).toString() } +
            "${permainan.penduduknya}/${permainan.kapasitas}"
        val paruh = "${if (permainan.malam) "malam" else "siang"} · ${permainan.musim.nama.lowercase()}"
        val hidup = lawanHidup()
        val lawan = lawanDipilih.takeIf { it in hidup } ?: lawanUtama(hidup)
        hud.gambarAtas(
            c, width.toFloat(), atasAman,
            Hud.Isi(
                stok, jamHari(permainan.waktu), paruh,
                permainan.kerajaan.nama + if (permainan.penonton && permainan.banyakPihak > 1) " ›" else "", permainan.zaman.nama, permainan.kekuatan(saya),
                if (lawan < 0) "" else permainan.kerajaanDari(lawan).nama + if (hidup.size > 1) " ›" else "",
                if (lawan < 0) "" else permainan.zaman(lawan).nama, if (lawan < 0) 0 else permainan.kekuatan(lawan),
            ),
        )
        if (bersama == null) hud.gambarKecepatan(c, kecepatan, lamaMain(permainan.waktu))
        else hud.gambarStatus(c, statusBersama(bersama), lamaMain(permainan.waktu), bersama.belumDibaca)
        hud.gambarTombolStatistik(c, penawarDamai() >= 0)
        // Pesan memudar sesudah beberapa detik, kecuali selagi menaruh bangunan.
        val umur = SystemClock.uptimeMillis() - pesanSejak
        val pekat = if (rencana != null || bidikan != null) 1f else ((4500 - umur) / 500f).coerceIn(0f, 1f)
        val batas = if (minimap.kotak.right > 0f) minimap.kiri else width.toFloat()
        bawahPesan = hud.gambarPesan(c, width.toFloat(), batas - 6 * dp, pesan, pekat)
    }

    /** Warga menganggur dan regu, di tepi kanan di bawah minimap; hanya yang sedang berguna. */
    private fun gambarSamping(c: Canvas) {
        val lebar = 46 * dp
        val tinggi = 34 * dp
        var kanan = width - 6 * dp
        var atas = minimap.bawah + 6 * dp
        val menganggur = permainan.menganggur.size
        val gawat = permainan.diserang > 0f && !permainan.berlindung
        val adaRegu = permainan.warga.any { it.prajurit || it.regu > 0 }
        // Kentongan selalu di tempat yang sama, supaya cepat ditemukan saat genting.
        val datu = permainan.datu()
        val sisaTuah = permainan.sisaTuah()
        for (i in intArrayOf(KENTONGAN, DATU, TUAH, 0, 1, 2, 3)) {
            val r = tombolSamping[i]
            if (when (i) { KENTONGAN -> false; DATU -> datu == null; TUAH -> sisaTuah == null; 0 -> menganggur == 0; else -> !adaRegu }) { r.setEmpty(); continue }
            // Di layar yang pendek sisanya pindah ke deret di sebelah kirinya, di bawah tombol peta besar.
            if (atas + tinggi > height - 6 * dp) {
                atas = maxOf(minimap.tombolPeta.bottom, minimap.bawah) + 6 * dp
                kanan -= lebar + 4 * dp
            }
            r.set(kanan - lebar, atas, kanan, atas + tinggi)
            atas += tinggi + 4 * dp
            if (i == 0) {
                hud.gambarTombol(c, r, Gaya.UTAMA)
                gambarIkon(c, listOf(Lapis(diam(JenisUnit.WARGA))), RectF(r.left + 3 * dp, r.top + 3 * dp, r.centerX(), r.bottom - 3 * dp))
                hud.tulis(c, "$menganggur", r.right - 13 * dp, r.centerY() + 5 * dp, 15f, Gaya.TERANG, lebar = 20 * dp, tebal = true)
                continue
            }
            if (i == KENTONGAN) {
                // Menyala selagi warga berlindung, dan memerah saat kota diserang.
                hud.gambarTombol(c, r, if (gawat || permainan.berlindung) Gaya.UTAMA else Gaya.PANEL)
                gambarIkon(c, listOf(Lapis(gambar["ikon_kentongan"])), RectF(r.left + 3 * dp, r.top + 3 * dp, r.right - 3 * dp, r.bottom - if (permainan.berlindung) 12 * dp else 3 * dp))
                if (permainan.berlindung) hud.tulis(c, "aman?", r.centerX(), r.bottom - 4 * dp, 9.5f, Gaya.TERANG, lebar = lebar - 4 * dp)
                continue
            }
            if (i == DATU) {
                val d = datu ?: continue
                val bagian = d.nyawa.toFloat() / d.nyawaPenuh
                hud.gambarTombol(c, r, if (SystemClock.uptimeMillis() < datuDiserangSampai || d.terpilih) Gaya.UTAMA else Gaya.PANEL)
                gambarIkon(c, listOf(Lapis(diam(JenisUnit.DATU))), RectF(r.left + 3 * dp, r.top + 2 * dp, r.centerX() + 2 * dp, r.bottom - 8 * dp))
                lukisDatu.mahkota(c, r.right - 12 * dp, r.top + 13 * dp, 7 * dp)
                bilah(c, r.centerX(), r.bottom - 8 * dp, bagian, if (bagian > 0.5f) Color.rgb(120, 220, 90) else Color.rgb(235, 140, 60), lebar / 2 - 4 * dp)
                continue
            }
            if (i == TUAH) {
                val sisa = sisaTuah ?: continue
                val siap = sisa <= 0f
                val jam = SystemClock.uptimeMillis()
                // Siap: berlatar emas yang berdenyut. Selagi mengisi, lambangnya pudar dan terang dari bawah.
                hud.gambarTombol(c, r, if (bidikan != null) Gaya.UTAMA else if (siap) Color.rgb(150 + (40 * kotlin.math.sin(jam / 260f)).toInt(), 112, 34) else Gaya.PANEL)
                val kode = permainan.kerajaan.kode
                if (siap) {
                    lukisTuah.lambang(c, kode, r.centerX(), r.centerY(), 15.5f * dp)
                    continue
                }
                val y = r.top + 12.5f * dp
                val jari = 11 * dp
                lukisTuah.lambang(c, kode, r.centerX(), y, jari, 0.35f)
                c.save()
                c.clipRect(r.left, y + jari - 2 * jari * (1 - sisa / Tuah.LAMA_ISI), r.right, r.bottom)
                lukisTuah.lambang(c, kode, r.centerX(), y, jari)
                c.restore()
                hud.tulis(c, lamaMain(kotlin.math.ceil(sisa)), r.centerX(), r.bottom - 2.5f * dp, 9.5f, Gaya.TEKS, lebar = lebar - 4 * dp, tebal = true)
                continue
            }
            val isi = permainan.isiRegu(i)
            val terpilih = isi.isNotEmpty() && isi.all { it.terpilih }
            hud.gambarTombol(c, r, if (terpilih) Gaya.UTAMA else Gaya.PANEL)
            val tinta = if (terpilih) Gaya.TERANG else if (isi.isEmpty()) Gaya.REDUP else Gaya.TEKS
            hud.tulis(c, "$i", r.left + 13 * dp, r.centerY() + 6.5f * dp, 20f, tinta, huruf = Huruf.JUDUL)
            hud.tulis(c, if (isi.isEmpty()) "regu" else "${isi.size}", r.right - 14 * dp, r.centerY() + 5 * dp, if (isi.isEmpty()) 9f else 13f, tinta, lebar = 24 * dp, tebal = isi.isNotEmpty())
        }
    }

    private fun gambarTombol(c: Canvas) {
        // Saat tombol sedang ditekan, daftar lama dipertahankan supaya lepasnya kena tombol yang sama.
        if (sentuhan != Sentuhan.TOMBOL) aksi = susunAksi()
        val bergambar = aksi.any { it.ikon.isNotEmpty() }
        val berbiaya = aksi.any { it.biaya.isNotEmpty() }
        hud.tataTombol(width.toFloat(), height.toFloat(), tombol, aksi.map { it.kotak }, bergambar, berbiaya)
        hud.gambarPilihan(c, tombol, namaTombol, if (modeBlok) 2 else -1)
        for ((i, a) in aksi.withIndex()) {
            val r = a.kotak
            val lebar = r.width() - 6 * dp
            // Tanpa gambar, hanya yang pertama merah; "Urung" dan yang lain berwarna daun.
            val isi = if (!a.aktif) Gaya.MATI else if (bergambar || i > 0) Gaya.PANEL else Gaya.UTAMA
            hud.gambarTombol(c, r, isi)
            if (bergambar) {
                // Pudar = bahannya belum cukup.
                catGambar.alpha = if (a.aktif) 255 else 110
                val dasar = r.bottom - if (berbiaya) 13 * dp else 0f
                // Nama yang jauh lebih panjang dari tombolnya ditulis dua baris, supaya tetap terbaca.
                lukis.tulisan.textSize = 11 * dp
                lukis.tulisan.typeface = Huruf.TEBAL
                val nama = if (lukis.tulisan.measureText(a.judul) > lebar * 1.3f) a.judul.split(' ', limit = 2) else listOf(a.judul)
                lukis.tulisan.typeface = Huruf.ISI
                val naik = (nama.size - 1) * 10 * dp
                if (a.ikon.isNotEmpty()) {
                    gambarIkon(c, a.ikon, RectF(r.left + 4 * dp, r.top + 3 * dp, r.right - 4 * dp, dasar - 15 * dp - naik * 0.8f))
                }
                catGambar.alpha = 255
                if (a.bintang) bintang(c, r.right - 11 * dp, r.top + 11 * dp, 6.5f * dp)
                if (a.bendera) bendera(c, r.centerX() - 6 * dp, dasar - 19 * dp, dasar - r.top - 27 * dp)
                val warna = if (a.aktif) Gaya.TEKS else Gaya.REDUP
                val y = if (a.ikon.isEmpty() && !a.bendera) r.centerY() + 4 * dp + naik / 2 else dasar - 5 * dp
                for ((n, t) in nama.withIndex()) hud.tulis(c, t, r.centerX(), y - naik + n * 10 * dp, if (nama.size > 1) 10f else 11f, warna, lebar = lebar, tebal = true)
                if (a.biaya.isNotEmpty()) hud.gambarBiaya(c, a.biaya, r.centerX(), dasar + 4 * dp, lebar, warna, a.untung)
            } else {
                hud.tulis(c, a.judul, r.centerX(), r.centerY() - 2 * dp, 14f, if (a.aktif) Gaya.diAtas(isi) else Gaya.REDUP, lebar = lebar, tebal = true)
                hud.tulis(c, a.rincian, r.centerX(), r.centerY() + 14 * dp, 11f, if (a.aktif) Gaya.diAtas(isi) else Gaya.REDUP, lebar = lebar)
            }
        }
    }

    private companion object {
        val BIRU_SEKUTU = Color.rgb(96, 190, 245)
        /** Lama kabar di kiri atas tampak, dalam milidetik. */
        const val LAMA_KABAR = 6000L
        const val LAMA_NAIK = 1800L
        /** Pesan paling tidak tampil selama ini sebelum diganti kabar warga menganggur. */
        const val LAMA_BACA = 2500L
        /** Kotak hijau dan merah tampil sejauh ini dari tengah rancangan, dalam petak. */
        const val JARI_KOTAK = 7
        /** Bagian badan yang terendam saat berenang, dalam satuan setengah lebar petak. */
        const val TENGGELAM = 0.3f
        /** Letak kentongan di antara tombol samping. */
        const val KENTONGAN = 4
        const val DATU = 5
        const val TUAH = 6
        /** Tinggi lantai menara, tempat panahnya dilepas, dalam satuan setengah lebar petak. */
        const val TINGGI_MENARA = 2f
        /** Urutan menggambar ruas jembatan: arah yang di belakang dulu. */
        val URUTAN_JEMBATAN = PotretJalan.ARAH.indices.sortedBy { PotretJalan.ARAH[it].first + PotretJalan.ARAH[it].second }
    }
}
