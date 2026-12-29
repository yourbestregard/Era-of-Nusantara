package id.aon.inti

import kotlin.math.hypot

/** Yang digambar di samping satu butir panduan atau satu langkah petunjuk. */
sealed interface Contoh {
    class Gedung(val jenis: JenisBangunan) : Contoh
    class Orang(val jenis: JenisUnit) : Contoh
    class Hasil(val jenis: Sumber) : Contoh
    class Lambang(val tuah: Tuah) : Contoh
}

/**
 * Langkah pertama pemain baru, berurutan. Dipakai kartu petunjuk di dalam permainan dan bab
 * "Langkah awal" di [Panduan]. Kalimatnya singkat: harus muat di kartu selebar HP.
 */
enum class Langkah(judul: Dwi, isi: Dwi, val contoh: Contoh) {
    PILIH(
        "Pilih seorang warga" en "Select a villager",
        "Ketuk seorang warga di dekat {pusat}. Tanda kuning di atas kepalanya berarti ia siap diperintah." en "Tap a villager near the {pusat}. The yellow mark overhead means the villager is ready for orders.",
        Contoh.Orang(JenisUnit.WARGA),
    ),
    MAKANAN(
        "Kumpulkan makanan" en "Gather food",
        "Selagi warga terpilih, ketuk semak berbuah. Ia memetik lalu mengantarnya sendiri ke {pusat}." en "With the villager selected, tap a bush with berries. The villager picks them and carries them to the {pusat} alone.",
        Contoh.Hasil(Sumber.MAKANAN),
    ),
    KAYU(
        "Tebang pohon" en "Chop trees",
        "Pilih warga lain, lalu ketuk pohon. Hampir semua bangunan memerlukan kayu." en "Select another villager, then tap a tree. Almost every building needs wood.",
        Contoh.Hasil(Sumber.KAYU),
    ),
    LATIH(
        "Latih warga baru" en "Train new villagers",
        "Ketuk {pusat}, lalu gambar Warga di bawah (${Latihan.WARGA.makanan} makanan). Makin banyak warga, makin cepat kotamu tumbuh." en "Tap the {pusat}, then the Villager picture below (${Latihan.WARGA.makanan} food). The more villagers, the faster your city grows.",
        Contoh.Gedung(JenisBangunan.CANDI),
    ),
    RUMAH(
        "Dirikan rumah" en "Build a house",
        "Pilih warga, ketuk gambar Rumah (${JenisBangunan.RUMAH.kayu} kayu), lalu ketuk ceklis di sampingnya. Tiap rumah menampung ${Permainan.PER_RUMAH} orang lagi." en "Select a villager, tap the House picture (${JenisBangunan.RUMAH.kayu} wood), then tap the tick beside it. Each house holds ${Permainan.PER_RUMAH} more people.",
        Contoh.Gedung(JenisBangunan.RUMAH),
    ),
    LADANG(
        "Buat kebun" en "Plant a garden",
        "Semak lama tumbuhnya. Pilih warga dan dirikan Kebun (${JenisBangunan.KEBUN.kayu} kayu) supaya makanan terus ada." en "Bushes grow back slowly. Select a villager and build a Garden (${JenisBangunan.KEBUN.kayu} wood) so food keeps coming.",
        Contoh.Gedung(JenisBangunan.KEBUN),
    ),
    TAMBANG(
        "Tambang batu dan emas" en "Mine stone and gold",
        "Kirim warga ke batu dan ke emas. Batu untuk mendirikan barak, emas untuk melatih pasukan." en "Send villagers to stone and to gold. You need stone for a barracks and gold to train troops.",
        Contoh.Hasil(Sumber.EMAS),
    ),
    BARAK(
        "Dirikan barak" en "Build a barracks",
        "Pilih warga, lalu dirikan Barak (${JenisBangunan.BARAK.kayu} kayu, ${JenisBangunan.BARAK.batu} batu). Di sinilah pasukan dilatih." en "Select a villager, then build a Barracks (${JenisBangunan.BARAK.kayu} wood, ${JenisBangunan.BARAK.batu} stone). This is where troops are trained.",
        Contoh.Gedung(JenisBangunan.BARAK),
    ),
    PASUKAN(
        "Latih prajurit" en "Train spearmen",
        "Ketuk barak, lalu Prajurit (${Latihan.PRAJURIT.makanan} makanan, ${Latihan.PRAJURIT.emas} emas). Siapkan beberapa untuk menjaga {pusat}." en "Tap the barracks, then Spearman (${Latihan.PRAJURIT.makanan} food, ${Latihan.PRAJURIT.emas} gold). Keep a few to guard the {pusat}.",
        Contoh.Orang(JenisUnit.PRAJURIT),
    ),
    ZAMAN(
        "Naik zaman" en "Advance an age",
        "Ketuk {pusat}, lalu Zaman ${Zaman.KEDATUAN.nama} (${Zaman.KEDATUAN.makanan} makanan, ${Zaman.KEDATUAN.emas} emas). Pasukan dan bangunan baru terbuka." en "Tap the {pusat}, then ${Zaman.KEDATUAN.nama} Age (${Zaman.KEDATUAN.makanan} food, ${Zaman.KEDATUAN.emas} gold). New troops and buildings unlock.",
        Contoh.Gedung(JenisBangunan.ISTANA),
    ),
    KAPAL(
        "Siapkan kapal" en "Prepare ships",
        "Lawanmu di seberang laut. Pilih warga, dirikan Dermaga (${JenisBangunan.DERMAGA.kayu} kayu) di air tepi pantai, lalu latih Jung." en "Your enemy is across the sea. Select a villager, build a Dock (${JenisBangunan.DERMAGA.kayu} wood) in the water by the shore, then train a Jong.",
        Contoh.Orang(JenisUnit.JUNG),
    ),
    SERBU(
        "Robohkan pusat kota lawan" en "Destroy the enemy's city center",
        "Kumpulkan pasukan, lalu ketuk bangunan pusat kota lawan. Itulah cara menang. Jaga {pusat}: bila roboh, kamu kalah." en "Gather your troops, then tap the enemy's city center. That is how you win. Guard the {pusat}: if it falls, you lose.",
        Contoh.Gedung(JenisBangunan.CANDI),
    );

    val judul by judul
    private val isi by isi

    /** Kalimatnya, dengan nama bangunan pusat kerajaan yang dimainkan. */
    fun petunjuk(pusat: String = dwi("candi", "temple")) = isi.replace("{pusat}", pusat)

    /** Menyerang hanya bila ada lawan; kapal hanya bila tidak ada lawan yang bisa didatangi lewat darat. */
    internal fun berlaku(p: Permainan) = when (this) {
        KAPAL -> p.banyakPihak > 1 && p.lawanSedaratan().isEmpty() && p.letakDermaga() != null
        SERBU -> p.banyakPihak > 1
        else -> true
    }
}

/**
 * Pemandu pemain baru: menunjukkan satu [Langkah] pada satu waktu dan maju sendiri begitu langkah
 * itu dikerjakan. Hanya mengamati [p]; tidak mengubah permainan. [nomor] disimpan oleh tampilan.
 */
class Pemandu(private val p: Permainan, nomor: Int = 0) {
    private val langkah = Langkah.values().filter { it.berlaku(p) }
    /** Banyak langkah di permainan ini. */
    val banyak = langkah.size
    var nomor = nomor.coerceIn(0, banyak)
        private set
    /** Langkah yang sedang ditunjukkan; null bila semuanya sudah dikerjakan. */
    val kini: Langkah? get() = langkah.getOrNull(nomor)

    private var sumberDicari: Sumber? = null
    private var letakSumber: Pair<Int, Int>? = null

    /** Lewati semua langkah yang sudah dikerjakan. true bila langkahnya berganti. */
    fun perbarui(): Boolean {
        val tadi = nomor
        while (true) {
            if (!sudah(kini ?: break)) break
            nomor++
        }
        return nomor != tadi
    }

    private fun mengambil(s: Sumber) = p.stok(s) > 0 || p.warga.any { it.tugas == s || it.jenisMuatan == s }

    private fun berdiri(syarat: (Bangunan) -> Boolean) = p.bangunan.any { it.gambar == null && !it.runtuh && syarat(it) }

    private fun sudah(l: Langkah): Boolean = when (l) {
        Langkah.PILIH -> p.warga.any { !it.prajurit && (it.terpilih || it.tugas != null || it.proyek != null) }
        Langkah.MAKANAN -> p.warga.any { it.tugas == Sumber.MAKANAN || it.jenisMuatan == Sumber.MAKANAN }
        Langkah.KAYU -> p.warga.any { it.tugas == Sumber.KAYU || it.jenisMuatan == Sumber.KAYU }
        Langkah.LATIH -> p.candi.antrean > 0 || p.penduduknya > WARGA_AWAL
        Langkah.RUMAH -> berdiri { it.jenis == JenisBangunan.RUMAH }
        Langkah.LADANG -> berdiri { it.jenis.panen > 0f }
        Langkah.TAMBANG -> mengambil(Sumber.BATU) && mengambil(Sumber.EMAS)
        Langkah.BARAK -> berdiri { it.jenis == JenisBangunan.BARAK }
        Langkah.PASUKAN -> p.warga.any { it.prajurit && it.jenis != JenisUnit.DATU } || berdiri { it.jenis == JenisBangunan.BARAK && it.antrean > 0 }
        Langkah.ZAMAN -> p.sedangNaikZaman || p.zaman != Zaman.WANUA
        Langkah.KAPAL -> p.warga.any { it.jenis == JenisUnit.JUNG } || berdiri { it.jenis == JenisBangunan.DERMAGA && it.antrean > 0 }
        Langkah.SERBU -> p.hasil != null
    }

    /** Tempat di peta yang perlu diketuk pada langkah sekarang; null bila tidak ada tempat tertentu. */
    fun letak(): Pair<Float, Float>? = when (kini) {
        Langkah.PILIH -> p.warga.filter { !it.prajurit && !it.pegawai && !it.tidur }
            .minByOrNull { hypot(it.x - p.candi.x, it.y - p.candi.y) }?.let { it.x to it.y }
        Langkah.MAKANAN -> sumber(Sumber.MAKANAN)
        Langkah.KAYU -> sumber(Sumber.KAYU)
        Langkah.TAMBANG -> sumber(if (mengambil(Sumber.BATU)) Sumber.EMAS else Sumber.BATU)
        Langkah.LATIH, Langkah.ZAMAN -> tengah(p.candi)
        Langkah.PASUKAN -> p.bangunan.firstOrNull { it.jenis == JenisBangunan.BARAK && !it.runtuh }?.let(::tengah)
        Langkah.KAPAL -> p.bangunan.firstOrNull { it.jenis == JenisBangunan.DERMAGA && !it.runtuh }?.let(::tengah) ?: pantai
        Langkah.SERBU -> (p.lawanSedaratan().filter { !p.kalah(it) }.ifEmpty { p.lawanDari() })
            .map { p.pihak[it].candi }
            .minByOrNull { hypot((it.x - p.candi.x).toFloat(), (it.y - p.candi.y).toFloat()) }?.let(::tengah)
        Langkah.RUMAH, Langkah.LADANG, Langkah.BARAK, null -> null
    }

    /** Letak dermaga terdekat; dicari sekali saja. */
    private val pantai by lazy { p.letakDermaga()?.let { (x, y) -> x + 0.5f to y + 0.5f } }

    private fun tengah(b: Bangunan) = b.x + 0.5f to b.y + 0.5f

    /** Sumber [s] terdekat dari candi; dicari lagi hanya bila yang lama sudah habis. */
    private fun sumber(s: Sumber): Pair<Float, Float>? {
        val lama = letakSumber
        if (s != sumberDicari || lama != null && p.peta.sumberDi(lama.first, lama.second) != s) {
            val x = p.candi.x
            val y = p.candi.y
            sumberDicari = s
            letakSumber = (y - JARI..y + JARI).flatMap { ty -> (x - JARI..x + JARI).map { tx -> tx to ty } }
                .filter { (tx, ty) -> p.peta.sumberDi(tx, ty) == s }
                .minByOrNull { (tx, ty) -> hypot(tx - x + 0f, ty - y + 0f) }
        }
        return letakSumber?.let { (tx, ty) -> tx + 0.5f to ty + 0.5f }
    }

    internal companion object {
        /** Banyak warga saat permainan baru dimulai. */
        const val WARGA_AWAL = 6
        /** Sumber dicari sejauh ini dari candi, dalam petak. */
        private const val JARI = 24
    }
}
