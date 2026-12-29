package id.aon.game

import android.app.Activity
import android.graphics.Color
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import id.aon.inti.Tim

/** Warna dan tombol tim, sama di semua layar. */
object RupaTim {
    /** Tim A, B, C, dan seterusnya; sengaja lebih pekat daripada warna kerajaan. */
    private val WARNA = intArrayOf(
        Color.rgb(38, 92, 160), Color.rgb(164, 46, 38), Color.rgb(40, 122, 66), Color.rgb(176, 110, 16),
        Color.rgb(112, 58, 150), Color.rgb(16, 118, 126), Color.rgb(160, 54, 108), Color.rgb(92, 84, 72),
    )

    fun warna(tim: Int) = if (tim <= Tim.NETRAL) Gaya.TOMBOL else WARNA[(tim - 1) % WARNA.size]

    /** "Tim A" berlatar warnanya. */
    fun cap(alat: Perabot, tim: Int) = alat.cap(Tim.nama(tim), warna(tim))

    /** Ganti isi [tanda] buatan [cap] menjadi [tim]. */
    fun tandai(alat: Perabot, tanda: TextView, tim: Int) {
        if (tanda.text.toString() == Tim.nama(tim)) return
        tanda.text = Tim.nama(tim)
        tanda.background = alat.latar(warna(tim), 9, Color.TRANSPARENT)
    }

    /** Tombol kecil di sebuah baris: huruf timnya, atau "Netral". */
    fun tombol(alat: Perabot, baris: LinearLayout, nama: String, tim: Int, lebar: Int = 52, aksi: () -> Unit) =
        alat.kecil(baris, if (tim == Tim.NETRAL) "Netral" else Tim.nama(tim), lebar, aksi = aksi).apply {
            if (tim != Tim.NETRAL) background = alat.latar(warna(tim), 9, Gaya.EMAS)
            contentDescription = "Tim $nama: ${Tim.nama(tim)}"
        }

    /** Dialog memilih tim kerajaan [nama]. */
    fun pilih(layar: Activity, nama: String, kini: Int, aksi: (Int) -> Unit) {
        val panel = Panel(layar, "Tim $nama")
        panel.isi.addView(panel.teks("Yang setim tidak saling menyerang, saling membukakan gerbang, berbagi pandangan, dan menang bersama. Yang netral melawan semuanya.", 13f, Gaya.REDUP))
        fun aturKe(tim: Int) { panel.tutup(); if (tim != kini) aksi(tim) }
        panel.tombol("Netral", utama = kini == Tim.NETRAL) { aturKe(Tim.NETRAL) }
        for (deret in (1..Tim.BANYAK).chunked(4)) {
            val baris = LinearLayout(layar)
            panel.isi.addView(baris, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
            for ((i, t) in deret.withIndex()) panel.tombol(Tim.nama(t) + if (t == kini) " ✓" else "", wadah = baris) { aturKe(t) }.apply {
                background = panel.latar(warna(t), 9, if (t == kini) Gaya.EMAS else Gaya.BINGKAI)
                setPadding(0, 0, 0, 0)
                layoutParams = LinearLayout.LayoutParams(0, panel.px(46), 1f).apply { topMargin = panel.px(8); if (i > 0) marginStart = panel.px(6) }
            }
        }
        panel.tampil()
    }

    const val ARTI = "Yang setim tidak saling menyerang, berbagi pandangan, dan menang bersama."
}
