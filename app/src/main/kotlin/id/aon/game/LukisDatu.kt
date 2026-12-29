package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import id.aon.inti.Warga
import kotlin.math.cos
import kotlin.math.sin

/** Datu di peta: pembawa payung kebesaran yang mengiringinya, dan mahkota di atas kepalanya. */
class LukisDatu(
    private val gambar: Gambar, private val lukis: Lukis, private val dp: Float,
    private val rupa: List<RupaKerajaan>, private val sprite: (Canvas, Gambar.Sprite, Float, Float, Float) -> Unit,
) {
    /** Datu [d] bergambar [s], dengan pembawa payung selangkah di belakangnya. */
    fun gambar(c: Canvas, d: Warga, s: Gambar.Sprite, zoom: Float) {
        val sudut = d.arah * (Math.PI / 4).toFloat()
        val x = d.x - JAUH * cos(sudut)
        val y = d.y - JAUH * sin(sudut)
        val langkah = if (d.berjalan) 1 + (d.tempuh * Postur.ORANG.langkah).toInt() % 8 else 0
        val pembawa = gambar.rupa(rupa[d.pihak]).pegawai[langkah][d.arah]
        fun iringan() = sprite(c, pembawa, x, y, zoom)
        fun payung() = sprite(c, gambar["payung_${rupa[d.pihak].kode}"], (x + d.x) / 2, (y + d.y) / 2, zoom)
        // Yang lebih jauh dari pemain digambar lebih dulu; payungnya di antara keduanya.
        if (x + y < d.x + d.y) { iringan(); payung(); sprite(c, s, d.x, d.y, zoom) }
        else { sprite(c, s, d.x, d.y, zoom); payung(); iringan() }
    }

    /** Mahkota kecil berpusat di (x, y), supaya datu mudah ditemukan di tengah keramaian. */
    fun mahkota(c: Canvas, x: Float, y: Float, setengah: Float, warna: Int = EMAS) {
        val cat = lukis.cat
        for ((tebal, isi) in listOf(1.5f * dp to Color.argb(200, 0, 0, 0), 0f to warna)) {
            cat.color = isi
            val s = setengah + tebal
            c.drawRect(x - s, y + setengah * 0.35f - tebal, x + s, y + setengah * 0.8f + tebal, cat)
            for (i in -1..1) lukis.segitiga(c, x + i * setengah * 0.66f - setengah * 0.36f - tebal, y + setengah * 0.4f, x + i * setengah * 0.8f,
                y - setengah * (if (i == 0) 0.95f else 0.6f) - tebal, x + i * setengah * 0.66f + setengah * 0.36f + tebal, y + setengah * 0.4f)
        }
    }

    companion object {
        /** Jarak pembawa payung di belakang datunya, dalam petak. */
        const val JAUH = 0.42f
        val EMAS = Color.rgb(233, 196, 106)
    }
}
