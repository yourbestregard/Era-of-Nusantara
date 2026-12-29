package id.aon.game

import android.content.Context
import id.aon.inti.Bahasa

/** Bahasa yang dipilih pemain, tersimpan di HP ini. Bawaannya bahasa Indonesia. */
class PilihanBahasa(konteks: Context) {
    private val ingatan = konteks.getSharedPreferences("bahasa", Context.MODE_PRIVATE)

    /** Panggil sebelum layar mana pun dibuat. */
    fun pakai() { Bahasa.kini = Bahasa.dari(ingatan.getString("kode", null)) }

    fun ganti(bahasa: Bahasa) {
        ingatan.edit().putString("kode", bahasa.kode).apply()
        Bahasa.kini = bahasa
    }
}
