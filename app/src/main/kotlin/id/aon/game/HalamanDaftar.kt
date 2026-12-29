package id.aon.game

import android.app.Activity
import android.content.res.Configuration
import android.graphics.Color
import android.view.Gravity
import android.view.View
import android.view.ViewGroup.LayoutParams.MATCH_PARENT
import android.view.ViewGroup.LayoutParams.WRAP_CONTENT
import android.widget.EditText
import android.widget.LinearLayout
import id.aon.inti.PetaBawaan
import id.aon.inti.dwi
import id.aon.inti.jaringan.AturanRoom
import id.aon.inti.jaringan.Keadaan
import id.aon.inti.jaringan.RingkasRuang

/** Mengisi nama bila belum pernah, lalu memilih room yang tersedia atau membuat room baru. */
class HalamanDaftar(
    layar: Activity,
    private val bersama: Bersama,
    private val kerajaan: String,
    private val versi: Int,
    private val kabar: (String) -> Unit,
    private val kembali: () -> Unit,
) : LayarBersiap(layar) {
    private val mode = deretMode(bersama = true) { kembali() }
    private val diri = wadah()
    private val daftar = wadah()
    /** Isian nama dibuat sekali supaya tulisannya tidak hilang saat halaman disegarkan. */
    private val isianNama = alat.isian(dwi("Nama kamu", "Your name"), "", Bersama.PANJANG_NAMA) { pakaiNama(it) }
    private val gambarNama = gambarPusat(kerajaan)
    private val kartuNama = susunKartuNama()

    init { tata() }

    override fun kepala() = kepala(dwi("‹ Kembali", "‹ Back"), dwi("Permainan baru", "New game"), "") { kembali() }
    override fun satuKolom() = listOf<View>(mode) to listOf<View>(diri, daftar)
    override fun duaKolom() = listOf<View>(mode, diri) to listOf<View>(daftar)

    fun segarkan() {
        diri.removeAllViews()
        daftar.removeAllViews()
        if (bersama.nama.isEmpty()) {
            diri.addView(kartuNama)
            return
        }
        isiDiri()
        isiDaftar()
    }

    override fun onConfigurationChanged(baru: Configuration) {
        super.onConfigurationChanged(baru)
        gambarNama.layoutParams = ukuranGambar()
    }

    // ---- Nama ----

    /** Lebih kecil saat mendatar supaya isian dan tombolnya tidak perlu digulir. */
    private fun ukuranGambar() = LayoutParams(px(if (mendatar) 72 else 110), px(if (mendatar) 62 else 96))

    private fun susunKartuNama() = kotak().apply {
        gravity = Gravity.CENTER_HORIZONTAL
        addView(gambarNama, ukuranGambar())
        addView(alat.teks(dwi("Siapa namamu?", "What is your name?"), 23f).apply {
            typeface = Huruf.JUDUL
            gravity = Gravity.CENTER
        })
        addView(alat.teks(dwi("Nama ini dilihat pemain lain di room dan di obrolan. Nanti bisa diubah lagi.", "Other players see this name in rooms and in the chat. You can change it later."), 13f, Gaya.REDUP).apply {
            gravity = Gravity.CENTER
            setPadding(0, px(4), 0, px(12))
        })
        addView(isianNama, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        alat.tombol(dwi("Lanjut", "Next"), utama = true, wadah = this) { pakaiNama(isianNama) }.minHeight = px(48)
    }

    private fun pakaiNama(isian: EditText): Boolean {
        val nama = isian.text.toString().trim()
        if (nama.isEmpty()) { kabar(dwi("Isi nama dulu", "Enter a name first")); return false }
        tutupPapanKetik(isian)
        bersama.gantiNama(nama)
        bersama.sambungkan()
        segarkan()
        return true
    }

    private fun ubahNama() {
        val panel = Panel(layar, dwi("Ubah nama", "Change name"))
        val isian = alat.isian(dwi("Nama kamu", "Your name"), bersama.nama, Bersama.PANJANG_NAMA) { if (pakaiNama(it)) panel.tutup() }
        panel.isi.addView(isian)
        panel.tombol(dwi("Simpan", "Save"), utama = true) { if (pakaiNama(isian)) panel.tutup() }
        panel.tombol(dwi("Batal", "Cancel")) { panel.tutup() }
        panel.tampil()
    }

    // ---- Daftar room ----

    private fun isiDiri() {
        val kotak = kotak()
        val baris = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
        baris.addView(alat.lencanaHuruf(bersama.nama), LayoutParams(px(44), px(44)).apply { marginEnd = px(12) })
        val nama = wadah()
        nama.addView(alat.teks(bersama.nama, 17f, tebal = true))
        nama.addView(
            if (bersama.tersambung) alat.teks(dwi("● Tersambung", "● Connected") + if (bersama.online > 1) dwi(" · ${bersama.online} orang online", " · ${bersama.online} people online") else "", 12f, Perabot.HIJAU)
            else alat.teks(if (bersama.keadaan == Keadaan.BERHENTI) dwi("● Tidak tersambung", "● Not connected") else dwi("● Menyambung…", "● Connecting…"), 12f, Perabot.JINGGA),
        )
        baris.addView(nama, LayoutParams(0, WRAP_CONTENT, 1f))
        alat.kecil(baris, dwi("Ubah nama", "Change name"), 92) { ubahNama() }
        kotak.addView(baris, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        diri.addView(kotak)
        if (!bersama.tersambung) return
        alat.tombol(dwi("Buat room baru", "Create a new room"), utama = true, wadah = diri) { buatRoom() }.apply {
            textSize = 16f
            minHeight = px(50)
        }
        diri.addView(alat.teks(dwi("Pembuatnya menjadi pemilik room: ia menentukan kerajaan yang ikut, bot, dan kapan mulai.", "The creator becomes the host, who decides the kingdoms, the bots, and when to start."), 12f, Gaya.TERANG).apply {
            gravity = Gravity.CENTER
            setPadding(px(22), px(6), px(22), 0)
        })
    }

    private fun isiDaftar() {
        if (!bersama.tersambung) {
            val sebab = bersama.keterangan
            kosong(when (bersama.keadaan) {
                Keadaan.BERHENTI -> sebab.ifEmpty { dwi("Tidak tersambung ke server.", "Not connected to the server.") }
                else -> if (sebab.isEmpty()) dwi("Menyambung ke server…", "Connecting to the server…") else dwi("$sebab.\nMencoba lagi…", "$sebab.\nTrying again…")
            })
            return
        }
        alat.bagian(dwi("Room yang tersedia (${bersama.daftar.size})", "Available rooms (${bersama.daftar.size})"), daftar, Gaya.TERANG)
        if (bersama.daftar.isEmpty()) kosong(dwi("Belum ada room.\nBuat yang pertama, lalu ajak teman masuk.", "No rooms yet.\nCreate the first one, then invite your friends."))
        // Yang masih bisa diikuti bermain tampil lebih dulu.
        for (r in bersama.daftar.sortedWith(compareBy({ it.versi != versi }, { it.bermain }, { it.terbuka == 0 }))) kartuRoom(r)
    }

    private fun kosong(pesan: String) = daftar.addView(kotak().apply {
        gravity = Gravity.CENTER
        setPadding(px(16), px(32), px(16), px(32))
        addView(alat.teks(pesan, 14f, Gaya.REDUP).apply { gravity = Gravity.CENTER })
    })

    private fun kartuRoom(r: RingkasRuang) {
        val kotak = kotak()
        daftar.addView(kotak)
        val atas = LinearLayout(layar).apply { gravity = Gravity.CENTER_VERTICAL }
        atas.addView(alat.teks(r.nama, 17f, tebal = true), LayoutParams(0, WRAP_CONTENT, 1f))
        atas.addView(if (r.bermain) alat.cap(dwi("Bermain ${r.menit} mnt", "Playing ${r.menit} min"), BERMAIN) else alat.cap(dwi("Menunggu", "Waiting"), Perabot.SIAP))
        kotak.addView(atas, LayoutParams(MATCH_PARENT, WRAP_CONTENT))
        kotak.addView(alat.teks(dwi("Pemilik: ${r.tuan}", "Host: ${r.tuan}") + if (r.peta.isNotEmpty()) dwi("  ·  Peta: ${r.peta}", "  ·  Map: ${PetaBawaan.judul(r.peta)}") else "", 13f).apply { setPadding(0, px(2), 0, 0) })
        val isi = listOfNotNull(
            dwi("Pemain ${r.pemain} dari ${r.slot}", "${r.pemain} of ${r.slot} players").takeIf { !r.bermain } ?: dwi("${r.pemain} pemain", "${r.pemain} ${if (r.pemain == 1) "player" else "players"}"),
            dwi("${r.bot} bot", "${r.bot} ${if (r.bot == 1) "bot" else "bots"}").takeIf { r.bot > 0 }, dwi("${r.penonton} penonton", "${r.penonton} ${if (r.penonton == 1) "spectator" else "spectators"}").takeIf { r.penonton > 0 },
        )
        kotak.addView(alat.teks(isi.joinToString("  ·  "), 13f, Gaya.REDUP))
        if (r.versi != versi) {
            kotak.addView(alat.teks(if (r.versi > versi) dwi("Room ini memakai versi yang lebih baru. Perbarui game kamu.", "This room uses a newer version. Please update your game.") else dwi("Room ini memakai versi lama.", "This room uses an older version."), 13f, Perabot.JINGGA))
            return
        }
        val bisaMain = !r.bermain && r.terbuka > 0
        if (bisaMain) alat.deret(kotak, listOf(dwi("Ikut bermain", "Join the game"), dwi("Menonton", "Watch")), nyala = 0, ukuran = 14f) { bersama.server?.masuk(r.kode, penonton = it == 1) }
        else {
            kotak.addView(alat.teks(if (r.bermain) dwi("Permainan sudah berjalan, jadi hanya bisa ditonton.", "The game is in progress, so you can only watch.") else dwi("Slot pemain sudah penuh.", "All player slots are taken."), 12f, Gaya.REDUP).apply { setPadding(0, px(4), 0, 0) })
            alat.tombol(dwi("Menonton", "Watch"), wadah = kotak) { bersama.server?.masuk(r.kode, penonton = true) }
        }
    }

    private fun buatRoom() {
        val panel = Panel(layar, dwi("Room baru", "New room"))
        fun buat(isian: EditText) {
            tutupPapanKetik(isian)
            val kursi = AturanRoom.kursiAwal(kerajaan)
            bersama.server?.buat(isian.text.toString(), kursi, minOf(AturanRoom.SLOT_AWAL, kursi.size), kerajaan)
            panel.tutup()
        }
        panel.isi.addView(panel.teks(dwi("Beri nama supaya temanmu mudah menemukannya.", "Give it a name your friends will find easily."), 13f, Gaya.REDUP).apply {
            gravity = Gravity.CENTER
            setPadding(0, 0, 0, px(10))
        })
        val isian = alat.isian(dwi("Nama room", "Room name"), dwi("Room ${bersama.nama}", "${bersama.nama}'s room"), 24) { buat(it) }
        panel.isi.addView(isian)
        panel.tombol(dwi("Buat room", "Create room"), utama = true) { buat(isian) }
        panel.tombol(dwi("Batal", "Cancel")) { panel.tutup() }
        panel.tampil()
    }

    private companion object {
        val BERMAIN = Color.rgb(128, 74, 30)
    }
}
