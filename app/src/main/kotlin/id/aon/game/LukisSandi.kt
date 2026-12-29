package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import id.aon.inti.Bangunan
import id.aon.inti.JenisUnit
import id.aon.inti.KameraIso
import id.aon.inti.Permainan
import id.aon.inti.Siasat
import id.aon.inti.Sumber
import id.aon.inti.Warga
import id.aon.inti.curiga
import id.aon.inti.diintip
import id.aon.inti.dwi
import id.aon.inti.hampirBebas
import id.aon.inti.stokMilik
import id.aon.inti.tampak
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/** Tanda telik sandi, cahaya mantra dukun, orang yang sedang dibebaskan tabib, dan kabar hasil mengintip. */
internal class LukisSandi(
    private val permainan: Permainan, private val kamera: KameraIso, private val lukis: Lukis, private val hud: Hud, private val dp: Float,
) {
    private val cahaya = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND; strokeJoin = Paint.Join.ROUND }
    private val jejak = Path()
    private val kotak = RectF()

    // ---------- telik sandi ----------

    /** Tudung kosong berpusat di (x, y), sengaja tanpa wajah: kelabu selagi menyamar, merah bertanda seru bila terbongkar. Lingkarannya terisi selagi ia dicurigai. */
    fun tudung(c: Canvas, w: Warga, x: Float, y: Float, milik: Boolean, jam: Long) {
        val s = 6.5f * dp
        val terbongkar = w.terbongkar
        val cat = lukis.cat
        cat.color = Color.argb(210, 0, 0, 0)
        kain(c, x, y, s * 1.18f)
        cat.color = if (terbongkar) Color.rgb(226, 70, 52) else if (milik) Color.rgb(206, 198, 226) else Color.rgb(178, 164, 140)
        kain(c, x, y, s)
        cat.color = Color.rgb(30, 24, 38)
        lubang(c, x, y, s)
        val curiga = permainan.curiga(w)
        if (milik && curiga > 0f && !terbongkar) {
            cahaya.strokeWidth = 2 * dp
            cahaya.color = Color.rgb(255, 170, 50)
            kotak.set(x - s * 1.6f, y - s * 1.6f, x + s * 1.6f, y + s * 1.6f)
            c.drawArc(kotak, -90f, 360f * curiga, false, cahaya)
        }
        if (terbongkar && jam % 700 < 480) hud.tulis(c, "!", x, y - s * 1.5f, 15f, Color.rgb(255, 120, 90), tebal = true)
    }

    /** Kain tudung: runcing di puncak, menyempit di leher, melebar di bahu. */
    private fun kain(c: Canvas, x: Float, y: Float, s: Float) {
        jejak.rewind()
        for (k in intArrayOf(1, -1)) {
            jejak.moveTo(x, y - s * 1.35f)
            jejak.cubicTo(x + k * s * 0.75f, y - s * 1.15f, x + k * s, y - s * 0.45f, x + k * s * 0.72f, y + s * 0.2f)
            jejak.cubicTo(x + k * s * 0.95f, y + s * 0.32f, x + k * s * 1.15f, y + s * 0.45f, x + k * s * 1.2f, y + s * 0.75f)
            jejak.lineTo(x, y + s * 0.75f)
            jejak.close()
        }
        c.drawPath(jejak, lukis.cat)
    }

    /** Bukaan tudung yang gelap, beserta belahan jubah di bawahnya. */
    private fun lubang(c: Canvas, x: Float, y: Float, s: Float) {
        jejak.rewind()
        for (k in intArrayOf(1, -1)) {
            jejak.moveTo(x, y - s * 0.98f)
            jejak.cubicTo(x + k * s * 0.5f, y - s * 0.85f, x + k * s * 0.68f, y - s * 0.3f, x + k * s * 0.42f, y + s * 0.12f)
            jejak.cubicTo(x + k * s * 0.3f, y + s * 0.3f, x + k * s * 0.12f, y + s * 0.38f, x, y + s * 0.4f)
            jejak.close()
        }
        c.drawPath(jejak, lukis.cat)
        c.drawRect(x - s * 0.06f, y + s * 0.38f, x + s * 0.06f, y + s * 0.75f, lukis.cat)
    }

    /** Tulisan di atas bangunan [b] yang sedang dikacaukan. */
    fun kacau(b: Bangunan) = dwi("Dikacaukan ${b.kacau.toInt() + 1} dtk", "Sabotaged ${b.kacau.toInt() + 1} s")

    /** Persediaan dan kekuatan kerajaan yang sedang diintip, di kiri atas; mengembalikan letak bawahnya. */
    fun intipan(c: Canvas, kiri: Float, kanan: Float, atas: Float): Float {
        var y = atas
        for ((n, sisa) in permainan.diintip()) {
            val orang = permainan.warga(n)
            val baris = listOf(
                Sumber.values().joinToString(" · ") { "${it.nama} ${permainan.stokMilik(n, it)}" },
                dwi("Pasukan ${orang.count { it.tempur && !it.pegawai }} · warga ${orang.count { it.jenis == JenisUnit.WARGA && !it.pegawai }}", "Troops ${orang.count { it.tempur && !it.pegawai }} · villagers ${orang.count { it.jenis == JenisUnit.WARGA && !it.pegawai }}"),
            )
            kotak.set(kiri, y, minOf(kanan, kiri + 270 * dp), y + 56 * dp)
            Gaya.panel(c, lukis.cat, kotak, dp, bingkai = UNGU)
            val lebar = kotak.width() - 12 * dp
            hud.tulis(c, dwi("Mengintip ${permainan.kerajaanDari(n).nama} · ${sisa.toInt() + 1} dtk", "Spying on ${permainan.kerajaanDari(n).nama} · ${sisa.toInt() + 1} s"), kotak.centerX(), y + 17 * dp, 12.5f, UNGU, tebal = true, lebar = lebar)
            for ((i, isi) in baris.withIndex()) hud.tulis(c, isi, kotak.centerX(), y + (33 + 15 * i) * dp, 10.5f, Gaya.TEKS, lebar = lebar)
            y = kotak.bottom + 6 * dp
        }
        return y
    }

    // ---------- dukun ----------

    /** Cahaya dari tongkat tiap dukun ke orang yang dikendalikannya, dan yang masih samar ke orang yang sedang dimantrainya. */
    fun mantra(c: Canvas, terlihat: (Float, Float) -> Boolean, jam: Long) {
        for (n in 0 until permainan.banyakPihak) for (d in permainan.warga(n)) {
            if (d.jenis != JenisUnit.DUKUN || d.nyawa <= 0) continue
            d.kendalian?.let { if (terlihat(it.x, it.y) || terlihat(d.x, d.y)) pancar(c, d, it, 1f, jam) }
            val o = d.incaran?.takeIf { d.menyerang && it.nyawa > 0 } ?: continue
            if (!permainan.tampak(d) && !permainan.tampak(o) || !terlihat(o.x, o.y) && !terlihat(d.x, d.y)) continue
            val maju = (d.lamaSerang / d.jedaSerang).coerceIn(0f, 1f)
            pancar(c, d, o, 0.2f + 0.45f * maju, jam)
            // Lingkaran di kaki sasarannya penuh begitu mantranya selesai.
            val r = kamera.skala * Postur.dari(o.jenis).lebar * 1.25f
            val x = kamera.keLayarX(o.x, o.y)
            val y = kamera.keLayarY(o.x, o.y)
            kotak.set(x - r, y - r * 0.5f, x + r, y + r * 0.5f)
            cahaya.strokeWidth = 2.5f * dp
            cahaya.color = Color.argb(230, 120, 240, 170)
            c.drawArc(kotak, -90f, 360f * maju, false, cahaya)
        }
    }

    /** Lingkaran keemasan di kaki orang yang sedang dibebaskan tabibnya; penuh begitu ia lepas dari dukunnya. */
    fun dibebaskan(c: Canvas, terlihat: (Float, Float) -> Boolean) {
        for (n in 0 until permainan.banyakPihak) for (w in permainan.warga(n)) {
            val maju = permainan.hampirBebas(w)
            if (maju <= 0f || w.nyawa <= 0 || !permainan.tampak(w) || !terlihat(w.x, w.y)) continue
            val r = kamera.skala * Postur.dari(w.jenis).lebar * 1.4f
            val x = kamera.keLayarX(w.x, w.y)
            val y = kamera.keLayarY(w.x, w.y)
            kotak.set(x - r, y - r * 0.5f, x + r, y + r * 0.5f)
            cahaya.strokeWidth = 3f * dp
            cahaya.color = Color.argb(110, 60, 44, 16)
            c.drawOval(kotak, cahaya)
            cahaya.color = Color.rgb(255, 226, 128)
            c.drawArc(kotak, -90f, 360f * maju, false, cahaya)
        }
    }

    private fun pancar(c: Canvas, d: Warga, o: Warga, pekat: Float, jam: Long) {
        val sk = kamera.skala
        // Puncak tongkatnya ada di tangan kanan.
        val sudut = d.arah * (Math.PI / 4).toFloat()
        val tx = d.x + 0.11f * cos(sudut) + 0.15f * sin(sudut)
        val ty = d.y + 0.11f * sin(sudut) - 0.15f * cos(sudut)
        val x0 = kamera.keLayarX(tx, ty)
        val y0 = kamera.keLayarY(tx, ty) - sk * PUNCAK
        val x1 = kamera.keLayarX(o.x, o.y)
        val y1 = kamera.keLayarY(o.x, o.y) - sk * Postur.dari(o.jenis).tinggi * 0.6f
        val jauh = hypot(x1 - x0, y1 - y0).coerceAtLeast(1f)
        val nx = -(y1 - y0) / jauh
        val ny = (x1 - x0) / jauh
        val waktu = jam % 100_000 / 1000f
        fun ombak(f: Float) = sin(f * jauh / (sk * 0.55f) - waktu * 7f) * sk * 0.07f * sin(Math.PI.toFloat() * f)
        jejak.rewind()
        val ruas = (jauh / (5 * dp)).toInt().coerceIn(8, 48)
        for (i in 0..ruas) {
            val f = i / ruas.toFloat()
            val g = ombak(f)
            val x = x0 + (x1 - x0) * f + nx * g
            val y = y0 + (y1 - y0) * f + ny * g
            if (i == 0) jejak.moveTo(x, y) else jejak.lineTo(x, y)
        }
        for ((tebal, warna) in listOf(6f to Color.argb((70 * pekat).toInt(), 90, 230, 150), 1.8f to Color.argb((220 * pekat).toInt(), 176, 255, 208))) {
            cahaya.strokeWidth = maxOf(tebal * dp * 0.6f, sk * 0.02f * tebal)
            cahaya.color = warna
            c.drawPath(jejak, cahaya)
        }
        lukis.cat.color = Color.argb((235 * pekat).toInt(), 232, 255, 236)
        for (k in 0 until 3) {
            val f = (waktu * 0.8f + k / 3f) % 1f
            c.drawCircle(x0 + (x1 - x0) * f + nx * ombak(f), y0 + (y1 - y0) * f + ny * ombak(f), maxOf(2 * dp, sk * 0.045f), lukis.cat)
        }
    }

    /** Percik hijau yang berputar di atas kepala orang yang sedang dikendalikan dukun. */
    fun terkendali(c: Canvas, w: Warga, x: Float, y: Float, jam: Long) {
        for (k in 0 until 4) {
            val a = jam % 100_000 / 260f + k * Math.PI.toFloat() / 2 + w.id
            val depan = sin(a) > 0
            lukis.cat.color = Color.argb(if (depan) 245 else 130, 130, 246, 170)
            c.drawCircle(x + 9 * dp * cos(a), y + 3.5f * dp * sin(a), (if (depan) 2.4f else 1.7f) * dp, lukis.cat)
        }
    }

    companion object {
        /** Tinggi puncak tongkat dukun saat diangkat, dalam setengah lebar petak. */
        private const val PUNCAK = 1.02f
        val UNGU = Color.rgb(96, 52, 140)

        /** Yang akan terjadi bila telik sandi menyusup, untuk tulisan sesudah diperintah. */
        fun tujuan(s: Siasat) = when (s) {
            Siasat.CURI -> dwi("mencuri emas", "steal gold")
            Siasat.KACAU -> dwi("mengacaukannya", "sabotage it")
            Siasat.INTIP -> dwi("mengintip kerajaannya", "spy on the kingdom")
        }
    }
}
