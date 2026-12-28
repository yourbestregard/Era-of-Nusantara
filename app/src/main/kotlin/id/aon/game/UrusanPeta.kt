package id.aon.game

import android.app.Activity
import android.text.TextUtils
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import id.aon.inti.GayaPeta
import id.aon.inti.PembangkitPeta
import id.aon.inti.PetaBuatan
import id.aon.inti.Rancangan
import id.aon.inti.StandarPeta
import id.aon.inti.Ubin

/** Jendela yang dipakai halaman peta dan editor: judul dan nama pembuat, standar minimum, kirim, dan peta baru. */
class UrusanPeta(private val layar: Activity, private val koleksi: KoleksiPeta) {
    fun kabar(pesan: String) = Toast.makeText(layar, pesan, Toast.LENGTH_LONG).show()

    /** Minta judul dan nama pembuatnya, lalu serahkan [peta] yang sudah lengkap dengan keduanya. */
    fun tanyaJudul(peta: PetaBuatan, tombol: String, penjelasan: String? = null, lanjut: (PetaBuatan) -> Unit) {
        val panel = Panel(layar, "Judul dan pembuat peta")
        lateinit var judul: EditText
        lateinit var pembuat: EditText
        fun selesai() {
            val j = PetaBuatan.rapikan(judul.text.toString(), PetaBuatan.PANJANG_JUDUL)
            val p = PetaBuatan.rapikan(pembuat.text.toString(), PetaBuatan.PANJANG_PEMBUAT)
            // Batasnya sama dengan di server.
            if (j.length < 3) return kabar("Judul peta paling sedikit 3 huruf")
            if (p.length < 2) return kabar("Isi nama pembuatnya dulu")
            tutupPapanKetik(pembuat)
            koleksi.pembuat = p
            panel.tutup()
            lanjut(peta.dengan(judul = j, pembuat = p))
        }
        judul = panel.isian("Mis. Lembah Tiga Sungai", peta.judul, PetaBuatan.PANJANG_JUDUL) { pembuat.requestFocus() }
        pembuat = panel.isian("Nama yang tampil di bawah judul", peta.pembuat.ifEmpty { koleksi.pembuat }, PetaBuatan.PANJANG_PEMBUAT) { selesai() }
        if (penjelasan != null) panel.isi.addView(panel.teks(penjelasan, 13f, Gaya.REDUP))
        panel.bagian("Judul peta")
        panel.isi.addView(judul)
        panel.bagian("Nama pembuat")
        panel.isi.addView(pembuat)
        panel.tombol(tombol, utama = true) { selesai() }
        panel.tombol("Batal") { panel.tutup() }
        panel.tampil()
    }

    /** Daftar syarat minimum beserta keadaannya; [lengkapi] null = tanpa tombol untuk melengkapinya. */
    fun tampilkanSyarat(syarat: List<StandarPeta.Syarat>, lengkapi: (() -> Unit)?, sunting: (() -> Unit)? = null) {
        val kurang = syarat.count { !it.terpenuhi }
        val panel = Panel(layar, if (kurang == 0) "Peta siap dimainkan" else "$kurang syarat belum terpenuhi")
        panel.isi.addView(panel.teks("Peta harus memenuhi semua syarat ini supaya bisa dimainkan dan dikirim ke komunitas.", 12.5f, Gaya.REDUP))
        for (s in syarat) {
            panel.isi.addView(panel.teks("${if (s.terpenuhi) "✓" else "✕"}  ${s.nama}", 14.5f, if (s.terpenuhi) Perabot.HIJAU else Perabot.JINGGA).apply { setPadding(0, panel.px(8), 0, 0) })
            panel.isi.addView(panel.teks(s.keterangan, 12.5f, if (s.terpenuhi) Gaya.REDUP else Gaya.TEKS).apply { setPadding(panel.px(20), 0, 0, 0) })
        }
        val perbaiki = if (kurang == 0) null else lengkapi?.let { "Lengkapi otomatis" to it } ?: sunting?.let { "Buka di editor" to it }
        if (perbaiki != null && lengkapi != null) panel.isi.addView(panel.teks("Lengkapi otomatis menambah pohon, makanan, emas, batu, dan lahan yang kurang di sekitar titik muncul. Bisa diurungkan.", 12f, Gaya.REDUP).apply { setPadding(0, panel.px(12), 0, 0) })
        // Tombolnya tetap tampak walau daftarnya digulir.
        panel.deret(panel.kaki, listOfNotNull("Tutup", perbaiki?.first), nyala = 1, ukuran = 14f) { panel.tutup(); if (it == 1) perbaiki!!.second() }
        panel.kaki.setPadding(panel.px(14), 0, panel.px(14), panel.px(12))
        panel.tampil(420)
    }

    /**
     * Kirim [peta] buatan sendiri ke komunitas, atau perbarui yang sudah pernah dikirim. Langsung tampil
     * di HP semua pemain begitu server menerimanya. [tersimpan] dipanggil begitu petanya tersimpan di HP
     * ini, [sesudah] setelah server menjawab.
     */
    fun kirim(peta: PetaBuatan, tersimpan: (PetaBuatan) -> Unit = {}, sesudah: () -> Unit = {}) {
        val syarat = StandarPeta.periksa(peta)
        if (syarat.any { !it.terpenuhi }) return tampilkanSyarat(syarat, null)
        val lama = koleksi.gudang.milik(peta.kode)?.terkirim
        tanyaJudul(
            peta, if (lama == null) "Kirim ke komunitas" else "Perbarui di komunitas",
            "Semua pemain bisa melihat dan memainkan peta ini, dengan judul dan nama pembuat di bawah. Kamu bisa memperbarui atau menghapusnya kapan saja.",
        ) { p ->
            val simpanan = koleksi.gudang.simpan(p, lama)
            tersimpan(simpanan)
            kabar("Mengirim peta…")
            koleksi.jalankan({ it.kirim(simpanan, lama) }, { alasan ->
                gagalKirim(alasan, simpanan, tersimpan, sesudah)
                sesudah()
            }) { baru ->
                // Petanya bisa saja sudah disunting lagi selama dikirim: hanya kodenya yang dicatat.
                koleksi.gudang.simpan(koleksi.gudang.milik(simpanan.kode)?.peta ?: simpanan, baru.kode)
                lama?.let(koleksi::lupakanUnduhan)
                kabar(if (lama == null) "Terkirim. Peta \"${baru.judul}\" sekarang ada di Komunitas" else "Peta \"${baru.judul}\" sudah diperbarui")
                sesudah()
            }
        }
    }

    private fun gagalKirim(alasan: String, peta: PetaBuatan, tersimpan: (PetaBuatan) -> Unit, sesudah: () -> Unit) {
        if (layar.isFinishing) return
        val panel = Panel(layar, "Peta belum terkirim")
        panel.isi.addView(panel.teks("$alasan. Petanya tetap tersimpan di HP ini.", 14f))
        panel.tombol("Coba lagi", utama = true) { panel.tutup(); kirim(koleksi.gudang.milik(peta.kode)?.peta ?: peta, tersimpan, sesudah) }
        panel.tombol("Tutup") { panel.tutup() }
        panel.tampil()
    }

    /** Pilih ukuran dan dasar peta baru, dengan contoh yang bisa diacak ulang. */
    fun buatBaru(mulai: (Rancangan) -> Unit) {
        val panel = Panel(layar, "Peta baru")
        val ukuran = PembangkitPeta.UKURAN.entries.toList()
        val gaya = GayaPeta.values()
        var pilihUkuran = 1
        /** -2 = tanah kosong, -1 = laut kosong, selain itu nomor [gaya]. */
        var dasar = 0
        var titik = 4
        var benih = (System.currentTimeMillis() / 1000 % 9000).toInt() + 100
        var hasil: Rancangan? = null
        var nomor = 0
        val pilihan = LinearLayout(layar).apply { orientation = LinearLayout.VERTICAL }
        val contoh = PetaTitik(layar, 230)
        val keterangan = panel.teks("", 12f, Gaya.REDUP).apply { gravity = Gravity.CENTER }

        fun muat() {
            val ini = ++nomor
            hasil = null
            val sisi = ukuran[pilihUkuran].value
            val d = dasar
            val t = titik
            val b = benih
            LapisTanah.diLatar {
                val r = if (d < 0) Rancangan(sisi, sisi, if (d == -1) Ubin.LAUT else Ubin.TANAH) else PembangkitPeta.buat(gaya[d], sisi, t, b)
                val p = r.jadi()
                LukisanPeta.dari(p)
                contoh.post {
                    if (ini != nomor) return@post
                    hasil = r
                    contoh.tampilkan(p)
                }
            }
        }

        fun susun() {
            pilihan.removeAllViews()
            panel.bagian("Ukuran", pilihan)
            panel.deret(pilihan, ukuran.map { "${it.key}\n${it.value}" }, nyala = pilihUkuran, ukuran = 12f) { pilihUkuran = it; susun(); muat() }
            panel.bagian("Dasar peta", pilihan)
            val semua = listOf(-2 to "Tanah kosong", -1 to "Laut kosong") + gaya.mapIndexed { i, g -> i to g.nama }
            for (tiga in semua.chunked(3)) panel.deret(pilihan, tiga.map { it.second } + List(3 - tiga.size) { "" }, nyala = tiga.indexOfFirst { it.first == dasar }, ukuran = 12f) {
                dasar = tiga.getOrNull(it)?.first ?: return@deret
                susun()
                muat()
            }.let { b -> for (i in tiga.size until 3) b.getChildAt(i).visibility = View.INVISIBLE }
            val maks = if (dasar < 0) 0 else PembangkitPeta.titikMaks(gaya[dasar], ukuran[pilihUkuran].value)
            keterangan.text = if (dasar < 0) "Kosong: semuanya kamu lukis sendiri, termasuk titik munculnya." else gaya[dasar].arti
            if (dasar < 0) return
            titik = titik.coerceIn(StandarPeta.TITIK_MIN, maks)
            val b = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
            b.addView(panel.teks("$titik titik muncul", 14f), LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f))
            panel.kecil(b, "−", 40, nyala = titik > StandarPeta.TITIK_MIN) { titik--; susun(); muat() }.contentDescription = "Kurangi titik muncul"
            panel.kecil(b, "+", 40, nyala = titik < maks) { titik++; susun(); muat() }.contentDescription = "Tambah titik muncul"
            panel.kecil(b, "Acak lagi", 84) { benih += 37; muat() }
            pilihan.addView(b, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply { topMargin = panel.px(4) })
        }

        panel.isi.addView(contoh, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT))
        panel.isi.addView(keterangan)
        panel.isi.addView(pilihan)
        susun()
        muat()
        panel.deret(panel.kaki, listOf("Batal", "Mulai menyunting"), nyala = 1, ukuran = 14f) {
            if (it == 0) panel.tutup() else hasil?.let { r -> panel.tutup(); mulai(r) } ?: kabar("Sebentar, petanya sedang dibuat")
        }
        panel.kaki.setPadding(panel.px(14), 0, panel.px(14), panel.px(12))
        panel.tampil(440)
    }

    companion object {
        /** Satu baris yang dipotong bila terlalu panjang. */
        fun satuBaris(t: TextView) = t.apply {
            maxLines = 1
            ellipsize = TextUtils.TruncateAt.END
        }
    }
}
