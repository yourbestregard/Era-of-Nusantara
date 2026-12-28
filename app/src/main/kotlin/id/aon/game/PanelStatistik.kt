package id.aon.game

import android.app.Activity
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.Button
import android.widget.LinearLayout
import android.widget.LinearLayout.LayoutParams
import android.widget.TextView
import id.aon.inti.Permainan
import id.aon.inti.Statistik
import id.aon.inti.Tim
import id.aon.inti.alasanTidakBisaDamai
import id.aon.inti.bermusuhan
import id.aon.inti.damaiMengakhiri
import id.aon.inti.jaringan.Penyuruh
import id.aon.inti.lamaMain
import id.aon.inti.sisaDamai
import id.aon.inti.statistik
import id.aon.inti.tawaranDamai
import id.aon.inti.tim

/**
 * Keadaan semua kerajaan: zaman, tempat unit, pasukan, tim, dan hubungannya dengan pemain, berikut tombol
 * damai dan bermusuhan. Permainan tetap berjalan selama terbuka, jadi isinya diperbarui terus.
 */
class PanelStatistik(
    private val layar: Activity,
    private val permainan: Permainan,
    private val suruh: Penyuruh,
    /** Siapa yang memainkannya, mis. "komputer tingkat Sulit". */
    private val pemain: (Int) -> String,
    /** false bagi penonton dan yang kerajaannya sudah runtuh. */
    private val bolehMenyuruh: () -> Boolean,
    private val ditutup: () -> Unit,
) {
    private val panel = Panel(layar, "Statistik permainan")
    private val saya = permainan.sudut
    private val berganti = permainan.susunan.aturan.gantiTim
    private val detak = Handler(Looper.getMainLooper())
    private val kartu = ArrayList<Kartu>()

    fun tampilkan() {
        val ukuran = layar.resources.displayMetrics
        val dua = ukuran.widthPixels / ukuran.density >= LEBAR_DUA_KOLOM && permainan.banyakPihak > 1
        panel.isi.addView(panel.teks(
            if (berganti) "Damai berlaku sesudah disetujui kedua kerajaan. Bermusuhan cukup dinyatakan satu pihak, dan berlaku 30 detik kemudian."
            else "Tim di permainan ini tetap sampai selesai. Untuk bisa berdamai atau bermusuhan, nyalakan \"Boleh berganti tim\" sebelum mulai.", 12f, Gaya.REDUP,
        ).apply { gravity = Gravity.CENTER })
        val kolom = List(if (dua) 2 else 1) { LinearLayout(layar).apply { orientation = LinearLayout.VERTICAL } }
        val deret = LinearLayout(layar)
        for ((i, k) in kolom.withIndex()) deret.addView(k, LayoutParams(0, WRAP_CONTENT, 1f).apply { if (i > 0) marginStart = panel.px(10) })
        panel.isi.addView(deret, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        for ((i, n) in urutan().withIndex()) {
            val k = Kartu(n)
            kartu.add(k)
            kolom[i % kolom.size].addView(k.kotak, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = panel.px(8) })
        }
        panel.tombol("Tutup", wadah = panel.kaki) { tutup() }
        panel.kaki.setPadding(panel.px(14), 0, panel.px(14), panel.px(12))
        perbarui()
        panel.dialog.setOnDismissListener {
            detak.removeCallbacksAndMessages(null)
            ditutup()
        }
        panel.tampil(if (dua) 820 else 440)
    }

    fun tutup() = panel.tutup()

    /** Milik sendiri dulu, lalu yang menunggu jawaban, lawan, sekutu, dan yang sudah runtuh; yang terkuat di atas. */
    private fun urutan() = (0 until permainan.banyakPihak).sortedWith(compareBy(
        { n ->
            when {
                permainan.kalah(n) -> 5
                permainan.penonton -> 1
                n == saya -> 0
                permainan.tawaranDamai(n, saya) > 0f -> 1
                permainan.bermusuhan(n, saya) -> 2
                else -> 3
            }
        }, { -permainan.kekuatan(it) },
    ))

    private fun perbarui() {
        for (k in kartu) k.perbarui()
        detak.postDelayed(::perbarui, SELANG)
    }

    /** Satu kerajaan. Tulisannya diganti di tempat; tombolnya hanya disusun ulang bila keadaannya berubah. */
    private inner class Kartu(private val n: Int) {
        private val nama = permainan.kerajaanDari(n).nama
        val kotak = LinearLayout(layar).apply {
            orientation = LinearLayout.VERTICAL
            background = panel.latar(if (n == saya && !permainan.penonton) MILIKKU else KARTU, 11, if (n == saya && !permainan.penonton) Gaya.EMAS else Gaya.BINGKAI)
            setPadding(panel.px(12), panel.px(9), panel.px(12), panel.px(11))
        }
        private val tandaTim = panel.cap("", Gaya.TOMBOL)
        private val hubungan = panel.teks("", 13f).apply { typeface = Typeface.DEFAULT_BOLD }
        private val siapa = panel.teks("", 12f, Gaya.REDUP)
        private val angka = LinearLayout(layar)
        private val nilai = listOf("Zaman" to 1.5f, "Unit" to 1f, "Pasukan" to 1f, "Kekuatan" to 1f).map { (judul, lebar) -> sel(judul, lebar) }
        private val rincian = panel.teks("", 12f)
        private val sahabat = panel.teks("", 12f, Perabot.HIJAU)
        private val tombol = LinearLayout(layar)
        private var susunanTombol = ""
        private var tombolDamai: Button? = null

        init {
            val atas = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
            atas.addView(View(layar).apply {
                background = GradientDrawable().apply {
                    shape = GradientDrawable.OVAL
                    setColor(RupaKerajaan.dari(permainan.kerajaanDari(n).kode).warna)
                    setStroke(panel.px(1), Color.BLACK)
                }
            }, LayoutParams(panel.px(16), panel.px(16)).apply { marginEnd = panel.px(9) })
            atas.addView(panel.teks(nama, 16f).apply { typeface = Typeface.DEFAULT_BOLD }, LayoutParams(0, WRAP_CONTENT, 1f))
            atas.addView(tandaTim, LayoutParams(WRAP_CONTENT, WRAP_CONTENT).apply { marginStart = panel.px(6); marginEnd = panel.px(8) })
            atas.addView(hubungan)
            kotak.addView(atas)
            kotak.addView(siapa)
            kotak.addView(angka.apply { setPadding(0, panel.px(6), 0, panel.px(3)) }, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
            kotak.addView(rincian)
            kotak.addView(sahabat)
            kotak.addView(tombol, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        }

        private fun sel(judul: String, lebar: Float): TextView {
            val s = LinearLayout(layar).apply { orientation = LinearLayout.VERTICAL }
            s.addView(panel.teks(judul, 10.5f, Gaya.REDUP))
            val t = panel.teks("", 15f, Gaya.EMAS).apply { typeface = Typeface.DEFAULT_BOLD; maxLines = 1 }
            s.addView(t)
            angka.addView(s, LayoutParams(0, WRAP_CONTENT, lebar))
            return t
        }

        fun perbarui() {
            val s = permainan.statistik(n)
            RupaTim.tandai(panel, tandaTim, s.tim)
            siapa.isi(if (n == saya && !permainan.penonton) "Kerajaanmu" else pemain(n).replaceFirstChar(Char::uppercase))
            angka.visibility = if (s.kalah) View.GONE else View.VISIBLE
            rincian.visibility = angka.visibility
            isiHubungan(s)
            if (!s.kalah) {
                nilai[0].isi(s.zaman.nama + if (s.sedangNaik) " ↑" else "")
                nilai[1].isi("${s.penduduk}/${s.kapasitas}")
                nilai[2].isi("${s.pasukan}")
                nilai[3].isi(LayarAkhir.ribuan(s.kekuatan))
                rincian.isi(listOfNotNull("Warga ${s.warga}", "Bangunan ${s.bangunan}", "Kapal ${s.kapal}".takeIf { s.kapal > 0 }, "Kampung ${s.kampung}".takeIf { s.kampung > 0 }).joinToString(" · "))
            }
            val teman = if (s.kalah) emptyList() else (0 until permainan.banyakPihak).filter { it != n && (it != saya || permainan.penonton) && !permainan.kalah(it) && !permainan.bermusuhan(it, n) }
            sahabat.visibility = if (teman.isEmpty()) View.GONE else View.VISIBLE
            sahabat.isi("Berdamai dengan ${teman.joinToString { permainan.kerajaanDari(it).nama }}")
            isiTombol(s)
        }

        private fun isiHubungan(s: Statistik) {
            val retak = permainan.sisaDamai(n, saya)
            val (isi, warna) = when {
                s.kalah -> "Runtuh ${lamaMain(permainan.catatan(n).runtuh)}" to Gaya.REDUP
                permainan.penonton || n == saya -> "" to Gaya.EMAS
                permainan.bermusuhan(n, saya) -> "Bermusuhan" to Gaya.LAWAN
                retak > 0f -> "Damai berakhir ${detik(retak)}" to Perabot.JINGGA
                s.tim != Tim.NETRAL && s.tim == permainan.tim() -> "Setim" to Perabot.HIJAU
                else -> "Berdamai" to Perabot.HIJAU
            }
            hubungan.isi(isi)
            hubungan.setTextColor(warna)
        }

        private fun isiTombol(s: Statistik) {
            val ditawari = permainan.tawaranDamai(n, saya)
            val menawari = permainan.tawaranDamai(saya, n)
            val kini = when {
                !berganti || n == saya || s.kalah || !bolehMenyuruh() || permainan.hasil != null -> ""
                ditawari > 0f -> "jawab"
                permainan.bermusuhan(n, saya) || permainan.sisaDamai(n, saya) > 0f -> "damai"
                else -> "musuh"
            }
            if (kini != susunanTombol) {
                susunanTombol = kini
                tombol.removeAllViews()
                tombolDamai = null
                when (kini) {
                    "jawab" -> panel.deret(tombol, listOf("Terima damai", "Tolak"), nyala = 0) { if (it == 0) damai(layar, permainan, suruh, n) else suruh.jawabDamai(n, false); segera() }
                    "damai" -> tombolDamai = panel.tombol("Ajukan damai", utama = true, wadah = tombol) { damai(layar, permainan, suruh, n); segera() }
                    "musuh" -> panel.tombol("Nyatakan bermusuhan", wadah = tombol) { musuhi() }
                }
                (tombol.getChildAt(0) as? LinearLayout)?.layoutParams = LayoutParams(MATCH_PARENT, WRAP_CONTENT)
            }
            if (kini == "jawab") ((tombol.getChildAt(0) as LinearLayout).getChildAt(0) as Button).isi("Terima damai (${detik(ditawari)})")
            tombolDamai?.let {
                val alasan = permainan.alasanTidakBisaDamai(n)
                it.isi(if (menawari > 0f) "Menunggu jawabannya… ${detik(menawari)}" else alasan ?: "Ajukan damai")
                if (it.isEnabled != (alasan == null)) {
                    it.isEnabled = alasan == null
                    it.background = panel.latar(if (alasan == null) Gaya.UTAMA else Gaya.MATI, 9)
                }
            }
        }

        private fun musuhi() {
            val tanya = Panel(layar, "Bermusuhan dengan $nama?")
            val setim = permainan.tim() != Tim.NETRAL && permainan.tim() == permainan.tim(n)
            tanya.isi.addView(tanya.teks(
                "Berlaku 30 detik sesudah dinyatakan, tanpa perlu persetujuannya. Sesudah itu gerbang dan pandangannya tertutup bagimu, dan kalian bisa saling menyerang." +
                    (if (setim) " Kamu keluar dari ${Tim.nama(permainan.tim())}." else "") + " Kerajaan komputer yang pernah kauingkari lama tidak mau berdamai lagi.", 13.5f,
            ))
            tanya.tombol("Nyatakan bermusuhan", utama = true) { tanya.tutup(); suruh.musuhi(n); segera() }
            tanya.tombol("Tetap berdamai") { tanya.tutup() }
            tanya.tampil()
        }

        private fun TextView.isi(baru: String) { if (text.toString() != baru) text = baru }
    }

    /** Perintah baru langsung tampak saat bermain sendiri; saat bermain bersama, begitu tiba dari server. */
    private fun segera() {
        detak.removeCallbacksAndMessages(null)
        perbarui()
    }

    companion object {
        private const val SELANG = 400L
        private const val LEBAR_DUA_KOLOM = 640
        private val KARTU = Color.rgb(50, 37, 26)
        private val MILIKKU = Color.rgb(74, 54, 30)

        private fun detik(n: Float) = "${n.toInt() + 1} dtk"

        /** Ajukan damai kepada kerajaan [n], atau setujui tawarannya; ditanyakan dulu bila itu mengakhiri permainan. */
        fun damai(layar: Activity, permainan: Permainan, suruh: Penyuruh, n: Int) {
            if (!permainan.damaiMengakhiri(n)) { suruh.damai(n); return }
            val nama = permainan.kerajaanDari(n).nama
            val tanya = Panel(layar, "Berdamai dengan $nama?")
            tanya.isi.addView(tanya.teks("Sesudah itu tidak ada lagi yang bermusuhan: permainan selesai, dan semua yang masih berdiri menang bersama.", 13.5f))
            tanya.tombol(if (permainan.tawaranDamai(n, permainan.sudut) > 0f) "Terima damai" else "Ajukan damai", utama = true) { tanya.tutup(); suruh.damai(n) }
            tanya.tombol("Belum") { tanya.tutup() }
            tanya.tampil()
        }
    }
}
