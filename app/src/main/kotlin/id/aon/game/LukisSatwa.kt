package id.aon.game

import android.os.SystemClock
import id.aon.inti.JenisUnit
import id.aon.inti.Jenazah
import id.aon.inti.Permainan
import id.aon.inti.Peta
import id.aon.inti.Rimba
import id.aon.inti.Satwa

/** Gambar rusa, harimau, dan bangkai rusa menurut yang sedang dilakukannya; dibuat oleh tools/gambar_satwa.py. */
internal class LukisSatwa(private val permainan: Permainan, private val gambar: Gambar) {
    private inner class Gerak(nama: String, lain: String, banyakLain: Int) {
        val diam = Array(8) { gambar["${nama}_diam_$it"] }
        val jalan = deret("${nama}_jalan", 8)
        val lari = deret("${nama}_lari", 6)
        /** Merumput, atau menerkam: bingkai 0 = cakarnya mengenai. */
        val lain = deret("${nama}_$lain", banyakLain)
    }

    private fun deret(nama: String, bingkai: Int) = Array(bingkai) { f -> Array(8) { a -> gambar["${nama}_${f}_$a"] } }

    private val rusa by lazy { List(2) { Gerak("rusa_$it", "makan", 4) } }
    private val harimau by lazy { Gerak("harimau", "terkam", 8) }
    private val rebah by lazy { deret("harimau_rebah", 4) }
    private val bangkai by lazy { List(2) { i -> List(4) { gambar["bangkai_${i}_$it"] } } }

    fun rupa(h: Satwa): Gambar.Sprite {
        val w = h.badan
        val buas = w.jenis == JenisUnit.HARIMAU
        // Seekor jantan bertanduk di tiap beberapa ekor.
        val g = if (buas) harimau else rusa[if (w.id % 3 == 0) 0 else 1]
        val jam = SystemClock.uptimeMillis()
        val deret = when {
            buas && w.menyerang -> return g.lain[(w.faseSerang * 8).toInt().coerceIn(0, 7)][w.arah]
            h.berlari -> g.lari[(w.tempuh * 5f).toInt() % 6]
            w.berjalan -> g.jalan[(w.tempuh * 13f).toInt() % 8]
            // Lebih sering menunduk merumput daripada menengok.
            !buas && (jam / 2600 + w.id * 7) % 3 != 0L -> g.lain[(jam / 330 + w.id).toInt() and 3]
            else -> g.diam
        }
        return deret[w.arah]
    }

    /** Rusa buruan di petak (x, y): utuh, lalu tinggal kerangka sesudah sebagian besar dagingnya diangkut. */
    fun bangkai(x: Int, y: Int) =
        bangkai[if (permainan.peta.sisaDi(x, y) * 5 > Rimba.DAGING * 2) 0 else 1][Peta.acak(x, y) and 3]

    fun roboh(j: Jenazah, bingkai: Int) = rebah[bingkai.coerceIn(0, 3)][j.arah]
}
