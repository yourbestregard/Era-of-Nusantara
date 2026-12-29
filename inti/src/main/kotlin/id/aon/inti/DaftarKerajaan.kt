package id.aon.inti

/**
 * Keterangan tetap satu kerajaan. [kode] dipakai di [Susunan], simpanan, dan nama gambar, jadi tidak
 * boleh diubah. [bujur] dan [lintang] = letak ibu kotanya menurut sejarah; di peta permainan letaknya
 * sedikit bergeser supaya kota-kota yang berdekatan muat (lihat [Nusantara]).
 */
class ProfilKerajaan internal constructor(
    val kode: String, val nama: String, pulau: Dwi,
    val bujur: Float, val lintang: Float,
    /** Nama bangunan pusatnya; roboh berarti kalah. */
    pusat: Dwi,
    /** Sebutan penguasanya, untuk pilihan Lindungi Datu. */
    val penguasa: String,
    masa: Dwi,
    sejarah: Dwi,
    val kelebihan: Kelebihan,
) {
    val pulau by pulau
    val pusat by pusat
    val masa by masa
    val sejarah by sejarah
}

/** Semua kerajaan yang bisa dimainkan, dari barat ke timur. */
object DaftarKerajaan {
    /** Paling banyak kerajaan dalam satu permainan. 21 komputer sekaligus masih sekitar 0,3 md tiap langkah di komputer. */
    const val MAKS_PESERTA = 21

    private val SATUAN = listOf(JenisUnit.PRAJURIT, JenisUnit.PEMANAH, JenisUnit.PENDEKAR, JenisUnit.GAJAH)
    private fun semuaSatuan(n: Float) = SATUAN.associateWith { n }
    private val KANDANG = listOf(JenisBangunan.PETERNAKAN, JenisBangunan.KANDANG_AYAM, JenisBangunan.KANDANG_DOMBA)

    val semua: List<ProfilKerajaan> = listOf(
        ProfilKerajaan(
            "pasai", "Samudera Pasai", "Sumatera" en "Sumatra", 97.2f, 5.1f, "Balairung" en "Balairung", "Sultan", "abad ke-13 sampai ke-16" en "13th to 16th century",
            "Bandar lada di pesisir utara Aceh dan salah satu kesultanan Islam tertua di Nusantara. Didirikan Sultan Malik as-Saleh dan punya uang emas sendiri, dirham." en "A pepper port on the north coast of Aceh and one of the oldest Islamic sultanates in Nusantara. Founded by Sultan Malik as-Saleh, it minted its own gold coin, the dirham.",
            Kelebihan(
                listOf("Dirham emas: pajak pegawai istana 60% lebih banyak" en "Gold dirhams: palace officials collect 60% more tax", "Menambang emas 10% lebih cepat" en "Mines gold 10% faster"),
                kumpul = mapOf(Sumber.EMAS to 1.1f), pajak = 1.6f,
            ),
        ),
        ProfilKerajaan(
            "melayu", "Melayu", "Sumatera" en "Sumatra", 101.6f, -1.1f, "Candi" en "Temple", "Maharaja", "abad ke-7 sampai ke-14" en "7th to 14th century",
            "Kerajaan di sepanjang Batanghari yang kaya emas dari hulu sungainya. Pada abad ke-13 berpusat di Dharmasraya, dan patung Amoghapasa dikirim ke sana tahun 1286." en "A kingdom along the Batanghari, rich in gold from the river's upper reaches. In the 13th century its seat was Dharmasraya, where the Amoghapasa statue was sent in 1286.",
            Kelebihan(listOf("Tanah emas: menambang emas 25% lebih cepat" en "Land of gold: mines gold 25% faster"), kumpul = mapOf(Sumber.EMAS to 1.25f)),
        ),
        ProfilKerajaan(
            "sriwijaya", "Sriwijaya", "Sumatera" en "Sumatra", 104.8f, -3.0f, "Candi" en "Temple", "Dapunta Hyang", "abad ke-7 sampai ke-13" en "7th to 13th century",
            "Penguasa jalur dagang Selat Malaka yang berpusat di Palembang, di tepi Sungai Musi. Prasasti Kedukan Bukit mencatat perjalanan pendirinya pada tahun 682." en "Ruler of the Strait of Malacca trade route, seated in Palembang on the Musi River. The Kedukan Bukit inscription records its founder's journey in 682.",
            Kelebihan(
                listOf("Orang sungai: berenang 80% lebih cepat" en "River people: swim 80% faster", "Menebang kayu 15% lebih cepat" en "Chops wood 15% faster"),
                kumpul = mapOf(Sumber.KAYU to 1.15f), lajuSungai = 1.8f,
            ),
        ),
        ProfilKerajaan(
            "pajajaran", "Pajajaran", "Jawa" en "Java", 106.8f, -6.6f, "Keraton" en "Keraton", "Prabu", "abad ke-15 sampai ke-16" en "15th to 16th century",
            "Kerajaan Sunda yang berpusat di Pakuan, Bogor sekarang. Sri Baduga Maharaja dikenang lewat Prasasti Batutulis, dan ladanya dikirim dari Sunda Kelapa." en "A Sundanese kingdom seated in Pakuan, today's Bogor. Sri Baduga Maharaja is remembered in the Batutulis inscription, and its pepper was shipped from Sunda Kelapa.",
            Kelebihan(
                listOf("Orang gunung: tidak melambat di dalam hutan" en "Mountain people: not slowed by forest", "Pemanah menyerang 12% lebih kuat" en "Archers attack 12% stronger"),
                daya = mapOf(JenisUnit.PEMANAH to 1.12f), paham = true,
            ),
        ),
        ProfilKerajaan(
            "mataram", "Mataram Kuno", "Jawa" en "Java", 110.4f, -7.7f, "Candi" en "Temple", "Rakai", "abad ke-8 sampai ke-11" en "8th to 11th century",
            "Disebut juga Medang. Dari dataran subur di kaki Merapi inilah berdiri Borobudur dan Prambanan." en "Also called Medang. Borobudur and Prambanan rose here, on the fertile plains at the foot of Merapi.",
            Kelebihan(
                listOf("Pembangun candi: mendirikan bangunan 30% lebih cepat" en "Temple builders: raise buildings 30% faster", "Panen sawah 10% lebih cepat" en "Harvests rice fields 10% faster"),
                bangun = 1.3f, panen = mapOf(JenisBangunan.SAWAH to 1.1f),
            ),
        ),
        ProfilKerajaan(
            "majapahit", "Majapahit", "Jawa" en "Java", 112.4f, -7.6f, "Candi" en "Temple", "Sri Maharaja", "1293 sampai sekitar 1527" en "1293 to around 1527",
            "Kerajaan besar yang berpusat di Trowulan. Didirikan Raden Wijaya, lalu mencapai puncaknya pada masa Hayam Wuruk dan Mahapatih Gajah Mada." en "A great kingdom seated in Trowulan. Founded by Raden Wijaya, it reached its height under Hayam Wuruk and the chief minister Gajah Mada.",
            Kelebihan(
                listOf("Prajurit bernyawa 12% lebih banyak" en "Spearmen have 12% more health", "Barak melatih 15% lebih cepat" en "Barracks train 15% faster"),
                nyawa = mapOf(JenisUnit.PRAJURIT to 1.12f), lamaLatih = 0.85f,
            ),
        ),
        ProfilKerajaan(
            "bali", "Bali", "Bali" en "Bali", 115.3f, -8.5f, "Puri" en "Puri", "Dalem", "abad ke-10 sampai ke-19" en "10th to 19th century",
            "Kerajaan di selatan Bali, dari wangsa Warmadewa sampai Gelgel. Sawahnya diairi bersama lewat subak, yang sudah disebut dalam prasasti abad ke-11." en "A kingdom in southern Bali, from the Warmadewa dynasty to Gelgel. Its rice fields share water through the subak, already named in 11th-century inscriptions.",
            Kelebihan(listOf("Subak: panen sawah 30% lebih cepat" en "Subak: harvests rice fields 30% faster"), panen = mapOf(JenisBangunan.SAWAH to 1.3f)),
        ),
        ProfilKerajaan(
            "selaparang", "Selaparang", "Lombok" en "Lombok", 116.6f, -8.5f, "Balairung" en "Balairung", "Datu", "sekitar abad ke-14 sampai ke-17" en "around the 14th to 17th century",
            "Kerajaan orang Sasak di timur Lombok. Lombok Mirah dan Sasak sudah disebut dalam Nagarakretagama (1365)." en "A Sasak kingdom in eastern Lombok. Lombok Mirah and Sasak are already named in the Nagarakretagama (1365).",
            Kelebihan(listOf("Lumbung padi: menampung 5 penduduk lebih banyak sejak awal" en "Rice barns: room for 5 more people from the start"), kapasitas = 5),
        ),
        ProfilKerajaan(
            "bima", "Bima", "Sumbawa" en "Sumbawa", 118.7f, -8.5f, "Istana Asi" en "Asi Palace", "Sangaji", "sekitar abad ke-14 sampai ke-20" en "around the 14th to 20th century",
            "Kerajaan orang Mbojo di timur Sumbawa, pelabuhan persinggahan kapal rempah. Menjadi kesultanan pada abad ke-17 dan terkenal akan kudanya." en "A Mbojo kingdom in eastern Sumbawa and a stopover for spice ships. It became a sultanate in the 17th century and is famous for its horses.",
            Kelebihan(listOf("Kaki kuda: semua pasukan berjalan 12% lebih cepat" en "Horse legs: all troops walk 12% faster"), laju = semuaSatuan(1.12f)),
        ),
        ProfilKerajaan(
            "umalulu", "Umalulu", "Sumba" en "Sumba", 120.6f, -9.9f, "Rumah Menara" en "Tower House", "Maramba", "kerajaan adat Sumba Timur" en "traditional kingdom of East Sumba",
            "Salah satu kerajaan adat di Sumba Timur yang dipimpin bangsawan maramba. Rumahnya beratap menara, dan kuda serta kerbau menjadi lambang kehormatan." en "One of the traditional kingdoms of East Sumba, led by maramba nobles. Its houses have tower roofs, and horses and buffalo are its marks of honor.",
            Kelebihan(listOf("Padang ternak: hasil semua kandang 25% lebih cepat" en "Pastures: all pens and coops yield 25% faster"), panen = KANDANG.associateWith { 1.25f }),
        ),
        ProfilKerajaan(
            "larantuka", "Larantuka", "Flores" en "Flores", 123.0f, -8.3f, "Balai Raja" en "Royal Hall", "Raja", "sekitar abad ke-14 sampai ke-20" en "around the 14th to 20th century",
            "Kerajaan orang Lamaholot di ujung timur Flores, di tepi selat yang dilalui kapal pencari kayu cendana." en "A Lamaholot kingdom at the eastern tip of Flores, on a strait used by ships in search of sandalwood.",
            Kelebihan(listOf("Pemburu Lamaholot: pemanah bernyawa 15% lebih banyak dan 8% lebih cepat" en "Lamaholot hunters: archers have 15% more health and are 8% faster"),
                nyawa = mapOf(JenisUnit.PEMANAH to 1.15f), laju = mapOf(JenisUnit.PEMANAH to 1.08f)),
        ),
        ProfilKerajaan(
            "wehali", "Wehali", "Timor" en "Timor", 124.9f, -9.6f, "Rumah Agung" en "Great House", "Liurai", "sekitar abad ke-14 sampai ke-20" en "around the 14th to 20th century",
            "Pusat adat yang dihormati kerajaan-kerajaan kecil di Timor, dipimpin Maromak Oan. Cendana Timor dicari pedagang dari jauh." en "A ritual center honored by the small kingdoms of Timor, led by the Maromak Oan. Timor's sandalwood drew traders from afar.",
            Kelebihan(listOf("Hutan cendana: menebang kayu 25% lebih cepat" en "Sandalwood forest: chops wood 25% faster"), kumpul = mapOf(Sumber.KAYU to 1.25f)),
        ),
        ProfilKerajaan(
            "tanjungpura", "Tanjungpura", "Kalimantan" en "Kalimantan", 110.0f, -1.8f, "Keraton" en "Keraton", "Raja", "sekitar abad ke-13 sampai ke-17" en "around the 13th to 17th century",
            "Kerajaan di barat daya Kalimantan, sekitar Ketapang dan Sukadana. Namanya disebut dalam Nagarakretagama sebagai salah satu daerah utama di pulau itu." en "A kingdom in southwest Kalimantan, around Ketapang and Sukadana. The Nagarakretagama names it among the main regions of the island.",
            Kelebihan(listOf("Hasil hutan: memetik makanan 20% dan mengambil batu 20% lebih cepat" en "Forest produce: gathers food 20% and stone 20% faster"),
                kumpul = mapOf(Sumber.MAKANAN to 1.2f, Sumber.BATU to 1.2f)),
        ),
        ProfilKerajaan(
            "dipa", "Negara Dipa", "Kalimantan" en "Kalimantan", 115.2f, -2.4f, "Candi Agung" en "Candi Agung", "Maharaja", "sekitar abad ke-14" en "around the 14th century",
            "Pendahulu Banjar, berpusat di Amuntai. Hikayat Banjar menyebut Empu Jatmika mendirikan Candi Agung di sana." en "The forerunner of Banjar, seated in Amuntai. The Hikayat Banjar says Empu Jatmika built the Candi Agung temple there.",
            Kelebihan(listOf("Kayu ulin: semua bangunan 20% lebih kuat" en "Ulin wood: all buildings are 20% stronger"), nyawaBangunan = 1.2f),
        ),
        ProfilKerajaan(
            "kutai", "Kutai", "Kalimantan" en "Kalimantan", 116.7f, -0.2f, "Candi" en "Temple", "Maharaja", "abad ke-4 sampai ke-17" en "4th to 17th century",
            "Kerajaan tertua di Nusantara yang meninggalkan tulisan. Tujuh yupa di Muara Kaman memuji Raja Mulawarman yang menyedekahkan dua puluh ribu ekor sapi." en "The oldest kingdom in Nusantara to leave written records. Seven yupa pillars at Muara Kaman praise King Mulawarman, who gave away twenty thousand cattle.",
            Kelebihan(listOf("Sedekah Mulawarman: hasil kandang kerbau 25% lebih cepat" en "Mulawarman's gift: buffalo pens yield 25% faster", "Pasukan pulih 50% lebih cepat" en "Troops recover 50% faster"),
                panen = mapOf(JenisBangunan.PETERNAKAN to 1.25f), pulih = 1.5f),
        ),
        ProfilKerajaan(
            "gowa", "Gowa", "Sulawesi" en "Sulawesi", 119.5f, -5.2f, "Balla Lompoa" en "Balla Lompoa", "Somba", "abad ke-14 sampai ke-20" en "14th to 20th century",
            "Kerajaan orang Makassar yang menjadi bandar bebas rempah pada abad ke-16 dan ke-17, dijaga deretan benteng seperti Somba Opu." en "A Makassarese kingdom that became a free spice port in the 16th and 17th centuries, guarded by a line of forts such as Somba Opu.",
            Kelebihan(listOf("Somba Opu: pagar, benteng, dan menara 25% lebih kuat" en "Somba Opu: walls, forts, and towers are 25% stronger", "Menara menjangkau 1 petak lebih jauh" en "Towers reach 1 tile farther"),
                nyawaPertahanan = 1.25f, jangkauMenara = 1f),
        ),
        ProfilKerajaan(
            "luwu", "Luwu", "Sulawesi" en "Sulawesi", 120.4f, -2.8f, "Langkanae" en "Langkanae", "Datu", "sekitar abad ke-14 sampai ke-20" en "around the 14th to 20th century",
            "Kerajaan Bugis tertua, latar kisah La Galigo. Besi berpamor dari daerahnya dicari sampai ke Jawa." en "The oldest Bugis kingdom and the setting of the La Galigo epic. Its patterned iron was sought as far away as Java.",
            Kelebihan(listOf("Pamor Luwu: menempa di bengkel 35% lebih murah dan cepat" en "Pamor of Luwu: forging at the smithy is 35% cheaper and faster", "Prajurit menyerang 8% lebih kuat" en "Spearmen attack 8% stronger"),
                daya = mapOf(JenisUnit.PRAJURIT to 1.08f), tempa = 0.65f),
        ),
        ProfilKerajaan(
            "ternate", "Ternate", "Maluku" en "Maluku", 127.3f, 0.8f, "Kedaton" en "Kedaton", "Kolano", "abad ke-13 sampai sekarang" en "13th century to the present",
            "Kesultanan pulau cengkih di kaki Gunung Gamalama. Pada masa Sultan Baabullah pengaruhnya menjangkau banyak pulau di timur." en "The sultanate of the clove island at the foot of Mount Gamalama. Under Sultan Baabullah its influence reached many eastern islands.",
            Kelebihan(listOf("Kebun cengkih: tiap 10 makanan dari kebun juga menghasilkan 4 emas" en "Clove gardens: every 10 food from a garden also yields 4 gold"), rempah = 4),
        ),
        ProfilKerajaan(
            "jailolo", "Jailolo", "Halmahera" en "Halmahera", 127.5f, 1.1f, "Sasadu" en "Sasadu", "Kolano", "abad ke-13 sampai ke-16" en "13th to 16th century",
            "Satu dari empat kerajaan Moloku Kie Raha, berpusat di barat Halmahera, pulau yang kaya sagu." en "One of the four kingdoms of Moloku Kie Raha, seated in western Halmahera, an island rich in sago.",
            Kelebihan(listOf("Hutan sagu: memetik makanan di alam 40% lebih cepat" en "Sago forest: gathers wild food 40% faster"), kumpul = mapOf(Sumber.MAKANAN to 1.4f)),
        ),
        ProfilKerajaan(
            "sahulau", "Sahulau", "Seram" en "Seram", 128.9f, -3.2f, "Baileo" en "Baileo", "Latu", "sebelum abad ke-17" en "before the 17th century",
            "Kerajaan orang Alifuru di Seram, di sekitar Teluk Elpaputih, yang dikenang lewat tuturan negeri-negeri di Maluku Tengah." en "An Alifuru kingdom on Seram, around Elpaputih Bay, remembered in the oral tradition of central Maluku.",
            Kelebihan(listOf("Pendekar Alifuru: pendekar bernyawa 15% lebih banyak" en "Alifuru fighters: swordsmen have 15% more health", "Tidak melambat di dalam hutan" en "Not slowed by forest"),
                nyawa = mapOf(JenisUnit.PENDEKAR to 1.15f), paham = true),
        ),
        ProfilKerajaan(
            "onin", "Onin", "Papua" en "Papua", 132.3f, -2.9f, "Balai Raja" en "Royal Hall", "Raja", "sejak sekitar abad ke-14" en "since around the 14th century",
            "Negeri di Semenanjung Onin, Fakfak, yang berdagang pala dan kulit kayu masoi. Diduga inilah Wwanin yang disebut dalam Nagarakretagama (1365)." en "A land on the Onin Peninsula, Fakfak, that traded nutmeg and masoi bark. It is thought to be the Wwanin named in the Nagarakretagama (1365).",
            Kelebihan(listOf("Pemburu Papua: pemanah menyerang 12% lebih kuat" en "Papuan hunters: archers attack 12% stronger", "Menebang kayu 15% lebih cepat" en "Chops wood 15% faster"),
                kumpul = mapOf(Sumber.KAYU to 1.15f), daya = mapOf(JenisUnit.PEMANAH to 1.12f)),
        ),
    )

    private val menurutKode = semua.associateBy { it.kode }

    fun dari(kode: String): ProfilKerajaan? = menurutKode[kode]
    fun nama(kode: String) = menurutKode[kode]?.nama ?: kode
}
