package id.aon.game

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.net.Uri
import android.os.Build
import android.util.Log
import android.view.MotionEvent
import android.view.View
import android.view.WindowInsets
import id.aon.inti.Dwi
import id.aon.inti.Pembaruan
import id.aon.inti.Tentang
import id.aon.inti.dwi
import id.aon.inti.en
import java.net.HttpURLConnection
import java.net.URL

/**
 * Layar awal: naskah lontar berisi nama game, peta Nusantara, dan jung yang digores, lalu tombolnya.
 * Tegak: semuanya satu kolom. Mendatar: naskahnya di kiri, tombolnya di kanan.
 */
@SuppressLint("ClickableViewAccessibility")
class LayarAwal(
    context: Context,
    private val lanjutkan: () -> Unit,
    private val baru: () -> Unit,
    private val panduan: () -> Unit,
    private val daftarPeta: () -> Unit,
    private val pengaturan: () -> Unit,
) : View(context) {
    private val dp = resources.displayMetrics.density
    private val lukis = Lukis(dp)
    private val hud = Hud(dp, lukis)
    private val gambarPeta = muat("gores_peta")
    private val gambarJung = muat("gores_jung")
    private val catGores = Paint(Paint.FILTER_BITMAP_FLAG)
    private val bilah = RectF()
    private val ruang = RectF()
    private val tombolLanjut = RectF()
    private val tombolBaru = RectF()
    /** Sebaris di bawah kedua tombol besar. */
    private val tombolKecil = listOf(
        Kecil("Cara bermain" en "How to play", aksi = panduan),
        Kecil("Peta buatan" en "Custom maps", aksi = daftarPeta),
        // Pilihan bahasa ada di dalamnya, jadi disebut dalam bahasa yang satunya.
        Kecil("Pengaturan" en "Settings", "Language" en "Bahasa", pengaturan),
    )

    private class Kecil(val judul: Dwi, val bawah: Dwi? = null, val aksi: () -> Unit) { val kotak = RectF() }
    private var atasAman = 0f

    /** Nomor build terpasang, sama dengan yang dipakai Pengaturan. */
    private val terpasang: Long = context.packageManager.getPackageInfo(context.packageName, 0).let {
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= 28) it.longVersionCode else it.versionCode.toLong()
    }
    private var sudahCekPembaruan = false

    /** Keterangan permainan yang bisa dilanjutkan; null bila tidak ada. */
    var lanjutan: String? = null
        set(nilai) {
            field = nilai
            invalidate()
        }

    private fun muat(nama: String) = context.assets.open("lontar/$nama.webp").use { BitmapFactory.decodeStream(it)!! }

    override fun onApplyWindowInsets(insets: WindowInsets): WindowInsets {
        @Suppress("DEPRECATION")
        atasAman = insets.systemWindowInsetTop.toFloat()
        invalidate()
        return super.onApplyWindowInsets(insets)
    }

    override fun onTouchEvent(e: MotionEvent): Boolean {
        if (e.actionMasked != MotionEvent.ACTION_UP) return true
        if (lanjutan != null && tombolLanjut.contains(e.x, e.y)) lanjutkan()
        else if (tombolBaru.contains(e.x, e.y)) baru()
        else tombolKecil.firstOrNull { it.kotak.contains(e.x, e.y) }?.aksi?.invoke()
        return true
    }

    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        // Cek sekali sesudah layar awal dipasang, lalu sembunyikan supaya tidak berulang.
        if (!sudahCekPembaruan) {
            sudahCekPembaruan = true
            cekPembaruan()
        }
    }

    override fun onDraw(c: Canvas) {
        c.drawColor(Gaya.KAIN)
        val cat = lukis.cat
        cat.style = Paint.Style.STROKE
        cat.strokeWidth = 2 * dp
        cat.color = Gaya.TALI
        c.drawRect(8 * dp, atasAman + 8 * dp, width - 8 * dp, height - 8 * dp, cat)
        cat.style = Paint.Style.FILL
        val atas = atasAman + 24 * dp
        val bawah = height - 24 * dp
        if (width > height) {
            val tengah = 18 * dp + (width - 36 * dp) * 0.58f
            naskah(c, 18 * dp, atas, tengah - 10 * dp, bawah, keteranganSendiri = false)
            // Tombolnya secukupnya; sisa di atasnya untuk semboyan.
            val puncak = tombol(c, tengah + 10 * dp, width - 18 * dp, bawah, minOf(88 * dp, (bawah - atas) * 0.27f), keterangan = true)
            bilah.set(tengah + 10 * dp, atas, width - 18 * dp, puncak - CELAH * dp)
            Gaya.panel(c, cat, bilah, dp)
            Gaya.lubang(c, cat, bilah, dp, 5f, 13f)
            hud.tulis(c, SEMBOYAN, bilah.centerX(), bilah.centerY() + 6 * dp, 18f, Gaya.TEKS, lebar = bilah.width() - 48 * dp)
        } else {
            val lebar = minOf(width - 36 * dp, 560 * dp)
            val kiri = (width - lebar) / 2
            val puncak = tombol(c, kiri, kiri + lebar, bawah, 64 * dp, keterangan = false)
            naskah(c, kiri, atas, kiri + lebar, puncak - 14 * dp, keteranganSendiri = true)
        }
    }

    /** Periksa rilis uji; bila ada build yang lebih baru, tawarkan membukanya di browser. */
    private fun cekPembaruan() {
        Thread {
            try {
                // Sama dengan tombol pembaruan di Pengaturan: baca versi.txt dari rilis uji.
                val alamat = "$RILIS/versi.txt"
                val sambungan = (URL(alamat).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 15_000
                    readTimeout = 30_000
                    useCaches = false
                }
                val rilis = sambungan.inputStream.bufferedReader().use { Pembaruan.nomor(it.readText()) }
                if (rilis != null) {
                    // Tampilkan bila rilisnya benar-benar lebih baru dari yang terpasang.
                    if (Pembaruan.adaBaru(terpasang, rilis)) {
                        post { tawarkanPembaruan(rilis) }
                    }
                }
            } catch (e: Exception) {
                // Tanpa koneksi atau rilis belum tersedia: diam saja (tombol Periksa di Pengaturan tetap ada).
                if (e is InterruptedException) Thread.currentThread().interrupt()
            }
        }.start()
    }

    private fun tawarkanPembaruan(build: Int) {
        val panelUpdate = Panel(context as android.app.Activity, dwi("Pembaruan tersedia", "Update available"))
        panelUpdate.isi.addView(
            panelUpdate.teks(
                dwi("Tersedia build $build. Setelah terunduh di browser, buka berkasnya untuk memasang.", "Build $build is available. Once your browser has downloaded it, open the file to install it."),
                14f,
            ),
        )
        panelUpdate.tombol(dwi("Unduh di browser", "Download in browser"), utama = true) { panelUpdate.tutup(); bukaUnduhan() }
        panelUpdate.tombol(dwi("Nanti", "Later")) { panelUpdate.tutup() }
        panelUpdate.tampil()
    }

    private fun bukaUnduhan() {
        val alamat = "$RILIS/Kedatuan.apk"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(alamat))
        try {
            context.startActivity(intent)
        } catch (e: Exception) {
            Log.e("LayarAwal", "Tidak bisa membuka browser", e)
        }
    }

    private fun tinggiKecil() = 52 * dp

    /**
     * Bilah-bilah yang diikat dua tali. Isinya melintang di atas celah antarbilah, seperti gambar di
     * naskah lontar. [keteranganSendiri] = bilah terakhir memuat permainan yang tersimpan.
     */
    private fun naskah(c: Canvas, kiri: Float, atas: Float, kanan: Float, bawah: Float, keteranganSendiri: Boolean) {
        val banyak = ((bawah - atas) / (92 * dp)).toInt().coerceIn(3, 6)
        val langkah = (bawah - atas + CELAH * dp) / banyak
        val cat = lukis.cat
        fun tepiAtas(i: Int) = atas + i * langkah
        for (i in 0 until banyak) {
            bilah.set(kiri, tepiAtas(i), kanan, tepiAtas(i) + langkah - CELAH * dp)
            Gaya.panel(c, cat, bilah, dp)
        }
        cat.color = Gaya.TALI
        for (x in floatArrayOf(kiri + 13 * dp, kanan - 13 * dp)) c.drawRect(x - 2 * dp, atas - 14 * dp, x + 2 * dp, bawah + 14 * dp, cat)
        for (i in 0 until banyak) {
            bilah.set(kiri, tepiAtas(i), kanan, tepiAtas(i) + langkah - CELAH * dp)
            Gaya.lubang(c, cat, bilah, dp, 6f, 13f)
        }

        val x = (kiri + kanan) / 2
        val lebar = kanan - kiri - 56 * dp
        fun tengah(i: Int) = tepiAtas(i) + (langkah - CELAH * dp) / 2
        hud.tulis(c, Tentang.NAMA, x, tengah(0) + 21 * dp, 62f, Gaya.TEKS, lebar = lebar, huruf = Huruf.JUDUL)
        var berikut = 1
        if (banyak > 4) hud.tulis(c, SEMBOYAN, x, tengah(berikut++) + 6 * dp, 18f, Gaya.TEKS, lebar = lebar)
        var akhir = banyak
        val keterangan = lanjutan
        if (keteranganSendiri && keterangan != null && banyak > 3) {
            akhir--
            val baris = duaBaris(keterangan, 16f, lebar)
            val y = tengah(akhir) - (baris.size - 1) * 10 * dp
            hud.tulis(c, dwi("Permainan terakhir", "Last game"), x, y - 6 * dp, 13f, Gaya.REDUP, lebar = lebar)
            for ((i, t) in baris.withIndex()) hud.tulis(c, t, x, y + (13 + 19 * i) * dp, 16f, Gaya.TEKS, lebar = lebar)
        }
        if (akhir - berikut >= 2) {
            gores(c, gambarPeta, x, lebar, tepiAtas(berikut), tepiAtas(berikut) + langkah - CELAH * dp)
            berikut++
        }
        gores(c, gambarJung, x, lebar, tepiAtas(berikut), tepiAtas(akhir) - CELAH * dp)
    }

    /** Gambar goresan sebesar mungkin di antara [atas] dan [bawah], paling lebar [lebar]. */
    private fun gores(c: Canvas, b: Bitmap, x: Float, lebar: Float, atas: Float, bawah: Float) {
        val s = minOf(lebar / b.width, (bawah - atas - 6 * dp) / b.height)
        val y = (atas + bawah) / 2
        ruang.set(x - b.width * s / 2, y - b.height * s / 2, x + b.width * s / 2, y + b.height * s / 2)
        c.drawBitmap(b, null, ruang, catGores)
    }

    /** Semua tombol, dari [bawah] ke atas; [keterangan] = permainan tersimpan ditulis di dalam tombolnya. Hasilnya tepi atasnya. */
    private fun tombol(c: Canvas, kiri: Float, kanan: Float, bawah: Float, tinggi: Float, keterangan: Boolean): Float {
        val satu = (kanan - kiri - CELAH * dp * (tombolKecil.size - 1)) / tombolKecil.size
        var y = bawah - tinggiKecil()
        for ((i, t) in tombolKecil.withIndex()) {
            val r = t.kotak
            r.set(kiri + i * (satu + CELAH * dp), y, kiri + i * (satu + CELAH * dp) + satu, bawah)
            // Panduan ditonjolkan selama belum pernah bermain.
            Gaya.panel(c, lukis.cat, r, dp, if (i == 0 && lanjutan == null) Gaya.TOMBOL else Gaya.PANEL)
            val naik = if (t.bawah == null) 0f else 7 * dp
            hud.tulis(c, t.judul.teks, r.centerX(), r.centerY() + 5.5f * dp - naik, 16f, Gaya.TEKS, lebar = r.width() - 12 * dp, tebal = true)
            t.bawah?.let { hud.tulis(c, it.teks, r.centerX(), r.centerY() + 15 * dp, 12f, Gaya.REDUP, lebar = r.width() - 12 * dp) }
        }
        y -= CELAH * dp
        tombolBaru.set(kiri, y - tinggi, kanan, y)
        besar(c, tombolBaru, if (lanjutan == null) dwi("Main", "Play") else dwi("Permainan baru", "New game"), null, Gaya.UTAMA)
        val lama = lanjutan ?: run {
            tombolLanjut.setEmpty()
            return tombolBaru.top
        }
        y = tombolBaru.top - CELAH * dp
        tombolLanjut.set(kiri, y - tinggi, kanan, y)
        besar(c, tombolLanjut, dwi("Lanjutkan permainan", "Continue game"), lama.takeIf { keterangan }, Gaya.PANEL)
        return tombolLanjut.top
    }

    private fun besar(c: Canvas, r: RectF, judul: String, bawah: String?, isi: Int) {
        Gaya.panel(c, lukis.cat, r, dp, isi)
        val warna = Gaya.diAtas(isi)
        val ruang = r.width() - 24 * dp
        val baris = if (bawah == null) emptyList() else duaBaris(bawah, 14f, ruang)
        hud.tulis(c, judul, r.centerX(), r.centerY() + (8 - 8 * baris.size) * dp, 24f, warna, lebar = r.width() - 40 * dp, huruf = Huruf.JUDUL)
        for ((i, t) in baris.withIndex()) hud.tulis(c, t, r.centerX(), r.centerY() + (30 - 8 * baris.size + 16 * i) * dp, 14f, warna, lebar = ruang)
    }

    /** [isi] dalam satu baris selebar [lebar], atau dua bila jauh lebih panjang. */
    private fun duaBaris(isi: String, ukuran: Float, lebar: Float): List<String> {
        lukis.tulisan.textSize = ukuran * dp
        return if (lukis.tulisan.measureText(isi) > lebar * 1.1f) hud.bungkus(isi, lebar, lebar, 2) else listOf(isi)
    }

    private companion object {
        val SEMBOYAN get() = dwi("Dua puluh satu kerajaan, satu Nusantara", "Twenty-one kingdoms, one Nusantara")
        /** Celah antarbilah dan antartombol, dalam dp. */
        const val CELAH = 7
        /** Rilis uji yang sama dengan tombol pembaruan di Pengaturan. */
        const val RILIS = "https://github.com/yourbestregard/Kedatuan/releases/download/uji"
    }
}
