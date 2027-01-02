package id.aon.inti

/** Siapa yang memberi perintah. PENJAGA hanya bertahan di kotanya, untuk latihan dan uji. */
enum class Kendali { MANUSIA, KOMPUTER, PENJAGA }

/**
 * Satu kerajaan yang ikut bermain. [kerajaan] = kode di [DaftarKerajaan]; [kesulitan] hanya untuk komputer;
 * [tim] lihat [Tim]; [titik] = nomor titik munculnya di peta buatan, -1 bila dipilihkan game.
 */
data class Peserta(
    val kerajaan: String, val kendali: Kendali, val kesulitan: Kesulitan = Kesulitan.SEDANG, val tim: Int = Tim.NETRAL, val titik: Int = -1,
)

/**
 * Yang bisa dinyalakan atau dimatikan sebelum mulai. [kode] dipakai di ingatan HP dan di pesan ke server,
 * [arti] tampil di bawah saklarnya, [bawaan] = keadaannya bila tidak diatur siapa pun.
 */
enum class Pilihan(val kode: String, nama: Dwi, arti: Dwi, val bawaan: Boolean) {
    KABUT("kabut", "Kabut perang" en "Fog of war", "Tanah yang belum didatangi gelap, dan lawan hanya tampak di dekat orang atau bangunanmu." en "Unexplored land is dark, and enemies are visible only near your people or buildings.", true),
    DATU("datu", "Lindungi Datu" en "Protect the Datu", "Rajamu ikut turun ke medan dan menyemangati pasukan di dekatnya. Bila ia gugur, kamu kalah." en "Your ruler takes the field and inspires nearby troops. If the ruler falls, you lose.", false),
    TUAH("tuah", "Tuah" en "Sacred powers", "Sejak Zaman Kemaharajaan tiap kerajaan mengisi kekuatan pamungkasnya, sekitar enam menit sekali." en "From the Kemaharajaan Age, every kingdom charges its ultimate power, about once every six minutes.", true),
    GANTI_TIM("ganti_tim", "Boleh berganti tim" en "Allow changing teams", "Selama bermain, kerajaan bisa mengajukan damai (perlu persetujuan) atau menyatakan bermusuhan. Bila mati, timnya tetap sampai selesai." en "During play, kingdoms can offer peace (which must be accepted) or declare war. When off, teams stay the same to the end.", false),
    TURBO("turbo", "Pertempuran kilat" en "Turbo", "Mengumpulkan, membangun, melatih, menempa, dan naik zaman sekitar dua kali lebih cepat. Kerusakan serangan tidak berubah." en "Gathering, building, training, forging, and aging up are about twice as fast. Attack damage stays the same.", false);

    val nama by nama
    val arti by arti
}

/** Pilihan yang berlaku selama satu permainan, sama untuk semua pemainnya. */
data class Aturan(val nyala: Set<Pilihan> = BAWAAN) {
    val kabut get() = Pilihan.KABUT in nyala
    val datu get() = Pilihan.DATU in nyala
    val tuah get() = Pilihan.TUAH in nyala
    val gantiTim get() = Pilihan.GANTI_TIM in nyala
    val turbo get() = Pilihan.TURBO in nyala

    /** Pengali kecepatan kerja bila Pertempuran kilat (Turbo) menyala. */
    val kecepatanTurbo get() = if (turbo) 2f else 1f

    /** Aturan yang sama dengan [p] dinyalakan atau dimatikan. */
    fun dengan(p: Pilihan, nyala: Boolean) = Aturan(if (nyala) this.nyala + p else this.nyala - p)

    /** Yang berbeda dari bawaannya, menurut [Pilihan.kode]. */
    fun ubahan(): Map<String, Boolean> = Pilihan.values().filter { (it in nyala) != it.bawaan }.associate { it.kode to (it in nyala) }

    companion object {
        val BAWAAN = Pilihan.values().filterTo(LinkedHashSet()) { it.bawaan }
        /** Semua pilihan mati, seperti permainan sebelum pilihannya ada. */
        val POLOS = Aturan(emptySet())

        /** Kebalikan [ubahan]; [nilai] mengembalikan null bagi yang tidak diatur. */
        inline fun dari(nilai: (String) -> Boolean?) = Aturan(Pilihan.values().filterTo(LinkedHashSet()) { nilai(it.kode) ?: it.bawaan })
    }
}

/**
 * Siapa saja yang bermain. Nomor pihak = urutan di [peserta]. [saya] = pihak yang dimainkan di HP
 * ini, -1 bila hanya menonton; nilainya tidak boleh memengaruhi hitungan permainan.
 */
class Susunan(
    val peserta: List<Peserta>,
    val saya: Int = 0,
    /** Keadaan awal [Pihak.cariKerja] semua kerajaan; sesudah itu tiap pemain mengaturnya sendiri. */
    val bantuOtomatis: Boolean = true,
    val aturan: Aturan = Aturan(),
    /** Peta tempat bermain; null = peta Nusantara. */
    val petaBuatan: PetaBuatan? = null,
) {
    init {
        require(petaBuatan == null || peserta.size <= petaBuatan.titik.size) { "Kerajaannya lebih banyak daripada titik muncul" }
        require(peserta.isNotEmpty()) { "Tidak ada peserta" }
        require(peserta.map { it.kerajaan }.toSet().size == peserta.size) { "Kerajaan dipilih dua kali" }
    }

    /** Titik muncul tiap kerajaan di [petaBuatan], termasuk yang dipilihkan game. Kosong di peta Nusantara. */
    val letak: Map<String, Int> = petaBuatan?.let { bagikan(it, peserta.map { o -> o.kerajaan to o.titik }) } ?: emptyMap()

    /** Peta permainan baru untuk susunan ini. Lama dihitung, jadi jangan di utas layar. */
    fun buatPeta(): Peta = petaBuatan?.peta(letak) ?: Nusantara.buat()

    companion object {
        /**
         * Titik untuk semua kerajaan di [pilihan]: yang sudah memilih tetap di sana, sisanya di titik kosong
         * yang paling jauh dari kerajaan lain. Hasilnya sama di semua HP.
         */
        fun bagikan(peta: PetaBuatan, pilihan: List<Pair<String, Int>>): Map<String, Int> {
            val hasil = LinkedHashMap<String, Int>()
            for ((kode, n) in pilihan) if (n in peta.titik.indices && n !in hasil.values) hasil[kode] = n
            for ((kode, _) in pilihan) if (kode !in hasil) {
                val kosong = peta.titik.indices.filter { it !in hasil.values }
                hasil[kode] = kosong.maxByOrNull { n ->
                    hasil.values.minOfOrNull { hypot((peta.titik[n].x - peta.titik[it].x).toFloat(), (peta.titik[n].y - peta.titik[it].y).toFloat()) } ?: 0f
                } ?: break
            }
            // Menurut urutan peserta, bukan urutan ditempatkan: urutannya ikut masuk ke petanya, jadi harus sama sesudah dimuat dari simpanan.
            return pilihan.mapNotNull { (kode, _) -> hasil[kode]?.let { kode to it } }.toMap()
        }

        /** Dua kerajaan pertama di [peta]: [pilihan] milik pemain, satunya lawan. */
        internal fun berdua(peta: Peta, pilihan: Int, cerdas: Boolean, kesulitan: Kesulitan, bantuOtomatis: Boolean): Susunan {
            val saya = Peserta(peta.kerajaan[pilihan].kode, Kendali.MANUSIA)
            val lawan = Peserta(peta.kerajaan[1 - pilihan].kode, if (cerdas) Kendali.KOMPUTER else Kendali.PENJAGA, kesulitan)
            return Susunan(listOf(saya, lawan), 0, bantuOtomatis)
        }
    }
}
