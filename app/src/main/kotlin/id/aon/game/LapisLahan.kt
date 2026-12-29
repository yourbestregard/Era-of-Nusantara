package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.os.SystemClock
import id.aon.inti.Bangunan
import id.aon.inti.JenisBangunan
import id.aon.inti.KameraIso
import id.aon.inti.LahanBangun
import id.aon.inti.Pandangan
import id.aon.inti.Permainan

/**
 * Hijau dan merah di seluruh tempat yang boleh dibangun selama pemain memilih letak: hijau bisa menjadi tengah
 * bangunan, merah tidak. Digambar di tanah, di bawah semua yang berdiri. Yang dihitung hanya petak di layar dan
 * sedikit di sekelilingnya, jadi sama ringannya untuk kota kecil, kota besar, dan seluruh peta.
 */
internal class LapisLahan(private val permainan: Permainan, private val dp: Float) {
    private var lahan: LahanBangun? = null
    private var pandangan: Pandangan? = null
    private var hijau = FloatArray(0)
    private var merah = FloatArray(0)
    /** Garis antar petak, dalam petak dari sudut [lahan]: x0, y0, x1, y1 berurutan. */
    private var garis = FloatArray(0)
    private var garisLayar = FloatArray(0)
    private var kunci = emptyList<Any?>()
    private var saat = 0L
    private val matriks = Matrix()
    private val isiMatriks = FloatArray(9)
    // Tanpa penghalusan: persegi yang bersebelahan harus rapat tanpa garis di antaranya.
    private val catPetak = Paint().apply { isAntiAlias = false }
    private val catGaris = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(60, 20, 26, 10) }

    /** Dihitung ulang bila yang dibangun atau yang tampak berganti, dan berkala karena isi kotanya berubah. */
    private fun perbarui(jenis: JenisBangunan, pindahan: Bangunan?, kamera: KameraIso) {
        val jam = SystemClock.uptimeMillis()
        val kini = listOf(permainan.sudut, jenis, pindahan, permainan.capKawasan)
        if (kini == kunci && jam - saat < SELANG && pandangan?.memuat(kamera.pandangan(1)) == true) return
        kunci = kini
        saat = jam
        val tampak = kamera.pandangan(LEBIH)
        pandangan = tampak
        val l = permainan.lahanBangun(jenis, pindahan, tampak)
        lahan = l
        hijau = l.persegi(LahanBangun.BISA)
        merah = l.persegi(LahanBangun.TIDAK)
        susunGaris(l)
    }

    /** Ruas garis yang bersambung digabung, supaya yang digambar sedikit. */
    private fun susunGaris(l: LahanBangun) {
        val hasil = ArrayList<Float>()
        fun ada(x: Int, y: Int) = l.di(l.x + x, l.y + y) != LahanBangun.LUAR
        fun ruas(x0: Int, y0: Int, x1: Int, y1: Int) { hasil.add(x0 + 0f); hasil.add(y0 + 0f); hasil.add(x1 + 0f); hasil.add(y1 + 0f) }
        for (y in 0..l.tinggi) {
            var mulai = -1
            for (x in 0..l.lebar) {
                val perlu = x < l.lebar && (ada(x, y) || ada(x, y - 1))
                if (perlu && mulai < 0) mulai = x
                if (!perlu && mulai >= 0) { ruas(mulai, y, x, y); mulai = -1 }
            }
        }
        for (x in 0..l.lebar) {
            var mulai = -1
            for (y in 0..l.tinggi) {
                val perlu = y < l.tinggi && (ada(x, y) || ada(x - 1, y))
                if (perlu && mulai < 0) mulai = y
                if (!perlu && mulai >= 0) { ruas(x, mulai, x, y); mulai = -1 }
            }
        }
        garis = hasil.toFloatArray()
        if (garisLayar.size != garis.size) garisLayar = FloatArray(garis.size)
    }

    fun gambar(c: Canvas, kamera: KameraIso, jenis: JenisBangunan, pindahan: Bangunan?) {
        perbarui(jenis, pindahan, kamera)
        val l = lahan?.takeIf { it.lebar > 0 } ?: return
        val s = kamera.skala
        val x = l.x.toFloat()
        val y = l.y.toFloat()
        // Petak ke arah x turun ke kanan, petak ke arah y turun ke kiri.
        isiMatriks[0] = s; isiMatriks[1] = -s; isiMatriks[2] = kamera.keLayarX(x, y)
        isiMatriks[3] = s / 2; isiMatriks[4] = s / 2; isiMatriks[5] = kamera.keLayarY(x, y)
        isiMatriks[6] = 0f; isiMatriks[7] = 0f; isiMatriks[8] = 1f
        matriks.setValues(isiMatriks)
        c.save()
        c.concat(matriks)
        // Malam menggelapkan tanahnya, jadi warnanya dipekatkan supaya tetap terbaca.
        val malam = (permainan.gelap * PEKAT_MALAM).toInt()
        catPetak.color = HIJAU
        catPetak.alpha = Color.alpha(HIJAU) + malam
        for (i in hijau.indices step 4) c.drawRect(hijau[i], hijau[i + 1], hijau[i + 2], hijau[i + 3], catPetak)
        catPetak.color = MERAH
        catPetak.alpha = Color.alpha(MERAH) + malam
        for (i in merah.indices step 4) c.drawRect(merah[i], merah[i + 1], merah[i + 2], merah[i + 3], catPetak)
        c.restore()
        matriks.mapPoints(garisLayar, garis)
        catGaris.strokeWidth = dp
        c.drawLines(garisLayar, catGaris)
    }

    private companion object {
        val HIJAU = Color.argb(120, 80, 235, 80)
        val MERAH = Color.argb(128, 232, 40, 62)
        const val PEKAT_MALAM = 70
        /** Milidetik antara dua hitungan. */
        const val SELANG = 300L
        /** Petak di luar layar yang ikut dihitung, supaya menggeser peta tidak menghitung ulang tiap bingkai. */
        const val LEBIH = 5
    }
}
