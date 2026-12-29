package id.aon.inti

import kotlin.math.ceil
import kotlin.math.roundToInt

/** Satu pokok di dalam bab: judul, beberapa kalimat pendek, dan gambar kecil bila ada. */
class Butir(val judul: String, val isi: List<String>, val contoh: Contoh? = null) {
    constructor(judul: String, vararg isi: String, contoh: Contoh? = null) : this(judul, isi.toList(), contoh)
}

class Bab(val judul: String, val ringkas: String, val butir: List<Butir>)

/**
 * Isi layar "Cara bermain".
 *
 * Menambah fitur: tulis penjelasannya di bab yang cocok, atau buat fungsi bab baru dan daftarkan di
 * [bab]. Bangunan, satuan, tempaan, zaman, dan tingkat lawan muncul sendiri dari enumnya masing-masing.
 * Angka diambil dari kode, jangan diketik ulang. Hanya jelaskan yang sudah bisa dimainkan.
 */
object Panduan {
    /** Saran di layar pilihan tingkat kesulitan. */
    const val SARAN_PEMULA = "Baru pertama bermain? Pakai satu lawan bertingkat Mudah, atau tanpa lawan (Sandbox) untuk belajar tanpa diserang."

    /** Bab pertama sengaja tentang menang dan kalah: itu yang paling dulu ditanyakan pemain baru. */
    val bab: List<Bab> by lazy {
        listOf(
            menangKalah(), langkahAwal(), kerajaan(), kendali(), layar(), sumberDaya(), bangunan(), kampung(), pasukan(), kapal(), satuanKhas(), tipuDaya(),
            zaman(), tuahCandi(), kehidupanKota(), alam(), bertahan(), menyerang(), tingkatLawan(), timDanDamai(), petaBuatan(), mainBersama(), kalauBingung(), istilah(),
        )
    }

    private fun menangKalah() = Bab(
        "Menang dan kalah", "Robohkan candi lawan, lindungi candimu",
        listOf(
            Butir(
                "Kamu MENANG bila candi lawan roboh",
                "Bila lawannya lebih dari satu, kerajaan terakhir yang candinya masih berdiri menjadi pemenang.",
                "Cukup candinya. Bangunan, warga, dan pasukan lawan yang lain tidak perlu dihabiskan.",
                "Yang setim menang bersama begitu semua lawannya runtuh. Baca bab Tim, damai, dan bermusuhan.",
                "Candi punya ${ribuan(JenisBangunan.CANDI.nyawa)} nyawa, dan bertambah tiap naik zaman, jadi bawalah pasukan yang cukup banyak.",
                contoh = Contoh.Gedung(JenisBangunan.CANDI),
            ),
            Butir(
                "Kamu KALAH bila candimu roboh",
                "Walaupun pasukan dan bangunanmu yang lain masih banyak, permainanmu langsung berakhir.",
                "Bila kerajaan lain masih bertarung, kamu boleh terus melihat dengan tombol Tonton.",
                "Candi yang rusak bisa diperbaiki gratis: pilih warga, lalu ketuk candi.",
            ),
            lindungiDatu(),
            Butir(
                "Selama candi berdiri, kamu belum kalah",
                "Kehilangan rumah, warga, atau seluruh pasukan belum berarti kalah. Latih lagi warga dari candi, lalu bangun kembali.",
            ),
            Butir(
                "Yang tidak menentukan menang",
                "Angka di sebelah gambar pedang hanya perbandingan kekuatan, bukan nilai akhir.",
                "Tidak ada batas waktu dan tidak ada seri.",
                "Gelar di layar akhir hanya kenang-kenangan dari cara bermainmu.",
                "Keluar saat main sendiri bukan berarti kalah: permainanmu tersimpan dan bisa dilanjutkan.",
            ),
            Butir(
                "Bangunan pusat tiap kerajaan bernama sendiri",
                "Ada yang memakai candi, keraton, puri, kedaton, atau rumah adat. Di panduan ini semuanya disebut candi.",
                "Bila candi sebuah kerajaan roboh, seluruh kotanya ikut runtuh dan kerajaan itu keluar dari permainan.",
            ),
            Butir(
                "Tanpa lawan (Sandbox)",
                "Bila tidak ada kerajaan lain yang ikut, tidak ada menang atau kalah. Cocok untuk belajar membangun kota.",
            ),
        ),
    )

    private fun lindungiDatu() = Butir(
        "Pilihan \"Lindungi Datu\"",
        "Bila dinyalakan sebelum bermain, tiap kerajaan punya seorang datu di medan, bermahkota dan berpayung. Kerajaan yang datunya gugur langsung runtuh, meskipun candinya masih berdiri.",
        "Pasukan sejauh ${Datu.JARI.toInt()} petak dari datu menyerang ${((Datu.SEMANGAT - 1) * 100).roundToInt()}% lebih kuat. Datu juga bisa bertarung, tetapi tidak bisa dilatih lagi.",
        "Tombol bergambar datu di tepi kanan memilihnya, dan memerah saat ia diserang. Tekan Berlindung untuk menyembunyikannya di candi; di sana ia aman selama candinya berdiri, tetapi tidak menyemangati siapa pun.",
        "Ia juga bisa mengisi menara. Tombol Pasukan tidak ikut memilih datu, supaya ia tidak terbawa menyerbu.",
        contoh = Contoh.Orang(JenisUnit.DATU),
    )

    private fun kerajaan() = Bab(
        "Kerajaan dan kelebihannya", "${DaftarKerajaan.semua.size} kerajaan di seluruh Nusantara",
        listOf(
            Butir(
                "Kerajaan menentukan letak dan cara bermain",
                "Kotamu berada di pulau tempat kerajaan itu dulu berdiri. Ukuran pulau di peta tidak sama dengan aslinya, supaya semua kota muat.",
                "Kerajaan di pulau yang sama bisa saling mendatangi lewat darat. Yang di pulau lain didatangi dengan kapal, dan mereka pun bisa datang kepadamu.",
            ),
        ) + DaftarKerajaan.semua.map { k ->
            Butir("${k.nama}, ${k.pulau}", k.kelebihan.teks + k.sejarah)
        },
    )

    private fun langkahAwal() = Bab(
        "Langkah awal", "Urutan yang aman untuk permainan pertama",
        listOf(
            Butir(
                "Sebelum mulai",
                "Di layar sebelum bermain, ketuk sebuah kerajaan di peta untuk membaca kelebihannya, lalu tekan Mainkan kerajaan ini atau Ikutkan sebagai bot.",
                "Lawan bisa dipilih sekaligus: Sepulau, Semua kerajaan, atau Tanpa lawan. Yang sepulau berjalan kaki kepadamu; yang di pulau lain harus menyeberang dengan kapal.",
                "Tiap lawan punya tingkatnya sendiri; ketuk tingkatnya di daftar untuk mengganti. Pakai ${Kesulitan.MUDAH.nama} untuk pertama kali, atau tanpa lawan supaya bisa belajar tanpa diserang.",
                "Di bagian Pilihan permainan, ${Pilihan.values().dropLast(1).joinToString { it.nama.lowercase() }}, dan ${Pilihan.values().last().nama.lowercase()} bisa dinyalakan atau dimatikan. Semua pilihanmu diingat untuk permainan berikutnya.",
                "Di dalam permainan, kartu petunjuk menuntunmu melewati langkah-langkah di bawah ini.",
            ),
        ) + Langkah.values().mapIndexed { i, l -> Butir("${i + 1}. ${l.judul}", l.petunjuk(), contoh = l.contoh) },
    )

    private fun kendali() = Bab(
        "Tombol dan gerakan jari", "Memilih, memerintah, membangun, melatih",
        listOf(
            Butir(
                "Memilih orang",
                "Ketuk satu orang untuk memilihnya. Ketuk dua kali untuk memilih semua yang sejenis di layar.",
                "Tahan jari sebentar lalu seret untuk memilih banyak orang. Bisa juga dengan tombol Blok, lalu seret.",
                "Tombol Warga dan Pasukan memilih semuanya sekaligus. Tombol Batal melepas pilihan.",
                contoh = Contoh.Orang(JenisUnit.WARGA),
            ),
            Butir(
                "Memberi perintah",
                "Pilih orangnya dulu, lalu ketuk tujuannya:",
                "• tanah: berjalan ke sana",
                "• pohon, semak, batu, atau emas: warga mengumpulkannya",
                "• rusa: warga memburunya",
                "• kebun, sawah, atau kandang: warga menggarapnya",
                "• bangunan yang belum jadi atau rusak: warga membangun atau memperbaikinya",
                "• orang atau bangunan lawan: menyerang",
            ),
            Butir(
                "Menggeser dan memperbesar peta",
                "Seret satu jari di tanah untuk menggeser. Cubit dengan dua jari untuk memperbesar atau memperkecil.",
                "Ketuk peta kecil di kanan atas untuk melompat ke tempat itu. Untuk pergi jauh, tekan tombol Peta di bawahnya, lalu ketuk sebuah tempat atau nama kerajaan.",
            ),
            Butir(
                "Membangun",
                "Pilih warga, lalu ketuk gambar bangunan di bawah layar. Seret rancangannya atau ketuk tanah untuk memindah letaknya, lalu tekan Letakkan.",
                "Kotak hijau di sekelilingnya boleh menjadi tengah bangunan, yang merah tidak.",
                "Gambar yang pudar berarti bahannya belum cukup atau zamannya belum tiba. Ketuk saja untuk membaca syaratnya.",
                "Makin banyak warga yang membangun, makin cepat jadinya.",
                contoh = Contoh.Gedung(JenisBangunan.RUMAH),
            ),
            Butir(
                "Mengatur bangunan yang sudah berdiri",
                "Ketuk bangunannya tanpa memilih orang. Tombolnya muncul di bawah layar.",
                "Kirim warga menyuruh seorang yang menganggur ke sana untuk membangun, memperbaiki, atau menggarap ladangnya. Alihkan warga mengambil yang sedang bekerja di tempat lain.",
                "Pindah membangun ulang bangunan itu di tempat lain, 30% lebih murah daripada mendirikannya. Selagi dibangun ulang, manfaatnya berhenti dulu.",
                "Bongkar mengembalikan separuh bahannya, atau kurang bila bangunannya rusak.",
                contoh = Contoh.Gedung(JenisBangunan.LUMBUNG),
            ),
            Butir(
                "Melatih orang",
                "Ketuk candi untuk melatih warga, atau barak untuk melatih pasukan, lalu ketuk gambar orangnya.",
                "Satu bangunan bisa mengantrekan ${Permainan.ANTREAN_MAKS} orang.",
                "Tombol Kumpul menentukan ke mana yang baru dilatih langsung pergi. Bila kamu memilih pohon atau tambang, warga baru langsung bekerja di sana.",
                contoh = Contoh.Gedung(JenisBangunan.BARAK),
            ),
            Butir(
                "Jeda dan kecepatan",
                "Tombol di kiri atas: jeda, normal, 2×, dan 3×. Selagi dijeda kamu tetap bisa memilih orang dan memberi perintah.",
            ),
            Butir(
                "Menyimpan dan keluar",
                "Ketuk tanda tiga garis di kanan atas untuk menyimpan, membuka pengaturan, membaca panduan ini, atau keluar.",
                "Permainan juga tersimpan sendiri secara berkala dan saat kamu meninggalkan aplikasi.",
            ),
        ),
    )

    private fun layar() = Bab(
        "Membaca layar", "Arti angka, warna, dan tombol di tepi layar",
        listOf(
            Butir(
                "Baris paling atas",
                "Persediaanmu, dari kiri: kayu, makanan, emas, batu, lalu penduduk.",
                "Penduduk 6/${Permainan.KAPASITAS_AWAL} berarti ada 6 orang dan tempat tinggal untuk ${Permainan.KAPASITAS_AWAL} orang.",
            ),
            Butir(
                "Baris kedua",
                "Biru di kiri adalah kerajaanmu, merah di kanan adalah lawan. Angka di sebelah gambar pedang menunjukkan kekuatannya.",
                "Bila lawannya lebih dari satu, ketuk nama lawan untuk melihat lawan berikutnya. Sekutu tidak ikut ditampilkan di sini.",
                "Di tengah ada jam di dalam permainan, siang atau malam, dan musimnya. Kotak kecil berangka di dekat tombol kecepatan menunjukkan lama kamu bermain.",
                "Saat HP dipegang mendatar, baris ini menyatu dengan baris paling atas.",
            ),
            Butir(
                "Peta kecil",
                "Menampilkan daerah di sekitar tempat yang sedang kamu lihat. Kotak biru dan titik putih milikmu; yang merah milik lawan.",
                "Kuning berarti emas, kelabu berarti batu, merah muda berarti semak makanan.",
                "Lingkaran merah yang berdenyut menunjukkan tempat kamu diserang.",
            ),
            Butir(
                "Tombol Peta",
                "Membuka peta seluruh Nusantara beserta daftar kerajaan yang ikut bermain, zamannya, dan kekuatannya.",
                "Ketuk sebuah kerajaan untuk melihat kotanya. Tanda silang merah berarti kerajaan itu sudah runtuh.",
            ),
            Butir(
                "Tombol statistik",
                "Bergambar tiga batang, di sebelah lama bermain. Isinya zaman, tempat unit yang terpakai, pasukan, kekuatan, tim, dan hubungan tiap kerajaan denganmu.",
                "Permainan tetap berjalan selama layarnya terbuka. Tombolnya memerah bila ada kerajaan yang menawarkan damai.",
            ),
            Butir(
                "Garis nyawa",
                "Hijau milikmu, biru milik sekutu, dan merah milik lawan.",
            ),
            Butir(
                "Tombol di tepi kanan",
                "Kentongan: semua warga berlindung. Ketuk lagi bila sudah aman.",
                "Gambar warga dengan angka: banyaknya warga yang menganggur. Ketuk untuk menemukannya.",
                "Lambang bulat dengan hitungan mundur: tuah candimu, sejak Zaman ${Tuah.ZAMAN.nama}. Lambang kerajaan lain berderet di kiri atas.",
                "Angka 1, 2, 3: regu. Pilih pasukan lalu tahan tombolnya untuk menyimpan; ketuk untuk memanggilnya; ketuk dua kali untuk melihat ke sana.",
            ),
            Butir(
                "Pesan singkat",
                "Bila perintahmu tidak bisa dilakukan, alasannya muncul di bawah baris atas, misalnya \"Kayu kurang\".",
            ),
        ),
    )

    private fun sumberDaya() = Bab(
        "Sumber daya dan makanan", "Kayu, makanan, emas, batu",
        listOf(
            Butir(
                "Kayu", "Dari pohon. Dipakai untuk hampir semua bangunan dan untuk melatih pemanah.",
                contoh = Contoh.Hasil(Sumber.KAYU),
            ),
            Butir(
                "Makanan", "Dari semak buah, rusa buruan, kebun, sawah, dan kandang. Dipakai untuk melatih orang dan naik zaman.",
                contoh = Contoh.Hasil(Sumber.MAKANAN),
            ),
            Butir("Emas", "Dari tambang emas dan pajak istana. Dipakai untuk pasukan, tempaan, dan naik zaman.", contoh = Contoh.Hasil(Sumber.EMAS)),
            Butir("Batu", "Dari tambang batu. Dipakai untuk barak, istana, menara, dan benteng.", contoh = Contoh.Hasil(Sumber.BATU)),
            Butir(
                "Mengantar hasil",
                "Seorang warga membawa ${Permainan.MUATAN_MAKS} sekali jalan ke candi atau lumbung terdekat, lalu kembali bekerja sendiri.",
                "Dirikan lumbung di dekat tempat kerja supaya jalannya pendek dan hasilnya lebih cepat terkumpul.",
                contoh = Contoh.Gedung(JenisBangunan.LUMBUNG),
            ),
            Butir(
                "Habis dan tumbuh lagi",
                "Pohon dan semak tumbuh lagi sesudah sekitar ${menit(Sumber.KAYU.tumbuh)} menit. Emas dan batu tidak tumbuh lagi, tetapi isi gunung sangat banyak.",
                "Tunggul pohon dan puing bangunan bisa dibersihkan: pilih warga, ketuk tunggul atau puingnya, lalu Bersihkan.",
            ),
            Butir(
                "Ladang dan kandang",
                "Pilih warga, lalu ketuk ladangnya. Satu ladang bisa digarap beberapa warga.",
                "Bila isinya habis, penggarapnya mengisi ulang sendiri dan gratis.",
                contoh = Contoh.Gedung(JenisBangunan.SAWAH),
            ),
            Butir(
                "Berburu rusa",
                "Kawanan rusa merumput di luar kota, di tepi hutan. Pilih beberapa warga, lalu ketuk seekor rusa: mereka mendekat dan melemparkan lembing.",
                "Seekor rusa memberi ${Rimba.DAGING} makanan, dan pemburu memikul ${Rimba.PIKULAN} sekali jalan. Sesudah habis, mereka mencari rusa berikutnya di dekat situ.",
                "Sekali terkena lembing, seluruh kawanan lari. Rusa juga lari dari pasukan, jadi biarkan warga yang berburu.",
                "Sisakan sedikitnya dua ekor supaya kawanannya bertambah lagi. Kawanan yang habis muncul lagi di tempat lain.",
                contoh = Contoh.Orang(JenisUnit.RUSA),
            ),
            Butir(
                "Jual beli di pasar",
                "Ketuk pasarmu untuk menukar kayu, makanan, atau batu dengan emas, tiap ${Dagang.PAKET} satuan. Berguna bila satu bahan berlebih dan yang lain kurang.",
                "Harga wajarnya ${Dagang.JUAL} emas saat menjual dan ${Dagang.BELI} emas saat membeli. Harga turun bila sering kamu jual, naik bila sering kamu beli, dan mendekati wajar lagi tiap hari.",
                "Pasar tutup di malam hari.",
                contoh = Contoh.Gedung(JenisBangunan.PASAR),
            ),
            Butir(
                "Warga menganggur",
                "Bila seorang warga berhenti bekerja, sebabnya muncul sebagai pesan singkat, misalnya karena sumbernya habis.",
                "Warga yang diam sekitar ${menit(Permainan.DETIK_DIAM)} menit di siang hari akan membantu sendiri: membangun, atau mengumpulkan yang terdekat.",
            ),
        ),
    )

    private fun bangunan(): Bab {
        fun kelompok(j: JenisBangunan) = if (j.pertahanan) 3 else if (j.pesisir) 2 else if (j.panen > 0f) 1 else 0
        return Bab(
            "Bangunan", "Biaya dan kegunaan tiap bangunan",
            listOf(
                Butir(
                    "Aturan membangun",
                    "Hanya warga yang bisa membangun.",
                    "Tanah kotamu terbentang ${Permainan.JARI_KAWASAN.toInt()} petak dari candi. Batasnya bergaris emas saat kamu memilih letak; pagar, menara, dan dermaga boleh ${Permainan.LEBIH_PAGAR.toInt()} petak di luarnya.",
                    "Tiap bangunan yang sudah jadi, selain pagar dan menara, menambah ${Permainan.JARI_LUAS.toInt()} petak di sekelilingnya. Jadi kota bisa diluaskan sampai ke tambang yang jauh.",
                    "Tanah kerajaan lain tidak bisa dibangun selama kerajaannya masih berdiri.",
                    "Tiap naik zaman, semua bangunan bertambah kokoh ${persen(Zaman.KEDATUAN.kokoh - 1f)}.",
                ),
            ) + JenisBangunan.values().sortedBy(::kelompok).map { j ->
                Butir(j.nama + sejak(j.zaman), j.keterangan, Contoh.Gedung(j))
            },
        )
    }

    private fun pasukan() = Bab(
        "Pasukan", "Siapa kuat melawan siapa",
        listOf(
            Butir(
                "Saling mengalahkan",
                "Prajurit unggul atas pemanah dan gajah perang.",
                "Pemanah unggul atas pendekar.",
                "Pendekar unggul atas prajurit.",
                "Gajah perang kuat melawan kerumunan dan bangunan.",
                "Lihat dulu pasukan lawan, lalu latih yang unggul atasnya. Pasukan campuran paling aman.",
            ),
        ) + Latihan.values().filter { !it.unit.laut && !it.unit.dagang && it.unit.khas == null && !it.unit.khusus }.map(::satuan) + listOf(
            Butir(
                "Naik pangkat",
                Pangkat.values().filter { it.perlu > 0 }.map {
                    "Mengalahkan ${it.perlu} lawan bersenjata: ${it.nama}, ${persen(it.bonus)} lebih kuat."
                } + "Tandanya emas di atas kepala. Pasukan lama lebih berharga, jangan asal dikorbankan.",
            ),
            Butir(
                "Memulihkan yang terluka",
                "Pasukan pulih perlahan bila beristirahat di dekat candi atau istana, dan lebih cepat di dekat balai tabib.",
                contoh = Contoh.Gedung(JenisBangunan.BALAI_TABIB),
            ),
        ),
    )

    private fun kampung() = Bab(
        "Kampung dan pedagang", "Mencari sahabat di luar kota",
        listOf(
            Butir(
                "Kampung merdeka",
                "Di seluruh Nusantara ada ${Nusantara.kampung.size} kampung yang tidak memihak siapa pun. Di peta kecil dan peta besar tandanya belah ketupat putih.",
                "Kampung yang memihakmu memberi hasil terus-menerus selama permainan: emas, kayu, makanan, atau batu. Beberapa memberi kemudahan, misalnya pasukan gajah lebih murah.",
                "Ketuk sebuah kampung untuk membaca hasilnya, siapa yang dipihaknya, dan cara merangkulnya.",
            ),
            Butir(
                "Merangkul dengan upeti",
                "Ketuk kampungnya, lalu Kirim upeti. Utusanmu berjalan ke sana, dan begitu ia tiba kampung itu bersahabat denganmu tanpa perang.",
                "Upeti pertama ${Kampung.UPETI} emas, dan bertambah ${Kampung.UPETI_TAMBAH} emas untuk tiap kampung yang sudah memihakmu.",
                "Kampung di seberang laut baru bisa dikirimi upeti sesudah kamu punya dermaga. Bila kerajaan lain mendahuluimu, emasnya kembali.",
            ),
            Butir(
                "Merebut dengan pasukan",
                "Kampung yang sudah memihak kerajaan lain hanya bisa direbut. Bawa pasukan ke dekat balainya dan bertahan di sana sampai bilahnya penuh.",
                "${Kampung.REGU} orang perlu sekitar ${Kampung.LAMA_REBUT.roundToInt()} detik. Selama pasukan dua kerajaan ada di sana, tidak ada yang bisa menguasainya.",
                "Kampung yang merdeka juga boleh direbut begitu saja, tanpa membayar upeti. Penduduknya tidak bisa diserang.",
                "Pasukanmu tidak harus tinggal di sana sesudahnya, tetapi lawan bisa merebutnya kembali.",
            ),
            Butir(
                "Berdagang",
                "Latih pedagang di pasar. Ia berjalan sendiri ke kampung yang bersahabat, memuat barang, lalu pulang membawa emas ke pasar.",
                "Makin jauh kampungnya, makin banyak emasnya. Pilih pedagangnya lalu ketuk sebuah kampung untuk menentukan tujuannya.",
                "Jalur yang sering dilewati pedagang dijadikan jalan oleh tukang istana, dan di jalan mereka berjalan lebih cepat.",
                "Pedagang tidak bersenjata. Lawan bisa mencegatnya, jadi jaga jalurnya; dan kamu pun bisa mencegat pedagang lawan.",
            ),
        ) + Latihan.values().filter { it.unit.dagang && it.unit.khas == null }.map(::satuan) + Butir(
            "Hasil tiap kampung",
            Nusantara.kampung.sortedWith(compareBy({ it.sumber?.ordinal ?: Sumber.values().size }, { -it.semenit })).groupBy { it.hasil }
                .map { (hasil, daftar) -> "• ${besar(hasil)}: ${daftar.joinToString(", ") { it.nama }}" },
        ),
    )

    private fun satuanKhas() = Bab(
        "Satuan khas", "Yang hanya dimiliki satu kerajaan",
        listOf(
            Butir(
                "Satu untuk tiap kerajaan",
                "Sejak Zaman ${Zaman.KEDATUAN.nama} tiap kerajaan bisa melatih satu satuan yang tidak dimiliki kerajaan lain, di barak atau di dermaga. Tombolnya bertanda bintang.",
                "Tiap satuan khas termasuk satu golongan. Yang bergolongan pendekar, misalnya, unggul atas prajurit dan kalah oleh pemanah seperti pendekar biasa.",
                "Kelebihan kerajaanmu untuk suatu golongan berlaku juga bagi satuan khasnya.",
                "Gowa punya dua: selain tubarani di barak, dermaganya membuat padewakang, kapal dagang yang bersenjata.",
                "Kemampuan yang berpengaruh pada orang di dekatnya berlaku sejauh ${Khas.JARI_PENGARUH.toInt()} petak dan tidak bertumpuk, jadi sebarkan mereka di antara pasukanmu.",
            ),
        ) + DaftarKerajaan.semua.flatMap { k -> Latihan.semuaKhas(k.kode).map { satuan(it, k.nama) } },
    )

    /** [kerajaan] = nama pemiliknya bila khas. */
    private fun satuan(l: Latihan, kerajaan: String? = null): Butir {
        val u = l.unit
        return Butir(
            if (kerajaan != null) "$kerajaan: ${l.nama}" else besar(l.nama) + sejak(l.zaman),
            listOfNotNull(
                u.khas?.asal,
                besar(u.keunggulan) + ".",
                "Golongan ${u.golongan.nama}.".takeIf { u.khas != null },
                "Dilatih di ${l.tempat.nama.lowercase()}: ${biaya(l.biaya)}, ${l.lama.roundToInt()} detik.",
                "Nyawa ${u.nyawa}" + if (u.daya > 0) ", daya serang ${u.daya}; bertambah tiap naik zaman." else "; bertambah tiap naik zaman.",
                "${if (u == JenisUnit.DUKUN) "Merapal" else if (u == JenisUnit.JUNG_PERANG) "Menembak" else if (u.khas != null) "Menyerang" else "Memanah"} sejauh ${u.jangkau.toString().removeSuffix(".0").replace('.', ',')} petak.".takeIf { u.jarakJauh },
                "Memakan ${u.tempat} tempat tinggal.".takeIf { u.tempat > 1 },
                "Paling banyak ${l.batas} sekaligus.".takeIf { l.batas > 0 },
            ),
            Contoh.Orang(u),
        )
    }

    private fun tipuDaya() = Bab(
        "Telik sandi, dukun, dan tabib", "Menyusup, menjaga, menyihir, dan menyembuhkan",
        listOf(
            Butir(
                "Bertugas sendiri-sendiri",
                "Telik sandi, anjing, dan dukun tidak ikut terpilih dengan tombol Pasukan: ketuk orangnya untuk memilihnya. Tabib ikut, supaya selalu mengiringi pasukanmu.",
                "Keempatnya tidak merebut kampung dan tidak masuk menara.",
                "Korbannya selalu diberi tahu: siapa yang mencuri, siapa yang menyihir, dan di mana.",
            ),
            satuan(Latihan.TELIK_SANDI),
            Butir(
                "Memakai telik sandi",
                "Ia tampak seperti prajurit kerajaan yang didekatinya, jadi tidak diserang siapa pun. Di layarmu ia bertanda topeng.",
                "Ketuk pusat kota, lumbung, atau pasar lawan: ia mencuri ${Sandi.PERSEN_CURIAN}% emasnya, paling banyak ${Sandi.CURIAN_TERBANYAK}.",
                "Barak, dermaga, bengkel, balai tabib, atau menara: bangunannya berhenti bekerja ${Sandi.LAMA_KACAU.toInt()} detik.",
                "Rumah atau istana: ${Sandi.LAMA_INTIP.toInt()} detik kamu melihat semua yang dilihat lawan, beserta isi gudangnya.",
                "Ia hanya sekali pakai, dan tidak bisa menembus pagar yang rapat. Cari celahnya.",
            ),
            Butir(
                "Menangkap telik sandi",
                "Curigai prajurit yang berjalan sendirian ke lumbung. Bila ia tidak menurut saat diketuk, ia bukan orangmu.",
                "Pilih pasukan, lalu ketuk dia: begitu didekati, penyamarannya terbongkar ${Sandi.LAMA_TERBONGKAR.toInt()} detik dan ia bisa diserang.",
                "Berlama-lama di dekat menara juga membongkarnya. Yang paling ampuh adalah anjing penjaga.",
            ),
            satuan(Latihan.ANJING),
            Butir(
                "Menempatkan anjing penjaga",
                "Taruh di dekat lumbung, pasar, dan pusat kota. Ia mencium telik sandi dan pasukan yang memadamkan obornya sejauh ${Sandi.JARAK_ENDUS.toInt()} petak, lalu menggonggong.",
                "Telik sandi mati oleh sekali gigit, dan mantra dukun batal bila ia digigit. Melawan prajurit, pendekar, atau gajah ia kalah.",
                "Ia menjaga satu tempat saja: lawan yang lari jauh tidak dikejar, dan ia kembali ke posnya. Ia tidak bisa merusak bangunan.",
            ),
            satuan(Latihan.DUKUN),
            Butir(
                "Memakai dukun",
                "Pilih dukunnya, lalu ketuk seorang lawan. Sesudah mantranya selesai, orang itu menjadi milikmu selama dukunnya hidup.",
                "Satu dukun hanya mengendalikan satu orang. Ketuk lawan lain untuk berganti; yang lama kembali ke kerajaannya.",
                "Yang tidak mempan: datu, sesama dukun, bangunan, kapal, dan orang yang sudah dikendalikan.",
            ),
            Butir(
                "Melawan dukun",
                "Ikuti cahaya hijau dari orangmu yang disihir: di ujungnya ada dukun itu. Begitu ia gugur, orangmu langsung kembali.",
                "Pemanah dan menara menjangkaunya lebih jauh daripada mantranya. Ia juga kewalahan bila didatangi beberapa orang sekaligus.",
                "Orang sejauh ${Permainan.JARI_TABIB.toInt()} petak dari balai tabib kerajaannya sendiri kebal dari mantra. Jauh dari kota, tabiblah yang melindungi mereka.",
                contoh = Contoh.Gedung(JenisBangunan.BALAI_TABIB),
            ),
            satuan(Latihan.TABIB),
            Butir(
                "Memakai tabib",
                "Bawa ia bersama pasukanmu: orang sejauh ${JARI_PENGOBATAN.toInt()} petak darinya tidak mempan disihir. Saat pasukanmu menyerang, ia menunggu di belakang mereka.",
                "Selama ia berhenti, yang terluka di sekitarnya pulih sesudah pertempuran reda, lebih lambat daripada di dekat candi atau balai tabib.",
                "Orangmu sudah telanjur disihir? Pilih tabibmu, lalu ketuk orang itu. Sesudah ${Pengobatan.LAMA_BEBAS.toInt()} detik didampingi, ia bebas, dan selama itu kalian tidak saling menyerang.",
                "Ia lambat dan tidak bersenjata, jadi incar tabib lawan lebih dulu bila kamu memakai dukun.",
            ),
        ),
    )

    private fun kapal() = Bab(
        "Laut dan kapal", "Menyeberang, menangkap ikan, dan perang laut",
        listOf(
            Butir(
                "Dermaga",
                "Pilih warga, pilih Dermaga, lalu letakkan di air yang menempel ke pantai. Di sinilah semua kapal dibuat.",
                "Kapal yang rusak pulih sendiri bila berlabuh di dekat dermaga.",
                contoh = Contoh.Gedung(JenisBangunan.DERMAGA),
            ),
            Butir(
                "Menaikkan pasukan ke jung",
                "Pilih pasukan atau warga, lalu ketuk jungmu. Jung merapat ke pantai terdekat dan mereka naik sendiri.",
                "Satu jung memuat ${JenisUnit.JUNG.muat} orang; gajah perang memakan ${JenisUnit.GAJAH.tempat} tempat. Angka di atas jung menunjukkan muatannya.",
                contoh = Contoh.Orang(JenisUnit.JUNG),
            ),
            Butir(
                "Mendarat di pulau lain",
                "Pilih jung yang berisi, lalu ketuk daratan tujuannya. Jung merapat, lalu semua turun dan berjalan ke tempat yang kamu ketuk.",
                "Ketuk laut bila hanya ingin berlayar. Tombol Turunkan menurunkan semuanya di pantai terdekat.",
                "Kawal jung dengan kapal perang. Jung yang karam jauh dari pantai menenggelamkan isinya; di dekat pantai mereka masih bisa berenang, tetapi terluka.",
            ),
            Butir(
                "Menangkap ikan",
                "Perahu nelayan yang baru jadi langsung mencari kawanan ikan. Untuk memilih tempatnya, pilih perahunya lalu ketuk ikan di laut.",
                "Sekali jalan ia membawa ${Permainan.MUATAN_PERAHU} makanan ke dermaga. Ikan berkembang lagi sesudah habis.",
                contoh = Contoh.Orang(JenisUnit.PERAHU),
            ),
            Butir(
                "Perang laut",
                "Lancaran cepat dan unggul atas jung perang serta kapal angkut. Jung perang menang atas bangunan di tepi pantai dan kapal yang bergerombol.",
                "Pemanah dan menara di pantai bisa mengenai kapal. Prajurit hanya bisa menyerang kapal yang merapat.",
            ),
            Butir(
                "Cukai di selat",
                "Kapal saudagar dari Cina dan Teluk Persia hilir mudik lewat selat-selat Nusantara. Mereka tidak memihak siapa pun dan tidak bisa diserang.",
                "Dermaga yang jaraknya paling jauh ${Cukai.JARI.toInt()} petak dari tengah selat memungut ${Cukai.SAUDAGAR} emas dari tiap kapal saudagar yang lewat, dan ${Cukai.KAPAL} emas dari kapal kerajaan lain.",
                "Saat memilih letak dermaga, selat di dekatnya bergaris biru, dan kartunya menyebut nama selatnya. Di peta besar selat bertanda ≈.",
                "Kapalmu juga membayar di selat yang dijaga lawan. Robohkan dermaganya bila ingin bebas lewat.",
            ),
            Butir(
                "Nama selatnya",
                Nusantara.SELAT.map { it.nama.removePrefix("Selat ") }.distinct().chunked(10).map { "• ${it.joinToString(", ")}" },
            ),
        ) + Latihan.values().filter { it.unit.laut && !it.unit.dagang && it.unit.khas == null }.map(::satuan),
    )

    private fun zaman() = Bab(
        "Zaman dan bengkel", "Cara menjadi lebih kuat",
        listOf(
            Butir(
                "Naik zaman",
                "Ketuk candi, lalu gambar zaman berikutnya. Warga bekerja lebih cepat, semua orang lebih kuat, dan pilihan baru terbuka.",
            ),
        ) + Zaman.values().filter { it != Zaman.WANUA }.map { z ->
            val baru = Latihan.values().filter { it.zaman == z && it.unit.khas == null }.map { it.nama } +
                listOfNotNull("satuan khas kerajaanmu".takeIf { z == Zaman.KEDATUAN }) +
                JenisBangunan.values().filter { it.zaman == z && !it.gerbang }.map { it.nama.lowercase() } +
                listOfNotNull("tuah candi".takeIf { z == Tuah.ZAMAN })
            Butir(
                "Zaman ${z.nama}",
                "Biaya: ${biaya(listOf(Sumber.MAKANAN to z.makanan, Sumber.EMAS to z.emas))}, ${z.lama.roundToInt()} detik.",
                "Terbuka: ${baru.joinToString(", ")}.",
            )
        } + Butir(
            "Bengkel",
            listOf("Menempa untuk seluruh kerajaan, satu per satu, masing-masing ${Ilmu.TINGKAT_MAKS} tingkat:") +
                Ilmu.values().map { "• ${it.nama}: ${it.manfaat} tiap tingkat" } +
                "Tingkat 2 memerlukan Zaman ${Ilmu.BILAH.zaman(2).nama}.",
            Contoh.Gedung(JenisBangunan.BENGKEL),
        ),
    )

    private fun tuahCandi() = Bab(
        "Tuah candi", "Kekuatan pamungkas tiap kerajaan",
        listOf(
            Butir(
                "Apa itu tuah",
                "Tiap kerajaan punya satu tuah. Tuahnya terbuka di Zaman ${Tuah.ZAMAN.nama}, siap sesudah ${menit(Tuah.LAMA_ISI)} menit, lalu terisi lagi setiap kali dipakai.",
                "Tuah membantu memenangkan pertempuran, bukan menggantikannya: candi dan datu tidak pernah habis nyawanya karena tuah.",
                "Bisa dimatikan di bagian Pilihan permainan sebelum mulai. Lawan juga memakainya.",
            ),
            Butir(
                "Melepas tuah",
                "Ketuk lambangnya di tepi kanan. Bila sudah siap, latarnya keemasan; bila belum, artinya dan sisa waktunya dijelaskan.",
                "Ketuk atau seret ke tempat yang dituju, lalu tekan Lepaskan. Tombolnya menyebut berapa yang akan terkena.",
                "Hanya tempat yang pernah didatangi yang bisa dituju.",
            ),
            Butir(
                "Bersiap menghadapi tuah lawan",
                "Hitungan mundur tuah semua kerajaan tampil di kiri atas. Yang merah bertulisan Siap! bisa dilepas kapan saja; ketuk lambangnya untuk membaca namanya.",
                "Sesudah dilepas ada aba-aba ${Tuah.ABA_ABA.toInt()} detik: lingkaran atau jalurnya sudah tampak di tanah. Bawa pasukanmu keluar dari sana.",
                "Jangan mengumpulkan semua pasukan di satu tempat bila tuah lawan sudah siap.",
            ),
        ) + JenisTuah.values().map { j ->
            val milik = Tuah.semua.filter { it.jenis == j }
            Butir(
                "Tuah ${j.nama}",
                listOf(besar(j.arti) + ".", when (j) {
                    JenisTuah.KUTUKAN -> "Lepaskan ke pasukan yang menyerbu kotamu, atau ke pembela kota lawan sebelum kamu menyerbu. Menara lawan juga melemah."
                    JenisTuah.AMUK -> "Kawanannya berlari menjauhi kotamu, sepanjang ${JenisTuah.PANJANG.toInt()} petak. Pakai untuk menjebol pagar dan membubarkan barisan."
                    JenisTuah.PERISAI -> "Lepaskan ke kota yang sedang diserbu, atau ke pasukanmu yang sedang merobohkan bangunan lawan."
                    JenisTuah.PEMULIHAN -> "Lepaskan di tengah pertempuran ke pasukan yang banyak terluka. Racun pada mereka juga hilang."
                    JenisTuah.BADAI -> "Paling berguna terhadap armada yang berkumpul dan kota di tepi laut."
                }) + milik.map { "• ${DaftarKerajaan.dari(it.kode)!!.nama}: ${it.nama}" },
                Contoh.Lambang(milik.first()),
            )
        },
    )

    private fun kehidupanKota() = Bab(
        "Kota, siang, dan malam", "Istana, pegawai, dan kehidupan warga",
        listOf(
            Butir(
                "Siang dan malam",
                "Siang berlangsung ${menit(Permainan.DETIK_SIANG)} menit, malam ${menit(Permainan.DETIK_MALAM)} menit.",
                "Malam hari warga pulang dan tidur, lalu bekerja lagi saat pagi. Warga yang kamu perintah di malam hari tetap bekerja malam itu.",
                "Pasukan tidak tidur dan tetap berjaga.",
            ),
            Butir(
                "Penduduk",
                "Candi menampung ${Permainan.KAPASITAS_AWAL} orang dan tiap rumah ${Permainan.PER_RUMAH} orang, sampai ${Permainan.KAPASITAS_MAKS}. Istana menambah sedikit lagi.",
                "Tiap ${menit(Permainan.DETIK_TUMBUH)} menit seorang anak tumbuh menjadi warga, selama masih ada tempat tinggal.",
                "Perempuan dan anak-anak menghidupkan kota. Mereka tidak bisa diperintah dan tidak memakan tempat.",
            ),
            Butir(
                "Alun-alun",
                "Lapangan di dekat candi. Warga yang baru dilatih menunggu di sana, kecuali kamu mengatur tempatnya dengan tombol Kumpul.",
                "Lantai dan hiasannya berganti tiap naik zaman, menurut adat kerajaannya. Alun-alun tidak bisa ditempati bangunan.",
            ),
            Butir(
                "Istana dan pegawainya",
                "Istana mempercepat kerja dan menambah tempat tinggal. Pegawainya datang sendiri tanpa biaya: menarik pajak emas, menyalakan obor, berpatroli, dan memperbaiki bangunan.",
                "Pegawai tukang membuat jalan, jembatan, dan sumur. Bila senggang ia memungut puing, menguras sumur yang kotor, dan menyapu alun-alun.",
                "Jalur yang sering dilewati orang dijadikan jalan, dan sungai yang sering direnangi diberi jembatan. Yang lama sepi dibongkar lagi.",
                "Orang berjalan lebih cepat di jalan, dan lebih pelan saat berenang di sungai.",
                contoh = Contoh.Gedung(JenisBangunan.ISTANA),
            ),
        ),
    )

    private fun alam() = Bab(
        "Kabut, malam, dan musim", "Yang tersembunyi di luar kotamu",
        listOf(
            Butir(
                "Kabut perang",
                "Tanah yang belum pernah didatangi gelap. Yang sudah ditinggalkan meredup: bangunan yang pernah dilihat masih tergambar, tetapi orang dan kapal lawan di sana tidak tampak.",
                "Orang, kapal, dan bangunanmu membuka kabut di sekelilingnya. Candi dan menara melihat paling jauh, lalu penunggang kuda dan kapal.",
                "Kirim satu orang untuk melihat keadaan sebelum mengirim pasukan. Letak semua kerajaan dan kampung tetap tertulis di peta besar.",
                "Kabut bisa dimatikan di layar sebelum bermain. Di room, pemilik room yang mengaturnya.",
            ),
            Butir(
                "Pandangan di malam hari",
                "Jarak pandang orang dan bangunan menyusut sepertiganya. Pasukan yang membawa obor terlihat dari jauh oleh lawan, begitu pula sebaliknya.",
            ),
            Butir(
                "Menyergap dari gelap",
                "Sejak hari mulai gelap, pilih pasukan lalu tekan Padamkan obor. Mereka baru terlihat lawan dalam ${Kabut.JARAK_PERGOK.toInt()} petak, atau bila mendekati obor dan menara.",
                "Serangan pertama dari gelap ${persen(Sergapan.DAYA - 1f)} lebih kuat. Sesudah menyerang, mereka terlihat selama ${Sergapan.KETAHUAN.toInt()} detik.",
                "Tanpa obor mereka berjalan ${persen(1f - Sergapan.LAJU)} lebih lambat. Obornya menyala lagi sendiri pada malam berikutnya.",
                "Lawan bertingkat ${Kesulitan.SULIT.nama} dan ${Kesulitan.SANGAT_SULIT.nama} juga melakukannya. Obor jalan dan menara di sekitar kotamu membuat mereka ketahuan.",
            ),
            Butir(
                "Harimau",
                "Sejak malam kedua, harimau kadang keluar dari hutan dan mengincar warga, pedagang, dan pemburu yang masih di luar. Aumannya terdengar lebih dulu.",
                "Harimau takut api dan pasukan. Warga aman di dekat obor yang menyala, di dekat pasukan, atau di dalam rumah.",
                "Pasukan bisa memburunya. Begitu pagi tiba, harimau kembali ke hutan.",
                contoh = Contoh.Orang(JenisUnit.HARIMAU),
            ),
            Butir(
                "Musim kemarau dan musim hujan",
                "Musim berganti tiap ${Musim.HARI} hari, dimulai dari kemarau. Nama musimnya tertulis di bawah jam.",
                "Di musim hujan sawah dipanen ${persen(Musim.PANEN_SAWAH - 1f)} lebih cepat, tetapi sungai meluap: orang berenang jauh lebih pelan dan terluka oleh arusnya.",
                "Karena itu jembatan menjadi penting. Jaga jembatanmu, atau serang selagi kemarau, saat sungai bisa direnangi di mana saja.",
            ),
        ),
    )

    private fun bertahan() = Bab(
        "Bertahan dari serangan", "Supaya candimu tidak roboh",
        listOf(
            Butir(
                "Saat muncul \"Kita diserang!\"",
                "Ketuk kentongan di tepi kanan. Warga berlindung di candi, istana, rumah, atau menara.",
                "Ketuk tombol Pasukan, lalu ketuk lawan yang datang.",
                "Muncul \"Emas dicuri!\" atau \"disihir!\"? Itu ulah telik sandi atau dukun; cara menangkalnya ada di babnya sendiri.",
                "Sesudah aman, ketuk kentongan lagi supaya warga kembali bekerja.",
            ),
            Butir(
                "Menara jaga",
                "Memanah lawan yang mendekat. Pilih orang lalu ketuk menara untuk mengisinya: panahnya bertambah dan lebih jauh.",
                "Untuk mengeluarkan mereka, ketuk menaranya, lalu Keluarkan.",
                contoh = Contoh.Gedung(JenisBangunan.MENARA),
            ),
            Butir(
                "Pagar dan benteng",
                "Pilih warga, buka Pertahanan, pilih pagarnya, lalu tarik dengan satu jari dari titik ke titik dan tekan Letakkan. Dua jari menggeser peta.",
                "Pagar yang memotong jalan menjadi gerbang. Gerbang terbuka sendiri untuk orangmu dan tertutup bagi lawan.",
                "Ketuk satu petak pagar untuk menjadikannya gerbang atau membongkarnya.",
                contoh = Contoh.Gedung(JenisBangunan.PAGAR),
            ),
            Butir(
                "Memperbaiki",
                "Pilih warga, lalu ketuk bangunan yang rusak. Gratis, paling banyak ${Permainan.TUKANG_PERBAIKAN} warga untuk satu bangunan.",
            ),
            Butir(
                "Kiat",
                "Jangan menunggu diserang: siapkan barak dan beberapa prajurit lebih awal, dan letakkan menara di dekat candi.",
                "Simpan pasukan di sekitar candi. Pasukan yang diam menyerang sendiri lawan yang mendekat.",
            ),
        ),
    )

    private fun menyerang() = Bab(
        "Menyerang lawan", "Dari kota sendiri sampai candi lawan",
        listOf(
            Butir(
                "Berangkat",
                "Kumpulkan pasukan dulu, jangan mengirim satu per satu. Simpan sebagai regu supaya mudah dipanggil.",
                "Cari kota lawan dengan tombol Peta, atau lewat kotak merah di peta kecil.",
                "Lawan sepulau didatangi dengan berjalan kaki. Untuk lawan di pulau lain, naikkan pasukan ke jung; baca bab Laut dan kapal.",
                "Pasukan yang berjalan ke tanah kosong akan melawan musuh yang ditemui di jalan.",
            ),
            Butir(
                "Merobohkan bangunan",
                "Ketuk bangunannya. Untuk daya serang yang sama, gajah perang merusak bangunan ${(JenisUnit.GAJAH.gempur / JenisUnit.PRAJURIT.gempur).roundToInt()} kali lebih kuat daripada prajurit, sedangkan pemanah hampir tidak berpengaruh.",
                "Bangunan tidak roboh dalam sekejap: seekor gajah perlu sekitar $hantamanRumah hantaman untuk sebuah rumah, jadi bawalah beberapa dan lindungi mereka.",
                contoh = Contoh.Orang(JenisUnit.GAJAH),
            ),
            Butir(
                "Mundur",
                "Pilih pasukan yang sedang bertempur, lalu ketuk tanah yang aman. Pulihkan di dekat candi, lalu serang lagi.",
            ),
            Butir(
                "Penentu kemenangan",
                "Arahkan pasukan ke candi lawan. Begitu candi itu roboh, kamu menang.",
                "Dengan pilihan Lindungi Datu, mengalahkan datunya sama saja. Ia biasanya di dekat candi, atau berlindung di dalamnya.",
                contoh = Contoh.Gedung(JenisBangunan.CANDI),
            ),
        ),
    )

    private fun tingkatLawan() = Bab(
        "Tingkat lawan", "Dari Mudah sampai Sangat Sulit",
        listOf(
            Butir("Adil di semua tingkat", "Modal dan kecepatan kerja lawan selalu sama denganmu. Yang berbeda hanya kecerdasannya."),
        ) + Kesulitan.values().sortedBy { -it.seranganPertama }.map { k ->
            Butir(
                k.nama,
                listOfNotNull(
                    "Serangan pertama paling cepat ${menit(k.seranganPertama)} menit sesudah mulai, dengan ${k.gelombangPertama} orang.",
                    "Tiap serangan membesar, sampai ${k.gelombangTerbesar} orang.",
                    "Pasukannya pulang membela kotanya bila diserang.".takeIf { k.membela },
                    "Memagari kotanya sedikit demi sedikit, dengan gerbang di jalan-jalannya.".takeIf { k.pagar > 0f },
                    "Menyesuaikan jumlah dan jenis pasukannya dengan pasukanmu.".takeIf { k.imbangi },
                    "Menjaga lumbungnya dengan anjing dan sesekali mengirim telik sandi.".takeIf { k.anjing > 0 && k.dukun == 0 },
                    "Memakai anjing penjaga, telik sandi, dan dukun, serta memeriksa prajurit yang mencurigakan di kotanya.".takeIf { k.dukun > 0 },
                    "Melatih tabib begitu mengenal dukun lawan.".takeIf { k.tabib > 0 },
                    "Langsung mengincar candimu, menyerang saat kamu lengah, dan mundur bila kalah jumlah.".takeIf { k.cerdik },
                ),
            )
        },
    )

    private fun timDanDamai() = Bab(
        "Tim, damai, dan bermusuhan", "Bersekutu, berdamai, atau mengingkarinya",
        listOf(
            Butir(
                "Memilih tim sebelum mulai",
                "Ketuk tombol tim di samping nama kerajaan, untukmu maupun untuk bot. Pilihannya Netral atau Tim ${Tim.huruf(1)} sampai Tim ${Tim.huruf(Tim.BANYAK)}. Yang netral melawan semuanya.",
                "Sekaligus untuk semua: Semua netral, Dua tim, atau Semua melawanku. Di room, pemiliknya yang mengatur tim, dan ada pilihan Pemain lawan bot.",
            ),
            Butir(
                "Yang setim atau berdamai",
                "Tidak saling menyerang, saling membukakan gerbang, dan melihat apa yang dilihat sekutunya.",
                "Tuah candi dan cukai selat tidak mengenai sekutu, dan kampung yang memihaknya tidak bisa direbut.",
                "Sekutumu mengenali telik sandimu, dan tidak bisa disusupi atau disihir. Orang yang sedang kamu sihir kembali kepadanya begitu kalian berdamai.",
                "Komputer bertingkat ${Kesulitan.values().filter { it.membela }.sortedBy { -it.seranganPertama }.joinToString { it.nama }} mengirim sebagian pasukannya membela kota sekutu yang sepulau.",
            ),
            Butir(
                "Menang bersama",
                "Permainan selesai begitu semua yang masih berdiri saling berdamai. Semuanya menang.",
                "Bila kerajaanmu runtuh tetapi timmu akhirnya menang, kamu ikut menang. Tekan Tonton untuk melihatnya sampai selesai.",
            ),
            Butir(
                "Pilihan \"${Pilihan.GANTI_TIM.nama}\"",
                "Mati bila tidak kamu ubah: tim yang dipilih sebelum mulai berlaku sampai selesai.",
                "Bila dinyalakan, setiap kerajaan bisa mengajukan damai atau menyatakan bermusuhan selama permainan, termasuk komputer.",
            ),
            Butir(
                "Mengajukan damai",
                "Buka tombol statistik, lalu tekan Ajukan damai di kerajaan yang dituju. Damai baru berlaku bila kerajaan itu menyetujuinya.",
                "Tawaran untukmu muncul di kiri atas dengan tombol Terima dan Tolak. Tawaran yang tidak dijawab ${Hubungan.LAMA_TAWARAN.toInt()} detik dianggap ditolak.",
                "Sesudah ditolak, tunggu ${Hubungan.JEDA_DITOLAK.toInt()} detik sebelum mengajukan lagi kepada kerajaan yang sama.",
                "Kalian menjadi satu tim bila semua anggota kedua tim sudah saling berdamai. Bila belum, hubungannya hanya berdamai.",
            ),
            Butir(
                "Menyatakan bermusuhan",
                "Tekan Nyatakan bermusuhan di layar statistik. Tidak perlu persetujuan siapa pun, dan kamu keluar dari tim yang sama dengannya.",
                "Berlaku ${Hubungan.LAMA_RETAK.toInt()} detik kemudian, supaya kedua pihak sempat menarik pasukannya.",
            ),
            Butir(
                "Kapan komputer mau berdamai",
                "Lebih mudah bila ia punya banyak lawan, sedang dikepung, atau ada kerajaan lain yang jauh lebih kuat darinya.",
                "Ia menolak bila merasa cukup kuat, bila kamu lawan terakhirnya, atau bila kamu pernah mengingkari damai dengannya.",
                "Ia juga bisa menawarkan damai lebih dulu saat terdesak. Tingkat ${Kesulitan.values().filter { it.imbangi }.sortedBy { -it.seranganPertama }.joinToString(" dan ") { it.nama }} bisa mengingkari damai bila kamu menjadi terlalu lemah.",
            ),
        ),
    )

    private fun petaBuatan() = Bab(
        "Peta lain dan editor peta", "Bermain di luar Nusantara, atau melukis petamu sendiri",
        listOf(
            Butir(
                "Memilih peta",
                "Tekan \"Ganti peta\" di layar Permainan baru, atau \"Peta buatan\" di layar awal. Ada ${PetaBawaan.RESEP.size} peta bawaan selain Nusantara, peta kiriman para pemain di Komunitas, dan buatanmu sendiri.",
                "Peta bawaan tidak perlu internet. Peta komunitas diunduh sekali saat dipakai, lalu bisa dimainkan lagi tanpa internet.",
            ),
            Butir(
                "Memilih titik muncul",
                "Di peta selain Nusantara, kerajaan mana pun boleh muncul di titik mana pun. Ketuk satu titik bernomor untuk tempatmu; tanpa itu permainan belum bisa dimulai.",
                "Untuk menempatkan lawan, ketuk kerajaannya di deret bawah peta, lalu ketuk titiknya. Yang tidak ditempatkan mendapat titik sendiri.",
                contoh = Contoh.Gedung(JenisBangunan.CANDI),
            ),
            Butir(
                "Melukis peta",
                "Tekan \"Buat peta baru\", lalu pilih ukuran dan dasarnya: tanah kosong, laut kosong, atau salah satu dari ${GayaPeta.values().size} gaya yang disusun game.",
                "Satu jari melukis dengan alat yang dipilih, dua jari menggeser dan memperbesar. \"Cermin\" melukis di sisi lain sekaligus, supaya semua pemain mendapat tanah yang sama.",
                "Taruh titik muncul dengan alat \"Titik\", ${StandarPeta.TITIK_MIN} sampai ${StandarPeta.TITIK_MAKS} buah. Kampung merdeka boleh ada, boleh tidak. Ketuk titik atau kampung yang sudah ada untuk menghapusnya.",
            ),
            Butir(
                "Syarat minimum",
                "Tiap titik muncul perlu tanah kering, lahan membangun, paling sedikit ${StandarPeta.BAHAN.getValue(Sumber.KAYU)} petak pohon, ${StandarPeta.BAHAN.getValue(Sumber.MAKANAN)} semak makanan, ${StandarPeta.BAHAN.getValue(Sumber.EMAS)} emas, dan ${StandarPeta.BAHAN.getValue(Sumber.BATU)} batu di sekitarnya, dan semua titik harus bisa saling didatangi.",
                "Tombol di kanan atas editor menunjukkan yang masih kurang. \"Lengkapi otomatis\" menambahkannya, dan hasilnya bisa diurungkan.",
                contoh = Contoh.Hasil(Sumber.KAYU),
            ),
            Butir(
                "Mengirim ke komunitas",
                "Buka menu editor, pilih \"Kirim ke komunitas\", lalu isi judul dan nama pembuatnya. Petanya langsung bisa dimainkan semua orang, sendiri maupun bersama.",
                "Semua orang membaca judul dan nama itu, jadi jangan menulis data pribadi. Petamu bisa diperbarui atau dihapus kapan saja lewat Buatanku.",
            ),
        ),
    )

    private fun mainBersama() = Bab(
        "Main bersama", "Bermain dengan orang lain lewat internet",
        listOf(
            Butir(
                "Masuk ke room",
                "Tekan \"Main bersama\" di layar Permainan baru, lalu isi namamu. Pilih room yang tersedia, atau buat room baru dan beri nama.",
                "Pilih \"Ikut bermain\" atau \"Menonton\". Room yang sudah berjalan hanya bisa ditonton.",
                "Semua pemain harus memakai versi game yang sama.",
            ),
            Butir(
                "Membuat room",
                "Pembuatnya menjadi pemilik room. Ia mengatur banyaknya slot pemain, kerajaan yang boleh dipilih, kerajaan yang dimainkan komputer (bot), dan tingkat bot.",
                "Ketuk sebuah kerajaan di peta untuk mengaturnya: boleh dipilih, bot, atau tidak ikut. Pilihan permainan, seperti kabut perang, juga diatur olehnya.",
                "\"Ganti peta\" memindahkan room ke peta bawaan atau peta komunitas. Pemain lain mengunduhnya sendiri, dan tiap pemain memilih titik munculnya di peta.",
                "Pemilik room bisa mengeluarkan orang dengan tombol ✕ di samping namanya. Bila pemiliknya pergi, orang lain di room menggantikannya.",
            ),
            Butir(
                "Memilih kerajaan dan mulai",
                "Tiap pemain memilih sendiri kerajaannya di peta atau di daftar, lalu menekan \"Siap\". Sesudah semuanya siap, pemilik room menekan \"Mulai bermain\".",
                "Penonton bisa mengisi slot pemain yang kosong, dan pemain bisa pindah menjadi penonton, selama permainan belum mulai.",
            ),
            Butir(
                "Obrolan",
                "Ketuk baris obrolan di room, atau tombol balon percakapan di kiri atas saat bermain. Permainan tetap berjalan selama kamu menulis, dan kalimat siap pakai cukup diketuk sekali.",
                "Pesan yang datang selama bermain tampil utuh di kiri atas untuk beberapa saat, jadi obrolannya tidak perlu dibuka. Ketuk pesannya untuk membalas.",
                "Semua orang di room membacanya, termasuk lawan dan penonton. Jangan menulis kata sandi atau data pribadi.",
            ),
            Butir(
                "Yang berbeda dari main sendiri",
                "Permainan tidak bisa dijeda, dipercepat, atau disimpan. Membuka menu tidak menghentikan pemain lain.",
                "Perintahmu dijalankan sekejap kemudian, sebab harus terjadi bersamaan di semua HP.",
                "Aturan menang dan kalah tetap sama: kerajaan atau tim terakhir yang candinya berdiri menjadi pemenang.",
            ),
            Butir(
                "Bila sambungan terputus",
                "Biarkan game terbuka, nanti menyambung lagi sendiri. Pemain lain menunggumu paling lama 20 detik.",
                "Bila terlalu lama, kerajaanmu dijalankan komputer dulu dan kembali kepadamu begitu kamu tersambung.",
                "Bila kamu keluar dari permainan, kerajaanmu diteruskan komputer dan tidak bisa diambil lagi.",
            ),
            Butir(
                "Menonton",
                "Penonton melihat seluruh peta tanpa bisa memerintah. Ketuk nama kerajaan di kiri atas untuk melihat kerajaan lain.",
                "Pemain yang sudah kalah boleh terus menonton sampai ada pemenang.",
            ),
        ),
    )

    private fun kalauBingung() = Bab(
        "Kalau bingung", "Jawaban untuk masalah yang sering muncul",
        listOf(
            Butir(
                "Tidak bisa melatih orang",
                "\"Penduduk penuh\": dirikan rumah. \"Antrean penuh\": tunggu sebentar. Selain itu, bahannya belum cukup.",
            ),
            Butir(
                "Bangunan tidak bisa diletakkan",
                "Tapak merah berarti tempatnya tidak cocok: terlalu jauh dari candi, terlalu dekat bangunan lain, atau ada pohon, air, dan orang. Geser ke tanah lapang sampai hijau.",
                "Dermaga sebaliknya: seluruh tapaknya harus di air laut dan menempel ke pantai.",
            ),
            Butir("Gambar bangunan tidak muncul", "Pilih warga dulu. Pasukan tidak bisa membangun."),
            Butir("Warga menghilang", "Hari sudah malam dan mereka tidur, atau sedang berlindung karena kentongan."),
            Butir(
                "Makanan selalu kurang",
                "Tambah kebun, sawah, atau kandang, dan beri tiap ladang beberapa warga. Jangan hanya mengandalkan semak.",
            ),
            Butir(
                "Selalu kalah saat diserang",
                "Pilih tingkat yang lebih mudah, dirikan barak lebih awal, dan isi menara dengan orang. Baca bab Bertahan dari serangan.",
            ),
            Butir(
                "Tidak tahu harus berbuat apa",
                "Lihat tombol warga menganggur di tepi kanan dan beri mereka kerja. Lalu ikuti bab Langkah awal.",
            ),
        ),
    )

    private fun istilah() = Bab(
        "Arti istilah", "Kata-kata yang dipakai di game ini",
        listOf(
            Butir("Candi", "Bangunan utama kerajaan. Menang dan kalah ditentukan olehnya."),
            Butir(
                Zaman.values().joinToString(", ") { it.nama },
                "Nama tiga zaman di game ini, dari permukiman kecil, pusat kekuasaan seorang datu, sampai kerajaan besar.",
            ),
            Butir("Datu", "Pemimpin sebuah kedatuan. Di game ini berarti penguasa kerajaan mana pun, walaupun gelarnya berbeda-beda, seperti Dapunta Hyang, Sultan, atau Somba."),
            Butir("Sekutu", "Kerajaan yang setim atau berdamai denganmu."),
            Butir("Alun-alun", "Lapangan di depan pusat kota, tempat orang berkumpul."),
            Butir("Upeti", "Pemberian emas sebagai tanda persahabatan."),
            Butir("Kentongan", "Alat bunyi dari kayu atau bambu yang dipukul sebagai tanda bahaya."),
            Butir("Hulubalang dan Senapati", "Pangkat pasukan yang sudah banyak mengalahkan lawan."),
            Butir("Telik sandi", "Mata-mata. Sandi berarti rahasia."),
            Butir("Dukun", "Orang yang dipercaya menguasai mantra dan pengobatan. Di game ini kekuatannya rekaan."),
            Butir("Jung", "Kapal layar besar buatan Nusantara bertiang lebih dari satu, dipakai berdagang dan mengangkut pasukan."),
            Butir("Lancaran", "Kapal dayung berlayar yang ramping dan cepat, disebut dalam banyak hikayat Melayu dan Jawa."),
            Butir("Cetbang", "Meriam kecil dari perunggu yang dipakai kapal-kapal Majapahit."),
            Butir("Petak", "Satuan jarak di peta. Satu bangunan biasa menempati 3 × 3 petak."),
            Butir("Nyawa", "Ketahanan orang atau bangunan. Bila habis, ia gugur atau roboh."),
            Butir("Daya", "Besar luka dari satu serangan."),
            Butir("Regu", "Kelompok pasukan yang disimpan di tombol 1, 2, atau 3."),
        ),
    )

    private fun sejak(z: Zaman) = if (z == Zaman.WANUA) "" else " (sejak ${z.nama})"

    private fun biaya(daftar: List<Pair<Sumber, Int>>) = daftar.joinToString(", ") { (s, n) -> "$n ${s.name.lowercase()}" }

    private fun besar(teks: String) = teks.replaceFirstChar(Char::uppercase)

    /** Banyak hantaman seekor gajah sampai sebuah rumah roboh, di zaman tertinggi dan tanpa tempaan. */
    private val hantamanRumah: Int
        get() {
            val zaman = Zaman.KEMAHARAJAAN
            val luka = (JenisUnit.GAJAH.daya + JenisUnit.GAJAH.dayaZaman * zaman.ordinal) * JenisUnit.GAJAH.gempur
            return ceil(JenisBangunan.RUMAH.nyawa * zaman.kokoh / luka).toInt()
        }

    private fun persen(n: Float) = "${(n * 100).roundToInt()}%"

    private fun ribuan(n: Int) = n.toString().reversed().chunked(3).joinToString(".").reversed()

    /** Detik sebagai menit, mis. 150 = "2,5". */
    private fun menit(detik: Float): String {
        val m = (detik / 6f).roundToInt()
        return if (m % 10 == 0) "${m / 10}" else "${m / 10},${m % 10}"
    }
}
