package id.aon.game

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.text.InputType
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import id.aon.inti.Bahasa
import id.aon.inti.Pembaruan
import id.aon.inti.Permainan
import id.aon.inti.Tentang
import id.aon.inti.aturCheat
import id.aon.inti.cheat
import id.aon.inti.cheatTersedia
import id.aon.inti.dwi
import id.aon.inti.pulihkanSemua
import java.io.FileNotFoundException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.concurrent.thread

/**
 * Pengaturan, sama di layar awal dan di dalam permainan: bahasa, audio, perilaku warga, dan cheat. Pembaruan aplikasi
 * (memeriksa, lalu membuka APK rilis uji di browser) dan asal-usul game hanya di layar awal ([diAwal]).
 */
class Pengaturan(
    private val layar: Activity,
    private val suara: Suara,
    private val diAwal: Boolean,
    private val permainan: () -> Permainan?,
    private val ditutup: () -> Unit = {},
    /** Bahasa baru sudah dipakai: susun ulang layar di belakangnya, lalu buka lagi pengaturan ini. */
    private val bahasaBerganti: () -> Unit,
    /** false saat bermain bersama: cheat di satu HP akan membuat permainannya berbeda dari yang lain. */
    private val bolehCheat: Boolean = true,
) {
    private companion object {
        const val RILIS = "https://github.com/yourbestregard/Kedatuan/releases/download/uji"
        val KREDIT get() = dwi("Efek suara: rekaman CC0 (Kenney, DJ WoodZ, VCSL, dan kawan-kawan) dan buatan sendiri.", "Sound effects: CC0 recordings (Kenney, DJ WoodZ, VCSL, and others) and our own.")
        val TANPA_BROWSER get() = dwi("Tidak ada browser di HP ini.", "There is no browser on this phone.")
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
    private val panel = Panel(layar, dwi("Pengaturan", "Settings"))
    private lateinit var keterangan: TextView
    private lateinit var tombolBaru: Button

    fun tampilkan() {
        // Ditulis dalam dua bahasa, supaya ditemukan juga oleh yang tidak mengerti bahasa yang sedang dipakai.
        panel.bagian("Bahasa / Language")
        val bahasa = Bahasa.values()
        panel.deret(panel.isi, bahasa.map { it.nama }, nyala = Bahasa.kini.ordinal, ukuran = 14f) {
            if (bahasa[it] == Bahasa.kini) return@deret
            PilihanBahasa(layar).ganti(bahasa[it])
            panel.tutup()
            bahasaBerganti()
        }
        panel.isi.addView(panel.teks(dwi("Suara para tokohnya tetap berbahasa Indonesia.", "The characters' voices stay in Indonesian."), 12f, Gaya.REDUP))
        panel.bagian(dwi("Audio", "Audio"))
        panel.isi.addView(panelAudio(layar, panel, suara))
        panel.bagian(dwi("Perilaku warga", "Villager behavior"))
        val warga = LinearLayout(layar).apply { orientation = LinearLayout.VERTICAL }
        panel.isi.addView(warga)
        perilakuWarga(warga)
        if (bolehCheat) {
            panel.bagian(dwi("Cheat", "Cheats"))
            val cheat = LinearLayout(layar).apply { orientation = LinearLayout.VERTICAL }
            panel.isi.addView(cheat)
            panel.tombol(dwi("Buka cheat", "Open cheats"), wadah = cheat) { bukaCheat(cheat) }
        }
        if (diAwal) {
            panel.bagian(dwi("Pembaruan", "Updates"))
            keterangan = panel.teks("", 12f, Gaya.REDUP)
            keterangan.text = dwi("Versi terpasang: build $terpasang", "Installed version: build $terpasang")
            panel.isi.addView(keterangan)
            tombolBaru = panel.tombol(dwi("Periksa pembaruan", "Check for updates")) { periksa() }
            panel.bagian(dwi("Tentang ${Tentang.NAMA}", "About ${Tentang.NAMA}"))
            panel.isi.addView(panel.teks(Tentang.asalUsul.joinToString("\n\n")))
            panel.tombol(dwi("Buka repositori bhinneka45", "Open the bhinneka45 repository")) {
                if (!bukaAlamat(Tentang.ASAL)) Toast.makeText(layar, TANPA_BROWSER, Toast.LENGTH_SHORT).show()
            }
            panel.isi.addView(panel.teks(KREDIT, 11f, Gaya.REDUP))
        }
        panel.tombol(if (diAwal) dwi("Tutup", "Close") else dwi("Kembali", "Back"), utama = true) {
            panel.tutup()
            ditutup()
        }
        panel.dialog.setOnCancelListener { ditutup() }
        panel.tampil()
    }

    private fun perilakuWarga(wadah: LinearLayout) {
        val pilihan = PilihanWarga(layar)
        wadah.removeAllViews()
        panel.saklar(
            wadah, dwi("Mencari kerja sendiri", "Find work on their own"),
            dwi(
                "Warga yang semenit menganggur di siang hari mencari kerja. Bila mati, ia diam menunggu perintahmu. Hanya berlaku untuk kerajaanmu.",
                "A villager idle for a minute by day looks for work. When off, they wait for your orders. This only affects your kingdom.",
            ),
            pilihan.cariKerja,
        ) {
            pilihan.cariKerja = it
            perilakuWarga(wadah)
        }
    }

    private fun bukaCheat(wadah: LinearLayout) {
        val p = permainan()
        if (p == null) Toast.makeText(layar, dwi("Mulai permainan dulu", "Start a game first"), Toast.LENGTH_SHORT).show()
        else if (cheatTerbuka) menuCheat(wadah, p)
        else mintaSandi(wadah, p)
    }

    private fun mintaSandi(wadah: LinearLayout, p: Permainan) {
        fun periksa(isian: EditText) {
            if (isian.text.toString().trim() != SANDI_CHEAT) {
                Toast.makeText(layar, dwi("Kata sandi salah", "Wrong password"), Toast.LENGTH_SHORT).show()
                return
            }
            cheatTerbuka = true
            tutupPapanKetik(isian)
            menuCheat(wadah, p)
        }
        wadah.removeAllViews()
        val isian = panel.isian(dwi("Kata sandi", "Password"), "", 40, selesai = ::periksa).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            // Jenis isian kata sandi mengganti hurufnya.
            typeface = Huruf.ISI
        }
        wadah.addView(isian)
        panel.tombol(dwi("Masuk", "Enter"), wadah = wadah) { periksa(isian) }
    }

    private fun menuCheat(wadah: LinearLayout, p: Permainan) {
        wadah.removeAllViews()
        for (c in p.cheatTersedia) panel.saklar(wadah, c.nama, c.arti, p.cheat(c)) {
            p.aturCheat(c, it)
            menuCheat(wadah, p)
        }
        panel.tombol(dwi("Pulihkan semua pasukan dan bangunan", "Heal all troops and repair all buildings"), wadah = wadah) {
            val n = p.pulihkanSemua()
            Toast.makeText(layar, if (n > 0) dwi("$n orang dan bangunan pulih", "$n people and buildings restored") else dwi("Tidak ada yang terluka atau rusak", "Nobody is hurt and nothing is damaged"), Toast.LENGTH_SHORT).show()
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
        keterangan.text = dwi("Versi terpasang: build $terpasang\n\n$pesan", "Installed version: build $terpasang\n\n$pesan")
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
                        if (it is FileNotFoundException) dwi("Info versi belum tersedia di rilis.", "Version information is not available in the release yet.")
                        else dwi("Gagal. Periksa koneksi internet, lalu coba lagi.", "Failed. Check your internet connection, then try again."),
                    )
                    tombol(dwi("Coba lagi", "Try again")) { periksa() }
                }
            }
        }
    }

    private fun buka(nama: String) = (URL("$RILIS/$nama").openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        useCaches = false
    }

    private fun periksa(): Unit = latar(dwi("Memeriksa...", "Checking..."), {
        val isi = buka("versi.txt").inputStream.bufferedReader().use { it.readText() }
        val nomor = Pembaruan.nomor(isi) ?: error("versi.txt tidak terbaca")
        // catatan.txt untuk aplikasi lama (id.aon.game): isinya sama, didahului pemberitahuan pindah aplikasi.
        // Rilis lama tidak punya catatan (atau belum punya yang berbahasa Inggris), jadi kegagalannya diabaikan.
        nomor to listOf(dwi("perubahan.txt", "perubahan_en.txt"), "perubahan.txt").firstNotNullOfOrNull { nama ->
            runCatching { buka(nama).inputStream.bufferedReader().use { it.readText() }.trim() }.getOrNull()
        }
    }) { (rilis, baru) ->
        if (Pembaruan.adaBaru(terpasang, rilis)) {
            tulis(
                dwi("Tersedia build $rilis.\nSetelah terunduh di browser, buka berkasnya untuk memasang.", "Build $rilis is available.\nOnce your browser has downloaded it, open the file to install it.") +
                    (baru?.let { "\n\n$it" } ?: ""),
            )
            tombol(dwi("Unduh di browser", "Download in browser")) { unduh() }
        } else {
            tulis(dwi("Sudah versi terbaru.", "You have the latest version."))
            tombol(dwi("Periksa lagi", "Check again")) { periksa() }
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
