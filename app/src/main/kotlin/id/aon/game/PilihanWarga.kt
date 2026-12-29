package id.aon.game

import android.content.Context

/**
 * Perilaku warga yang dipilih pemain di Pengaturan, tersimpan di HP ini. Permainannya diberi tahu lewat
 * perintah, lihat [TampilanWilayah], sebab di room semua HP harus menghitungnya sama.
 */
class PilihanWarga(konteks: Context) {
    private val ingatan = konteks.getSharedPreferences("warga", Context.MODE_PRIVATE)

    /** Warga yang semenit menganggur mencari kerja sendiri; bila tidak, ia diam menunggu perintah. */
    var cariKerja: Boolean
        get() = ingatan.getBoolean("cari_kerja", true)
        set(nilai) = ingatan.edit().putBoolean("cari_kerja", nilai).apply()
}
