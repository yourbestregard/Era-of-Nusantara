package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.ColorFilter
import android.graphics.LightingColorFilter
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import id.aon.inti.JenisTuah
import id.aon.inti.KameraIso
import id.aon.inti.Medan
import id.aon.inti.Permainan
import id.aon.inti.Peta
import id.aon.inti.Tuah
import id.aon.inti.TuahAktif
import id.aon.inti.dwi
import id.aon.inti.lamaMain
import id.aon.inti.sisaTuah
import id.aon.inti.terlihat
import id.aon.inti.tuah
import id.aon.inti.tuahAktif
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

/**
 * Tuah candi di medan: aba-aba dan capnya di tanah, kawanan yang menerjang, kabut kutukan, kubah pelindung,
 * percik pemulihan, dan badai. Capnya lambang tuah kerajaannya, dan warnanya pun lain di tiap kerajaan.
 * Geraknya mengikuti umur tuahnya, jadi ikut berhenti saat permainan dijeda.
 */
internal class LukisTuah(private val permainan: Permainan, private val kamera: KameraIso, private val gambar: Gambar, private val lukis: Lukis, private val hud: Hud, private val dp: Float) {
    private val garis = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.STROKE; strokeCap = Paint.Cap.ROUND }
    private val isi = Paint(Paint.ANTI_ALIAS_FLAG)
    /** Gumpalan bulat yang memudar ke tepinya; diwarnai lewat [saring]. */
    private val gumpal = Paint(Paint.ANTI_ALIAS_FLAG).apply { shader = RadialGradient(0f, 0f, 1f, Color.WHITE, 0x00FFFFFF, Shader.TileMode.CLAMP) }
    private val catCap = Paint(Paint.FILTER_BITMAP_FLAG)
    private val saringan = HashMap<Int, ColorFilter>()
    private val jejak = Path()
    private val ruang = RectF()

    private class Rupa(val warna: Int, val terang: Int)

    private fun rupa(pihak: Int) = RUPA[permainan.kerajaanDari(pihak).kode] ?: BIASA

    /** Hanya tuah sendiri dan yang tempatnya sedang terlihat; kawanan juga tampak di tempat yang dilewatinya. */
    private fun tampak(t: TuahAktif): Boolean {
        val jauh = (if (t.jenis == JenisTuah.AMUK) JenisTuah.PANJANG / 2 else t.jenis.jari) * kamera.skala * AKAR2 + 2 * kamera.skala
        val px = kamera.keLayarX(t.x, t.y)
        val py = kamera.keLayarY(t.x, t.y)
        if (px < -jauh || px > lebarLayar + jauh || py < -jauh || py > tinggiLayar + jauh) return false
        if (t.pihak == permainan.sudut || permainan.terlihat(t.x, t.y)) return true
        val m = t.muka - JenisTuah.PANJANG / 2
        return t.jenis == JenisTuah.AMUK && t.bekerja && permainan.terlihat(t.x + t.ux * m, t.y + t.uy * m)
    }
    private var lebarLayar = 0
    private var tinggiLayar = 0

    // ---- Di tanah ----

    /** Cap, lingkaran, dan jalur di tanah; digambar sebelum yang berdiri. */
    fun tanah(c: Canvas) {
        lebarLayar = c.width
        tinggiLayar = c.height
        for (t in permainan.tuahAktif) if (tampak(t)) daerah(c, t, rupa(t.pihak), 1f)
    }

    /** Daerah tuah yang sedang diarahkan, di tanah; merah bila tidak boleh di situ. */
    fun rancangan(c: Canvas, t: TuahAktif, sah: Boolean, jam: Long) {
        val r = if (sah) rupa(t.pihak) else TERLARANG
        if (t.jenis == JenisTuah.AMUK) jalur(c, t, r, (jam % 1600) / 1600f, -1f, 1f)
        else lingkaran(c, t, r, (jam % 60000) / 1000f, denyutBidik(jam), 0.85f)
    }

    /** Batas rancangan yang sama, digambar lagi di atas semuanya supaya tetap terbaca di hutan dan di malam hari. */
    fun batasRancangan(c: Canvas, t: TuahAktif, sah: Boolean, jam: Long) {
        garis.strokeWidth = 2 * dp
        garis.color = tembus((if (sah) rupa(t.pihak) else TERLARANG).terang, denyutBidik(jam))
        if (t.jenis == JenisTuah.AMUK) {
            pita(c, t, 0f, JenisTuah.PANJANG, t.jenis.jari)
            c.drawPath(jejak, garis)
        } else {
            oval(t.x, t.y, t.jenis.jari)
            c.drawOval(ruang, garis)
        }
    }

    private fun denyutBidik(jam: Long) = 0.75f + 0.25f * sin(jam % 60000 / 220f)

    private fun daerah(c: Canvas, t: TuahAktif, r: Rupa, kuat: Float) {
        val pudar = kuat * minOf(1f, (t.jenis.lama - t.umur) / 1.5f)
        if (t.jenis == JenisTuah.AMUK) {
            jalur(c, t, r, (t.umur + Tuah.ABA_ABA) / 0.8f % 1f, if (t.bekerja) t.muka else -1f, pudar)
            return
        }
        val waktu = t.umur + Tuah.ABA_ABA
        if (t.bekerja) {
            when (t.jenis) {
                JenisTuah.PEMULIHAN -> riakAir(c, t, r, pudar)
                JenisTuah.BADAI -> pusaran(c, t, r, pudar)
                else -> {}
            }
            lingkaran(c, t, r, waktu, 0.8f, pudar * 0.62f)
            return
        }
        // Aba-aba: lingkaran kedua mengecil sampai bertemu dengan batas daerahnya.
        val sisa = -t.umur / Tuah.ABA_ABA
        lingkaran(c, t, r, waktu, 0.6f + 0.4f * sin(t.umur * 11f), 1f)
        oval(t.x, t.y, t.jenis.jari * (1f + 0.55f * sisa))
        garis.strokeWidth = 2.5f * dp
        garis.color = tembus(r.terang, 0.35f + 0.55f * (1 - sisa))
        c.drawOval(ruang, garis)
    }

    /** Batas daerah bundar dengan cap di tengahnya dan ruas-ruas yang berputar di tepinya. */
    private fun lingkaran(c: Canvas, t: TuahAktif, r: Rupa, waktu: Float, denyut: Float, kuat: Float) {
        val jari = t.jenis.jari
        gumpalan(c, kamera.keLayarX(t.x, t.y), kamera.keLayarY(t.x, t.y), jari * 1.12f * kamera.skala * AKAR2, jari * 0.56f * kamera.skala * AKAR2, r.warna, 0.62f * kuat)
        cap(c, t, 0.3f * jari, 0.75f * kuat)
        oval(t.x, t.y, jari)
        garis.strokeWidth = 5 * dp
        garis.color = tembus(r.warna, 0.35f * kuat)
        c.drawOval(ruang, garis)
        garis.strokeWidth = 2 * dp
        garis.color = tembus(r.terang, denyut * kuat)
        c.drawOval(ruang, garis)
        garis.color = tembus(r.terang, 0.6f * kuat)
        val putar = waktu * 0.16f
        for (i in 0 until RUAS) {
            val a = putar + i * PUTARAN / RUAS
            val dalam = if (i % 3 == 0) 0.8f else 0.88f
            c.drawLine(titikX(t, jari * 0.94f, a), titikY(t, jari * 0.94f, a), titikX(t, jari * dalam, a + 0.03f), titikY(t, jari * dalam, a + 0.03f), garis)
        }
    }

    private fun titikX(t: TuahAktif, jari: Float, sudut: Float) = kamera.keLayarX(t.x, t.y) + cos(sudut) * jari * kamera.skala * AKAR2
    private fun titikY(t: TuahAktif, jari: Float, sudut: Float) = kamera.keLayarY(t.x, t.y) + sin(sudut) * jari * kamera.skala * AKAR2 / 2

    /** Lambang tuahnya, rebah di tanah. */
    private fun cap(c: Canvas, t: TuahAktif, jari: Float, kuat: Float) {
        val b = gambar["tuah_${permainan.kerajaanDari(t.pihak).kode}"].bitmap
        oval(t.x, t.y, jari)
        catCap.alpha = (255 * kuat).toInt().coerceIn(0, 255)
        c.drawBitmap(b, null, ruang, catCap)
    }

    /**
     * Jalur kawanan dengan tanda panah yang bergerak ke arah larinya. [muka] = letak kawanannya; kurang
     * dari nol = belum datang. Di belakangnya tertinggal tanah yang terinjak.
     */
    private fun jalur(c: Canvas, t: TuahAktif, r: Rupa, fase: Float, muka: Float, kuat: Float) {
        val p = JenisTuah.PANJANG
        val j = t.jenis.jari
        val lewat = muka.coerceIn(0f, p)
        if (lewat < p) {
            pita(c, t, lewat, p, j)
            isi.color = tembus(r.warna, 0.3f * kuat)
            c.drawPath(jejak, isi)
            garis.strokeWidth = 2 * dp
            garis.color = tembus(r.terang, 0.75f * kuat)
            c.drawPath(jejak, garis)
        }
        if (lewat > 0f) {
            pita(c, t, 0f, lewat, j * 0.92f)
            isi.color = Color.argb((84 * kuat).toInt(), 74, 48, 24)
            c.drawPath(jejak, isi)
        }
        garis.strokeWidth = 3.5f * dp
        var s = fase * 4f
        while (s < p) {
            if (s > lewat + 0.5f) {
                val terang = minOf(1f, s / 3f, (p - s) / 3f)
                garis.color = tembus(r.terang, 0.85f * terang * kuat)
                for (sisi in floatArrayOf(-0.62f, 0.62f)) c.drawLine(jalurX(t, s - 0.9f, sisi * j), jalurY(t, s - 0.9f, sisi * j), jalurX(t, s, 0f), jalurY(t, s, 0f), garis)
            }
            s += 4f
        }
        if (muka < p / 2) cap(c, t, j * 0.8f, 0.8f * kuat)
    }

    /** Letak di layar: [s] petak dari ujung jalurnya, [samping] petak ke samping. */
    private fun jalurX(t: TuahAktif, s: Float, samping: Float) = (s - JenisTuah.PANJANG / 2).let { kamera.keLayarX(t.x + t.ux * it - t.uy * samping, t.y + t.uy * it + t.ux * samping) }
    private fun jalurY(t: TuahAktif, s: Float, samping: Float) = (s - JenisTuah.PANJANG / 2).let { kamera.keLayarY(t.x + t.ux * it - t.uy * samping, t.y + t.uy * it + t.ux * samping) }

    private fun pita(c: Canvas, t: TuahAktif, dari: Float, sampai: Float, j: Float) {
        jejak.rewind()
        jejak.moveTo(jalurX(t, dari, -j), jalurY(t, dari, -j))
        jejak.lineTo(jalurX(t, sampai, -j), jalurY(t, sampai, -j))
        jejak.lineTo(jalurX(t, sampai, j), jalurY(t, sampai, j))
        jejak.lineTo(jalurX(t, dari, j), jalurY(t, dari, j))
        jejak.close()
    }

    private fun riakAir(c: Canvas, t: TuahAktif, r: Rupa, kuat: Float) {
        garis.strokeWidth = 2.5f * dp
        for (i in 0 until 4) {
            val f = (t.umur * 0.42f + i / 4f) % 1f
            garis.color = tembus(r.terang, 0.75f * (1 - f) * kuat)
            oval(t.x, t.y, t.jenis.jari * f)
            c.drawOval(ruang, garis)
        }
    }

    /** Angin yang berputar rendah di atas tanah atau laut. */
    private fun pusaran(c: Canvas, t: TuahAktif, r: Rupa, kuat: Float) {
        for (i in 0 until 7) {
            val jari = t.jenis.jari * (0.32f + 0.1f * i)
            oval(t.x, t.y, jari)
            garis.strokeWidth = (1.5f + i % 3) * dp
            garis.color = tembus(r.terang, (0.5f - 0.04f * i) * kuat)
            val awal = Math.toDegrees((t.umur * (3.6f - 0.3f * i)).toDouble()).toFloat() + i * 77f
            for (k in 0..1) c.drawArc(ruang, awal + 180f * k, 74f, false, garis)
        }
    }

    // ---- Kawanan ----

    /** Hewan kawanan yang sedang lewat, untuk diurutkan bersama orang: gambarnya, letaknya, dan pekatnya. */
    fun kawanan(tambah: (Gambar.Sprite, Float, Float, Float) -> Unit) {
        for (t in permainan.tuahAktif) {
            if (t.jenis != JenisTuah.AMUK || !t.bekerja || !tampak(t)) continue
            val deret = hewan(permainan.kerajaanDari(t.pihak).kode)
            for (i in 0 until ekor(deret)) letakEkor(t, i, ekor(deret)) { x, y, pekat ->
                tambah(deret[((t.umur * 11f).toInt() + i * 3) % 8][t.arah], x, y, pekat)
            }
        }
    }

    private inline fun letakEkor(t: TuahAktif, i: Int, banyak: Int, pakai: (Float, Float, Float) -> Unit) {
        val acak = Peta.acak(i * 7 + 3, i * 13 + 5)
        val samping = ((i * 0.618f + 0.2f) % 1f * 2 - 1) * t.jenis.jari * 0.9f + 0.12f * sin(t.umur * 2.2f + i)
        val s = t.muka - (i + acak % 100 / 100f) / banyak * (JenisTuah.TEBAL + 0.6f)
        val pekat = minOf(1f, s / 1.5f, (JenisTuah.PANJANG - s) / 1.5f)
        if (pekat <= 0f) return
        val m = s - JenisTuah.PANJANG / 2
        val x = t.x + t.ux * m - t.uy * samping
        val y = t.y + t.uy * m + t.ux * samping
        val peta = permainan.peta
        if (x < 0f || y < 0f || x >= peta.lebar || y >= peta.tinggi || peta.medan(x.toInt(), y.toInt()) == Medan.LAUT) return
        if (t.pihak == permainan.sudut || permainan.terlihat(x, y)) pakai(x, y, pekat)
    }

    private val gajah by lazy { deret { f, a -> "liar_gajah_${f}_$a" } }
    private val kudaBima by lazy { deret { f, a -> "liar_kuda_bima_${f}_$a" } }
    private val kudaSandel by lazy { deret { f, a -> "liar_kuda_umalulu_${f}_$a" } }
    private fun deret(nama: (Int, Int) -> String) = Array(8) { f -> Array(8) { a -> gambar[nama(f, a)] } }
    private fun hewan(kode: String) = when (kode) { "bima" -> kudaBima; "umalulu" -> kudaSandel; "kutai" -> gambar.kerbauJalan; else -> gajah }
    private fun ekor(deret: Array<Array<Gambar.Sprite>>) = if (deret === gajah) 9 else 14

    // ---- Di atas yang berdiri ----

    /** Kabut, kubah, percik, awan, dan debu; digambar sesudah semua yang berdiri. */
    fun atas(c: Canvas) {
        for (t in permainan.tuahAktif) {
            if (!tampak(t)) continue
            val r = rupa(t.pihak)
            // Muncul dalam sedetik, dan memudar menjelang selesai.
            val kuat = minOf(1f, (t.umur + 0.4f) / 1f, (t.jenis.lama - t.umur) / 1.5f)
            when (t.jenis) {
                JenisTuah.KUTUKAN -> if (kuat > 0f) kutukan(c, t, r, kuat)
                JenisTuah.PERISAI -> if (kuat > 0f) kubah(c, t, r, kuat)
                JenisTuah.PEMULIHAN -> if (kuat > 0f) percik(c, t, r, kuat)
                // Awannya sudah berkumpul selama aba-aba.
                JenisTuah.BADAI -> badai(c, t, r, minOf(1f, (t.umur + Tuah.ABA_ABA) / 3f, (t.jenis.lama - t.umur) / 1.5f), kuat)
                JenisTuah.AMUK -> if (t.bekerja) debu(c, t)
            }
        }
    }

    private fun kutukan(c: Canvas, t: TuahAktif, r: Rupa, kuat: Float) {
        val sk = kamera.skala
        // Kabut pekat yang merayap berputar; lapis gelapnya di bawah, yang berwarna di atasnya.
        for (i in 0 until 26) {
            val a = i * 2.4f + t.umur * 0.2f
            val jari = t.jenis.jari * sqrt((i + 0.5f) / 26f) * 0.9f
            val px = titikX(t, jari, a)
            val py = titikY(t, jari, a) - sk * (0.3f + 0.25f * sin(t.umur * 0.9f + i))
            val besar = sk * (2.9f + 0.6f * sin(t.umur * 0.7f + i * 1.7f))
            gumpalan(c, px, py, besar, besar * 0.52f, if (i % 3 == 0) GELAP else r.warna, 0.46f * kuat)
        }
        // Bara halus yang melayang naik berkelok dari tanah.
        for (i in 0 until 26) {
            val acak = Peta.acak(i * 5 + 1, i * 11 + 2)
            val f = (t.umur * 0.3f + acak % 97 / 97f) % 1f
            val a = acak % 628 / 100f
            val jari = t.jenis.jari * sqrt(acak / 7 % 100 / 100f) * 0.92f
            val px = titikX(t, jari, a) + sk * 0.16f * sin(f * 9f + i)
            val py = titikY(t, jari, a) - sk * 2.1f * f
            val pekat = kuat * (1 - f) * minOf(1f, f * 5f)
            gumpalan(c, px, py, sk * 0.3f, sk * 0.3f, r.terang, 0.7f * pekat)
            isi.color = tembus(r.terang, pekat)
            c.drawCircle(px, py, sk * 0.045f, isi)
        }
    }

    private fun kubah(c: Canvas, t: TuahAktif, r: Rupa, kuat: Float) {
        val sk = kamera.skala
        val px = kamera.keLayarX(t.x, t.y)
        val py = kamera.keLayarY(t.x, t.y)
        // Tumbuh dari tanah saat mulai.
        val tumbuh = minOf(1f, (t.umur + 0.4f) / 0.9f)
        val rx = t.jenis.jari * sk * AKAR2
        val tinggi = rx * 0.6f * tumbuh * (2 - tumbuh)
        jejak.rewind()
        ruang.set(px - rx, py - rx / 2, px + rx, py + rx / 2)
        jejak.arcTo(ruang, 0f, 180f, true)
        ruang.set(px - rx, py - tinggi, px + rx, py + tinggi)
        jejak.arcTo(ruang, 180f, 180f)
        jejak.close()
        isi.color = tembus(r.warna, 0.17f * kuat)
        c.drawPath(jejak, isi)
        garis.strokeWidth = 5 * dp
        garis.color = tembus(r.warna, 0.3f * kuat)
        c.drawPath(jejak, garis)
        garis.strokeWidth = 1.8f * dp
        garis.color = tembus(r.terang, 0.85f * kuat)
        c.drawArc(ruang, 180f, 180f, false, garis)
        // Rusuk yang berputar pelan dan dua gelang mendatar membuatnya tampak bulat.
        garis.strokeWidth = 1.2f * dp
        for (i in 0 until 6) {
            val a = t.umur * 0.25f + i * PUTARAN / 12
            val w = rx * cos(a)
            garis.color = tembus(r.terang, (0.16f + 0.22f * abs(cos(a))) * kuat)
            ruang.set(px - abs(w), py - tinggi, px + abs(w), py + tinggi)
            if (w > 0f) c.drawArc(ruang, 270f, 90f, false, garis) else c.drawArc(ruang, 180f, 90f, false, garis)
        }
        for (h in floatArrayOf(0.42f, 0.76f)) {
            val w = rx * sqrt(1 - h * h)
            garis.color = tembus(r.terang, 0.26f * kuat)
            ruang.set(px - w, py - tinggi * h - w / 2 * 0.7f, px + w, py - tinggi * h + w / 2 * 0.7f)
            c.drawArc(ruang, 0f, 180f, false, garis)
        }
        gumpalan(c, px - rx * 0.36f, py - tinggi * 0.62f, rx * 0.34f, tinggi * 0.24f, Color.WHITE, 0.32f * kuat)
        // Kilau yang menyusuri permukaannya.
        for (i in 0 until 9) {
            val acak = Peta.acak(i * 3 + 2, i * 17 + 1)
            val f = (t.umur * 0.5f + acak % 89 / 89f) % 1f
            val w = (acak / 5 % 200 / 100f - 1) * 0.8f
            bintang(c, px + rx * w, py - tinggi * sqrt(1 - w * w) * (0.25f + 0.7f * (acak / 11 % 50 / 50f)), sk * 0.2f * sin(f * 3.14f), tembus(Color.WHITE, 0.9f * kuat))
        }
    }

    private fun percik(c: Canvas, t: TuahAktif, r: Rupa, kuat: Float) {
        val sk = kamera.skala
        for (i in 0 until 9) {
            val a = i * PUTARAN / 9 - t.umur * 0.3f
            val jari = t.jenis.jari * (0.35f + 0.5f * (i % 3) / 2f)
            gumpalan(c, titikX(t, jari, a), titikY(t, jari, a) - sk * 0.7f, sk * 0.9f, sk * 1.9f, r.warna, 0.3f * kuat)
        }
        for (i in 0 until 44) {
            val acak = Peta.acak(i * 9 + 4, i * 5 + 8)
            val f = (t.umur * 0.55f + acak % 91 / 91f) % 1f
            val a = acak % 628 / 100f + f * 0.7f
            val jari = t.jenis.jari * sqrt(acak / 9 % 100 / 100f) * 0.95f
            val px = titikX(t, jari, a)
            val py = titikY(t, jari, a) - sk * 2.4f * f
            val pekat = kuat * minOf(1f, f * 5f, (1 - f) * 2f)
            if (i % 3 == 0) {
                // Tanda tambah: di sinilah nyawa dipulihkan.
                val s = sk * 0.15f
                isi.color = tembus(r.terang, pekat)
                c.drawRect(px - s, py - s * 0.32f, px + s, py + s * 0.32f, isi)
                c.drawRect(px - s * 0.32f, py - s, px + s * 0.32f, py + s, isi)
            } else bintang(c, px, py, sk * (0.12f + 0.08f * (i % 2)), tembus(if (i % 3 == 1) Color.WHITE else r.terang, pekat))
        }
    }

    private fun badai(c: Canvas, t: TuahAktif, r: Rupa, kumpul: Float, kuat: Float) {
        if (kumpul <= 0f) return
        val sk = kamera.skala
        val awan = sk * TINGGI_AWAN
        if (kuat > 0f) {
            // Hujan yang condong, jatuh dari awan sampai ke tanah.
            garis.strokeWidth = maxOf(1.2f * dp, sk * 0.02f)
            for (i in 0 until 90) {
                val acak = Peta.acak(i * 3 + 7, i * 19 + 3)
                val a = acak % 628 / 100f
                val jari = t.jenis.jari * sqrt(acak / 9 % 100 / 100f)
                val f = (t.umur * 1.9f + acak / 5 % 100 / 100f) % 1f
                val px = titikX(t, jari, a) + sk * 1.1f * (1 - f)
                val py = titikY(t, jari, a) - awan * (1 - f)
                garis.color = tembus(HUJAN, 0.55f * kuat)
                c.drawLine(px, py, px - sk * 0.16f, py + sk * 0.55f, garis)
            }
        }
        val jarak = t.jenis.jari * (1.5f - 0.6f * kumpul)
        for (i in 0 until 16) {
            val a = i * 2.4f + t.umur * 0.35f
            val jari = jarak * sqrt((i + 0.5f) / 16f)
            val besar = sk * (2.6f + 0.5f * sin(i * 1.9f + t.umur * 0.5f))
            gumpalan(c, titikX(t, jari, a), titikY(t, jari, a) - awan, besar, besar * 0.6f, if (i % 3 == 0) r.warna else MENDUNG, 0.66f * kumpul)
        }
        if (kuat > 0f) kilat(t) { x, y, f, benih ->
            // Petir berkelok dari awan ke tanah, lalu cahayanya memercik di sana.
            jejak.rewind()
            jejak.moveTo(x + sk * 0.5f, y - awan)
            for (k in 1..5) jejak.lineTo(x + sk * 0.5f * (1 - k / 6f) + sk * 0.42f * ((Peta.acak(benih, k) % 100) / 50f - 1), y - awan * (1 - k / 6f))
            jejak.lineTo(x, y)
            garis.strokeWidth = sk * 0.22f
            garis.color = tembus(r.terang, 0.45f * (1 - f) * kuat)
            c.drawPath(jejak, garis)
            garis.strokeWidth = maxOf(2 * dp, sk * 0.06f)
            garis.color = tembus(PETIR, (1 - f * f) * kuat)
            c.drawPath(jejak, garis)
            gumpalan(c, x, y, sk * 1.6f, sk * 0.9f, PETIR, 0.8f * (1 - f) * kuat)
        }
    }

    /** Petir yang sedang menyambar: letak di layar, 0..1 lamanya, dan benih bentuknya. */
    private inline fun kilat(t: TuahAktif, pakai: (Float, Float, Float, Int) -> Unit) {
        for (k in 0..1) {
            val w = t.umur / 0.85f + k * 0.45f
            val f = w % 1f / 0.26f
            if (w < 0f || f > 1f) continue
            val benih = Peta.acak(w.toInt() * 5 + k, t.x.toInt() + k)
            val a = benih % 628 / 100f
            val jari = t.jenis.jari * sqrt(benih / 7 % 100 / 100f) * 0.9f
            pakai(titikX(t, jari, a), titikY(t, jari, a), f, benih % 1000)
        }
    }

    private fun debu(c: Canvas, t: TuahAktif) {
        val sk = kamera.skala
        val banyak = 14
        for (i in 0 until banyak) letakEkor(t, i, banyak) { x, y, pekat ->
            for (k in 0..2) {
                val f = (t.umur * 1.6f + i * 0.37f + k / 3f) % 1f
                val mundur = 0.4f + 1.8f * f
                val besar = sk * (0.35f + 0.8f * f)
                gumpalan(c, kamera.keLayarX(x - t.ux * mundur, y - t.uy * mundur), kamera.keLayarY(x - t.ux * mundur, y - t.uy * mundur) - sk * (0.1f + 0.4f * f), besar, besar * 0.62f, DEBU, 0.5f * (1 - f) * pekat)
            }
        }
    }

    /** Cahaya yang tetap menyala sesudah malam meredupkan semuanya. */
    fun cahaya(c: Canvas, gelap: Float) {
        for (t in permainan.tuahAktif) {
            if (!t.bekerja || t.jenis == JenisTuah.AMUK || !tampak(t)) continue
            val r = rupa(t.pihak)
            val sk = kamera.skala
            val kuat = minOf(1f, t.umur, (t.jenis.lama - t.umur) / 1.5f)
            val jari = t.jenis.jari * sk * AKAR2
            if (t.jenis != JenisTuah.BADAI) gumpalan(c, kamera.keLayarX(t.x, t.y), kamera.keLayarY(t.x, t.y) - sk, jari, jari * 0.62f, r.terang, 0.3f * gelap * kuat)
            else kilat(t) { x, y, f, _ -> gumpalan(c, x, y - sk, jari * 0.9f, jari * 0.6f, r.terang, (0.16f + 0.3f * gelap) * (1 - f) * kuat) }
        }
    }

    /** Tanda kecil di samping kepala orang yang sedang terkena tuah. */
    fun tanda(c: Canvas, jenis: JenisTuah, x: Float, y: Float, umur: Float) {
        val s = 4.2f * dp
        when (jenis) {
            JenisTuah.KUTUKAN -> {
                // Panah ganda ke bawah: sedang melemah.
                val turun = umur * 1.4f % 1f * 2.5f * dp
                for ((warna, tebal) in listOf(Color.argb(210, 30, 10, 36) to 4f, Color.rgb(214, 130, 255) to 2f)) {
                    garis.strokeWidth = tebal * dp
                    garis.color = warna
                    for (k in 0..1) for (sisi in floatArrayOf(-1f, 1f)) c.drawLine(x + sisi * s, y - s + k * s + turun, x, y + k * s + turun, garis)
                }
            }
            JenisTuah.PERISAI -> {
                jejak.rewind()
                jejak.moveTo(x - s, y - s)
                jejak.lineTo(x + s, y - s)
                jejak.lineTo(x + s, y + s * 0.2f)
                jejak.lineTo(x, y + s * 1.3f)
                jejak.lineTo(x - s, y + s * 0.2f)
                jejak.close()
                isi.color = Color.rgb(255, 214, 96)
                c.drawPath(jejak, isi)
                garis.strokeWidth = 1.2f * dp
                garis.color = Color.rgb(70, 44, 10)
                c.drawPath(jejak, garis)
            }
            JenisTuah.PEMULIHAN -> {
                val naik = umur * 0.8f % 1f
                isi.color = Color.argb((255 * (1 - naik)).toInt(), 130, 235, 110)
                val py = y + s * (1 - 2 * naik)
                c.drawRect(x - s, py - s * 0.3f, x + s, py + s * 0.3f, isi)
                c.drawRect(x - s * 0.3f, py - s, x + s * 0.3f, py + s, isi)
            }
            else -> {}
        }
    }

    // ---- Hitung mundur ----

    /** Kotak hitung mundur yang sedang tampil dan kerajaannya, supaya bisa diketuk. */
    val hitungan = ArrayList<Pair<RectF, Int>>()

    /**
     * Deretan lambang tuah kerajaan lain yang sudah terbuka, dari yang paling cepat siap; [kiri] sampai
     * [kanan] ruangnya. Hasilnya tepi bawah yang terpakai.
     */
    fun hitungMundur(c: Canvas, kiri: Float, kanan: Float, atas: Float, jam: Long): Float {
        hitungan.clear()
        val urut = (0 until permainan.banyakPihak).filter { it != permainan.sudut || permainan.penonton || permainan.kalah(it) }
            .mapNotNull { n -> permainan.sisaTuah(n)?.let { n to it } }.sortedBy { it.second }
        val lebar = 66 * dp
        val tinggi = 26 * dp
        val muat = ((kanan - kiri + 4 * dp) / (lebar + 4 * dp)).toInt().coerceIn(1, 4)
        for ((i, u) in urut.take(muat).withIndex()) {
            val (n, sisa) = u
            val r = RectF(kiri + i * (lebar + 4 * dp), atas, kiri + i * (lebar + 4 * dp) + lebar, atas + tinggi)
            val siap = sisa <= 0f
            Gaya.panel(c, lukis.cat, r, dp, if (siap) SIAGA else Gaya.PANEL, if (siap && jam / 400 % 2 == 0L) Gaya.TERANG else Gaya.BINGKAI)
            lambang(c, permainan.kerajaanDari(n).kode, r.left + 13 * dp, r.centerY(), 11.5f * dp)
            hud.tulis(c, if (siap) dwi("Siap!", "Ready!") else lamaMain(ceil(sisa)), r.left + 45 * dp, r.centerY() + 4.5f * dp, 12f, if (siap) Gaya.TERANG else if (sisa < 60f) Gaya.AKSEN else Gaya.TEKS, lebar = 34 * dp, tebal = true)
            hitungan.add(r to n)
        }
        return if (hitungan.isEmpty()) atas else atas + tinggi + 6 * dp
    }

    /** "Sriwijaya: Kutukan Telaga Batu, siap 3:42 lagi". */
    fun kabar(n: Int): String {
        val t = permainan.tuah(n) ?: return ""
        val sisa = permainan.sisaTuah(n) ?: return ""
        return dwi("${permainan.kerajaanDari(n).nama}: ${t.nama} (${t.jenis.nama}), ${if (sisa <= 0f) "sudah siap dilepas" else "siap ${lamaMain(ceil(sisa))} lagi"}", "${permainan.kerajaanDari(n).nama}: ${t.nama} (${t.jenis.nama}), ${if (sisa <= 0f) "ready to release" else "ready in ${lamaMain(ceil(sisa))}"}")
    }

    fun lambang(c: Canvas, kode: String, x: Float, y: Float, jari: Float, pekat: Float = 1f) {
        val b = gambar["tuah_$kode"].bitmap
        ruang.set(x - jari, y - jari, x + jari, y + jari)
        catCap.alpha = (255 * pekat).toInt()
        c.drawBitmap(b, null, ruang, catCap)
    }

    // ---- Alat ----

    private fun oval(x: Float, y: Float, jari: Float) {
        val px = kamera.keLayarX(x, y)
        val py = kamera.keLayarY(x, y)
        val r = jari * kamera.skala * AKAR2
        ruang.set(px - r, py - r / 2, px + r, py + r / 2)
    }

    private fun gumpalan(c: Canvas, x: Float, y: Float, rx: Float, ry: Float, warna: Int, pekat: Float) {
        if (pekat <= 0.01f || rx <= 0f || x + rx < 0f || x - rx > c.width || y + ry < 0f || y - ry > c.height) return
        gumpal.colorFilter = saringan.getOrPut(warna) { LightingColorFilter(warna, 0) }
        gumpal.alpha = (255 * pekat).toInt().coerceIn(0, 255)
        c.save()
        c.translate(x, y)
        c.scale(rx, ry)
        c.drawCircle(0f, 0f, 1f, gumpal)
        c.restore()
    }

    /** Kilau bersudut empat. */
    private fun bintang(c: Canvas, x: Float, y: Float, s: Float, warna: Int) {
        if (s <= 0f) return
        jejak.rewind()
        jejak.moveTo(x, y - s)
        jejak.lineTo(x + s * 0.22f, y - s * 0.22f)
        jejak.lineTo(x + s, y)
        jejak.lineTo(x + s * 0.22f, y + s * 0.22f)
        jejak.lineTo(x, y + s)
        jejak.lineTo(x - s * 0.22f, y + s * 0.22f)
        jejak.lineTo(x - s, y)
        jejak.lineTo(x - s * 0.22f, y - s * 0.22f)
        jejak.close()
        isi.color = warna
        c.drawPath(jejak, isi)
    }

    private fun tembus(warna: Int, pekat: Float) = (255 * pekat).toInt().coerceIn(0, 255) shl 24 or (warna and 0xffffff)

    companion object {
        /** Lingkaran berjari-jari satu petak tampak selebar ini kali setengah lebar petak. */
        private const val AKAR2 = 1.4142f
        private const val PUTARAN = 6.2832f
        private const val RUAS = 36
        /** Tinggi awan badai di atas tanah, dalam satuan setengah lebar petak. */
        private const val TINGGI_AWAN = 4.6f
        private val GELAP = Color.rgb(28, 12, 34)
        private val MENDUNG = Color.rgb(46, 52, 68)
        private val HUJAN = Color.rgb(200, 222, 240)
        private val PETIR = Color.rgb(255, 250, 206)
        private val DEBU = Color.rgb(196, 164, 116)
        private val SIAGA = Gaya.UTAMA
        private val BIASA = Rupa(Color.rgb(220, 180, 80), Color.rgb(255, 236, 170))
        private val TERLARANG = Rupa(Color.rgb(220, 50, 40), Color.rgb(255, 130, 110))

        private fun rupa(r: Int, g: Int, b: Int, r2: Int, g2: Int, b2: Int) = Rupa(Color.rgb(r, g, b), Color.rgb(r2, g2, b2))
        private val RUPA = mapOf(
            // Kutukan
            "sriwijaya" to rupa(132, 26, 86, 255, 116, 150), "wehali" to rupa(150, 58, 26, 255, 176, 92),
            "tanjungpura" to rupa(84, 122, 40, 200, 240, 96), "sahulau" to rupa(36, 104, 104, 130, 244, 222),
            // Amukan
            "melayu" to rupa(40, 130, 100, 160, 246, 206), "bima" to rupa(60, 96, 190, 170, 200, 255),
            "umalulu" to rupa(170, 84, 50, 255, 200, 160), "kutai" to rupa(196, 152, 40, 255, 230, 130),
            // Perisai
            "pajajaran" to rupa(70, 140, 226, 184, 224, 255), "mataram" to rupa(224, 164, 60, 255, 232, 160),
            "selaparang" to rupa(136, 104, 222, 214, 198, 255), "dipa" to rupa(208, 116, 170, 255, 206, 234),
            "gowa" to rupa(222, 82, 74, 255, 190, 170), "luwu" to rupa(232, 140, 56, 255, 222, 176),
            // Pemulihan
            "majapahit" to rupa(222, 150, 48, 255, 232, 130), "bali" to rupa(56, 164, 210, 180, 240, 255), "jailolo" to rupa(120, 176, 50, 224, 255, 140),
            // Badai
            "pasai" to rupa(70, 116, 128, 190, 236, 220), "larantuka" to rupa(36, 124, 140, 140, 232, 240),
            "ternate" to rupa(40, 108, 80, 160, 250, 190), "onin" to rupa(76, 76, 124, 190, 196, 255),
        )
    }
}
