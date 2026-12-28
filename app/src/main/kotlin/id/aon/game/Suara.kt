package id.aon.game

import android.content.Context
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.media.SoundPool
import android.os.SystemClock
import id.aon.inti.Bunyi
import java.io.IOException

/** Efek suara dan musik latar dari assets/suara (rekaman asli, dirakit oleh tools/buat_suara.py). */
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
    /** Kerajaan pemain, penentu tanda bunyi; tetap diingat saat musik berhenti. */
    private var kerajaanPemain = "sriwijaya"
    private val pilih = ragam("pilih")
    private val terakhir = LongArray(Bunyi.values().size)
    private var musik: MediaPlayer? = null
    /** Kerajaan yang musiknya diminta; null = hening. */
    private var diinginkan: String? = null
    private var diputar: String? = null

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

    var volumeMusik = pilihan.getInt("volumeMusik", 100)
        set(v) {
            field = v
            pilihan.edit().putInt("volumeMusik", v).apply()
            musik?.let(::aturVolume)
        }

    var volumeEfek = pilihan.getInt("volumeEfek", 100)
        set(v) {
            field = v
            pilihan.edit().putInt("volumeEfek", v).apply()
        }

    private fun aturVolume(m: MediaPlayer) {
        val v = VOLUME_MUSIK * volumeMusik / 100f
        m.setVolume(v, v)
    }

    var efekHidup = pilihan.getBoolean("efek", true)
        set(v) {
            field = v
            pilihan.edit().putBoolean("efek", v).apply()
        }

    var musikHidup = pilihan.getBoolean("musik", true)
        set(v) {
            field = v
            pilihan.edit().putBoolean("musik", v).apply()
            aturMusik()
        }

    /** Banyak unit bekerja serentak: tiap jenis bunyi diberi jarak supaya tidak jadi bising. */
    fun bunyikan(b: Bunyi) {
        // Permainan tamat: musik latar berhenti supaya bunyi menang atau kalah terdengar jelas.
        if (b == Bunyi.MENANG || b == Bunyi.KALAH) hentikanMusik()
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
        val khas = tanda.getValue(kerajaanPemain).getValue(b)
        // Kabar yang tidak punya rekaman sendiri memakai tanda bunyi yang serupa.
        val pengganti = when (b) {
            Bunyi.DEWASA, Bunyi.PANGKAT -> Bunyi.UNIT_JADI
            Bunyi.KERAJAAN_RUNTUH -> Bunyi.ZAMAN
            Bunyi.TEMPA, Bunyi.KAMPUNG_DIRANGKUL, Bunyi.KAMPUNG_DIREBUT -> Bunyi.BANGUNAN_SELESAI
            Bunyi.KAMPUNG_DISERANG, Bunyi.KAMPUNG_LEPAS, Bunyi.DAMAI_RETAK, Bunyi.BERMUSUHAN -> Bunyi.DISERANG
            Bunyi.DAMAI_DIAJUKAN, Bunyi.DAMAI_DITOLAK -> Bunyi.UNIT_JADI
            Bunyi.DAMAI -> Bunyi.ZAMAN
            Bunyi.CUKAI_DIBAYAR -> Bunyi.CUKAI
            else -> null
        }
        if (pengganti != null) return mainkan(tanda.getValue(kerajaanPemain).getValue(pengganti).takeIf { it.isNotEmpty() } ?: efek.getValue(pengganti), keras, 1f, utama = 2)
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

    private fun jeda(b: Bunyi) = when (b) {
        Bunyi.TEBANG, Bunyi.TAMBANG, Bunyi.PETIK, Bunyi.BANGUN -> 300L
        // Suara hewan panjang: sesekali saja.
        Bunyi.TERNAK, Bunyi.TERNAK_AYAM, Bunyi.TERNAK_DOMBA -> 4000L
        Bunyi.PUKUL, Bunyi.PANAH -> 140L
        Bunyi.GUGUR, Bunyi.ROBOH, Bunyi.KARAM, Bunyi.CETBANG -> 250L
        Bunyi.JARING, Bunyi.CUKAI, Bunyi.CUKAI_DIBAYAR, Bunyi.GONGGONG -> 1500L
        else -> 0L
    }

    /** Musik menurut rumpun kerajaan pemain ([RupaKerajaan.rumpun]) selama layar permainan tampak; null = berhenti. */
    fun putarMusik(kerajaan: String?) {
        diinginkan = kerajaan
        diinginkan?.let { if (it in tanda) kerajaanPemain = it }
        aturMusik()
    }

    /** Berhenti sama sekali; permainan berikutnya memulai lagu dari awal. */
    private fun hentikanMusik() {
        diinginkan = null
        musik?.release()
        musik = null
        diputar = null
    }

    private fun aturMusik() {
        val mau = diinginkan?.takeIf { musikHidup }
        if (mau == null) {
            musik?.takeIf { it.isPlaying }?.pause()
            return
        }
        if (mau != diputar) {
            musik?.release()
            musik = buatMusik(mau)
            diputar = mau.takeIf { musik != null }
        }
        musik?.takeIf { !it.isPlaying }?.start()
    }

    private fun buatMusik(kerajaan: String): MediaPlayer? = try {
        MediaPlayer().apply {
            setAudioAttributes(atribut)
            konteks.assets.openFd("suara/musik_$kerajaan.ogg").use { setDataSource(it.fileDescriptor, it.startOffset, it.length) }
            isLooping = true
            aturVolume(this)
            prepare()
        }
    } catch (e: IOException) {
        null
    }

    fun lepas() {
        musik?.release()
        musik = null
        diputar = null
        kolam.release()
    }

    private companion object {
        /** Volume musik pada slider penuh; di bawah efek supaya tanda bunyi tetap terdengar. */
        const val VOLUME_MUSIK = 0.4f
        /** Bunyi hujan di latar, supaya yang lain tetap terdengar. */
        const val VOLUME_HUJAN = 0.22f
    }
}
