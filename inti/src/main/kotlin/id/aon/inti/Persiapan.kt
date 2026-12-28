package id.aon.inti

/**
 * Pilihan sebelum bermain: kerajaan sendiri, kerajaan mana yang dimainkan komputer, dan tingkatnya.
 * Layarnya ada di app; di sini hanya aturannya, dan bentuk tulisannya untuk diingat HP.
 */
class Persiapan(
    saya: String = "sriwijaya", lawan: Map<String, Kesulitan> = mapOf("melayu" to Kesulitan.MUDAH), var aturan: Aturan = Aturan(),
    tim: Map<String, Int> = emptyMap(),
) {
    var saya = saya
        private set
    private val isiLawan = LinkedHashMap(lawan)
    /** Kerajaan lawan dan tingkat komputernya, menurut urutan dipilih. */
    val lawan: Map<String, Kesulitan> get() = isiLawan
    /** Tingkat untuk lawan yang baru ditambahkan. */
    var tingkat = lawan.values.lastOrNull() ?: Kesulitan.MUDAH
        private set

    private val isiTim = HashMap(tim)

    /** Tim kerajaan [kode], lihat [Tim]. */
    fun tim(kode: String) = isiTim[kode] ?: Tim.NETRAL

    fun aturTim(kode: String, tim: Int) {
        if (tim == Tim.NETRAL || kode != saya && kode !in isiLawan) isiTim.remove(kode) else isiTim[kode] = tim.coerceIn(1, Tim.BANYAK)
    }

    fun semuaNetral() = isiTim.clear()

    /** Semua komputer satu tim melawan pemain. */
    fun lawanBersatu() {
        semuaNetral()
        for (kode in isiLawan.keys) aturTim(kode, 1)
    }

    /** Dua tim yang sama banyak: pemain di Tim A, komputer bergantian menurut urutannya. */
    fun duaTim() {
        aturTim(saya, 1)
        isiLawan.keys.forEachIndexed { i, kode -> aturTim(kode, if (i % 2 == 0) 2 else 1) }
    }

    /** Boleh saling menyerang sejak awal permainan. */
    private fun bermusuhan(kode: String) = tim(saya).let { it == Tim.NETRAL || it != tim(kode) }

    /** Komputer yang tidak setim dengan pemain. */
    val musuh get() = isiLawan.keys.filter(::bermusuhan)

    /** Mainkan [kode]. Bila tadinya lawan, kerajaan lama menggantikan tempatnya. Tim pemain tidak berubah. */
    fun mainkan(kode: String) {
        if (kode == saya || DaftarKerajaan.dari(kode) == null) return
        val lama = isiLawan.remove(kode)
        if (lama != null) isiLawan[saya] = lama
        val timku = tim(saya)
        val timnya = tim(kode)
        val dulu = saya
        saya = kode
        aturTim(saya, timku)
        aturTim(dulu, timnya)
    }

    fun tambahLawan(kode: String) {
        if (kode != saya && DaftarKerajaan.dari(kode) != null) isiLawan.putIfAbsent(kode, tingkat)
    }

    fun buangLawan(kode: String) {
        if (isiLawan.remove(kode) != null) isiTim.remove(kode)
    }

    fun aturTingkat(kode: String, t: Kesulitan) {
        if (kode !in isiLawan) return
        isiLawan[kode] = t
        tingkat = t
    }

    fun aturSemuaTingkat(t: Kesulitan) {
        tingkat = t
        for (kode in isiLawan.keys.toList()) isiLawan[kode] = t
    }

    fun tanpaLawan() = isiLawan.keys.toList().forEach(::buangLawan)

    fun semuaSepulau() {
        (isiLawan.keys - sepulau(saya).toSet()).forEach(::buangLawan)
        sepulau(saya).forEach(::tambahLawan)
    }

    fun semuaKerajaan() = DaftarKerajaan.semua.forEach { tambahLawan(it.kode) }

    /** Lawan yang bisa didatangi lewat darat. */
    val terjangkau get() = musuh.filter { it in sepulau(saya) }

    /** Yang perlu diketahui pemain sebelum mulai, atau null. */
    fun peringatan(): String? {
        val pulau = DaftarKerajaan.dari(saya)!!.pulau
        return when {
            isiLawan.isEmpty() -> "Tanpa lawan (Sandbox): bebas membangun, tidak ada yang menyerang."
            musuh.isEmpty() -> "Semuanya setim denganmu, jadi tidak ada yang bisa diserang. Pilih tim lain untuk lawanmu."
            terjangkau.isEmpty() -> "Tidak ada lawan di $pulau. Semua serangan harus menyeberang laut dengan jung dari dermaga."
            terjangkau.size < musuh.size ->
                "${musuh.size - terjangkau.size} lawan ada di pulau lain. Untuk mendatanginya perlu dermaga dan jung."
            else -> null
        }
    }

    fun susunan() = Susunan(
        listOf(Peserta(saya, Kendali.MANUSIA, tim = tim(saya))) + isiLawan.map { (kode, t) -> Peserta(kode, Kendali.KOMPUTER, t, tim(kode)) },
        aturan = aturan,
    )

    fun tulis() = (
        listOf(saya) + isiLawan.map { (kode, t) -> "$kode:${t.kode}" } + aturan.ubahan().map { (kode, nyala) -> "$ATURAN$kode:$nyala" } +
            isiTim.toSortedMap().map { (kode, t) -> "$TIM$kode:$t" }
        ).joinToString(",")

    companion object {
        /** Awalan pilihan permainan dan tim di [tulis], supaya tidak tertukar dengan kode kerajaan. */
        private const val ATURAN = "+"
        private const val TIM = "@"

        /** Kebalikan [tulis]; yang tidak dikenal dilewati. */
        fun dari(tulisan: String?): Persiapan {
            val ruas = tulisan?.split(',') ?: return Persiapan()
            val saya = ruas[0].takeIf { DaftarKerajaan.dari(it) != null } ?: return Persiapan()
            val lawan = LinkedHashMap<String, Kesulitan>()
            for (r in ruas.drop(1)) {
                val kode = r.substringBefore(':')
                val t = Kesulitan.values().firstOrNull { it.kode.toString() == r.substringAfter(':') } ?: continue
                if (kode != saya && DaftarKerajaan.dari(kode) != null) lawan[kode] = t
            }
            fun isi(awal: String) = ruas.firstOrNull { it.startsWith("$awal:") }?.substringAfter(':')
            val tim = (lawan.keys + saya).mapNotNull { kode -> isi(TIM + kode)?.toIntOrNull()?.takeIf { it in 1..Tim.BANYAK }?.let { kode to it } }.toMap()
            return Persiapan(saya, lawan, Aturan.dari { kode -> isi(ATURAN + kode)?.toBooleanStrictOrNull() }, tim)
        }

        /** Kerajaan lain di pulau yang sama dengan [kode]. */
        fun sepulau(kode: String): List<String> {
            val pulau = DaftarKerajaan.dari(kode)?.pulau
            return DaftarKerajaan.semua.filter { it.pulau == pulau && it.kode != kode }.map { it.kode }
        }
    }
}
