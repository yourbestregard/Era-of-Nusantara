package id.aon.inti

/**
 * Pilihan sebelum bermain: peta, kerajaan sendiri, kerajaan mana yang dimainkan komputer, tingkatnya, dan
 * di peta buatan titik munculnya. Layarnya ada di app; di sini hanya aturannya, dan bentuk tulisannya
 * untuk diingat HP.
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
    /** Peta buatan yang dipilih; null = peta Nusantara. */
    var peta: PetaBuatan? = null
        private set
    private val isiTitik = LinkedHashMap<String, Int>()
    /** Titik muncul yang sudah dipilih, menurut kode kerajaan. Lawan yang tidak ada di sini ditempatkan game. */
    val titik: Map<String, Int> get() = isiTitik
    /** Paling banyak berapa lawan yang muat di peta ini. */
    val lawanMaks get() = peta?.let { it.titik.size - 1 } ?: (DaftarKerajaan.semua.size - 1)

    /** Bermain di [p]. Titik yang sudah dipilih hanya berlaku di peta yang sama, dan lawan yang tidak muat tidak ikut. */
    fun pakaiPeta(p: PetaBuatan?) {
        if (p == null || p.kode != peta?.kode || p.isi != peta?.isi) isiTitik.clear()
        peta = p
        for (kode in isiLawan.keys.drop(lawanMaks)) buangLawan(kode)
    }

    /** [kode] muncul di titik [n]. Bila sudah ditempati, keduanya bertukar tempat. */
    fun tempatkan(kode: String, n: Int) {
        if (n !in (peta ?: return).titik.indices || kode != saya && kode !in isiLawan) return
        val penghuni = diTitik(n)
        val lama = isiTitik.remove(kode)
        if (penghuni != null && penghuni != kode) if (lama != null) isiTitik[penghuni] = lama else isiTitik.remove(penghuni)
        isiTitik[kode] = n
    }

    /** Kerajaan yang memilih titik [n], atau null. */
    fun diTitik(n: Int) = isiTitik.entries.firstOrNull { it.value == n }?.key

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

    /** Mainkan [kode] di tempat kerajaan lama. Bila tadinya lawan, keduanya bertukar tempat. Tim pemain tidak berubah. */
    fun mainkan(kode: String) {
        if (kode == saya || DaftarKerajaan.dari(kode) == null) return
        val lama = isiLawan.remove(kode)
        val tempat = isiTitik.remove(saya)
        val tempatLawan = isiTitik.remove(kode)
        if (lama != null) {
            isiLawan[saya] = lama
            tempatLawan?.let { isiTitik[saya] = it }
        }
        tempat?.let { isiTitik[kode] = it }
        val timku = tim(saya)
        val timnya = tim(kode)
        val dulu = saya
        saya = kode
        aturTim(saya, timku)
        aturTim(dulu, timnya)
    }

    fun tambahLawan(kode: String) {
        if (kode != saya && DaftarKerajaan.dari(kode) != null && isiLawan.size < lawanMaks) isiLawan.putIfAbsent(kode, tingkat)
    }

    fun buangLawan(kode: String) {
        if (isiLawan.remove(kode) == null) return
        isiTim.remove(kode)
        isiTitik.remove(kode)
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
        val dekat = sepulau(saya)
        isiLawan.keys.filter { it !in dekat }.forEach(::buangLawan)
        dekat.forEach(::tambahLawan)
    }

    fun semuaKerajaan() = DaftarKerajaan.semua.forEach { tambahLawan(it.kode) }

    /** Tambahkan lawan sampai semua titik muncul di peta buatan terisi. */
    fun penuhiTitik() {
        val calon = DaftarKerajaan.semua.map { it.kode }.filter { it != saya && it !in isiLawan }
        for (kode in calon.withIndex().sortedBy { Peta.acak(it.index, calon.size) }) tambahLawan(kode.value)
    }

    /** Lawan yang bisa didatangi lewat darat. */
    val terjangkau: List<String> get() {
        val p = peta ?: return musuh.filter { it in sepulau(saya) }
        val letak = susunan().letak
        return musuh.filter { p.sedaratan(letak.getValue(saya), letak.getValue(it)) }
    }

    /** null bila permainan bisa dimulai; selain itu alasannya. */
    fun alasanTidakBisaMulai() = if (peta != null && saya !in isiTitik) dwi("Ketuk titik di peta untuk memilih tempat munculmu", "Tap a point on the map to choose where you start") else null

    /** Yang perlu diketahui pemain sebelum mulai, atau null. */
    fun peringatan(): String? {
        val pulau = if (peta != null) dwi("daratanmu", "your landmass") else DaftarKerajaan.dari(saya)!!.pulau
        return when {
            isiLawan.isEmpty() -> dwi("Tanpa lawan (Sandbox): bebas membangun, tidak ada yang menyerang.", "No opponents (Sandbox): build freely, nobody attacks.")
            musuh.isEmpty() -> dwi("Semuanya setim denganmu, jadi tidak ada yang bisa diserang. Pilih tim lain untuk lawanmu.", "Everyone is on your team, so there is nobody to attack. Choose another team for your opponents.")
            terjangkau.isEmpty() -> dwi("Tidak ada lawan di $pulau. Semua serangan harus menyeberang laut dengan jung dari dermaga.", "No opponents on $pulau. Every attack must cross the sea by jong from a dock.")
            terjangkau.size < musuh.size ->
                dwi("${musuh.size - terjangkau.size} lawan ada di pulau lain. Untuk mendatanginya perlu dermaga dan jung.", "${musuh.size - terjangkau.size} opponents are on other islands. Reaching them takes a dock and jongs.")
            else -> null
        }
    }

    fun susunan() = Susunan(
        listOf(Peserta(saya, Kendali.MANUSIA, tim = tim(saya), titik = isiTitik[saya] ?: -1)) +
            isiLawan.map { (kode, t) -> Peserta(kode, Kendali.KOMPUTER, t, tim(kode), isiTitik[kode] ?: -1) },
        aturan = aturan, petaBuatan = peta,
    )

    fun tulis() = (
        listOf(saya) + isiLawan.map { (kode, t) -> "$kode:${t.kode}" } + aturan.ubahan().map { (kode, nyala) -> "$ATURAN$kode:$nyala" } +
            isiTim.toSortedMap().map { (kode, t) -> "$TIM$kode:$t" } +
            listOfNotNull(peta?.let { "$PETA:${it.kode}" }) + isiTitik.map { (kode, n) -> "$TITIK$kode:$n" }
        ).joinToString(",")

    companion object {
        /** Awalan pilihan permainan, tim, peta, dan titik muncul di [tulis], supaya tidak tertukar dengan kode kerajaan. */
        private const val ATURAN = "+"
        private const val TIM = "@"
        private const val PETA = "#peta"
        private const val TITIK = "#titik-"

        /** Kebalikan [tulis]; yang tidak dikenal dilewati. [cariPeta] mengambil peta buatan menurut kodenya. */
        fun dari(tulisan: String?, cariPeta: (String) -> PetaBuatan? = { null }): Persiapan {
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
            return Persiapan(saya, lawan, Aturan.dari { kode -> isi(ATURAN + kode)?.toBooleanStrictOrNull() }, tim).also { p ->
                p.pakaiPeta(isi(PETA)?.let(cariPeta) ?: return@also)
                for (r in ruas) if (r.startsWith(TITIK)) p.tempatkan(r.substringAfter(TITIK).substringBefore(':'), r.substringAfter(':').toIntOrNull() ?: continue)
            }
        }

        /** Kerajaan lain di pulau yang sama dengan [kode]. */
        fun sepulau(kode: String): List<String> {
            val pulau = DaftarKerajaan.dari(kode)?.pulau
            return DaftarKerajaan.semua.filter { it.pulau == pulau && it.kode != kode }.map { it.kode }
        }
    }
}
