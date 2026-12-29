package id.aon.game

import android.app.Activity
import android.graphics.Color
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import id.aon.inti.Tim
import id.aon.inti.dwi

/** Warna dan tombol tim, sama di semua layar. */
object RupaTim {
    /** Tim A, B, C, dan seterusnya; sengaja lebih pekat daripada warna kerajaan. */
    private val WARNA = intArrayOf(
        Color.rgb(38, 92, 160), Color.rgb(164, 46, 38), Color.rgb(40, 122, 66), Color.rgb(156, 94, 14),
        Color.rgb(112, 58, 150), Color.rgb(16, 118, 126), Color.rgb(160, 54, 108), Color.rgb(92, 84, 72),
    )

    fun warna(tim: Int) = if (tim <= Tim.NETRAL) Gaya.TOMBOL else WARNA[(tim - 1) % WARNA.size]

    /** "Tim A" berlatar warnanya. */
    fun cap(alat: Perabot, tim: Int) = alat.cap(Tim.nama(tim), warna(tim))

    /** Ganti isi [tanda] buatan [cap] menjadi [tim]. */
    fun tandai(alat: Perabot, tanda: TextView, tim: Int) {
        if (tanda.text.toString() != Tim.nama(tim)) alat.isiCap(tanda, Tim.nama(tim), warna(tim))
    }

    /** Tombol kecil di sebuah baris: huruf timnya, atau "Netral". */
    fun tombol(alat: Perabot, baris: LinearLayout, nama: String, tim: Int, lebar: Int = 52, aksi: () -> Unit) =
        alat.kecil(baris, if (tim == Tim.NETRAL) dwi("Netral", "Neutral") else Tim.nama(tim), lebar, aksi = aksi).apply {
            if (tim != Tim.NETRAL) alat.warnai(this, warna(tim))
            contentDescription = dwi("Tim $nama: ${Tim.nama(tim)}", "$nama's team: ${Tim.nama(tim)}")
        }

    /** Dialog memilih tim kerajaan [nama]. */
    fun pilih(layar: Activity, nama: String, kini: Int, aksi: (Int) -> Unit) {
        val panel = Panel(layar, dwi("Tim $nama", "$nama's team"))
        panel.isi.addView(panel.teks(dwi("Yang setim tidak saling menyerang, saling membukakan gerbang, berbagi pandangan, dan menang bersama. Yang netral melawan semuanya.", "Teammates do not attack each other, open their gates to each other, share their view, and win together. Neutral kingdoms are against everyone."), 13f, Gaya.REDUP))
        fun aturKe(tim: Int) { panel.tutup(); if (tim != kini) aksi(tim) }
        panel.tombol(dwi("Netral", "Neutral"), utama = kini == Tim.NETRAL) { aturKe(Tim.NETRAL) }
        for (deret in (1..Tim.BANYAK).chunked(4)) {
            val baris = LinearLayout(layar)
            panel.isi.addView(baris, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            for ((i, t) in deret.withIndex()) panel.tombol(Tim.nama(t) + if (t == kini) " ✓" else "", wadah = baris) { aturKe(t) }.apply {
                panel.warnai(this, warna(t), if (t == kini) Gaya.TALI else Gaya.BINGKAI)
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(0, panel.px(46), 1f).apply { topMargin = panel.px(8); if (i > 0) marginStart = panel.px(6) }
            }
        }
        panel.tampil()
    }

    val ARTI get() = dwi("Yang setim tidak saling menyerang, berbagi pandangan, dan menang bersama.", "Teammates do not attack each other, share their view, and win together.")
}
