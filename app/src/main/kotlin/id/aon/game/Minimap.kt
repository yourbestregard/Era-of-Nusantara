package id.aon.game

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.os.SystemClock
import id.aon.inti.JenisBangunan
import id.aon.inti.JenisUnit
import id.aon.inti.KameraIso
import id.aon.inti.Medan
import id.aon.inti.Permainan
import id.aon.inti.Sumber
import id.aon.inti.kampung
import id.aon.inti.pemilikTampak
import id.aon.inti.tampak
import id.aon.inti.tanpaKabut
import id.aon.inti.dwi

/**
 * Peta kecil daerah di sekitar kamera, searah dengan tampilan utama: medan, sumber daya, bangunan,
 * unit, daerah yang sedang tampak, dan tanda tempat kita diserang. Seluruh Nusantara ada di [PetaBesar].
 */
class Minimap(private val permainan: Permainan, private val rupa: List<RupaKerajaan>, private val dp: Float, private val lukis: Lukis) {
    private val peta = permainan.peta
    private val piksel = IntArray(peta.lebar * peta.tinggi)
    /** Medan dari atas, utara di atas; dipakai juga oleh [PetaBesar]. */
    val medan: Bitmap = Bitmap.createBitmap(peta.lebar, peta.tinggi, Bitmap.Config.ARGB_8888)
    /** Yang belum didatangi dan yang ditinggalkan, setengah ukuran [medan]; dipakai juga oleh [PetaBesar]. */
    val kabut: Bitmap = Bitmap.createBitmap(peta.lebar / 2, peta.tinggi / 2, Bitmap.Config.ARGB_8888)
    private val pikselKabut = IntArray(kabut.width * kabut.height)
    private var barisKabut = 0
    private var adaKabut = false
    private var diperbarui = 0L
    private var baris = 0
    private val cat = Paint(Paint.ANTI_ALIAS_FLAG)
    private val matriks = Matrix()
    val kotak = RectF()
    /** Bilah daun di sekeliling [kotak]. */
    private val bingkai = RectF()
    val kiri get() = bingkai.left
    val bawah get() = bingkai.bottom
    /** Pembuka [PetaBesar], di kiri bawah peta kecil. */
    val tombolPeta = RectF()
    /** Piksel layar per petak pada salah satu sumbu miring. */
    private val k = LEBAR * dp / BENTANG
    /** Petak di tengah peta kecil; tidak ikut kamera selama jari menyeretnya. */
    private var tengahX = 0f
    private var tengahY = 0f
    private var dipegang = false

    private var seranganX = 0f
    private var seranganY = 0f
    private var seranganSampai = 0L

    /** Lebar seluruh minimap di layar, beserta bingkainya. */
    val lebarnya get() = (LEBAR + 2 * TEPI + 2 * TEPI_BILAH) * dp

    fun atur(kanan: Float, atas: Float) {
        bingkai.set(kanan - lebarnya, atas, kanan, atas + (LEBAR / 2 + 2 * TEPI + 2 * TEPI_BILAH) * dp)
        kotak.set(bingkai)
        kotak.inset(TEPI_BILAH * dp, TEPI_BILAH * dp)
        tombolPeta.set(bingkai.left, bingkai.bottom + 7 * dp, kanan - 54 * dp, bingkai.bottom + 45 * dp)
    }

    private fun x(mx: Float, my: Float) = kotak.centerX() + (mx - my - tengahX + tengahY) * k
    private fun y(mx: Float, my: Float) = kotak.centerY() + (mx + my - tengahX - tengahY) * k / 2

    /** Jari menyentuh minimap, lalu [lepas] saat diangkat. */
    fun pegang() {
        dipegang = true
    }

    fun lepas() {
        dipegang = false
    }

    /** Pindahkan kamera ke titik peta yang diketuk di minimap. */
    fun pindah(px: Float, py: Float, kamera: KameraIso) {
        val selisih = (px.coerceIn(kotak.left, kotak.right) - kotak.centerX()) / k
        val jumlah = (py.coerceIn(kotak.top, kotak.bottom) - kotak.centerY()) * 2 / k
        kamera.atur(tengahX + (jumlah + selisih) / 2, tengahY + (jumlah - selisih) / 2, kamera.skala)
    }

    fun diserang(mx: Float, my: Float) {
        seranganX = mx
        seranganY = my
        seranganSampai = SystemClock.uptimeMillis() + 6000
    }

    /** Tempat kita sedang diserang, atau null. */
    fun serangan() = if (SystemClock.uptimeMillis() < seranganSampai) seranganX to seranganY else null

    /** Susun sebagian baris medan; seluruhnya sekaligus akan membuat gerak tersendat. */
    private fun perbaruiMedan(banyak: Int) {
        val sampai = minOf(baris + banyak, peta.tinggi)
        for (my in baris until sampai) for (mx in 0 until peta.lebar) {
            piksel[my * peta.lebar + mx] = when (peta.sumberDi(mx, my)) {
                Sumber.EMAS -> Color.rgb(240, 200, 60)
                Sumber.BATU -> Color.rgb(165, 165, 170)
                Sumber.MAKANAN -> if (peta.medan(mx, my) == Medan.LAUT) Color.rgb(150, 206, 220) else Color.rgb(200, 100, 150)
                else -> lukis.warna(peta.medan(mx, my))
            }
        }
        baris = sampai
        if (baris < peta.tinggi) return
        baris = 0
        diperbarui = SystemClock.uptimeMillis()
        medan.setPixels(piksel, 0, peta.lebar, 0, 0, peta.lebar, peta.tinggi)
    }

    /** Seperti [perbaruiMedan], untuk kabutnya. */
    private fun perbaruiKabut(banyak: Int) {
        val ada = !permainan.tanpaKabut()
        // Kabut yang baru hilang atau muncul langsung disusun seluruhnya.
        val sampai = if (ada != adaKabut) kabut.height else minOf(barisKabut + banyak, kabut.height)
        if (ada != adaKabut) barisKabut = 0
        adaKabut = ada
        if (!ada) return
        val pandangan = permainan.kabut
        for (y in barisKabut until sampai) for (x in 0 until kabut.width) {
            pikselKabut[y * kabut.width + x] = when {
                pandangan.terlihat(x * 2, y * 2, permainan.sudut) -> 0
                pandangan.pernah(x * 2, y * 2, permainan.sudut) -> 90
                else -> 176
            } shl 24 or LapisKabut.WARNA
        }
        barisKabut = sampai
        if (barisKabut < kabut.height) return
        barisKabut = 0
        kabut.setPixels(pikselKabut, 0, kabut.width, 0, 0, kabut.width, kabut.height)
    }

    /** Kabut di atas seluruh peta di [ruang], sepekat [alfa]. */
    fun gambarKabut(c: Canvas, ruang: RectF, alfa: Int) {
        if (!adaKabut) return
        catKabut.alpha = alfa
        c.drawBitmap(kabut, null, ruang, catKabut)
    }
    private val catKabut = Paint(Paint.FILTER_BITMAP_FLAG)

    fun gambar(c: Canvas, kamera: KameraIso, lebarLayar: Int, tinggiLayar: Int) {
        val kini = SystemClock.uptimeMillis()
        // Medan jarang berubah, jadi cukup disusun ulang sesekali.
        if (diperbarui == 0L) perbaruiMedan(peta.tinggi) else if (kini - diperbarui > 2000) perbaruiMedan(3)
        if (!dipegang) {
            tengahX = kamera.pusatX
            tengahY = kamera.pusatY
        }
        cat.style = Paint.Style.FILL
        Gaya.panel(c, lukis.cat, bingkai, dp)
        cat.color = lukis.warna(Medan.LAUT)
        c.drawRect(kotak, cat)
        c.save()
        c.clipRect(kotak.left + dp, kotak.top + dp, kotak.right - dp, kotak.bottom - dp)
        matriks.setValues(floatArrayOf(k, -k, x(0f, 0f), k / 2, k / 2, y(0f, 0f), 0f, 0f, 1f))
        c.drawBitmap(medan, matriks, null)
        perbaruiKabut(5)
        if (adaKabut) {
            matriks.preScale(2f, 2f)
            catKabut.alpha = 255
            c.drawBitmap(kabut, matriks, catKabut)
        }

        for (n in 0 until permainan.banyakPihak) for (b in permainan.bangunan(n)) {
            if (b.runtuh || !permainan.tampak(b)) continue
            val px = x(b.x + 0.5f, b.y + 0.5f)
            val py = y(b.x + 0.5f, b.y + 0.5f)
            if (!kotak.contains(px, py)) continue
            val pusat = b.jenis == JenisBangunan.CANDI
            val s = (if (pusat) 3.5f else if (b.jenis.dinding) 0.9f else if (b.jenis.pertahanan) 1.5f else 2f) * dp
            cat.color = if (n == permainan.sudut) KITA else LAWAN
            c.drawRect(px - s, py - s, px + s, py + s, cat)
            if (!pusat) continue
            cat.color = rupa[n].warna
            c.drawRect(px - s + dp, py - s + dp, px + s - dp, py + s - dp, cat)
        }
        for (k in permainan.kampung) belahKetupat(c, x(k.x, k.y), y(k.x, k.y), 3f * dp, if (k.pemegang < 0) Color.WHITE else rupa[k.pemegang].warna)
        for (n in 0 until permainan.banyakPihak) {
            for (w in permainan.warga(n)) {
                if (w.tidur || !permainan.tampak(w)) continue
                // Telik sandi lawan yang menyamar tampak seperti orang kerajaan yang ditirunya.
                cat.color = if (permainan.pemilikTampak(w) == permainan.sudut) Color.WHITE else Color.rgb(255, 90, 70)
                val px = x(w.x, w.y)
                val py = y(w.x, w.y)
                if (!kotak.contains(px, py)) continue
                if (w.jenis == JenisUnit.DATU) {
                    // Datu ditandai bulatan emas; tepinya putih atau merah menurut pihaknya.
                    val warna = cat.color
                    c.drawCircle(px, py, 4.4f * dp, cat)
                    cat.color = LukisDatu.EMAS
                    c.drawCircle(px, py, 3f * dp, cat)
                    cat.color = warna
                } else c.drawCircle(px, py, (if (w.jenis.laut && w.jenis != JenisUnit.PERAHU) 2.4f else 1.5f) * dp, cat)
            }
        }

        cat.style = Paint.Style.STROKE
        cat.strokeWidth = 1.5f * dp
        // Proyeksinya sama dengan tampilan utama, jadi daerah tampak berupa persegi.
        val f = k / kamera.skala
        val cx = x(kamera.pusatX, kamera.pusatY)
        val cy = y(kamera.pusatX, kamera.pusatY)
        cat.color = Color.WHITE
        c.drawRect(cx - lebarLayar * f / 2, cy - tinggiLayar * f / 2, cx + lebarLayar * f / 2, cy + tinggiLayar * f / 2, cat)
        serangan()?.let { (mx, my) ->
            // Di luar peta kecil, tandanya menempel di tepi supaya arahnya kelihatan.
            val px = x(mx, my).coerceIn(kotak.left + 6 * dp, kotak.right - 6 * dp)
            val py = y(mx, my).coerceIn(kotak.top + 6 * dp, kotak.bottom - 6 * dp)
            cat.strokeWidth = 2 * dp
            cat.color = Color.rgb(255, 60, 40)
            c.drawCircle(px, py, (4 + (kini % 600) / 60f) * dp, cat)
        }
        c.restore()
        cat.color = Gaya.TEKS
        cat.strokeWidth = dp
        c.drawRect(kotak, cat)
        cat.style = Paint.Style.FILL
        Gaya.panel(c, lukis.cat, tombolPeta, dp)
        lukis.tulisan.textSize = 13 * dp
        lukis.tulisan.typeface = Huruf.TEBAL
        lukis.tulisan.color = Gaya.TEKS
        c.drawText(dwi("Peta", "Map"), tombolPeta.centerX(), tombolPeta.centerY() + 4.5f * dp, lukis.tulisan)
        lukis.tulisan.typeface = Huruf.ISI
    }

    /** Tanda kampung: berwarna kerajaan yang dirangkulnya, putih bila merdeka. */
    private fun belahKetupat(c: Canvas, px: Float, py: Float, r: Float, warna: Int) {
        if (!kotak.contains(px, py)) return
        for ((s, w) in listOf(r + 1.2f * dp to Color.BLACK, r to warna)) {
            cat.color = w
            jejak.rewind()
            jejak.moveTo(px, py - s)
            jejak.lineTo(px + s, py)
            jejak.lineTo(px, py + s)
            jejak.lineTo(px - s, py)
            jejak.close()
            c.drawPath(jejak, cat)
        }
    }
    private val jejak = Path()

    companion object {
        /** Lebar petanya tanpa bingkai, dalam dp. */
        const val LEBAR = 112f
        private const val TEPI = 4f
        /** Bingkai daun di sekeliling petanya. */
        private const val TEPI_BILAH = 5f
        /** Jumlah petak yang tampak dari tepi kiri ke tepi kanan, dihitung menurut selisih x - y. */
        private const val BENTANG = 260f
        private val KITA = Color.rgb(70, 190, 255)
        private val LAWAN = Color.rgb(235, 60, 50)
    }
}
