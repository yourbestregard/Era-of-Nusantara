package id.aon.game

import android.app.Activity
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
import id.aon.inti.dwi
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
    private val panel = Panel(layar, dwi("Statistik permainan", "Game statistics"))
    private val saya = permainan.sudut
    private val berganti = permainan.susunan.aturan.gantiTim
    private val detak = Handler(Looper.getMainLooper())
    private val kartu = ArrayList<Kartu>()
    private val kolom = List(2) { LinearLayout(layar).apply { orientation = LinearLayout.VERTICAL } }
    private var banyakKolom = 0

    fun tampilkan() {
        panel.isi.addView(panel.teks(
            if (berganti) dwi("Damai berlaku sesudah disetujui kedua kerajaan. Bermusuhan cukup dinyatakan satu pihak, dan berlaku 30 detik kemudian.", "Peace takes effect once both kingdoms agree. War needs only one side to declare it, and starts 30 seconds later.")
            else dwi("Tim di permainan ini tetap sampai selesai. Untuk bisa berdamai atau bermusuhan, nyalakan \"Boleh berganti tim\" sebelum mulai.", "The teams in this game stay the same until the end. To be able to make peace or war, turn on \"Allow changing teams\" before you start."), 12f, Gaya.REDUP,
        ).apply { gravity = Gravity.CENTER })
        val deret = LinearLayout(layar)
        for ((i, k) in kolom.withIndex()) deret.addView(k, LayoutParams(0, WRAP_CONTENT, 1f).apply { if (i > 0) marginStart = panel.px(10) })
        panel.isi.addView(deret, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        for (n in urutan()) kartu.add(Kartu(n))
        panel.tombol(dwi("Tutup", "Close"), wadah = panel.kaki) { tutup() }
        panel.kaki.setPadding(panel.px(14), 0, panel.px(14), panel.px(12))
        perbarui()
        panel.dialog.setOnDismissListener {
            detak.removeCallbacksAndMessages(null)
            ditutup()
        }
        panel.tampil(::susunKolom)
    }

    /** Bagi kartunya ke satu atau dua kolom menurut [ruang] dp yang ada, juga saat HP diputar; hasilnya lebar panelnya. */
    private fun susunKolom(ruang: Int): Int {
        val banyak = if (ruang >= LEBAR_DUA_KOLOM && kartu.size > 1) 2 else 1
        if (banyak != banyakKolom) {
            banyakKolom = banyak
            for (k in kolom) k.removeAllViews()
            kolom[1].visibility = if (banyak == 2) View.VISIBLE else View.GONE
            for ((i, k) in kartu.withIndex()) kolom[i % banyak].addView(k.kotak, LayoutParams(MATCH_PARENT, WRAP_CONTENT).apply { topMargin = panel.px(8) })
        }
        return if (banyak == 2) 820 else 440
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
            background = panel.kartu(if (n == saya && !permainan.penonton) Gaya.AKSEN else Gaya.BINGKAI)
            setPadding(panel.px(12), panel.px(9), panel.px(12), panel.px(11))
        }
        private val tandaTim = panel.cap("", Gaya.TOMBOL)
        private val hubungan = panel.teks("", 13f, tebal = true)
        private val siapa = panel.teks("", 12f, Gaya.REDUP)
        private val angka = LinearLayout(layar)
        private val nilai = listOf(dwi("Zaman", "Age") to 1.5f, dwi("Unit", "Units") to 1f, dwi("Pasukan", "Troops") to 1f, dwi("Kekuatan", "Strength") to 1f).map { (judul, lebar) -> sel(judul, lebar) }
        private val rincian = panel.teks("", 12f)
        private val sahabat = panel.teks("", 12f, Perabot.HIJAU)
        private val tombol = LinearLayout(layar)
        private var susunanTombol = ""
        private var tombolDamai: Button? = null

        init {
            val atas = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
            atas.addView(panel.bulatan(RupaKerajaan.dari(permainan.kerajaanDari(n).kode).warna), LayoutParams(panel.px(16), panel.px(16)).apply { marginEnd = panel.px(9) })
            atas.addView(panel.teks(nama, 16f, tebal = true), LayoutParams(0, WRAP_CONTENT, 1f))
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
            val t = panel.teks("", 15f, tebal = true).apply { maxLines = 1 }
            s.addView(t)
            angka.addView(s, LayoutParams(0, WRAP_CONTENT, lebar))
            return t
        }

        fun perbarui() {
            val s = permainan.statistik(n)
            RupaTim.tandai(panel, tandaTim, s.tim)
            siapa.isi(if (n == saya && !permainan.penonton) dwi("Kerajaanmu", "Your kingdom") else pemain(n).replaceFirstChar(Char::uppercase))
            angka.visibility = if (s.kalah) View.GONE else View.VISIBLE
            rincian.visibility = angka.visibility
            isiHubungan(s)
            if (!s.kalah) {
                nilai[0].isi(s.zaman.nama + if (s.sedangNaik) " ↑" else "")
                nilai[1].isi("${s.penduduk}/${s.kapasitas}")
                nilai[2].isi("${s.pasukan}")
                nilai[3].isi(LayarAkhir.ribuan(s.kekuatan))
                rincian.isi(listOfNotNull(dwi("Warga ${s.warga}", "Villagers ${s.warga}"), dwi("Bangunan ${s.bangunan}", "Buildings ${s.bangunan}"), dwi("Kapal ${s.kapal}", "Ships ${s.kapal}").takeIf { s.kapal > 0 }, dwi("Kampung ${s.kampung}", "Villages ${s.kampung}").takeIf { s.kampung > 0 }).joinToString(" · "))
            }
            val teman = if (s.kalah) emptyList() else (0 until permainan.banyakPihak).filter { it != n && (it != saya || permainan.penonton) && !permainan.kalah(it) && !permainan.bermusuhan(it, n) }
            sahabat.visibility = if (teman.isEmpty()) View.GONE else View.VISIBLE
            sahabat.isi(dwi("Berdamai dengan ${teman.joinToString { permainan.kerajaanDari(it).nama }}", "At peace with ${teman.joinToString { permainan.kerajaanDari(it).nama }}"))
            isiTombol(s)
        }

        private fun isiHubungan(s: Statistik) {
            val retak = permainan.sisaDamai(n, saya)
            val (isi, warna) = when {
                s.kalah -> dwi("Runtuh ${lamaMain(permainan.catatan(n).runtuh)}", "Fell ${lamaMain(permainan.catatan(n).runtuh)}") to Gaya.REDUP
                permainan.penonton || n == saya -> "" to Gaya.TEKS
                permainan.bermusuhan(n, saya) -> dwi("Bermusuhan", "At war") to Gaya.LAWAN
                retak > 0f -> dwi("Damai berakhir ${detik(retak)}", "Peace ends in ${detik(retak)}") to Perabot.JINGGA
                s.tim != Tim.NETRAL && s.tim == permainan.tim() -> dwi("Setim", "Same team") to Perabot.HIJAU
                else -> dwi("Berdamai", "At peace") to Perabot.HIJAU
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
                    "jawab" -> panel.deret(tombol, listOf(dwi("Terima damai", "Accept peace"), dwi("Tolak", "Decline")), nyala = 0) { if (it == 0) damai(layar, permainan, suruh, n) else suruh.jawabDamai(n, false); segera() }
                        .let { panel.warnai(it.getChildAt(0) as Button, Perabot.SIAP) }
                    "damai" -> tombolDamai = panel.tombol(dwi("Ajukan damai", "Offer peace"), wadah = tombol) { damai(layar, permainan, suruh, n); segera() }
                    "musuh" -> panel.tombol(dwi("Nyatakan bermusuhan", "Declare war"), wadah = tombol) { musuhi() }
                }
                (tombol.getChildAt(0) as? LinearLayout)?.layoutParams = LayoutParams(MATCH_PARENT, WRAP_CONTENT)
            }
            if (kini == "jawab") ((tombol.getChildAt(0) as LinearLayout).getChildAt(0) as Button).isi(dwi("Terima damai (${detik(ditawari)})", "Accept peace (${detik(ditawari)})"))
            tombolDamai?.let {
                val alasan = permainan.alasanTidakBisaDamai(n)
                it.isi(if (menawari > 0f) dwi("Menunggu jawabannya… ${detik(menawari)}", "Waiting for their answer… ${detik(menawari)}") else alasan ?: dwi("Ajukan damai", "Offer peace"))
                if (it.isEnabled != (alasan == null)) {
                    it.isEnabled = alasan == null
                    panel.warnai(it, if (alasan == null) Gaya.TOMBOL else Gaya.MATI)
                }
            }
        }

        private fun musuhi() {
            val tanya = Panel(layar, dwi("Bermusuhan dengan $nama?", "Go to war with $nama?"))
            val setim = permainan.tim() != Tim.NETRAL && permainan.tim() == permainan.tim(n)
            tanya.isi.addView(tanya.teks(
                dwi("Berlaku 30 detik sesudah dinyatakan, tanpa perlu persetujuannya. Sesudah itu gerbang dan pandangannya tertutup bagimu, dan kalian bisa saling menyerang.", "Takes effect 30 seconds after you declare it, without their consent. After that their gates and their view are closed to you, and you can attack each other.") +
                    (if (setim) dwi(" Kamu keluar dari ${Tim.nama(permainan.tim())}.", " You leave ${Tim.nama(permainan.tim())}.") else "") + dwi(" Kerajaan komputer yang pernah kauingkari lama tidak mau berdamai lagi.", " A computer kingdom you once betrayed will not make peace again for a long time."), 13.5f,
            ))
            tanya.tombol(dwi("Nyatakan bermusuhan", "Declare war"), utama = true) { tanya.tutup(); suruh.musuhi(n); segera() }
            tanya.tombol(dwi("Tetap berdamai", "Stay at peace")) { tanya.tutup() }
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
        private const val LEBAR_DUA_KOLOM = 608

        private fun detik(n: Float) = dwi("${n.toInt() + 1} dtk", "${n.toInt() + 1} s")

        /** Ajukan damai kepada kerajaan [n], atau setujui tawarannya; ditanyakan dulu bila itu mengakhiri permainan. */
        fun damai(layar: Activity, permainan: Permainan, suruh: Penyuruh, n: Int) {
            if (!permainan.damaiMengakhiri(n)) { suruh.damai(n); return }
            val nama = permainan.kerajaanDari(n).nama
            val tanya = Panel(layar, dwi("Berdamai dengan $nama?", "Make peace with $nama?"))
            tanya.isi.addView(tanya.teks(dwi("Sesudah itu tidak ada lagi yang bermusuhan: permainan selesai, dan semua yang masih berdiri menang bersama.", "After that nobody is at war anymore: the game ends, and everyone still standing wins together."), 13.5f))
            tanya.tombol(if (permainan.tawaranDamai(n, permainan.sudut) > 0f) dwi("Terima damai", "Accept peace") else dwi("Ajukan damai", "Offer peace"), utama = true) { tanya.tutup(); suruh.damai(n) }
            tanya.tombol(dwi("Belum", "Not yet")) { tanya.tutup() }
            tanya.tampil()
        }
    }
}
