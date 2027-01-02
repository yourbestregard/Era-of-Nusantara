package id.aon.inti

import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

/**
 * Bangunan yang bisa berdiri di permainan. [setengah] 1 = menutup 3 x 3 petak. [nyawa] = saat Wanua;
 * tiap zaman bertambah menurut [Zaman.kokoh].
 */
enum class JenisBangunan(nama: Dwi, val kayu: Int, val batu: Int, val lamaBangun: Float, val nyawa: Int) {
    CANDI("Candi" en "Temple", 0, 0, 0f, 3500),
    RUMAH("Rumah" en "House", 30, 0, 20f, 400),
    LUMBUNG("Lumbung" en "Storehouse", 60, 0, 25f, 400),
    BARAK("Barak" en "Barracks", 100, 50, 40f, 750),
    KEBUN("Kebun" en "Garden", 40, 0, 15f, 180),
    SAWAH("Sawah" en "Rice field", 70, 0, 25f, 220),
    PETERNAKAN("Kandang Kerbau" en "Buffalo pen", 100, 20, 30f, 350),
    // Ditambahkan di akhir: simpanan lama memakai nomor urut.
    KANDANG_AYAM("Kandang Ayam" en "Chicken coop", 50, 0, 20f, 250),
    KANDANG_DOMBA("Kandang Domba" en "Sheep pen", 80, 10, 25f, 300),
    ISTANA("Istana" en "Palace", 200, 100, 60f, 1800),
    BENGKEL("Bengkel" en "Smithy", 120, 40, 35f, 650),
    MENARA("Menara jaga" en "Watchtower", 80, 20, 25f, 300),
    PAGAR("Pagar kayu" en "Palisade", 4, 0, 2.5f, 200),
    GERBANG_KAYU("Gerbang kayu" en "Wooden gate", 20, 0, 6f, 260),
    BENTENG("Benteng bata" en "Brick wall", 0, 5, 5f, 500),
    GERBANG_BATA("Gerbang bata" en "Brick gate", 10, 15, 9f, 600),
    BALAI_TABIB("Balai tabib" en "Healer's hall", 100, 30, 35f, 550),
    DERMAGA("Dermaga" en "Dock", 120, 0, 30f, 550),
    PASAR("Pasar" en "Market", 80, 20, 30f, 400);

    val nama by nama
    /** Untuk tombol yang sempit: kandang disebut menurut hewannya. */
    val pendek get() = if (ternak == null) nama else dwi(nama.removePrefix("Kandang "), nama.removeSuffix(" pen").removeSuffix(" coop"))

    /** Ruas pagar atau benteng, termasuk gerbangnya: ditarik dari titik ke titik. */
    val dinding get() = this == PAGAR || this == BENTENG || gerbang
    val gerbang get() = this == GERBANG_KAYU || this == GERBANG_BATA
    val bahanKayu get() = this == PAGAR || this == GERBANG_KAYU
    /** Hanya menempati satu petak dan boleh berdampingan dengan bangunan lain; tidak disambung jalan. */
    val pertahanan get() = dinding || this == MENARA
    /** Berdiri di air di tepi pantai, bukan di darat. */
    val pesisir get() = this == DERMAGA
    /** Boleh berdiri [Permainan.LEBIH_PAGAR] petak di luar tanah kota. */
    val longgar get() = pertahanan || pesisir
    internal val versiGerbang get() = if (bahanKayu) GERBANG_KAYU else GERBANG_BATA
    /** Banyak orang yang bisa berlindung di dalamnya. */
    val tampung get() = when (this) { CANDI -> 99; ISTANA -> 10; RUMAH -> 5; MENARA -> 4; else -> 0 }
    /** Bagian serangan yang masih terasa; gajah tidak terhalang ketebalan dinding. */
    internal val tahan get() = when (this) { PAGAR, GERBANG_KAYU -> 0.7f; BENTENG, GERBANG_BATA -> 0.35f; else -> 1f }

    val setengah get() = if (pertahanan) 0 else 1
    /** Zaman sejak bangunan ini boleh didirikan. */
    val zaman get() = when (this) { BENGKEL, BENTENG, GERBANG_BATA, BALAI_TABIB -> Zaman.KEDATUAN; else -> Zaman.WANUA }
    /** Hewan yang dipelihara di sini; null = bukan kandang. */
    val ternak get() = when (this) {
        PETERNAKAN -> Ternak.KERBAU
        KANDANG_AYAM -> Ternak.AYAM
        KANDANG_DOMBA -> Ternak.DOMBA
        else -> null
    }
    /** Ladang berpagar: dimasuki dan ditinggalkan hanya lewat pintunya. */
    val berpagar get() = this == KEBUN || ternak != null
    /**
     * Makanan yang bisa dipanen sebelum ladang harus diisi ulang. Hasil kandang lebih lama didapat,
     * jadi totalnya diberi bonus: ayam 20% (dari 250), domba 35% (dari 400), kerbau 50% (dari 500).
     */
    val isi get() = when (this) { KEBUN -> 200; SAWAH -> 350; PETERNAKAN -> 750; KANDANG_AYAM -> 300; KANDANG_DOMBA -> 540; else -> 0 }
    val lamaIsiUlang get() = when (this) { KEBUN -> 20f; SAWAH -> 25f; PETERNAKAN -> 30f; KANDANG_AYAM -> 20f; KANDANG_DOMBA -> 25f; else -> 0f }
    /** Satu baris tiap satuan yang dilatih di sini; yang khas satu kerajaan tidak ikut. */
    private val satuan get() = Latihan.values().filter { it.tempat == this && it.unit.khas == null }.map { l ->
        "${l.nama.replaceFirstChar(Char::uppercase)}: ${l.unit.keunggulan}" + if (l.zaman == Zaman.WANUA) "" else " (${l.zaman.nama})"
    }
    /** Baris keterangan untuk pemain: biaya, lama mendirikan, dan hasilnya. */
    val keterangan: List<String>
        get() {
            val biaya = if (this == CANDI) dwi("Ibu kota: sudah ada sejak awal", "Capital: there from the start")
            else dwi("Biaya: ", "Cost: ") + listOfNotNull(dwi("$kayu kayu", "$kayu wood").takeIf { kayu > 0 }, dwi("$batu batu", "$batu stone").takeIf { batu > 0 }).joinToString(", ") +
                if (this == PAGAR || this == BENTENG) dwi(" tiap petak", " per tile") else dwi(" · dibangun ${lamaBangun.toInt()} detik", " · built in ${lamaBangun.toInt()} seconds")
            val guna = when (this) {
                CANDI -> listOf(
                    dwi("Melatih warga (${Latihan.WARGA.makanan} makanan) dan meneliti zaman", "Trains villagers (${Latihan.WARGA.makanan} food) and advances ages"),
                    dwi("Tempat mengantar hasil; menampung ${Permainan.KAPASITAS_AWAL} penduduk", "Goods are dropped off here; houses ${Permainan.KAPASITAS_AWAL} people"),
                    dwi("Tanah kota: ${Permainan.JARI_KAWASAN.toInt()} petak dari sini, dan ${Permainan.JARI_LUAS.toInt()} petak di sekitar tiap bangunan lain", "City land: ${Permainan.JARI_KAWASAN.toInt()} tiles from here, and ${Permainan.JARI_LUAS.toInt()} tiles around every other building"),
                )
                RUMAH -> listOf(dwi("Menambah ${Permainan.PER_RUMAH} penduduk", "Houses ${Permainan.PER_RUMAH} more people"))
                ISTANA -> listOf(
                    dwi("Wibawa raja: kerja lebih cepat dan penduduk bertambah, naik tiap zaman", "Royal prestige: faster work and more population, growing every age"),
                    dwi("Pegawai (2/4/6): pajak, obor, patroli, perbaikan, jalan, dan jembatan", "Officials (2/4/6): taxes, torches, patrols, repairs, roads, and bridges"),
                    Zaman.values().joinToString(" · ") { "${it.nama} +${(it.bonusIstana * 100).roundToInt()}% +${it.pendudukIstana}" },
                )
                LUMBUNG -> listOf(dwi("Tempat warga mengantar kayu, makanan, emas, batu", "Where villagers drop off wood, food, gold, and stone"))
                BARAK -> listOf(dwi("Melatih pasukan; satuan baru terbuka saat naik zaman", "Trains troops; new units unlock with each age")) +
                    satuan
                DERMAGA -> listOf(dwi("Di air, di tepi pantai kota. Tempat mengantar ikan dan memperbaiki kapal", "In the water, along the city's shore. Fish are dropped off and ships repaired here")) +
                    satuan
                BENGKEL -> listOf(dwi("Pandai besi: menempa untuk seluruh kerajaan, dua tingkat", "Blacksmith: forges for the whole kingdom, two levels")) +
                    Ilmu.values().map { dwi("${it.nama}: ${it.manfaat} tiap tingkat", "${it.nama}: ${it.manfaat} per level") }
                MENARA -> listOf(
                    dwi("Memanah lawan yang mendekat; makin kuat tiap zaman", "Shoots approaching enemies; stronger every age"),
                    dwi("Muat $tampung orang: panahnya bertambah dan lebih jauh", "Holds $tampung people: more arrows and longer range"),
                )
                PAGAR -> listOf(dwi("Menahan lawan; gajah cepat merobohkannya", "Holds enemies back; elephants break it quickly"), dwi("Di atas jalan jadi gerbang; ketuk satu petak untuk gerbang lain", "Becomes a gate where it crosses a road; tap a tile to add another gate"))
                BENTENG -> listOf(dwi("Jauh lebih kuat daripada pagar kayu", "Far stronger than a palisade"), dwi("Tarik di atas pagar kayu untuk menggantinya", "Drag it over a palisade to replace it"))
                GERBANG_KAYU, GERBANG_BATA -> listOf(dwi("Terbuka sendiri untuk orang sendiri, tertutup bagi lawan", "Opens by itself for your own people, closed to enemies"))
                BALAI_TABIB -> listOf(
                    dwi("Menyembuhkan orang sendiri di sekitarnya, dua kali lebih cepat daripada candi", "Heals your people nearby, twice as fast as the temple"),
                    dwi("Orang sendiri sejauh ${Permainan.JARI_TABIB.toInt()} petak darinya kebal dari mantra dukun", "Your people within ${Permainan.JARI_TABIB.toInt()} tiles are immune to shaman spells"),
                ) + satuan
                PASAR -> listOf(
                    dwi("Menukar kayu, makanan, dan batu dengan emas, tiap ${Dagang.PAKET} satuan", "Trades wood, food, and stone for gold, ${Dagang.PAKET} units at a time"),
                    dwi("Harga wajar: jual ${Dagang.JUAL} emas, beli ${Dagang.BELI} emas; berubah mengikuti jual beli", "Fair price: sell for ${Dagang.JUAL} gold, buy for ${Dagang.BELI} gold; it shifts as you trade"),
                    dwi("Jual beli hanya di siang hari", "Trading is open only by day"),
                ) + satuan
                else -> listOf(
                    dwi("Hasil: $isi makanan per isi (panen ${"$panen".removeSuffix(".0")}x)", "Yield: $isi food per crop (${"$panen".removeSuffix(".0")}x harvest speed)"),
                    dwi("Habis: diisi ulang warga, gratis, ${lamaIsiUlang.toInt()} detik", "When empty: refilled by villagers, free, ${lamaIsiUlang.toInt()} seconds"),
                )
            }
            return listOf(biaya) + guna
        }
    /** Kecepatan panen dibanding memetik semak; 0 = bukan penghasil makanan. */
    val panen get() = when (this) { KEBUN -> 1f; SAWAH -> 1.4f; PETERNAKAN -> 1.8f; KANDANG_AYAM -> 1.2f; KANDANG_DOMBA -> 1.5f; else -> 0f }
}

const val PEMAIN = 0
const val MUSUH = 1

/** [gambar] hanya untuk bangunan yang sudah ada di peta sejak awal. */
class Bangunan(
    val jenis: JenisBangunan,
    x: Int,
    y: Int,
    val pihak: Int = PEMAIN,
    val setengahX: Int = jenis.setengah,
    val setengahY: Int = jenis.setengah,
    val gambar: String? = null,
) {
    var x = x
        internal set
    var y = y
        internal set
    /** Petak lamanya selama dibangun ulang sesudah dipindahkan; -1 bila tidak ada. */
    var puingDi = -1
        internal set
    /** Puing bangunan runtuh ini sudah dipungut: tidak digambar lagi. */
    var puingBersih = false
        internal set
    /** Nomor tetap sepanjang permainan, tidak pernah dipakai dua kali. */
    var id = 0
        internal set
    /** Nyawa saat utuh; kelebihan kerajaannya sudah dihitung. */
    var nyawaPenuh = jenis.nyawa
        internal set
    var nyawa = jenis.nyawa
        internal set
    val runtuh get() = nyawa <= 0
    var kemajuan = jenis.lamaBangun
        internal set
    val selesai get() = kemajuan >= jenis.lamaBangun
    /** Sudah berdiri, pernah kena serang, dan belum runtuh: bisa diperbaiki warga. */
    val rusak get() = selesai && !runtuh && nyawa < nyawaPenuh
    /** Pecahan nyawa hasil perbaikan yang belum genap satu. */
    internal var sisaPerbaikan = 0f
    /** Yang menunggu dilatih; yang pertama sedang dikerjakan. */
    internal val daftarLatih = ArrayDeque<Latihan>()
    val antrean get() = daftarLatih.size
    /** Yang sedang dilatih; null bila antreannya kosong. */
    val dilatih: Latihan? get() = daftarLatih.firstOrNull()
    /** Petak tujuan yang baru dilatih; -1 = menunggu di dekat bangunan. */
    var kumpul = -1
        internal set
    /** Sisa makanan di ladang. */
    var isi = jenis.isi
        internal set
    var sedangDiisi = false
        internal set
    var kemajuanIsi = 0f
        internal set
    val kosong get() = jenis.panen > 0f && isi <= 0
    /** Hewan dan pintu kandang; null selama belum jadi, kosong, atau bukan kandang. */
    var kawanan: Kawanan? = null
        internal set
    /** Ada warga yang sedang mengurus isi ulang pada bingkai ini. */
    internal var diurus = false
    var lamaLatih = 0f
        internal set
    /** Yang sedang berada di dalamnya: berlindung, atau mengisi menara. */
    internal val orangDalam = ArrayList<Warga>()
    val penghuni get() = orangDalam.size
    /** Cukai yang sudah dipungut dermaga ini, dan yang terakhir diterimanya. */
    var cukai = 0
        internal set
    var cukaiTerakhir = 0
        internal set
    /** Kapal yang sedang lewat dan sudah membayar: nomor unitnya, atau -1, -2, dan seterusnya untuk kapal saudagar. */
    internal val sudahBayar = ArrayList<Int>()
    /** Sisa detik dikacaukan telik sandi: tidak melatih, menempa, mengobati, atau memanah. */
    var kacau = 0f
        internal set
    /** Waktu sejak menara terakhir memanah. */
    internal var lamaTembak = 0f
    /** Satu bit untuk tiap kerajaan yang pernah melihatnya, lihat [Kabut]. */
    internal var dikenal = 1 shl pihak
    /** Satuan yang bisa dilatih di sini, termasuk yang zamannya belum tiba. */
    /** Yang bisa dilatih di sini oleh semua kerajaan; lihat juga [Permainan.latihan]. */
    val latihan get() = Latihan.values().filter { it.tempat == jenis && it.unit.khas == null }
    /** Punya titik kumpul; pedagang langsung berangkat berdagang. */
    val bisaKumpul get() = latihan.any { !it.unit.dagang }
}

/** Zaman diteliti di candi; tiap naik, warga bekerja lebih cepat dan unit lebih kuat. */
enum class Zaman(val nama: String, val makanan: Int, val emas: Int, val lama: Float) {
    WANUA("Wanua", 0, 0, 0f),
    KEDATUAN("Kedatuan", 300, 100, 40f),
    KEMAHARAJAAN("Kemaharajaan", 600, 300, 60f);

    /** Pengali kecepatan mengumpulkan, bertani, dan membangun. */
    val lajuKerja get() = 1f + 0.2f * ordinal
    /** Tambahan laju kerja dan daya tampung penduduk selama istana berdiri. */
    val bonusIstana get() = 0.05f * (ordinal + 1)
    val pendudukIstana get() = 3 * (ordinal + 1)
    /** Banyak pegawai istana dan emas tiap kali menarik pajak satu rumah. */
    val pegawai get() = 2 * (ordinal + 1)
    val tukang get() = ordinal + 1
    val pajak get() = 4 + 2 * ordinal
    /** Pengali nyawa bangunan, mengimbangi pasukan yang ikut menguat. */
    val kokoh get() = 1f + 0.25f * ordinal
}

/** Hal yang baru terjadi dan perlu terdengar. */
enum class Bunyi { TEBANG, TAMBANG, PETIK, TERNAK, TERNAK_AYAM, TERNAK_DOMBA, BANGUN, PUKUL, GUGUR, ROBOH, BANGUNAN_SELESAI, UNIT_JADI, DISERANG, ZAMAN, MENANG, KALAH, KOKOK, DEWASA, PANAH, PANGKAT, TEMPA, KENTONGAN, KENTONGAN_AMAN, KERAJAAN_RUNTUH, CETBANG, KARAM, JARING, KAMPUNG_DIRANGKUL, KAMPUNG_DIREBUT, KAMPUNG_DISERANG, KAMPUNG_LEPAS, CUKAI, CUKAI_DIBAYAR, HARIMAU, MUSIM, TUAH_SIAP, TUAH_DILEPAS, TUAH_KUTUKAN, TUAH_AMUK, TUAH_PERISAI, TUAH_PEMULIHAN, TUAH_BADAI, GONGGONG, SUSUP, TELIK_TERBONGKAR, SIHIR, SIHIR_LEPAS, DAMAI_DIAJUKAN, DAMAI_DITOLAK, DAMAI_RETAK, DAMAI, BERMUSUHAN }

/**
 * [pihak] = yang mengalaminya. Bila ada kerajaan lain yang melakukannya, nomornya di [oleh]; [siasat],
 * [jumlah], dan [satuan] menerangkan apa yang terjadi, lihat [Sandi] dan [Sihir]. [ke] = kerajaan lain
 * yang bersangkutan pada kabar damai dan bermusuhan, [sebab] = alasan tawaran damainya ditolak.
 */
class Kejadian(
    val bunyi: Bunyi, val x: Float, val y: Float, val pihak: Int,
    val oleh: Int = -1, val siasat: Siasat? = null, val jumlah: Int = 0, val satuan: JenisUnit? = null, val gedung: JenisBangunan? = null,
    val ke: Int = -1, val sebab: Penolakan? = null,
)

/** Unit yang gugur, tampak sebentar lalu hilang. */
class Jenazah(val x: Float, val y: Float, val pihak: Int, val arah: Int, val jenis: JenisUnit = JenisUnit.WARGA) {
    var sisa = Permainan.DETIK_JENAZAH
        internal set
}

class Warga(
    var x: Float, var y: Float, val jenis: JenisUnit = JenisUnit.WARGA, pihak: Int = PEMAIN,
    /** Pegawai istana: bekerja sendiri, tidak bisa diperintah, tidak memakan tempat tinggal. */
    val pegawai: Boolean = false,
    /** Pegawai tukang: hanya membuat jalan, jembatan, dan sumur; tidak bertarung. */
    val tukang: Boolean = false,
) {
    constructor(x: Float, y: Float, prajurit: Boolean, pihak: Int = PEMAIN) :
        this(x, y, if (prajurit) JenisUnit.PRAJURIT else JenisUnit.WARGA, pihak)

    /** Kerajaan yang memerintahnya sekarang; bisa berganti selama ia dikendalikan dukun, lihat [Sihir]. */
    var pihak = pihak
        internal set
    /** Kerajaannya sendiri selama ia dikendalikan dukun lawan; -1 = bebas. */
    var asal = -1
        internal set
    /** Dukun yang mengendalikannya, dan orang yang sedang dikendalikan dukun ini. */
    var pengendali: Warga? = null
        internal set
    var kendalian: Warga? = null
        internal set
        get() = field?.takeIf { it.nyawa > 0 }
    /** Prajurit mencurigakan yang sedang didatanginya untuk diperiksa, lihat [Sandi]; bagi tabib, orang yang hendak dibebaskannya. */
    internal var memeriksa: Warga? = null
    /** Berapa detik ia sudah didampingi tabib kerajaannya selama dikendalikan dukun, lihat [Pengobatan]. */
    internal var bebas = 0f
    /** Tabib yang sedang merawat seseorang; dihitung ulang tiap langkah, tidak disimpan. */
    var merawat = false
        internal set
    /** Sisa detik sebelum anjing ini menggonggong lagi. */
    internal var jedaGonggong = 0f
    /** Telik sandi yang sudah menyusup: tidak dihitung gugur. Tidak disimpan. */
    internal var menyusup = false
    /** Nomor tetap sepanjang permainan, tidak pernah dipakai dua kali. */
    var id = 0
        internal set
    /** Kelebihan kerajaannya. */
    internal var sifat = Kelebihan.BIASA
    /** Bukan warga: pasukan darat dan semua kapal. Tidak membangun dan tidak tidur. */
    val prajurit get() = jenis != JenisUnit.WARGA
    /** Bersenjata: pasukan darat dan kapal perang. */
    val tempur get() = jenis.tempur
    /** Pasukan darat biasa: ikut bergelombang, merebut kampung, dan berjaga. */
    internal val berbaris get() = jenis.tempur && !jenis.laut && !jenis.khusus && jenis != JenisUnit.DATU
    /** Banyak lawan bersenjata yang sudah dikalahkan; menentukan [pangkat]. */
    var kalahkan = 0
        internal set
    val pangkat get() = if (prajurit) Pangkat.dari(kalahkan) else Pangkat.BIASA
    /** Regu simpanan pemain (1..3); 0 = tidak masuk regu. */
    var regu = 0
        internal set
    /** Petak tujuan perjalanan sambil melawan yang ditemui; -1 = tidak. */
    internal var tujuanSergap = -1
    /** Letak saat meninggalkan perjalanan untuk melawan; ia tidak mengejar terlalu jauh dari sini. */
    internal var sergapX = Float.NaN
    internal var sergapY = 0f
    internal var jedaTengok = 0f
    /** Lama sejak terakhir bertarung, dan pecahan nyawa yang belum genap satu. */
    internal var lamaTenang = 0f
    internal var sisaPulih = 0f
    /** Sedang memulihkan diri, untuk tampilan. */
    var pulih = false
        internal set
    /** Sedang menghadang lawan: pedang dicabut. */
    val siaga get() = incaran != null
    /** Petak jalan yang sedang digarap pegawai; -1 bila tidak. */
    internal var garapJalan = -1
    /** Ruas jalan lama yang sedang dibongkar tukang; -1 bila tidak. */
    internal var bongkarJalan = -1
    /** Sumur yang sedang digali tukang. */
    internal var garapSumur: Sumur? = null
    /** Sumur kotor yang sedang dikuras tukang. */
    internal var bersihSumur: Sumur? = null
    /** Tukang sedang menyapu alun-alun, atau (bila [menguras]) membersihkan sumur. */
    var menyapu = false
        internal set
    val menguras get() = menyapu && bersihSumur != null
    internal var lamaSapu = 0f
    /** Mengobrol di depan rumah sebelum tidur, dan kapan ia mulai. */
    internal var mengobrol = false
    internal var mulaiNgobrol = -1f
    /** Sedang bercakap atau menawar: digambar dengan gerak tangan. */
    var berisyarat = false
        internal set
    /** Sisa waktu pegawai mencatat di bukunya sesudah menerima pajak. */
    var lamaTagih = 0f
        internal set
    /** Rumah yang sedang didatangi pegawai untuk ditarik pajaknya. */
    internal var pajakDari: Bangunan? = null
    /** Nomor zaman kerajaannya; menentukan nyawa dan daya serang. */
    internal var tingkat = 0
    val nyawaPenuh get() = if (pegawai && !tukang) 50 + 17 * tingkat
    else ((jenis.nyawa + jenis.nyawaZaman * tingkat) * (1f + pangkat.bonus) * sifat.nyawa(jenis)).roundToInt()
    /** Daya serang sebelum tempaan bengkel. */
    val daya get() = if (pegawai && !tukang) 6 + 2 * tingkat
    else ((jenis.daya + jenis.dayaZaman * tingkat) * (1f + pangkat.bonus) * sifat.daya(jenis)).roundToInt()
    /** Detik antara dua serangan. */
    val jedaSerang get() = if (pegawai && !tukang) JEDA_PEGAWAI else if (tabuh == 0) jenis.jeda
    else jenis.jeda / (1f + jenis.khas!!.giat * tabuh / Khas.TABUH_PENUH)
    /** Pengali kecepatan berjalan. */
    val laju get() = if (pegawai && !tukang) LAJU_PEGAWAI else jenis.laju * sifat.laju(jenis)
    var nyawa = nyawaPenuh
        internal set
    /** Sisa waktu kedip sesudah terkena pukulan, untuk tampilan. */
    var kena = 0f
        internal set
    /** Sisa detik terkena damak beracun, luka tiap detiknya, dan siapa yang menyumpitnya. */
    var racun = 0f
        internal set
    internal var dayaRacun = 0
    internal var racunDari: Warga? = null
    /** Berjalan tanpa obor di malam hari, supaya lawan baru melihatnya dari dekat. */
    var padam = false
        internal set
    /**
     * Sisa detik terlihat semua orang sesudah menyerang, dan berapa detik sudah ia terlihat lawannya.
     * Bagi telik sandi: sisa detik penyamarannya terbongkar, dan berapa detik sudah ia dicurigai.
     */
    internal var ketahuan = 0f
    internal var tersorot = 0f
    /** Satu bit untuk tiap kerajaan yang sedang memergokinya, dan yang pernah melihatnya; lihat [Kabut]. */
    internal var tampakOleh = -1
    internal var dikenal = 0
    internal fun tersembunyi(nomor: Int) = padam && tampakOleh and (1 shl nomor) == 0
    /** Telik sandi yang penyamarannya masih utuh di mata kerajaan [nomor]: ia tampak, tetapi dikira prajurit biasa. */
    fun tersamar(nomor: Int) = jenis == JenisUnit.TELIK_SANDI && ketahuan <= 0f && nomor != pihak
    /** Telik sandi yang penyamarannya sedang terbongkar. */
    val terbongkar get() = jenis == JenisUnit.TELIK_SANDI && ketahuan > 0f
    /** Warga ini disuruh berburu: sesudah dagingnya habis mencari rusa lain. */
    var berburu = false
        internal set
    /** Melempar lembing dari jauh, tidak mendatangi sasarannya. */
    val melempar get() = jenis == JenisUnit.WARGA && incaran?.jenis == JenisUnit.RUSA
    /** Sisa detik tertahan tali tempuling. */
    var tertahan = 0f
        internal set
    /** Jarak yang sudah ditempuhnya sejak terakhir berhenti atau menyerang, untuk [Khas.terjang]. */
    internal var lari = 0f
    /** Banyak serangan beruntun, untuk [Khas.giat]. */
    internal var tabuh = 0
    /** Banyak pukulan jarak dekat yang sudah datang, untuk [Khas.tangkis]. */
    internal var tangkisan = 0
    /** Unit lawan yang sedang diserang; didahulukan daripada [incaranGedung]. */
    var incaran: Warga? = null
        internal set
    var incaranGedung: Bangunan? = null
        internal set
    /** Sasaran sebenarnya selama [incaranGedung] hanya pagar yang menghalanginya. */
    internal var incaranAsal: Bangunan? = null
    /** Sedang dalam jangkauan dan memukul. */
    var menyerang = false
        internal set
    var lamaSerang = 0f
        internal set
    /** Sisa waktu sebelum boleh menyerang lagi, supaya berganti sasaran tidak mempercepat serangan. */
    var pulihSerang = 0f
        internal set
    /**
     * Tahap gerak menyerang untuk tampilan: 0 = saat menghantam, mendekati 1 = ayunan berikutnya.
     * Yang serangannya lambat bersiap sejenak di tengahnya, bukan bergerak seperti diperlambat.
     */
    val faseSerang: Float get() {
        val gerak = minOf(jedaSerang, GERAK_TERLAMA)
        val siap = if (jenis.golongan == JenisUnit.GAJAH) 0.15f else 0.5f
        val sisa = jedaSerang - lamaSerang
        return when {
            lamaSerang < gerak * siap -> lamaSerang / gerak
            sisa < gerak * (1f - siap) -> (1f - sisa / gerak).coerceIn(0f, 1f)
            else -> siap
        }
    }
    /** Petak sasaran saat jalur kejar terakhir dicari. */
    internal var petakKejar = -1
    internal var tunda = 0f
    /** Pos jaga unit lawan; ia kembali ke sini sesudah bertarung. */
    internal var posX = x
    internal var posY = y
    /** Prajurit komputer yang sedang menyerang kota pemain: tidak pulang ke pos. */
    internal var menyerbu = false
    /** Penyerbu komputer yang sedang lari pulang: tidak meladeni lawan. Tidak disimpan. */
    internal var mundur = false
    /** Sudah pulang dan tidur. */
    internal var lelap = false
    /** Bangunan tempat ia sedang berada di dalamnya. */
    var didalam: Bangunan? = null
        internal set
    /** Kapal yang sedang ditumpangi. */
    var diKapal: Warga? = null
        internal set
    /** Kapal yang akan dinaiki sesampainya di sana. */
    var naikKe: Warga? = null
        internal set
    /** Isi kapal ini, yang naik lebih dulu di depan. */
    internal val dalamKapal = ArrayList<Warga>(0)
    val penumpang: List<Warga> get() = dalamKapal
    /** Ruang kapal yang sudah terisi, dari [JenisUnit.muat]. */
    val isiKapal get() = dalamKapal.sumOf { it.jenis.tempat }
    /** Petak yang dituju penumpang sesudah kapal ini merapat, dan petak pantai tempat mereka turun; -1 = tidak mendarat. */
    internal var mendarat = -1
    internal var titikDarat = -1
    internal var lamaTurun = 0f
    val sedangMendarat get() = mendarat >= 0
    /** Tidur, di dalam bangunan, atau di kapal: tidak tampak dan tidak bisa diserang. */
    val tidur get() = lelap || didalam != null || diKapal != null
    /** Bangunan yang akan dimasuki sesampainya di sana. */
    internal var masukKe: Bangunan? = null
    /** Sedang berlindung karena kentongan, dan petak tempatnya semula. */
    internal var lindung = false
    internal var asalLindung = -1
    /** Sedang berkeliling membawa obor atau berjalan pulang. */
    var meronda = false
        internal set
    internal var pulangTidur = false
    /** Petak tunggul atau bekas semak yang sedang dibersihkan; -1 bila tidak. Tidak disimpan. */
    var bersihkan = -1
        internal set
    /**
     * Baru selesai dilatih dan belum pernah diberi perintah: di malam hari tetap tampak di sekitar
     * candi, tidak pulang tidur, supaya pemain tahu ia belum diberi kerja. Tidak disimpan.
     */
    internal var baru = false
    /** Lama menganggur, untuk mencari kerja sendiri; lihat [Senggang]. */
    internal var lamaDiam = 0f
    /**
     * Pekerjaan mengumpulkan yang terakhir: jenisnya, petak sumbernya, ladang yang digarapnya, dan apakah
     * ia berburu. null = belum pernah mengumpulkan apa pun.
     */
    internal var kerjaLama: Sumber? = null
    internal var petakLama = -1
    internal var ladangLama: Bangunan? = null
    internal var buruLama = false
    /** Urusannya dengan sebuah bangunan baru selesai atau gagal: sebentar lagi kembali ke [kerjaLama]. */
    internal var usaiBangun = false
    /** Sebab ia berhenti bekerja, berapa lama sudah, dan apakah pemain sudah diberi tahu. */
    var alasanDiam = AlasanDiam.BELUM_DIBERI
        internal set
    internal var lamaNganggur = 0f
    internal var sudahDikabari = false
    /** Petak yang masih akan didatangi saat meronda. */
    internal val singgahan = ArrayDeque<Int>()
    /** Hari ketika pemain memberi perintah di malam hari: malam itu tidak tidur. */
    internal var begadang = -1
    /** Kandang yang pintunya akan dibuka atau ditutup warga ini. */
    var urusPintu: Bangunan? = null
        internal set
    var inginBuka = false
        internal set
    /** Ladang atau kandang asal muatan makanan; null bila dipetik dari alam. */
    var asalMuatan: JenisBangunan? = null
        internal set
    /** Bangunan yang sedang didirikan warga ini. */
    var proyek: Bangunan? = null
        internal set
    var membangun = false
        internal set
    internal var depot: Bangunan? = null
    /** Kebun, sawah, atau peternakan yang digarap. */
    var ladang: Bangunan? = null
        internal set
    var terpilih = false
    /** Arah hadap 0..7: 0 = +x peta, berputar 45 derajat ke arah +y. */
    var arah = 1
        internal set
    /** Jarak yang sudah ditempuh, untuk animasi langkah. */
    var tempuh = 0f
        internal set
    internal val jalur = ArrayDeque<Pair<Float, Float>>()
    val berjalan get() = jalur.isNotEmpty()

    /** Sumber yang sedang dikerjakan; null = tidak sedang mengumpulkan. */
    var tugas: Sumber? = null
        internal set
    var muatan = 0
        internal set
    var jenisMuatan: Sumber? = null
        internal set
    /** Sedang diam di sumber dan mengambilnya. */
    var bekerja = false
        internal set
    /** Waktu kerja terkumpul, untuk laju pengambilan dan animasi. */
    var lamaKerja = 0f
        internal set
    /** Lama sedang menaruh muatan di candi; 0 = tidak sedang menaruh. */
    var lamaTaruh = 0f
        internal set
    internal var sasaran = 0
    internal var mengantar = false
    /** Nomor kampung yang didatangi pedagang ini; -1 = memilih sendiri, [Niaga.ISTIRAHAT] = menunggu perintah. */
    var niaga = -1
        internal set

    private companion object {
        /** Pegawai istana berpedang: sigap berpatroli, sedikit lebih lemah daripada prajurit. */
        const val JEDA_PEGAWAI = 1f
        const val LAJU_PEGAWAI = 1.1f
        /** Lama terpanjang satu gerakan menyerang, dalam detik. */
        const val GERAK_TERLAMA = 1.5f
    }
}

/** Satu kubu: unit, bangunan, dan persediaannya. Bangunan pusatnya selalu yang pertama. */
internal class Pihak(val nomor: Int, val kerajaan: Kerajaan, var kendali: Kendali, var kesulitan: Kesulitan) {
    val profil = DaftarKerajaan.dari(kerajaan.kode)
    /** Satuan yang hanya dimiliki kerajaan ini. */
    val satuanKhas = JenisUnit.khas(kerajaan.kode)
    val kelebihan = profil?.kelebihan ?: Kelebihan.BIASA
    val manusia get() = kendali == Kendali.MANUSIA
    /** Yang memutuskan bila [kendali] = KOMPUTER. */
    var komputer: Komputer? = null
    /** Pilihan Pertempuran kilat (Turbo) untuk semua kerajaan; tetap sama selama bermain. */
    var kecepatanTurbo = 1f
    /** Bangunan pusatnya sudah roboh, atau datunya gugur. */
    var kalah = false
    /** [Cheat] yang menyala, satu bit tiap jenis. */
    var cheat = 0
    fun nyala(c: Cheat) = cheat and (1 shl c.ordinal) != 0
    fun atur(c: Cheat, nyala: Boolean) { cheat = if (nyala) cheat or (1 shl c.ordinal) else cheat and (1 shl c.ordinal).inv() }
    var takTerbatas: Boolean
        get() = nyala(Cheat.SUMBER)
        set(v) = atur(Cheat.SUMBER, v)
    var bangunGratis: Boolean
        get() = nyala(Cheat.GRATIS)
        set(v) = atur(Cheat.GRATIS, v)
    val unit = ArrayList<Warga>()
    val gedung = ArrayList<Bangunan>()
    val stok = IntArray(Sumber.values().size)
    /** Pengali harga tiap sumber di pasarnya, lihat [Dagang]. */
    val harga = FloatArray(Sumber.values().size) { 1f }
    val candi get() = gedung[0]
    var zaman = Zaman.WANUA
    /** Detik penelitian zaman berikutnya; kurang dari nol bila tidak sedang diteliti. */
    var naik = -1f
    /** Detik pengisian tuahnya, sampai [Tuah.LAMA_ISI]. */
    var tuah = 0f
    /** Tingkat tiap [Ilmu], yang sedang ditempa, dan detik pengerjaannya. */
    val ilmu = IntArray(Ilmu.values().size)
    var tempa: Ilmu? = null
    var lamaTempa = 0f
    val berbengkel get() = gedung.any { it.jenis == JenisBangunan.BENGKEL && it.selesai && !it.runtuh }
    val bengkelBekerja get() = gedung.any { it.jenis == JenisBangunan.BENGKEL && it.selesai && !it.runtuh && it.kacau <= 0f }

    /** Istana yang sudah jadi memberi buff; hanya boleh satu. */
    val berIstana get() = gedung.any { it.jenis == JenisBangunan.ISTANA && it.selesai && !it.runtuh }
    /** Pengali kecepatan kerja: zaman, ditambah wibawa istana dan perkakas dari bengkel. */
    val lajuKerja get() = zaman.lajuKerja * (if (berIstana) 1f + zaman.bonusIstana else 1f) *
        (1f + Ilmu.PERKAKAS_PER_TINGKAT * ilmu[Ilmu.PERKAKAS.ordinal]) * kecepatanTurbo
    /** Ibu kota menampung [Permainan.KAPASITAS_AWAL], tiap rumah menambah. Tambahan istana berlaku juga di atas batas rumah. */
    val kapasitas get() = if (nyala(Cheat.PENDUDUK)) Permainan.KAPASITAS_CHEAT else (if (berIstana) zaman.pendudukIstana else 0) + kelebihan.kapasitas + minOf(
        Permainan.KAPASITAS_MAKS,
        Permainan.KAPASITAS_AWAL + gedung.count {
            it.jenis == JenisBangunan.RUMAH && it.gambar == null && it.selesai && !it.runtuh
        } * Permainan.PER_RUMAH,
    )
    /** Yang dikendalikan dukun tidak dihitung: ia tetap milik kerajaannya sendiri. */
    val penduduk get() = unit.sumOf { if (it.pegawai || it.jenis == JenisUnit.DATU || it.asal >= 0) 0 else it.jenis.tempat }
    /** Sisa detik telik sandinya mengintip tiap kerajaan: yang terlihat kerajaan itu terlihat juga olehnya. */
    val mengintip = FloatArray(32)
    /** Penguasanya, hanya bila pilihan Lindungi Datu menyala. */
    var datu: Warga? = null
    /** Kerajaannya runtuh karena datunya gugur, bukan karena bangunan pusatnya roboh. */
    var datuGugur = false
    val catatan = Catatan()
    /** Unit hidup ditambah yang sedang dilatih. */
    val terisi get() = penduduk + gedung.sumOf { b -> b.daftarLatih.sumOf { it.unit.tempat } }
    val istana get() = gedung.firstOrNull { it.jenis == JenisBangunan.ISTANA && it.selesai && !it.runtuh }
    /** Rumah giliran ditarik pajak hari ini, hari penetapannya, dan urutan gilirannya. Tidak disimpan. */
    val pajakHariIni = ArrayDeque<Bangunan>()
    var hariPajak = -1
    var giliranPajak = 0
    /** Jeda sebelum pegawai baru datang. */
    var jedaPegawai = Permainan.DETIK_PEGAWAI
    var jedaTukang = Permainan.DETIK_TUKANG
    /** Sisa waktu tukang menganggap keadaan belum aman. */
    var terancam = 0f
    /** Kentongan sudah dipukul: warga berlindung di dalam bangunan. */
    var berlindung = false
    /** Pilihan pemainnya di Pengaturan: warga yang semenit menganggur mencari kerja sendiri. Komputer tidak memakainya. */
    var cariKerja = true
}

/**
 * Keadaan satu permainan. Semua koordinat dalam satuan petak.
 *
 * Hasil hitungannya hanya bergantung pada [susunan], perintah, dan langkah [perbarui], supaya tiap HP
 * yang bermain bersama mendapat keadaan yang sama persis. [sudut] dan yang terpilih hanya untuk layar.
 */
class Permainan(
    val peta: Peta,
    val susunan: Susunan,
    jumlahWarga: Int = 6,
    modalKayu: Int = 100,
    modalMakanan: Int = 100,
) {
    /**
     * Dua kerajaan saja: [pilihan] = nomor kerajaan pemain di peta, satunya menjadi lawan.
     * [cerdas] = lawan dijalankan komputer; bila tidak, ia hanya bertahan.
     */
    constructor(
        peta: Peta, jumlahWarga: Int = 6, modalKayu: Int = 100, modalMakanan: Int = 100,
        pilihan: Int = 0, cerdas: Boolean = false, kesulitan: Kesulitan = Kesulitan.SEDANG, bantuOtomatis: Boolean = false,
    ) : this(peta, Susunan.berdua(peta, pilihan, cerdas, kesulitan, bantuOtomatis), jumlahWarga, modalKayu, modalMakanan)

    /** Tidak dimainkan dari HP ini, hanya ditonton. */
    val penonton = susunan.saya !in susunan.peserta.indices
    /** Pilihan Pertempuran kilat (Turbo) menyala: kecepatan kerja dua kali lipat. */
    val turbo get() = susunan.aturan.turbo
    /** Pengali kecepatan kerja = 2 bila Turbo, 1 bila tidak. */
    val kecepatanTurbo get() = susunan.aturan.kecepatanTurbo
    /** Pihak yang ditampilkan di layar ini; penonton boleh menggantinya. */
    var sudut = if (penonton) 0 else susunan.saya

    private val daratan = Daratan(peta)
    private val ruang = RuangJalur(peta.lebar * peta.tinggi)
    /** Pencari jalur tiap pihak: gerbang hanya terbuka untuk pemiliknya dan yang berdamai dengannya. */
    internal val pencari: List<Jalur>
    internal val pihak: List<Pihak>
    private val saya get() = pihak[sudut]
    internal var idBerikut = 1
    private val kisi = Kisi(peta)
    private val kerapatan = Kerapatan(peta)
    internal val pertahanan = Pertahanan(this)
    internal val perairan = Perairan(peta, ruang)
    internal val pelayaran = Pelayaran(this)
    internal val perkampungan: Perkampungan
    internal val cukai: Cukai
    internal val rimba: Rimba
    internal val riwayat = Riwayat(this)
    internal val kesaktian = Kesaktian(this)
    internal val sandi = Sandi(this)
    internal val sihir = Sihir(this)
    internal val pengobatan = Pengobatan(this)
    internal val hubungan: Hubungan
    /** Ada yang setim, atau bisa menjadi setim: tanpa itu semua kerajaan bermusuhan sampai akhir. */
    internal val berpihak = susunan.aturan.gantiTim || susunan.peserta.any { it.tim != Tim.NETRAL }
    val kabut: Kabut
    internal val acakPintu = Acak(17)

    internal val kota: Kota
    val insan: List<Insan> get() = kota.insan
    val obor: List<Obor> get() = kota.obor
    val sumur: List<Sumur> get() = kota.sumur
    val jalanTanah: Set<Int> get() = kota.jalan
    /** Jaringan jalan saat ini, untuk digambar. */
    fun potretJalan() = kota.potret(pihak)

    init {
        // Kota yang tidak ikut bermain dikosongkan.
        val ikut = susunan.peserta.mapTo(HashSet()) { it.kerajaan }
        for (k in peta.kerajaan) if (k.kode !in ikut) for (b in peta.benda.filter { milik(it, k) }) {
            peta.lepas(b.x, b.y, b.setengahX, b.setengahY)
            peta.singkirkan(b)
        }
        for (a in peta.alun) if (a.kode !in ikut) peta.singkirkanAlun(a.kode)
        pihak = susunan.peserta.mapIndexed { i, o ->
            val k = peta.kerajaan.firstOrNull { it.kode == o.kerajaan }
            Pihak(i, requireNotNull(k) { "Kerajaan ${o.kerajaan} tidak ada di peta" }, o.kendali, o.kesulitan)
                .also { it.cariKerja = susunan.bantuOtomatis; it.kecepatanTurbo = susunan.aturan.kecepatanTurbo }
        }
        hubungan = Hubungan(this)
        peta.sahabat = hubungan.kawan
        daratan.hitung()
        perairan.hitung()
        pencari = pihak.map { Jalur(peta, it.nomor, daratan, ruang) }
        kota = Kota(peta, pencari, daratan)
        perkampungan = Perkampungan(this)
        cukai = Cukai(this)
        rimba = Rimba(this)
        kabut = Kabut(this)
        for (s in pihak) {
            // Bangunan pusat lebih dulu, lalu rumah yang sudah berdiri sejak awal.
            for (b in peta.benda.filter { milik(it, s.kerajaan) }.sortedBy { !it.gambar.startsWith("candi") }) {
                val jenis = if (b.gambar.startsWith("candi")) JenisBangunan.CANDI else JenisBangunan.RUMAH
                daftarkan(Bangunan(jenis, b.x, b.y, s.nomor, b.setengahX, b.setengahY, b.gambar))
            }
            val penjaga = s.kendali == Kendali.PENJAGA
            val x = s.kerajaan.x.toInt()
            val y = s.kerajaan.y.toInt() + 2
            val banyak = if (penjaga) WARGA_LAWAN + PRAJURIT_LAWAN else jumlahWarga
            val berdatu = if (susunan.aturan.datu) 1 else 0
            pencari[s.nomor].tujuanSekitar(x, y, pencari[s.nomor].nomorDaratan(y * peta.lebar + x), banyak + berdatu).forEachIndexed { i, t ->
                val jenis = if (i == banyak) JenisUnit.DATU else if (penjaga && i >= WARGA_LAWAN) JenisUnit.PRAJURIT else JenisUnit.WARGA
                daftarkan(Warga(t % peta.lebar + 0.5f, t / peta.lebar + 0.5f, jenis, s.nomor))
            }
            s.stok[Sumber.KAYU.ordinal] = modalKayu
            s.stok[Sumber.MAKANAN.ordinal] = modalMakanan
        }
        for (s in pihak) aturKomputer(s)
        rimba.mulai()
        kabut.mulai()
    }

    /** Pencari jalan hewan liar: semua gerbang tertutup baginya. */
    internal fun pencariLiar(): Pencari = Jalur(peta, pihak.size, daratan, ruang)

    private fun milik(b: Benda, k: Kerajaan) = b.gambar == "candi_${k.kode}" || b.gambar.startsWith("rumah_${k.kode}_")

    private fun aturKomputer(s: Pihak) {
        s.komputer = if (s.kendali == Kendali.KOMPUTER) Komputer(this, s) else null
    }

    /** Orang baru masuk permainan: mendapat nomor, sifat kerajaan, dan tingkat zamannya, dengan nyawa penuh. */
    private fun daftarkan(w: Warga) {
        val s = pihak[w.pihak]
        w.id = idBerikut++
        val biasa = w.nyawaPenuh
        w.sifat = s.kelebihan
        w.tingkat = s.zaman.ordinal
        w.nyawa += w.nyawaPenuh - biasa
        w.dikenal = 1 shl w.pihak
        s.unit.add(w)
        if (w.jenis == JenisUnit.DATU) s.datu = w
        if (kisi.segar) kisi.tambah(w)
    }

    private fun daftarkan(b: Bangunan) {
        val s = pihak[b.pihak]
        b.id = idBerikut++
        val biasa = b.nyawaPenuh
        b.nyawaPenuh = nyawaPenuh(b)
        b.nyawa += b.nyawaPenuh - biasa
        s.gedung.add(b)
    }

    internal fun nyawaPenuh(b: Bangunan) = pihak[b.pihak].let { (b.jenis.nyawa * it.zaman.kokoh * it.kelebihan.nyawa(b.jenis)).roundToInt() }

    /** Semua orang di sekitar (x, y); jaraknya masih harus diperiksa. */
    internal inline fun sekitar(x: Float, y: Float, jari: Float, aksi: (Warga) -> Unit) {
        if (!kisi.segar) kisi.susun(pihak)
        kisi.sekitar(x, y, jari, aksi)
    }

    /** Orang kerajaan yang bermusuhan dengan [nomor], hidup, dikenali sebagai lawan, dan sejauh paling banyak [jari] dari (x, y). */
    internal inline fun lawanSekitar(nomor: Int, x: Float, y: Float, jari: Float, aksi: (Warga, Float) -> Unit) = sekitar(x, y, jari) { o ->
        if (o.pihak != nomor && bermusuhan(o.pihak, nomor) && o.nyawa > 0 && !o.tidur && !o.tersembunyi(nomor) && !o.tersamar(nomor)) {
            val jarak = hypot(o.x - x, o.y - y)
            if (jarak <= jari) aksi(o, jarak)
        }
    }

    val banyakPihak get() = pihak.size
    fun kerajaanDari(nomor: Int) = pihak[nomor].kerajaan
    fun profil(nomor: Int) = pihak[nomor].profil
    fun kendali(nomor: Int) = pihak[nomor].kendali
    fun kesulitan(nomor: Int) = pihak[nomor].kesulitan
    /** Banyak tempat unit yang tersedia bagi kerajaan itu. */
    fun kapasitas(nomor: Int) = pihak[nomor].kapasitas
    /** Tingkat lawan pertama. */
    val kesulitan get() = (pihak.firstOrNull { it !== saya } ?: saya).kesulitan
    fun zaman(nomor: Int) = pihak[nomor].zaman
    /** Kerajaan itu sudah runtuh: bangunan pusatnya roboh, atau [datuGugur]. */
    fun kalah(nomor: Int) = pihak[nomor].kalah
    /** Penguasa kerajaan itu, bila pilihan Lindungi Datu menyala dan ia masih hidup. */
    fun datu(nomor: Int = sudut) = pihak[nomor].datu?.takeIf { it.nyawa > 0 }
    fun datuGugur(nomor: Int) = pihak[nomor].datuGugur
    /** Mis. "Dapunta Hyang Sriwijaya". */
    fun sebutanDatu(nomor: Int) = "${pihak[nomor].profil?.penguasa ?: "Datu"} ${pihak[nomor].kerajaan.nama}"
    /** Yang sudah dikerjakan kerajaan itu sepanjang permainan. */
    fun catatan(nomor: Int) = pihak[nomor].catatan
    /** Detik antara dua titik di [Catatan.kekuatan]. */
    val selangRiwayat get() = riwayat.selang
    fun warga(nomor: Int): List<Warga> = pihak[nomor].unit
    fun bangunan(nomor: Int): List<Bangunan> = pihak[nomor].gedung
    fun penduduk(nomor: Int) = pihak[nomor].penduduk

    /** Nama bangunan [b] menurut kerajaannya; bangunan pusat tidak selalu candi. */
    fun nama(b: Bangunan) = namaBangunan(b.jenis, b.pihak)
    fun namaBangunan(jenis: JenisBangunan, nomor: Int = sudut) =
        if (jenis == JenisBangunan.CANDI) pihak[nomor].profil?.pusat ?: jenis.nama else jenis.nama

    /**
     * Ganti yang memberi perintah, mis. komputer mengambil alih kerajaan pemain yang terputus, lalu
     * mengembalikannya. Semua HP harus memanggilnya di langkah yang sama.
     */
    fun ubahKendali(nomor: Int, kendali: Kendali, kesulitan: Kesulitan = pihak[nomor].kesulitan) {
        val s = pihak[nomor]
        s.kendali = kendali
        s.kesulitan = kesulitan
        aturKomputer(s)
        for (w in s.unit) {
            w.menyerbu = false
            w.mundur = false
            // Pos jaganya di dekat kota, bukan di tempat ia dilatih dulu.
            w.posX = s.candi.x + 0.5f
            w.posY = s.candi.y + s.candi.setengahY + 1.5f
        }
    }

    /** Kota [a] dan [b] sepulau, jadi bisa saling didatangi lewat darat. */
    internal fun sedaratan(a: Pihak, b: Pihak) = pulauKota(a) == pulauKota(b)

    /** Petak (x, y) bisa didatangi dari pusat kota [s] lewat darat. */
    internal fun sekota(s: Pihak, x: Int, y: Int) = peta.pulau(y * peta.lebar + x) == pulauKota(s)

    private fun pulauKota(s: Pihak) = peta.pulau(s.kerajaan.y.toInt() * peta.lebar + s.kerajaan.x.toInt())

    /** Nomor lawan yang sepulau dengan pihak [nomor], termasuk yang sudah kalah. */
    fun lawanSedaratan(nomor: Int = sudut): List<Int> = pihak.filter { bermusuhan(it.nomor, nomor) && sedaratan(it, pihak[nomor]) }.map { it.nomor }

    /** Orang atau bangunan pihak [nomor] menurut nomor tetapnya. */
    internal fun wargaBerId(nomor: Int, id: Int) = pihak[nomor].unit.firstOrNull { it.id == id }
    internal fun bangunanBerId(nomor: Int, id: Int) = pihak[nomor].gedung.firstOrNull { it.id == id }

    val kerajaan get() = saya.kerajaan

    /** Semua unit milik pemain: warga dan prajurit. */
    val warga: List<Warga> get() = saya.unit
    /** Orang semua kerajaan lain, termasuk sekutu: tidak bisa diperintah pemain. */
    val musuh: List<Warga> get() = pihak.filter { it !== saya }.flatMap { it.unit }
    /** Candi (selalu pertama) dan bangunan pemain, termasuk yang sudah runtuh. */
    val bangunan: List<Bangunan> get() = saya.gedung
    /** Bangunan semua kerajaan lain, termasuk sekutu dan yang sudah runtuh. */
    val bangunanMusuh: List<Bangunan> get() = pihak.filter { it !== saya }.flatMap { it.gedung }
    val candi get() = saya.candi

    /** Lama permainan berjalan, dalam detik. */
    var waktu = 0f
        internal set
    /**
     * Nomor pihak yang menang: yang terkuat di antara yang masih berdiri dan saling berdamai. null = belum
     * ada. Sekutunya ikut menang, lihat [menang].
     */
    var hasil: Int? = null
        internal set
    /** Lebih dari nol sesaat setelah unit atau bangunan pemain diserang. */
    var diserang = 0f
        private set

    private val gugur = ArrayList<Jenazah>()
    val jenazah: List<Jenazah> get() = gugur
    internal val terbang = ArrayList<Panah>()
    /** Anak panah yang sedang melayang. */
    val panah: List<Panah> get() = terbang

    fun stok(s: Sumber) = punya(saya, s)

    val zaman get() = saya.zaman
    val zamanLawan get() = pihak.filter { it !== saya }.maxOfOrNull { it.zaman } ?: Zaman.WANUA
    val sedangNaikZaman get() = saya.naik >= 0f
    /** 0..1 selama penelitian zaman berlangsung. */
    val kemajuanZaman get() = zamanBerikut(saya)?.let { saya.naik.coerceAtLeast(0f) / (it.lama / saya.kecepatanTurbo) } ?: 0f
    val zamanBerikutnya get() = zamanBerikut(saya)

    private fun zamanBerikut(s: Pihak) = Zaman.values().getOrNull(s.zaman.ordinal + 1)

    /** null bila bisa mulai naik zaman; selain itu alasannya. */
    fun alasanTidakBisaNaik(): String? = alasanTidakBisaNaik(saya)

    private fun alasanTidakBisaNaik(s: Pihak): String? {
        val z = zamanBerikut(s) ?: return dwi("Sudah zaman tertinggi", "Already in the final age")
        return when {
            s.naik >= 0f -> dwi("Sedang menuju Zaman ${z.nama}", "Already advancing to the ${z.nama} Age")
            punya(s, Sumber.MAKANAN) < z.makanan -> dwi("Makanan kurang (perlu ${z.makanan})", "Not enough food (need ${z.makanan})")
            punya(s, Sumber.EMAS) < z.emas -> dwi("Emas kurang (perlu ${z.emas})", "Not enough gold (need ${z.emas})")
            else -> null
        }
    }

    fun naikZaman(): Boolean = naikZaman(saya)

    internal fun naikZaman(s: Pihak): Boolean {
        if (hasil != null || alasanTidakBisaNaik(s) != null) return false
        val z = zamanBerikut(s)!!
        bayar(s, Sumber.MAKANAN, z.makanan)
        bayar(s, Sumber.EMAS, z.emas)
        s.naik = 0f
        return true
    }

    private fun majukanZaman(detik: Float) {
        for (s in pihak) {
            val z = zamanBerikut(s) ?: continue
            if (s.naik < 0f) continue
            s.naik += detik
            if (s.naik < z.lama / s.kecepatanTurbo && !s.nyala(Cheat.RISET)) continue
            s.naik = -1f
            s.zaman = z
            catat(Bunyi.ZAMAN, s.candi.x.toFloat(), s.candi.y.toFloat(), s.nomor)
        }
    }

    /** Unit dan bangunan mengikuti zaman kerajaannya; nyawanya bertambah sebesar kenaikan. */
    private fun samakanTingkat() {
        for (s in pihak) {
            for (w in s.unit) {
                val zaman = (if (w.asal >= 0) pihak[w.asal] else s).zaman.ordinal
                if (w.tingkat == zaman) continue
                val lama = w.nyawaPenuh
                w.tingkat = zaman
                w.nyawa += w.nyawaPenuh - lama
            }
            for (b in s.gedung) {
                val penuh = nyawaPenuh(b)
                if (b.runtuh || b.nyawaPenuh == penuh) continue
                b.nyawa = maxOf(1, b.nyawa + penuh - b.nyawaPenuh)
                b.nyawaPenuh = penuh
            }
        }
    }

    private val baruTerjadi = ArrayList<Kejadian>()
    /** Banyaknya kejadian yang sudah tampak lewat [kejadian] sesudah langkah terakhir. */
    private var sudahTerdengar = 0
    /** Kejadian pada [perbarui] terakhir, untuk suara. */
    val kejadian: List<Kejadian> get() = baruTerjadi

    internal fun catat(bunyi: Bunyi, x: Float, y: Float, pihak: Int, ke: Int = -1, sebab: Penolakan? = null) = catat(Kejadian(bunyi, x, y, pihak, ke = ke, sebab = sebab))

    internal fun catat(k: Kejadian) { baruTerjadi.add(k) }

    /** Catat bunyi kerja tiap kali [w] melewati satu [selang] waktu kerja. */
    internal fun ketukan(w: Warga, sebelum: Float, selang: Float, bunyi: Bunyi) {
        if ((w.lamaKerja / selang).toInt() > (sebelum / selang).toInt()) catat(bunyi, w.x, w.y, w.pihak)
    }

    private fun peringatkan(x: Float, y: Float) {
        if (diserang <= 0f) catat(Bunyi.DISERANG, x, y, sudut)
        diserang = DETIK_PERINGATAN
    }

    /** Cheat: semua biaya tidak memotong stok. */
    var sumberTakTerbatas: Boolean
        get() = saya.takTerbatas
        set(v) { saya.takTerbatas = v }
    /** Cheat: bangunan tanpa biaya. */
    var bangunGratis: Boolean
        get() = saya.bangunGratis
        set(v) { saya.bangunGratis = v }

    /** Persediaan yang boleh dipakai pihak [s]. */
    internal fun punya(s: Pihak, jenis: Sumber) = if (s.takTerbatas) STOK_CHEAT else s.stok[jenis.ordinal]

    internal fun gratis(s: Pihak) = s.bangunGratis

    internal fun bayar(s: Pihak, jenis: Sumber, n: Int) {
        if (!s.takTerbatas) s.stok[jenis.ordinal] -= n
    }

    /** Cheat: orang dan bangunan pihak [nomor] tidak bisa terluka. */
    internal fun kebal(nomor: Int) = pihak.getOrNull(nomor)?.nyala(Cheat.KEBAL) == true

    private val jam get() = waktu.mod(DETIK_SIANG + DETIK_MALAM)
    val malam get() = jam >= DETIK_SIANG
    /** Menjelang malam dan sepanjang malam: ternak dihalau pulang dan pajak tidak ditarik lagi. */
    internal val petang get() = jam >= DETIK_SIANG - DETIK_PETANG
    /** Langit mulai gelap: baru saat ini obor dibawa dan dinyalakan. */
    internal val saatObor get() = jam >= DETIK_SIANG - DETIK_OBOR
    internal val hari get() = (waktu / (DETIK_SIANG + DETIK_MALAM)).toInt()
    /** Paruh hari: genap siang, ganjil malam. */
    private val fase get() = hari * 2 + if (malam) 1 else 0

    /** Kegelapan 0 (siang) sampai 1 (malam), berubah perlahan menjelang pergantian. */
    val gelap: Float get() {
        val j = jam
        val akhir = DETIK_SIANG + DETIK_MALAM
        return when {
            j < DETIK_SIANG - DETIK_SENJA -> 0f
            j < DETIK_SIANG -> (j - (DETIK_SIANG - DETIK_SENJA)) / DETIK_SENJA
            j < akhir - DETIK_SENJA -> 1f
            else -> (akhir - j) / DETIK_SENJA
        }
    }

    /** Warga mulai meronda sekitar 15 detik sesudah malam. */
    private val waktuTidur get() = jam >= DETIK_SIANG + DETIK_SEBELUM_TIDUR

    val adaKegiatan get() = hasil == null && (
        pihak.any { it.komputer != null } || gugur.isNotEmpty() || terbang.isNotEmpty() || saya.tempa != null || saya.unit.any { it.pulih } ||
            // Ternak terus bergerak.
            saya.gedung.any { it.jenis.ternak != null && it.selesai && !it.runtuh && !it.kosong } ||
            saya.unit.any { it.berjalan || it.tugas != null || it.proyek != null || it.bertempur } ||
            kampung.any { it.pemegang >= 0 || it.perebut >= 0 || it.utusan.any { u -> u >= 0f } } ||
            pihak.any { s -> s !== saya && s.unit.any { it.berjalan || it.bertempur } } || saya.gedung.any { it.antrean > 0 })

    private val Warga.bertempur get() = incaran != null || incaranGedung != null

    /**
     * Angka kekuatan kerajaan [nomor] untuk ditampilkan: unit menurut sisa
     * nyawa dan daya serangnya tiap detik, bangunan yang sudah jadi menurut ketahanannya, dan zamannya.
     */
    fun kekuatan(nomor: Int): Int {
        val s = pihak[nomor]
        if (s.kalah) return 0
        return s.unit.sumOf { ((it.nyawa.coerceAtLeast(0) + it.daya / it.jedaSerang * 5) / 5).toInt() } +
            s.gedung.filter { it.selesai && !it.runtuh && !it.jenis.dinding }.sumOf { it.nyawaPenuh / 100 } +
            s.zaman.ordinal * 50
    }

    val kapasitas get() = saya.kapasitas
    val penduduknya get() = saya.penduduk

    val jumlahTerpilih get() = warga.count { it.terpilih }
    val adaYangBerjalan get() = warga.any { it.berjalan }

    /** Pilih hanya warga ini. */
    fun pilih(w: Warga) { warga.forEach { it.terpilih = it === w && !it.pegawai } }

    /** Pilih semua warga yang memenuhi syarat (mis. berada di dalam kotak pada layar). */
    fun pilihYang(syarat: (Warga) -> Boolean) { warga.forEach { it.terpilih = !it.pegawai && it.didalam == null && it.diKapal == null && syarat(it) } }

    fun pilihSemua() { warga.forEach { it.terpilih = !it.pegawai && it.didalam == null && it.diKapal == null } }

    fun batalPilih() { warga.forEach { it.terpilih = false } }

    /** Pilih semua warga di dalam kotak; urutan sudut bebas. */
    fun pilihKotak(x1: Float, y1: Float, x2: Float, y2: Float) {
        warga.forEach { it.terpilih = !it.pegawai && it.diKapal == null && it.x in minOf(x1, x2)..maxOf(x1, x2) && it.y in minOf(y1, y2)..maxOf(y1, y2) }
    }

    /** Bila pagar sedang ditingkatkan, fondasi penggantinya didahulukan. */
    fun bangunanDi(x: Int, y: Int): Bangunan? = saya.gedung.filter { !it.runtuh && it.menempati(x, y) }.minByOrNull { it.selesai }

    fun bangunanMusuhDi(x: Int, y: Int): Bangunan? =
        pihak.firstNotNullOfOrNull { s -> if (s === saya) null else s.gedung.firstOrNull { !it.runtuh && it.menempati(x, y) } }

    private fun Bangunan.menempati(tx: Int, ty: Int) = abs(tx - x) <= setengahX && abs(ty - y) <= setengahY

    internal val tanah = TanahKota(pihak)

    /**
     * Apakah [jenis] di (x, y) masih di kawasan kota pihak [nomor]: paling jauh [JARI_KAWASAN] petak
     * dari candi atau [JARI_LUAS] petak dari bangunannya yang lain, dan bukan tanah kerajaan lain.
     * Pagar, menara, dan dermaga boleh [LEBIH_PAGAR] petak di luarnya, supaya bisa mengelilingi bangunan yang
     * paling tepi.
     */
    fun diKawasan(jenis: JenisBangunan, x: Int, y: Int, nomor: Int = sudut) = tanah.muat(pihak[nomor], jenis, x, y)

    /** Bentuk kawasan untuk mendirikan [jenis]; berubah hanya bila [capKawasan] berubah. */
    fun kawasan(jenis: JenisBangunan) = tanah.bentuk(saya, jenis)
    val capKawasan get() = tanah.cap()

    /** null bila [jenis] boleh berdiri di (x, y); selain itu alasannya, tanpa menghitung biaya. [kecuali] seperti pada [bisaBangun]. */
    fun alasanLetak(jenis: JenisBangunan, x: Int, y: Int, kecuali: Bangunan? = null): String? =
        tanah.alasan(saya, jenis, x, y, kecuali) ?: when {
            bisaBangun(jenis, x, y, kecuali = kecuali) -> null
            kecuali != null && x == kecuali.x && y == kecuali.y -> dwi("Itu tempatnya yang sekarang", "That is where it stands now")
            jenis.pesisir -> dwi("Dermaga harus di air, menempel ke pantai", "A dock must be in the water, touching the shore")
            lapang(jenis, x, y, sudut, kecuali) && adaOrangTampak(jenis, x, y) -> dwi("Masih ada orang di situ, tunggu ia pergi", "Someone is still standing there, wait until the spot is clear")
            else -> dwi("Tidak bisa dibangun di sini", "Cannot be built here")
        }

    /**
     * Letak sah untuk [jenis] yang terdekat dengan (x, y), atau dengan candi bila di sekitar (x, y)
     * tidak ada; null bila kotanya sudah penuh.
     */
    fun letakTerdekat(jenis: JenisBangunan, x: Int, y: Int): Pair<Int, Int>? {
        val r = (JARI_KAWASAN + LEBIH_PAGAR).toInt()
        val geser = (-r..r).flatMap { dy -> (-r..r).map { dx -> dx to dy } }.sortedBy { (dx, dy) -> dx * dx + dy * dy }
        fun sekitar(px: Int, py: Int) = geser.firstOrNull { (dx, dy) -> bisaBangun(jenis, px + dx, py + dy) }?.let { (dx, dy) -> px + dx to py + dy }
        return sekitar(x, y) ?: sekitar(candi.x, candi.y)
    }

    /**
     * Petak tempat bangunan harus di kawasan kota [nomor] dan lapang: tanah datar, tanpa sumber,
     * unit, atau menempel bangunan lain. Pagar dan menara boleh menempel. [kecuali] = bangunan yang
     * hendak dipindahkan ke sini: tapak lamanya dianggap sudah kosong.
     */
    fun bisaBangun(jenis: JenisBangunan, x: Int, y: Int, nomor: Int = sudut, kecuali: Bangunan? = null): Boolean {
        if (!tanah.muat(pihak[nomor], jenis, x, y, kecuali) || !lapang(jenis, x, y, nomor, kecuali)) return false
        // Pagar, menara, dan dermaga boleh direncanakan di tempat orang lewat.
        if (jenis.longgar) return true
        val r = jenis.setengah
        sekitar(x + 0.5f, y + 0.5f, r + 1f) { w ->
            if (abs(floor(w.x).toInt() - x) <= r && abs(floor(w.y).toInt() - y) <= r) return false
        }
        return true
    }

    /** Seperti [bisaBangun], tanpa memeriksa batas kota dan orang yang sedang di sana. */
    private fun lapang(jenis: JenisBangunan, x: Int, y: Int, nomor: Int, kecuali: Bangunan?): Boolean {
        if (kecuali != null && x == kecuali.x && y == kecuali.y) return false
        if (peta.diAlun(x, y) || peta.diKampung(x, y)) return false
        if (jenis.pesisir) return pelayaran.bisaDermaga(x, y, nomor)
        if (jenis.pertahanan) return !peta.adaBangunan(x, y) && !peta.depanPintuPagar(x, y) && bisaDitimpa(x, y) &&
            peta.medan(x, y).let { it == Medan.DATARAN || it == Medan.PANTAI }
        val r = jenis.setengah
        for (dy in -r - 1..r + 1) for (dx in -r - 1..r + 1) {
            val tx = x + dx
            val ty = y + dy
            val tepi = abs(dx) > r || abs(dy) > r
            if (kecuali?.menempati(tx, ty) == true) continue
            if (peta.adaBangunan(tx, ty) && !(tepi && peta.adaPertahanan(tx, ty))) return false
            if (tepi) continue
            val m = peta.medan(tx, ty)
            if (m != Medan.DATARAN && m != Medan.PANTAI || !bisaDitimpa(tx, ty) || peta.diAlun(tx, ty) || peta.diKampung(tx, ty)) return false
        }
        // Pintu pagar harus menghadap petak yang bisa dilalui.
        return !jenis.berpagar || peta.bisaDilalui(x + r + 1, y) || kecuali?.menempati(x + r + 1, y) == true
    }

    /** Ada orang yang tampak bagi pemain di tapak [jenis]. */
    private fun adaOrangTampak(jenis: JenisBangunan, x: Int, y: Int) = pihak.any { s ->
        s.unit.any { !it.tidur && abs(floor(it.x).toInt() - x) <= jenis.setengah && abs(floor(it.y).toInt() - y) <= jenis.setengah && (s === saya || tampak(it)) }
    }

    /** Sumur boleh ditimpa bangunan. */
    private fun bisaDitimpa(x: Int, y: Int) = peta.bisaDilalui(x, y) || peta.adaSumur(x, y)

    /**
     * Seluruh tempat yang boleh dipilih pemain untuk [jenis]: petak yang bisa menjadi tengah bangunan, dan yang
     * tidak; [pindah] seperti pada [bisaBangun]. Dengan [pandangan] hanya petak yang tampak di layar yang dihitung,
     * jadi ringannya sama untuk kota kecil dan kota besar. Orang yang sedang berjalan tidak dihitung supaya
     * tandanya tidak berkedip di sepanjang jalannya, dan yang tidak tampak bagi pemain tidak dibocorkan.
     */
    fun lahanBangun(jenis: JenisBangunan, pindah: Bangunan? = null, pandangan: Pandangan? = null): LahanBangun {
        val r = jenis.setengah
        val p = pandangan ?: Pandangan(0..peta.lebar + peta.tinggi, -peta.tinggi..peta.lebar)
        val milik = tanah.petakan(
            saya, jenis,
            maxOf(0, (p.jumlah.first + p.selisih.first).floorDiv(2) - r), maxOf(0, (p.jumlah.first - p.selisih.last).floorDiv(2) - r),
            minOf(peta.lebar - 1, (p.jumlah.last + p.selisih.last).floorDiv(2) + r), minOf(peta.tinggi - 1, (p.jumlah.last - p.selisih.first).floorDiv(2) + r), pindah,
        ) ?: return LahanBangun.KOSONG
        val isi = ByteArray(milik.lebar * milik.tinggi)
        val daratan = if (jenis.dinding) pertahanan.daratanTukang(saya) else emptySet()
        for (i in isi.indices) {
            val x = milik.x + i % milik.lebar
            val y = milik.y + i / milik.lebar
            if (!p.memuat(x, y) || !milik.di(x, y)) continue
            // Bangunan selebar tiga petak: keempat sudutnya dan tepinya juga harus di tanah kota.
            val muat = r == 0 || (-r..r).all { dy -> (-r..r).all { dx -> milik.di(x + dx, y + dy) } }
            val bisa = muat && if (jenis.dinding) pertahanan.bisaRuas(saya, jenis, x, y, daratan) else lapang(jenis, x, y, sudut, pindah)
            isi[i] = if (bisa) LahanBangun.BISA else LahanBangun.TIDAK
        }
        if (!jenis.longgar) for (s in pihak) for (w in s.unit) {
            if (w.tidur || w.berjalan || s !== saya && !tampak(w)) continue
            val wx = floor(w.x).toInt() - milik.x
            val wy = floor(w.y).toInt() - milik.y
            for (y in maxOf(0, wy - r)..minOf(milik.tinggi - 1, wy + r)) for (x in maxOf(0, wx - r)..minOf(milik.lebar - 1, wx + r)) {
                val i = y * milik.lebar + x
                if (isi[i] == LahanBangun.BISA) isi[i] = LahanBangun.TIDAK
            }
        }
        return LahanBangun(milik.x, milik.y, milik.lebar, milik.tinggi, isi)
    }

    private fun alasanBiaya(s: Pihak, jenis: JenisBangunan): String? = when {
        s.zaman < jenis.zaman -> dwi("Perlu Zaman ${jenis.zaman.nama}", "Needs the ${jenis.zaman.nama} Age")
        jenis == JenisBangunan.ISTANA && s.gedung.any { it.jenis == jenis && !it.runtuh } -> dwi("Istana hanya boleh satu", "Only one palace is allowed")
        gratis(s) -> null
        punya(s, Sumber.KAYU) < jenis.kayu -> dwi("Kayu kurang (perlu ${jenis.kayu})", "Not enough wood (need ${jenis.kayu})")
        punya(s, Sumber.BATU) < jenis.batu -> dwi("Batu kurang (perlu ${jenis.batu})", "Not enough stone (need ${jenis.batu})")
        else -> null
    }

    /** null bila [jenis] bisa dibayar dan ada warga terpilih; selain itu alasannya. */
    fun alasanTidakBisaBangun(jenis: JenisBangunan): String? =
        if (saya.unit.none { it.terpilih && !it.prajurit }) dwi("Pilih warga dulu", "Select a villager first") else alasanBiaya(saya, jenis)

    /** Letakkan fondasi dan kirim warga terpilih membangunnya. */
    fun bangun(jenis: JenisBangunan, x: Int, y: Int): Bangunan? =
        if (alasanTidakBisaBangun(jenis) != null) null
        else suruhBangun(saya, jenis, x, y, saya.unit.filter { it.terpilih })

    internal fun suruhBangun(s: Pihak, jenis: JenisBangunan, x: Int, y: Int, regu: List<Warga>): Bangunan? {
        if (jenis == JenisBangunan.CANDI || jenis.dinding || alasanBiaya(s, jenis) != null || !bisaBangun(jenis, x, y, s.nomor)) return null
        if (!gratis(s)) {
            bayar(s, Sumber.KAYU, jenis.kayu)
            bayar(s, Sumber.BATU, jenis.batu)
        }
        val b = Bangunan(jenis, x, y, s.nomor).also { it.kemajuan = 0f }
        dirikan(b)
        alihkanJalur()
        suruhLanjutkan(regu, b)
        return b
    }

    internal fun dirikan(b: Bangunan) {
        daftarkan(b)
        tempati(b)
        // Fondasi pagar dan menara masih bisa dilewati.
        if (!b.jenis.pertahanan || b.selesai) daratanBerubah(b)
    }

    /** Petak [b] tertutup, dipagari, atau terbuka lagi. */
    internal fun daratanBerubah(b: Bangunan) {
        daratan.ubah(b.x - b.setengahX, b.y - b.setengahY, b.x + b.setengahX, b.y + b.setengahY)
        if (b.jenis.pesisir) perairan.ubah(b.x - b.setengahX, b.y - b.setengahY, b.x + b.setengahX, b.y + b.setengahY)
    }

    /** Rencana pagar atau benteng dari titik ke titik, untuk ditampilkan sebelum disetujui. */
    fun rencanaPagar(jenis: JenisBangunan, x0: Int, y0: Int, x1: Int, y1: Int) = pertahanan.rencana(saya, jenis, x0, y0, x1, y1)

    fun alasanTidakBisaPagar(r: RencanaPagar): String? =
        if (saya.unit.none { it.terpilih && !it.prajurit }) dwi("Pilih warga dulu", "Select a villager first") else pertahanan.alasan(saya, r)

    fun bangunPagar(r: RencanaPagar): Boolean =
        alasanTidakBisaPagar(r) == null && pertahanan.bangun(saya, r, saya.unit.filter { it.terpilih })

    /** Pagar atau benteng pihak [s] dari titik ke titik, dikerjakan [regu]. */
    internal fun suruhPagar(s: Pihak, jenis: JenisBangunan, x0: Int, y0: Int, x1: Int, y1: Int, regu: List<Warga>) =
        jenis.dinding && pertahanan.bangun(s, pertahanan.rencana(s, jenis, x0, y0, x1, y1), regu)

    /** null bila ruas pagar [b] bisa dijadikan gerbang; selain itu alasannya. */
    fun alasanTidakBisaGerbang(b: Bangunan): String? =
        if (b.pihak != sudut) dwi("Bukan ruas pagar", "Not a wall segment") else alasanTidakBisaGerbang(saya, b)

    private fun alasanTidakBisaGerbang(s: Pihak, b: Bangunan): String? {
        val g = b.jenis.versiGerbang
        return when {
            b.pihak != s.nomor || b.runtuh || !b.selesai || !b.jenis.dinding || b.jenis.gerbang -> dwi("Bukan ruas pagar", "Not a wall segment")
            gratis(s) -> null
            punya(s, Sumber.KAYU) < g.kayu - b.jenis.kayu -> dwi("Kayu kurang (perlu ${g.kayu - b.jenis.kayu})", "Not enough wood (need ${g.kayu - b.jenis.kayu})")
            punya(s, Sumber.BATU) < g.batu - b.jenis.batu -> dwi("Batu kurang (perlu ${g.batu - b.jenis.batu})", "Not enough stone (need ${g.batu - b.jenis.batu})")
            else -> null
        }
    }

    /** Ubah satu ruas pagar menjadi gerbang, langsung jadi. Mengembalikan gerbangnya. */
    fun jadikanGerbang(b: Bangunan): Bangunan? = if (b.pihak != sudut) null else suruhGerbang(saya, b)

    internal fun suruhGerbang(s: Pihak, b: Bangunan): Bangunan? {
        if (alasanTidakBisaGerbang(s, b) != null) return null
        val g = Bangunan(b.jenis.versiGerbang, b.x, b.y, b.pihak)
        if (!gratis(s)) {
            bayar(s, Sumber.KAYU, g.jenis.kayu - b.jenis.kayu)
            bayar(s, Sumber.BATU, g.jenis.batu - b.jenis.batu)
        }
        daftarkan(g)
        g.nyawa = maxOf(1, g.nyawaPenuh * b.nyawa / b.nyawaPenuh)
        gantikan(b)
        jadikan(g)
        catat(Bunyi.BANGUNAN_SELESAI, g.x.toFloat(), g.y.toFloat(), g.pihak)
        return g
    }

    /** Bangunan sendiri selain pusat kota dibongkar; separuh bahannya kembali (semuanya bila belum dikerjakan). */
    fun bongkar(b: Bangunan): Boolean = b.pihak == sudut && suruhBongkar(saya, b)

    internal fun suruhBongkar(s: Pihak, b: Bangunan): Boolean {
        if (b.pihak != s.nomor || b.runtuh || b.jenis == JenisBangunan.CANDI) return false
        // Yang masih menunggu dilatih di sini dikembalikan biayanya.
        for (l in b.daftarLatih) for ((jenis, n) in biayaLatih(l, s.nomor)) bayar(s, jenis, -n)
        val (kayu, batu) = hasilBongkar(b)
        s.stok[Sumber.KAYU.ordinal] += kayu
        s.stok[Sumber.BATU.ordinal] += batu
        b.nyawa = 0
        if (!b.jenis.pertahanan) {
            runtuhkan(b)
            return true
        }
        catat(Bunyi.BANGUN, b.x.toFloat(), b.y.toFloat(), b.pihak)
        singkirkan(b)
        // Tidak meninggalkan puing.
        s.gedung.remove(b)
        return true
    }

    /** Pagar lama hilang tanpa suara karena penggantinya sudah jadi. */
    private fun gantikan(b: Bangunan) {
        b.nyawa = 0
        pertahanan.kosongkan(b)
        pihak[b.pihak].gedung.remove(b)
    }

    /** Pagar, gerbang, atau menara selesai: petaknya tertutup, kecuali gerbang bagi pemiliknya. */
    private fun jadikan(b: Bangunan) {
        pertahanan.sepetak(b)?.let(::gantikan)
        // Tidak ada pohon yang tumbuh menembus pagar.
        val t = b.y * peta.lebar + b.x
        if (peta.medan(b.x, b.y) == Medan.HUTAN) peta.tebang(t)
        peta.bersihkan(t)
        tempati(b)
        daratanBerubah(b)
        alihkanJalur()
    }

    /** Petak bekas [b] terbuka lagi; fondasi pengganti yang masih ada tetap menempatinya. */
    internal fun singkirkan(b: Bangunan) {
        pertahanan.kosongkan(b)
        if (b.jenis == JenisBangunan.RUMAH) keluarDariRumah(b)
        peta.lepas(b.x, b.y, b.setengahX, b.setengahY)
        if (b.jenis.pertahanan) pertahanan.sepetak(b)?.let(::tempati)
        daratanBerubah(b)
    }

    /** Rumah roboh atau dipindahkan: yang tidur di dalamnya keluar hidup-hidup, lalu mencari tempat lain. */
    private fun keluarDariRumah(b: Bangunan) {
        val t = kota.pintu(b) ?: return
        val x = t % peta.lebar + 0.5f
        val y = t / peta.lebar + 0.5f
        for (w in pihak[b.pihak].unit) if (w.lelap && !w.pegawai && hypot(w.x - x, w.y - y) < 1.5f) {
            w.lelap = false
            w.pulangTidur = false
            w.meronda = false
            w.singgahan.clear()
        }
        kota.bangunkan(b, x, y)
    }

    /** Suruh unit terpilih mengisi menara [b], atau datu berlindung di bangunan pusatnya. Mengembalikan jumlah yang berangkat. */
    fun isiMenara(b: Bangunan): Int = if (b.pihak != sudut) 0 else suruhIsi(saya.unit.filter { it.terpilih }, b)

    internal fun suruhIsi(calon: List<Warga>, b: Bangunan): Int {
        val pusat = b.jenis == JenisBangunan.CANDI
        if (b.jenis != JenisBangunan.MENARA && !pusat || !b.selesai || b.runtuh) return 0
        val muat = b.jenis.tampung - b.orangDalam.size - pihak[b.pihak].unit.count { it.masukKe === b }
        val regu = calon.filter { it.pihak == b.pihak && it.asal < 0 && it.jenis.muatMenara && (!pusat || it.jenis == JenisUnit.DATU) && it.diKapal == null && it.didalam !== b }
            .sortedBy { hypot(it.x - b.x, it.y - b.y) }.sortedByDescending { it.jenis.jarakJauh }.take(maxOf(0, muat))
        for (w in regu) {
            w.berhenti()
            w.jalur.clear()
            w.masukKe = b
        }
        return regu.size
    }

    /** Semua yang mengisi menara [b] keluar; dari bangunan pusat hanya datunya, sebab yang lain menunggu kentongan. */
    fun kosongkanMenara(b: Bangunan) {
        if (b.jenis == JenisBangunan.CANDI) b.orangDalam.firstOrNull { it.jenis == JenisUnit.DATU }?.let(pertahanan::keluar)
        else pertahanan.kosongkan(b)
    }

    /** Jarak panah menara [b] sekarang, atau menara kosong, dalam petak. */
    fun jangkauanMenara(b: Bangunan? = null) = pertahanan.jangkauan(b, b?.pihak ?: sudut)

    val berlindung get() = saya.berlindung

    /** Pukul kentongan: warga, perempuan, dan anak berlindung; sekali lagi semuanya kembali. */
    fun kentongan() {
        if (hasil == null) kentongan(saya, !saya.berlindung)
    }

    internal fun kentongan(s: Pihak, nyala: Boolean) {
        if (s.berlindung == nyala) return
        pertahanan.kentongan(s, nyala)
        catat(if (nyala) Bunyi.KENTONGAN else Bunyi.KENTONGAN_AMAN, s.candi.x.toFloat(), s.candi.y.toFloat(), s.nomor)
    }

    /** Gerbang tampak terbuka selagi ada orang sendiri yang lewat. */
    fun gerbangTerbuka(b: Bangunan): Boolean {
        fun dekat(x: Float, y: Float) = abs(x - b.x - 0.5f) < 1.2f && abs(y - b.y - 0.5f) < 1.2f
        return pihak.any { s -> !bermusuhan(s.nomor, b.pihak) && s.unit.any { !it.tidur && dekat(it.x, it.y) } } ||
            insan.any { it.pihak == b.pihak && !it.tidur && dekat(it.x, it.y) }
    }

    internal fun hentikan(w: Warga) {
        w.jalur.clear()
        w.lepasIncaran()
        w.tujuanSergap = -1
        w.meronda = false
        w.pulangTidur = false
        w.singgahan.clear()
        w.bekerja = false
        w.membangun = false
        w.lamaTaruh = 0f
    }

    internal fun tanpaTugas(w: Warga) = diam(w)

    /** Bisakah [w] berjalan sampai ke petak (x, y). */
    internal fun bisaKe(w: Warga, x: Int, y: Int) =
        peta.bisaDilalui(x, y, w.pihak) && pencari[w.pihak].nomorDaratan(y * peta.lebar + x) == daratan(w)

    internal fun tempati(b: Bangunan) {
        if (b.jenis.pertahanan) {
            // Selama pagar lamanya masih berdiri, fondasi penggantinya tidak membuka apa pun.
            if (!b.selesai && pertahanan.sepetak(b)?.selesai == true) return
            peta.pasangPertahanan(b.x, b.y, b.selesai && !b.jenis.gerbang, if (!b.jenis.gerbang) 0 else if (b.selesai) b.pihak + 1 else -1)
            return
        }
        if (b.jenis.panen > 0f) {
            peta.tandaiLahan(b.x, b.y, b.jenis.setengah, b.jenis.setengah)
            if (b.jenis.berpagar) {
                peta.sisakanPintu(b.x, b.y, b.jenis.setengah)
                // Selama masih dibangun pagarnya belum ada.
                if (b.selesai) peta.pagari(b.x, b.y, b.jenis.setengah, b.jenis.setengah)
            }
        } else if (b.jenis == JenisBangunan.PASAR) peta.tandaiLahan(b.x, b.y, b.setengahX, b.setengahY) // bisa dimasuki
        else peta.tutup(b.x, b.y, b.setengahX, b.setengahY)
    }

    /** Jalur yang kini terhalang bangunan baru dicari ulang. */
    internal fun alihkanJalur() {
        for (s in pihak) for (w in s.unit) {
            if (w.jalur.isEmpty()) continue
            if (w.jenis.laut) { alihkanKapal(w); continue }
            var lx = floor(w.x).toInt()
            var ly = floor(w.y).toInt()
            val aman = w.jalur.all { (x, y) ->
                val boleh = peta.bisaDilalui(x.toInt(), y.toInt(), w.pihak) && peta.tembusPagar(lx, ly, x.toInt(), y.toInt())
                lx = x.toInt(); ly = y.toInt()
                boleh
            }
            if (aman) continue
            if (daratan(w) < 0) { w.jalur.clear(); continue } // keluar dulu, lihat maju()
            val (x, y) = w.jalur.last()
            val t = pencari[w.pihak].tujuanSekitar(x.toInt(), y.toInt(), daratan(w), 1).firstOrNull()
            if (t == null) w.jalur.clear() else tuju(w, t)
        }
    }

    /** Ada dermaga baru di haluan kapal [w]: cari jalan lain. */
    private fun alihkanKapal(w: Warga) {
        var tadi = petak(w)
        val aman = w.jalur.all { (x, y) ->
            val t = y.toInt() * peta.lebar + x.toInt()
            val boleh = perairan.nomorDaratan(t) >= 0 && (abs(t % peta.lebar - tadi % peta.lebar) <= 1 && abs(t / peta.lebar - tadi / peta.lebar) <= 1 || perairan.lurus(tadi, t))
            tadi = t
            boleh
        }
        if (aman) return
        val (x, y) = w.jalur.last()
        val t = if (daratan(w) < 0) null else perairan.tujuanSekitar(x.toInt(), y.toInt(), daratan(w), 1).firstOrNull()
        if (t == null) w.jalur.clear() else tuju(w, t)
    }

    /** Suruh warga terpilih (bukan prajurit) mendirikan atau memperbaiki [b]. */
    fun lanjutkanBangun(b: Bangunan): Int =
        if (b.pihak != sudut) 0 else suruhLanjutkan(saya.unit.filter { it.terpilih }, b)

    internal fun suruhLanjutkan(regu: List<Warga>, b: Bangunan): Int {
        if (b.runtuh || b.selesai && !b.rusak) return 0
        // Sebentar lagi berdiri sendiri; hanya ladang yang tetap perlu penggarap.
        if (!b.selesai && b.jenis.panen <= 0f && pihak[b.pihak].nyala(Cheat.BANGUN)) return 0
        var berangkat = 0
        var tukang = pihak[b.pihak].unit.count { it.proyek === b }
        for (w in regu) if (!w.prajurit) {
            // Perbaikan dibatasi supaya gempuran beberapa prajurit tetap bisa merobohkan.
            if (b.rusak && w.proyek !== b && tukang++ >= TUKANG_PERBAIKAN) break
            w.berhenti()
            w.proyek = b
            w.jalur.clear()
            val t = tempatBerdiri(w, b.x, b.y, b.setengahX, b.setengahY)
            if (t == null) batalMembangun(w) else { tuju(w, t); berangkat++ }
        }
        return berangkat
    }

    private fun Warga.bangunkan() {
        lelap = false
        mengobrol = false
        meronda = false
        pulangTidur = false
        singgahan.clear()
        if (malam) begadang = hari
    }

    private fun Warga.berhenti() {
        memeriksa = null
        baru = false
        berburu = false
        alasanDiam = AlasanDiam.SUDAH_SAMPAI
        lamaNganggur = 0f
        sudahDikabari = false
        usaiBangun = false
        bangunkan()
        urusPintu = null
        tugas = null
        proyek = null
        ladang = null
        bersihkan = -1
        bekerja = false
        membangun = false
        lamaTaruh = 0f
        tujuanSergap = -1
        masukKe = null
        lindung = false
        if (jenis.dagang) niaga = Niaga.ISTIRAHAT
        naikKe = null
        mendarat = -1
        // Kapalnya mendapat perintah lain: yang hendak naik tidak menunggu lagi.
        if (jenis.muat > 0) for (o in this@Permainan.pihak[pihak].unit) if (o.naikKe === this) { o.naikKe = null; o.jalur.clear() }
        pertahanan.keluar(this)
        lepasIncaran()
    }

    /** Lupakan semua perintah sebelumnya. */
    internal fun batalkan(w: Warga) = w.berhenti()

    /**
     * Suruh seorang warga pergi ke pintu kandang [b] lalu membukanya (atau menutupnya bila
     * sedang terbuka). Didahulukan penggarap kandang itu, lalu yang menganggur, lalu yang terdekat.
     */
    fun suruhPintu(b: Bangunan): Boolean {
        val k = b.kawanan ?: return false
        if (b.runtuh) return false
        if (!kirimKePintu(b, k, false)) return false
        k.fasePerintah = fase
        return true
    }


    /** [otomatis] = pergantian hari; tidak mengganggu warga yang sedang disuruh berjalan. */
    private fun kirimKePintu(b: Bangunan, k: Kawanan, otomatis: Boolean): Boolean {
        val tujuan = b.y * peta.lebar + b.x + b.setengahX + 1
        val daratan = pencari[b.pihak].nomorDaratan(tujuan)
        val regu = pihak[b.pihak].unit
        val calon = regu
            .filter { !it.prajurit && !it.pegawai && it.proyek == null && !it.bertempur &&
                (!otomatis || !it.tidur && it.urusPintu == null && !(it.tugas == null && it.berjalan && !it.meronda)) && daratan(it) == daratan }
            .sortedWith(
                compareBy<Warga>({ it.baru }, { if (it.ladang === b) 0 else if (it.tugas == null) 1 else 2 })
                    .thenBy { hypot(it.x - b.x, it.y - b.y) },
            )
        val w = regu.firstOrNull { it.urusPintu === b } ?: calon.firstOrNull() ?: return false
        if (!otomatis) w.bangunkan()
        // Peronda yang dipanggil menggiring meletakkan obornya dulu.
        w.meronda = false
        w.pulangTidur = false
        w.singgahan.clear()
        w.baru = false
        w.urusPintu = b
        w.inginBuka = k.pintu != Pintu.TERBUKA
        w.bekerja = false
        w.membangun = false
        // Membuka: ke pintu dulu. Memasukkan ternak: langsung ke hewannya.
        if (w.inginBuka || k.semuaDiDalam) tuju(w, tujuan) else w.jalur.clear()
        return true
    }

    /** Di depan pintu: membukanya. Untuk menutup: menggiring semua hewan masuk dulu. */
    private fun urusPintuKandang(w: Warga) {
        val b = w.urusPintu!!
        val k = b.kawanan
        if (k == null || b.runtuh) {
            w.urusPintu = null
            return
        }
        w.bekerja = false
        w.membangun = false
        val diPintu = hypot(w.x - (b.x + b.setengahX + 1.5f), w.y - (b.y + 0.5f)) <= 1.2f
        if (w.inginBuka) {
            w.arah = arahKe(b.x + 0.5f - w.x, b.y + 0.5f - w.y)
            if (diPintu) k.buka()
            w.urusPintu = null
            return
        }
        k.tutup()
        if (!k.semuaDiDalam) return giringTernak(w, b, k)
        if (!diPintu) {
            tuju(w, b.y * peta.lebar + b.x + b.setengahX + 1)
            if (w.jalur.isEmpty()) w.urusPintu = null
            return
        }
        w.arah = arahKe(b.x + 0.5f - w.x, b.y + 0.5f - w.y)
        if (k.pintu == Pintu.TERTUTUP || k.rapatkan()) w.urusPintu = null
    }

    /** Datangi seekor hewan di luar, suruh pulang, lalu ikuti di belakangnya sampai masuk. */
    private fun giringTernak(w: Warga, b: Bangunan, k: Kawanan) {
        val cx = b.x + 0.5f
        val cy = b.y + 0.5f
        val digiring = k.ekor.firstOrNull { it.diLuar && it.pulang }
        val h = digiring ?: k.ekor.filter { it.diLuar }.minByOrNull { hypot(cx + it.dx - w.x, cy + it.dy - w.y) } ?: return
        val hx = cx + h.dx
        val hy = cy + h.dy
        w.arah = arahKe(hx - w.x, hy - w.y)
        if (digiring == null) {
            if (hypot(hx - w.x, hy - w.y) <= JARAK_GIRING || !dekati(w, b, hx, hy)) k.giring(h)
            return
        }
        // Di belakang hewan: di sisi yang menjauhi kandang.
        val jauh = hypot(h.dx, h.dy).coerceAtLeast(0.1f)
        val bx = hx + h.dx / jauh * 0.9f
        val by = hy + h.dy / jauh * 0.9f
        if (hypot(bx - w.x, by - w.y) > 0.8f) dekati(w, b, bx, by)
    }

    /** Berjalan ke petak di luar kandang [b] yang paling dekat dengan (x, y). false bila sudah sedekat mungkin. */
    internal fun dekati(w: Warga, b: Bangunan, x: Float, y: Float): Boolean {
        val nomor = daratan(w)
        var terbaik = petak(w)
        var nilai = hypot(x - w.x, y - w.y)
        for (dy in -1..1) for (dx in -1..1) {
            val tx = floor(x).toInt() + dx
            val ty = floor(y).toInt() + dy
            if (!peta.bisaDilalui(tx, ty) || abs(tx - b.x) <= b.setengahX && abs(ty - b.y) <= b.setengahY) continue
            val t = ty * peta.lebar + tx
            val n = hypot(tx + 0.5f - x, ty + 0.5f - y)
            if (n < nilai && pencari[w.pihak].nomorDaratan(t) == nomor) { nilai = n; terbaik = t }
        }
        if (terbaik == petak(w)) return false
        tuju(w, terbaik)
        return w.jalur.isNotEmpty()
    }

    /**
     * Warga yang keluar dari kandang kadang meninggalkan pintunya terbuka, kadang menutupnya.
     * Ia tidak menunggu hewan yang masih di luar. Malam hari pintu selalu dirapatkan bila bisa.
     */
    private fun lewatPintu(w: Warga, dari: Int) {
        if (w.prajurit || w.urusPintu != null || dari == petak(w)) return
        val b = pihak[w.pihak].gedung.firstOrNull {
            it.kawanan != null && !it.runtuh &&
                abs(dari % peta.lebar - it.x) <= it.setengahX && abs(dari / peta.lebar - it.y) <= it.setengahY &&
                !diDalam(w, it)
        } ?: return
        val k = b.kawanan!!
        if (!malam && acakPintu.nextInt(4) > 0) k.buka() else k.rapatkan()
    }

    /**
     * Pagi: pintu dibuka bila belum ada yang membukanya hari itu. Malam: seorang warga datang
     * menggiring hewan masuk. Hanya sekali tiap paruh hari, supaya perintah pemain tidak dibatalkan.
     */
    private fun jagaKandang(b: Bangunan, k: Kawanan, detik: Float) {
        k.tunda -= detik
        if (!malam && k.pintu != Pintu.TERTUTUP) k.hariBuka = hari
        val perlu = if (malam) k.pintu != Pintu.TERTUTUP else k.pintu == Pintu.TERTUTUP && k.hariBuka != hari
        // Perintah pemain dihormati sampai paruh hari berikutnya; lawan boleh disuruh ulang.
        val sudah = pihak[b.pihak].manusia && k.fasePerintah == fase
        if (!perlu || k.tunda > 0f || sudah || pihak[b.pihak].unit.any { it.urusPintu === b }) return
        k.tunda = 3f
        if (kirimKePintu(b, k, true)) k.fasePerintah = fase
    }

    /**
     * Pintu kandang tampak terbuka bila memang dibuka, atau pada siang hari saat penggembalanya
     * (warga yang menggarap atau mengurus pintu kandang itu) sedang lewat. Malam hari tetap
     * tertutup walau dimasuki warga. Kebun (tanpa hewan) terbuka siang hari.
     */
    fun pintuTampak(b: Bangunan): Boolean {
        if (b.jenis.ternak == null) return !malam
        if (b.kawanan?.pintu.let { it != null && it != Pintu.TERTUTUP }) return true
        if (malam) return false
        val x = b.x + 0.5f + PINTU_GAMBAR
        val y = b.y + 0.5f
        return pihak[b.pihak].unit.any {
            (it.ladang === b || it.urusPintu === b) && abs(it.x - x) < 0.8f && abs(it.y - y) < 0.6f
        }
    }

    private fun majukanKawanan(detik: Float) {
        for (s in pihak) for (b in s.gedung) {
            val jenis = b.jenis.ternak ?: continue
            if (!b.selesai || b.runtuh || b.kosong) { b.kawanan = null; continue }
            val k = b.kawanan ?: Kawanan(jenis, b.x * 31 + b.y).also { b.kawanan = it }
            // Yang hendak menutup disuruh pergi sebelum selesai: pintunya tertinggal terbuka.
            if (k.pintu == Pintu.PULANG && s.unit.none { it.urusPintu === b }) k.buka()
            jagaKandang(b, k, detik)
            k.malam = malam
            k.ditunggu = s.unit.any { it.urusPintu === b && !it.inginBuka }
            k.perbarui(detik) { x0, y0, x1, y1 -> bebasTernak(b, x0, y0, x1, y1) }
        }
    }

    /** Hewan lepas tidak menembus air, gunung, bangunan, atau pagar mana pun. */
    private fun bebasTernak(b: Bangunan, x0: Float, y0: Float, x1: Float, y1: Float): Boolean {
        var lx = floor(b.x + 0.5f + x0).toInt()
        var ly = floor(b.y + 0.5f + y0).toInt()
        val n = (hypot(x1 - x0, y1 - y0) * 4).toInt() + 1
        for (i in 1..n) {
            val px = floor(b.x + 0.5f + x0 + (x1 - x0) * i / n).toInt()
            val py = floor(b.y + 0.5f + y0 + (y1 - y0) * i / n).toInt()
            // Hewan yang petaknya baru dipagari masih boleh keluar.
            if (px == lx && py == ly && peta.adaPertahanan(px, py)) continue
            if (abs(px - b.x) <= b.setengahX && abs(py - b.y) <= b.setengahY) return false
            if (!peta.bisaDilalui(px, py) || !peta.tembusPagar(lx, ly, px, py)) return false
            lx = px; ly = py
        }
        return true
    }

    /** Suruh warga terpilih menggarap [b]. Mengembalikan jumlah yang berangkat. */
    fun garap(b: Bangunan): Int {
        if (b.pihak != sudut) return 0
        return suruhGarap(saya.unit.filter { it.terpilih }, b)
    }

    internal fun suruhGarap(regu: List<Warga>, b: Bangunan): Int {
        if (!b.selesai || b.runtuh || b.jenis.panen <= 0f) return 0
        var berangkat = 0
        for (w in regu) if (!w.prajurit) {
            w.berhenti()
            w.jalur.clear()
            if (mulaiGarap(w, b)) berangkat++
        }
        return berangkat
    }

    private fun mulaiGarap(w: Warga, b: Bangunan): Boolean {
        w.ladang = b
        w.tugas = Sumber.MAKANAN
        w.mengantar = false
        w.usaiBangun = false
        ingat(w, Sumber.MAKANAN, b.y * peta.lebar + b.x)
        if (setorDulu(w)) return true
        if (w.muatan >= MUATAN_MAKS) antar(w) else keLadang(w, b)
        return w.tugas != null
    }

    /** Ingat pekerjaan [w] sekarang, supaya ia bisa kembali ke sana sesudah disuruh membangun. */
    private fun ingat(w: Warga, jenis: Sumber, petak: Int) {
        w.kerjaLama = jenis
        w.petakLama = petak
        w.ladangLama = w.ladang
        w.buruLama = w.berburu
    }

    /**
     * Muatan yang jenisnya lain dari tugas barunya disetor dulu, lalu ia meneruskan tugasnya. false bila tidak
     * ada yang perlu disetor; bila tempat menyetornya tidak terjangkau, muatannya ditinggalkan.
     */
    private fun setorDulu(w: Warga): Boolean {
        val tugas = w.tugas
        if (w.muatan == 0 || w.jenisMuatan == tugas) return false
        antar(w)
        if (w.tugas != null) return true
        w.tugas = tugas
        w.mengantar = false
        w.muatan = 0
        w.jenisMuatan = null
        return false
    }

    private fun keLadang(w: Warga, b: Bangunan) = tuju(w, petakGarapan(w, b))

    /** Petak di dalam ladang: yang belum dipakai penggarap lain, terdekat dulu. */
    private fun petakGarapan(w: Warga, b: Bangunan): Int {
        val dipakai = pihak[w.pihak].unit.filter { it !== w && it.ladang === b }.map { o ->
            val t = o.jalur.lastOrNull()
            if (t == null) petak(o) else t.second.toInt() * peta.lebar + t.first.toInt()
        }
        var terbaik = b.y * peta.lebar + b.x
        var nilai = Float.MAX_VALUE
        for (dy in -b.setengahY..b.setengahY) for (dx in -b.setengahX..b.setengahX) {
            // Sudut belakang kandang ditempati teduhan.
            if (b.jenis.ternak != null && dx < 0 && dy < 0) continue
            val t = (b.y + dy) * peta.lebar + b.x + dx
            val jarak = hypot(b.x + dx + 0.5f - w.x, b.y + dy + 0.5f - w.y) + dipakai.count { it == t } * 100f
            if (jarak < nilai) { nilai = jarak; terbaik = t }
        }
        return terbaik
    }

    private fun diDalam(w: Warga, b: Bangunan) =
        abs(floor(w.x).toInt() - b.x) <= b.setengahX && abs(floor(w.y).toInt() - b.y) <= b.setengahY

    private fun Warga.lepasIncaran() {
        incaran = null
        incaranGedung = null
        incaranAsal = null
        menyerang = false
        lamaSerang = 0f
        petakKejar = -1
        tunda = 0f
        sergapX = Float.NaN
    }

    /** Suruh warga terpilih menyerang unit lawan. Mengembalikan jumlah yang berangkat. */
    fun serang(sasaran: Warga): Int =
        if (!bermusuhan(sasaran.pihak, sudut) || sasaran.tidur) 0 else suruhSerang(saya.unit.filter { it.terpilih }, sasaran, null)

    /** Suruh warga terpilih menyerang bangunan lawan. */
    fun serang(sasaran: Bangunan): Int =
        if (!bermusuhan(sasaran.pihak, sudut) || sasaran.runtuh) 0
        else suruhSerang(saya.unit.filter { it.terpilih }, null, sasaran)

    /** Apakah [w] bisa berjalan sampai ke samping [b]. */
    internal fun bisaDidatangi(w: Warga, b: Bangunan) =
        bersebelahan(w, b) || tempatBerdiri(w, b.x, b.y, b.setengahX, b.setengahY) != null

    /** [w] bisa disuruh menyerang [o]; dukun menyihirnya, tabib membebaskannya, telik sandi tidak bisa apa-apa. */
    internal fun bisaDisuruh(w: Warga, o: Warga) = when {
        w.jenis == JenisUnit.DUKUN || w.jenis == JenisUnit.ANJING -> bisaMelawan(w, o)
        w.jenis == JenisUnit.TABIB -> pengobatan.bisaMembebaskan(w, o)
        else -> w.jenis.daya > 0 && (w.jenis.laut == o.jenis.laut || bisaMelawan(w, o))
    }

    /** [w] bisa disuruh menyerang [b], atau menyusup ke dalamnya bila ia telik sandi. */
    internal fun bisaDisuruh(w: Warga, b: Bangunan) = when {
        w.jenis == JenisUnit.TELIK_SANDI -> sandi.bisaMasuk(w, b)
        w.jenis.khusus || w.jenis.daya == 0 -> false
        else -> !w.jenis.laut || bisaDiserbu(w, b)
    }

    internal fun suruhSerang(calon: List<Warga>, unit: Warga?, gedung: Bangunan?): Int {
        // Prajurit yang mencurigakan didatangi dulu; penyamarannya terbongkar begitu diperiksa dari dekat.
        if (unit != null && calon.isNotEmpty() && unit.tersamar(calon[0].pihak) && !sandi.periksa(calon, unit))
            return calon.filter { it.tempur && !it.jenis.laut }.let { regu ->
                berangkatkan(regu, floor(unit.x).toInt(), floor(unit.y).toInt()).also { for (w in regu) w.memeriksa = unit }
            }
        val regu = calon.filter { if (unit != null) bisaDisuruh(it, unit) else bisaDisuruh(it, gedung!!) }
        // Anjing dan dukun tidak bisa merusak bangunan: mereka hanya mengiringi pasukannya ke sana.
        if (gedung != null && regu.any { it.jenis != JenisUnit.TELIK_SANDI })
            calon.filter { it.jenis == JenisUnit.ANJING || it.jenis == JenisUnit.DUKUN }.let { if (it.isNotEmpty()) berangkatkan(it, gedung.x, gedung.y) }
        // Tabib tidak menyerang: ia membebaskan orangnya yang dikendalikan, atau berjalan di belakang pasukannya.
        val (tabib, penyerang) = regu.partition { it.jenis == JenisUnit.TABIB }
        if (unit != null) for (w in tabib) pengobatan.datangi(w, unit)
        if (penyerang.any { it.tempur }) calon.filter { it.jenis == JenisUnit.TABIB && it !in tabib }.let { pengobatan.iringi(it, unit?.x ?: gedung!!.x + 0.5f, unit?.y ?: gedung!!.y + 0.5f) }
        for (w in penyerang) {
            w.berhenti()
            w.jalur.clear()
            w.incaran = unit
            w.incaranGedung = gedung
            if (w.jenis == JenisUnit.ANJING && unit != null) { w.posX = unit.x; w.posY = unit.y }
            if (w.melempar) {
                w.berburu = true
                w.tugas = Sumber.MAKANAN
                w.sasaran = petak(w)
                // Muatan lain disetor sesudah buruannya dapat, sebelum mengambil dagingnya.
                ingat(w, Sumber.MAKANAN, w.sasaran)
            }
        }
        return regu.size
    }

    /** Semua yang bisa dilatih di [b]; satuan khas kerajaannya paling belakang. */
    fun latihan(b: Bangunan): List<Latihan> = b.latihan + Latihan.semuaKhas(pihak[b.pihak].kerajaan.kode).filter { it.tempat == b.jenis }

    /** null bila [b] bisa melatih satu lagi [l]; selain itu alasannya. */
    fun alasanTidakBisaLatih(b: Bangunan, l: Latihan? = b.latihan.firstOrNull()): String? {
        val s = pihak[b.pihak]
        if (l == null || l.tempat != b.jenis || !l.milik(s.kerajaan.kode)) return dwi("Tidak bisa melatih di sini", "Cannot train that here")
        return when {
            !b.selesai -> dwi("Belum selesai dibangun", "Not finished yet")
            b.antrean >= ANTREAN_MAKS -> dwi("Antrean penuh", "The queue is full")
            b.runtuh -> dwi("Sudah runtuh", "Already destroyed")
            s.zaman < l.zaman -> dwi("Perlu Zaman ${l.zaman.nama}", "Needs the ${l.zaman.nama} Age")
            l.batas > 0 && dimiliki(s, l) >= l.batas -> dwi("Paling banyak ${l.batas} ${l.nama}", "At most ${l.batas} of this unit: ${l.nama}")
            s.terisi + l.unit.tempat > s.kapasitas -> dwi("Penduduk penuh, bangun rumah", "Population is full, build a house")
            else -> biayaLatih(l, s.nomor).firstOrNull { (jenis, n) -> punya(s, jenis) < n }?.let { (jenis, n) -> dwi("${jenis.nama} kurang (perlu $n)", "Not enough ${jenis.nama.lowercase()} (need $n)") }
        }
    }

    /** Banyaknya satuan [l] milik [s], termasuk yang sedang dilatih dan yang sedang dikendalikan dukun lawan. */
    internal fun dimiliki(s: Pihak, l: Latihan) = s.unit.count { it.jenis == l.unit && it.asal < 0 } +
        pihak.sumOf { o -> o.unit.count { it.jenis == l.unit && it.asal == s.nomor } } + s.gedung.sumOf { b -> b.daftarLatih.count { it == l } }

    /** Biaya melatih satu [l] bagi pihak [nomor], sesudah potongan dari kampung sahabatnya. */
    fun biayaLatih(l: Latihan, nomor: Int = sudut): List<Pair<Sumber, Int>> {
        val potongan = when {
            l.unit.golongan == JenisUnit.GAJAH && berkah(pihak[nomor], Berkah.GAJAH) -> Kampung.HARGA_GAJAH
            l.unit.laut && berkah(pihak[nomor], Berkah.KAPAL) -> Kampung.HARGA_KAPAL
            else -> return l.biaya
        }
        return l.biaya.map { (jenis, n) -> jenis to (n * potongan).roundToInt() }
    }

    fun latih(b: Bangunan, l: Latihan? = b.latihan.firstOrNull()): Boolean {
        if (l == null || alasanTidakBisaLatih(b, l) != null) return false
        val s = pihak[b.pihak]
        for ((jenis, n) in biayaLatih(l, s.nomor)) bayar(s, jenis, n)
        b.daftarLatih.add(l)
        return true
    }

    /** Detik untuk melatih satu [l] di [b]. */
    fun lamaLatih(b: Bangunan, l: Latihan) = if (b.jenis == JenisBangunan.BARAK) l.lama * pihak[b.pihak].kelebihan.lamaLatih else l.lama

    private fun majukanLatihan(detik: Float) {
        for (s in pihak) for (b in s.gedung) {
            val l = b.dilatih ?: continue
            // Yang sedang dipindahkan menunggu bangunannya berdiri lagi.
            if (b.runtuh || !b.selesai || b.kacau > 0f) continue
            val lama = if (s.nyala(Cheat.LATIH)) 0f else lamaLatih(b, l) / s.kecepatanTurbo
            b.lamaLatih = minOf(lama, b.lamaLatih + detik)
            if (b.lamaLatih < lama) continue
            val t = petakKeluar(b, l.unit) ?: continue // terkepung: tunggu
            val w = Warga(t % peta.lebar + 0.5f, t / peta.lebar + 0.5f, l.unit, s.nomor)
            w.baru = s.manusia && !w.prajurit
            w.lindung = s.berlindung && !w.prajurit
            daftarkan(w)
            b.daftarLatih.removeFirst()
            b.lamaLatih = 0f
            s.catatan.dilatih++
            catat(Bunyi.UNIT_JADI, b.x.toFloat(), b.y.toFloat(), s.nomor)
            if (w.jenis == JenisUnit.PERAHU && b.kumpul < 0) melaut(w) else if (!w.jenis.dagang) keTitikKumpul(w, b)
        }
    }

    /**
     * Atur ke mana unit yang baru dilatih di [b] pergi. Di sumber daya atau ladang, warga langsung
     * mengerjakannya. Petak bangunan itu sendiri = hapus titik kumpul. false bila tidak terjangkau.
     */
    fun aturKumpul(b: Bangunan, x: Int, y: Int): Boolean {
        if (b.runtuh || !b.bisaKumpul) return false
        if (b.menempati(x, y)) { b.kumpul = -1; return true }
        val keluar = petakKeluar(b, b.latihan.first().unit) ?: return false
        if (x !in 0 until peta.lebar || y !in 0 until peta.tinggi) return false
        val cari = if (b.jenis.pesisir) perairan else pencari[b.pihak]
        val nomor = cari.nomorDaratan(keluar)
        if (cari.tujuanSekitar(x, y, nomor, 1).none { hypot((it % peta.lebar - x).toFloat(), (it / peta.lebar - y).toFloat()) <= 2.5f }) return false
        b.kumpul = y * peta.lebar + x
        return true
    }

    private fun keTitikKumpul(w: Warga, b: Bangunan) {
        if (b.kumpul < 0) {
            // Komputer langsung memberi pekerjaan, jadi warganya tidak perlu berkumpul dulu.
            if (pihak[w.pihak].manusia && !w.prajurit && !w.lindung) kumpulDiAlun(w)
            return
        }
        val x = b.kumpul % peta.lebar
        val y = b.kumpul / peta.lebar
        if (w.jenis == JenisUnit.PERAHU && peta.ikanDi(x, y) && suruhKumpul(listOf(w), x, y) > 0) return
        if (!w.prajurit) {
            val ladang = pihak[w.pihak].gedung.firstOrNull { !it.runtuh && it.selesai && it.jenis.panen > 0f && it.menempati(x, y) }
            if (ladang != null && suruhGarap(listOf(w), ladang) > 0) return
            if (peta.sumberDi(x, y) != null && suruhKumpul(listOf(w), x, y) > 0) return
        }
        berangkatkan(listOf(w), x, y)
    }

    /**
     * Petak kosong di sekeliling bangunan, sisi depan diutamakan. Yang tersambung dengan candinya
     * didahulukan, supaya tidak keluar ke celah hutan yang buntu atau ke luar pagar.
     */
    private fun petakKeluar(b: Bangunan, jenis: JenisUnit = JenisUnit.WARGA): Int? {
        kerapatan.catat(pihak)
        val cari = if (jenis.laut) perairan else pencari[b.pihak]
        val kota = if (jenis.laut) perairan.utama else kota.pintu(pihak[b.pihak].candi)?.let(cari::nomorDaratan)
        var cadangan: Int? = null
        for (r in b.setengahX + 1..b.setengahX + 3) {
            for (dx in r downTo -r) for (dy in r downTo -r) {
                if (maxOf(abs(dx), abs(dy)) != r || !cari.bisa(b.x + dx, b.y + dy)) continue
                if (peta.adaGerbang(b.x + dx, b.y + dy)) continue
                val t = (b.y + dy) * peta.lebar + b.x + dx
                if (!kerapatan.lapang(t, jenis)) continue
                if (kota == null || cari.nomorDaratan(t) == kota) return t
                if (cadangan == null) cadangan = t
            }
        }
        return cadangan
    }

    /**
     * Suruh unit terpilih berjalan ke sekitar (x, y). Pasukan melawan musuh yang ditemui di jalan,
     * kecuali perintah itu diberikan saat ia sedang bertarung: artinya mundur.
     * Mengembalikan jumlah yang berangkat.
     */
    fun perintahkan(x: Float, y: Float): Int =
        berangkatkan(saya.unit.filter { it.terpilih }, floor(x).toInt(), floor(y).toInt())

    internal fun berangkatkan(semua: List<Warga>, x: Int, y: Int): Int {
        var berangkat = 0
        // Kapal bermuatan yang disuruh ke daratan: merapat lalu menurunkan penumpangnya.
        val mendarat = ArrayList<Warga>()
        if (peta.medan(x, y) != Medan.LAUT) for (w in semua) if (w.dalamKapal.isNotEmpty()) {
            if (pelayaran.mendarat(w, x, y, mendarat.map { it.jalur.lastOrNull()?.let { (a, b) -> b.toInt() * peta.lebar + a.toInt() } ?: petak(it) })) mendarat.add(w)
        }
        berangkat += mendarat.size
        val regu = if (mendarat.isEmpty()) semua else semua.filter { it !in mendarat }
        val mundur = regu.filterTo(HashSet()) { it.tempur && (it.incaran != null || lawanDekat(it) != null) }
        regu.forEach { it.berhenti() }
        // Petak yang sudah ditempati atau dituju orang lain dilewati.
        val ikut = regu.toHashSet()
        kerapatan.catat(pihak) { it in ikut }
        for ((nomor, rombongan) in regu.groupBy(::daratan)) {
            for ((w, t) in kerapatan.bagikan(rombongan, cari(rombongan[0]), x, y, nomor)) {
                w.tujuanSergap = if (w.tempur && w !in mundur) t else -1
                // Tempat yang ditunjuk menjadi pos jaganya.
                if (w.jenis == JenisUnit.ANJING) { w.posX = t % peta.lebar + 0.5f; w.posY = t / peta.lebar + 0.5f }
                tuju(w, t)
                berangkat++
            }
        }
        return berangkat
    }

    /** Bagikan petak di sekitar (x, y) kepada [regu]; yang sudah ditempati atau dituju orang lain dilewati. */
    internal fun bagikan(regu: List<Warga>, x: Int, y: Int, nomor: Int): List<Pair<Warga, Int>> {
        kerapatan.catat(pihak) { it in regu }
        return kerapatan.bagikan(regu, cari(regu[0]), x, y, nomor)
    }

    /** Petak kosong untuk [w] yang terdekat dengan (x, y) di daratan [nomor]. */
    internal fun tempatLapang(w: Warga, x: Int, y: Int, nomor: Int): Int? {
        kerapatan.catat(pihak) { it === w }
        return cari(w).tujuanSekitar(x, y, nomor, 1) { kerapatan.lapang(it, w.jenis) && !peta.adaGerbang(it % peta.lebar, it / peta.lebar) }.firstOrNull()
    }

    /** Suruh unit terpilih naik ke [kapal]. Mengembalikan jumlah yang berangkat. */
    fun naikKapal(kapal: Warga): Int = if (kapal.pihak != sudut) 0 else pelayaran.naik(saya.unit.filter { it.terpilih }, kapal)

    /** Kapal terpilih menurunkan penumpangnya di pantai terdekat. Mengembalikan banyaknya kapal. */
    fun turunkan(): Int = suruhTurun(saya.unit.filter { it.terpilih })

    internal fun suruhTurun(regu: List<Warga>) = regu.count { it.jenis.muat > 0 && pelayaran.turun(it) }

    /** Letak dermaga yang sah, terdekat dengan pusat kota pihak [nomor], atau yang terdekat di tepi selat; null bila tidak ada. */
    fun letakDermaga(nomor: Int = sudut, diSelat: Boolean = false): Pair<Int, Int>? {
        val c = pihak[nomor].candi
        val r = (JARI_KAWASAN + LEBIH_PAGAR).toInt()
        var hasil: Pair<Int, Int>? = null
        var jauh = Float.MAX_VALUE
        for (dy in -r..r) for (dx in -r..r) {
            val j = hypot(dx + 0f, dy + 0f)
            if (j < jauh && peta.medan(c.x + dx, c.y + dy) == Medan.LAUT && (!diSelat || selatDi(c.x + dx, c.y + dy) != null) && bisaBangun(JenisBangunan.DERMAGA, c.x + dx, c.y + dy, nomor)) {
                jauh = j
                hasil = c.x + dx to c.y + dy
            }
        }
        return hasil
    }

    /** Sisi dermaga di (x, y) yang menghadap daratan: 0 = -x, 1 = -y, 2 = +x, 3 = +y. */
    fun sisiDermaga(x: Int, y: Int): Int {
        fun darat(tx: Int, ty: Int) = if (tx in 0 until peta.lebar && ty in 0 until peta.tinggi && peta.medan(tx, ty) != Medan.LAUT) 1 else 0
        return (0..3).maxByOrNull { s ->
            (-1..1).sumOf { i ->
                (1..2).sumOf { j ->
                    j * when (s) { 0 -> darat(x - j, y + i); 1 -> darat(x + i, y - j); 2 -> darat(x + j, y + i); else -> darat(x + i, y + j) }
                }
            }
        }!!
    }

    /** Suruh warga terpilih mengumpulkan sumber di petak (x, y). Mengembalikan jumlah yang berangkat. */
    fun kumpulkan(x: Int, y: Int): Int = suruhKumpul(saya.unit.filter { it.terpilih }, x, y)

    /**
     * Suruh warga terpilih membersihkan tunggul, bekas semak, atau puing di (x, y). Tiap warga mendapat
     * satu petak; bila lebih dari seorang, yang lain mengerjakan yang di sekitarnya.
     * Mengembalikan jumlah yang berangkat.
     */
    fun suruhBersihkan(x: Int, y: Int): Int = suruhBersihkan(saya.unit.filter { it.terpilih }, x, y)

    internal fun suruhBersihkan(calon: List<Warga>, x: Int, y: Int): Int {
        if (peta.tunasDi(x, y) == null) return puingDekat(x, y)?.let { (px, py) -> suruhPungut(calon, py * peta.lebar + px) } ?: 0
        val sasaran = (-JARI_BERSIH..JARI_BERSIH).flatMap { dy -> (-JARI_BERSIH..JARI_BERSIH).map { dx -> dx to dy } }
            .filter { (dx, dy) -> peta.tunasDi(x + dx, y + dy) != null && !peta.adaBangunan(x + dx, y + dy) }
            .sortedBy { (dx, dy) -> hypot(dx.toFloat(), dy.toFloat()) }
        val regu = ArrayDeque(calon.filter { !it.prajurit })
        var berangkat = 0
        for ((dx, dy) in sasaran) {
            val w = regu.firstOrNull() ?: break
            val t = tempatBerdiri(w, x + dx, y + dy, 0, 0) ?: continue
            regu.removeFirst()
            w.berhenti()
            w.lamaKerja = 0f
            w.bersihkan = (y + dy) * peta.lebar + x + dx
            tuju(w, t)
            berangkat++
        }
        return berangkat
    }

    private fun bersihkanOleh(w: Warga, detik: Float) {
        val x = w.bersihkan % peta.lebar
        val y = w.bersihkan / peta.lebar
        val jenis = peta.tunasDi(x, y)
        val puing = jenis == null && w.bersihkan in petakPuing()
        // Terputus di tengah jalan, mis. sesudah berlindung.
        if ((jenis != null || puing) && !bersebelahan(w, x, y, 0, 0)) {
            val t = tempatBerdiri(w, x, y, 0, 0)
            if (t != null && pergiKe(w, t)) return
        }
        // Sudah dibersihkan orang lain, tumbuh lagi, atau tidak terjangkau.
        if (jenis == null && !puing || !bersebelahan(w, x, y, 0, 0)) {
            w.bersihkan = -1
            w.bekerja = false
            w.alasanDiam = AlasanDiam.SELESAI_BERSIH
            return
        }
        w.bekerja = true
        w.arah = arahKe(x + 0.5f - w.x, y + 0.5f - w.y)
        val tadi = w.lamaKerja
        w.lamaKerja += detik * pihak[w.pihak].lajuKerja
        val kayu = jenis == Sumber.KAYU
        ketukan(w, tadi, DETIK_PER_SATUAN, if (puing) Bunyi.BANGUN else if (kayu) Bunyi.TEBANG else Bunyi.PETIK)
        if (w.lamaKerja >= if (puing) DETIK_BERSIH_PUING else if (kayu) DETIK_BERSIH_TUNGGUL else DETIK_BERSIH_SEMAK) {
            if (puing) bersihkanPuing(w.bersihkan) else peta.bersihkan(w.bersihkan)
            w.bersihkan = -1
            w.alasanDiam = AlasanDiam.SELESAI_BERSIH
            w.bekerja = false
        }
    }

    internal fun suruhKumpul(regu: List<Warga>, x: Int, y: Int): Int {
        val jenis = peta.sumberDi(x, y) ?: return 0
        val ikan = peta.ikanDi(x, y)
        var berangkat = 0
        for (w in regu.filter { if (ikan) it.jenis == JenisUnit.PERAHU else !it.prajurit }) if (mulaiKumpul(w, jenis, y * peta.lebar + x)) berangkat++
        return berangkat
    }

    /** Suruh [w] mengumpulkan [jenis] di petak [asal] atau di sekitarnya. false bila tidak ada yang terjangkau. */
    internal fun mulaiKumpul(w: Warga, jenis: Sumber, asal: Int, berburu: Boolean = false): Boolean {
        w.berhenti()
        w.berburu = berburu
        w.tugas = jenis
        w.sasaran = asal
        w.mengantar = false
        w.jalur.clear()
        if (setorDulu(w)) { ingat(w, jenis, asal); return true }
        if (w.muatan < if (w.jenis.laut) MUATAN_PERAHU else MUATAN_MAKS) return datangi(w, jenis, asal)
        ingat(w, jenis, asal)
        antar(w)
        return true
    }

    internal fun petak(w: Warga) = floor(w.y).toInt() * peta.lebar + floor(w.x).toInt()

    /** Pencari jalan untuk [w]: laut bagi kapal, darat bagi yang lain. */
    internal fun cari(w: Warga): Pencari = if (w.jenis.laut) perairan else if (w.jenis.liar) rimba.pencari else pencari[w.pihak]

    internal fun daratan(w: Warga) = cari(w).nomorDaratan(petak(w))

    /** Bisakah [w] sampai ke [lawan]; yang berdiri di gerbangnya sendiri, atau kapal yang merapat, didatangi dari sebelahnya. */
    private fun terjangkau(w: Warga, lawan: Warga): Boolean {
        val nomor = daratan(w)
        val t = petak(lawan)
        val cari = cari(w)
        if (cari.nomorDaratan(t) == nomor) return true
        return cari.nomorDaratan(t) < 0 && (-1..1).any { dy -> (-1..1).any { dx ->
            val x = t % peta.lebar + dx
            val y = t / peta.lebar + dy
            x in 0 until peta.lebar && y in 0 until peta.tinggi && cari.nomorDaratan(y * peta.lebar + x) == nomor
        } }
    }

    internal fun tuju(w: Warga, t: Int) {
        val awal = petak(w)
        w.jalur.clear()
        // Lewati pusat petak sendiri dulu agar tidak memotong sudut.
        for (p in listOf(awal) + cari(w).rute(awal, t))
            w.jalur.add(p % peta.lebar + 0.5f to p / peta.lebar + 0.5f)
        // Kecuali itu berarti mundur padahal jalan lurus ke titik berikutnya aman: tanpa ini unit
        // yang sering mencari jalur ulang (mengejar lawan) tampak tersentak-sentak.
        if (w.jalur.size > 1) {
            val (ax, ay) = w.jalur[0]
            val (bx, by) = w.jalur[1]
            if ((ax - w.x) * (bx - w.x) + (ay - w.y) * (by - w.y) < 0f && lurusAman(w.x, w.y, bx, by, cari(w))) {
                w.jalur.removeFirst()
            }
        }
    }

    private fun lurusAman(x0: Float, y0: Float, x1: Float, y1: Float, cari: Pencari): Boolean {
        // Titik jalur kapal bisa berjauhan; di sana [Perairan.rute] sudah memastikan jalannya.
        if (hypot(x1 - x0, y1 - y0) > 3f) return false
        var lx = floor(x0).toInt()
        var ly = floor(y0).toInt()
        for (i in 1..8) {
            val x = x0 + (x1 - x0) * i / 8f
            val y = y0 + (y1 - y0) * i / 8f
            val px = floor(x).toInt()
            val py = floor(y).toInt()
            if (!peta.tembusPagar(lx, ly, px, py)) return false
            lx = px
            ly = py
            // Sedikit dilebarkan supaya tidak menyerempet sudut petak yang tertutup.
            for (dx in floatArrayOf(-0.15f, 0.15f)) for (dy in floatArrayOf(-0.15f, 0.15f)) {
                if (!cari.bisa(floor(x + dx).toInt(), floor(y + dy).toInt())) return false
            }
        }
        return true
    }

    /**
     * Petak kosong di sekeliling persegi panjang berpusat (x, y) berjari [rx], [ry] yang bisa
     * dicapai [w], terdekat dulu. [berbagi] = bila semuanya terisi, boleh yang sudah ada orangnya.
     */
    internal fun tempatBerdiri(
        w: Warga, x: Int, y: Int, rx: Int, ry: Int, berbagi: Boolean = false, tambahan: (Int, Int) -> Float = { _, _ -> 0f },
    ): Int? {
        val nomor = daratan(w)
        val cari = cari(w)
        kerapatan.catat(pihak) { it === w }
        var terbaik: Int? = null
        var nilai = Float.MAX_VALUE
        for (dy in -ry - 1..ry + 1) for (dx in -rx - 1..rx + 1) {
            if (abs(dx) <= rx && abs(dy) <= ry || !cari.bisa(x + dx, y + dy)) continue
            val t = (y + dy) * peta.lebar + x + dx
            if (cari.nomorDaratan(t) != nomor) continue
            val lapang = kerapatan.lapang(t, w.jenis)
            if (!lapang && !berbagi) continue
            val jarak = hypot(x + dx + 0.5f - w.x, y + dy + 0.5f - w.y) + tambahan(dx, dy) + if (lapang) 0f else 100f
            if (jarak < nilai) { nilai = jarak; terbaik = t }
        }
        return terbaik
    }

    internal fun bersebelahan(w: Warga, x: Int, y: Int, rx: Int, ry: Int) =
        abs(floor(w.x).toInt() - x) <= rx + 1 && abs(floor(w.y).toInt() - y) <= ry + 1

    private fun bersebelahan(w: Warga, b: Bangunan) = bersebelahan(w, b.x, b.y, b.setengahX, b.setengahY)

    /** Cari sumber [jenis] terdekat dengan petak [asal] yang masih punya tempat berdiri, lalu berangkat. */
    private fun datangi(w: Warga, jenis: Sumber, asal: Int): Boolean {
        val ax = asal % peta.lebar
        val ay = asal / peta.lebar
        if (w.berburu && peta.sumberDi(ax, ay) != jenis) {
            rimba.lanjutBerburu(w)?.let { return datangi(w, jenis, it) }
            if (w.incaran != null) return true
        }
        for (r in 0..JARI_CARI) {
            var pilihan: Pair<Int, Int>? = null // sumber, tempat berdiri
            var nilai = Float.MAX_VALUE
            for (dy in -r..r) for (dx in -r..r) {
                if (maxOf(abs(dx), abs(dy)) != r || peta.sumberDi(ax + dx, ay + dy) != jenis) continue
                val t = tempatBerdiri(w, ax + dx, ay + dy, 0, 0) ?: continue
                val jarak = hypot(t % peta.lebar + 0.5f - w.x, t / peta.lebar + 0.5f - w.y)
                if (jarak < nilai) { nilai = jarak; pilihan = (ay + dy) * peta.lebar + ax + dx to t }
            }
            val (sumber, berdiri) = pilihan ?: continue
            w.sasaran = sumber
            ingat(w, jenis, sumber)
            tuju(w, berdiri)
            return true
        }
        if (w.jenis.laut && melaut(w)) return true
        w.tugas = null
        w.alasanDiam = AlasanDiam.SUMBER_HABIS
        return false
    }

    /** Gerombolan ikan terdekat bagi perahu [w], dalam jarak yang masih wajar dari dermaganya. */
    private fun melaut(w: Warga): Boolean {
        val b = pihak[w.pihak].gedung.filter { it.jenis.pesisir && it.selesai && !it.runtuh }.minByOrNull { hypot(it.x - w.x, it.y - w.y) } ?: return false
        val ikan = ArrayList<Int>()
        for (y in b.y - JARI_MELAUT..b.y + JARI_MELAUT) for (x in b.x - JARI_MELAUT..b.x + JARI_MELAUT) if (peta.ikanDi(x, y)) ikan.add(y * peta.lebar + x)
        fun jauh(t: Int) = hypot(t % peta.lebar + 0.5f - w.x, t / peta.lebar + 0.5f - w.y) + hypot((t % peta.lebar - b.x).toFloat(), (t / peta.lebar - b.y).toFloat())
        for (t in ikan.sortedWith(compareBy<Int> { jauh(it) }.thenBy { it })) {
            val berdiri = tempatBerdiri(w, t % peta.lebar, t / peta.lebar, 0, 0) ?: continue
            w.tugas = Sumber.MAKANAN
            w.sasaran = t
            tuju(w, berdiri)
            return true
        }
        return false
    }

    private fun antar(w: Warga) {
        w.mengantar = true
        w.bekerja = false
        w.lamaTaruh = 0f
        // Candi atau lumbung terdekat yang bisa dicapai; sisi depan (arah +x) diutamakan.
        val tujuan = pihak[w.pihak].gedung
            .filter { it.selesai && !it.runtuh && if (w.jenis.laut) it.jenis.pesisir else it.jenis == JenisBangunan.CANDI || it.jenis == JenisBangunan.LUMBUNG }
            .sortedBy { hypot(it.x + 0.5f - w.x, it.y + 0.5f - w.y) }
        for (b in tujuan) {
            val r = b.setengahX
            val t = tempatBerdiri(w, b.x, b.y, r, b.setengahY, berbagi = true) { dx, _ -> if (dx == r + 1) 0f else 6f } ?: continue
            w.depot = b
            tuju(w, t)
            return
        }
        w.tugas = null
        w.alasanDiam = AlasanDiam.TIDAK_ADA_SETORAN
    }

    private fun dirikanOleh(w: Warga, detik: Float) {
        val b = w.proyek ?: return
        if (b.runtuh || b.selesai && !b.rusak) return usaiMembangun(w, b)
        if (!bersebelahan(w, b)) {
            val t = tempatBerdiri(w, b.x, b.y, b.setengahX, b.setengahY)
            if (t == null) batalMembangun(w) else tuju(w, t)
            return
        }
        w.membangun = true
        w.arah = arahKe(b.x + 0.5f - w.x, b.y + 0.5f - w.y)
        val s = pihak[w.pihak]
        val kerja = detik * s.lajuKerja * s.kelebihan.bangun
        val tadi = w.lamaKerja
        w.lamaKerja += kerja
        ketukan(w, tadi, SELANG_PALU, Bunyi.BANGUN)
        if (b.selesai) return perbaiki(w, b, kerja)
        b.kemajuan = minOf(b.jenis.lamaBangun, b.kemajuan + kerja)
        if (b.selesai) {
            resmikan(b)
            // Ruas pagar banyak: tanda bunyinya hanya untuk yang terakhir.
            if (!b.jenis.dinding || pertahanan.ruasBerikut(w, b) == null) catat(Bunyi.BANGUNAN_SELESAI, b.x.toFloat(), b.y.toFloat(), b.pihak)
            usaiMembangun(w, b)
        }
    }

    /** [b] baru saja jadi. */
    private fun resmikan(b: Bangunan) {
        b.puingDi = -1
        if (b.jenis.pertahanan) { jadikan(b); bebaskanYangTerkurung(b) }
        else if (b.jenis.berpagar) {
            // Pagar berdiri: daratan dan jalur yang sedang ditempuh dihitung ulang.
            tempati(b)
            daratanBerubah(b)
            alihkanJalur()
        }
        if (!b.jenis.dinding) pihak[b.pihak].catatan.membangun++
    }

    /** Cheat: semua yang sedang didirikan langsung jadi, tanpa menunggu tukangnya. */
    private fun bangunSeketika() {
        for (s in pihak) {
            if (!s.nyala(Cheat.BANGUN)) continue
            val jadi = s.gedung.filter { !it.selesai && !it.runtuh }
            if (jadi.isEmpty()) continue
            for (b in jadi) {
                b.kemajuan = b.jenis.lamaBangun
                resmikan(b)
            }
            for (b in jadi.distinctBy { if (it.jenis.dinding) 0 else it.id }) catat(Bunyi.BANGUNAN_SELESAI, b.x.toFloat(), b.y.toFloat(), s.nomor)
            for (w in s.unit) w.proyek?.takeIf { it in jadi }?.let { w.jalur.clear(); usaiMembangun(w, it) }
        }
    }

    private fun batalMembangun(w: Warga) {
        w.proyek = null
        w.usaiBangun = true
        w.alasanDiam = AlasanDiam.TIDAK_TERJANGKAU
    }

    private fun usaiMembangun(w: Warga, b: Bangunan) {
        w.proyek = null
        w.membangun = false
        w.usaiBangun = true
        w.alasanDiam = if (b.runtuh) AlasanDiam.BANGUNAN_ROBOH else AlasanDiam.SELESAI_BANGUN
        if (b.jenis.dinding) {
            val lain = pertahanan.ruasBerikut(w, b) ?: return
            suruhLanjutkan(listOf(w), lain)
        } else if (!b.runtuh && b.jenis.panen > 0f) mulaiGarap(w, b) // pembangun ladang langsung menggarapnya
    }

    /** Selagi kotanya diserang perbaikan lebih lambat, supaya gempuran beberapa prajurit tidak tertutup olehnya. */
    private fun lajuPerbaikan(b: Bangunan) = if (pihak[b.pihak].terancam > 0f) PULIH_PER_DETIK else PULIH_TENANG

    private fun perbaiki(w: Warga, b: Bangunan, kerja: Float) {
        b.sisaPerbaikan += kerja * lajuPerbaikan(b)
        val pulih = b.sisaPerbaikan.toInt()
        b.sisaPerbaikan -= pulih
        b.nyawa = minOf(b.nyawaPenuh, b.nyawa + pulih)
        if (!b.rusak) usaiMembangun(w, b)
    }

    private fun usaiBekerja(w: Warga) =
        !w.prajurit && !w.pegawai && !w.baru && !w.bertempur && malam && w.begadang != hari

    /** Muatan masuk persediaan; kebun kerajaan rempah juga menghasilkan emas. */
    private fun setor(w: Warga) {
        val s = pihak[w.pihak]
        val jenis = w.jenisMuatan ?: return
        s.terima(jenis, w.muatan)
        if (s.kelebihan.rempah > 0 && w.asalMuatan == JenisBangunan.KEBUN) s.terima(Sumber.EMAS, w.muatan * s.kelebihan.rempah / 10)
    }

    /** Antar muatan ke candi atau lumbung. false bila sudah disetor atau tidak bisa dicapai. */
    private fun setorMalam(w: Warga, detik: Float): Boolean {
        val d = w.depot
        if (!w.mengantar || d == null || d.runtuh || !bersebelahan(w, d)) {
            val tugas = w.tugas
            antar(w)
            w.tugas = tugas
            if (w.jalur.isNotEmpty()) return true
            w.mengantar = false
            return false
        }
        w.arah = arahKe(d.x + 0.5f - w.x, d.y + 0.5f - w.y)
        w.lamaTaruh += detik
        if (w.lamaTaruh < DETIK_TARUH) return true
        w.lamaTaruh = 0f
        setor(w)
        w.muatan = 0
        w.jenisMuatan = null
        w.mengantar = false
        return false
    }

    /** Berkeliling di sekitar rumah sambil menyalakan obor, pulang, lalu tidur. */
    private fun ronda(w: Warga) {
        if (w.tidur) return
        // Sudah ada istana: obor urusan pegawai, warga langsung pulang.
        if (pihak[w.pihak].istana != null) return pulangKeRumah(w)
        val rumah = kota.rumah(pihak[w.pihak])
        val milik = rumah[pihak[w.pihak].unit.indexOf(w).coerceAtLeast(0) % rumah.size]
        val daratan = daratan(w)
        fun petakDi(x: Float, y: Float) = y.toInt() * peta.lebar + x.toInt()
        if (!w.meronda) {
            w.meronda = true
            w.bekerja = false
            w.membangun = false
            w.lamaTaruh = 0f
            val dekat = kota.oborMilik(pihak[w.pihak])
                .filter { !it.nyala && !it.dipesan && hypot(it.x - milik.x, it.y - milik.y) < JARI_RONDA }
                .sortedBy { hypot(it.x - milik.x, it.y - milik.y) }
                .take(3)
            dekat.forEach { it.dipesan = true }
            w.singgahan.addAll(dekat.map { petakDi(it.x, it.y) })
            // Kurang dari tiga obor: sisanya berjalan-jalan di sekitar rumah.
            val acak = Acak(w.pihak * 997 + pihak[w.pihak].unit.indexOf(w) * 31 + hari)
            var coba = 0
            while (w.singgahan.size < 3 && coba++ < 24) {
                val x = milik.x + acak.nextInt(-4, 5)
                val y = milik.y + acak.nextInt(-4, 5)
                if (peta.bisaDilalui(x, y)) w.singgahan.add(y * peta.lebar + x)
            }
        }
        while (w.singgahan.isNotEmpty()) {
            val t = w.singgahan.removeFirst()
            if (t != petak(w) && pencari[w.pihak].nomorDaratan(t) == daratan) return tuju(w, t)
        }
        val t = kota.pintu(milik)
        if (!w.pulangTidur && t != null && t != petak(w) && pencari[w.pihak].nomorDaratan(t) == daratan) {
            w.pulangTidur = true
            tuju(w, t)
            return
        }
        if (ngobrolDulu(w)) return
        w.lelap = true
        w.meronda = false
    }

    private fun pulangKeRumah(w: Warga) {
        val rumah = kota.rumah(pihak[w.pihak])
        val t = kota.pintu(rumah[pihak[w.pihak].unit.indexOf(w).coerceAtLeast(0) % rumah.size])
        w.meronda = false
        w.bekerja = false
        w.membangun = false
        w.lamaTaruh = 0f
        w.singgahan.clear()
        if (!w.pulangTidur && t != null && t != petak(w) && pencari[w.pihak].nomorDaratan(t) == daratan(w)) {
            w.pulangTidur = true
            tuju(w, t)
            return
        }
        if (ngobrolDulu(w)) return
        w.lelap = true
    }

    /** Bangunan di sekitar candi, yang dijaga pegawai istana. */
    private fun wilayah(s: Pihak) = s.gedung.filter {
        !it.runtuh && hypot((it.x - s.candi.x).toFloat(), (it.y - s.candi.y).toFloat()) <= JARI_WILAYAH
    }

    /**
     * Pegawai dan tukang datang satu per satu, bubar bila istananya roboh. Pegawai menghadang lawan
     * di wilayahnya; tukang bersembunyi di istana selagi ada serangan dan malam hari.
     */
    private fun aturPegawai(detik: Float) {
        for (s in pihak) {
            if (s.istana == null) {
                s.unit.removeAll { it.pegawai }
                s.terancam = maxOf(0f, s.terancam - detik)
                s.jedaPegawai = DETIK_PEGAWAI
                s.jedaTukang = DETIK_TUKANG
                continue
            }
            // Satu orang tiap kali, tidak sekaligus; saat lengkap hitungannya diam.
            if (s.unit.count { it.pegawai && !it.tukang } >= s.zaman.pegawai) s.jedaPegawai = DETIK_PEGAWAI
            else {
                s.jedaPegawai -= detik
                if (s.jedaPegawai <= 0f && datangkanPegawai(s)) s.jedaPegawai = DETIK_PEGAWAI
            }
            if (s.unit.count { it.tukang } >= s.zaman.tukang) s.jedaTukang = DETIK_TUKANG
            else {
                s.jedaTukang -= detik
                if (s.jedaTukang <= 0f && datangkanPegawai(s, tukang = true)) s.jedaTukang = DETIK_TUKANG
            }
            awasiSerangan(s, detik)
            if (s.unit.none { it.pegawai }) continue
            val dijaga = wilayah(s)
            val lawan = ArrayList<Warga>()
            lawanSekitar(s.nomor, s.candi.x + 0.5f, s.candi.y + 0.5f, JARI_WILAYAH + JARI_JAGA_PEGAWAI + 1f) { o, _ ->
                if (dijaga.any { hypot(it.x + 0.5f - o.x, it.y + 0.5f - o.y) <= JARI_JAGA_PEGAWAI }) lawan.add(o)
            }
            for (w in s.unit) {
                if (!w.pegawai || w.tukang) continue
                val sasaran = w.incaran
                if (sasaran != null && sasaran !in lawan) {
                    w.incaran = null
                    w.jalur.clear()
                }
                if (w.incaran != null) continue
                val dekat = lawan.filter { terjangkau(w, it) }
                    .minWithOrNull(compareBy<Warga> { hypot(it.x - w.x, it.y - w.y) }.thenBy { it.id }) ?: continue
                w.incaran = dekat
                w.meronda = false
                w.jalur.clear()
            }
        }
    }

    private fun awasiSerangan(s: Pihak, detik: Float) {
        val tadi = s.terancam
        s.terancam = maxOf(0f, tadi - detik)
        val diserbu = adaLawanDekat(s)
        if (diserbu || s.berlindung) s.terancam = DETIK_AMAN
        for (w in s.unit) {
            if (!w.tukang) continue
            // Serangan baru: tinggalkan tujuan, langsung lari ke istana.
            if (tadi <= 0f && s.terancam > 0f) w.jalur.clear()
            if (w.lelap && s.terancam <= 0f && !saatObor) w.lelap = false
        }
    }

    /** Ada lawan di dekat bangunan atau tukang pihak [s]. */
    private fun adaLawanDekat(s: Pihak): Boolean {
        // Tukang selalu di sekitar bangunan, jadi cukup melihat sejauh bangunan yang paling tepi.
        lawanSekitar(s.nomor, s.candi.x + 0.5f, s.candi.y + 0.5f, tanah.jangkauan(s) + JARI_JAGA_PEGAWAI + 2f) { o, _ ->
            if (s.gedung.any { !it.runtuh && hypot(it.x + 0.5f - o.x, it.y + 0.5f - o.y) <= JARI_JAGA_PEGAWAI } ||
                s.unit.any { it.tukang && !it.tidur && hypot(it.x - o.x, it.y - o.y) <= JARI_JAGA_PEGAWAI }) return true
        }
        return false
    }

    /** Seorang pegawai atau tukang keluar dari istana, tanpa biaya. */
    private fun datangkanPegawai(s: Pihak, tukang: Boolean = false): Boolean {
        val t = petakKeluar(s.istana ?: return false) ?: return false
        val w = Warga(t % peta.lebar + 0.5f, t / peta.lebar + 0.5f, pihak = s.nomor, pegawai = true, tukang = tukang)
        daftarkan(w)
        return true
    }

    /** Untuk uji: semua pegawai dan tukang langsung datang. */
    internal fun lengkapiPegawai() {
        for (s in pihak) {
            while (s.unit.count { it.pegawai && !it.tukang } < s.zaman.pegawai && datangkanPegawai(s)) Unit
            while (s.unit.count { it.tukang } < s.zaman.tukang && datangkanPegawai(s, tukang = true)) Unit
        }
    }

    /** Berjalan ke [t] bila bisa dicapai dan belum di sana. */
    internal fun pergiKe(w: Warga, t: Int): Boolean {
        if (t == petak(w) || cari(w).nomorDaratan(t) != daratan(w)) return false
        tuju(w, t)
        return w.jalur.isNotEmpty()
    }

    /**
     * Pegawai yang senggang: setor pajak, nyalakan obor, perbaiki bangunan, tarik pajak (siang),
     * atau berpatroli. Malam hari selalu membawa obor.
     */
    private fun tugasPegawai(w: Warga, detik: Float) {
        val s = pihak[w.pihak]
        val istana = s.istana ?: return
        if (petang && s.terancam <= 0f && !w.tidur && bantuGiring(s, w)) return
        if (w.tukang) return tugasTukang(s, w, istana, detik)
        w.meronda = saatObor
        w.bekerja = false
        w.membangun = false
        // Berhenti sebentar mencatat pajak yang baru diterima.
        if (w.lamaTagih > 0f) {
            w.lamaTagih = maxOf(0f, w.lamaTagih - detik)
            return
        }
        if (w.muatan > 0) {
            if (!bersebelahan(w, istana)) {
                val t = kota.pintu(istana)
                if (t != null && pergiKe(w, t)) return
            }
            w.lamaTaruh += detik
            if (w.lamaTaruh < DETIK_TARUH) return
            w.lamaTaruh = 0f
            s.terima(Sumber.EMAS, w.muatan)
            w.muatan = 0
            w.jenisMuatan = null
        }
        if (saatObor && datangiObor(s, w)) return
        if (perbaikiSendiri(w, detik)) return
        if (!petang && tarikPajak(s, w)) return
        if (!petang && adaPasar(s.nomor) && acakPintu.nextInt(4) == 0 && keLorong(s, w)) return
        val titik = wilayah(s).filter { !it.jenis.dinding }.mapNotNull { kota.pintu(it) }
        if (titik.isEmpty()) return
        repeat(4) {
            if (pergiKe(w, titik[acakPintu.nextInt(titik.size)])) return
        }
    }

    /**
     * Tukang: gali sumur, pungut puing, buat jalan dan jembatan, bongkar ruas lama, lalu kuras sumur kotor;
     * bila senggang menyapu alun-alun. Malam atau ada serangan: masuk istana.
     */
    private fun tugasTukang(s: Pihak, w: Warga, istana: Bangunan, detik: Float) {
        w.meronda = false
        w.bekerja = false
        w.membangun = false
        w.menyapu = false
        val bersembunyi = saatObor || s.terancam > 0f
        w.jedaTengok -= detik
        if (!bersembunyi) {
            if (w.jedaTengok <= 0f) {
                if (buatSumur(s, w, detik) || pungutPuingSendiri(s, w, detik) || buatJalan(s, w, detik) ||
                    bongkarJalan(s, w, detik) || kurasSumur(s, w, detik)) return
                // Tidak ada pekerjaan: tidak perlu diperiksa lagi tiap langkah.
                w.jedaTengok = 1f
            }
            if (w.lamaSapu == 0f && adaPasar(s.nomor) && acakPintu.nextInt(8) == 0 && keLorong(s, w)) return
            if (sapuAlun(s, w, detik)) return
        }
        w.bersihkan = -1
        w.bersihSumur = null
        w.lamaSapu = 0f
        // Sebelum bersembunyi, ikut menyalakan obor.
        if (saatObor && s.terancam <= 0f && !w.lelap && datangiObor(s, w)) {
            w.meronda = true
            return
        }
        if (!bersebelahan(w, istana)) {
            val t = kota.pintu(istana)
            if (t != null && pergiKe(w, t)) return
        }
        if (bersembunyi) w.lelap = true
    }

    /** Satu sumur digali oleh satu tukang. */
    private fun buatSumur(s: Pihak, w: Warga, detik: Float): Boolean {
        var u = w.garapSumur
        if (u == null) {
            if (s.unit.any { it.garapSumur != null }) return false
            u = kota.rencanaSumur(s) ?: return false
            w.garapSumur = u
            w.garapJalan = -1
            w.lamaKerja = 0f
        }
        if (!bersebelahan(w, u.x, u.y, 0, 0)) {
            val t = tempatBerdiri(w, u.x, u.y, 0, 0)
            if (t != null && pergiKe(w, t)) return true
        }
        w.membangun = true
        w.arah = arahKe(u.x + 0.5f - w.x, u.y + 0.5f - w.y)
        val tadi = w.lamaKerja
        w.lamaKerja += detik
        ketukan(w, tadi, SELANG_PALU, Bunyi.BANGUN)
        if (w.lamaKerja >= DETIK_SUMUR) {
            kota.bangunSumur(u)
            alihkanJalur()
            w.garapSumur = null
        }
        return true
    }

    private fun perbaikiSendiri(w: Warga, detik: Float): Boolean {
        val b = wilayah(pihak[w.pihak]).filter { it.rusak }.minByOrNull { hypot(it.x - w.x, it.y - w.y) } ?: return false
        if (!bersebelahan(w, b)) {
            val t = tempatBerdiri(w, b.x, b.y, b.setengahX, b.setengahY) ?: return false
            tuju(w, t)
            return true
        }
        w.membangun = true
        w.arah = arahKe(b.x + 0.5f - w.x, b.y + 0.5f - w.y)
        val tadi = w.lamaKerja
        w.lamaKerja += detik
        ketukan(w, tadi, SELANG_PALU, Bunyi.BANGUN)
        b.sisaPerbaikan += detik * lajuPerbaikan(b)
        val pulih = b.sisaPerbaikan.toInt()
        b.sisaPerbaikan -= pulih
        b.nyawa = minOf(b.nyawaPenuh, b.nyawa + pulih)
        return true
    }

    /** Sekitar 2-3 rumah tiap hari, bergiliran; pajaknya diterima dari perempuan penghuni rumah. */
    private fun tarikPajak(s: Pihak, w: Warga): Boolean {
        val rumah = s.gedung.filter { it.jenis == JenisBangunan.RUMAH && it.selesai && !it.runtuh }
        if (s.hariPajak != hari) {
            s.hariPajak = hari
            s.pajakHariIni.clear()
            s.unit.forEach { it.pajakDari = null }
            repeat(minOf(rumah.size, 2 + hari % 2)) { s.pajakHariIni.add(rumah[(s.giliranPajak++).mod(rumah.size)]) }
        }
        val b = w.pajakDari ?: s.pajakHariIni.removeFirstOrNull()?.also { w.pajakDari = it } ?: return false
        val ibu = if (b.runtuh) null else kota.penghuni(s, b)
        if (ibu == null) {
            // Belum ada yang di rumah: didatangi lagi nanti.
            if (!b.runtuh) s.pajakHariIni.addLast(b)
            w.pajakDari = null
            return false
        }
        if (hypot(ibu.x - w.x, ibu.y - w.y) <= JARAK_PAJAK) {
            // Keduanya berhenti dan berhadapan.
            ibu.jalur.clear()
            ibu.niat = null
            ibu.membawaAir = false
            ibu.kegiatan = Kegiatan.DIAM
            ibu.rehat = 3f
            ibu.arah = arahKe(w.x - ibu.x, w.y - ibu.y)
            w.arah = arahKe(ibu.x - w.x, ibu.y - w.y)
            w.pajakDari = null
            w.jenisMuatan = Sumber.EMAS
            w.muatan = (s.zaman.pajak * s.kelebihan.pajak).roundToInt()
            w.lamaTagih = DETIK_TAGIH
            return true
        }
        if (pergiKe(w, ibu.y.toInt() * peta.lebar + ibu.x.toInt())) return true
        w.pajakDari = null
        return false
    }

    /** Datangi petak jalan berikutnya lalu kerjakan. Di sungai jadinya jembatan. */
    private fun buatJalan(s: Pihak, w: Warga, detik: Float): Boolean {
        var p = w.garapJalan
        if (p < 0 || p in kota.jalan || !kota.bisaDiaspal(p)) {
            w.garapJalan = -1
            val dipesan = s.unit.filter { it !== w }.mapNotNullTo(HashSet()) { o -> o.garapJalan.takeIf { it >= 0 } }
            p = kota.petakJalanBerikut(s, dipesan) ?: return false
            w.garapJalan = p
            w.lamaKerja = 0f
        }
        val x = p % peta.lebar
        val y = p / peta.lebar
        if (hypot(x + 0.5f - w.x, y + 0.5f - w.y) > 1.6f) {
            // Petak berpohon didatangi dari sebelahnya.
            for (dy in intArrayOf(0, -1, 1)) for (dx in intArrayOf(0, -1, 1)) {
                val t = (y + dy) * peta.lebar + x + dx
                if (pergiKe(w, t)) return true
            }
            // Tak terjangkau: langsung dibuat supaya antrean tidak macet.
            kota.aspal(s, p)
            w.garapJalan = -1
            return false
        }
        w.membangun = true
        w.arah = arahKe(x + 0.5f - w.x, y + 0.5f - w.y)
        val tadi = w.lamaKerja
        w.lamaKerja += detik
        ketukan(w, tadi, SELANG_PALU, Bunyi.BANGUN)
        if (w.lamaKerja >= if (peta.medan(x, y) == Medan.SUNGAI) DETIK_JEMBATAN else DETIK_JALAN) {
            kota.aspal(s, p)
            w.garapJalan = -1
        }
        return true
    }

    /** Sesudah semua jalan baru jadi: bongkar ruas lama yang dobel atau lebih jauh. */
    private fun bongkarJalan(s: Pihak, w: Warga, detik: Float): Boolean {
        var p = w.bongkarJalan
        if (p < 0 || p !in kota.jalan) {
            w.bongkarJalan = -1
            val dipesan = s.unit.filter { it !== w }.mapNotNullTo(HashSet()) { o -> o.bongkarJalan.takeIf { it >= 0 } }
            // Ruas milik jalan baru yang masih dikerjakan tukang lain ditunggu dulu.
            if (s.unit.any { it.garapJalan >= 0 }) return false
            p = usang(s, dipesan) ?: return false
            w.bongkarJalan = p
            w.lamaKerja = 0f
        }
        val x = p % peta.lebar
        val y = p / peta.lebar
        if (hypot(x + 0.5f - w.x, y + 0.5f - w.y) > 1.6f && pergiKe(w, p)) return true
        w.membangun = true
        w.arah = arahKe(x + 0.5f - w.x, y + 0.5f - w.y)
        val tadi = w.lamaKerja
        w.lamaKerja += detik
        ketukan(w, tadi, SELANG_PALU, Bunyi.BANGUN)
        if (w.lamaKerja >= DETIK_BONGKAR) {
            // Rencana bisa berubah selama dikerjakan.
            if (usang(s, emptySet(), p) == p) kota.bongkar(p)
            w.bongkarJalan = -1
        }
        return true
    }

    private fun usang(s: Pihak, dipesan: Set<Int>, hanya: Int = -1) =
        kota.petakUsang(s, dipesan, hanya)

    /** Obor di dekat peronda menyala. */
    private fun nyalakanObor() {
        for (s in pihak) {
            val gelap = kota.oborMilik(s).filter { !it.nyala }
            if (gelap.isEmpty()) continue
            for (w in s.unit) if (w.meronda) for (o in gelap) if (hypot(o.x - w.x, o.y - w.y) < 1.4f) o.nyala = true
        }
    }

    /** Tiap [DETIK_TUMBUH] seorang anak tumbuh menjadi warga, selama masih ada tempat tinggal. */
    private fun tumbuhDewasa() {
        for (s in pihak) {
            if (s.kalah || s.terisi >= s.kapasitas) continue
            val anak = kota.insan.firstOrNull { it.pihak == s.nomor && it.jenis == Jiwa.ANAK } ?: continue
            val t = petakKeluar(s.candi)
            val wx = if (t != null) t % peta.lebar + 0.5f else anak.x
            val wy = if (t != null) t / peta.lebar + 0.5f else anak.y
            kota.lepas(anak)
            val w = Warga(wx, wy, false, s.nomor)
            w.baru = s.manusia
            daftarkan(w)
            if (s.manusia && !s.berlindung) kumpulDiAlun(w)
            catat(Bunyi.DEWASA, w.x, w.y, s.nomor)
        }
    }

    /** Langkah berikut untuk warga yang sedang diam tetapi punya tugas. */
    private fun kerjakan(w: Warga, detik: Float) {
        if (w.pegawai) return tugasPegawai(w, detik)
        if (w.jenis.dagang) return berdagang(w, detik)
        if (w.urusPintu != null) return urusPintuKandang(w)
        if (usaiBekerja(w)) {
            // Muatan disetor dulu, berapa pun isinya, lalu langsung mengambil obor.
            if (!w.meronda && !w.tidur && w.muatan > 0 && w.jenisMuatan != null) {
                if (setorMalam(w, detik)) return
                return ronda(w)
            }
            // Yang menganggur langsung meronda; yang masih bekerja meneruskan sampai waktunya.
            if (w.meronda || w.tidur || waktuTidur || w.tugas == null && w.proyek == null && w.bersihkan < 0) return ronda(w)
        }
        if (w.proyek != null) return dirikanOleh(w, detik)
        // Perintah lain (mengumpulkan, menggarap) mengalahkan bersih-bersih.
        if (w.tugas == null && w.bersihkan >= 0) return bersihkanOleh(w, detik)
        val jenis = w.tugas ?: return
        if (w.mengantar) {
            val d = w.depot
            if (d == null || d.runtuh || !bersebelahan(w, d)) return antar(w)
            w.arah = arahKe(d.x + 0.5f - w.x, d.y + 0.5f - w.y)
            w.lamaTaruh += detik
            if (w.lamaTaruh < DETIK_TARUH) return
            w.lamaTaruh = 0f
            setor(w)
            w.muatan = 0
            w.jenisMuatan = null
            w.mengantar = false
            val l = w.ladang
            if (l != null) keLadang(w, l) else datangi(w, jenis, w.sasaran)
            return
        }
        val l = w.ladang
        if (l != null) {
            if (l.runtuh) {
                w.ladang = null; w.tugas = null; w.bekerja = false; w.membangun = false
                w.alasanDiam = AlasanDiam.BANGUNAN_ROBOH
                return
            }
            return panen(w, l, detik)
        }
        val x = w.sasaran % peta.lebar
        val y = w.sasaran / peta.lebar
        if (peta.sumberDi(x, y) != jenis) {
            w.bekerja = false
            if (!datangi(w, jenis, w.sasaran) && w.muatan > 0) { w.tugas = jenis; antar(w) }
            return
        }
        if (!bersebelahan(w, x, y, 0, 0)) {
            w.bekerja = false
            datangi(w, jenis, w.sasaran)
            return
        }
        if (setorDulu(w)) return
        w.bekerja = true
        w.arah = arahKe(x + 0.5f - w.x, y + 0.5f - w.y)
        val sebelum = (w.lamaKerja / DETIK_PER_SATUAN).toInt()
        val tadi = w.lamaKerja
        w.lamaKerja += detik * pihak[w.pihak].let { it.lajuKerja * it.kelebihan.kumpul(jenis) } * if (peta.bangkaiDi(x, y)) Rimba.LAJU_DAGING else 1f
        ketukan(w, tadi, DETIK_PER_SATUAN, when (jenis) {
            Sumber.KAYU -> Bunyi.TEBANG
            Sumber.MAKANAN -> if (w.jenis.laut) Bunyi.JARING else Bunyi.PETIK
            else -> Bunyi.TAMBANG
        })
        if ((w.lamaKerja / DETIK_PER_SATUAN).toInt() > sebelum && peta.ambil(x, y)) {
            w.jenisMuatan = jenis
            w.asalMuatan = null
            w.muatan++
            if (peta.sumberDi(x, y) == null) daratan.buka(w.sasaran)
            if (w.muatan >= if (w.jenis.laut) MUATAN_PERAHU else if (w.berburu) Rimba.PIKULAN else MUATAN_MAKS) antar(w)
        }
    }

    private fun panen(w: Warga, b: Bangunan, detik: Float) {
        if (!diDalam(w, b)) {
            w.bekerja = false
            w.membangun = false
            keLadang(w, b)
            return
        }
        if (b.kosong) return isiUlang(w, b, detik)
        w.membangun = false
        w.bekerja = true
        val per = DETIK_PER_SATUAN / b.jenis.panen
        val sebelum = (w.lamaKerja / per).toInt()
        val tadi = w.lamaKerja
        w.lamaKerja += detik * pihak[w.pihak].let { it.lajuKerja * it.kelebihan.panen(b.jenis) } *
            if (b.jenis == JenisBangunan.SAWAH && peta.sungaiMeluap) Musim.PANEN_SAWAH else 1f
        ketukan(w, tadi, per, bunyiLadang(b))
        if ((w.lamaKerja / per).toInt() > sebelum) {
            w.jenisMuatan = Sumber.MAKANAN
            w.asalMuatan = b.jenis
            w.muatan++
            b.isi--
            if (w.muatan >= MUATAN_MAKS) antar(w)
        }
    }

    /** Warga mengurus ladang yang habis; lamanya tidak bergantung pada jumlah warga. */
    private fun isiUlang(w: Warga, b: Bangunan, detik: Float) {
        w.bekerja = false
        w.membangun = true
        val tadi = w.lamaKerja
        w.lamaKerja += detik
        ketukan(w, tadi, SELANG_PALU, bunyiLadang(b))
        b.sedangDiisi = true
        b.diurus = true
    }

    private fun bunyiLadang(b: Bangunan) =
        b.jenis.ternak?.bunyi ?: Bunyi.PETIK

    private fun majukanIsiUlang(detik: Float) {
        for (s in pihak) for (b in s.gedung) {
            if (!b.diurus) continue
            b.diurus = false
            b.kemajuanIsi += detik
            if (b.kemajuanIsi < b.jenis.lamaIsiUlang) continue
            b.isi = b.jenis.isi
            b.sedangDiisi = false
            b.kemajuanIsi = 0f
        }
    }

    fun perbarui(detik: Float) {
        // Yang dicatat perintah pemain di antara dua langkah belum sempat terdengar.
        baruTerjadi.subList(0, sudahTerdengar).clear()
        sudahTerdengar = 0
        majukan(detik)
        sudahTerdengar = baruTerjadi.size
    }

    private fun majukan(detik: Float) {
        if (hasil != null) return
        val kemarin = hari
        val dewasaKe = (waktu / DETIK_TUMBUH).toInt()
        waktu += detik
        // Kokok ayam menandai pagi.
        if (hari != kemarin) {
            catat(Bunyi.KOKOK, saya.candi.x.toFloat(), saya.candi.y.toFloat(), sudut)
            segarkanHarga(hari)
        }
        kisi.segar = false
        gantiMusim(detik)
        if (!saatObor) for (s in pihak) for (w in s.unit) { if (w.pegawai) w.meronda = false; w.padam = false }
        if (!malam) for (s in pihak) for (w in s.unit) if (!w.pegawai && (w.lelap || w.meronda)) {
            w.lelap = false
            w.meronda = false
            w.pulangTidur = false
            w.mengobrol = false
            w.mulaiNgobrol = -1f
            w.singgahan.clear()
            w.jalur.clear()
        }
        diserang = maxOf(0f, diserang - detik)
        for (g in gugur) g.sisa -= detik
        gugur.removeAll { it.sisa <= 0f }
        hubungan.majukan(detik)
        if (hasil != null) return
        aturPegawai(detik)
        for (s in pihak) for (w in s.unit) maju(w, detik)
        rimba.majukan(detik)
        renggangkan(detik)
        pertahanan.majukanMenara(detik)
        terbangkanPanah(detik)
        pulihkanPasukan(detik)
        perkampungan.majukan(detik)
        cukai.majukan(detik)
        kesaktian.majukan(detik)
        sandi.majukan(detik)
        sihir.majukan(detik)
        for (s in pihak) {
            // Pegawai yang gugur baru diganti sesudah jeda panjang.
            if (s.unit.any { it.pegawai && !it.tukang && it.nyawa <= 0 }) s.jedaPegawai = DETIK_GANTI_PEGAWAI
            if (s.unit.any { it.tukang && it.nyawa <= 0 }) s.jedaTukang = DETIK_TUKANG
            for (w in s.unit) if (w.nyawa <= 0 && !w.pegawai && !w.menyusup) (if (w.asal >= 0) pihak[w.asal] else s).let { if (!it.kalah) it.catatan.gugur++ }
            if (!s.kalah && hasil == null && s.datu?.let { it.nyawa <= 0 } == true) {
                s.datuGugur = true
                kalahkan(s)
            }
            s.unit.removeAll { it.nyawa <= 0 }
        }
        riwayat.majukan(detik)
        bangunSeketika()
        majukanLatihan(detik)
        majukanIsiUlang(detik)
        majukanKawanan(detik)
        kabarDiam = kabariYangDiam(detik)
        pekerjakanYangDiam(detik)
        kota.majukan(pihak, detik, malam, saatObor)
        kota.telaahJejak(pihak, detik)
        nyalakanObor()
        for (u in kota.sumur) u.lamaKotor += detik
        tandaiIsyarat()
        if ((waktu / DETIK_TUMBUH).toInt() != dewasaKe) tumbuhDewasa()
        majukanZaman(detik)
        majukanTempa(detik)
        samakanTingkat()
        tumbuh(detik)
        kabut.majukan(detik)
        for (s in pihak) if (!s.kalah) s.komputer?.pikir(detik)
        kisi.segar = false
    }

    /** Sungai meluap selama musim hujan: yang hendak menyeberang mencari jembatan, yang terlanjur berenang terluka. */
    private fun gantiMusim(detik: Float) {
        val hujan = musim == Musim.HUJAN
        if (hujan != peta.sungaiMeluap) {
            peta.sungaiMeluap = hujan
            catat(Bunyi.MUSIM, saya.candi.x.toFloat(), saya.candi.y.toFloat(), sudut)
            if (hujan) for (s in pihak) for (w in s.unit) if (!w.jenis.laut && daratan(w) >= 0 && w.jalur.any { (x, y) -> berarus(x.toInt(), y.toInt()) } && w.jenis.khas?.perenang != true) {
                w.jalur.last().let { (x, y) -> tuju(w, y.toInt() * peta.lebar + x.toInt()) }
            }
        }
        if (!hujan || waktu.toInt() == (waktu - detik).toInt()) return
        for (s in pihak) if (!s.nyala(Cheat.KEBAL)) for (w in s.unit) if (!w.jenis.laut && !w.tidur && w.jenis.khas?.perenang != true && berarus(w.x.toInt(), w.y.toInt())) {
            w.nyawa = maxOf(minOf(1, w.nyawa), w.nyawa - Musim.LUKA_ARUS)
            w.lamaTenang = 0f
        }
    }

    private fun berarus(x: Int, y: Int) = peta.medan(x, y) == Medan.SUNGAI && !peta.jalanTanah[y * peta.lebar + x]

    /** Sebab warga yang baru saja cukup lama menganggur; kosong pada kebanyakan langkah. */
    var kabarDiam: List<AlasanDiam> = emptyList()
        private set

    /** Majukan hanya tunas; dipakai layar saat tidak ada kegiatan lain. */
    fun tumbuh(detik: Float) {
        // Tunas tidak tumbuh di atas jalan atau sumur.
        val lapang = { x: Int, y: Int -> tanpaUnit(x, y) && y * peta.lebar + x !in jalanTanah && sumur.none { it.x == x && it.y == y } }
        if (peta.tumbuhkan(detik, lapang) { x, y -> daratan.ubah(x, y, x, y) }) alihkanJalur()
    }

    /** Tidak ada unit di petak itu dan sekelilingnya, supaya tidak ada yang terkurung. */
    private fun tanpaUnit(x: Int, y: Int): Boolean {
        sekitar(x + 0.5f, y + 0.5f, 2f) { w ->
            if (abs(floor(w.x).toInt() - x) <= 1 && abs(floor(w.y).toInt() - y) <= 1) return false
        }
        return true
    }

    private fun maju(w: Warga, detik: Float) {
        if (w.nyawa <= 0) return
        if (w.kena > 0f) w.kena = maxOf(0f, w.kena - detik)
        if (w.tertahan > 0f) w.tertahan = maxOf(0f, w.tertahan - detik)
        if (w.racun > 0f) { keracunan(w, detik); if (w.nyawa <= 0) return }
        if (w.pulihSerang > 0f) w.pulihSerang = maxOf(0f, w.pulihSerang - detik)
        if (w.ketahuan > 0f) w.ketahuan = maxOf(0f, w.ketahuan - detik)
        if (w.jedaGonggong > 0f) w.jedaGonggong = maxOf(0f, w.jedaGonggong - detik)
        if (w.didalam != null) return
        if (w.jenis.dagang && w.jenis.daya > 0) tembakSambilJalan(w)
        w.diKapal?.let { w.x = it.x; w.y = it.y; w.arah = it.arah; return }
        if (w.jalur.isEmpty() && !w.lelap && daratan(w) < 0) keluarDariPagar(w)
        if (w.masukKe != null || w.lindung && !w.lelap) {
            if (w.jalur.isEmpty()) pertahanan.menujuBangunan(w)
        } else if (w.naikKe != null) {
            pelayaran.majukanNaik(w, detik)
        } else if (w.mendarat >= 0) {
            if (w.jalur.isEmpty()) pelayaran.majukanTurun(w, detik)
        } else if (!bertarung(w, detik)) {
            if (w.tujuanSergap >= 0) sergap(w, detik)
            if (w.jalur.isEmpty()) {
                kerjakan(w, detik)
                jaga(w)
                if (w.tempur && berpos(w) && !w.menyerbu && !w.bertempur) pulang(w)
            }
        }
        if (w.jalur.isNotEmpty()) { w.bekerja = false; w.membangun = false } else if (!w.bertempur) w.lari = 0f
        val dari = petak(w)
        langkahkan(w, detik * laju(w))
        lewatPintu(w, dari)
        // Jejak warga menjadi bahan tukang memilih jalan baru.
        if ((!w.prajurit || w.jenis == JenisUnit.PEDAGANG) && !w.pegawai) petak(w).let { if (it != dari) kota.injak(w.pihak, it) }
    }

    /** Majukan [w] sejauh [jarak] petak di sepanjang jalurnya. */
    internal fun langkahkan(w: Warga, jarak: Float) {
        var sisa = jarak
        while (sisa > 0f && w.jalur.isNotEmpty()) {
            val (tx, ty) = w.jalur.first()
            val jauh = hypot(tx - w.x, ty - w.y)
            if (jauh > 0.001f) {
                w.arah = arahKe(tx - w.x, ty - w.y)
                w.tempuh += minOf(jauh, sisa)
                w.lari += minOf(jauh, sisa)
            }
            if (jauh <= sisa) {
                w.x = tx; w.y = ty
                w.jalur.removeFirst()
                sisa -= jauh
            } else {
                w.x += (tx - w.x) / jauh * sisa
                w.y += (ty - w.y) / jauh * sisa
                sisa = 0f
            }
        }
    }

    /** Ruas [b] yang baru jadi bisa mengurung seseorang di antara pohon: ia melangkah keluar ke sisi kotanya. */
    private fun bebaskanYangTerkurung(b: Bangunan) {
        val cari = pencari[b.pihak]
        val rumah = kota.pintu(pihak[b.pihak].candi)?.let(cari::nomorDaratan) ?: return
        for (w in pihak[b.pihak].unit) {
            if (w.jenis.laut || w.tidur || hypot(w.x - b.x - 0.5f, w.y - b.y - 0.5f) > JARI_KURUNG) continue
            val nomor = daratan(w)
            if (nomor < 0 || nomor == rumah) continue
            val petak = (-3..3).flatMap { dy -> (-3..3).map { dx -> floor(w.x).toInt() + dx to floor(w.y).toInt() + dy } }.filter { (x, y) -> cari.bisa(x, y) }
            if (petak.count { (x, y) -> cari.nomorDaratan(y * peta.lebar + x) == nomor } > PETAK_KURUNG) continue
            val (x, y) = petak.filter { (x, y) -> cari.nomorDaratan(y * peta.lebar + x) == rumah }.minByOrNull { (x, y) -> hypot(x + 0.5f - w.x, y + 0.5f - w.y) } ?: continue
            w.jalur.clear()
            w.jalur.add(x + 0.5f to y + 0.5f)
        }
    }

    /** Petak tempatnya berdiri baru saja ditutup pagar: melangkah ke petak terbuka terdekat, sisi dalam kota lebih dulu. */
    private fun keluarDariPagar(w: Warga) {
        val cari = pencari[w.pihak]
        val rumah = pihak[w.pihak].gedung.firstOrNull()?.let(kota::pintu)?.let(cari::nomorDaratan)
        val px = floor(w.x).toInt()
        val py = floor(w.y).toInt()
        val (x, y) = (-2..2).flatMap { dy -> (-2..2).map { dx -> px + dx to py + dy } }
            .filter { (x, y) -> cari(w).bisa(x, y) }
            .minByOrNull { (x, y) ->
                hypot(x + 0.5f - w.x, y + 0.5f - w.y) + if (cari.nomorDaratan(y * peta.lebar + x) == rumah) 0f else 1f
            } ?: return
        w.jalur.add(x + 0.5f to y + 0.5f)
    }

    /**
     * Yang sudah berhenti tidak menumpuk di satu titik: yang senggang melangkah ke petak kosong
     * terdekat, yang sedang bekerja atau bertarung bergeser sedikit tanpa meninggalkan tugasnya.
     */
    private fun renggangkan(detik: Float) {
        val diam = ArrayList<Warga>()
        for (s in pihak) for (w in s.unit) if (w.jalur.isEmpty() && !w.tidur && w.nyawa > 0) diam.add(w)
        kerapatan.tumpukan(diam) { a, b, nomorB ->
            // Salah satunya bisa saja sudah disuruh menepi pada pasangan sebelumnya.
            if (a.jalur.isEmpty() && b.jalur.isEmpty()) {
                val ngalah = if (senggang(b)) b else if (senggang(a)) a else null
                if (ngalah == null || !menepi(ngalah, diam)) {
                    val (dx, dy) = kerapatan.arahJauh(a, b, nomorB)
                    val langkah = Kerapatan.LAJU_GESER * detik
                    val bergeser = geserkan(a, dx * langkah, dy * langkah)
                    if (!geserkan(b, -dx * langkah, -dy * langkah) && !bergeser) {
                        // Terjepit: coba menyamping.
                        geserkan(b, dy * langkah, -dx * langkah)
                    }
                }
            }
        }
    }

    /** Diperintah manusia, bukan komputer atau penjaga. */
    private fun manusia(w: Warga) = pihak[w.pihak].manusia

    /** Kembali sendiri ke pos jaganya: pasukan komputer, dan semua anjing penjaga. */
    private fun berpos(w: Warga) = w.jenis == JenisUnit.ANJING || !manusia(w)

    private fun senggang(w: Warga) = if (w.prajurit) !w.bertempur && w.masukKe == null && w.tugas == null && w.naikKe == null && w.mendarat < 0 else diam(w)

    /** Tepat di atas kawan yang sedang berhenti; yang hanya sedikit rapat cukup bergeser sesudahnya. */
    private fun bertumpuk(w: Warga) = pihak[w.pihak].unit.any { o ->
        o !== w && o.jalur.isEmpty() && !o.tidur && o.nyawa > 0 && hypot(o.x - w.x, o.y - w.y) < if (w.jenis.laut) Kerapatan.JARAK_TUMPUK_KAPAL else Kerapatan.JARAK_TUMPUK
    }

    /** Berjalan ke petak terdekat yang benar-benar lowong. false bila sekelilingnya penuh. */
    private fun menepi(w: Warga, diam: List<Warga>): Boolean {
        kerapatan.catat(pihak) { it === w }
        val t = cari(w).tujuanSekitar(floor(w.x).toInt(), floor(w.y).toInt(), daratan(w), 1) { p ->
            val x = p % peta.lebar
            val y = p / peta.lebar
            kerapatan.lapang(p, w.jenis) && !peta.adaGerbang(x, y) &&
                diam.none { it !== w && it.jalur.isEmpty() && kerapatan.terlaluRapat(x + 0.5f, y + 0.5f, w.jenis, it) }
        }.firstOrNull() ?: return false
        if (hypot(t % peta.lebar + 0.5f - w.x, t / peta.lebar + 0.5f - w.y) > JARI_MENEPI) return false
        tuju(w, t)
        // Dekat di peta, tetapi di balik tembok.
        if (w.jalur.size > JARI_MENEPI * 2) { w.jalur.clear(); return false }
        // Penjaga lawan pindah pos, supaya tidak bolak-balik ke tempat yang sudah terisi. Yang posnya jauh hanya lewat.
        if (hypot(w.posX - w.x, w.posY - w.y) <= JARI_MENEPI) {
            w.posX = t % peta.lebar + 0.5f
            w.posY = t / peta.lebar + 0.5f
        }
        return w.jalur.isNotEmpty()
    }

    /** Geser sedikit selama tugasnya masih bisa dikerjakan dari tempat baru. */
    private fun geserkan(w: Warga, dx: Float, dy: Float): Boolean {
        val x = w.x + dx
        val y = w.y + dy
        val lama = petak(w)
        val tx = floor(x).toInt()
        val ty = floor(y).toInt()
        if (ty * peta.lebar + tx != lama) {
            val cari = cari(w)
            if (!cari.bisa(tx, ty) || !peta.tembusPagar(lama % peta.lebar, lama / peta.lebar, tx, ty)) return false
            // Serong tidak memotong sudut yang tertutup.
            if (!cari.bisa(tx, lama / peta.lebar) || !cari.bisa(lama % peta.lebar, ty)) return false
            val u = w.incaran
            val g = w.incaranGedung
            val l = w.ladang
            val boleh = when {
                u != null -> true
                g != null -> abs(tx - g.x) <= g.setengahX + 1 && abs(ty - g.y) <= g.setengahY + 1 || w.jenis.jarakJauh
                l != null && diDalam(w, l) -> abs(tx - l.x) <= l.setengahX && abs(ty - l.y) <= l.setengahY
                else -> false
            }
            if (!boleh) return false
        }
        val u = w.incaran
        if (u != null && w.menyerang && hypot(u.x - x, u.y - y) > maxOf(jangkauan(w) - 0.1f, hypot(u.x - w.x, u.y - w.y))) return false
        w.x = x
        w.y = y
        return true
    }

    /**
     * [o] terlalu jauh dari pos jaga [w] untuk dikejar. Yang sudah dalam jangkauan tetap dilawan, supaya
     * penjaga yang sedang pulang tidak diam saja di depan lawannya.
     */
    private fun diLuarPos(w: Warga, o: Warga) = w.prajurit && !w.menyerbu && berpos(w) &&
        hypot(o.x - w.posX, o.y - w.posY) > (if (w.jenis == JenisUnit.ANJING) Sandi.JARAK_KEJAR else JARAK_KEJAR) && hypot(o.x - w.x, o.y - w.y) > jangkauan(w)

    /** Kejar atau pukul sasaran. false bila [w] tidak punya sasaran. */
    private fun bertarung(w: Warga, detik: Float): Boolean {
        w.incaran?.let {
            val terlaluJauh = diLuarPos(w, it)
            // Yang mencegat sambil lewat tidak terpancing jauh dari jalannya.
            val terpancing = !w.sergapX.isNaN() && hypot(it.x - w.sergapX, it.y - w.sergapY) > JARAK_SERGAP
            if (it.nyawa <= 0 || it.tidur || it.tersembunyi(w.pihak) || it.tersamar(w.pihak) || !bermusuhan(w.pihak, it.pihak) || !cocok(w, it) || terlaluJauh || terpancing || !terjangkau(w, it) && !terpanah(w, it) && !terbidik(w, it)) {
                // Sasarannya tumbang di tengah kerumunan: ayunannya diteruskan ke lawan di sebelahnya.
                w.incaran = if (it.nyawa <= 0 && w.menyerang && w.prajurit) lawanSejangkau(w) else null
                w.petakKejar = -1
                w.jalur.clear()
                // Yang memancing dibiarkan pergi; tidak langsung dikejar lagi.
                if (terpancing) w.jedaTengok = 3f
            }
        }
        // Pemburu ikut pulang saat waktunya tidur, lalu mencari rusa lagi esok paginya.
        if (w.melempar && waktuTidur && w.begadang != hari) {
            w.incaran = null
            w.sasaran = petak(w)
            w.jalur.clear()
        }
        if (w.incaran == null) w.sergapX = Float.NaN
        w.incaranAsal?.let {
            // Pagarnya sudah jebol, olehnya atau oleh kawannya: teruskan ke sasaran semula.
            if (it.runtuh) w.incaranAsal = null
            else if (w.incaranGedung?.runtuh == true || !terhalang(w, it)) {
                w.incaranGedung = it
                w.incaranAsal = null
                w.petakKejar = -1
                w.jalur.clear()
            }
        }
        if (w.incaranGedung?.runtuh == true) {
            w.incaranGedung = null
            w.petakKejar = -1
            w.jalur.clear()
        }
        val u = w.incaran
        val g = if (u == null) w.incaranGedung else null
        if (u == null && g == null) { w.menyerang = false; return false }
        val dekat = if (u != null) {
            // Sekali sudah memukul, jangkauannya sedikit lebih longgar supaya animasinya tidak putus-putus.
            hypot(u.x - w.x, u.y - w.y) <= jangkauan(w) ||
                w.jalur.isEmpty() && bersebelahan(w, floor(u.x).toInt(), floor(u.y).toInt(), 0, 0)
        } else bersebelahan(w, g!!) || w.jenis.jarakJauh && jarakKe(w, g) <= jangkauan(w)
        // Sudah dalam jangkauan tetapi tepat di atas orang lain: maju terus sampai ke tempatnya sendiri.
        if (dekat && (w.jalur.isEmpty() || !bertumpuk(w))) {
            w.jalur.clear()
            w.petakKejar = -1
            // Mulai dari ancang-ancang, bukan dari pose menghantam.
            if (!w.menyerang) w.lamaSerang = minOf(AWAL_SERANG * w.jedaSerang, w.jedaSerang - w.pulihSerang)
            w.menyerang = true
            val dx = (u?.x ?: (g!!.x + 0.5f)) - w.x
            val dy = (u?.y ?: (g!!.y + 0.5f)) - w.y
            // Tepat setitik dengan lawannya: tetap menghadap ke arah semula.
            if (hypot(dx, dy) > 0.05f) w.arah = arahKe(dx, dy)
            w.lamaSerang += detik
            if (w.lamaSerang >= w.jedaSerang) {
                w.lamaSerang -= w.jedaSerang
                w.pulihSerang = w.jedaSerang
                when {
                    w.jenis == JenisUnit.DUKUN -> sihir.rapal(w, u!!)
                    w.jenis == JenisUnit.TELIK_SANDI -> sandi.susup(w, g!!)
                    w.jenis.jarakJauh || w.melempar -> lepasPanah(w, u, g)
                    u != null -> { lukai(u, w); if (w.jenis == JenisUnit.GAJAH) injak(w, u) else if (w.jenis.khas != null) sapu(w, u) }
                    else -> gempur(g!!, w)
                }
                w.lari = 0f
                if (w.tabuh < Khas.TABUH_PENUH && (w.jenis.khas?.giat ?: 0f) > 0f) w.tabuh++
            }
            return true
        }
        w.menyerang = false
        w.lamaSerang = 0f
        w.tunda -= detik
        val x = if (u != null) floor(u.x).toInt() else g!!.x
        val y = if (u != null) floor(u.y).toInt() else g!!.y
        val sasaran = y * peta.lebar + x
        // Yang barusan tidak kebagian tempat menunggu sebentar sebelum mencari lagi.
        if (w.jalur.isEmpty() && w.petakKejar != TANPA_TEMPAT || sasaran != w.petakKejar && w.tunda <= 0f) {
            // Kapal, dan pemanah yang membidik kapal, cukup mendekat sampai jarak tembaknya.
            val t = if (w.jenis.laut || u?.jenis?.laut == true && w.jenis.jarakJauh) tempatBidik(w, x, y, g?.setengahX ?: 0, g?.setengahY ?: 0)
                else tempatBerdiri(w, x, y, g?.setengahX ?: 0, g?.setengahY ?: 0)
                // Pemanah cukup sampai dalam jarak tembak walau sekeliling sasaran sudah penuh.
                ?: if (w.jenis.jarakJauh) pencari[w.pihak].tujuanSekitar(x, y, daratan(w), 1).firstOrNull() else null
            if (t == null && w.jenis.laut) {
                // Sasarannya terlalu jauh dari laut.
                w.incaran = null
                w.incaranGedung = null
            } else if (t == null && w.jenis == JenisUnit.TELIK_SANDI && terhalang(w, g!!)) {
                // Semua gerbangnya tertutup, dan ia tidak bisa merobohkan pagar.
                w.incaranGedung = null
            } else if (t == null && g != null && terhalang(w, g)) {
                // Tidak ada jalan ke sana: robohkan dulu pagar yang menghalangi.
                val pagar = penghalang(w, g)
                if (pagar != null) w.incaranAsal = g
                w.incaranGedung = pagar
            } else if (t == null) {
                w.tunda = JEDA_ANTRE
                w.petakKejar = TANPA_TEMPAT
                if (g != null) mendekat(w, g)
            } else {
                w.petakKejar = sasaran
                w.tunda = JEDA_KEJAR
                tuju(w, t)
            }
        }
        return true
    }

    /** Sekeliling [b] sudah penuh kawan: pindah ke ruas pagar sebelahnya, atau menunggu giliran di dekatnya. */
    private fun mendekat(w: Warga, b: Bangunan) {
        val asal = w.incaranAsal
        if (asal != null) {
            val lain = penghalang(w, asal)
            if (lain != null && lain !== b && tempatBerdiri(w, lain.x, lain.y, lain.setengahX, lain.setengahY) != null) {
                w.incaranGedung = lain
                return
            }
        }
        if (w.jalur.isNotEmpty() || jarakKe(w, b) <= JARAK_ANTRE) return
        kerapatan.catat(pihak) { it === w }
        cari(w).tujuanSekitar(b.x, b.y, daratan(w), 1) { kerapatan.lapang(it, w.jenis) }.firstOrNull()?.let { tuju(w, it) }
    }

    /** Semua sisi [b] tertutup bagi [w], mis. oleh pagar; bukan sekadar penuh orang. */
    internal fun terhalang(w: Warga, b: Bangunan): Boolean {
        val asal = daratan(w)
        if (bersebelahan(w, b) || asal < 0) return false
        for (dy in -b.setengahY - 1..b.setengahY + 1) for (dx in -b.setengahX - 1..b.setengahX + 1) {
            if (abs(dx) <= b.setengahX && abs(dy) <= b.setengahY) continue
            val x = b.x + dx
            val y = b.y + dy
            if (x in 0 until peta.lebar && y in 0 until peta.tinggi && pencari[w.pihak].nomorDaratan(y * peta.lebar + x) == asal) return false
        }
        return true
    }

    /** Ruas pagar lawan yang paling mudah ditembus [w] dalam perjalanan ke [b]: dekat, tipis, atau sudah retak. */
    private fun penghalang(w: Warga, b: Bangunan): Bangunan? = pihak[b.pihak].gedung
        .filter { it !== b && it.jenis.pertahanan && it.selesai && !it.runtuh }
        .sortedBy {
            hypot(it.x + 0.5f - w.x, it.y + 0.5f - w.y) + 1.5f * hypot((it.x - b.x).toFloat(), (it.y - b.y).toFloat()) +
                it.nyawa / it.jenis.tahan / NYAWA_SEPETAK
        }
        .filterTo(ArrayList()) { !terhalang(w, it) }
        .let { ruas -> ruas.take(RUAS_DICOBA).firstOrNull { tempatBerdiri(w, it.x, it.y, 0, 0) != null } ?: ruas.firstOrNull() }

    /** Bisa menyerang [b]: jalannya terbuka, atau hanya terhalang pagar yang bisa dirobohkan; bagi kapal, cukup dekat dari laut. */
    internal fun bisaDiserbu(w: Warga, b: Bangunan) =
        if (w.jenis.laut) w.tempur && tempatBidik(w, b.x, b.y, b.setengahX, b.setengahY) != null else !terhalang(w, b) || penghalang(w, b) != null

    /** Jarak serang; sekali sudah memukul sedikit lebih longgar supaya animasinya tidak putus-putus. */
    private fun jangkauan(w: Warga) = maxOf(if (w.melempar) Rimba.JANGKAU_LEMBING else w.jenis.jangkau, JANGKAUAN) + if (w.menyerang) JANGKAUAN_LEPAS - JANGKAUAN else 0f

    /** Jarak ke tepi bangunan terdekat. */
    private fun jarakKe(w: Warga, b: Bangunan) = hypot(
        maxOf(0f, abs(w.x - b.x - 0.5f) - b.setengahX - 0.5f), maxOf(0f, abs(w.y - b.y - 0.5f) - b.setengahY - 0.5f),
    )

    private fun tingkatIlmu(w: Warga, i: Ilmu) = if (w.prajurit && !w.jenis.liar) pihak[w.pihak].ilmu[i.ordinal] else 0

    /** Kerusakan satu serangan sesudah keunggulan jenis, tempaan bengkel, dan satuan khas; paling sedikit 1. */
    internal fun kerusakan(penyerang: Warga, korban: Warga): Int = if (korban.jenis == JenisUnit.RUSA) Rimba.DAYA_LEMBING + penyerang.tingkat
    // Telik sandi yang tertangkap anjing tidak sempat lari.
    else if (penyerang.jenis == JenisUnit.ANJING && korban.jenis == JenisUnit.TELIK_SANDI) korban.nyawaPenuh else maxOf(
        1,
        (penyerang.daya * penyerang.jenis.unggul(korban.jenis) * seranganKhas(penyerang, korban) * tahananKhas(korban, penyerang.jenis.jarakJauh) *
            (1f + Ilmu.BILAH_PER_TINGKAT * tingkatIlmu(penyerang, Ilmu.BILAH)) *
            (1f - Ilmu.PERISAI_PER_TINGKAT * tingkatIlmu(korban, Ilmu.PERISAI))).roundToInt(),
    )

    /** Satuan khas kerajaan [w]; hewan liar tidak punya. */
    private fun satuanKhas(w: Warga) = pihak.getOrNull(w.pihak)?.satuanKhas

    /** Pengali serangan [w] dari kemampuannya sendiri, kawan yang menyemangatinya, dan lawan yang menggentarkannya. */
    private fun seranganKhas(w: Warga, korban: Warga): Float {
        var n = 1f
        w.jenis.khas?.let { k ->
            if (korban.nyawa >= korban.nyawaPenuh) n *= k.utuh
            if (korban.nyawa * 2 <= korban.nyawaPenuh) n *= k.sekarat
            if (w.lari >= Khas.JARAK_TERJANG) n *= k.terjang
            n *= 1f + k.amuk * (1f - w.nyawa.toFloat() / w.nyawaPenuh).coerceIn(0f, 1f)
        }
        satuanKhas(w)?.let { if (it.khas!!.semangat != 1f && didampingi(w, it, w.pihak)) n *= it.khas.semangat }
        if (disemangati(w)) n *= Datu.SEMANGAT
        if (!w.jenis.liar) n *= kesaktian.serangan(w.pihak, w.x, w.y)
        satuanKhas(korban)?.let { if (it.khas!!.gentar != 1f && didampingi(w, it, korban.pihak)) n *= it.khas.gentar }
        return n
    }

    /** Datunya sendiri berada di dekat [w]. */
    fun disemangati(w: Warga): Boolean {
        val d = pihak.getOrNull(w.pihak)?.datu ?: return false
        return d !== w && w.tempur && d.nyawa > 0 && d.diKapal == null && d.didalam == null && hypot(d.x - w.x, d.y - w.y) <= Datu.JARI
    }

    /** Pengali kerusakan yang diterima [w] dari kemampuannya sendiri dan kawan yang melindunginya. */
    private fun tahananKhas(w: Warga, jauh: Boolean): Float {
        var n = 1f
        w.jenis.khas?.let { k ->
            if (jauh) n *= k.tahanPanah
            if (k.tahanHutan != 1f && diHutan(w)) n *= k.tahanHutan
            if (k.tahanKota != 1f && pihak[w.pihak].gedung.any { it.selesai && !it.runtuh && jarakKe(w, it) <= Khas.JARI_KOTA }) n *= k.tahanKota
        }
        satuanKhas(w)?.let { if (it.khas!!.lindungi != 1f && didampingi(w, it, w.pihak)) n *= it.khas.lindungi }
        if (!w.jenis.liar) n *= kesaktian.tahanan(w.pihak, w.x, w.y)
        return n
    }

    /** Ada [jenis] lain milik pihak [nomor] di dekat [w]. */
    private fun didampingi(w: Warga, jenis: JenisUnit, nomor: Int): Boolean {
        sekitar(w.x, w.y, Khas.JARI_PENGARUH) { o ->
            if (o !== w && o.jenis == jenis && o.pihak == nomor && o.nyawa > 0 && !o.tidur && hypot(o.x - w.x, o.y - w.y) <= Khas.JARI_PENGARUH) return true
        }
        return false
    }

    private fun diHutan(w: Warga) = peta.medan(w.x.toInt(), w.y.toInt()) == Medan.HUTAN

    /** Pemanah bisa mengenai lawan di balik pagar. */
    private fun terpanah(w: Warga, o: Warga) = w.jenis.jarakJauh && hypot(o.x - w.x, o.y - w.y) <= jangkauan(w)

    /**
     * Petak terdekat bagi [w] yang membuat persegi panjang berpusat (x, y) berjari [rx], [ry] masuk
     * jarak tembaknya; yang lowong didahulukan. null bila tidak ada.
     */
    private fun tempatBidik(w: Warga, x: Int, y: Int, rx: Int, ry: Int): Int? {
        val cari = cari(w)
        val nomor = daratan(w)
        val jangkau = w.jenis.jangkau - SISA_BIDIK
        val r = jangkau.toInt() + 1
        kerapatan.catat(pihak) { it === w }
        var terbaik: Int? = null
        var nilai = Float.MAX_VALUE
        for (ty in maxOf(0, y - ry - r)..minOf(peta.tinggi - 1, y + ry + r)) for (tx in maxOf(0, x - rx - r)..minOf(peta.lebar - 1, x + rx + r)) {
            val t = ty * peta.lebar + tx
            if (cari.nomorDaratan(t) != nomor || hypot(maxOf(0, abs(tx - x) - rx) + 0f, maxOf(0, abs(ty - y) - ry) + 0f) > jangkau) continue
            val jarak = hypot(tx + 0.5f - w.x, ty + 0.5f - w.y) + if (kerapatan.lapang(t, w.jenis)) 0f else 20f
            if (jarak < nilai) { nilai = jarak; terbaik = t }
        }
        return terbaik
    }

    /** Dari darat ke laut atau sebaliknya: ada tempat yang bisa dicapai [w] untuk menembak [o]. */
    private fun terbidik(w: Warga, o: Warga): Boolean {
        if (!w.jenis.jarakJauh || w.jenis.laut == o.jenis.laut) return false
        val cari = cari(w)
        val nomor = daratan(w)
        val jangkau = w.jenis.jangkau - SISA_BIDIK
        val r = jangkau.toInt() + 1
        val ox = o.x.toInt()
        val oy = o.y.toInt()
        for (dy in -r..r) for (dx in -r..r) {
            if (ox + dx !in 0 until peta.lebar || oy + dy !in 0 until peta.tinggi || hypot(dx + 0f, dy + 0f) > jangkau) continue
            if (cari.nomorDaratan((oy + dy) * peta.lebar + ox + dx) == nomor) return true
        }
        return false
    }

    /** Bisakah [w] melukai [o] sekarang atau sesudah mendekat; kapal di lepas pantai hanya bisa dipanah. */
    internal fun bisaMelawan(w: Warga, o: Warga) = (w.jenis.daya > 0 || w.jenis == JenisUnit.DUKUN) && !w.jenis.dagang && cocok(w, o) && (terjangkau(w, o) || terpanah(w, o) || terbidik(w, o))

    /** [o] termasuk yang bisa dilawan [w]: dukun hanya menyihir yang bisa disihir, anjing tidak melawan kapal dan harimau, dan yang sedang dibebaskan tabib dibiarkan. */
    private fun cocok(w: Warga, o: Warga) = !pengobatan.gencatan(w, o) && when (w.jenis) {
        JenisUnit.DUKUN -> sihir.bisa(w, o)
        JenisUnit.ANJING -> !o.jenis.laut && !o.jenis.liar
        else -> true
    }

    /** Tidak melawan sendiri: dukun yang sudah mengendalikan seseorang tidak melepasnya tanpa disuruh. */
    private fun puas(w: Warga) = w.jenis == JenisUnit.DUKUN && w.kendalian != null

    internal fun panahMenara(b: Bangunan, u: Warga, nomor: Int) {
        val x = b.x + 0.5f
        val y = b.y + 0.5f
        catat(Bunyi.PANAH, x, y, b.pihak)
        // Dilepas beruntun, tidak serempak.
        val lama = maxOf(0.12f, hypot(u.x - x, u.y - y) / LAJU_PANAH)
        terbang.add(Panah(x, y, null, u, null, u.x, u.y, b).also { it.lama = lama; it.terbang = -0.09f * nomor })
    }

    /** Panah [w] ke [sasaran] atau [g]; bila sasaran itu sudah pasti tumbang, yang di dekatnya yang dibidik. */
    private fun lepasPanah(w: Warga, sasaran: Warga?, g: Bangunan?) {
        val u = if (sasaran != null && akanGugur(sasaran)) lawanSejangkau(w, sasaran) ?: sasaran else sasaran
        val x = u?.x ?: (g!!.x + 0.5f)
        val y = u?.y ?: (g!!.y + 0.5f)
        catat(if (w.jenis == JenisUnit.JUNG_PERANG || w.jenis.dagang) Bunyi.CETBANG else Bunyi.PANAH, w.x, w.y, w.pihak)
        terbang.add(Panah(w.x, w.y, w, u, g, x, y).also { it.lama = maxOf(0.12f, hypot(x - w.x, y - w.y) / LAJU_PANAH) })
    }

    /** Kapal dagang bermeriam menembak lawan bersenjata yang mendekat, tanpa berhenti berlayar. */
    private fun tembakSambilJalan(w: Warga) {
        if (w.pulihSerang > 0f) return
        val o = lawanSejangkau(w)?.takeIf { it.tempur } ?: return
        lepasPanah(w, o, null)
        w.pulihSerang = w.jenis.jeda
    }

    private fun lukaPanah(p: Panah, korban: Warga) =
        if (p.menara != null) lukaMenara(p.menara, korban) else kerusakan(p.penyerang!!, korban)

    /** Anak panah yang sudah melayang ke [u] cukup untuk menumbangkannya. */
    internal fun akanGugur(u: Warga) =
        terbang.isNotEmpty() && terbang.sumOf { if (it.sasaran === u) lukaPanah(it, u) else 0 } >= u.nyawa

    /**
     * Lawan yang bisa langsung diserang [w] dari tempatnya berdiri; yang bersenjata didahulukan.
     * Selagi merobohkan bangunan hanya yang bersenjata. [dekat] = sasaran semula seorang pemanah:
     * dicari yang terdekat dengannya dan belum pasti tumbang.
     */
    private fun lawanSejangkau(w: Warga, dekat: Warga? = null): Warga? {
        if (puas(w)) return null
        val jangkau = jangkauan(w)
        val pusat = dekat ?: w
        var pilihan: Warga? = null
        var nilai = Float.MAX_VALUE
        lawanSekitar(w.pihak, w.x, w.y, jangkau) { o, _ ->
            if ((o.tempur || w.incaranGedung == null) && cocok(w, o) && (w.jenis.jarakJauh || terjangkau(w, o)) && (dekat == null || !akanGugur(o))) {
                val n = hypot(o.x - pusat.x, o.y - pusat.y) + if (o.tempur) 0f else jangkau
                if (n < nilai || n == nilai && o.id < pilihan!!.id) { nilai = n; pilihan = o }
            }
        }
        return pilihan
    }

    /**
     * Panah mengikuti sasarannya dan melukai satu orang saat tiba. Bila sasarannya keburu gugur atau
     * masuk bangunan, yang kena ialah lawan yang berdiri bertumpuk di titik itu, kalau ada.
     */
    private fun terbangkanPanah(detik: Float) {
        if (terbang.isEmpty()) return
        for (p in terbang) {
            p.sasaran?.let { p.x1 = it.x; p.y1 = it.y }
            p.terbang += detik
            if (p.terbang < p.lama) continue
            if (p.pecah) percik(p)
            if (p.sasaran == null) {
                gempur(p.gedung!!, p.penyerang!!)
                continue
            }
            // Sasarannya bisa berganti pihak selagi panahnya melayang.
            val pemilik = p.menara?.pihak ?: p.penyerang!!.pihak
            var kena = p.sasaran.takeIf { it.nyawa > 0 && !it.tidur && bermusuhan(pemilik, it.pihak) }
            if (kena == null) {
                var nilai = JARI_PANAH
                sekitar(p.x1, p.y1, JARI_PANAH) { o ->
                    val jarak = hypot(o.x - p.x1, o.y - p.y1)
                    if (o.pihak == p.sasaran.pihak && bermusuhan(pemilik, o.pihak) && o.nyawa > 0 && !o.tidur && jarak <= nilai && (jarak < nilai || o.id < (kena?.id ?: Int.MAX_VALUE))) { nilai = jarak; kena = o }
                }
            }
            val korban = kena ?: continue
            if (p.menara != null) lukaiOlehMenara(korban, p.menara) else lukai(korban, p.penyerang!!)
        }
        terbang.removeAll { it.terbang >= it.lama }
    }

    /** Pecahan peluru cetbang melukai lawan di sekitar titik jatuhnya. */
    private fun percik(p: Panah) {
        val kapal = p.penyerang!!
        val dekat = ArrayList<Warga>()
        lawanSekitar(kapal.pihak, p.x1, p.y1, JenisUnit.JARI_LEDAK) { o, _ -> if (o !== p.sasaran) dekat.add(o) }
        for (o in dekat) lukai(o, kapal, JenisUnit.BAGIAN_LEDAK)
    }

    /**
     * Terjangan gajah: semua lawan lain di sekitar sasaran, atau tepat di bawah kaki gajahnya, terluka
     * sekali menurut jaraknya. Yang bertumpuk setitik terkena sama berat.
     */
    private fun injak(gajah: Warga, sasaran: Warga) {
        val dekat = ArrayList<Warga>()
        lawanSekitar(gajah.pihak, gajah.x, gajah.y, JenisUnit.JARI_INJAK * 2 + JANGKAUAN_LEPAS) { o, _ -> if (o !== sasaran && !o.jenis.laut) dekat.add(o) }
        for (o in dekat) {
            val jarak = minOf(hypot(o.x - sasaran.x, o.y - sasaran.y), hypot(o.x - gajah.x, o.y - gajah.y) + JenisUnit.INTI_INJAK)
            val bagian = JenisUnit.bagianInjak(jarak)
            if (bagian > 0f) lukai(o, gajah, bagian)
        }
    }

    /** Ayunan senjata yang ikut mengenai lawan di sebelah sasarannya. */
    private fun sapu(w: Warga, sasaran: Warga) {
        val bagian = w.jenis.khas!!.ayun
        if (bagian <= 0f) return
        val dekat = ArrayList<Warga>()
        lawanSekitar(w.pihak, sasaran.x, sasaran.y, Khas.JARI_AYUN) { o, _ -> if (o !== sasaran && !o.jenis.laut) dekat.add(o) }
        for (o in dekat) lukai(o, w, bagian)
    }

    /** Racun melukai sekali tiap detik; yang gugur karenanya terhitung kemenangan penyumpitnya. */
    private fun keracunan(w: Warga, detik: Float) {
        val sebelum = ceil(w.racun).toInt()
        w.racun = maxOf(0f, w.racun - detik)
        if (ceil(w.racun).toInt() < sebelum) {
            kurangi(w, w.dayaRacun)
            if (w.nyawa <= 0) w.racunDari?.let { menang(it, w) }
        }
        if (w.racun <= 0f || w.nyawa <= 0) { w.racun = 0f; w.racunDari = null }
    }

    /** [w] baru saja menumbangkan [korban]. */
    private fun menang(w: Warga, korban: Warga) {
        if (w.jenis.liar) return
        pihak[w.pihak].catatan.catatKemenangan(korban)
        // Bawaan pedagang yang dicegat menjadi rampasan.
        if (korban.jenis.dagang && korban.jenisMuatan == Sumber.EMAS) pihak[w.pihak].terima(Sumber.EMAS, korban.muatan)
        if (!korban.tempur && (!korban.pegawai || korban.tukang) || korban.jenis == JenisUnit.ANJING) return
        naikkanPangkat(w)
        val k = w.jenis.khas ?: return
        if (k.upeti > 0) pihak[w.pihak].terima(Sumber.EMAS, k.upeti)
        if (k.pulihMenang > 0f && w.nyawa > 0) w.nyawa = minOf(w.nyawaPenuh, w.nyawa + (w.nyawaPenuh * k.pulihMenang).roundToInt())
    }

    private fun lukaMenara(b: Bangunan, korban: Warga) = (pertahanan.daya(b) * kesaktian.serangan(b.pihak, b.x + 0.5f, b.y + 0.5f) * tahananKhas(korban, true) * (if (korban.jenis.laut) MENARA_KE_KAPAL else JenisUnit.PEMANAH.unggul(korban.jenis)) *
        (1f - Ilmu.PERISAI_PER_TINGKAT * tingkatIlmu(korban, Ilmu.PERISAI))).roundToInt()

    private fun lukaiOlehMenara(korban: Warga, b: Bangunan) {
        if (!bermusuhan(korban.pihak, b.pihak)) return
        kurangi(korban, lukaMenara(b, korban))
        if (korban.nyawa <= 0) pihak[b.pihak].catatan.catatKemenangan(korban)
        if (korban.jenis.liar) return rimba.terluka(korban, null)
        if (korban.nyawa <= 0 || b.runtuh || !korban.tempur || korban.jenis.khusus) return
        // Pasukan yang sedang tidak disuruh apa-apa mendatangi menaranya.
        if (korban.bertempur || korban.mundur || korban.masukKe != null || korban.naikKe != null || korban.berjalan && manusia(korban)) return
        if (if (korban.jenis.laut) bisaDiserbu(korban, b) else bisaDidatangi(korban, b)) korban.incaranGedung = b
    }

    internal fun lukai(korban: Warga, penyerang: Warga, bagian: Float = 1f) {
        // Panah yang dilepas sebelum berdamai tidak lagi melukai.
        if (korban.nyawa <= 0 || korban.tidur || !bermusuhan(korban.pihak, penyerang.pihak)) return
        if (korban.jenis.liar) {
            kurangi(korban, (kerusakan(penyerang, korban) * bagian).roundToInt())
            if (korban.nyawa <= 0) menang(penyerang, korban)
            return rimba.terluka(korban, penyerang)
        }
        val mengejutkan = menyergap(penyerang)
        if (mengejutkan) pihak[penyerang.pihak].catatan.sergapan++
        ungkap(penyerang)
        if (tertangkis(korban, penyerang)) catat(Bunyi.PUKUL, korban.x, korban.y, korban.pihak)
        else {
            kurangi(korban, (kerusakan(penyerang, korban) * bagian * if (mengejutkan) Sergapan.DAYA else 1f).roundToInt())
            if (korban.nyawa <= 0) { menang(penyerang, korban); return }
            // Digigit: mantranya harus diulang dari awal.
            if (penyerang.jenis == JenisUnit.ANJING && korban.jenis == JenisUnit.DUKUN) korban.lamaSerang = 0f
            penyerang.jenis.khas?.let { k ->
                if (k.racun > 0 && !korban.jenis.laut) {
                    korban.racun = Khas.LAMA_RACUN
                    korban.dayaRacun = k.racun + penyerang.tingkat / 2
                    korban.racunDari = penyerang
                }
                if (k.menahan) korban.tertahan = Khas.LAMA_TERTAHAN
            }
        }
        // Panah bisa datang dari pemanah yang sudah gugur.
        if (penyerang.nyawa <= 0) return
        // Balas: lawan selalu; unit pemain hanya bila tidak sedang diperintah mengerjakan hal lain.
        val bebas = !korban.berjalan && (korban.prajurit || korban.tugas == null && korban.proyek == null)
        if (korban.tukang) pihak[korban.pihak].terancam = DETIK_AMAN
        if (korban.incaran == null && !korban.mundur && !korban.tukang && korban.masukKe == null && !korban.lindung && korban.naikKe == null &&
            (!manusia(korban) || korban.pegawai || bebas) && !puas(korban) && bisaMelawan(korban, penyerang)
        ) korban.incaran = penyerang
        if (!manusia(korban)) panggil(pihak[korban.pihak], korban.x, korban.y, penyerang)
    }

    /** Serangan [w] datang dari gelap: obornya padam dan lawannya belum sempat bersiap. */
    internal fun menyergap(w: Warga) = w.padam && w.ketahuan <= 0f && w.tersorot <= Sergapan.TERLAMBAT

    /** Sesudah menyerang, [w] terlihat walaupun obornya padam. */
    private fun ungkap(w: Warga) {
        if (!w.padam) return
        w.ketahuan = Sergapan.KETAHUAN
        w.tersorot = Sergapan.TERLAMBAT + 1f
        w.tampakOleh = -1
    }

    /** Pukulan ini ditangkis [korban]; hantaman gajah dan panah tidak bisa ditangkis. */
    private fun tertangkis(korban: Warga, penyerang: Warga): Boolean {
        val tiap = korban.jenis.khas?.tangkis ?: 0
        if (tiap == 0 || penyerang.jenis.jarakJauh || penyerang.jenis.golongan == JenisUnit.GAJAH) return false
        korban.tangkisan = (korban.tangkisan + 1) % tiap
        return korban.tangkisan == 0
    }

    /** Terkena tuah pihak [nomor]. Datu tidak pernah gugur karenanya. */
    internal fun lukaiOlehTuah(korban: Warga, luka: Float, nomor: Int) {
        val terasa = (luka * kesaktian.tahanan(korban.pihak, korban.x, korban.y)).roundToInt()
        if (korban.jenis == JenisUnit.DATU && !kebal(korban.pihak) && korban.nyawa <= maxOf(1, terasa)) korban.nyawa = 1
        else kurangi(korban, terasa, terdengar = false)
        if (korban.nyawa <= 0) pihak[nomor].catatan.catatKemenangan(korban)
    }

    /** Bangunan [b] terkena tuah pihak [nomor]. Bangunan pusat tidak pernah roboh karenanya. */
    internal fun gempurOlehTuah(b: Bangunan, luka: Float, nomor: Int) {
        if (b.pihak == sudut) peringatkan(b.x.toFloat(), b.y.toFloat())
        pihak[b.pihak].terancam = DETIK_AMAN
        if (kebal(b.pihak)) return
        val sisa = b.nyawa - maxOf(1, (luka * kesaktian.tahanan(b.pihak, b.x + 0.5f, b.y + 0.5f)).roundToInt())
        b.nyawa = maxOf(if (b.jenis == JenisBangunan.CANDI) 1 else 0, sisa)
        if (!b.runtuh) return
        pihak[nomor].catatan.merobohkan++
        runtuhkan(b)
    }

    private fun kurangi(korban: Warga, luka: Int, terdengar: Boolean = true) {
        if (korban.pihak == sudut) peringatkan(korban.x, korban.y)
        if (terdengar) catat(Bunyi.PUKUL, korban.x, korban.y, korban.pihak)
        korban.kena = DETIK_KEDIP
        korban.lamaTenang = 0f
        if (kebal(korban.pihak)) return
        korban.nyawa -= maxOf(1, luka)
        if (korban.nyawa > 0) return
        korban.jalur.clear()
        if (korban.jenis.laut) pelayaran.karam(korban)
        // Rusa yang tumbang menjadi bangkai untuk diambil dagingnya.
        if (korban.jenis != JenisUnit.RUSA) gugur.add(Jenazah(korban.x, korban.y, korban.pihak, korban.arah, korban.jenis))
        catat(if (korban.jenis.laut) Bunyi.KARAM else Bunyi.GUGUR, korban.x, korban.y, korban.pihak)
    }

    private fun naikkanPangkat(w: Warga) {
        if (!w.prajurit || w.nyawa <= 0 || w.jenis.khusus) return
        val lama = w.pangkat
        val nyawaLama = w.nyawaPenuh
        w.kalahkan++
        if (w.pangkat == lama) return
        w.nyawa += w.nyawaPenuh - nyawaLama
        catat(Bunyi.PANGKAT, w.x, w.y, w.pihak)
    }

    /**
     * Yang terluka pulih di dekat candi atau istananya sendiri sesudah beberapa saat tidak
     * bertarung, dan lebih cepat di dekat balai tabib; di tempat lain lebih lambat, asalkan ada
     * tabib yang sedang berhenti di dekatnya. Senapati pulih di mana saja.
     */
    private fun pulihkanPasukan(detik: Float) {
        for (s in pihak) {
            if (s.gedung.isEmpty()) continue
            val tabib = s.gedung.filter { it.jenis == JenisBangunan.BALAI_TABIB && it.selesai && !it.runtuh && it.kacau <= 0f }
            val dermaga = s.gedung.filter { it.jenis.pesisir && it.selesai && !it.runtuh }
            val laju = s.kelebihan.pulih * if (berkah(s, Berkah.OBAT)) Kampung.LAJU_PULIH else 1f
            for (w in s.unit) w.merawat = false
            for (w in s.unit) {
                w.pulih = false
                w.lamaTenang = if (w.menyerang) 0f else w.lamaTenang + detik
                if (w.lamaTenang > Khas.LAMA_GIAT) w.tabuh = 0
                if (w.nyawa <= 0 || w.nyawa >= w.nyawaPenuh || w.lamaTenang < DETIK_TABIB) continue
                // Kapal diperbaiki di dermaga, orang diobati tabib.
                val diobati = (if (w.jenis.laut) dermaga else tabib).any { jarakKe(w, it) <= JARI_TABIB }
                if (!diobati && w.lamaTenang < DETIK_TENANG) continue
                val dekat = w.didalam != null || w.jenis.khas?.tahanHutan.let { it != null && it != 1f } && diHutan(w) || !w.jenis.laut && (!s.candi.runtuh && jarakKe(w, s.candi) <= JARI_PULIH ||
                    s.istana?.let { jarakKe(w, it) <= JARI_PULIH } == true)
                val dirawat = !diobati && !dekat && !w.jenis.laut && pengobatan.rawat(w)
                if (!diobati && !dekat && !dirawat && w.pangkat != Pangkat.SENAPATI) continue
                w.pulih = true
                w.sisaPulih += detik * w.nyawaPenuh * laju * (if (diobati) PULIH_TABIB else if (dekat) PULIH_DEKAT else if (dirawat) Pengobatan.PULIH else PULIH_SENAPATI)
                val n = w.sisaPulih.toInt()
                w.sisaPulih -= n
                w.nyawa = minOf(w.nyawaPenuh, w.nyawa + n)
            }
        }
    }

    /** Pasukan yang sedang berjalan mencegat lawan yang ditemuinya, lalu meneruskan perjalanan. */
    private fun sergap(w: Warga, detik: Float) {
        val t = w.tujuanSergap
        if (w.jalur.isEmpty()) {
            if (petak(w) == t || cari(w).nomorDaratan(t) != daratan(w)) { w.tujuanSergap = -1; return }
            tuju(w, t)
            // Tujuannya sudah tertutup atau tidak ada jalan lagi.
            if (w.jalur.size <= 1) w.tujuanSergap = -1
        }
        w.jedaTengok -= detik
        if (w.jedaTengok > 0f) return
        w.jedaTengok = JEDA_KEJAR
        val lawan = lawanDekat(w) ?: return
        w.incaran = lawan
        sandi.gonggong(w)
        w.sergapX = w.x
        w.sergapY = w.y
        w.jalur.clear()
    }

    internal fun gempur(b: Bangunan, penyerang: Warga) {
        if (b.runtuh || !bermusuhan(b.pihak, penyerang.pihak)) return
        if (b.pihak == sudut) peringatkan(b.x.toFloat(), b.y.toFloat())
        catat(Bunyi.PUKUL, b.x.toFloat(), b.y.toFloat(), b.pihak)
        pihak[b.pihak].terancam = DETIK_AMAN
        ungkap(penyerang)
        val luka = penyerang.daya * penyerang.jenis.gempur * (if (penyerang.jenis.golongan == JenisUnit.GAJAH) 1f else b.jenis.tahan) * (1f + Ilmu.BILAH_PER_TINGKAT * tingkatIlmu(penyerang, Ilmu.BILAH)) *
            (if (disemangati(penyerang)) Datu.SEMANGAT else 1f) *
            kesaktian.serangan(penyerang.pihak, penyerang.x, penyerang.y) * kesaktian.tahanan(b.pihak, b.x + 0.5f, b.y + 0.5f)
        if (!kebal(b.pihak)) b.nyawa = maxOf(0, b.nyawa - maxOf(1, luka.roundToInt()))
        if (!pihak[b.pihak].manusia && penyerang.nyawa > 0) panggil(pihak[b.pihak], b.x + 0.5f, b.y + 0.5f, penyerang)
        if (!b.runtuh) return
        pihak[penyerang.pihak].catatan.merobohkan++
        runtuhkan(b)
    }

    val tempa: Ilmu? get() = saya.tempa
    /** 0..1 selama bengkel menempa. */
    val kemajuanTempa get() = saya.tempa?.let { saya.lamaTempa / (lamaTempa(it) / saya.kecepatanTurbo) } ?: 0f
    fun tingkatIlmu(i: Ilmu) = saya.ilmu[i.ordinal]

    /** null bila tingkat [i] berikutnya bisa ditempa sekarang; selain itu alasannya. */
    fun alasanTidakBisaTempa(i: Ilmu): String? = alasanTidakBisaTempa(saya, i)

    internal fun alasanTidakBisaTempa(s: Pihak, i: Ilmu): String? {
        val t = s.ilmu[i.ordinal] + 1
        val sedang = s.tempa
        val kurang = if (t > Ilmu.TINGKAT_MAKS) null else biayaTempa(i, s.nomor).firstOrNull { (jenis, n) -> punya(s, jenis) < n }
        return when {
            t > Ilmu.TINGKAT_MAKS -> dwi("Sudah tingkat tertinggi", "Already at the highest level")
            !s.berbengkel -> dwi("Perlu bengkel", "Needs a smithy")
            sedang != null -> dwi("Sedang menempa ${sedang.nama.lowercase()}", "Already forging ${sedang.nama.lowercase()}")
            s.zaman < i.zaman(t) -> dwi("Perlu Zaman ${i.zaman(t).nama}", "Needs the ${i.zaman(t).nama} Age")
            kurang != null -> dwi("${kurang.first.nama} kurang (perlu ${kurang.second})", "Not enough ${kurang.first.nama.lowercase()} (need ${kurang.second})")
            else -> null
        }
    }

    /** Biaya dan lama menempa tingkat berikutnya bagi pihak [nomor]. */
    fun biayaTempa(i: Ilmu, nomor: Int = sudut) =
        i.biaya(pihak[nomor].ilmu[i.ordinal] + 1).map { (jenis, n) -> jenis to (n * hematTempa(pihak[nomor])).roundToInt() }
    fun lamaTempa(i: Ilmu, nomor: Int = sudut) = i.lama(pihak[nomor].ilmu[i.ordinal] + 1) * hematTempa(pihak[nomor])
    private fun hematTempa(s: Pihak) = s.kelebihan.tempa * if (berkah(s, Berkah.BESI)) Kampung.HARGA_TEMPA else 1f

    fun tempa(i: Ilmu): Boolean = tempa(saya, i)

    internal fun tempa(s: Pihak, i: Ilmu): Boolean {
        if (hasil != null || alasanTidakBisaTempa(s, i) != null) return false
        for ((jenis, n) in biayaTempa(i, s.nomor)) bayar(s, jenis, n)
        s.tempa = i
        s.lamaTempa = 0f
        return true
    }

    /** Bila bengkelnya roboh, tempaan berhenti sampai ada bengkel lagi. */
    private fun majukanTempa(detik: Float) {
        for (s in pihak) {
            val i = s.tempa ?: continue
            if (!s.bengkelBekerja) continue
            s.lamaTempa += detik
            if (s.lamaTempa < lamaTempa(i, s.nomor) / s.kecepatanTurbo && !s.nyala(Cheat.RISET)) continue
            s.ilmu[i.ordinal]++
            s.tempa = null
            val b = s.gedung.first { it.jenis == JenisBangunan.BENGKEL && it.selesai && !it.runtuh }
            catat(Bunyi.TEMPA, b.x.toFloat(), b.y.toFloat(), s.nomor)
        }
    }

    /** Simpan unit terpilih sebagai regu [n] (1..3), menggantikan isi lamanya. Mengembalikan jumlahnya. */
    fun simpanRegu(n: Int): Int {
        if (saya.unit.none { it.terpilih }) return 0
        for (w in saya.unit) if (w.terpilih) w.regu = n else if (w.regu == n) w.regu = 0
        return isiRegu(n).size
    }

    fun isiRegu(n: Int): List<Warga> = saya.unit.filter { it.regu == n && it.nyawa > 0 }

    /** Pilih seluruh regu [n]. Mengembalikan jumlahnya. */
    fun pilihRegu(n: Int): Int {
        pilihYang { it.regu == n }
        return jumlahTerpilih
    }

    /** Warga pemain yang tidak punya pekerjaan. */
    val menganggur: List<Warga> get() = saya.unit.filter(::diam)

    private fun diam(w: Warga) = !w.prajurit && !w.pegawai && w.tugas == null && w.proyek == null && w.ladang == null &&
        w.urusPintu == null && w.bersihkan < 0 && w.jalur.isEmpty() && !w.bertempur && !w.meronda && !w.tidur &&
        w.masukKe == null && !w.lindung

    private fun runtuhkan(b: Bangunan) {
        singkirkan(b)
        b.daftarLatih.clear()
        b.sedangDiisi = false
        catat(Bunyi.ROBOH, b.x.toFloat(), b.y.toFloat(), b.pihak)
        if (b.jenis == JenisBangunan.CANDI && !pihak[b.pihak].kalah) kalahkan(pihak[b.pihak])
    }

    /** Bangunan pusat [s] roboh atau datunya gugur: orangnya bubar, kotanya ditinggalkan. Yang terakhir berdiri menang. */
    private fun kalahkan(s: Pihak) {
        s.kalah = true
        s.catatan.runtuh = waktu
        s.berlindung = false
        for (b in s.gedung) {
            pertahanan.kosongkan(b)
            b.daftarLatih.clear()
            if (b.runtuh) continue
            b.nyawa = 0
            b.sedangDiisi = false
            b.kawanan = null
            singkirkan(b)
        }
        // Yang dikendalikan dukunnya kembali ke kerajaannya sendiri, lihat [Sihir].
        for (w in s.unit) if (w.asal < 0) w.nyawa = 0
        s.mengintip.fill(0f)
        perkampungan.lepaskan(s.nomor)
        hubungan.lepaskan(s.nomor)
        kota.bubar(s)
        val x = s.candi.x.toFloat()
        val y = s.candi.y.toFloat()
        if (!akhiri(x, y)) catat(if (s === saya) Bunyi.KALAH else Bunyi.KERAJAAN_RUNTUH, x, y, s.nomor)
    }

    /** Selesai bila yang masih berdiri tidak ada lagi yang bermusuhan: mereka menang bersama. */
    private fun akhiri(x: Float, y: Float): Boolean {
        if (hasil != null || !hubungan.usai()) return false
        hasil = pihak.filter { !it.kalah }.maxWithOrNull(compareBy<Pihak> { kekuatan(it.nomor) }.thenByDescending { it.nomor })!!.nomor
        catat(if (menang(sudut)) Bunyi.MENANG else Bunyi.KALAH, x, y, sudut)
        return true
    }

    /** Kerajaan [a] dan [b] baru berdamai, atau baru bermusuhan lagi: gerbang dan perintahnya menyesuaikan. */
    internal fun hubunganBerubah(a: Int, b: Int) {
        daratan.segarkan()
        for ((s, lain) in listOf(pihak[a] to b, pihak[b] to a)) {
            for (w in s.unit) {
                if (w.incaran?.pihak == lain && !bermusuhan(a, b)) { w.incaran = null; w.menyerang = false; w.petakKejar = -1; w.jalur.clear() }
                if ((w.incaranAsal ?: w.incaranGedung)?.pihak == lain && !bermusuhan(a, b)) w.lepasIncaran()
            }
            s.komputer?.hubunganBerubah(lain)
        }
        alihkanJalur()
        akhiri(pihak[a].candi.x.toFloat(), pihak[a].candi.y.toFloat())
    }

    /** Prajurit [s] di sekitar (x, y) datang membantu. */
    internal fun panggil(s: Pihak, x: Float, y: Float, penyerang: Warga) {
        for (o in s.unit) if (o.tempur && !puas(o) && o.nyawa > 0 && !o.tidur && !o.mundur && o.incaran == null && o.naikKe == null && hypot(o.x - x, o.y - y) <= JARAK_BANTU && bisaMelawan(o, penyerang)) {
            o.incaran = penyerang
            o.jalur.clear()
        }
    }

    /** Prajurit yang menganggur menyerang lawan terdekat. */
    private fun jaga(w: Warga) {
        if (!w.tempur || w.mundur || w.bertempur || w.tujuanSergap >= 0 || w.masukKe != null) return
        w.incaran = lawanDekat(w, dariPos = true) ?: return
        sandi.gonggong(w)
    }

    /** Lawan terdekat yang terlihat [w]; yang bersenjata didahulukan. [dariPos] = hanya yang boleh dikejar dari pos jaganya. */
    private fun lawanDekat(w: Warga, dariPos: Boolean = false): Warga? {
        if (puas(w)) return null
        var pilihan: Warga? = null
        var nilai = Float.MAX_VALUE
        val pandang = if (w.jenis == JenisUnit.ANJING) Sandi.PANDANG_ANJING else maxOf(JARAK_JAGA, w.jenis.jangkau + 1f)
        lawanSekitar(w.pihak, w.x, w.y, pandang) { o, jarak ->
            val n = if (w.jenis == JenisUnit.DUKUN) -sihir.harga(o) else if (o.jenis == JenisUnit.TELIK_SANDI) jarak - pandang else if (o.tempur) jarak else jarak + pandang
            if ((n < nilai || n == nilai && o.id < pilihan!!.id) && !(dariPos && diLuarPos(w, o)) && bisaMelawan(w, o)) { nilai = n; pilihan = o }
        }
        return pilihan ?: rimba.harimauDekat(w.x, w.y, pandang)?.takeIf { !(dariPos && diLuarPos(w, it)) && bisaMelawan(w, it) }
    }

    private fun pulang(w: Warga) {
        // Posnya sedang diterjang tuah lawan: tunggu sampai reda.
        if (pihak[w.pihak].komputer?.juruTuah?.sedangMenyingkir(w) == true) return
        if (hypot(w.posX - w.x, w.posY - w.y) < 0.8f) {
            w.mundur = false
            return
        }
        val t = floor(w.posY).toInt() * peta.lebar + floor(w.posX).toInt()
        if (cari(w).nomorDaratan(t) == daratan(w)) tuju(w, t)
    }

    /** Hanya untuk uji: semua jalan yang direncanakan langsung jadi. */
    internal fun selesaikanJalan() {
        kota.majukan(pihak, 0f, malam, saatObor)
        for (s in pihak) while (true) kota.aspal(s, kota.petakJalanBerikut(s) ?: break)
        for (s in pihak) while (true) kota.bongkar(usang(s, emptySet()) ?: break)
        for (s in pihak) while (true) kota.bangunSumur(kota.rencanaSumur(s) ?: break)
        kota.majukan(pihak, 0f, malam, saatObor)
    }

    /** Hanya untuk uji. */
    internal fun tambah(w: Warga) = daftarkan(w)

    /** Hanya untuk uji: munculkan unit di dekat candi tanpa biaya dan batas rumah. Mengembalikan jumlahnya. */
    internal fun tambahPasukan(jenis: JenisUnit, jumlah: Int): Int {
        val n = minOf(jumlah, UNIT_UJI_MAKS - saya.unit.size)
        if (n <= 0) return 0
        val x = candi.x
        val y = candi.y + 2
        kerapatan.catat(pihak)
        val baru = List(n) { Warga(x + 0.5f, y + 0.5f, jenis, sudut) }
        val cari = cari(baru[0])
        val tempat = kerapatan.bagikan(baru, cari, x, y, if (jenis.laut) perairan.utama else cari.nomorDaratan(y * peta.lebar + x))
        for ((w, t) in tempat) {
            w.x = t % peta.lebar + 0.5f
            w.y = t / peta.lebar + 0.5f
            daftarkan(w)
        }
        return tempat.size
    }

    /** Hanya untuk uji. */
    internal fun lukaiUntukUji(korban: Warga, penyerang: Warga) = lukai(korban, penyerang)

    /** Petak per detik: di jalan kecepatan jalan kaki biasa, di tanah dan rumput lebih pelan. */
    // Di sungai orang berenang, kecuali di atas jembatan.
    private fun laju(w: Warga) = lajuMedan(w) * (if (w.tertahan > 0f) Khas.LAJU_TERTAHAN else 1f) * (if (w.padam) Sergapan.LAJU else 1f) *
        if (w.jenis.liar) 1f else kesaktian.laju(w.pihak, w.x, w.y)

    private fun lajuMedan(w: Warga) = if (w.jenis.laut) w.laju * LAJU_LAUT else w.laju * if (peta.jalanTanah[petak(w)]) LAJU_DI_JALAN
    else LAJU_DI_JALAN / Jalur.LAJU_JALAN * when (peta.medan(w.x.toInt(), w.y.toInt())) {
        Medan.SUNGAI -> if (w.jenis.khas?.perenang == true) 1f else LAJU_RENANG * w.sifat.lajuSungai * if (peta.sungaiMeluap) Musim.LAJU_RENANG else 1f
        Medan.HUTAN -> if (w.sifat.paham) 1f else 0.7f
        else -> 1f
    }

    /** Keadaan lengkap untuk disimpan; memulihkannya melanjutkan permainan persis seperti tidak pernah berhenti. */
    fun simpan(): ByteArray = PenulisBerkas().also { Keadaan(this).tulis(it, layar = true) }.hasil()

    /** Hanya untuk permainan yang baru dibuat dengan peta dan kerajaan yang sama. false bila tidak cocok. */
    fun pulihkan(data: ByteArray): Boolean = Keadaan(this).baca(Pembaca(data)).also {
        if (it) { daratan.hitung(); perairan.hitung(); kisi.segar = false; peta.sungaiMeluap = musim == Musim.HUJAN; kabut.hitung() }
    }

    /** Sidik jari keadaan: sama di dua HP berarti permainannya sama persis. Yang hanya untuk layar tidak ikut. */
    fun cap(): Long = PenulisCap().also { Keadaan(this).tulis(it, layar = false) }.cap

    /** Petak sumber [jenis] terdekat dari candi [s] yang bisa didatangi [w] dan memenuhi [syarat]. */
    internal fun cariSumber(s: Pihak, jenis: Sumber, w: Warga? = s.unit.firstOrNull(), syarat: (Int, Int) -> Boolean = { _, _ -> true }): Pair<Int, Int>? {
        val cx = s.candi.x
        val cy = s.candi.y
        val nomor = daratan(w ?: return null)
        for (r in 1..JARI_KOMPUTER) for (dy in -r..r) for (dx in -r..r) {
            if (maxOf(abs(dx), abs(dy)) != r || peta.sumberDi(cx + dx, cy + dy) != jenis || !syarat(cx + dx, cy + dy)) continue
            for (ty in -1..1) for (tx in -1..1) {
                val x = cx + dx + tx
                val y = cy + dy + ty
                if (peta.bisaDilalui(x, y) && pencari[s.nomor].nomorDaratan(y * peta.lebar + x) == nomor) return cx + dx to cy + dy
            }
        }
        return null
    }

    companion object {
        const val MUATAN_MAKS = 10
        const val MUATAN_PERAHU = 15
        const val STOK_CHEAT = 99999
        const val KAPASITAS_CHEAT = 200
        internal const val UNIT_UJI_MAKS = 100
        const val DETIK_PER_SATUAN = 0.6f
        const val DETIK_TARUH = 1f
        const val KAPASITAS_AWAL = 10
        const val PER_RUMAH = 5
        const val KAPASITAS_MAKS = 50
        const val ANTREAN_MAKS = 5
        private const val JARI_CARI = 8
        /** Sejauh ini orang yang senggang mau pindah untuk memberi ruang. */
        private const val JARI_MENEPI = 9f
        /** Terkurung pagar: sedekat ini dengan ruas yang baru jadi, di celah seluas paling banyak sekian petak. */
        private const val JARI_KURUNG = 3f
        private const val PETAK_KURUNG = 8
        const val DETIK_BERSIH_TUNGGUL = 5f
        const val DETIK_BERSIH_SEMAK = 3f
        const val DETIK_BERSIH_PUING = 8f
        /** Lama tukang menyapu satu petak alun-alun, dan menguras satu sumur. */
        const val DETIK_SAPU = 5f
        const val DETIK_KURAS = 6f
        private const val JARI_BERSIH = 2
        /** Perahu nelayan yang kehabisan ikan mencari gerombolan lain sejauh ini dari dermaga. */
        const val JARI_MELAUT = 28
        /** Sedekat ini gembala sudah bisa menghalau seekor hewan. */
        internal const val JARAK_GIRING = 1.3f
        internal const val SELANG_PALU = 0.7f
        private const val JARI_KOMPUTER = 60
        const val DETIK_PERINGATAN = 5f
        const val DETIK_KEDIP = 0.2f
        private const val AWAL_SERANG = 0.35f
        private const val JEDA_KEJAR = 0.35f
        private const val JANGKAUAN_LEPAS = 2f
        /** Yang membidik berhenti sekian petak lebih dekat daripada jangkauannya, supaya sasaran yang bergeser tetap kena. */
        private const val SISA_BIDIK = 0.6f
        const val WARGA_LAWAN = 5
        const val PRAJURIT_LAWAN = 4
        /** Petak per detik anak panah. */
        const val LAJU_PANAH = 11f
        /** Panah berapi dari menara lebih berbahaya bagi kapal kayu. */
        private const val MENARA_KE_KAPAL = 1.4f
        /**
         * Tanah inti: sejauh ini dari candi selalu boleh dibangun, dan tidak pernah oleh kerajaan lain
         * (kota terdekat berjarak lebih dari 40 petak).
         */
        const val JARI_KAWASAN = 20f
        /** Tiap bangunan yang sudah jadi menambah tanah kota sejauh ini di sekelilingnya. */
        const val JARI_LUAS = 10f
        const val LEBIH_PAGAR = 2f
        /** Panah yang kehilangan sasarannya mengenai lawan lain sedekat ini dari titik jatuhnya. */
        const val JARI_PANAH = 0.6f
        /** Pasukan pulih sedekat ini dari candi atau istana, sekian detik sesudah pertarungan. */
        const val JARI_PULIH = 5f
        const val DETIK_TENANG = 5f
        /** Bagian nyawa yang pulih tiap detik. */
        const val PULIH_DEKAT = 0.025f
        const val PULIH_SENAPATI = 0.01f
        private const val JEDA_ANTRE = 0.5f
        /** Isi petakKejar bila sekeliling sasaran penuh. */
        private const val TANPA_TEMPAT = -2
        /** Yang menunggu giliran menyerang berdiri sedekat ini. */
        private const val JARAK_ANTRE = 3f
        private const val RUAS_DICOBA = 8
        /** Nyawa pagar yang dianggap setara dengan berjalan memutar satu petak. */
        private const val NYAWA_SEPETAK = 100f
        /** Balai tabib: jangkauan, bagian nyawa tiap detik, dan jeda sesudah terakhir bertarung. */
        const val JARI_TABIB = 6f
        const val PULIH_TABIB = 0.05f
        const val DETIK_TABIB = 1f
        /** Sejauh ini pasukan yang sedang berjalan mau mengejar lawan yang ditemuinya. */
        private const val JARAK_SERGAP = 9f
        const val LAJU_DI_JALAN = 1.8f
        /** Petak per detik kapal berlaju 1: di laut selalu lebih cepat daripada berjalan. */
        const val LAJU_LAUT = 1.9f
        private const val LAJU_RENANG = 0.45f
        /** Nyawa bangunan yang dipulihkan satu warga per detik (naik bersama zaman), selagi kotanya diserang dan saat aman. */
        const val PULIH_PER_DETIK = 3f
        const val PULIH_TENANG = 8f
        const val TUKANG_PERBAIKAN = 3
        const val DETIK_JENAZAH = 8f
        const val DETIK_SIANG = 150f
        /** Jarak pintu pagar dari pusat kandang (sisi +x). */
        const val PINTU_GAMBAR = 1.45f
        const val DETIK_MALAM = 90f
        /** Lama peralihan terang ke gelap dan sebaliknya. */
        const val DETIK_SENJA = 8f
        /** Lama warga masih beraktivitas sesudah malam tiba. */
        const val DETIK_SEBELUM_TIDUR = 15f
        /** Selang seorang anak tumbuh menjadi warga (10 menit). */
        const val DETIK_TUMBUH = 600f
        /** Lama menganggur sebelum warga mencari kerja sendiri, dan sejauh mana ia mencari sumber di sekitarnya. */
        const val DETIK_DIAM = 60f
        const val JARI_BANTU = 15
        /** Lama menunggu sebelum yang selesai membangun kembali ke pekerjaan sebelumnya. */
        const val DETIK_KEMBALI = 5f
        /** Obor sejauh ini dari rumah masih dinyalakan penghuninya. */
        const val JARI_RONDA = 9f
        /** Pegawai istana: lama sampai yang berikutnya datang, jeda pajak per rumah. */
        const val DETIK_PEGAWAI = 60f
        const val DETIK_GANTI_PEGAWAI = 60f
        const val DETIK_JALAN = 1.5f
        const val DETIK_JEMBATAN = 4f
        const val DETIK_BONGKAR = 1f
        const val DETIK_SUMUR = 10f
        /** Tukang datang dan diganti; sekian lama sesudah serangan reda baru keluar lagi. */
        const val DETIK_TUKANG = 30f
        const val DETIK_AMAN = 8f
        /** Lama pegawai membuka bukunya saat menagih pajak. */
        const val DETIK_TAGIH = 2.5f
        const val DETIK_PETANG = 15f
        /** Sekian detik sebelum malam obor mulai dinyalakan. */
        const val DETIK_OBOR = 4f
        /** Bangunan sejauh ini dari candi dijaga, dan lawan sedekat ini darinya dihadang. */
        const val JARI_WILAYAH = 12f
        const val JARI_JAGA_PEGAWAI = 5f
        private const val JARAK_PAJAK = 1.6f
        private const val JANGKAUAN = 1.5f
        private const val JARAK_JAGA = 5f
        private const val JARAK_BANTU = 8f
        private const val JARAK_KEJAR = 14f
    }
}
