package id.aon.game

import android.app.Activity
import android.content.res.Configuration
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.os.Build
import id.aon.inti.DaftarKerajaan
import id.aon.inti.Kendali
import id.aon.inti.Permainan
import id.aon.inti.Peta
import id.aon.inti.Persiapan
import id.aon.inti.Susunan
import id.aon.inti.PetaBuatan
import id.aon.inti.Rancangan
import id.aon.inti.Tim
import id.aon.inti.dwi
import id.aon.inti.jaringan.AturanRoom
import id.aon.inti.jaringan.DuniaPermainan
import id.aon.inti.jaringan.RingkasPeta

class MainActivity : Activity() {
    private lateinit var awal: LayarAwal
    private var wilayah: TampilanWilayah? = null
    private var persiapan: LayarPersiapan? = null
    private var daftarPeta: LayarPeta? = null
    private var editor: LayarEditor? = null
    private val koleksi by lazy { KoleksiPeta(this) }
    private enum class Tampak { AWAL, PERSIAPAN, WILAYAH, ROOM, BERSAMA, PETA, EDITOR }
    private var tampak = Tampak.AWAL
    private val diWilayah get() = tampak == Tampak.WILAYAH
    // Sprite dimuat sekali saja, juga saat memulai permainan baru.
    private val gambar by lazy { Gambar(assets) }
    private val simpanan by lazy { BerkasSimpan(this) }
    // Dimuat sejak aplikasi dibuka, supaya bunyi pertama di permainan tidak terlambat.
    private lateinit var suara: Suara

    /** Multiplayer; ada sejak "Main bersama" dibuka sampai pemain kembali ke layar persiapan. */
    private var bersama: Bersama? = null
    private var layarRoom: LayarRoom? = null
    /** Permainan bersama yang sedang berjalan; tidak pernah menyentuh simpanan permainan sendiri. */
    private var wilayahBersama: TampilanWilayah? = null
    /** Jendela obrolan yang sedang terbuka, di room maupun di permainan. */
    private var panelObrolan: PanelObrolan? = null

    // Simpan berkala, berjaga bila aplikasi mati mendadak.
    private val berkala = Handler(Looper.getMainLooper())
    private val simpanBerkala: Runnable = Runnable {
        simpanGame()
        berkala.postDelayed(simpanBerkala, SELANG_SIMPAN)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        pakaiRefreshTertinggi()
        Gaya.siapkan(assets)
        PilihanBahasa(this).pakai()
        suara = Suara(this)
        awal = LayarAwal(this, { lanjutkan() }, { siapkan() }, { bukaPanduan() }, { bukaPeta { bukaAwal() } }) { pengaturanAwal() }
        if (savedInstanceState?.getBoolean("diWilayah") == true && muatWilayah() != null) lanjutkan() else bukaAwal()
    }

    /** HP diputar: layarnya tidak dibuat ulang, jadi panel yang sedang terbuka menyesuaikan diri. */
    override fun onConfigurationChanged(baru: Configuration) {
        super.onConfigurationChanged(baru)
        Panel.diputar(baru)
    }

    override fun onResume() {
        super.onResume()
        berkala.postDelayed(simpanBerkala, SELANG_SIMPAN)
    }

    override fun onPause() {
        berkala.removeCallbacks(simpanBerkala)
        simpanGame()
        editor?.takeIf { tampak == Tampak.EDITOR }?.amankan()
        super.onPause()
    }

    /** Minta refresh rate tertinggi layar (mis. 120 Hz), pada resolusi yang sama. */
    @Suppress("DEPRECATION")
    private fun pakaiRefreshTertinggi() {
        val layar = windowManager.defaultDisplay
        val kini = layar.mode
        val terbaik = layar.supportedModes
            .filter { it.physicalWidth == kini.physicalWidth && it.physicalHeight == kini.physicalHeight }
            .maxByOrNull { it.refreshRate } ?: return
        window.attributes = window.attributes.apply { preferredDisplayModeId = terbaik.modeId }
    }

    private fun buatWilayah(susunan: Susunan, peta: Peta = susunan.buatPeta()) = TampilanWilayah(
        this, gambar, suara, Permainan(peta, susunan),
        menu = { bukaMenu() }, keluar = { bukaAwal() }, mainLagi = { siapkan() },
    )

    /** Permainan yang sedang ada di memori, atau dimuat dari simpanan; null bila belum pernah main. */
    private fun muatWilayah(): TampilanWilayah? {
        wilayah?.let { return it }
        val isi = simpanan.baca() ?: return null
        return buatWilayah(isi.susunan, isi.peta()).takeIf { it.pulihkan(isi) }.also { wilayah = it }
    }

    /** Permainan yang belum berjalan tidak disimpan; yang sudah tamat dibuang simpanannya. */
    private fun simpanGame(): Boolean {
        val layar = wilayah ?: return false
        if (layar.tamat) {
            simpanan.hapus()
            return false
        }
        if (layar.permainan.waktu == 0f) return false
        return simpanan.tulis(layar.letakKamera, layar.permainan)
    }

    override fun onDestroy() {
        suara.lepas()
        panelObrolan?.tutup()
        bersama?.putuskan()
        super.onDestroy()
    }

    private fun lanjutkan() {
        val layar = muatWilayah()?.takeIf { !it.tamat } ?: return siapkan()
        bukaWilayah(layar)
    }

    // Layar wilayah tetap di memori, sehingga permainan tidak hilang saat kembali ke peta.
    private fun bukaWilayah(layar: TampilanWilayah) {
        tampak = Tampak.WILAYAH
        persiapan = null
        layar.dijeda = false
        setContentView(layar)
        suara.rumpun = RupaKerajaan.dari(layar.permainan.kerajaan.kode).rumpun
    }

    /** Menu jeda: permainan berhenti selama menu terbuka. */
    private fun bukaMenu() {
        val layar = wilayah ?: return
        layar.dijeda = true
        val panel = Panel(this, dwi("Permainan dijeda", "Game paused"))
        fun pilihan(judul: String, utama: Boolean = false, aksi: () -> Unit) =
            panel.tombol(judul, utama) {
                panel.tutup()
                aksi()
            }
        pilihan(dwi("Lanjutkan", "Continue"), utama = true) { layar.dijeda = false }
        pilihan(dwi("Simpan permainan", "Save game")) {
            layar.beriTahu(if (simpanGame()) dwi("Permainan disimpan", "Game saved") else dwi("Gagal menyimpan", "Could not save"))
            layar.dijeda = false
        }
        pilihan(dwi("Cara bermain", "How to play")) { bukaPanduan { bukaMenu() } }
        pilihan(dwi("Pengaturan", "Settings")) { pengaturanPermainan(layar) }
        pilihan(dwi("Menyerah", "Surrender")) { if (!layar.tamat) tanyaMenyerah(layar) { layar.dijeda = false; layar.menyerah() } }
        pilihan(dwi("Permainan baru", "New game")) { siapkan() }
        pilihan(dwi("Simpan dan keluar", "Save and quit")) {
            simpanGame()
            bukaAwal()
        }
        panel.dialog.setOnCancelListener { layar.dijeda = false }
        panel.tampil()
    }

    /** Tanya dulu sebelum kerajaan benar-benar menyerah; [terus] dipanggil sesudah konfirmasi. */
    private fun tanyaMenyerah(layar: TampilanWilayah, terus: () -> Unit) {
        if (layar.tamat || layar.permainan.kalah(layar.permainan.sudut)) return
        val panel = Panel(this, dwi("Menyerah?", "Surrender?"))
        panel.isi.addView(panel.teks(dwi("Kerajaanmu akan runtuh dan kamu kalah. Ini tidak bisa dibatalkan.", "Your kingdom will fall and you will lose. This cannot be undone.")))
        panel.tombol(dwi("Ya, menyerah", "Yes, surrender"), utama = true) {
            panel.tutup()
            terus()
        }
        panel.tombol(dwi("Batal", "Cancel")) { panel.tutup() }
        panel.tampil()
    }

    private fun pengaturanAwal(): Unit = Pengaturan(this, suara, diAwal = true, { muatWilayah()?.permainan }, bahasaBerganti = {
        wilayah?.gantiBahasa()
        awal.lanjutan = judulLanjutan()
        pengaturanAwal()
    }).tampilkan()

    private fun pengaturanPermainan(layar: TampilanWilayah): Unit = Pengaturan(
        this, suara, diAwal = false, { layar.permainan }, ditutup = { bukaMenu() },
        bahasaBerganti = { layar.gantiBahasa(); pengaturanPermainan(layar) },
    ).tampilkan()

    /** Tanpa cheat: di satu HP saja akan membuat permainannya berbeda dari yang lain. */
    private fun pengaturanBersama(): Unit = Pengaturan(
        this, suara, diAwal = false, { null }, ditutup = { menuBersama() },
        bahasaBerganti = { wilayahBersama?.gantiBahasa(); layarRoom?.gantiBahasa(); pengaturanBersama() }, bolehCheat = false,
    ).tampilkan()

    /** Panduan bergambar kerajaan yang sedang dimainkan. */
    private fun bukaPanduan(ditutup: () -> Unit = {}) =
        PanelPanduan(this, (wilayahBersama ?: wilayah)?.permainan?.kerajaan?.kode ?: "sriwijaya", ditutup).tampilkan()

    /** Layar sebelum bermain. Permainan yang sedang ada baru diganti sesudah tombol mulai ditekan. */
    private fun siapkan() {
        val dariWilayah = diWilayah && wilayah?.tamat == false
        simpanGame()
        tampak = Tampak.PERSIAPAN
        daftarPeta = null
        editor = null
        persiapan = LayarPersiapan(
            this, adaLama = judulLanjutan() != null, koleksi,
            mulai = { susunan ->
                simpanan.hapus()
                bukaWilayah(buatWilayah(susunan).also { wilayah = it })
            },
            bersama = { mainBersama() },
            gantiPeta = { bukaPeta { siapkan() } },
            kembali = { if (dariWilayah) lanjutkan() else bukaAwal() },
        )
        setContentView(persiapan)
    }

    /** Semua peta dan editornya. Peta yang dipilih langsung dipakai di layar sebelum bermain. */
    private fun bukaPeta(tab: LayarPeta.Tab = LayarPeta.Tab.BAWAAN, kembali: () -> Unit) {
        simpanGame()
        tampak = Tampak.PETA
        persiapan = null
        editor = null
        daftarPeta = LayarPeta(this, koleksi, untukRoom = false, tab, ::mainkanPeta, { r, asal -> sunting(r, asal, kembali) }, kembali)
        setContentView(daftarPeta)
    }

    private fun mainkanPeta(p: PetaBuatan?) {
        daftarPeta = null
        editor = null
        siapkan()
        persiapan?.pakaiPeta(p)
    }

    /** Editor peta; [kembali] = tujuan tombol kembali di halaman peta sesudahnya. */
    private fun sunting(r: Rancangan, asal: PetaBuatan, kembali: () -> Unit) {
        // Permainan yang sudah tersimpan tidak ikut memakan memori; nanti dimuat lagi.
        if (simpanGame()) wilayah = null
        tampak = Tampak.EDITOR
        daftarPeta = null
        editor = LayarEditor(this, gambar, koleksi, r, asal, ::mainkanPeta) { bukaPeta(LayarPeta.Tab.BUATANKU, kembali) }
        setContentView(editor)
    }

    /** Pemilik room memilih peta. Roomnya tetap tersambung selama memilih. */
    private fun bukaPetaRoom() {
        val b = bersama ?: return
        tampak = Tampak.PETA
        daftarPeta = LayarPeta(this, koleksi, untukRoom = true, pakai = { p ->
            val r = b.ruang
            if (r != null && r.akuTuan) b.server?.aturPeta(
                p?.let(::RingkasPeta),
                // Di peta buatan kerajaan mana pun boleh muncul di titik mana pun, jadi semuanya dibuka.
                if (p == null) emptyList() else AturanRoom.bukaHanya(r.kursi, DaftarKerajaan.semua.map { it.kode }.toSet()),
            )
            bukaRoom()
        }, bukaEditor = { _, _ -> }, kembali = { bukaRoom() })
        setContentView(daftarPeta)
    }

    /** Bermain dengan pemain lain lewat internet: daftar room, isi room, lalu permainannya. */
    private fun mainBersama() {
        @Suppress("DEPRECATION")
        val versi = packageManager.getPackageInfo(packageName, 0).versionCode
        val b = Bersama(this, versi) { m, potret -> DuniaPermainan.buat(m, potret, koleksi::cariAtauUnduh) }
        b.pendengar = object : Bersama.Pendengar {
            override fun berubah() {
                // Room ditutup server, mis. karena server dinyalakan ulang.
                if (tampak == Tampak.BERSAMA && b.ruang == null && wilayahBersama?.permainan?.hasil == null) {
                    bukaRoom()
                    layarRoom?.kabar(dwi("Permainannya sudah tidak ada di server", "That game is no longer on the server"))
                } else if (tampak == Tampak.PETA) {
                    // Room ditutup atau berpindah pemilik selagi memilih peta.
                    if (b.ruang?.akuTuan != true) bukaRoom()
                } else if (tampak == Tampak.ROOM) layarRoom?.susun()
                else wilayahBersama?.invalidate()
            }

            override fun kabar(pesan: String) {
                if (tampak == Tampak.BERSAMA) wilayahBersama?.beriTahu(pesan) else layarRoom?.kabar(pesan)
            }

            override fun dimulai() = bukaBersama(b)
            override fun tamat(pemenang: Int) = Unit
            override fun obrolan() {
                panelObrolan?.segarkan()
                if (tampak == Tampak.ROOM) layarRoom?.obrolanBerubah() else wilayahBersama?.invalidate()
            }
        }
        bersama = b
        val awal = Persiapan.dari(getSharedPreferences("persiapan", MODE_PRIVATE).getString("terakhir", null))
        layarRoom = LayarRoom(this, b, awal.saya, versi, koleksi, gantiPeta = { bukaPetaRoom() }, obrolan = { bukaObrolan() }) { tutupBersama() }
        bukaRoom()
        b.sambungkan()
    }

    private fun bukaObrolan() {
        val b = bersama ?: return
        if (panelObrolan != null) return
        panelObrolan = PanelObrolan(this, b) {
            panelObrolan = null
            if (tampak == Tampak.ROOM) layarRoom?.obrolanBerubah() else wilayahBersama?.invalidate()
        }.also { it.tampilkan() }
    }

    private fun bukaRoom() {
        val layar = layarRoom ?: return
        tampak = Tampak.ROOM
        daftarPeta = null
        persiapan = null
        wilayahBersama = null
        setContentView(layar)
        layar.susun()
    }

    private fun tutupBersama() {
        panelObrolan?.tutup()
        bersama?.putuskan()
        bersama = null
        layarRoom = null
        siapkan()
    }

    /** Permainan bersama siap dimainkan: baru dimulai, atau dimuat ulang sesudah sambungan terputus. */
    private fun bukaBersama(b: Bersama) {
        val dunia = b.main.dunia as? DuniaPermainan ?: return
        val lama = wilayahBersama?.takeIf { tampak == Tampak.BERSAMA && it.permainan.hasil == null }
        lama?.let { dunia.teruskanPilihan(it.permainan) }
        // Permainan yang baru dimulai langsung tampak.
        if (lama == null) panelObrolan?.tutup()
        // Permainan sendiri tidak ikut memakan memori; nanti dimuat lagi dari simpanannya.
        simpanGame()
        wilayah = null
        val layar = TampilanWilayah(
            this, gambar, suara, dunia.permainan,
            menu = { menuBersama() }, keluar = { selesaiBersama() }, mainLagi = {}, bersama = b, obrolan = { bukaObrolan() },
        )
        lama?.let(layar::teruskan)
        wilayahBersama = layar
        tampak = Tampak.BERSAMA
        setContentView(layar)
        suara.rumpun = RupaKerajaan.dari(layar.permainan.kerajaan.kode).rumpun
    }

    /** Menu saat bermain bersama; permainannya tetap berjalan. */
    private fun menuBersama() {
        val panel = Panel(this, dwi("Permainan tetap berjalan", "The game keeps running"))
        fun pilihan(judul: String, utama: Boolean = false, aksi: () -> Unit) = panel.tombol(judul, utama) { panel.tutup(); aksi() }
        pilihan(dwi("Kembali bermain", "Back to the game"), utama = true) {}
        pilihan(dwi("Obrolan", "Chat")) { bukaObrolan() }
        pilihan(dwi("Cara bermain", "How to play")) { bukaPanduan { menuBersama() } }
        pilihan(dwi("Pengaturan", "Settings")) { pengaturanBersama() }
        wilayahBersama?.let { w -> if (!w.tamat) pilihan(dwi("Menyerah", "Surrender")) { tanyaMenyerah(w) { w.menyerah() } } }
        pilihan(dwi("Keluar dari permainan", "Leave the game")) { tanyaKeluarBersama() }
        panel.tampil()
    }

    private fun tanyaKeluarBersama() {
        val p = wilayahBersama?.permainan ?: return
        if (p.penonton || p.kalah(p.sudut) || p.hasil != null) return selesaiBersama()
        val panel = Panel(this, dwi("Keluar dari permainan?", "Leave the game?"))
        panel.isi.addView(panel.teks(dwi("Kerajaan ${p.kerajaan.nama} akan diteruskan komputer, dan kamu tidak bisa memainkannya lagi.", "The computer will take over ${p.kerajaan.nama}, and you will not be able to play it again.")))
        panel.tombol(dwi("Keluar", "Leave"), utama = true) { panel.tutup(); selesaiBersama() }
        panel.tombol(dwi("Tetap bermain", "Keep playing")) { panel.tutup() }
        panel.tampil()
    }

    /** Kembali ke room bila permainannya selesai; selain itu keluar dari roomnya. */
    private fun selesaiBersama() {
        val belumSelesai = wilayahBersama?.permainan?.hasil == null
        bukaRoom()
        if (belumSelesai) bersama?.keluarRoom()
    }

    /** Keterangan permainan yang bisa dilanjutkan, atau null. */
    private fun judulLanjutan(): String? {
        val layar = wilayah
        if (layar != null) {
            val p = layar.permainan
            return if (!layar.tamat && p.waktu > 0f) keterangan(p.susunan, p.waktu) else null
        }
        val isi = simpanan.baca() ?: return null
        return keterangan(isi.susunan, isi.waktu)
    }

    private fun keterangan(s: Susunan, detik: Float): String {
        val saya = s.peserta[s.saya.coerceAtLeast(0)]
        val sekutu = s.peserta.count { it !== saya && it.tim != Tim.NETRAL && it.tim == saya.tim }
        val lawan = s.peserta.filter { it !== saya && (it.tim == Tim.NETRAL || it.tim != saya.tim) }
        val siapa = (if (sekutu > 0) dwi("bersama $sekutu sekutu ", "with $sekutu ${if (sekutu == 1) "ally" else "allies"} ") else "") + when (lawan.size) {
            0 -> dwi("tanpa lawan", "without opponents")
            1 -> dwi("melawan ${DaftarKerajaan.nama(lawan[0].kerajaan)}", "against ${DaftarKerajaan.nama(lawan[0].kerajaan)}") + if (lawan[0].kendali == Kendali.KOMPUTER) " (${lawan[0].kesulitan.nama})" else ""
            else -> dwi("melawan ${lawan.size} kerajaan", "against ${lawan.size} kingdoms")
        }
        val dimana = s.petaBuatan?.let { dwi(" di ${it.judul}", " on ${it.sebutan}") } ?: ""
        return dwi("${DaftarKerajaan.nama(saya.kerajaan)} $siapa$dimana, ${(detik / 60).toInt()} menit", "${DaftarKerajaan.nama(saya.kerajaan)} $siapa$dimana, ${(detik / 60).toInt()} min")
    }

    private fun bukaAwal() {
        tampak = Tampak.AWAL
        persiapan = null
        daftarPeta = null
        editor = null
        awal.lanjutan = judulLanjutan()
        setContentView(awal)
    }

    @Deprecated("Deprecated in Java")
    @Suppress("DEPRECATION")
    override fun onBackPressed() {
        when (tampak) {
            Tampak.WILAYAH -> if (wilayah?.tutupPeta() != true) bukaMenu()
            Tampak.BERSAMA -> if (wilayahBersama?.tutupPeta() != true) if (wilayahBersama?.tamat == true) selesaiBersama() else menuBersama()
            Tampak.ROOM -> layarRoom?.mundur()
            Tampak.PERSIAPAN -> persiapan?.kembali?.invoke()
            Tampak.PETA -> daftarPeta?.kembali?.invoke()
            Tampak.EDITOR -> editor?.keluar()
            Tampak.AWAL -> super.onBackPressed()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putBoolean("diWilayah", diWilayah)
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus && Build.VERSION.SDK_INT >= 30) {
            window.insetsController?.let {
                it.systemBarsBehavior = WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
                it.hide(WindowInsets.Type.systemBars())
            }
        }
    }

    private companion object {
        const val SELANG_SIMPAN = 60_000L
    }
}
