package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import android.os.SystemClock
import id.aon.inti.Benda
import id.aon.inti.JenisBangunan
import id.aon.inti.KameraIso
import id.aon.inti.Kampung
import id.aon.inti.Permainan
import id.aon.inti.dwi
import id.aon.inti.kampung
import id.aon.inti.terlihat
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.roundToInt

/**
 * Kampung merdeka di layar permainan: balai, rumah, hasil buminya, panji kerajaan yang dirangkulnya, dan
 * penduduknya. Penduduk hanya hiasan: tidak dihitung permainan, dan masuk rumah saat malam atau ada pasukan.
 */
internal class LukisKampung(
    private val permainan: Permainan, private val gambar: Gambar, private val rupa: List<RupaKerajaan>,
    private val kamera: KameraIso, private val lukis: Lukis, private val dp: Float,
) {
    private val penduduk by lazy { gambar.rupa(RupaKerajaan.MERDEKA) }
    private val balai = permainan.kampung.map { gambar["balai_kampung_${it.letak.rupa}"] }
    private val barang = permainan.kampung.map { gambar["barang_${it.letak.kode}"] }
    private val halaman = List(3) { gambar["halaman_kampung_$it"] }
    private val panjiMerdeka = gambar["panji_merdeka"]
    private val obor = gambar["obor_batu"]

    private fun panji(k: Kampung) = if (k.pemegang < 0) panjiMerdeka else gambar["panji_alun_${rupa[k.pemegang].kode}_1"]

    /** Tanah padat di antara rumah-rumahnya, digambar paling bawah. */
    fun lantai(tampak: (Int, Int) -> Boolean, aksi: (Gambar.Sprite, Float, Float) -> Unit) {
        for (k in permainan.kampung) if (tampak(k.letak.x, k.letak.y)) aksi(halaman[k.nomor % halaman.size], k.x, k.y)
    }

    /** Sebutkan semua yang berdiri di kampung yang tampak; yang terakhir true bila bisa menutupi api di belakangnya. */
    fun berdiri(tampak: (Int, Int) -> Boolean, aksi: (Gambar.Sprite, Float, Float, Boolean) -> Unit) {
        for (k in permainan.kampung) {
            if (!tampak(k.letak.x, k.letak.y)) continue
            for (b in k.letak.benda) aksi(rupa(k, b), b.x + 0.5f, b.y + 0.5f, b.gambar != "barang")
            aksi(panji(k), k.x + PANJI_X, k.y + PANJI_Y, false)
            aksi(obor, k.x + OBOR_X, k.y + OBOR_Y, false)
            if (!permainan.malam && k.perebut < 0 && !k.bentrok && permainan.terlihat(k.x, k.y)) penduduk(k) { s, x, y -> aksi(s, x, y, false) }
        }
    }

    private fun rupa(k: Kampung, b: Benda) = when (b.gambar) {
        "balai" -> balai[k.nomor]
        "barang" -> barang[k.nomor]
        else -> gambar.gedung(JenisBangunan.RUMAH, RupaKerajaan.dari(k.letak.rupa), if (b.gambar == "rumah_1") 1 else 0)
    }

    /** Balai dan rumah-rumah kampung [k], untuk garis tepinya. */
    fun gedung(k: Kampung, aksi: (Gambar.Sprite, Float, Float) -> Unit) {
        for (b in k.letak.benda) if (b.gambar != "barang") aksi(rupa(k, b), b.x + 0.5f, b.y + 0.5f)
    }

    /** Obor di halaman balai menyala malam hari. */
    fun api(tampak: (Int, Int) -> Boolean, aksi: (Float, Float, Int) -> Unit) {
        if (permainan.gelap > 0.3f) for (k in permainan.kampung) if (tampak(k.letak.x, k.letak.y) && permainan.terlihat(k.x, k.y)) aksi(k.x + OBOR_X, k.y + OBOR_Y, k.nomor)
    }

    private fun penduduk(k: Kampung, aksi: (Gambar.Sprite, Float, Float) -> Unit) {
        val jam = SystemClock.uptimeMillis()
        val kerja = (jam / 170 % 4).toInt()
        // Seorang mengangkut hasil bumi ke tepi halaman, seorang perempuan mengambil air ke sisi lain.
        keliling(JALUR_BARANG, jam + k.nomor * 3700L) { x, y, arah, bingkai, pergi ->
            aksi((if (pergi) penduduk.bawa[id.aon.inti.Sumber.MAKANAN.ordinal] else penduduk.warga)[bingkai][arah], k.x + x, k.y + y)
        }
        keliling(JALUR_AIR, jam + k.nomor * 5300L) { x, y, arah, bingkai, pergi ->
            aksi((if (pergi) penduduk.perempuan else penduduk.air)[bingkai][arah], k.x + x, k.y + y)
        }
        // Yang lain berbeda di tiap kampung.
        if (k.nomor % 3 != 0) {
            aksi(penduduk.bicara[LukisKota.isyarat(k.nomor)][0], k.x + 2.1f, k.y - 1.6f)
            aksi(penduduk.isyarat[LukisKota.isyarat(k.nomor + 1)][4], k.x + 2.9f, k.y - 1.6f)
        }
        if (k.nomor % 3 != 1) aksi(penduduk.sapu[kerja][3], k.x + 1.4f, k.y + 2.1f)
        if (k.nomor % 2 == 0) {
            aksi(penduduk.main[kerja][1], k.x - 2.5f, k.y - 0.5f)
            aksi(penduduk.mainPutri[(kerja + 2) % 4][7], k.x - 2.2f, k.y + 0.4f)
        }
    }

    /** Letak orang yang bolak-balik di sepanjang [jalur] pada saat [jam]; pergi = belum berbalik. */
    private inline fun keliling(jalur: List<Pair<Float, Float>>, jam: Long, aksi: (Float, Float, Int, Int, Boolean) -> Unit) {
        val panjang = jalur.zipWithNext { a, b -> hypot(b.first - a.first, b.second - a.second) }
        val sekali = panjang.sum() / LAJU * 1000 + JEDA
        val saat = jam % (2 * sekali).toLong()
        val pergi = saat < sekali
        val sisa = (if (pergi) saat.toFloat() else saat - sekali)
        val tempuh = minOf(sisa * LAJU / 1000f, panjang.sum())
        var jarak = if (pergi) tempuh else panjang.sum() - tempuh
        var ruas = 0
        while (ruas < panjang.size - 1 && jarak > panjang[ruas]) jarak -= panjang[ruas++]
        val (x0, y0) = jalur[ruas]
        val (x1, y1) = jalur[ruas + 1]
        val f = (jarak / panjang[ruas]).coerceIn(0f, 1f)
        val balik = if (pergi) 1f else -1f
        val arah = (atan2((y1 - y0) * balik, (x1 - x0) * balik) / (Math.PI / 4)).roundToInt() and 7
        val berjalan = tempuh < panjang.sum()
        aksi(x0 + (x1 - x0) * f, y0 + (y1 - y0) * f, arah, if (berjalan) 1 + (tempuh * 14f).toInt() % 8 else 0, pergi)
    }

    /** Nama kampung dan siapa pemegangnya, serta kemajuan pasukan yang sedang menguasainya. */
    fun label(
        c: Canvas, tampak: (Int, Int) -> Boolean, teks: (String, Float, Float, Int) -> Unit, bilah: (Float, Float, Float, Int) -> Unit,
    ) {
        for (k in permainan.kampung) {
            if (!tampak(k.letak.x, k.letak.y)) continue
            val x = kamera.keLayarX(k.x, k.y)
            var y = kamera.keLayarY(k.x, k.y) - kamera.skala * 2.7f
            lukis.tulisan.textSize = 13 * dp
            val kiri = x - lukis.tulisan.measureText(k.letak.nama) / 2 - 9 * dp
            lukis.cat.color = Color.BLACK
            c.drawCircle(kiri, y - 4.5f * dp, 5 * dp, lukis.cat)
            lukis.cat.color = warna(k)
            c.drawCircle(kiri, y - 4.5f * dp, 4 * dp, lukis.cat)
            teks(k.letak.nama, x, y, if (k.pemegang == permainan.sudut) Color.rgb(255, 230, 120) else Color.WHITE)
            y -= 24 * dp
            if (k.bentrok) teks(dwi("Diperebutkan", "Contested"), x, y + 6 * dp, Color.rgb(255, 150, 120))
            else if (k.perebut >= 0) bilah(x, y, k.kemajuan, rupa[k.perebut].warna)
            else k.sisaUtusan(permainan.sudut)?.let { teks(dwi("Utusan ${it.toInt() + 1} dtk", "Envoy ${it.toInt() + 1} s"), x, y + 6 * dp, Gaya.TEKS) }
        }
    }

    /** Warna kerajaan yang dirangkul [k], atau putih bila masih merdeka. */
    fun warna(k: Kampung) = if (k.pemegang < 0) Color.WHITE else rupa[k.pemegang].warna

    /** Kampung yang bangunannya ada di petak (x, y). */
    fun di(x: Int, y: Int) = permainan.kampung.firstOrNull { k ->
        k.letak.berisi(x, y) && k.letak.benda.any { abs(x - it.x) <= it.setengahX && abs(y - it.y) <= it.setengahY }
    }

    private companion object {
        /** Letak panji dan obor dari tengah balai, di kedua sisi tangganya. */
        const val PANJI_X = 1.9f
        const val PANJI_Y = -0.95f
        const val OBOR_X = 1.9f
        const val OBOR_Y = 0.95f
        /** Petak tiap detik, dan jeda milidetik di tiap ujung jalurnya. */
        const val LAJU = 0.9f
        const val JEDA = 2500f
        val JALUR_BARANG = listOf(2.6f to 2.4f, 2.6f to -2.2f, -0.6f to -2.2f)
        val JALUR_AIR = listOf(-1.9f to -1.7f, -1.9f to 1.9f, 3.8f to 1.9f)
    }
}
