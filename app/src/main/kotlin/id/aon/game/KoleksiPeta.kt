package id.aon.game

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.util.LruCache
import id.aon.inti.GudangPeta
import id.aon.inti.PetaBuatan
import id.aon.inti.dwi
import id.aon.inti.jaringan.LayananPeta
import java.io.File
import java.util.concurrent.Executors

/**
 * Peta buatan yang bisa dimainkan: yang ada di HP ini ([gudang]) dan yang ada di server. Pekerjaan
 * jaringannya di utas latar; hasilnya selalu diserahkan di utas layar.
 */
class KoleksiPeta(konteks: Context) {
    val gudang = GudangPeta(File(konteks.filesDir, "peta"))
    private val layanan = LayananPeta(Bersama.kunci(konteks))
    private val ingatan = konteks.getSharedPreferences("peta", Context.MODE_PRIVATE)
    private val namaBersama = konteks.getSharedPreferences("bersama", Context.MODE_PRIVATE)
    private val utas = Handler(Looper.getMainLooper())
    private val pekerja = Executors.newFixedThreadPool(2) { Thread(it, "peta-komunitas").apply { isDaemon = true } }
    /** Yang sudah diunduh selama game terbuka, mis. untuk gambar kecil di daftar. */
    private val terunduh = LruCache<String, PetaBuatan>(120)

    /** Nama yang dipakai saat mengirim peta terakhir kali, atau nama di Main bersama. */
    var pembuat: String
        get() = ingatan.getString("pembuat", null) ?: namaBersama.getString("nama", "") ?: ""
        set(v) { ingatan.edit().putString("pembuat", v).apply() }

    /** Kerjakan [kerja] di utas latar, lalu [jadi] atau [gagal] (dengan alasan untuk pemain) di utas layar. */
    fun <T> jalankan(kerja: (LayananPeta) -> T, gagal: (String) -> Unit = {}, jadi: (T) -> Unit = {}) = pekerja.execute {
        try {
            val hasil = kerja(layanan)
            utas.post { jadi(hasil) }
        } catch (e: LayananPeta.Gagal) {
            utas.post { gagal(e.message ?: dwi("Gagal", "Failed")) }
        }
    }

    /** Peta yang sudah ada di HP ini. Peta bawaan bisa perlu dibuat dulu, sekejap. */
    fun cari(kode: String): PetaBuatan? = terunduh[kode] ?: gudang.cari(kode)

    /** Seperti [cari], diunduh bila belum ada. Menunggu jaringan: hanya dari utas latar. */
    fun cariAtauUnduh(kode: String): PetaBuatan? = cari(kode) ?: try {
        layanan.ambil(kode).also(gudang::ingat)
    } catch (e: LayananPeta.Gagal) {
        null
    }

    /** Ambil peta untuk dimainkan: disimpan di HP supaya bisa dimainkan lagi tanpa internet. */
    fun pakai(kode: String, gagal: (String) -> Unit, jadi: (PetaBuatan) -> Unit) = jalankan({ l ->
        val p = cari(kode) ?: l.ambil(kode)
        if (!p.bawaan && !p.lokal) {
            terunduh.put(kode, p)
            gudang.ingat(p)
        }
        p
    }, gagal, jadi)

    /** Unduh isi peta-peta ini untuk digambar di daftar; [tiap] dipanggil satu per satu di utas layar. */
    fun gambarkan(kode: List<String>, tiap: (PetaBuatan) -> Unit) = jalankan({ l ->
        val (ada, belum) = kode.partition { cari(it) != null }
        for (k in ada) cari(k)?.let { p -> LukisanPeta.dari(p); utas.post { tiap(p) } }
        if (belum.isNotEmpty()) l.ambilSemua(belum) { p ->
            terunduh.put(p.kode, p)
            LukisanPeta.dari(p)
            utas.post { tiap(p) }
        }
    })

    /** Buang salinan peta dari server; diunduh lagi bila diperlukan, mis. sesudah diperbarui. */
    fun lupakanUnduhan(kode: String) {
        terunduh.remove(kode)
        gudang.hapus(kode)
    }
}
