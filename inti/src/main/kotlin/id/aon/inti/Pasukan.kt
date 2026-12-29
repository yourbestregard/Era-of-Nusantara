package id.aon.inti

import kotlin.math.roundToInt

/**
 * Jenis unit. Urutannya ikut tersimpan: tambahkan hanya di akhir.
 *
 * [nyawa] dan [daya] bertambah [nyawaZaman] dan [dayaZaman] tiap naik zaman. [jangkau] = jarak
 * serang dalam petak (0 = harus bersebelahan), [jeda] = detik antara dua serangan, [laju] =
 * pengali kecepatan berjalan, [tempat] = jatah tempat tinggal (juga ruang yang dipakainya di kapal).
 * [laut] = kapal: hanya bisa berlayar. [muat] = ruang untuk penumpang. [khas] = kemampuan satuan
 * yang hanya dimiliki satu kerajaan; untung-ruginya melawan satuan lain mengikuti [golongan].
 *
 * Laju dan jedanya sengaja berbeda semua. Yang unggul atas satuan lain bisa mengejarnya, atau
 * menembaknya dari jauh; hanya tombak prajurit yang menunggu kudanya datang. Bila angkanya diubah,
 * periksa lagi `PasukanTest.tiapSatuanPunyaPenangkal` dan `KepungTest`.
 */
enum class JenisUnit(
    nama: Dwi,
    val nyawa: Int, val nyawaZaman: Int,
    val daya: Int, val dayaZaman: Int,
    val jeda: Float,
    val laju: Float,
    val jangkau: Float = 0f,
    val tempat: Int = 1,
    val laut: Boolean = false,
    val muat: Int = 0,
    golongan: JenisUnit? = null,
    val khas: Khas? = null,
) {
    /** Memukul dengan alat kerjanya: pelan dan lemah. */
    WARGA("warga" en "villager", 25, 5, 2, 1, jeda = 1.4f, laju = 1f),
    /** Bertombak dan berperisai: tangguh, menahan panah, menghentikan gajah. */
    PRAJURIT("prajurit" en "spearman", 60, 20, 9, 3, jeda = 1.1f, laju = 0.95f),
    /** Melukai dari jauh, tetapi lama membidik dan mudah terkejar. */
    PEMANAH("pemanah" en "archer", 40, 12, 9, 2, jeda = 1.7f, laju = 0.9f, jangkau = 5f),
    /** Berpedang tanpa perisai: tercepat, tebasannya ringan tetapi beruntun, rapuh terhadap panah. */
    PENDEKAR("pendekar" en "swordsman", 50, 18, 6, 2, jeda = 0.7f, laju = 1.3f),
    /** Paling lamban; sekali menghantam, semua yang di sekitar sasarannya ikut terluka. */
    GAJAH("gajah perang" en "war elephant", 210, 55, 23, 6, jeda = 2.2f, laju = 0.75f, tempat = 2),
    /** Menjaring ikan di laut dan mengantarnya ke dermaga. */
    PERAHU("perahu nelayan" en "fishing boat", 45, 10, 0, 0, jeda = 1f, laju = 1.05f, laut = true),
    /** Kapal angkut besar bertiang ganda; tidak bersenjata. */
    JUNG("jung" en "jong", 180, 50, 0, 0, jeda = 1f, laju = 1.15f, tempat = 2, laut = true, muat = 12),
    /** Kapal dayung bercadik yang ramping, berisi pemanah: pemburu di laut. */
    LANCARAN("lancaran" en "lancaran", 130, 35, 12, 3, jeda = 1.5f, laju = 1.5f, jangkau = 5.5f, tempat = 2, laut = true),
    /** Jung bercetbang: pelurunya jauh dan melukai yang di sekitar sasarannya, tetapi lamban. */
    JUNG_PERANG("jung perang" en "war jong", 270, 70, 38, 9, jeda = 3.4f, laju = 0.85f, jangkau = 8f, tempat = 3, laut = true),

    // ---------- satuan khas, satu tiap kerajaan ----------
    PENGAWAL_BANDAR(
        "pengawal bandar" en "harbor guard", 66, 21, 10, 3, jeda = 1.08f, laju = 0.97f, golongan = PRAJURIT,
        khas = Khas("pasai", "tiap lawan bersenjata yang dikalahkannya memberi 12 emas" en "every armed enemy it defeats pays 12 gold", "Penjaga bandar lada, dibayar dengan dirham emas." en "Guards of the pepper port, paid in gold dirhams.", upeti = 12),
    ),
    PENGAWAL_BATANGHARI(
        "pengawal Batanghari" en "Batanghari guard", 76, 24, 9, 3, jeda = 1.12f, laju = 0.92f, golongan = PRAJURIT,
        khas = Khas("melayu", "di dekat bangunan sendiri menahan 35% kerusakan" en "takes 35% less damage near its own buildings", "Berperisai lebar, menjaga kota-kota di tepi Batanghari." en "Broad-shielded defenders of the towns along the Batanghari.", tahanKota = 0.65f),
    ),
    PUHAWANG(
        "puhawang" en "puhawang", 56, 17, 11, 2, jeda = 1.55f, laju = 0.93f, jangkau = 3.6f, golongan = PEMANAH,
        khas = Khas("sriwijaya", "berenang secepat berjalan, dan lembingnya menembus lambung kapal" en "swims as fast as it walks, and its javelins pierce ship hulls", "Orang kapal. Puhawang, sang nakhoda, disebut di Prasasti Telaga Batu." en "Seafarers. The puhawang, or ship's master, is named in the Telaga Batu inscription.", tembusLambung = true, perenang = true),
    ),
    PRAJURIT_KUJANG(
        "prajurit kujang" en "kujang warrior", 54, 18, 7, 2, jeda = 0.74f, laju = 1.36f, golongan = PENDEKAR,
        khas = Khas("pajajaran", "tebasannya dua kali lebih kuat pada lawan yang belum terluka" en "its slash is twice as strong against an unwounded enemy", "Penyergap dari hutan Priangan yang bersenjata kujang." en "Ambushers from the forests of Priangan, armed with the kujang.", utuh = 2f),
    ),
    PENGGADA(
        "penggada" en "mace bearer", 72, 22, 11, 3, jeda = 1.4f, laju = 0.94f, golongan = PRAJURIT,
        khas = Khas("mataram", "ayunan gadanya ikut mengenai lawan di sebelah sasarannya" en "its mace swing also hits enemies beside the target", "Pembawa gada, seperti arca Dwarapala yang menjaga candi." en "Mace carriers, like the Dwarapala statues that guard the temples.", ayun = 0.4f),
    ),
    BHAYANGKARA(
        "Bhayangkara" en "Bhayangkara", 72, 22, 10, 3, jeda = 1.12f, laju = 0.99f, golongan = PRAJURIT,
        khas = Khas("majapahit", "kawan di dekatnya menerima kerusakan 15% lebih sedikit" en "nearby friends take 15% less damage", "Pasukan pengawal raja yang pernah dipimpin Gajah Mada." en "The royal guard once led by Gajah Mada.", lindungi = 0.85f),
    ),
    DULANG_MANGAP(
        "Dulang Mangap" en "Dulang Mangap", 55, 18, 7, 2, jeda = 0.8f, laju = 1.27f, golongan = PENDEKAR,
        khas = Khas("bali", "makin terluka, serangannya makin kuat, sampai 50%" en "the more wounded it is, the harder it hits, up to 50%", "Pasukan pengawal Dalem Waturenggong di Gelgel." en "The guard of Dalem Waturenggong in Gelgel.", amuk = 0.5f),
    ),
    PEPADU(
        "pepadu" en "pepadu", 58, 19, 6, 2, jeda = 0.76f, laju = 1.22f, golongan = PENDEKAR,
        khas = Khas("selaparang", "menangkis setiap pukulan ketiga dari lawan di depannya" en "parries every third blow from an enemy in front of it", "Petarung Sasak dengan rotan dan perisai kulit, seperti di peresean." en "Sasak fighters with rattan canes and hide shields, as in the peresean duel.", tangkis = 3),
    ),
    PENUNGGANG_JARA(
        "penunggang jara" en "jara rider", 74, 22, 10, 2, jeda = 0.95f, laju = 1.7f, golongan = PENDEKAR,
        khas = Khas("bima", "sesudah berlari 4 petak, terjangan pertamanya dua kali lebih kuat" en "after running 4 tiles, its first charge is twice as strong", "Pasukan berkuda. Jara berarti kuda dalam bahasa Bima." en "Cavalry. Jara means horse in the language of Bima.", berkuda = true, terjang = 2f),
    ),
    PENUNGGANG_LEMBING(
        "penunggang lembing" en "javelin rider", 52, 16, 10, 2, jeda = 1.6f, laju = 1.45f, jangkau = 3.5f, golongan = PEMANAH,
        khas = Khas("umalulu", "melempar lembing dari atas kuda, paling lincah di antara penyerang jarak jauh" en "throws javelins from horseback, the nimblest of all ranged fighters", "Pulau Sumba terkenal akan kudanya, dan adu lembing berkuda masih dilakukan di barat pulau itu." en "Sumba is famous for its horses, and mounted javelin contests are still held in the west of the island.", berkuda = true),
    ),
    PELEDANG(
        "peledang" en "peledang", 142, 38, 18, 4, jeda = 1.85f, laju = 1.55f, jangkau = 3.8f, tempat = 2, laut = true, golongan = LANCARAN,
        khas = Khas("larantuka", "tempulingnya bertali: yang kena melambat separuh" en "its harpoon is roped: whoever is hit moves at half speed", "Perahu pemburu paus orang Lamaholot, berlayar anyaman daun pandan." en "The whaling boat of the Lamaholot people, with a sail of woven pandanus leaves.", menahan = true),
    ),
    MEO(
        "meo" en "meo", 56, 19, 7, 2, jeda = 0.78f, laju = 1.29f, golongan = PENDEKAR,
        khas = Khas("wehali", "lawan di dekatnya menyerang 15% lebih lemah" en "nearby enemies attack 15% weaker", "Gelar bagi pendekar perang yang disegani di Timor." en "A title for the respected war champions of Timor.", gentar = 0.85f),
    ),
    PENYUMPIT(
        "penyumpit" en "blowpipe hunter", 42, 13, 6, 2, jeda = 1.65f, laju = 0.94f, jangkau = 5.5f, golongan = PEMANAH,
        khas = Khas("tanjungpura", "damaknya beracun: yang kena terus terluka selama 5 detik" en "its darts are poisoned: whoever is hit keeps losing health for 5 seconds", "Pemburu bersumpit dari hutan Kalimantan." en "Blowpipe hunters from the forests of Kalimantan.", racun = 3, gempur = 0.1f),
    ),
    PENDOBRAK(
        "pendobrak ulin" en "ironwood ram", 130, 35, 11, 3, jeda = 2.5f, laju = 0.7f, tempat = 2, golongan = GAJAH,
        khas = Khas("dipa", "cepat merobohkan bangunan dan tahan panah, tetapi lemah melawan orang" en "quickly breaks buildings and resists arrows, but weak against people", "Regu pembawa balok ulin, kayu besi dari Kalimantan." en "A crew carrying a beam of ulin, the ironwood of Kalimantan.", keOrang = 0.4f, tahanPanah = 0.5f, gempur = 2.2f),
    ),
    PRAJURIT_MANDAU(
        "prajurit mandau" en "mandau warrior", 64, 21, 10, 3, jeda = 1.05f, laju = 1.01f, golongan = PRAJURIT,
        khas = Khas("kutai", "mengalahkan lawan bersenjata memulihkan seperempat nyawanya" en "defeating an armed enemy restores a quarter of its health", "Bersenjata mandau dan perisai kayu berukir dari Kalimantan." en "Armed with the mandau and a carved wooden shield from Kalimantan.", pulihMenang = 0.25f),
    ),
    TUBARANI(
        "tubarani" en "tubarani", 64, 20, 7, 2, jeda = 0.77f, laju = 1.2f, golongan = PENDEKAR,
        khas = Khas("gowa", "baju rantainya menahan 45% luka dari panah dan menara" en "its chain mail stops 45% of the damage from arrows and towers", "Orang berani dalam bahasa Makassar; mereka bersumpah setia di hadapan raja." en "It means brave ones in Makassarese; they swore loyalty before their king.", tahanPanah = 0.55f),
    ),
    PANRE_BESSI(
        "panre bessi" en "panre bessi", 64, 21, 10, 3, jeda = 1.16f, laju = 0.96f, golongan = PRAJURIT,
        khas = Khas("luwu", "kawan di dekatnya menyerang 12% lebih kuat" en "nearby friends attack 12% stronger", "Pandai besi Luwu yang ikut berperang dan mengasah bilah kawannya." en "Blacksmiths of Luwu who march to war and sharpen their comrades' blades.", semangat = 1.12f),
    ),
    KORA_KORA(
        "kora-kora" en "kora-kora", 160, 42, 12, 3, jeda = 1.55f, laju = 1.4f, jangkau = 5.5f, tempat = 2, laut = true, muat = 6, golongan = LANCARAN,
        khas = Khas("ternate", "kapal perang cepat yang juga mengangkut 6 orang" en "a fast warship that also carries 6 people", "Kapal dayung bercadik kesultanan di Maluku; yang terbesar didayung lebih dari seratus orang." en "The outrigger war galley of the Maluku sultanates; the largest had more than a hundred rowers."),
    ),
    KAPITA(
        "kapita" en "kapita", 56, 18, 7, 2, jeda = 0.86f, laju = 1.31f, golongan = PENDEKAR,
        khas = Khas("jailolo", "selama terus bertarung serangannya makin cepat, sampai 50%" en "the longer it keeps fighting, the faster it strikes, up to 50%", "Pemimpin perang berparang dan bersalawaku, seperti di tari cakalele." en "A war leader with a cleaver and a salawaku shield, as in the cakalele dance.", giat = 0.5f),
    ),
    PEMBURU_ALIFURU(
        "pemburu Alifuru" en "Alifuru hunter", 53, 18, 7, 2, jeda = 0.77f, laju = 1.33f, golongan = PENDEKAR,
        khas = Khas("sahulau", "di dalam hutan menahan 40% kerusakan dan pulih sendiri" en "in the forest it takes 40% less damage and recovers by itself", "Orang pedalaman Seram yang mengenal hutannya." en "People of inland Seram who know their forest.", tahanHutan = 0.6f),
    ),
    PEMBURU_KASUARI(
        "pemburu kasuari" en "cassowary hunter", 42, 13, 9, 2, jeda = 1.72f, laju = 0.945f, jangkau = 5f, golongan = PEMANAH,
        khas = Khas("onin", "panahnya 60% lebih kuat pada lawan yang nyawanya tinggal separuh" en "its arrows are 60% stronger against enemies at half health or less", "Pemburu dari hutan Semenanjung Onin." en "Hunters from the forests of the Onin Peninsula.", sekarat = 1.6f),
    ),

    // ---------- pedagang ----------
    /** Memikul barang dari kampung sahabat dan pulang membawa emas; tidak bersenjata. */
    PEDAGANG("pedagang" en "trader", 35, 8, 0, 0, jeda = 1f, laju = 1.04f),
    /** Kapal dagang ke kampung di tepi laut; muatannya lebih banyak, tetapi tidak bersenjata. */
    KAPAL_DAGANG("kapal dagang" en "trade ship", 120, 35, 0, 0, jeda = 1f, laju = 1.12f, tempat = 2, laut = true),
    /** Satuan khas kedua Gowa: mengungguli kapal dagang biasa dan bisa menjaga dirinya sendiri. */
    PADEWAKANG(
        "padewakang" en "padewakang", 170, 45, 10, 3, jeda = 2.4f, laju = 1.2f, jangkau = 5f, tempat = 2, laut = true, golongan = KAPAL_DAGANG,
        khas = Khas("gowa", "membawa 50% lebih banyak emas, dan meriamnya menembak sambil berlayar" en "carries 50% more gold, and its cannon fires while sailing", "Kapal layar orang Makassar dan Bugis, pendahulu pinisi, yang berdagang sampai ke pantai utara Australia." en "A sailing ship of the Makassarese and Bugis, forerunner of the pinisi, that traded as far as the north coast of Australia.", muatan = 1.5f),
    ),

    // ---------- hewan liar ----------
    /** Diburu warga untuk dagingnya; lari bila terluka. */
    RUSA("rusa" en "deer", 14, 0, 0, 0, jeda = 1f, laju = 1f),
    /** Keluar dari hutan di malam hari, mengincar yang tidak bersenjata dan jauh dari api. */
    HARIMAU("harimau" en "tiger", 90, 20, 11, 2, jeda = 1.3f, laju = 1f),

    // ---------- pilihan Lindungi Datu ----------
    /** Penguasa kerajaan, seorang saja. Tangguh, tetapi kerajaannya runtuh bila ia gugur; lihat [Datu]. */
    DATU("datu" en "datu", 320, 80, 15, 4, jeda = 1.2f, laju = 1.1f),

    // ---------- satuan khusus ----------
    /** Menyamar sebagai prajurit lawan lalu menyusup ke bangunannya; sekali pakai, tidak bersenjata. Lihat [Sandi]. */
    TELIK_SANDI("telik sandi" en "spy", 30, 8, 0, 0, jeda = 1.9f, laju = 1.08f),
    /** Mengendus telik sandi dan yang mengendap-endap; cepat, tetapi gigitannya ringan. Lihat [Sandi]. */
    ANJING("anjing penjaga" en "guard dog", 20, 6, 4, 1, jeda = 0.8f, laju = 1.6f),
    /** Mengendalikan satu orang lawan selama ia hidup; [jeda] = lama mantranya. Lihat [Sihir]. */
    DUKUN("dukun" en "shaman", 44, 12, 0, 0, jeda = 3.6f, laju = 0.85f, jangkau = 4.5f),
    /** Melindungi yang di dekatnya dari dukun, merawat yang terluka, dan membebaskan yang dikendalikan; tidak bersenjata. Lihat [Pengobatan]. */
    TABIB("tabib" en "healer", 40, 11, 0, 0, jeda = 2.05f, laju = 0.88f),

    // ---------- menyerbu dan mengepung ----------
    /** Mendahului siapa pun: menyerbu pemanah, dukun, dan cetbang, tetapi tertahan tombak prajurit. */
    KUDA("penunggang kuda" en "horse rider", 66, 18, 8, 2, jeda = 0.92f, laju = 1.58f),
    /** Tameng besarnya menahan panah bagi kawan di dekatnya; pukulannya lemah, dan pedang menembusnya. */
    TAMENG("pembawa tameng" en "shield bearer", 95, 28, 5, 1, jeda = 1.5f, laju = 0.8f),
    /** Melempar obor yang membakar bangunan, hampir tidak melukai orang. Lihat [Kebakaran]. */
    JURU_API("juru api" en "torch thrower", 45, 12, 3, 1, jeda = 2.6f, laju = 1.15f, jangkau = 3f),
    /** Meriam beroda: menembak lebih jauh daripada menara, tetapi harus dipasang dulu dan tidak bisa menembak yang dekat. */
    CETBANG_DARAT("cetbang darat" en "field cetbang", 60, 15, 26, 6, jeda = 5f, laju = 0.6f, jangkau = 9f, tempat = 2);

    val nama by nama
    /** Nama Nusantara (mis. pepadu, kora-kora) dan "deer" tidak diberi akhiran jamak dalam bahasa Inggris. */
    private val tanpaJamak = nama.indonesia == nama.inggris || nama.inggris == "deer"

    /** Mis. "3 warga" atau "3 villagers". */
    fun sebanyak(n: Int) = dwi("$n ${this.nama}", if (tanpaJamak) "$n ${this.nama}" else jamak(n, this.nama))

    /** Satuan biasa yang paling mirip dengannya; satuan biasa bergolongan dirinya sendiri. */
    val golongan: JenisUnit = golongan ?: this

    val jarakJauh get() = jangkau > 0f
    /** Perlu ruang lebih dari satu petak. */
    internal val besar get() = golongan == GAJAH || laut && this != PERAHU
    /** Bisa masuk menara. */
    val muatMenara get() = golongan != GAJAH && !laut && !dagang && !liar && !khusus && !berkuda && this != CETBANG_DARAT
    val berkuda get() = this == KUDA || khas?.berkuda == true
    /** Menembakkan peluru, bukan panah: tameng tidak menahannya. */
    val meriam get() = this == JUNG_PERANG || this == CETBANG_DARAT || this == PADEWAKANG
    /** Pelurunya pecah dan melukai yang di sekitar titik jatuhnya. */
    internal val meledak get() = this == JUNG_PERANG || this == CETBANG_DARAT
    /** Lebih dekat daripada ini tidak bisa ditembaknya. */
    val jangkauTerdekat get() = if (this == CETBANG_DARAT) 3f else 0f
    /** Detik berhenti yang diperlukannya sebelum bisa menembak. */
    val lamaPasang get() = if (this == CETBANG_DARAT) 3f else 0f
    /** Untuk berperang; warga, perahu nelayan, kapal angkut, telik sandi, dan tabib tidak. */
    val tempur get() = this != WARGA && daya > 0 && !dagang || this == DUKUN
    /** Bertugas sendiri, bukan bagian dari barisan pasukan: tidak merebut kampung dan tidak naik pangkat. */
    val khusus get() = this == TELIK_SANDI || this == ANJING || this == DUKUN || this == TABIB
    /** Hewan liar, bukan milik siapa pun. */
    val liar get() = this == RUSA || this == HARIMAU

    /** Pulang pergi ke kampung sahabat membawa emas. */
    val dagang get() = this == PEDAGANG || golongan == KAPAL_DAGANG

    /** Pengali kerusakan [this] terhadap [lawan]. */
    fun unggul(lawan: JenisUnit): Float = golongan.lawan(lawan.golongan, khas?.tembusLambung == true) * if (lawan.laut) 1f else khas?.keOrang ?: 1f

    private fun lawan(lawan: JenisUnit, tembus: Boolean): Float = when {
        this == PRAJURIT && lawan == PEMANAH -> 1.25f
        this == PRAJURIT && lawan == GAJAH -> 2f
        // Kuda berlari ke ujung tombaknya.
        this == PRAJURIT && lawan == KUDA -> 1.75f
        this == KUDA && (lawan == PEMANAH || lawan == DUKUN || lawan == TABIB) -> 1.5f
        this == KUDA && lawan == CETBANG_DARAT -> 1.75f
        this == PENDEKAR && lawan == TAMENG -> 1.5f
        (this == PEMANAH || this == LANCARAN) && lawan == TAMENG -> 0.4f
        this == PENDEKAR && lawan == PRAJURIT -> 1.5f
        this == PEMANAH && lawan == PENDEKAR -> 1.75f
        // Perisai prajurit menahan sebagian anak panah.
        this == PEMANAH && lawan == PRAJURIT -> 0.8f
        this == LANCARAN && lawan == PRAJURIT -> 0.8f
        this == LANCARAN && lawan == JUNG_PERANG -> 1.6f
        this == LANCARAN && lawan.laut -> 1.25f
        // Perahu yang gesit sulit dibidik cetbang; orang di darat tersebar.
        (this == JUNG_PERANG || this == CETBANG_DARAT) && (lawan == LANCARAN || !lawan.laut) -> 0.7f
        // Lambung kapal menahan anak panah dan tombak dari darat, bukan peluru.
        !laut && this != GAJAH && this != CETBANG_DARAT && lawan.laut && !tembus -> 0.6f
        // Warga melawan dengan alat kerjanya; dukun tidak bisa menghindar.
        this == ANJING && lawan == WARGA -> 0.6f
        this == ANJING && lawan == DUKUN -> 1.5f
        this == PEMANAH && lawan == ANJING -> 1.25f
        else -> 1f
    }

    /**
     * Pengali kerusakan terhadap bangunan. Gajah tetap yang terbaik, tetapi seekor pun perlu sekitar
     * sembilan hantaman untuk merobohkan sebuah rumah (lihat `PasukanTest.bangunanTidakRobohSekejap`).
     * Cetbang jung perang sedikit di bawah gajah, karena menembak dari jauh. Juru api tidak merusak
     * langsung: bangunannya terbakar.
     */
    val gempur get() = khas?.gempur ?: when (golongan) {
        GAJAH, CETBANG_DARAT -> 1.5f
        PRAJURIT -> 0.5f
        PENDEKAR, WARGA -> 0.4f
        PEMANAH -> 0.15f
        JUNG_PERANG -> 1f
        LANCARAN -> 0.1f
        KUDA, TAMENG -> 0.3f
        DATU -> 0.5f
        else -> 0f
    }
    /** Tebalnya dinding tidak mengurangi serangannya, lihat [JenisBangunan.tahan]. */
    internal val pendobrak get() = golongan == GAJAH || this == CETBANG_DARAT

    /** Satu baris untuk pemain: untuk apa satuan ini. */
    val keunggulan get() = when (this) {
        WARGA -> dwi("bekerja dan membangun", "works and builds")
        PRAJURIT -> dwi("tangguh, unggul atas pemanah dan gajah", "sturdy, beats archers and elephants")
        PEMANAH -> dwi("memanah dari jauh, unggul atas pendekar", "shoots from afar, beats swordsmen")
        PENDEKAR -> dwi("cepat, unggul atas prajurit", "fast, beats spearmen")
        GAJAH -> dwi("lamban, menghantam kerumunan dan bangunan", "slow, smashes crowds and buildings")
        PERAHU -> dwi("menangkap ikan untuk makanan", "catches fish for food")
        JUNG -> dwi("mengangkut $muat orang menyeberang laut (gajah dihitung dua)", "carries $muat people across the sea (an elephant counts as two)")
        LANCARAN -> dwi("kapal perang cepat, unggul atas kapal lain", "a fast warship, beats other ships")
        JUNG_PERANG -> dwi("lamban, cetbangnya merobohkan bangunan dekat pantai", "slow, its cetbang cannon destroys buildings near the coast")
        PEDAGANG -> dwi("berdagang ke kampung sahabat dan pulang membawa emas", "trades with friendly villages and brings gold home")
        KAPAL_DAGANG -> dwi("berdagang ke kampung sahabat di tepi laut", "trades with friendly villages by the sea")
        RUSA -> dwi("sekali berburu ${Rimba.DAGING} makanan", "one hunt gives ${Rimba.DAGING} food")
        HARIMAU -> dwi("keluar malam hari, takut api dan pasukan", "comes out at night, fears fire and troops")
        TELIK_SANDI -> dwi("menyamar lalu menyusup ke bangunan lawan; sekali pakai", "disguises itself and slips into an enemy building; single use")
        ANJING -> dwi("mengendus telik sandi dan penyergap; menjaga satu tempat", "sniffs out spies and ambushers; guards one place")
        DUKUN -> dwi("mengendalikan satu orang lawan selama ia sendiri hidup", "controls one enemy for as long as the shaman lives")
        TABIB -> dwi("melindungi dari mantra dukun, merawat yang terluka; tidak bersenjata", "protects against shaman spells and tends the wounded; unarmed")
        KUDA -> dwi("tercepat, menyerbu pemanah, dukun, dan cetbang; kalah oleh prajurit", "the fastest, raids archers, shamans, and cetbang; loses to spearmen")
        TAMENG -> dwi(
            "kawan sejauh ${JARI_TAMENG.toInt()} petak darinya menerima ${persen(1f - TAHAN_TAMENG)}% lebih sedikit luka dari panah dan menara",
            "friends within ${JARI_TAMENG.toInt()} tiles take ${persen(1f - TAHAN_TAMENG)}% less damage from arrows and towers",
        )
        JURU_API -> dwi("membakar bangunan; lemah melawan orang, dan bata tidak terbakar", "sets buildings on fire; weak against people, and brick does not burn")
        CETBANG_DARAT -> dwi("menembak ${jangkau.toInt()} petak, lebih jauh daripada menara; berhenti ${lamaPasang.toInt()} detik dulu", "fires ${jangkau.toInt()} tiles, farther than a tower; must stop for ${lamaPasang.toInt()} seconds first")
        DATU -> dwi("pasukan sejauh ${Datu.JARI.toInt()} petak darinya menyerang lebih kuat; bila ia gugur, kerajaannya runtuh", "troops within ${Datu.JARI.toInt()} tiles attack harder; if the datu falls, the kingdom falls")
        else -> khas!!.teks
    }

    companion object {
        /** Satuan khas kerajaan [kode] untuk berperang. */
        fun khas(kode: String): JenisUnit? = values().firstOrNull { it.khas?.kerajaan == kode && !it.dagang }
        /** Semua satuan khas kerajaan [kode]; selain yang untuk berperang ada yang untuk berdagang. */
        fun semuaKhas(kode: String): List<JenisUnit> = values().filter { it.khas?.kerajaan == kode }

        /** Terjangan gajah: sasarannya terluka penuh, lawan lain sejauh ini darinya ikut terkena. */
        const val JARI_INJAK = 1.5f
        /** Sedekat ini dianggap tepat di bawah kakinya. */
        const val INTI_INJAK = 0.5f
        private const val INJAK_TERDEKAT = 0.6f
        private const val INJAK_TERJAUH = 0.2f

        /** Pecahan peluru cetbang: lawan lain sejauh ini dari titik jatuhnya mendapat [BAGIAN_LEDAK] kerusakannya. */
        const val JARI_LEDAK = 1.4f
        const val BAGIAN_LEDAK = 0.4f

        /** Pembawa tameng: sejauh ini kawannya terlindung, dan pengali luka dari panah dan menara. */
        const val JARI_TAMENG = 3f
        const val TAHAN_TAMENG = 0.6f
        private fun persen(n: Float) = (n * 100).roundToInt()

        /** Bagian kerusakan bagi lawan sejauh [jarak] petak dari titik hantaman; makin jauh makin ringan. */
        fun bagianInjak(jarak: Float): Float = when {
            jarak <= INTI_INJAK -> INJAK_TERDEKAT
            jarak <= JARI_INJAK -> INJAK_TERDEKAT - (INJAK_TERDEKAT - INJAK_TERJAUH) * (jarak - INTI_INJAK) / (JARI_INJAK - INTI_INJAK)
            else -> 0f
        }
    }
}

/** Unit yang bisa dilatih, di bangunan [tempat], sejak [zaman]; [batas] = paling banyak dimiliki sekaligus, 0 = bebas. Urutannya ikut tersimpan. */
enum class Latihan(
    val unit: JenisUnit, val tempat: JenisBangunan,
    val makanan: Int, val emas: Int, val lama: Float,
    val kayu: Int = 0, val zaman: Zaman = Zaman.WANUA, val batas: Int = 0,
) {
    WARGA(JenisUnit.WARGA, JenisBangunan.CANDI, 50, 0, 10f),
    PRAJURIT(JenisUnit.PRAJURIT, JenisBangunan.BARAK, 60, 20, 15f),
    PEMANAH(JenisUnit.PEMANAH, JenisBangunan.BARAK, 0, 25, 15f, kayu = 60, zaman = Zaman.KEDATUAN),
    PENDEKAR(JenisUnit.PENDEKAR, JenisBangunan.BARAK, 60, 25, 15f, zaman = Zaman.KEDATUAN),
    GAJAH(JenisUnit.GAJAH, JenisBangunan.BARAK, 160, 90, 35f, zaman = Zaman.KEMAHARAJAAN),
    PERAHU(JenisUnit.PERAHU, JenisBangunan.DERMAGA, 0, 0, 14f, kayu = 60),
    JUNG(JenisUnit.JUNG, JenisBangunan.DERMAGA, 0, 0, 24f, kayu = 120),
    LANCARAN(JenisUnit.LANCARAN, JenisBangunan.DERMAGA, 0, 35, 20f, kayu = 90, zaman = Zaman.KEDATUAN),
    JUNG_PERANG(JenisUnit.JUNG_PERANG, JenisBangunan.DERMAGA, 0, 110, 38f, kayu = 180, zaman = Zaman.KEMAHARAJAAN),

    PENGAWAL_BANDAR(JenisUnit.PENGAWAL_BANDAR, 65, 25),
    PENGAWAL_BATANGHARI(JenisUnit.PENGAWAL_BATANGHARI, 70, 25),
    PUHAWANG(JenisUnit.PUHAWANG, 0, 30, kayu = 65),
    PRAJURIT_KUJANG(JenisUnit.PRAJURIT_KUJANG, 65, 30),
    PENGGADA(JenisUnit.PENGGADA, 75, 35, 18f),
    BHAYANGKARA(JenisUnit.BHAYANGKARA, 70, 30, 18f),
    DULANG_MANGAP(JenisUnit.DULANG_MANGAP, 70, 30),
    PEPADU(JenisUnit.PEPADU, 70, 30),
    PENUNGGANG_JARA(JenisUnit.PENUNGGANG_JARA, 85, 40, 20f),
    PENUNGGANG_LEMBING(JenisUnit.PENUNGGANG_LEMBING, 30, 35, 20f, kayu = 45),
    PELEDANG(JenisUnit.PELEDANG, 0, 40, 22f, kayu = 105),
    MEO(JenisUnit.MEO, 70, 30),
    PENYUMPIT(JenisUnit.PENYUMPIT, 0, 30, kayu = 65),
    PENDOBRAK(JenisUnit.PENDOBRAK, 60, 40, 30f, kayu = 120),
    PRAJURIT_MANDAU(JenisUnit.PRAJURIT_MANDAU, 75, 25),
    TUBARANI(JenisUnit.TUBARANI, 65, 35, 18f),
    PANRE_BESSI(JenisUnit.PANRE_BESSI, 65, 30, 18f),
    KORA_KORA(JenisUnit.KORA_KORA, 0, 45, 26f, kayu = 120),
    KAPITA(JenisUnit.KAPITA, 65, 30),
    PEMBURU_ALIFURU(JenisUnit.PEMBURU_ALIFURU, 65, 30),
    PEMBURU_KASUARI(JenisUnit.PEMBURU_KASUARI, 0, 30, kayu = 70),

    PEDAGANG(JenisUnit.PEDAGANG, JenisBangunan.PASAR, 40, 0, 14f, kayu = 40),
    KAPAL_DAGANG(JenisUnit.KAPAL_DAGANG, JenisBangunan.DERMAGA, 0, 20, 22f, kayu = 110),
    PADEWAKANG(JenisUnit.PADEWAKANG, 0, 45, 26f, kayu = 130),

    TELIK_SANDI(JenisUnit.TELIK_SANDI, JenisBangunan.BARAK, 60, 40, 22f, zaman = Zaman.KEDATUAN, batas = 3),
    ANJING(JenisUnit.ANJING, JenisBangunan.BARAK, 50, 0, 12f, batas = 5),
    DUKUN(JenisUnit.DUKUN, JenisBangunan.BALAI_TABIB, 80, 90, 32f, zaman = Zaman.KEMAHARAJAAN, batas = 3),
    TABIB(JenisUnit.TABIB, JenisBangunan.BALAI_TABIB, 60, 70, 26f, zaman = Zaman.KEDATUAN, batas = 3),

    KUDA(JenisUnit.KUDA, JenisBangunan.KANDANG_KUDA, 85, 45, 18f, zaman = Zaman.KEDATUAN),
    TAMENG(JenisUnit.TAMENG, JenisBangunan.BARAK, 45, 0, 16f, kayu = 60, zaman = Zaman.KEDATUAN),
    JURU_API(JenisUnit.JURU_API, JenisBangunan.BENGKEL, 50, 30, 18f, kayu = 30, zaman = Zaman.KEDATUAN),
    CETBANG_DARAT(JenisUnit.CETBANG_DARAT, JenisBangunan.BENGKEL, 0, 110, 40f, kayu = 140, zaman = Zaman.KEMAHARAJAAN);

    /** Satuan khas: sejak zaman Kedatuan, di tempat golongannya. */
    constructor(khas: JenisUnit, makanan: Int, emas: Int, lama: Float = 17f, kayu: Int = 0) :
        this(khas, if (khas.laut) JenisBangunan.DERMAGA else JenisBangunan.BARAK, makanan, emas, lama, kayu, Zaman.KEDATUAN)

    val nama get() = unit.nama
    /** Boleh dilatih kerajaan [kode]. */
    fun milik(kode: String) = unit.khas?.let { it.kerajaan == kode } ?: true
    val biaya get() = listOf(Sumber.MAKANAN to makanan, Sumber.KAYU to kayu, Sumber.EMAS to emas).filter { it.second > 0 }

    companion object {
        /** Satuan khas kerajaan [kode] untuk berperang. */
        fun khas(kode: String): Latihan? = semuaKhas(kode).firstOrNull { !it.unit.dagang }
        fun semuaKhas(kode: String): List<Latihan> = values().filter { it.unit.khas?.kerajaan == kode }
    }
}

/** Yang ditempa di bengkel, masing-masing dua tingkat; biayanya dikalikan tingkatnya. Urutannya ikut tersimpan. */
enum class Ilmu(nama: Dwi, val makanan: Int, val kayu: Int, val emas: Int, val batu: Int, manfaat: Dwi) {
    BILAH("Bilah" en "Blades", 100, 0, 80, 0, "serangan pasukan +15%" en "troops attack +15%"),
    PERISAI("Perisai" en "Shields", 0, 100, 80, 0, "pasukan menahan 12% kerusakan" en "troops take 12% less damage"),
    PERKAKAS("Perkakas" en "Tools", 0, 120, 0, 40, "warga bekerja 10% lebih cepat" en "villagers work 10% faster");

    val nama by nama
    val manfaat by manfaat

    /** Zaman yang diperlukan untuk [tingkat] 1 atau 2. */
    fun zaman(tingkat: Int) = Zaman.values()[tingkat]
    fun lama(tingkat: Int) = 20f + 10f * tingkat
    fun biaya(tingkat: Int) = listOf(
        Sumber.MAKANAN to makanan * tingkat, Sumber.KAYU to kayu * tingkat, Sumber.EMAS to emas * tingkat, Sumber.BATU to batu * tingkat,
    ).filter { it.second > 0 }

    companion object {
        const val TINGKAT_MAKS = 2
        const val BILAH_PER_TINGKAT = 0.15f
        const val PERISAI_PER_TINGKAT = 0.12f
        const val PERKAKAS_PER_TINGKAT = 0.1f
    }
}

/** Pangkat satuan tempur menurut banyak lawan bersenjata yang dikalahkannya. */
enum class Pangkat(val nama: String, val perlu: Int, val bonus: Float) {
    BIASA("", 0, 0f),
    HULUBALANG("Hulubalang", 3, 0.15f),
    SENAPATI("Senapati", 7, 0.3f);

    companion object {
        fun dari(kalahkan: Int) = values().last { kalahkan >= it.perlu }
    }
}

/** Anak panah yang sedang terbang ke [sasaran] atau [gedung]; lukanya terjadi saat tiba. [menara] = dilepas dari menara. */
class Panah internal constructor(
    val x0: Float, val y0: Float, internal val penyerang: Warga?,
    internal val sasaran: Warga?, internal val gedung: Bangunan?,
    var x1: Float, var y1: Float,
    val menara: Bangunan? = null,
) {
    var terbang = 0f
        internal set
    internal var lama = 0.1f
    /** Peluru meriam, bukan anak panah; hanya peluru cetbang yang pecahannya melukai sekitarnya. */
    val peluru get() = penyerang?.jenis?.meriam == true
    internal val pecah get() = penyerang?.jenis?.meledak == true
    /** Satuan yang melepasnya; null = menara. */
    val dari get() = penyerang?.jenis
    /** Panah beruntun dari menara menunggu gilirannya. */
    val dilepas get() = terbang >= 0f
    /** 0 (dilepas) sampai 1 (tiba). */
    val fase get() = (terbang / lama).coerceIn(0f, 1f)
}
