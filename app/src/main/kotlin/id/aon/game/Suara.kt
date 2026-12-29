package id.aon.game

import android.content.Context
import android.media.AudioAttributes
import android.media.SoundPool
import android.os.SystemClock
import id.aon.inti.Bunyi

/** Efek suara dari assets/suara (dirakit oleh tools/buat_suara.py). Game ini sengaja tanpa musik, lihat AGENTS.md. */
class Suara(private val konteks: Context) {
    private val pilihan = konteks.getSharedPreferences("suara", Context.MODE_PRIVATE)
    private val atribut = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_GAME)
        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
        .build()
    private val kolam = SoundPool.Builder().setMaxStreams(8).setAudioAttributes(atribut).build()
    // Tiap bunyi punya beberapa rekaman (nama_0, nama_1, ...) yang dipakai bergantian.
    private val berkas = konteks.assets.list("suara").orEmpty()
    // Bunyi kerja dan tempur dipakai bersama; tanda bunyi (kabar) berbeda tiap kerajaan.
    private val efek: Map<Bunyi, IntArray> = Bunyi.values().associateWith { ragam(it.name.lowercase()) }
    private val tanda: Map<String, Map<Bunyi, IntArray>> = listOf("sriwijaya", "melayu").associateWith { kerajaan ->
        Bunyi.values().associateWith { ragam("${it.name.lowercase()}_$kerajaan") }
    }
    /** Rumpun kerajaan pemain ([RupaKerajaan.rumpun]), penentu tanda bunyi. */
    var rumpun = "sriwijaya"
        set(v) {
            if (v in tanda) field = v
        }
    private val pilih = ragam("pilih")
    private val tonggeret = ragam("kemarau")
    private val terakhir = LongArray(Bunyi.values().size)

    private fun ragam(nama: String): IntArray {
        val pola = Regex("${nama}_\\d+\\.ogg")
        return berkas.filter(pola::matches).sorted()
            .map { konteks.assets.openFd("suara/$it").use { isi -> kolam.load(isi, 1) } }
            .toIntArray()
    }

    private fun mainkan(ragam: IntArray, keras: Float, nada: Float, utama: Int = 1) {
        val v = keras * volumeEfek / 100f
        if (ragam.isNotEmpty()) kolam.play(ragam.random(), v, v, utama, 0, nada)
    }

    var volumeEfek = pilihan.getInt("volumeEfek", 100)
        set(v) {
            field = v
            pilihan.edit().putInt("volumeEfek", v).apply()
        }

    var efekHidup = pilihan.getBoolean("efek", true)
        set(v) {
            field = v
            pilihan.edit().putBoolean("efek", v).apply()
        }

    /** Banyak unit bekerja serentak: tiap jenis bunyi diberi jarak supaya tidak jadi bising. */
    fun bunyikan(b: Bunyi) {
        if (!efekHidup) return
        val kini = SystemClock.uptimeMillis()
        if (kini - terakhir[b.ordinal] < jeda(b)) return
        terakhir[b.ordinal] = kini
        val keras = when (b) {
            Bunyi.TEBANG, Bunyi.TAMBANG, Bunyi.PETIK, Bunyi.TERNAK, Bunyi.TERNAK_AYAM, Bunyi.TERNAK_DOMBA, Bunyi.BANGUN -> 0.5f
            Bunyi.PUKUL, Bunyi.GUGUR, Bunyi.UNIT_JADI, Bunyi.DEWASA, Bunyi.PANGKAT -> 0.7f
            Bunyi.PANAH -> 0.6f
            Bunyi.JARING -> 0.45f
            Bunyi.CUKAI, Bunyi.CUKAI_DIBAYAR -> 0.5f
            Bunyi.CETBANG -> 0.9f
            Bunyi.KENTONGAN, Bunyi.KENTONGAN_AMAN, Bunyi.HARIMAU -> 0.9f
            Bunyi.MUSIM -> 0.7f
            Bunyi.GONGGONG, Bunyi.SIHIR, Bunyi.SIHIR_LEPAS -> 0.75f
            else -> 1f
        }
        // Nada sedikit diacak agar ulangan tidak terdengar sama persis.
        val nada = if (b <= Bunyi.PUKUL || b == Bunyi.PANAH || b == Bunyi.CETBANG || b == Bunyi.JARING) 0.94f + Math.random().toFloat() * 0.12f else 1f
        val khas = tanda.getValue(rumpun).getValue(b)
        // Kabar yang tidak punya rekaman sendiri memakai tanda bunyi yang serupa.
        val pengganti = when (b) {
            Bunyi.DEWASA, Bunyi.PANGKAT -> Bunyi.UNIT_JADI
            Bunyi.KERAJAAN_RUNTUH -> Bunyi.ROBOH
            Bunyi.TEMPA, Bunyi.KAMPUNG_DIRANGKUL, Bunyi.KAMPUNG_DIREBUT -> Bunyi.BANGUNAN_SELESAI
            Bunyi.KAMPUNG_DISERANG, Bunyi.KAMPUNG_LEPAS, Bunyi.DAMAI_RETAK, Bunyi.BERMUSUHAN -> Bunyi.DISERANG
            Bunyi.DAMAI_DIAJUKAN, Bunyi.DAMAI_DITOLAK -> Bunyi.UNIT_JADI
            Bunyi.DAMAI -> Bunyi.ZAMAN
            Bunyi.CUKAI_DIBAYAR -> Bunyi.CUKAI
            else -> null
        }
        if (pengganti != null) return mainkan(tanda.getValue(rumpun).getValue(pengganti).takeIf { it.isNotEmpty() } ?: efek.getValue(pengganti), keras, 1f, utama = 2)
        if (khas.isNotEmpty()) mainkan(khas, keras, nada, utama = 2) else mainkan(efek.getValue(b), keras, nada)
    }

    private val gemericik = ragam("hujan")
    private var hujanDiputar = 0
    private var kerasHujan = 0f

    /** Bunyi hujan yang terus berulang, [lebat] 0..1; 0 = berhenti. */
    fun hujan(lebat: Float) {
        val keras = if (efekHidup) lebat * VOLUME_HUJAN * volumeEfek / 100f else 0f
        if (keras == kerasHujan) return
        kerasHujan = keras
        if (keras <= 0f) {
            kolam.stop(hujanDiputar)
            hujanDiputar = 0
        } else if (hujanDiputar != 0) kolam.setVolume(hujanDiputar, keras, keras)
        else if (gemericik.isNotEmpty()) hujanDiputar = kolam.play(gemericik[0], keras, keras, 3, -1, 1f)
    }

    fun ketukPilih() {
        if (efekHidup) mainkan(pilih, 0.6f, 1f)
    }

    /** Tonggeret berderik, penanda musim kemarau tiba. */
    fun kemarau() {
        if (efekHidup) mainkan(tonggeret, 0.7f, 1f)
    }

    private fun jeda(b: Bunyi) = when (b) {
        Bunyi.TEBANG, Bunyi.TAMBANG, Bunyi.PETIK, Bunyi.BANGUN -> 300L
        // Suara hewan panjang: sesekali saja.
        Bunyi.TERNAK, Bunyi.TERNAK_AYAM, Bunyi.TERNAK_DOMBA -> 4000L
        Bunyi.PUKUL, Bunyi.PANAH -> 140L
        Bunyi.GUGUR, Bunyi.ROBOH, Bunyi.KARAM, Bunyi.CETBANG -> 250L
        Bunyi.JARING, Bunyi.CUKAI, Bunyi.CUKAI_DIBAYAR, Bunyi.GONGGONG -> 1500L
        else -> 0L
    }

    fun lepas() = kolam.release()

    private companion object {
        /** Bunyi hujan di latar, supaya yang lain tetap terdengar. */
        const val VOLUME_HUJAN = 0.22f
    }
}
