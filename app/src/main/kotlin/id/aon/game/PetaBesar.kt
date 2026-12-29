package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import id.aon.inti.JenisUnit
import id.aon.inti.KameraIso
import id.aon.inti.Permainan
import id.aon.inti.dwi
import id.aon.inti.kampung
import id.aon.inti.saudagar
import id.aon.inti.tim

/**
 * Peta seluruh Nusantara (atau peta buatan yang dimainkan) di atas permainan, dengan daftar kerajaan yang ikut bermain. Ketuk tempat di
 * peta atau nama kerajaan untuk melihat ke sana, atau "Tutup" untuk kembali. Permainan tetap berjalan selama petanya terbuka.
 */
class PetaBesar(
    private val permainan: Permainan, private val rupa: List<RupaKerajaan>,
    private val dp: Float, private val lukis: Lukis, private val hud: Hud,
) {
    var terbuka = false
    private val peta = PetaNusantara(dp, lukis, permainan.peta.lebar, permainan.peta.tinggi)
    private val judul get() = permainan.susunan.petaBuatan?.sebutan ?: dwi("Peta Nusantara", "Map of Nusantara")
    private val tutup = RectF()
    private val baris = List(permainan.banyakPihak) { RectF() }

    private fun titik() = List(permainan.banyakPihak) { n ->
        val k = permainan.kerajaanDari(n)
        PetaNusantara.Titik(
            k.x, k.y, k.nama, rupa[n].warna,
            when {
                permainan.kalah(n) -> PetaNusantara.Peran.RUNTUH
                n == permainan.sudut -> PetaNusantara.Peran.SAYA
                else -> PetaNusantara.Peran.IKUT
            },
        )
    }

    /**
     * Jari turun di ([awalX], [awalY]) dan diangkat di ([x], [y]). Ketuk tempat di peta atau nama kerajaan membawa
     * kamera ke sana; "Tutup" kembali ke tempat semula. Ketukan di tempat kosong tidak berakibat apa-apa.
     */
    fun ketuk(awalX: Float, awalY: Float, x: Float, y: Float, kamera: KameraIso) {
        fun RectF.diketuk() = contains(awalX, awalY) && contains(x, y)
        val diPeta = peta.kotak.diketuk()
        var n = baris.indexOfFirst { it.diketuk() }
        if (n < 0 && diPeta) n = peta.kena(titik(), x, y)
        if (n >= 0) permainan.kerajaanDari(n).let { kamera.atur(it.x, it.y + 1f, kamera.skala) }
        else if (diPeta) kamera.atur(peta.kePetaX(x), peta.kePetaY(y), kamera.skala)
        else if (!tutup.diketuk()) return
        terbuka = false
    }

    fun gambar(c: Canvas, kamera: KameraIso, minimap: Minimap, atasAman: Float) {
        if (!terbuka) return
        val lebar = c.width.toFloat()
        val tinggi = c.height.toFloat()
        c.drawColor(Gaya.KAIN)
        val atas = atasAman + 10 * dp
        hud.tulis(c, judul, 14 * dp, atas + 18 * dp, 22f, Gaya.TERANG, Paint.Align.LEFT, lebar - 110 * dp, huruf = Huruf.JUDUL)
        val sahabat = permainan.kampung.count { it.pemegang == permainan.sudut }
        if (permainan.kampung.isNotEmpty()) hud.tulis(
            c, dwi("◆ kampung: putih = merdeka", "◆ village: white = free") + if (permainan.penonton) "" else dwi(", bersahabat denganmu $sahabat", ", friendly with you $sahabat"),
            14 * dp, atas + 34 * dp, 11.5f, Gaya.TERANG, Paint.Align.LEFT, lebar - 110 * dp,
        )
        if (permainan.peta.selat.isNotEmpty()) hud.tulis(c, dwi("≈ selat bercukai · titik emas = kapal saudagar", "≈ toll strait · gold dot = merchant ship"), 14 * dp, atas + 49 * dp, 11.5f, Gaya.TERANG, Paint.Align.LEFT, lebar - 28 * dp)
        tutup.set(lebar - 88 * dp, atas, lebar - 10 * dp, atas + 36 * dp)
        hud.gambarTombol(c, tutup, Gaya.UTAMA)
        hud.tulis(c, dwi("Tutup", "Close"), tutup.centerX(), tutup.centerY() + 5 * dp, 14f, Gaya.TERANG, tebal = true)

        val mendatar = lebar > tinggi
        val isi = atas + 58 * dp
        // Tegak: daftar di bawah peta. Mendatar: di sebelah kanannya.
        if (mendatar) peta.atur(10 * dp, isi, lebar * 0.62f, tinggi - 14 * dp)
        else {
            // Peta buatan bisa persegi; daftar kerajaannya tetap mendapat tempat di bawahnya.
            val t = lebar * permainan.peta.tinggi / permainan.peta.lebar
            peta.atur(6 * dp, isi, lebar - 6 * dp, isi + t.coerceIn(lebar * 0.5f, maxOf(lebar * 0.5f, (tinggi - isi) * 0.62f)))
        }
        // Pulau dan letak kotanya diketahui semua orang, jadi kabutnya hanya tipis di sini.
        val cat = lukis.cat
        c.save()
        c.clipRect(peta.kotak)
        // Tanda kampung, selat, dan saudagar di bawah nama kerajaan supaya namanya tetap terbaca.
        peta.gambar(c, minimap.medan, titik(), -1) {
            minimap.gambarKabut(c, peta.kotak, 150)
            for (s in permainan.peta.selat) hud.tulis(c, "≈", peta.keLayarX(s.x + 0.5f), peta.keLayarY(s.y + 0.5f) + 4 * dp, 12f, SELAT, tebal = true)
            for (s in permainan.saudagar) s.letak(permainan.waktu).let {
                cat.color = Color.BLACK
                c.drawCircle(peta.keLayarX(it.x), peta.keLayarY(it.y), 2.2f * dp, cat)
                cat.color = LukisDatu.EMAS
                c.drawCircle(peta.keLayarX(it.x), peta.keLayarY(it.y), 1.4f * dp, cat)
            }
            for (k in permainan.kampung) {
                val x = peta.keLayarX(k.x)
                val y = peta.keLayarY(k.y)
                for ((s, w) in listOf(3.6f * dp to Color.BLACK, 2.6f * dp to if (k.pemegang < 0) Color.WHITE else rupa[k.pemegang].warna)) {
                    cat.color = w
                    lukis.segitiga(c, x - s, y, x + s, y, x, y - s)
                    lukis.segitiga(c, x - s, y, x + s, y, x, y + s)
                }
            }
        }
        cat.style = Paint.Style.STROKE
        cat.strokeWidth = 2 * dp
        cat.color = Color.WHITE
        // Yang tampak di layar permainan, digambar sebagai lingkaran di sekitar tempatnya.
        c.drawCircle(peta.keLayarX(kamera.pusatX), peta.keLayarY(kamera.pusatY), 12 * dp, cat)
        // Kapal sendiri yang sedang jauh dari kota tetap mudah ditemukan.
        cat.style = Paint.Style.FILL
        for (w in permainan.warga) if (w.jenis.laut && w.jenis != JenisUnit.PERAHU) {
            cat.color = Color.BLACK
            c.drawCircle(peta.keLayarX(w.x), peta.keLayarY(w.y), 3 * dp, cat)
            cat.color = Color.WHITE
            c.drawCircle(peta.keLayarX(w.x), peta.keLayarY(w.y), 2 * dp, cat)
        }
        cat.style = Paint.Style.STROKE
        minimap.serangan()?.let { (x, y) ->
            cat.color = Color.rgb(255, 60, 40)
            c.drawCircle(peta.keLayarX(x), peta.keLayarY(y), 9 * dp, cat)
        }
        cat.style = Paint.Style.FILL
        c.restore()

        val kiri = if (mendatar) lebar * 0.62f + 10 * dp else 8 * dp
        val mulai = if (mendatar) isi else peta.kotak.bottom + 14 * dp
        val kolom = if (baris.size > (if (mendatar) 8 else 11) || !mendatar && baris.size > 2) 2 else 1
        val perKolom = (baris.size + kolom - 1) / kolom
        val l = (lebar - 8 * dp - kiri - (kolom - 1) * 6 * dp) / kolom
        val t = minOf((tinggi - 12 * dp - mulai) / perKolom, 44 * dp)
        val urut = baris.indices.sortedWith(compareBy({ it != permainan.sudut }, { permainan.kalah(it) }, { -permainan.kekuatan(it) }))
        for ((i, n) in urut.withIndex()) {
            val r = baris[n]
            val x = kiri + i / perKolom * (l + 6 * dp)
            val y = mulai + i % perKolom * t
            r.set(x, y, x + l, y + t - 4 * dp)
            val runtuh = permainan.kalah(n)
            hud.gambarTombol(c, r, if (runtuh) Gaya.MATI else if (n == permainan.sudut) Gaya.TOMBOL else Gaya.PANEL)
            cat.color = Color.BLACK
            c.drawCircle(r.left + 13 * dp, r.centerY(), 6 * dp, cat)
            cat.color = if (runtuh) Gaya.REDUP else rupa[n].warna
            c.drawCircle(r.left + 13 * dp, r.centerY(), 5 * dp, cat)
            val tanda = hud.tandaTim(c, permainan.tim(n), r.right - 6 * dp, r.centerY())
            val ruang = l - 32 * dp - if (tanda > 0f) tanda + 4 * dp else 0f
            val muatDua = t >= 34 * dp
            hud.tulis(
                c, permainan.kerajaanDari(n).nama, r.left + 25 * dp, r.centerY() + (if (muatDua) -2 else 4) * dp, 12f,
                if (runtuh) Gaya.REDUP else Gaya.TEKS, Paint.Align.LEFT, ruang, true,
            )
            val ket = if (runtuh) dwi("runtuh", "fallen") else dwi("${permainan.zaman(n).nama} · kekuatan ${permainan.kekuatan(n)}", "${permainan.zaman(n).nama} · strength ${permainan.kekuatan(n)}")
            if (muatDua) hud.tulis(c, ket, r.left + 25 * dp, r.centerY() + 12 * dp, 10f, Gaya.REDUP, Paint.Align.LEFT, ruang)
        }
    }

    private companion object {
        val SELAT = Color.rgb(170, 224, 244)
    }
}
