package id.aon.game

import android.content.Context
import android.content.res.ColorStateList
import android.widget.LinearLayout
import android.widget.SeekBar

/** Bagian audio: hidup/mati dan slider volume efek suara. */
fun panelAudio(konteks: Context, alat: Perabot, suara: Suara) = LinearLayout(konteks).apply {
    orientation = LinearLayout.VERTICAL
    val label = alat.teks("Volume efek suara: ${suara.volumeEfek}%", warna = Gaya.REDUP)
    val slider = SeekBar(konteks).apply {
        max = 100
        progress = suara.volumeEfek
        isEnabled = suara.efekHidup
        progressTintList = ColorStateList.valueOf(Gaya.AKSEN)
        progressBackgroundTintList = ColorStateList.valueOf(Gaya.BINGKAI)
        thumbTintList = ColorStateList.valueOf(Gaya.AKSEN)
        setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar, nilai: Int, dariPemain: Boolean) {
                suara.volumeEfek = nilai
                label.text = "Volume efek suara: $nilai%"
            }

            override fun onStartTrackingTouch(s: SeekBar) {}
            // Contoh bunyi saat slider dilepas, supaya volumenya bisa dikira-kira.
            override fun onStopTrackingTouch(s: SeekBar) = suara.ketukPilih()
        })
    }
    addView(alat.centang("Efek suara", suara.efekHidup) {
        suara.efekHidup = it
        slider.isEnabled = it
    })
    addView(label)
    addView(slider)
}
