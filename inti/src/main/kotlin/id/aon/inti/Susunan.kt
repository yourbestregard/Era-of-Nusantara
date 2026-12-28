package id.aon.inti

/** Siapa yang memberi perintah. PENJAGA hanya bertahan di kotanya, untuk latihan dan uji. */
enum class Kendali { MANUSIA, KOMPUTER, PENJAGA }

/** Satu kerajaan yang ikut bermain. [kerajaan] = kode di [DaftarKerajaan]; [kesulitan] hanya untuk komputer; [tim] lihat [Tim]. */
data class Peserta(val kerajaan: String, val kendali: Kendali, val kesulitan: Kesulitan = Kesulitan.SEDANG, val tim: Int = Tim.NETRAL)

/**
 * Yang bisa dinyalakan atau dimatikan sebelum mulai. [kode] dipakai di ingatan HP dan di pesan ke server,
 * [arti] tampil di bawah saklarnya, [bawaan] = keadaannya bila tidak diatur siapa pun.
 */
enum class Pilihan(val kode: String, val nama: String, val arti: String, val bawaan: Boolean) {
    KABUT("kabut", "Kabut perang", "Tanah yang belum didatangi gelap, dan lawan hanya tampak di dekat orang atau bangunanmu.", true),
    DATU("datu", "Lindungi Datu", "Rajamu ikut turun ke medan dan menyemangati pasukan di dekatnya. Bila ia gugur, kamu kalah.", false),
    TUAH("tuah", "Tuah", "Sejak Zaman Kemaharajaan tiap kerajaan mengisi kekuatan pamungkasnya, sekitar enam menit sekali.", true),
    GANTI_TIM("ganti_tim", "Boleh berganti tim", "Selama bermain, kerajaan bisa mengajukan damai (perlu persetujuan) atau menyatakan bermusuhan. Bila mati, timnya tetap sampai selesai.", false),
}

/** Pilihan yang berlaku selama satu permainan, sama untuk semua pemainnya. */
data class Aturan(val nyala: Set<Pilihan> = BAWAAN) {
    val kabut get() = Pilihan.KABUT in nyala
    val datu get() = Pilihan.DATU in nyala
    val tuah get() = Pilihan.TUAH in nyala
    val gantiTim get() = Pilihan.GANTI_TIM in nyala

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
    /** Warga manusia yang lama menganggur bekerja sendiri. */
    val bantuOtomatis: Boolean = true,
    val aturan: Aturan = Aturan(),
) {
    init {
        require(peserta.isNotEmpty()) { "Tidak ada peserta" }
        require(peserta.map { it.kerajaan }.toSet().size == peserta.size) { "Kerajaan dipilih dua kali" }
    }

    companion object {
        /** Dua kerajaan pertama di [peta]: [pilihan] milik pemain, satunya lawan. */
        internal fun berdua(peta: Peta, pilihan: Int, cerdas: Boolean, kesulitan: Kesulitan, bantuOtomatis: Boolean): Susunan {
            val saya = Peserta(peta.kerajaan[pilihan].kode, Kendali.MANUSIA)
            val lawan = Peserta(peta.kerajaan[1 - pilihan].kode, if (cerdas) Kendali.KOMPUTER else Kendali.PENJAGA, kesulitan)
            return Susunan(listOf(saya, lawan), 0, bantuOtomatis)
        }
    }
}
