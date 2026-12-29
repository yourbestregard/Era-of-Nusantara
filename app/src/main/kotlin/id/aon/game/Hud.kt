package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Typeface
import id.aon.inti.Sumber
import id.aon.inti.Tim
import kotlin.math.abs

/**
 * Antarmuka di atas permainan: bar sumber daya, waktu, kekuatan kerajaan kita dan satu lawan, pesan,
 * serta letak tombol di bawah layar. Hanya menggambar; tidak menyimpan keadaan permainan.
 */
class Hud(private val dp: Float, private val lukis: Lukis) {
    class Isi(
        /** Kayu, makanan, emas, batu (urutan [id.aon.inti.Sumber]), lalu penduduk. */
        val stok: List<String>,
        /** Banyak pengumpul tiap sumber daya, urutannya seperti [stok]. */
        val pengumpul: List<Int>,
        val waktu: String,
        /** Siang atau malam dan musimnya, di bawah waktu. */
        val paruhHari: String,
        val kita: String,
        val zamanKita: String,
        val kekuatanKita: Int,
        val lawan: String,
        val zamanLawan: String,
        val kekuatanLawan: Int,
    )

    /** Tombol menu di ujung kanan bar sumber daya. */
    val tombolMenu = RectF()
    /** Tombol obrolan, hanya saat bermain bersama. */
    val tombolObrolan = RectF()
    /** Pembuka layar statistik, di kiri jam lama bermain. */
    val tombolStatistik = RectF()
    /** Tempat ucapan yang sedang melayang; kosong bila tidak ada. */
    val kotakUcapan = RectF()
    /** Tombol kecepatan: 0 = jeda (||), 1 = normal (1x), 2 = 2x, 3 = 3x. */
    val tombolKecepatan = List(4) { RectF() }
    private val bar = RectF()
    private val adu = RectF()
    private val pil = RectF()
    private val pilLama = RectF()
    private val bentuk = Path()

    /** Tepi bawah kedua bar. */
    val bawah get() = adu.bottom
    /** Tepi bawah deret tombol kecepatan dan jam lama bermain. */
    val bawahKecepatan get() = pilLama.bottom
    var kananKecepatan = 0f
        private set
    fun diJam(x: Float, y: Float) = pilLama.contains(x, y)
    /** Di nama lawan, bagian kanan bar kedua. */
    fun diLawan(x: Float, y: Float) = adu.contains(x, y) && x > adu.centerX() + 30 * dp
    /** Di nama kerajaan kita, bagian kiri bar kedua. */
    fun diKita(x: Float, y: Float) = adu.contains(x, y) && x < adu.centerX() - 30 * dp
    /** Tepi kiri dan kanan bar. */
    val kiri get() = bar.left
    val kanan get() = bar.right

    fun gambarAtas(c: Canvas, lebarLayar: Float, atasAman: Float, isi: Isi) {
        val atas = atasAman + 6 * dp
        // Layar lebar: semuanya sebaris di sebelah kiri minimap, supaya petanya lebih lega.
        val sebaris = lebarLayar >= LEBAR_SEBARIS * dp
        val stok: Float
        if (sebaris) {
            bar.set(8 * dp, atas, minOf(lebarLayar - (Minimap.LEBAR + 30) * dp, 768 * dp), atas + 42 * dp)
            tombolMenu.set(bar.right - 56 * dp, bar.top, bar.right - 14 * dp, bar.bottom)
            stok = minOf(330 * dp, bar.width() * 0.46f)
            adu.set(bar.left + stok + 14 * dp, bar.top, tombolMenu.left - 2 * dp, bar.bottom)
        } else {
            val lebar = minOf(lebarLayar - 12 * dp, 440 * dp)
            val x = (lebarLayar - lebar) / 2
            bar.set(x, atas, x + lebar, atas + 42 * dp)
            tombolMenu.set(bar.right - 52 * dp, bar.top, bar.right - 12 * dp, bar.bottom)
            stok = tombolMenu.left - bar.left - 17 * dp
            adu.set(x, bar.bottom + 6 * dp, x + lebar, bar.bottom + 48 * dp)
        }
        Gaya.panel(c, lukis.cat, bar, dp)
        Gaya.lubang(c, lukis.cat, bar, dp)
        if (!sebaris) {
            Gaya.panel(c, lukis.cat, adu, dp)
            Gaya.lubang(c, lukis.cat, adu, dp)
        }
        val kolom = stok / 5
        for ((i, nilai) in isi.stok.withIndex()) {
            val kx = bar.left + 18 * dp + kolom * i
            ikon(c, i, kx + 8 * dp, bar.centerY())
            // Di bawah persediaannya: banyak yang sedang mengumpulkannya.
            val n = isi.pengumpul.getOrNull(i)
            tulis(c, nilai, kx + 20 * dp, bar.centerY() + (if (n == null) 5 else 0) * dp, 14f, Gaya.TEKS, Paint.Align.LEFT, kolom - 23 * dp, true)
            if (n == null) continue
            orang(c, kx + 24.5f * dp, bar.centerY() + 9.5f * dp, 0.6f * dp, Gaya.REDUP)
            tulis(c, "$n", kx + 31 * dp, bar.centerY() + 13.5f * dp, 11.5f, Gaya.REDUP, Paint.Align.LEFT, kolom - 34 * dp, true)
        }
        lukis.cat.color = Gaya.BINGKAI
        if (sebaris) c.drawRect(adu.left - 2 * dp, bar.top + 8 * dp, adu.left - dp, bar.bottom - 8 * dp, lukis.cat)
        lukis.cat.color = Gaya.AKSEN
        for (i in -1..1) {
            val y = tombolMenu.centerY() + i * 6 * dp
            c.drawRect(tombolMenu.centerX() - 9 * dp, y - 1.25f * dp, tombolMenu.centerX() + 9 * dp, y + 1.25f * dp, lukis.cat)
        }

        val tepi = (if (sebaris) 8 else 20) * dp
        val sisi = adu.width() / 2 - 44 * dp - tepi
        pihak(c, isi.kita, isi.zamanKita, isi.kekuatanKita, adu.left + tepi, Paint.Align.LEFT, Gaya.KITA, sisi)
        // Sandbox tidak punya lawan: sisi kanan dan perbandingan kekuatan tidak digambar.
        val adaLawan = isi.lawan.isNotEmpty()
        if (adaLawan) pihak(c, isi.lawan, isi.zamanLawan, isi.kekuatanLawan, adu.right - tepi, Paint.Align.RIGHT, Gaya.LAWAN, sisi)
        tulis(c, isi.waktu, adu.centerX(), adu.top + 20 * dp, 19f, Gaya.TEKS, Paint.Align.CENTER, 82 * dp, huruf = Huruf.JUDUL)
        tulis(c, isi.paruhHari, adu.centerX(), adu.top + 32 * dp, 10f, Gaya.REDUP, Paint.Align.CENTER, 82 * dp)
        if (!adaLawan) return
        // Perbandingan kekuatan: biru milik kita, merah lawan.
        val jumlah = (isi.kekuatanKita + isi.kekuatanLawan).coerceAtLeast(1)
        val a = adu.left + tepi
        val b = adu.right - tepi
        val tengah = a + (b - a) * isi.kekuatanKita / jumlah
        val y = adu.bottom - 6 * dp
        lukis.cat.color = Gaya.KITA
        c.drawRect(a, y, tengah, y + 3 * dp, lukis.cat)
        lukis.cat.color = Gaya.LAWAN
        c.drawRect(tengah, y, b, y + 3 * dp, lukis.cat)
    }

    /** Satu bilah berisi empat ruas kecepatan (jeda, 1x, 2x, 3x) di kiri, dan lama bermain di baris yang sama. */
    fun gambarKecepatan(c: Canvas, aktif: Int, lama: String) {
        val lebar = 40 * dp
        val atas = adu.bottom + 6 * dp
        for ((i, r) in tombolKecepatan.withIndex()) r.set(bar.left + i * lebar, atas, bar.left + (i + 1) * lebar, atas + TINGGI_KEDUA * dp)
        kananKecepatan = tombolKecepatan.last().right
        ruas(c, tombolKecepatan, aktif)
        for ((i, r) in tombolKecepatan.withIndex()) {
            val warna = if (i == aktif) Gaya.TERANG else Gaya.TEKS
            val cx = r.centerX()
            val cy = r.centerY()
            when (i) {
                0 -> {
                    lukis.cat.color = warna
                    c.drawRect(cx - 5.5f * dp, cy - 6.5f * dp, cx - 1.8f * dp, cy + 6.5f * dp, lukis.cat)
                    c.drawRect(cx + 1.8f * dp, cy - 6.5f * dp, cx + 5.5f * dp, cy + 6.5f * dp, lukis.cat)
                }
                1 -> bidang(c, warna, cx - 4.5f * dp, cy - 7 * dp, cx + 7 * dp, cy, cx - 4.5f * dp, cy + 7 * dp)
                else -> tulis(c, "${i}×", cx, cy + 5 * dp, 14f, warna, Paint.Align.CENTER, lebar - 6 * dp, true)
            }
        }
        gambarLama(c, lama, atas)
    }

    /** Beberapa tombol berdempetan di satu bilah; ruas [nyala] merah. */
    private fun ruas(c: Canvas, kotak: List<RectF>, nyala: Int) {
        pil.set(kotak.first())
        pil.union(kotak.last())
        Gaya.panel(c, lukis.cat, pil, dp)
        val r = kotak.getOrNull(nyala) ?: return
        lukis.cat.color = Gaya.UTAMA
        c.drawRect(r.left + dp, r.top + dp, r.right - dp, r.bottom - dp, lukis.cat)
    }

    /**
     * Pengganti tombol kecepatan saat bermain bersama: tombol obrolan dan [status] di kiri, lama bermain
     * di kanan. [belumDibaca] = banyaknya ucapan yang belum dibaca.
     */
    fun gambarStatus(c: Canvas, status: String, lama: String, belumDibaca: Int) {
        val atas = adu.bottom + 6 * dp
        val tinggi = TINGGI_KEDUA * dp
        for (r in tombolKecepatan) r.setEmpty()
        tombolObrolan.set(bar.left, atas, bar.left + 48 * dp, atas + tinggi)
        lukis.tulisan.textSize = 12 * dp
        val kiri = tombolObrolan.right + 4 * dp
        // Di layar lebar lamanya menempel sesudah status; selain itu di ujung kanan.
        val lebar = minOf(lukis.tulisan.measureText(status) + 22 * dp, bar.right - (LEBAR_LAMA + LEBAR_STATISTIK + 12) * dp - kiri)
        pil.set(kiri, atas, kiri + lebar, atas + tinggi)
        kananKecepatan = pil.right
        Gaya.panel(c, lukis.cat, pil, dp)
        tulis(c, status, pil.centerX(), pil.centerY() + 4.5f * dp, 12f, Gaya.TEKS, Paint.Align.CENTER, lebar - 14 * dp)
        gambarLama(c, lama, atas)
        gambarTombolObrolan(c, belumDibaca)
    }

    fun gambarTombolObrolan(c: Canvas, belumDibaca: Int) {
        val r = tombolObrolan
        val isi = if (belumDibaca > 0) Gaya.UTAMA else Gaya.PANEL
        Gaya.panel(c, lukis.cat, r, dp, isi)
        IkonObrolan.gambar(c, lukis.cat, if (belumDibaca > 0) r.centerX() - 8 * dp else r.centerX(), r.centerY(), 0.9f * dp, Gaya.diAtas(isi), isi)
        if (belumDibaca > 0) tulis(c, if (belumDibaca > 9) "9+" else "$belumDibaca", r.right - 12 * dp, r.centerY() + 5 * dp, 14f, Gaya.TERANG, lebar = 18 * dp, tebal = true)
    }

    /** Satu ucapan yang melayang; [warna] = kerajaan pengirimnya, [tampak] 0..1 selagi masuk dan keluar dari tepi kiri. */
    class Melayang(val nama: String, val isi: String, val warna: Int, val tampak: Float)

    /**
     * Ucapan yang baru datang di kiri, yang terbaru paling bawah: mulai dari [batas] ke bawah, atau
     * berakhir di sana bila [dariBawah]. Isinya utuh supaya obrolannya tidak perlu dibuka; bila melewati
     * [tinggiMaks], yang lama tidak ditampilkan.
     */
    fun gambarUcapan(c: Canvas, batas: Float, dariBawah: Boolean, lebarMaks: Float, tinggiMaks: Float, isi: List<Melayang>) {
        kotakUcapan.setEmpty()
        val t = lukis.tulisan
        val baris = 19 * dp
        val pinggir = 14 * dp
        val dalam = lebarMaks - 34 * dp
        val muat = maxOf(1, ((tinggiMaks - pinggir) / baris).toInt())
        var sisa = tinggiMaks
        val tampil = ArrayList<Triple<Melayang, Float, List<String>>>()
        for (u in isi.asReversed()) {
            t.textSize = UKURAN_UCAPAN * dp
            t.typeface = Huruf.TEBAL
            val lebarNama = minOf(t.measureText(u.nama + ": "), dalam)
            t.typeface = Huruf.ISI
            val potongan = bungkus(u.isi, dalam - lebarNama, dalam, muat)
            val tinggi = pinggir + baris * potongan.size + 5 * dp
            if (tinggi > sisa && tampil.isNotEmpty()) break
            sisa -= tinggi
            tampil.add(0, Triple(u, lebarNama, potongan))
        }
        var y = if (dariBawah) batas - (tinggiMaks - sisa) else batas
        for ((u, lebarNama, potongan) in tampil) {
            t.textSize = UKURAN_UCAPAN * dp
            val lebar = potongan.withIndex().maxOf { (i, b) -> t.measureText(b) + if (i == 0) lebarNama else 0f } + 34 * dp
            val x = 6 * dp - (1f - u.tampak) * (lebar + 6 * dp)
            pil.set(x, y, x + lebar, y + pinggir + baris * potongan.size)
            Gaya.panel(c, lukis.cat, pil, dp, Gaya.TOMBOL, Gaya.AKSEN)
            lukis.cat.color = u.warna
            c.drawCircle(pil.left + 13 * dp, pil.top + 16.5f * dp, 5 * dp, lukis.cat)
            val kiri = pil.left + 24 * dp
            tulis(c, "${u.nama}: ", kiri, pil.top + 22 * dp, UKURAN_UCAPAN, Gaya.AKSEN, Paint.Align.LEFT, lebarNama, true)
            for ((i, b) in potongan.withIndex()) {
                tulis(c, b, if (i == 0) kiri + lebarNama else kiri, pil.top + 22 * dp + i * baris, UKURAN_UCAPAN, Gaya.TEKS, Paint.Align.LEFT)
            }
            if (kotakUcapan.isEmpty) kotakUcapan.set(pil) else kotakUcapan.union(pil)
            y = pil.bottom + 5 * dp
        }
    }

    /** Potong [isi] di spasi, baris pertama selebar [awal] dan berikutnya [ruang]; lebih dari [maks] baris diakhiri titik-titik. */
    fun bungkus(isi: String, awal: Float, ruang: Float, maks: Int): List<String> {
        val baris = ArrayList<String>()
        var sisa = isi.trim()
        while (true) {
            val muat = lukis.tulisan.breakText(sisa, true, if (baris.isEmpty()) awal else ruang, null)
            if (muat >= sisa.length) break
            if (baris.size == maks - 1) return baris + (sisa.take(maxOf(0, muat - 1)).trimEnd() + "…")
            val spasi = sisa.lastIndexOf(' ', muat)
            // Kata pertama yang tidak muat di samping nama pindah ke baris berikutnya.
            val potong = if (spasi > 0) spasi else if (baris.isEmpty()) 0 else maxOf(1, muat)
            baris.add(sisa.take(potong))
            sisa = sisa.substring(potong).trimStart()
        }
        return baris + sisa
    }

    private fun gambarLama(c: Canvas, lama: String, atas: Float) {
        // Di ujung kanan bilahnya; bila bilahnya sangat lebar, cukup di sebelah tombol kecepatan.
        val kanan = if (adu.top == bar.top) kananKecepatan + (LEBAR_LAMA + LEBAR_STATISTIK + 12) * dp else bar.right
        pilLama.set(kanan - LEBAR_LAMA * dp, atas, kanan, atas + TINGGI_KEDUA * dp)
        Gaya.panel(c, lukis.cat, pilLama, dp)
        tulis(c, lama, pilLama.centerX(), pilLama.centerY() + 5 * dp, 14f, Gaya.TEKS, Paint.Align.CENTER, pilLama.width() - 10 * dp, true)
        tombolStatistik.set(pilLama.left - (LEBAR_STATISTIK + 6) * dp, atas, pilLama.left - 6 * dp, pilLama.bottom)
    }

    /** Tiga batang seperti grafik; merah selagi ada tawaran damai yang belum dijawab. */
    fun gambarTombolStatistik(c: Canvas, adaTawaran: Boolean) {
        val r = tombolStatistik
        val isi = if (adaTawaran) Gaya.UTAMA else Gaya.PANEL
        Gaya.panel(c, lukis.cat, r, dp, isi)
        lukis.cat.color = Gaya.diAtas(isi)
        val dasar = r.centerY() + 8 * dp
        for ((i, t) in floatArrayOf(7f, 16f, 11.5f).withIndex()) {
            val x = r.centerX() + (i - 1) * 8 * dp
            c.drawRect(x - 2.7f * dp, dasar - t * dp, x + 2.7f * dp, dasar, lukis.cat)
        }
    }

    private fun pihak(c: Canvas, nama: String, zaman: String, kekuatan: Int, x: Float, rata: Paint.Align, warna: Int, lebar: Float) {
        val kiriKe = rata == Paint.Align.LEFT
        tulis(c, nama, x, adu.top + 16 * dp, 13f, warna, rata, lebar, true)
        // Pedang dan angka kekuatan, lalu nama zaman.
        val px = if (kiriKe) x + 6 * dp else x - 6 * dp
        pedang(c, px, adu.top + 26 * dp)
        val angka = kekuatan.toString()
        val xAngka = if (kiriKe) x + 15 * dp else x - 15 * dp
        tulis(c, angka, xAngka, adu.top + 31 * dp, 14f, Gaya.TEKS, rata, 56 * dp, true)
        val geser = lukis.tulisan.apply { textSize = 14 * dp }.measureText(angka) + 24 * dp
        tulis(c, zaman, if (kiriKe) x + geser else x - geser, adu.top + 31 * dp, 10f, Gaya.REDUP, rata, lebar - geser)
    }

    /**
     * Pesan singkat di bawah deret kecepatan, tidak melewati [batas] (tepi minimap) dan jadi dua
     * baris bila panjang; [pekat] 0..1 untuk memudarkannya. Hasilnya tepi bawah yang terpakai.
     */
    fun gambarPesan(c: Canvas, lebarLayar: Float, batas: Float, pesan: String, pekat: Float): Float {
        if (pekat <= 0f || pesan.isEmpty()) return bawahKecepatan
        lukis.tulisan.textSize = 12 * dp
        val ruang = batas - 6 * dp
        var baris = listOf(pesan)
        if (lukis.tulisan.measureText(pesan) + 22 * dp > ruang) {
            // Dipotong di spasi yang paling dekat ke tengah.
            val potong = pesan.indices.filter { pesan[it] == ' ' }.minByOrNull { abs(it - pesan.length / 2) }
            if (potong != null) baris = listOf(pesan.take(potong), pesan.drop(potong + 1))
            val isi = ruang - 16 * dp
            if (baris.any { lukis.tulisan.measureText(it) > isi * 1.1f }) baris = bungkus(pesan, isi, isi, 4)
        }
        val lebar = minOf(baris.maxOf { lukis.tulisan.measureText(it) } + 22 * dp, ruang)
        val kanan = minOf((lebarLayar + lebar) / 2, batas)
        pil.set(kanan - lebar, bawahKecepatan + 7 * dp, kanan, bawahKecepatan + (15 + 16 * baris.size) * dp)
        val alfa = (255 * pekat).toInt()
        Gaya.panel(c, lukis.cat, pil, dp, alfa = alfa)
        val warna = Color.argb(alfa, Color.red(Gaya.TEKS), Color.green(Gaya.TEKS), Color.blue(Gaya.TEKS))
        for ((i, isi) in baris.withIndex()) {
            tulis(c, isi, pil.centerX(), pil.top + (16 + 16 * i) * dp, 12f, warna, Paint.Align.CENTER, lebar - 16 * dp)
        }
        return pil.bottom
    }

    /**
     * Letakkan tombol pilihan di kiri bawah dan tombol aksi di atasnya; di layar lebar
     * keduanya sebaris. Semua ukuran mengikuti lebar layar.
     */
    fun tataTombol(lebar: Float, tinggi: Float, pilihan: List<RectF>, aksi: List<RectF>, bergambar: Boolean, berbiaya: Boolean) {
        val celah = 6 * dp
        val dasar = tinggi - 14 * dp
        // Pilihan satu bilah berdempetan; saat tegak ruasnya lebih lebar supaya mudah diketuk.
        val lp = (if (lebar > tinggi) 58 else 76) * dp
        val lebarPilihan = pilihan.size * lp
        val penuh = (if (bergambar) 62 else 132) * dp
        fun muat(ruang: Float, n: Int) = if (n == 0) 0f else minOf((ruang - celah * (n - 1)) / n, penuh)
        // Tombol bergambar boleh sedikit mengecil supaya tetap sebaris di layar lebar.
        // Saat mendatar deretnya berhenti sebelum tombol samping di tepi kanan.
        val kanan = lebar - (if (lebar > tinggi) 58 else 6) * dp
        val sisa = muat(kanan - lebarPilihan - 30 * dp, aksi.size)
        val sebaris = lebar > tinggi && (aksi.isEmpty() || sisa >= (if (bergambar) penuh * 0.8f else penuh))
        // Saat tegak bilah pilihannya selalu di tengah bawah. Tombol yang banyak dibagi dua deret supaya tetap mudah diketuk.
        val deret = if (!sebaris && muat(kanan - 6 * dp, aksi.size) < (if (bergambar) penuh * 0.8f else 84 * dp)) 2 else 1
        val kolom = (aksi.size + deret - 1) / deret
        val la = if (sebaris) sisa else muat(kanan - 6 * dp, kolom)
        val ta = if (bergambar) la + (if (berbiaya) 24 else 12) * dp else 46 * dp
        val lebarAksi = if (kolom == 0) 0f else kolom * (la + celah) - celah
        var x = if (sebaris) 8 * dp else (lebar - lebarPilihan) / 2
        for (r in pilihan) {
            r.set(x, dasar - TINGGI_PILIHAN * dp, x + lp, dasar)
            x += lp
        }
        x = minOf((lebar - lebarAksi) / 2, kanan - lebarAksi)
        if (sebaris) x = maxOf(x, 8 * dp + lebarPilihan + 16 * dp)
        val bawahAksi = if (sebaris) dasar else dasar - (TINGGI_PILIHAN + 8) * dp
        for ((i, r) in aksi.withIndex()) {
            val kiri = x + i % kolom * (la + celah)
            val bawah = bawahAksi - (deret - 1 - i / kolom) * (ta + celah)
            r.set(kiri, bawah - ta, kiri + la, bawah)
        }
    }

    fun gambarTombol(c: Canvas, r: RectF, isi: Int) = Gaya.panel(c, lukis.cat, r, dp, isi)

    /** Tombol batal di samping bangunan yang sedang ditempatkan. */
    fun gambarSilang(c: Canvas, r: RectF) {
        gambarTombol(c, r, Gaya.UTAMA)
        ikonPilihan(c, 3, r.centerX(), r.centerY(), Gaya.TERANG, 1.35f)
    }

    /** Tombol setuju di sampingnya; hijau hanya bila bangunannya bisa didirikan di situ. */
    fun gambarCeklis(c: Canvas, r: RectF, bisa: Boolean) {
        gambarTombol(c, r, if (bisa) Perabot.SIAP else Gaya.MATI)
        val cat = lukis.cat
        cat.color = if (bisa) Gaya.TERANG else Gaya.REDUP
        cat.style = Paint.Style.STROKE
        cat.strokeWidth = 3.4f * dp
        bentuk.rewind()
        bentuk.moveTo(r.centerX() - 10 * dp, r.centerY() + 0.5f * dp)
        bentuk.lineTo(r.centerX() - 3 * dp, r.centerY() + 7.5f * dp)
        bentuk.lineTo(r.centerX() + 10.5f * dp, r.centerY() - 7.5f * dp)
        c.drawPath(bentuk, cat)
        cat.style = Paint.Style.FILL
    }

    /**
     * Bilah kecil bertulisan [isi] di bawah [tombol], atau di atasnya bila di bawah akan menutupi salah satu
     * [titik] (x, y) yang masih bisa ditarik; tidak melewati [kanan].
     */
    fun gambarLabel(c: Canvas, isi: String, tombol: RectF, kanan: Float, titik: List<Pair<Float, Float>>) {
        lukis.tulisan.textSize = 12 * dp
        val lebar = lukis.tulisan.measureText(isi) + 16 * dp
        val x = minOf(tombol.left, kanan - lebar)
        pil.set(x, tombol.bottom + 5 * dp, x + lebar, tombol.bottom + 25 * dp)
        val sela = 10 * dp
        if (titik.any { (tx, ty) -> tx in pil.left - sela..pil.right + sela && ty in pil.top - sela..pil.bottom + sela }) pil.offset(0f, -tombol.height() - 30 * dp)
        Gaya.panel(c, lukis.cat, pil, dp)
        tulis(c, isi, pil.centerX(), pil.centerY() + 4.5f * dp, 12f, Gaya.TEKS)
    }

    /** Bilah pilihan di kiri bawah: warga, pasukan, blok, dan batal; ruas [nyala] merah, -1 = tidak ada. */
    fun gambarPilihan(c: Canvas, kotak: List<RectF>, nama: List<String>, nyala: Int) {
        ruas(c, kotak, nyala)
        for ((i, r) in kotak.withIndex()) {
            val warna = if (i == nyala) Gaya.TERANG else Gaya.TEKS
            ikonPilihan(c, i, r.centerX(), r.top + 17 * dp, warna)
            tulis(c, nama[i], r.centerX(), r.bottom - 7 * dp, 13f, warna, lebar = r.width() - 6 * dp, tebal = true)
        }
    }

    /** Ikon 20 dp: 0 warga bercaping, 1 dua pedang bersilang, 2 bingkai pilihan, 3 silang. */
    private fun ikonPilihan(c: Canvas, i: Int, x: Float, y: Float, warna: Int, besar: Float = 1f) {
        val cat = lukis.cat
        val u = besar * dp
        cat.color = warna
        cat.strokeWidth = 2.2f * u
        when (i) {
            0 -> {
                bidang(c, warna, x, y - 10 * u, x + 10 * u, y - 3 * u, x - 10 * u, y - 3 * u)
                c.drawArc(x - 4 * u, y - 7 * u, x + 4 * u, y + 2 * u, 0f, 180f, true, cat)
                bidang(c, warna, x - 8 * u, y + 9 * u, x - 5 * u, y + 4 * u, x + 5 * u, y + 4 * u, x + 8 * u, y + 9 * u)
            }
            1 -> for (s in intArrayOf(-1, 1)) {
                c.drawLine(x - s * 6 * u, y + 6 * u, x + s * 9 * u, y - 9 * u, cat)
                c.drawLine(x - s * 8 * u, y + 2 * u, x - s * 2 * u, y + 8 * u, cat)
                c.drawLine(x - s * 6 * u, y + 6 * u, x - s * 9 * u, y + 9 * u, cat)
            }
            2 -> {
                for (sx in intArrayOf(-1, 1)) for (sy in intArrayOf(-1, 1)) {
                    c.drawLine(x + sx * 9 * u, y + sy * 10 * u, x + sx * 9 * u, y + sy * 4 * u, cat)
                    c.drawLine(x + sx * 10 * u, y + sy * 9 * u, x + sx * 4 * u, y + sy * 9 * u, cat)
                }
                for (k in -1..1) c.drawCircle(x + k * 4 * u, y + (if (k == 0) -2.5f else 2.5f) * u, 2 * u, cat)
            }
            else -> for (s in intArrayOf(-1, 1)) c.drawLine(x - s * 7 * u, y - 7 * u, x + s * 7 * u, y + 7 * u, cat)
        }
    }

    /** Tulisan yang dikecilkan bila melebihi [lebar]. */
    /** Huruf tim di kotak kecil berwarna timnya, bertepi kanan di [kanan] dan bertengah di [y]; mengembalikan lebarnya, 0 bila netral. */
    fun tandaTim(c: Canvas, tim: Int, kanan: Float, y: Float): Float {
        if (tim == Tim.NETRAL) return 0f
        val r = 7 * dp
        lukis.cat.color = RupaTim.warna(tim)
        c.drawRoundRect(kanan - 2 * r, y - r, kanan, y + r, 4 * dp, 4 * dp, lukis.cat)
        tulis(c, Tim.huruf(tim), kanan - r, y + 4 * dp, 11f, Gaya.diAtas(RupaTim.warna(tim)), tebal = true)
        return 2 * r
    }

    fun tulis(
        c: Canvas, isi: String, x: Float, y: Float, ukuran: Float, warna: Int,
        rata: Paint.Align = Paint.Align.CENTER, lebar: Float = Float.MAX_VALUE, tebal: Boolean = false,
        huruf: Typeface = if (tebal) Huruf.TEBAL else Huruf.ISI,
    ) {
        val t = lukis.tulisan
        t.textSize = ukuran * dp
        t.typeface = huruf
        val w = t.measureText(isi)
        if (w > lebar && lebar > 0f) t.textSize = ukuran * dp * lebar / w
        t.color = warna
        t.textAlign = rata
        c.drawText(isi, x, y, t)
        t.textAlign = Paint.Align.CENTER
        t.typeface = Huruf.ISI
    }

    /** Biaya berupa ikon kecil dan angka, berpusat di (x, y); [untung] = yang didapat, ditandai tambah. */
    fun gambarBiaya(c: Canvas, biaya: List<Pair<Sumber, Int>>, x: Float, y: Float, lebar: Float, warna: Int, untung: Boolean = false) {
        fun angka(n: Int) = if (untung) "+$n" else "$n"
        val t = lukis.tulisan
        t.textSize = 9.5f * dp
        val ruas = biaya.map { 11 * dp + t.measureText(angka(it.second)) }
        val jumlah = ruas.sum() + (biaya.size - 1) * 5 * dp
        val skala = minOf(1f, lebar / jumlah)
        c.save()
        c.scale(skala, skala, x, y)
        var kiri = x - jumlah / 2
        for ((i, b) in biaya.withIndex()) {
            c.save()
            c.translate(kiri + 5 * dp, y)
            c.scale(0.6f, 0.6f)
            ikon(c, b.first.ordinal, 0f, 0f)
            c.restore()
            tulis(c, angka(b.second), kiri + 11 * dp, y + 3.4f * dp, 9.5f, warna, Paint.Align.LEFT)
            kiri += ruas[i] + 5 * dp
        }
        c.restore()
    }

    private fun bidang(c: Canvas, warna: Int, vararg titik: Float) {
        bentuk.rewind()
        bentuk.moveTo(titik[0], titik[1])
        for (i in 2 until titik.size step 2) bentuk.lineTo(titik[i], titik[i + 1])
        bentuk.close()
        lukis.cat.color = warna
        c.drawPath(bentuk, lukis.cat)
    }

    /** Seperti [bidang], dengan tepi tinta supaya warna yang mirip daunnya tetap terbaca. */
    private fun benda(c: Canvas, warna: Int, vararg titik: Float) {
        bidang(c, warna, *titik)
        bertepi { c.drawPath(bentuk, it) }
    }

    private inline fun bertepi(gambar: (Paint) -> Unit) {
        val cat = lukis.cat
        cat.style = Paint.Style.STROKE
        cat.strokeJoin = Paint.Join.ROUND
        cat.strokeWidth = 1.2f * dp
        cat.color = Gaya.TEKS
        gambar(cat)
        cat.style = Paint.Style.FILL
    }

    /** Ikon 16 dp berpusat di (x, y): 0 kayu, 1 makanan, 2 emas, 3 batu, 4 penduduk. */
    private fun ikon(c: Canvas, i: Int, x: Float, y: Float) {
        val cat = lukis.cat
        val u = dp
        when (i) {
            0 -> {
                benda(c, Color.rgb(140, 90, 48), x - 8 * u, y + u, x + 3 * u, y - 6 * u, x + 7 * u, y, x - 4 * u, y + 7 * u)
                cat.color = Color.rgb(236, 196, 138)
                c.drawCircle(x + 4.5f * u, y - 3 * u, 3.6f * u, cat)
                bertepi { c.drawCircle(x + 4.5f * u, y - 3 * u, 3.6f * u, it) }
                cat.color = Color.rgb(140, 90, 48)
                c.drawCircle(x + 4.5f * u, y - 3 * u, 1.4f * u, cat)
            }
            1 -> {
                benda(c, Color.rgb(238, 184, 52), x - u, y + 8 * u, x - 7 * u, y - 4 * u, x, y + u, x, y - 8 * u,
                    x + u, y + u, x + 7 * u, y - 4 * u, x + u, y + 8 * u)
                cat.color = Color.rgb(150, 62, 40)
                c.drawRect(x - 3 * u, y + 3 * u, x + 3 * u, y + 5.5f * u, cat)
            }
            2 -> {
                cat.color = Color.rgb(240, 186, 56)
                c.drawCircle(x, y, 7 * u, cat)
                bertepi { c.drawCircle(x, y, 7 * u, it) }
                cat.color = Color.rgb(255, 224, 130)
                c.drawCircle(x, y, 4.5f * u, cat)
                cat.color = Color.rgb(150, 100, 20)
                c.drawRect(x - 1.5f * u, y - 1.5f * u, x + 1.5f * u, y + 1.5f * u, cat)
            }
            3 -> {
                bidang(c, Color.rgb(140, 142, 148), x - 8 * u, y + 6 * u, x - 5 * u, y - 3 * u, x + u, y - 7 * u,
                    x + 7 * u, y - u, x + 8 * u, y + 6 * u)
                bidang(c, Color.rgb(206, 208, 212), x - 5 * u, y - 3 * u, x + u, y - 7 * u, x + 2 * u, y + u)
                bentuk.rewind()
                bentuk.moveTo(x - 8 * u, y + 6 * u)
                bentuk.lineTo(x - 5 * u, y - 3 * u)
                bentuk.lineTo(x + u, y - 7 * u)
                bentuk.lineTo(x + 7 * u, y - u)
                bentuk.lineTo(x + 8 * u, y + 6 * u)
                bentuk.close()
                bertepi { c.drawPath(bentuk, it) }
            }
            else -> orang(c, x, y, u, Gaya.TEKS)
        }
    }

    /** Kepala dan bahu; [u] = 1 dp untuk ikon 16 dp. */
    private fun orang(c: Canvas, x: Float, y: Float, u: Float, warna: Int) {
        lukis.cat.color = warna
        c.drawCircle(x, y - 3.5f * u, 3.6f * u, lukis.cat)
        bidang(c, warna, x - 7 * u, y + 7 * u, x - 4 * u, y + u, x + 4 * u, y + u, x + 7 * u, y + 7 * u)
    }

    private fun pedang(c: Canvas, x: Float, y: Float) {
        val u = dp
        bidang(c, Gaya.TEKS, x + 6 * u, y - 6 * u, x + 5 * u, y - 2 * u, x - u, y + 4 * u, x - 4 * u, y + u, x + 2 * u, y - 5 * u)
        bidang(c, Gaya.AKSEN, x - 6 * u, y - u, x + u, y + 6 * u, x - u, y + 6 * u, x - 6 * u, y + u)
        bidang(c, Gaya.AKSEN, x - 3 * u, y + 2 * u, x - u, y + 4 * u, x - 5 * u, y + 7 * u, x - 6 * u, y + 6 * u)
    }

    private companion object {
        /** Lebih besar daripada pesan permainan, supaya terbaca sekilas di tengah pertempuran. */
        const val UKURAN_UCAPAN = 15f
        /** Mulai selebar ini (dp) sumber daya dan kekuatan muat sebaris. */
        const val LEBAR_SEBARIS = 740
        const val TINGGI_KEDUA = 34
        const val TINGGI_PILIHAN = 50
        const val LEBAR_LAMA = 74
        const val LEBAR_STATISTIK = 48
    }
}
