package id.aon.game

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.text.InputType
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import id.aon.inti.Pembaruan
import id.aon.inti.Permainan
import id.aon.inti.Tentang
import id.aon.inti.aturCheat
import id.aon.inti.cheat
import id.aon.inti.cheatTersedia
import id.aon.inti.pulihkanSemua
import java.io.FileNotFoundException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * Pengaturan, sama di layar awal dan di dalam permainan: audio dan cheat. Pembaruan aplikasi
 * (memeriksa, lalu membuka APK rilis uji di browser) dan asal-usul game hanya di layar awal ([diAwal]).
 */
class Pengaturan(
    private val layar: Activity,
    private val suara: Suara,
    private val diAwal: Boolean,
    private val permainan: () -> Permainan?,
    private val ditutup: () -> Unit = {},
    /** false saat bermain bersama: cheat di satu HP akan membuat permainannya berbeda dari yang lain. */
    private val bolehCheat: Boolean = true,
) {
    private companion object {
        const val RILIS = "https://github.com/yourbestregard/Kedatuan/releases/download/uji"
        const val KREDIT = "Alat musik dan efek suara: rekaman CC0 (VCSL, Kenney, dan kawan-kawan)."
        const val TANPA_BROWSER = "Tidak ada browser di HP ini."
        // Kode cheat permintaan pemilik; bukan rahasia keamanan.
        const val SANDI_CHEAT = "yourbestregard"
        /** Kata sandinya cukup diketik sekali selama game terbuka. */
        var cheatTerbuka = false
    }

    private val terpasang: Long = layar.packageManager.getPackageInfo(layar.packageName, 0).let {
        @Suppress("DEPRECATION")
        if (Build.VERSION.SDK_INT >= 28) it.longVersionCode else it.versionCode.toLong()
    }
    private var sibuk = false
    private val panel = Panel(layar, "Pengaturan")
    private lateinit var keterangan: TextView
    private lateinit var tombolBaru: Button

    fun tampilkan() {
        panel.bagian("Audio")
        panel.isi.addView(panelAudio(layar, panel, suara))
        if (bolehCheat) {
            panel.bagian("Cheat")
            val cheat = LinearLayout(layar).apply { orientation = LinearLayout.VERTICAL }
            panel.isi.addView(cheat)
            panel.tombol("Buka cheat", wadah = cheat) { bukaCheat(cheat) }
        }
        if (diAwal) {
            panel.bagian("Pembaruan")
            keterangan = panel.teks("", 12f, Gaya.REDUP)
            keterangan.text = "Versi terpasang: build $terpasang"
            panel.isi.addView(keterangan)
            tombolBaru = panel.tombol("Periksa pembaruan") { periksa() }
            panel.bagian("Tentang ${Tentang.NAMA}")
            panel.isi.addView(panel.teks(Tentang.asalUsul.joinToString("\n\n")))
            panel.tombol("Buka repositori bhinneka45") {
                if (!bukaAlamat(Tentang.ASAL)) Toast.makeText(layar, TANPA_BROWSER, Toast.LENGTH_SHORT).show()
            }
            panel.isi.addView(panel.teks(KREDIT, 11f, Gaya.REDUP))
        }
        panel.tombol(if (diAwal) "Tutup" else "Kembali", utama = true) {
            panel.tutup()
            ditutup()
        }
        panel.dialog.setOnCancelListener { ditutup() }
        panel.tampil()
    }

    private fun bukaCheat(wadah: LinearLayout) {
        val p = permainan()
        if (p == null) Toast.makeText(layar, "Mulai permainan dulu", Toast.LENGTH_SHORT).show()
        else if (cheatTerbuka) menuCheat(wadah, p)
        else mintaSandi(wadah, p)
    }

    private fun mintaSandi(wadah: LinearLayout, p: Permainan) {
        fun periksa(isian: EditText) {
            if (isian.text.toString().trim() != SANDI_CHEAT) {
                Toast.makeText(layar, "Kata sandi salah", Toast.LENGTH_SHORT).show()
                return
            }
            cheatTerbuka = true
            layar.getSystemService(InputMethodManager::class.java).hideSoftInputFromWindow(isian.windowToken, 0)
            menuCheat(wadah, p)
        }
        wadah.removeAllViews()
        val isian = panel.isian("Kata sandi", "", 40, selesai = ::periksa).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            // Jenis isian kata sandi mengganti hurufnya.
            typeface = Huruf.ISI
        }
        wadah.addView(isian)
        panel.tombol("Masuk", wadah = wadah) { periksa(isian) }
    }

    private fun menuCheat(wadah: LinearLayout, p: Permainan) {
        wadah.removeAllViews()
        for (c in p.cheatTersedia) panel.saklar(wadah, c.nama, c.arti, p.cheat(c)) {
            p.aturCheat(c, it)
            menuCheat(wadah, p)
        }
        panel.tombol("Pulihkan semua pasukan dan bangunan", wadah = wadah) {
            val n = p.pulihkanSemua()
            Toast.makeText(layar, if (n > 0) "$n orang dan bangunan pulih" else "Tidak ada yang terluka atau rusak", Toast.LENGTH_SHORT).show()
        }
    }

    private fun tombol(teks: String, aksi: () -> Unit) {
        tombolBaru.apply {
            text = teks
            isEnabled = true
            setOnClickListener { aksi() }
        }
    }

    private fun tulis(pesan: String) {
        keterangan.text = "Versi terpasang: build $terpasang\n\n$pesan"
    }

    /** Jalankan [kerja] di utas latar; hasilnya diolah di utas tampilan. */
    private fun <T> latar(pesan: String, kerja: () -> T, selesai: (T) -> Unit) {
        if (sibuk) return
        sibuk = true
        tulis(pesan)
        tombolBaru.isEnabled = false
        thread {
            val hasil = runCatching(kerja)
            layar.runOnUiThread {
                sibuk = false
                if (layar.isDestroyed) return@runOnUiThread
                hasil.onSuccess(selesai).onFailure {
                    tulis(
                        if (it is FileNotFoundException) "Info versi belum tersedia di rilis."
                        else "Gagal. Periksa koneksi internet, lalu coba lagi.",
                    )
                    tombol("Coba lagi") { periksa() }
                }
            }
        }
    }

    private fun buka(nama: String) = (URL("$RILIS/$nama").openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        useCaches = false
    }

    private fun periksa(): Unit = latar("Memeriksa...", {
        val isi = buka("versi.txt").inputStream.bufferedReader().use { it.readText() }
        val nomor = Pembaruan.nomor(isi) ?: error("versi.txt tidak terbaca")
        // catatan.txt untuk aplikasi lama (id.aon.game): isinya sama, didahului pemberitahuan pindah aplikasi.
        // Rilis lama tidak punya catatan, jadi kegagalannya diabaikan.
        nomor to runCatching {
            buka("perubahan.txt").inputStream.bufferedReader().use { it.readText() }.trim()
        }.getOrNull()
    }) { (rilis, baru) ->
        if (Pembaruan.adaBaru(terpasang, rilis)) {
            tulis(
                "Tersedia build $rilis.\nSetelah terunduh di browser, buka berkasnya untuk memasang." +
                    (baru?.let { "\n\n$it" } ?: ""),
            )
            tombol("Unduh di browser") { unduh() }
        } else {
            tulis("Sudah versi terbaru.")
            tombol("Periksa lagi") { periksa() }
        }
    }

    /** Browser yang mengunduh; pemasangannya dikonfirmasi pemain dari unduhan itu. */
    private fun unduh() {
        if (!bukaAlamat("$RILIS/Kedatuan.apk")) tulis(TANPA_BROWSER)
    }

    /** false bila HP ini tidak punya browser. */
    private fun bukaAlamat(alamat: String) = try {
        layar.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(alamat)))
        true
    } catch (e: ActivityNotFoundException) {
        false
    }
}
