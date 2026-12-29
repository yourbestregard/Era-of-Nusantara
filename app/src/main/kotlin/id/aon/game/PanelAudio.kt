package id.aon.game

import android.content.Context
import android.content.res.ColorStateList
import android.widget.LinearLayout
import android.widget.SeekBar

/** Bagian audio: hidup/mati dan slider volume untuk musik latar dan efek suara. */
fun panelAudio(konteks: Context, alat: Perabot, suara: Suara) = LinearLayout(konteks).apply {
    orientation = LinearLayout.VERTICAL

    fun atur(nama: String, hidup: Boolean, volume: Int, ubahHidup: (Boolean) -> Unit, ubahVolume: (Int) -> Unit, dilepas: () -> Unit) {
        val label = alat.teks("Volume ${nama.lowercase()}: $volume%", warna = Gaya.REDUP)
        val slider = SeekBar(konteks).apply {
            max = 100
            progress = volume
            isEnabled = hidup
            progressTintList = ColorStateList.valueOf(Gaya.AKSEN)
            progressBackgroundTintList = ColorStateList.valueOf(Gaya.BINGKAI)
            thumbTintList = ColorStateList.valueOf(Gaya.AKSEN)
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar, nilai: Int, dariPemain: Boolean) {
                    ubahVolume(nilai)
                    label.text = "Volume ${nama.lowercase()}: $nilai%"
                }

                override fun onStartTrackingTouch(s: SeekBar) {}
                override fun onStopTrackingTouch(s: SeekBar) = dilepas()
            })
        }
        addView(alat.centang(nama, hidup) {
            ubahHidup(it)
            slider.isEnabled = it
        })
        addView(label)
        addView(slider)
    }

    atur("Musik latar", suara.musikHidup, suara.volumeMusik, { suara.musikHidup = it }, { suara.volumeMusik = it }) {}
    // Contoh bunyi saat slider dilepas, supaya volumenya bisa dikira-kira.
    atur("Efek suara", suara.efekHidup, suara.volumeEfek, { suara.efekHidup = it }, { suara.volumeEfek = it }) { suara.ketukPilih() }
}
