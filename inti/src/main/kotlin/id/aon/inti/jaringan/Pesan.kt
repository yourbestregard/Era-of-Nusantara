package id.aon.inti.jaringan

import id.aon.inti.Aturan
import id.aon.inti.DaftarKerajaan
import id.aon.inti.Persiapan
import id.aon.inti.PetaBawaan
import id.aon.inti.PetaBuatan
import id.aon.inti.Susunan
import id.aon.inti.Tim
import id.aon.inti.dwi

/** Satu baris di daftar room. */
class RingkasRuang(
    val kode: String, val nama: String, val bermain: Boolean, val versi: Int, val tuan: String,
    val kursi: Int, val pemain: Int, val terbuka: Int, val bot: Int, val penonton: Int, val menit: Int,
    /** Banyaknya slot pemain; [terbuka] di antaranya masih kosong. */
    val slot: Int = pemain + terbuka,
    /** Judul petanya; kosong bila peta Nusantara. */
    val peta: String = "",
)

/** Keterangan sebuah peta buatan tanpa isinya, seperti di daftar peta komunitas. [milik] = dikirim dari HP ini. */
class RingkasPeta(
    val kode: String, val judul: String, val pembuat: String, val titik: Int,
    val lebar: Int = 0, val tinggi: Int = 0, val dimainkan: Int = 0, val milik: Boolean = false,
) {
    constructor(p: PetaBuatan) : this(p.kode, p.judul, p.pembuat, p.titik.size, p.lebar, p.tinggi)

    /** Judul untuk ditampilkan, lihat [PetaBawaan.judul]. */
    val sebutan get() = PetaBawaan.judul(kode, judul)
}

/** Kerajaan yang ikut di room: dibuka untuk pemain atau dimainkan bot. [orang] = id pemain yang memilihnya, 0 bila belum ada; [titik] = titik munculnya di peta buatan, -1 bila belum dipilih. */
data class Kursi(val kerajaan: String, val bot: Boolean = false, val tingkat: Int = 0, val orang: Int = 0, val titik: Int = -1)

class Orang(val id: Int, val nama: String, val penonton: Boolean, val siap: Boolean, val hadir: Boolean)

/** Keadaan room yang sedang diikuti; [saya] dan [tuan] menunjuk [Orang.id]. */
class IsiRuang(
    val kode: String, val nama: String, val bermain: Boolean, val versi: Int, val tuan: Int, val saya: Int,
    val kursi: List<Kursi>, val orang: List<Orang>, val slot: Int = 0,
    /** Pilihan permainannya; null bila servernya belum mengenalnya, jadi berlaku bawaannya. */
    val aturan: Aturan? = null,
    /** Tim tiap kerajaan; yang tidak disebut netral. */
    val tim: Map<String, Int> = emptyMap(),
    /** Peta yang dipilih pemilik room; null = Nusantara. */
    val peta: RingkasPeta? = null,
    /** Servernya sudah mengenal peta buatan. */
    val kenalPeta: Boolean = false,
) {
    val pemain get() = orang.filter { !it.penonton }
    val penonton get() = orang.filter { it.penonton }
    val slotKosong get() = maxOf(0, slot - pemain.size)
    val aku get() = orang.firstOrNull { it.id == saya }
    val akuTuan get() = saya == tuan
    val kursiku get() = kursi.firstOrNull { it.orang == saya }
    fun orangDi(k: Kursi) = orang.firstOrNull { it.id == k.orang }
    fun kursiDari(o: Orang) = kursi.firstOrNull { it.orang == o.id }
    /** Kerajaan yang menempati titik muncul [n]. */
    fun kursiDiTitik(n: Int) = kursi.firstOrNull { it.titik == n && (it.bot || it.orang != 0) }
    /** Yang masih harus dipilih pemain di HP ini sebelum siap, atau null. */
    val belumMemilih get() = when {
        kursiku == null -> dwi("Pilih kerajaanmu dulu", "Choose your kingdom first")
        peta != null && kursiku!!.titik < 0 -> dwi("Ketuk titik di peta untuk memilih tempat munculmu", "Tap a point on the map to choose where you start")
        else -> null
    }

    /** null bila permainan bisa dimulai; selain itu alasannya. Aturannya sama dengan di server. */
    fun alasanTidakBisaMulai(): String? {
        val belum = orang.filter { it.hadir && !it.penonton && it.id != tuan && !it.siap }
        val bermain = kursi.filter { orangDi(it)?.hadir == true }
        return when {
            !akuTuan -> dwi("Menunggu pemilik room memulai", "Waiting for the host to start")
            aku?.penonton == false && belumMemilih != null -> belumMemilih
            bermain.isEmpty() -> dwi("Belum ada pemain yang memilih kerajaan", "No player has chosen a kingdom yet")
            bermain.size + kursi.count { it.bot } < 2 -> dwi("Tunggu pemain lain atau tambahkan bot", "Wait for another player or add a bot")
            peta != null && bermain.size + kursi.count { it.bot } > peta.titik -> dwi("Peta ini hanya punya ${peta.titik} titik muncul. Kurangi botnya", "This map has only ${peta.titik} starting points. Remove some bots")
            belum.isNotEmpty() -> dwi("Menunggu siap: ${belum.joinToString { it.nama }}", "Waiting for: ${belum.joinToString { it.nama }}")
            else -> null
        }
    }
}

/**
 * Yang perlu diketahui sebelum mulai: semuanya setim, atau ada yang hanya bisa mendatangi lawan lewat laut.
 * null bila tidak ada. [buatan] = isi [IsiRuang.peta] bila sudah diunduh.
 */
fun IsiRuang.peringatan(buatan: PetaBuatan? = null): String? {
    val peserta = kursi.filter { it.bot || it.orang != 0 }
    val ikut = peserta.map { it.kerajaan }
    fun lawan(a: String, b: String) = a != b && (tim[a] ?: Tim.NETRAL).let { it == Tim.NETRAL || it != tim[b] }
    /** Bisa saling didatangi lewat darat; null bila letaknya belum diketahui. */
    val sedaratan: ((String, String) -> Boolean)? = when {
        peta == null -> { a, b -> b in Persiapan.sepulau(a) }
        buatan == null || peserta.any { !it.bot && it.titik < 0 } || peserta.size > buatan.titik.size -> null
        else -> Susunan.bagikan(buatan, peserta.map { it.kerajaan to it.titik }).let { letak ->
            { a, b -> buatan.sedaratan(letak.getValue(a), letak.getValue(b)) }
        }
    }
    val sendirian = if (sedaratan == null) emptyList() else ikut.filter { k -> ikut.none { lawan(k, it) && sedaratan(k, it) } }
    return when {
        ikut.size < 2 -> null
        ikut.none { a -> ikut.any { lawan(a, it) } } -> dwi("Semuanya setim: tidak ada yang bisa diserang.", "Everyone is on one team: there is nobody to attack.")
        sendirian.isEmpty() -> null
        sendirian.size == ikut.size -> dwi("Semua lawan berada di pulau berbeda. Untuk saling menyerang perlu dermaga dan jung.", "All opponents are on different islands. Attacking each other takes docks and jongs.")
        else -> {
            val sepi = sendirian.none { k -> ikut.any { it != k && sedaratan!!(k, it) } }
            val nama = sendirian.joinToString { DaftarKerajaan.nama(it) }
            val sendiri = if (sepi) dwi("sendirian", "alone") else dwi("tanpa lawan", "without opponents")
            dwi("$nama $sendiri di pulaunya. Untuk menyerang perlu dermaga dan jung.", "On their island, $sendiri: $nama. Attacking takes docks and jongs.")
        }
    }
}

/** Peserta permainan menurut urutan nomor pihaknya; [nama] kosong untuk bot. */
class PesertaRuang(val kerajaan: String, val bot: Boolean, val tingkat: Int, val nama: String, val titik: Int = -1)

/** Perintah semua pemain dan pergantian kendali yang berlaku di giliran [n]. */
class IsiGiliran(val n: Int, val perintah: List<Pair<Int, String>>, val kendali: List<Pair<Int, Boolean>>)

enum class Keadaan { MENYAMBUNG, TERSAMBUNG, TERPUTUS, BERHENTI }

/** Semua yang datang dari server, ditambah perubahan keadaan sambungannya. */
sealed class Pesan {
    class Sambungan(val keadaan: Keadaan, val keterangan: String = "") : Pesan()
    class Daftar(val ruang: List<RingkasRuang>, val online: Int) : Pesan()
    class Ruang(val isi: IsiRuang) : Pesan()
    class Obrolan(val ucapan: Ucapan) : Pesan()
    /** Obrolan sebelum HP ini masuk atau tersambung lagi. */
    class Riwayat(val isi: List<Ucapan>) : Pesan()
    /** Tidak lagi di room mana pun. */
    object Keluar : Pesan()
    class Galat(val pesan: String) : Pesan()

    /** Permainan dimulai atau dimuat ulang; [potret] lebih dari nol bila [Potret] menyusul. [saya] -1 = penonton. */
    class Mulai(
        val sesi: Int, val benih: Int, val peserta: List<PesertaRuang>, val saya: Int,
        val selang: Int, val langkah: Int, val selangCap: Int, val potret: Int, val aturan: Aturan = Aturan(),
        val tim: Map<String, Int> = emptyMap(),
        /** Peta tempat bermain; null = Nusantara. Isinya diambil dari HP ini atau dari server. */
        val peta: RingkasPeta? = null,
    ) : Pesan()
    class Potret(val n: Int, val sesi: Int, val data: ByteArray) : Pesan()
    /** Semua giliran sampai [n] yang belum diterima; yang tidak disebut di [isi] kosong. */
    class Susul(val n: Int, val isi: List<IsiGiliran>) : Pesan()
    class Giliran(val isi: IsiGiliran) : Pesan()
    class Tunggu(val siapa: List<String>) : Pesan()
    object Lanjut : Pesan()
    object MintaPotret : Pesan()
    /** Keadaan di HP ini berbeda dari pemain lain; [Mulai] baru akan datang. */
    object Selisih : Pesan()
    class Tamat(val pemenang: Int) : Pesan()

    companion object {
        /** null bila pesannya tidak dikenal, mis. dari server yang lebih baru. */
        internal fun baca(teks: String): Pesan? {
            val p = Json.baca(teks) as? Map<*, *> ?: return null
            return when (p.teks("t")) {
                "daftar" -> Daftar(p.objek("ruang").map(::ringkas), p.angka("online"))
                "ruang" -> Ruang(ruang(p))
                "obrolan" -> Obrolan(ucapan(p))
                "riwayat" -> Riwayat(p.objek("isi").map(::ucapan))
                "halo" -> if (p["ruang"] == null) Keluar else null
                "keluar" -> Keluar
                "galat" -> Galat(PesanServer.terjemah(p.teks("pesan")))
                "mulai" -> Mulai(
                    p.angka("s"), p.angka("benih"),
                    p.objek("peserta").map { PesertaRuang(it.teks("kerajaan"), it.ya("bot"), it.angka("tingkat"), it.teks("nama"), it.angka("titik", -1)) },
                    p.angka("saya", -1), p.angka("selang", 100), p.angka("langkah", 6), p.angka("cap", 50), p.angka("potret"),
                    aturan(p) ?: Aturan(), tim(p), (p["peta"] as? Map<*, *>)?.let(::peta),
                )
                "susul" -> Susul(p.angka("n"), p.larik("isi").filterIsInstance<List<*>>().map {
                    giliran((it[0] as Number).toInt(), it[1] as List<*>, it[2] as List<*>)
                })
                "g" -> Giliran(giliran(p.angka("n"), p.larik("p"), p.larik("k")))
                "tunggu" -> Tunggu(p.larik("siapa").map(Any?::toString))
                "lanjut" -> Lanjut
                "minta_potret" -> MintaPotret
                "selisih" -> Selisih
                "tamat" -> Tamat(p.angka("pemenang", -1))
                else -> null
            }
        }

        private fun giliran(n: Int, perintah: List<*>, kendali: List<*>) = IsiGiliran(
            n,
            perintah.filterIsInstance<List<*>>().map { (it[0] as Number).toInt() to it[1] as String },
            kendali.filterIsInstance<List<*>>().map { (it[0] as Number).toInt() to (it[1] == true) },
        )

        private fun ringkas(p: Map<*, *>) = RingkasRuang(
            p.teks("kode"), p.teks("nama"), p.teks("status") == "bermain", p.angka("versi"), p.teks("tuan"),
            p.angka("kursi"), p.angka("pemain"), p.angka("terbuka"), p.angka("bot"), p.angka("penonton"), p.angka("menit"), p.angka("slot"), p.teks("peta"),
        )

        private fun ucapan(p: Map<*, *>) = Ucapan(p.angka("no"), p.angka("dari"), p.teks("nama"), p.ya("penonton"), p.teks("kerajaan"), p.teks("isi"))

        private fun ruang(p: Map<*, *>) = IsiRuang(
            p.teks("kode"), p.teks("nama"), p.teks("status") == "bermain", p.angka("versi"), p.angka("tuan"), p.angka("saya"),
            p.objek("kursi").map { Kursi(it.teks("kerajaan"), it.ya("bot"), it.angka("tingkat"), it.angka("orang"), it.angka("titik", -1)) },
            p.objek("orang").map { Orang(it.angka("id"), it.teks("nama"), it.teks("peran") == "penonton", it.ya("siap"), it.ya("hadir")) },
            p.angka("slot"), aturan(p), tim(p), (p["peta"] as? Map<*, *>)?.let(::peta), "peta" in p,
        )

        internal fun peta(p: Map<*, *>) = RingkasPeta(
            p.teks("kode"), p.teks("judul"), p.teks("pembuat"), p.angka("titik"), p.angka("lebar"), p.angka("tinggi"), p.angka("dimainkan"), p.ya("milik"),
        )

        private fun aturan(p: Map<*, *>) = (p["aturan"] as? Map<*, *>)?.let { a -> Aturan.dari { a[it] as? Boolean } }

        private fun tim(p: Map<*, *>) = (p["aturan"] as? Map<*, *>).let { a -> TimRoom.baca { (a?.get(it) as? Number)?.toInt() } }
    }
}
