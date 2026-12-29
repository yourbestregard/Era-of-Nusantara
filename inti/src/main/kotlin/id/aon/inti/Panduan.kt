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
    val SARAN_PEMULA get() = dwi("Baru pertama bermain? Pakai satu lawan bertingkat Mudah, atau tanpa lawan (Sandbox) untuk belajar tanpa diserang.", "First time playing? Pick a single Easy opponent, or no opponents (Sandbox) to learn without being attacked.")

    /** Bab pertama sengaja tentang menang dan kalah: itu yang paling dulu ditanyakan pemain baru. */
    val bab: List<Bab> get() = tersusun.getOrPut(Bahasa.kini) {
        listOf(
            menangKalah(), langkahAwal(), kerajaan(), kendali(), layar(), sumberDaya(), bangunan(), kampung(), pasukan(), kapal(), satuanKhas(), tipuDaya(),
            zaman(), tuahCandi(), kehidupanKota(), alam(), bertahan(), menyerang(), tingkatLawan(), timDanDamai(), petaBuatan(), mainBersama(), kalauBingung(), istilah(),
        )
    }

    /** Bab yang sudah disusun, satu susunan tiap bahasa. */
    private val tersusun = java.util.concurrent.ConcurrentHashMap<Bahasa, List<Bab>>()

    private fun menangKalah() = Bab(
        dwi("Menang dan kalah", "Winning and losing"), dwi("Robohkan candi lawan, lindungi candimu", "Destroy the enemy temple, protect your own"),
        listOf(
            Butir(
                dwi("Kamu MENANG bila candi lawan roboh", "You WIN when the enemy temple falls"),
                dwi("Bila lawannya lebih dari satu, kerajaan terakhir yang candinya masih berdiri menjadi pemenang.", "With more than one opponent, the last kingdom whose temple still stands is the winner."),
                dwi("Cukup candinya. Bangunan, warga, dan pasukan lawan yang lain tidak perlu dihabiskan.", "The temple is enough. You do not have to wipe out the other buildings, villagers, and troops."),
                dwi("Yang setim menang bersama begitu semua lawannya runtuh. Baca bab Tim, damai, dan bermusuhan.", "Teammates win together as soon as all their enemies have fallen. See the chapter Teams, peace, and war."),
                dwi("Candi punya ${ribuan(JenisBangunan.CANDI.nyawa)} nyawa, dan bertambah tiap naik zaman, jadi bawalah pasukan yang cukup banyak.", "A temple has ${ribuan(JenisBangunan.CANDI.nyawa)} health, and more with every age, so bring a good number of troops."),
                contoh = Contoh.Gedung(JenisBangunan.CANDI),
            ),
            Butir(
                dwi("Kamu KALAH bila candimu roboh", "You LOSE when your temple falls"),
                dwi("Walaupun pasukan dan bangunanmu yang lain masih banyak, permainanmu langsung berakhir.", "Even if you still have plenty of troops and other buildings, your game ends at once."),
                dwi("Bila kerajaan lain masih bertarung, kamu boleh terus melihat dengan tombol Tonton.", "If other kingdoms are still fighting, you can keep looking on with the Watch button."),
                dwi("Candi yang rusak bisa diperbaiki gratis: pilih warga, lalu ketuk candi.", "A damaged temple can be repaired for free: select villagers, then tap the temple."),
            ),
            lindungiDatu(),
            Butir(
                dwi("Selama candi berdiri, kamu belum kalah", "While the temple stands, you have not lost"),
                dwi("Kehilangan rumah, warga, atau seluruh pasukan belum berarti kalah. Latih lagi warga dari candi, lalu bangun kembali.", "Losing houses, villagers, or your whole army is not defeat. Train villagers at the temple again and rebuild."),
            ),
            Butir(
                dwi("Yang tidak menentukan menang", "What does not decide the winner"),
                dwi("Angka di sebelah gambar pedang hanya perbandingan kekuatan, bukan nilai akhir.", "The number beside the sword picture only compares strength. It is not a final score."),
                dwi("Tidak ada batas waktu dan tidak ada seri.", "There is no time limit and there are no draws."),
                dwi("Gelar di layar akhir hanya kenang-kenangan dari cara bermainmu.", "The title on the final screen is just a keepsake of the way you played."),
                dwi("Keluar saat main sendiri bukan berarti kalah: permainanmu tersimpan dan bisa dilanjutkan.", "Leaving a single-player game is not losing: your game is saved and can be continued."),
            ),
            Butir(
                dwi("Bangunan pusat tiap kerajaan bernama sendiri", "Every kingdom has its own name for its center"),
                dwi("Ada yang memakai candi, keraton, puri, kedaton, atau rumah adat. Di panduan ini semuanya disebut candi.", "Some have a temple, a keraton, a puri, a kedaton, or a traditional house. This guide calls them all the temple."),
                dwi("Bila candi sebuah kerajaan roboh, seluruh kotanya ikut runtuh dan kerajaan itu keluar dari permainan.", "When a kingdom's temple falls, its whole city collapses and that kingdom is out of the game."),
            ),
            Butir(
                dwi("Tanpa lawan (Sandbox)", "No opponents (Sandbox)"),
                dwi("Bila tidak ada kerajaan lain yang ikut, tidak ada menang atau kalah. Cocok untuk belajar membangun kota.", "If no other kingdom takes part, there is no winning or losing. Good for learning how to build a city."),
            ),
        ),
    )

    private fun lindungiDatu() = Butir(
        dwi("Pilihan \"Lindungi Datu\"", "The \"Protect the Datu\" option"),
        dwi("Bila dinyalakan sebelum bermain, tiap kerajaan punya seorang datu di medan, bermahkota dan berpayung. Kerajaan yang datunya gugur langsung runtuh, meskipun candinya masih berdiri.", "When switched on before the game, every kingdom has a datu on the field, with a crown and a parasol. A kingdom whose datu falls collapses at once, even if its temple still stands."),
        dwi("Pasukan sejauh ${Datu.JARI.toInt()} petak dari datu menyerang ${((Datu.SEMANGAT - 1) * 100).roundToInt()}% lebih kuat. Datu juga bisa bertarung, tetapi tidak bisa dilatih lagi.", "Troops within ${Datu.JARI.toInt()} tiles of the datu attack ${((Datu.SEMANGAT - 1) * 100).roundToInt()}% harder. The datu can fight too, but can never be trained again."),
        dwi("Tombol bergambar datu di tepi kanan memilihnya, dan memerah saat ia diserang. Tekan Berlindung untuk menyembunyikannya di candi; di sana ia aman selama candinya berdiri, tetapi tidak menyemangati siapa pun.", "The button with the datu picture on the right edge selects the datu, and turns red when the datu is attacked. Press Shelter to hide in the temple; it is safe there as long as the temple stands, but nobody is inspired."),
        dwi("Ia juga bisa mengisi menara. Tombol Pasukan tidak ikut memilih datu, supaya ia tidak terbawa menyerbu.", "The datu can also man a tower. The Troops button leaves the datu out, so your ruler is not swept into an attack."),
        contoh = Contoh.Orang(JenisUnit.DATU),
    )

    private fun kerajaan() = Bab(
        dwi("Kerajaan dan kelebihannya", "Kingdoms and their strengths"), dwi("${DaftarKerajaan.semua.size} kerajaan di seluruh Nusantara", "${DaftarKerajaan.semua.size} kingdoms across Nusantara"),
        listOf(
            Butir(
                dwi("Kerajaan menentukan letak dan cara bermain", "Your kingdom decides where and how you play"),
                dwi("Kotamu berada di pulau tempat kerajaan itu dulu berdiri. Ukuran pulau di peta tidak sama dengan aslinya, supaya semua kota muat.", "Your city lies on the island where that kingdom once stood. Island sizes on the map differ from real ones so that every city fits."),
                dwi("Kerajaan di pulau yang sama bisa saling mendatangi lewat darat. Yang di pulau lain didatangi dengan kapal, dan mereka pun bisa datang kepadamu.", "Kingdoms on the same island can reach each other by land. Those on other islands are reached by ship, and they can come to you too."),
            ),
        ) + DaftarKerajaan.semua.map { k ->
            Butir("${k.nama}, ${k.pulau}", k.kelebihan.teks + k.sejarah)
        },
    )

    private fun langkahAwal() = Bab(
        dwi("Langkah awal", "First steps"), dwi("Urutan yang aman untuk permainan pertama", "A safe order for your first game"),
        listOf(
            Butir(
                dwi("Sebelum mulai", "Before you start"),
                dwi("Di layar sebelum bermain, ketuk sebuah kerajaan di peta untuk membaca kelebihannya, lalu tekan Mainkan kerajaan ini atau Ikutkan sebagai bot.", "On the screen before a game, tap a kingdom on the map to read its strengths, then press Play this kingdom or Add as bot."),
                dwi("Lawan bisa dipilih sekaligus: Sepulau, Semua kerajaan, atau Tanpa lawan. Yang sepulau berjalan kaki kepadamu; yang di pulau lain harus menyeberang dengan kapal.", "Opponents can be picked all at once: Same island, All kingdoms, or No opponents. Those on your island walk to you; those on other islands must cross by ship."),
                dwi("Tiap lawan punya tingkatnya sendiri; ketuk tingkatnya di daftar untuk mengganti. Pakai ${Kesulitan.MUDAH.nama} untuk pertama kali, atau tanpa lawan supaya bisa belajar tanpa diserang.", "Every opponent has its own difficulty; tap it in the list to change it. Use ${Kesulitan.MUDAH.nama} the first time, or no opponents at all to learn without being attacked."),
                dwi("Di bagian Pilihan permainan, ${Pilihan.values().dropLast(1).joinToString { it.nama.lowercase() }}, dan ${Pilihan.values().last().nama.lowercase()} bisa dinyalakan atau dimatikan. Semua pilihanmu diingat untuk permainan berikutnya.", "Under Game options you can switch these on or off: ${Pilihan.values().joinToString { it.nama.lowercase() }}. All your choices are remembered for the next game."),
                dwi("Di dalam permainan, kartu petunjuk menuntunmu melewati langkah-langkah di bawah ini.", "During the game, a hint card walks you through the steps below."),
            ),
        ) + Langkah.values().mapIndexed { i, l -> Butir("${i + 1}. ${l.judul}", l.petunjuk(), contoh = l.contoh) },
    )

    private fun kendali() = Bab(
        dwi("Tombol dan gerakan jari", "Buttons and gestures"), dwi("Memilih, memerintah, membangun, melatih", "Selecting, giving orders, building, training"),
        listOf(
            Butir(
                dwi("Memilih orang", "Selecting people"),
                dwi("Ketuk satu orang untuk memilihnya. Ketuk dua kali untuk memilih semua yang sejenis di layar.", "Tap a person to select them. Double-tap to select everyone of the same kind on the screen."),
                dwi("Tahan jari sebentar lalu seret untuk memilih banyak orang. Bisa juga dengan tombol Blok, lalu seret.", "Hold your finger down for a moment, then drag to select many people. You can also press the Box button, then drag."),
                dwi("Tombol Warga dan Pasukan memilih semuanya sekaligus. Tombol Batal melepas pilihan.", "The Villagers and Troops buttons select everyone at once. The Cancel button clears the selection."),
                dwi("Yang sedang dipilih atau baru diketuk diberi garis tepi: emas untuk milikmu dan benda alam, merah untuk musuh, biru untuk sekutu.", "Whatever is selected or was just tapped gets an outline: gold for your own and for things in nature, red for enemies, blue for allies."),
                contoh = Contoh.Orang(JenisUnit.WARGA),
            ),
            Butir(
                dwi("Memberi perintah", "Giving orders"),
                dwi("Pilih orangnya dulu, lalu ketuk tujuannya:", "Select the people first, then tap the target:"),
                dwi("• tanah: berjalan ke sana", "• ground: walk there"),
                dwi("• pohon, semak, batu, atau emas: warga mengumpulkannya", "• tree, bush, stone, or gold: villagers gather it"),
                dwi("• rusa: warga memburunya", "• deer: villagers hunt it"),
                dwi("• kebun, sawah, atau kandang: warga menggarapnya", "• garden, rice field, or pen: villagers work it"),
                dwi("• bangunan yang belum jadi atau rusak: warga membangun atau memperbaikinya", "• unfinished or damaged building: villagers build or repair it"),
                dwi("• orang atau bangunan lawan: menyerang", "• enemy person or building: attack"),
            ),
            Butir(
                dwi("Menggeser dan memperbesar peta", "Moving and zooming the map"),
                dwi("Seret satu jari di tanah untuk menggeser. Cubit dengan dua jari untuk memperbesar atau memperkecil.", "Drag one finger on the ground to move the view. Pinch with two fingers to zoom in or out."),
                dwi("Ketuk peta kecil di kanan atas untuk melompat ke tempat itu. Untuk pergi jauh, tekan tombol Peta di bawahnya, lalu ketuk sebuah tempat atau nama kerajaan.", "Tap the small map at the top right to jump to that place. To go far, press the Map button below it, then tap a place or the name of a kingdom."),
            ),
            Butir(
                dwi("Membangun", "Building"),
                dwi("Pilih warga, lalu ketuk gambar bangunan di bawah layar. Seret rancangannya atau ketuk tanah untuk memindah letaknya, lalu ketuk ceklis di sebelah kanannya. Silang di sebelah kirinya membatalkan.", "Select a villager, then tap a building picture at the bottom of the screen. Drag the plan or tap the ground to move it, then tap the tick on its right. The cross on its left cancels."),
                dwi("Selama memilih letak, seluruh tanah kotamu ditandai: petak hijau boleh menjadi tengah bangunan, yang merah tidak.", "While you choose a place, all of your city land is marked: a green tile can be the center of the building, a red one cannot."),
                dwi("Gambar yang pudar berarti bahannya belum cukup atau zamannya belum tiba. Ketuk saja untuk membaca syaratnya.", "A faded picture means you lack materials or have not reached the right age. Tap it to read what it needs."),
                dwi("Makin banyak warga yang membangun, makin cepat jadinya.", "The more villagers build, the sooner it is done."),
                contoh = Contoh.Gedung(JenisBangunan.RUMAH),
            ),
            Butir(
                dwi("Mengatur bangunan yang sudah berdiri", "Managing finished buildings"),
                dwi("Ketuk bangunannya tanpa memilih orang. Tombolnya muncul di bawah layar.", "Tap the building with nobody selected. Its buttons appear at the bottom of the screen."),
                dwi("Kirim warga menyuruh seorang yang menganggur ke sana untuk membangun, memperbaiki, atau menggarap ladangnya. Alihkan warga mengambil yang sedang bekerja di tempat lain.", "Send villager orders an idle one to go there and build, repair, or work the field. Reassign villager takes one who is working elsewhere."),
                dwi("Pindah membangun ulang bangunan itu di tempat lain, 30% lebih murah daripada mendirikannya. Selagi dibangun ulang, manfaatnya berhenti dulu.", "Move rebuilds the building somewhere else, 30% cheaper than a new one. While it is being rebuilt, its benefits pause."),
                dwi("Bongkar mengembalikan separuh bahannya, atau kurang bila bangunannya rusak.", "Demolish returns half of the materials, or less if the building is damaged."),
                contoh = Contoh.Gedung(JenisBangunan.LUMBUNG),
            ),
            Butir(
                dwi("Melatih orang", "Training people"),
                dwi("Ketuk candi untuk melatih warga, atau barak untuk melatih pasukan, lalu ketuk gambar orangnya.", "Tap the temple to train villagers, or the barracks to train troops, then tap the picture of the unit."),
                dwi("Satu bangunan bisa mengantrekan ${Permainan.ANTREAN_MAKS} orang.", "One building can queue ${Permainan.ANTREAN_MAKS} people."),
                dwi("Tombol Kumpul menentukan ke mana yang baru dilatih langsung pergi. Bila kamu memilih pohon atau tambang, warga baru langsung bekerja di sana.", "The Rally button decides where newly trained people go. If you choose a tree or a mine, new villagers start working there right away."),
                contoh = Contoh.Gedung(JenisBangunan.BARAK),
            ),
            Butir(
                dwi("Jeda dan kecepatan", "Pause and speed"),
                dwi("Tombol di kiri atas: jeda, normal, 2×, dan 3×. Selagi dijeda kamu tetap bisa memilih orang dan memberi perintah.", "The buttons at the top left: pause, normal, 2×, and 3×. While paused you can still select people and give orders."),
            ),
            Butir(
                dwi("Mengganti bahasa", "Changing the language"),
                dwi("Buka Pengaturan di layar awal atau lewat tanda tiga garis, lalu pilih Bahasa Indonesia atau English. Semua tulisan langsung berganti; permainanmu tetap berjalan.", "Open Settings on the start screen or through the three lines, then choose Bahasa Indonesia or English. All text changes right away; your game carries on."),
                dwi("Pilihannya hanya untuk HP ini, jadi teman di room yang sama boleh memakai bahasa lain. Suara orang di dalam game tetap berbahasa Indonesia.", "The choice applies to this phone only, so friends in the same room may use another language. The voices in the game stay in Indonesian."),
            ),
            Butir(
                dwi("Menyimpan dan keluar", "Saving and leaving"),
                dwi("Ketuk tanda tiga garis di kanan atas untuk menyimpan, membuka pengaturan, membaca panduan ini, atau keluar.", "Tap the three lines at the top right to save, open the settings, read this guide, or leave."),
                dwi("Permainan juga tersimpan sendiri secara berkala dan saat kamu meninggalkan aplikasi.", "The game also saves itself regularly and whenever you leave the app."),
            ),
        ),
    )

    private fun layar() = Bab(
        dwi("Membaca layar", "Reading the screen"), dwi("Arti angka, warna, dan tombol di tepi layar", "What the numbers, colors, and edge buttons mean"),
        listOf(
            Butir(
                dwi("Baris paling atas", "The top row"),
                dwi("Persediaanmu, dari kiri: kayu, makanan, emas, batu, lalu penduduk.", "Your supplies, from the left: wood, food, gold, stone, then population."),
                dwi("Angka kecil bergambar orang di bawahnya adalah banyaknya yang sedang mengumpulkan, termasuk penggarap ladang dan perahu nelayan. Warga yang sedang membangun tidak dihitung.", "The small number with a person below each one shows how many are gathering it, including field workers and fishing boats. Villagers who are building are not counted."),
                dwi("Penduduk 6/${Permainan.KAPASITAS_AWAL} berarti ada 6 orang dan tempat tinggal untuk ${Permainan.KAPASITAS_AWAL} orang.", "Population 6/${Permainan.KAPASITAS_AWAL} means there are 6 people and housing for ${Permainan.KAPASITAS_AWAL}."),
            ),
            Butir(
                dwi("Baris kedua", "The second row"),
                dwi("Biru di kiri adalah kerajaanmu, merah di kanan adalah lawan. Angka di sebelah gambar pedang menunjukkan kekuatannya.", "Blue on the left is your kingdom, red on the right is the enemy. The number beside the sword picture shows their strength."),
                dwi("Bila lawannya lebih dari satu, ketuk nama lawan untuk melihat lawan berikutnya. Sekutu tidak ikut ditampilkan di sini.", "With more than one opponent, tap the enemy's name to see the next one. Allies are not shown here."),
                dwi("Di tengah ada jam di dalam permainan, siang atau malam, dan musimnya. Kotak kecil berangka di dekat tombol kecepatan menunjukkan lama kamu bermain.", "In the middle are the clock inside the game, day or night, and the season. The small box near the speed buttons shows how long you have been playing."),
                dwi("Saat HP dipegang mendatar, baris ini menyatu dengan baris paling atas.", "When you hold the phone sideways, this row joins the top row."),
            ),
            Butir(
                dwi("Peta kecil", "The small map"),
                dwi("Menampilkan daerah di sekitar tempat yang sedang kamu lihat. Kotak biru dan titik putih milikmu; yang merah milik lawan.", "It shows the area around the place you are looking at. Blue squares and white dots are yours; red ones are the enemy's."),
                dwi("Kuning berarti emas, kelabu berarti batu, merah muda berarti semak makanan.", "Yellow means gold, gray means stone, pink means berry bushes."),
                dwi("Lingkaran merah yang berdenyut menunjukkan tempat kamu diserang.", "A pulsing red circle shows where you are being attacked."),
            ),
            Butir(
                dwi("Tombol Peta", "The Map button"),
                dwi("Membuka peta seluruh Nusantara beserta daftar kerajaan yang ikut bermain, zamannya, dan kekuatannya.", "Opens the map of all Nusantara with a list of the kingdoms in play, their ages, and their strength."),
                dwi("Ketuk sebuah kerajaan untuk melihat kotanya. Tanda silang merah berarti kerajaan itu sudah runtuh.", "Tap a kingdom to look at its city. A red cross means that kingdom has already fallen."),
            ),
            Butir(
                dwi("Tombol statistik", "The statistics button"),
                dwi("Bergambar tiga batang, di sebelah lama bermain. Isinya zaman, tempat unit yang terpakai, pasukan, kekuatan, tim, dan hubungan tiap kerajaan denganmu.", "It shows three bars, next to the playing time. Inside are each kingdom's age, unit space used, troops, strength, team, and relation to you."),
                dwi("Permainan tetap berjalan selama layarnya terbuka. Tombolnya memerah bila ada kerajaan yang menawarkan damai.", "The game keeps running while this screen is open. The button turns red when a kingdom offers peace."),
            ),
            Butir(
                dwi("Garis nyawa", "Health bars"),
                dwi("Hijau milikmu, biru milik sekutu, dan merah milik lawan.", "Green is yours, blue is your ally's, and red is the enemy's."),
            ),
            Butir(
                dwi("Tombol di tepi kanan", "Buttons on the right edge"),
                dwi("Kentongan: semua warga berlindung. Ketuk lagi bila sudah aman.", "Alarm drum: all villagers take shelter. Tap it again once it is safe."),
                dwi("Gambar warga dengan angka: banyaknya warga yang menganggur. Ketuk untuk menemukannya.", "The villager picture with a number: how many villagers are idle. Tap it to find them."),
                dwi("Lambang bulat dengan hitungan mundur: tuah candimu, sejak Zaman ${Tuah.ZAMAN.nama}. Lambang kerajaan lain berderet di kiri atas.", "The round emblem with a countdown: your sacred power, from the ${Tuah.ZAMAN.nama} Age. The emblems of other kingdoms line up at the top left."),
                dwi("Angka 1, 2, 3: regu. Pilih pasukan lalu tahan tombolnya untuk menyimpan; ketuk untuk memanggilnya; ketuk dua kali untuk melihat ke sana.", "The numbers 1, 2, 3: squads. Select troops and hold a button to store them; tap to call them; double-tap to look at them."),
            ),
            Butir(
                dwi("Pesan singkat", "Short messages"),
                dwi("Bila perintahmu tidak bisa dilakukan, alasannya muncul di bawah baris atas, misalnya \"Kayu kurang\".", "When an order cannot be carried out, the reason appears below the top rows, for example \"Not enough wood\"."),
            ),
        ),
    )

    private fun sumberDaya() = Bab(
        dwi("Sumber daya dan makanan", "Resources and food"), dwi("Kayu, makanan, emas, batu", "Wood, food, gold, stone"),
        listOf(
            Butir(
                dwi("Kayu", "Wood"), dwi("Dari pohon. Dipakai untuk hampir semua bangunan dan untuk melatih pemanah.", "From trees. Used for almost every building and for training archers."),
                contoh = Contoh.Hasil(Sumber.KAYU),
            ),
            Butir(
                dwi("Makanan", "Food"), dwi("Dari semak buah, rusa buruan, kebun, sawah, dan kandang. Dipakai untuk melatih orang dan naik zaman.", "From berry bushes, hunted deer, gardens, rice fields, and pens. Used to train people and to advance ages."),
                contoh = Contoh.Hasil(Sumber.MAKANAN),
            ),
            Butir(dwi("Emas", "Gold"), dwi("Dari tambang emas dan pajak istana. Dipakai untuk pasukan, tempaan, dan naik zaman.", "From gold mines and palace taxes. Used for troops, forging, and advancing ages."), contoh = Contoh.Hasil(Sumber.EMAS)),
            Butir(dwi("Batu", "Stone"), dwi("Dari tambang batu. Dipakai untuk barak, istana, menara, dan benteng.", "From stone deposits. Used for barracks, palaces, towers, and brick walls."), contoh = Contoh.Hasil(Sumber.BATU)),
            Butir(
                dwi("Mengantar hasil", "Dropping off goods"),
                dwi("Seorang warga membawa ${Permainan.MUATAN_MAKS} sekali jalan ke candi atau lumbung terdekat, lalu kembali bekerja sendiri.", "A villager carries ${Permainan.MUATAN_MAKS} per trip to the nearest temple or storehouse, then goes back to work alone."),
                dwi("Bila disuruh mengambil jenis lain, ia menyetor yang sudah dibawanya dulu.", "When told to gather something else, they first drop off what they are carrying."),
                dwi("Dirikan lumbung di dekat tempat kerja supaya jalannya pendek dan hasilnya lebih cepat terkumpul.", "Build a storehouse close to the work so the trips are short and goods pile up faster."),
                contoh = Contoh.Gedung(JenisBangunan.LUMBUNG),
            ),
            Butir(
                dwi("Habis dan tumbuh lagi", "Running out and growing back"),
                dwi("Pohon dan semak tumbuh lagi sesudah sekitar ${menit(Sumber.KAYU.tumbuh)} menit. Emas dan batu tidak tumbuh lagi, tetapi isi gunung sangat banyak.", "Trees and bushes grow back after about ${menit(Sumber.KAYU.tumbuh)} minutes. Gold and stone do not, but mountains hold a great deal."),
                dwi("Tunggul pohon dan puing bangunan bisa dibersihkan: pilih warga, ketuk tunggul atau puingnya, lalu Bersihkan.", "Tree stumps and rubble can be cleared: select a villager, tap the stump or rubble, then Clear."),
            ),
            Butir(
                dwi("Ladang dan kandang", "Fields and pens"),
                dwi("Pilih warga, lalu ketuk ladangnya. Satu ladang bisa digarap beberapa warga.", "Select a villager, then tap the field. Several villagers can work the same field."),
                dwi("Bila isinya habis, penggarapnya mengisi ulang sendiri dan gratis.", "When it is empty, its workers refill it by themselves for free."),
                contoh = Contoh.Gedung(JenisBangunan.SAWAH),
            ),
            Butir(
                dwi("Berburu rusa", "Hunting deer"),
                dwi("Kawanan rusa merumput di luar kota, di tepi hutan. Pilih beberapa warga, lalu ketuk seekor rusa: mereka mendekat dan melemparkan lembing.", "Herds of deer graze outside the city, along the edge of the forest. Select a few villagers, then tap a deer: they approach it and throw spears."),
                dwi("Seekor rusa memberi ${Rimba.DAGING} makanan, dan pemburu memikul ${Rimba.PIKULAN} sekali jalan. Sesudah habis, mereka mencari rusa berikutnya di dekat situ.", "One deer gives ${Rimba.DAGING} food, and a hunter carries ${Rimba.PIKULAN} per trip. When it is used up, they look for the next deer nearby."),
                dwi("Sekali terkena lembing, seluruh kawanan lari. Rusa juga lari dari pasukan, jadi biarkan warga yang berburu.", "Once one is hit, the whole herd runs. Deer also flee from troops, so leave the hunting to villagers."),
                dwi("Sisakan sedikitnya dua ekor supaya kawanannya bertambah lagi. Kawanan yang habis muncul lagi di tempat lain.", "Leave at least two so the herd can grow again. A herd that is wiped out reappears somewhere else."),
                contoh = Contoh.Orang(JenisUnit.RUSA),
            ),
            Butir(
                dwi("Jual beli di pasar", "Trading at the market"),
                dwi("Ketuk pasarmu untuk menukar kayu, makanan, atau batu dengan emas, tiap ${Dagang.PAKET} satuan. Berguna bila satu bahan berlebih dan yang lain kurang.", "Tap your market to swap wood, food, or stone for gold, ${Dagang.PAKET} units at a time. Useful when you have too much of one thing and too little of another."),
                dwi("Harga wajarnya ${Dagang.JUAL} emas saat menjual dan ${Dagang.BELI} emas saat membeli. Harga turun bila sering kamu jual, naik bila sering kamu beli, dan mendekati wajar lagi tiap hari.", "The fair price is ${Dagang.JUAL} gold when selling and ${Dagang.BELI} gold when buying. Prices fall if you sell often, rise if you buy often, and drift back every day."),
                dwi("Pasar tutup di malam hari.", "The market is closed at night."),
                contoh = Contoh.Gedung(JenisBangunan.PASAR),
            ),
            Butir(
                dwi("Warga menganggur", "Idle villagers"),
                dwi("Bila seorang warga berhenti bekerja, sebabnya muncul sebagai pesan singkat, misalnya karena sumbernya habis.", "When a villager stops working, a short message gives the reason, for example that the source has run out."),
                dwi("Sesudah membangun atau memperbaiki, warga kembali ke pekerjaan sebelumnya dalam beberapa detik. Bila sumbernya sudah habis, ia mencari yang sejenis di sekitarnya.", "After building or repairing, a villager goes back to the previous job within a few seconds. If that source has run out, they look for more of the same nearby."),
                dwi("Warga yang diam sekitar semenit di siang hari mencari kerja sendiri: membantu membangun, meneruskan pekerjaan lamanya, atau mengumpulkan yang terdekat.", "A villager who stands still for about a minute by day finds work: helping to build, going back to the old job, or gathering whatever is closest."),
                dwi("Bila di dekatnya tidak ada apa-apa, ia mengumpulkan yang paling diperlukan: yang persediaan dan pengumpulnya paling sedikit dibanding pemakaiannya.", "With nothing nearby, they gather what you need most: whatever has the least in stock and the fewest gatherers for how much of it you use."),
                dwi("Lebih suka mengatur semuanya sendiri? Matikan Mencari kerja sendiri di Pengaturan. Pilihan itu hanya berlaku untuk kerajaanmu.", "Prefer to direct everyone yourself? Turn off Find work on their own in Settings. That choice only affects your kingdom."),
            ),
        ),
    )

    private fun bangunan(): Bab {
        fun kelompok(j: JenisBangunan) = if (j.pertahanan) 3 else if (j.pesisir) 2 else if (j.panen > 0f) 1 else 0
        return Bab(
            dwi("Bangunan", "Buildings"), dwi("Biaya dan kegunaan tiap bangunan", "What each building costs and does"),
            listOf(
                Butir(
                    dwi("Aturan membangun", "Building rules"),
                    dwi("Hanya warga yang bisa membangun.", "Only villagers can build."),
                    dwi("Tanah kotamu terbentang ${Permainan.JARI_KAWASAN.toInt()} petak dari candi. Batasnya bergaris emas saat kamu memilih letak; pagar, menara, dan dermaga boleh ${Permainan.LEBIH_PAGAR.toInt()} petak di luarnya.", "Your city land reaches ${Permainan.JARI_KAWASAN.toInt()} tiles from the temple. Its border is a gold line while you choose a spot; walls, towers, and docks may stand ${Permainan.LEBIH_PAGAR.toInt()} tiles beyond it."),
                    dwi("Tiap bangunan yang sudah jadi, selain pagar dan menara, menambah ${Permainan.JARI_LUAS.toInt()} petak di sekelilingnya. Jadi kota bisa diluaskan sampai ke tambang yang jauh.", "Every finished building, except walls and towers, adds ${Permainan.JARI_LUAS.toInt()} tiles around itself. That way the city can stretch out to distant mines."),
                    dwi("Tanah kerajaan lain tidak bisa dibangun selama kerajaannya masih berdiri.", "You cannot build on another kingdom's land while that kingdom still stands."),
                    dwi("Tiap naik zaman, semua bangunan bertambah kokoh ${persen(Zaman.KEDATUAN.kokoh - 1f)}.", "With every age, all buildings become ${persen(Zaman.KEDATUAN.kokoh - 1f)} sturdier."),
                ),
            ) + JenisBangunan.values().sortedBy(::kelompok).map { j ->
                Butir(j.nama + sejak(j.zaman), j.keterangan, Contoh.Gedung(j))
            },
        )
    }

    private fun pasukan() = Bab(
        dwi("Pasukan", "Troops"), dwi("Siapa kuat melawan siapa", "Who is strong against whom"),
        listOf(
            Butir(
                dwi("Saling mengalahkan", "Beating each other"),
                dwi("Prajurit unggul atas pemanah dan gajah perang.", "Spearmen beat archers and war elephants."),
                dwi("Pemanah unggul atas pendekar.", "Archers beat swordsmen."),
                dwi("Pendekar unggul atas prajurit.", "Swordsmen beat spearmen."),
                dwi("Gajah perang kuat melawan kerumunan dan bangunan.", "War elephants are strong against crowds and buildings."),
                dwi("Lihat dulu pasukan lawan, lalu latih yang unggul atasnya. Pasukan campuran paling aman.", "Look at the enemy's troops first, then train what beats them. A mixed army is safest."),
            ),
        ) + Latihan.values().filter { !it.unit.laut && !it.unit.dagang && it.unit.khas == null && !it.unit.khusus }.map(::satuan) + listOf(
            Butir(
                dwi("Naik pangkat", "Earning ranks"),
                Pangkat.values().filter { it.perlu > 0 }.map {
                    dwi("Mengalahkan ${it.perlu} lawan bersenjata: ${it.nama}, ${persen(it.bonus)} lebih kuat.", "Defeat ${it.perlu} armed enemies: ${it.nama}, ${persen(it.bonus)} stronger.")
                } + dwi("Tandanya emas di atas kepala. Pasukan lama lebih berharga, jangan asal dikorbankan.", "The mark is gold, above the head. Veterans are worth more, so do not throw them away."),
            ),
            Butir(
                dwi("Memulihkan yang terluka", "Healing the wounded"),
                dwi("Pasukan pulih perlahan bila beristirahat di dekat candi atau istana, dan lebih cepat di dekat balai tabib.", "Troops recover slowly while resting near a temple or palace, and faster near a healer's hall."),
                contoh = Contoh.Gedung(JenisBangunan.BALAI_TABIB),
            ),
        ),
    )

    private fun kampung() = Bab(
        dwi("Kampung dan pedagang", "Villages and traders"), dwi("Mencari sahabat di luar kota", "Finding friends outside the city"),
        listOf(
            Butir(
                dwi("Kampung merdeka", "Free villages"),
                dwi("Di seluruh Nusantara ada ${Nusantara.kampung.size} kampung yang tidak memihak siapa pun. Di peta kecil dan peta besar tandanya belah ketupat putih.", "Across Nusantara there are ${Nusantara.kampung.size} villages that side with no one. On the small map and the big map they are white diamonds."),
                dwi("Kampung yang memihakmu memberi hasil terus-menerus selama permainan: emas, kayu, makanan, atau batu. Beberapa memberi kemudahan, misalnya pasukan gajah lebih murah.", "A village on your side keeps sending goods for the whole game: gold, wood, food, or stone. A few offer an advantage instead, such as cheaper war elephants."),
                dwi("Ketuk sebuah kampung untuk membaca hasilnya, siapa yang dipihaknya, dan cara merangkulnya.", "Tap a village to read what it gives, whom it sides with, and how to win it over."),
            ),
            Butir(
                dwi("Merangkul dengan upeti", "Winning friends with tribute"),
                dwi("Ketuk kampungnya, lalu Kirim upeti. Utusanmu berjalan ke sana, dan begitu ia tiba kampung itu bersahabat denganmu tanpa perang.", "Tap the village, then Send tribute. Your envoy walks there, and on arrival the village becomes your friend without a fight."),
                dwi("Upeti pertama ${Kampung.UPETI} emas, dan bertambah ${Kampung.UPETI_TAMBAH} emas untuk tiap kampung yang sudah memihakmu.", "The first tribute costs ${Kampung.UPETI} gold, plus ${Kampung.UPETI_TAMBAH} gold for every village already on your side."),
                dwi("Kampung di seberang laut baru bisa dikirimi upeti sesudah kamu punya dermaga. Bila kerajaan lain mendahuluimu, emasnya kembali.", "A village across the sea can receive tribute once you have a dock. If another kingdom gets there first, your gold comes back."),
            ),
            Butir(
                dwi("Merebut dengan pasukan", "Taking a village with troops"),
                dwi("Kampung yang sudah memihak kerajaan lain hanya bisa direbut. Bawa pasukan ke dekat balainya dan bertahan di sana sampai bilahnya penuh.", "A village that already sides with another kingdom can only be taken. Bring troops close to its hall and hold out until the bar is full."),
                dwi("${Kampung.REGU} orang perlu sekitar ${Kampung.LAMA_REBUT.roundToInt()} detik. Selama pasukan dua kerajaan ada di sana, tidak ada yang bisa menguasainya.", "${Kampung.REGU} people need about ${Kampung.LAMA_REBUT.roundToInt()} seconds. While troops of two kingdoms are there, nobody can take it."),
                dwi("Kampung yang merdeka juga boleh direbut begitu saja, tanpa membayar upeti. Penduduknya tidak bisa diserang.", "You may also simply take a free village without paying tribute. Its people cannot be attacked."),
                dwi("Pasukanmu tidak harus tinggal di sana sesudahnya, tetapi lawan bisa merebutnya kembali.", "Your troops do not have to stay there afterwards, but enemies can take it back."),
            ),
            Butir(
                dwi("Berdagang", "Trading"),
                dwi("Latih pedagang di pasar. Ia berjalan sendiri ke kampung yang bersahabat, memuat barang, lalu pulang membawa emas ke pasar.", "Train traders at the market. A trader walks alone to a friendly village, loads goods, and brings gold home to the market."),
                dwi("Makin jauh kampungnya, makin banyak emasnya. Pilih pedagangnya lalu ketuk sebuah kampung untuk menentukan tujuannya.", "The farther the village, the more gold. Select a trader and tap a village to choose where to go."),
                dwi("Jalur yang sering dilewati pedagang dijadikan jalan oleh tukang istana, dan di jalan mereka berjalan lebih cepat.", "Paths that traders use often are turned into roads by the palace workmen, and they walk faster on roads."),
                dwi("Pedagang tidak bersenjata. Lawan bisa mencegatnya, jadi jaga jalurnya; dan kamu pun bisa mencegat pedagang lawan.", "Traders are unarmed. Enemies can waylay them, so guard the route; and you can waylay enemy traders too."),
            ),
        ) + Latihan.values().filter { it.unit.dagang && it.unit.khas == null }.map(::satuan) + Butir(
            dwi("Hasil tiap kampung", "What each village gives"),
            Nusantara.kampung.sortedWith(compareBy({ it.sumber?.ordinal ?: Sumber.values().size }, { -it.semenit })).groupBy { it.hasil }
                .map { (hasil, daftar) -> dwi("• ${besar(hasil)}: ${daftar.joinToString(", ") { it.nama }}", "• ${besar(hasil)}: ${daftar.joinToString(", ") { it.nama }}") },
        ),
    )

    private fun satuanKhas() = Bab(
        dwi("Satuan khas", "Unique units"), dwi("Yang hanya dimiliki satu kerajaan", "Units only one kingdom has"),
        listOf(
            Butir(
                dwi("Satu untuk tiap kerajaan", "One for every kingdom"),
                dwi("Sejak Zaman ${Zaman.KEDATUAN.nama} tiap kerajaan bisa melatih satu satuan yang tidak dimiliki kerajaan lain, di barak atau di dermaga. Tombolnya bertanda bintang.", "From the ${Zaman.KEDATUAN.nama} Age, every kingdom can train a unit that no other kingdom has, at the barracks or the dock. Its button carries a star."),
                dwi("Tiap satuan khas termasuk satu golongan. Yang bergolongan pendekar, misalnya, unggul atas prajurit dan kalah oleh pemanah seperti pendekar biasa.", "Every unique unit belongs to a class. One of the swordsman class, for example, beats spearmen and loses to archers just like a regular swordsman."),
                dwi("Kelebihan kerajaanmu untuk suatu golongan berlaku juga bagi satuan khasnya.", "Your kingdom's strengths for a class also apply to its unique unit."),
                dwi("Gowa punya dua: selain tubarani di barak, dermaganya membuat padewakang, kapal dagang yang bersenjata.", "Gowa has two: besides the tubarani at the barracks, its dock builds the padewakang, an armed trade ship."),
                dwi("Kemampuan yang berpengaruh pada orang di dekatnya berlaku sejauh ${Khas.JARI_PENGARUH.toInt()} petak dan tidak bertumpuk, jadi sebarkan mereka di antara pasukanmu.", "Abilities that affect people nearby reach ${Khas.JARI_PENGARUH.toInt()} tiles and do not add up, so spread these units among your troops."),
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
                dwi("Golongan ${u.golongan.nama}.", "Class: ${u.golongan.nama}.").takeIf { u.khas != null },
                dwi("Dilatih di ${l.tempat.nama.lowercase()}: ${biaya(l.biaya)}, ${l.lama.roundToInt()} detik.", "Trained at the ${l.tempat.nama.lowercase()}: ${biaya(l.biaya)}, ${l.lama.roundToInt()} seconds."),
                dwi("Nyawa ${u.nyawa}", "Health ${u.nyawa}") + if (u.daya > 0) dwi(", daya serang ${u.daya}; bertambah tiap naik zaman.", ", attack ${u.daya}; both grow with every age.") else dwi("; bertambah tiap naik zaman.", "; grows with every age."),
                dwi("${if (u == JenisUnit.DUKUN) "Merapal" else if (u == JenisUnit.JUNG_PERANG) "Menembak" else if (u.khas != null) "Menyerang" else "Memanah"} sejauh ${u.jangkau.toString().removeSuffix(".0").replace('.', ',')} petak.", "${if (u == JenisUnit.DUKUN) "Casts" else if (u == JenisUnit.JUNG_PERANG) "Fires" else if (u.khas != null) "Attacks" else "Shoots"} up to ${u.jangkau.toString().removeSuffix(".0")} tiles away.").takeIf { u.jarakJauh },
                dwi("Memakan ${u.tempat} tempat tinggal.", "Takes up ${u.tempat} housing spaces.").takeIf { u.tempat > 1 },
                dwi("Paling banyak ${l.batas} sekaligus.", "At most ${l.batas} at a time.").takeIf { l.batas > 0 },
            ),
            Contoh.Orang(u),
        )
    }

    private fun tipuDaya() = Bab(
        dwi("Telik sandi, dukun, dan tabib", "Spies, shamans, and healers"), dwi("Menyusup, menjaga, menyihir, dan menyembuhkan", "Sneaking, guarding, bewitching, and healing"),
        listOf(
            Butir(
                dwi("Bertugas sendiri-sendiri", "Working on their own"),
                dwi("Telik sandi, anjing, dan dukun tidak ikut terpilih dengan tombol Pasukan: ketuk orangnya untuk memilihnya. Tabib ikut, supaya selalu mengiringi pasukanmu.", "Spies, dogs, and shamans are not selected by the Troops button: tap them directly. Healers are, so they always travel with your troops."),
                dwi("Keempatnya tidak merebut kampung dan tidak masuk menara.", "None of the four can take villages or enter towers."),
                dwi("Korbannya selalu diberi tahu: siapa yang mencuri, siapa yang menyihir, dan di mana.", "The victim is always told who stole, who bewitched, and where."),
            ),
            satuan(Latihan.TELIK_SANDI),
            Butir(
                dwi("Memakai telik sandi", "Using a spy"),
                dwi("Ia tampak seperti prajurit kerajaan yang didekatinya, jadi tidak diserang siapa pun. Di layarmu ia bertanda tudung.", "The spy looks like a spearman of the kingdom it approaches, so nobody attacks it. On your screen it wears a hood mark."),
                dwi("Ketuk pusat kota, lumbung, atau pasar lawan: ia mencuri ${Sandi.PERSEN_CURIAN}% emasnya, paling banyak ${Sandi.CURIAN_TERBANYAK}.", "Tap an enemy city center, storehouse, or market: the spy steals ${Sandi.PERSEN_CURIAN}% of the gold, at most ${Sandi.CURIAN_TERBANYAK}."),
                dwi("Barak, dermaga, bengkel, balai tabib, atau menara: bangunannya berhenti bekerja ${Sandi.LAMA_KACAU.toInt()} detik.", "Barracks, dock, smithy, healer's hall, or tower: the building stops working for ${Sandi.LAMA_KACAU.toInt()} seconds."),
                dwi("Rumah atau istana: ${Sandi.LAMA_INTIP.toInt()} detik kamu melihat semua yang dilihat lawan, beserta isi gudangnya.", "House or palace: for ${Sandi.LAMA_INTIP.toInt()} seconds you see everything the enemy sees, and what is in its stores."),
                dwi("Ia hanya sekali pakai, dan tidak bisa menembus pagar yang rapat. Cari celahnya.", "A spy works only once, and cannot get through a closed wall. Look for the gap."),
            ),
            Butir(
                dwi("Menangkap telik sandi", "Catching a spy"),
                dwi("Curigai prajurit yang berjalan sendirian ke lumbung. Bila ia tidak menurut saat diketuk, ia bukan orangmu.", "Be suspicious of a spearman walking alone to a storehouse. If it does not obey when you tap it, it is not yours."),
                dwi("Pilih pasukan, lalu ketuk dia: begitu didekati, penyamarannya terbongkar ${Sandi.LAMA_TERBONGKAR.toInt()} detik dan ia bisa diserang.", "Select troops, then tap the suspect: once they get close, the disguise is gone for ${Sandi.LAMA_TERBONGKAR.toInt()} seconds and the spy can be attacked."),
                dwi("Berlama-lama di dekat menara juga membongkarnya. Yang paling ampuh adalah anjing penjaga.", "Lingering near a tower also unmasks a spy. Nothing works better than a guard dog."),
            ),
            satuan(Latihan.ANJING),
            Butir(
                dwi("Menempatkan anjing penjaga", "Placing guard dogs"),
                dwi("Taruh di dekat lumbung, pasar, dan pusat kota. Ia mencium telik sandi dan pasukan yang memadamkan obornya sejauh ${Sandi.JARAK_ENDUS.toInt()} petak, lalu menggonggong.", "Put them near storehouses, markets, and the city center. A dog smells spies, and troops with doused torches, from ${Sandi.JARAK_ENDUS.toInt()} tiles away and barks."),
                dwi("Telik sandi mati oleh sekali gigit, dan mantra dukun batal bila ia digigit. Melawan prajurit, pendekar, atau gajah ia kalah.", "A single bite kills a spy, and a bitten shaman loses the spell. Against spearmen, swordsmen, or elephants a dog loses."),
                dwi("Ia menjaga satu tempat saja: lawan yang lari jauh tidak dikejar, dan ia kembali ke posnya. Ia tidak bisa merusak bangunan.", "A dog guards one place only: it does not chase far and always returns to its post. It cannot damage buildings."),
            ),
            satuan(Latihan.DUKUN),
            Butir(
                dwi("Memakai dukun", "Using a shaman"),
                dwi("Pilih dukunnya, lalu ketuk seorang lawan. Sesudah mantranya selesai, orang itu menjadi milikmu selama dukunnya hidup.", "Select the shaman, then tap an enemy. When the spell is done, that person is yours for as long as the shaman lives."),
                dwi("Satu dukun hanya mengendalikan satu orang. Ketuk lawan lain untuk berganti; yang lama kembali ke kerajaannya.", "One shaman controls one person. Tap another enemy to switch; the first one returns to their own kingdom."),
                dwi("Yang tidak mempan: datu, sesama dukun, bangunan, kapal, dan orang yang sudah dikendalikan.", "Not affected: the datu, other shamans, buildings, ships, and people who are already controlled."),
            ),
            Butir(
                dwi("Melawan dukun", "Fighting a shaman"),
                dwi("Ikuti cahaya hijau dari orangmu yang disihir: di ujungnya ada dukun itu. Begitu ia gugur, orangmu langsung kembali.", "Follow the green light from your bewitched person: the shaman is at the other end. As soon as the shaman falls, your person returns."),
                dwi("Pemanah dan menara menjangkaunya lebih jauh daripada mantranya. Ia juga kewalahan bila didatangi beberapa orang sekaligus.", "Archers and towers reach farther than the spell. A shaman is also overwhelmed when several people attack at once."),
                dwi("Orang sejauh ${Permainan.JARI_TABIB.toInt()} petak dari balai tabib kerajaannya sendiri kebal dari mantra. Jauh dari kota, tabiblah yang melindungi mereka.", "People within ${Permainan.JARI_TABIB.toInt()} tiles of their own healer's hall are immune to spells. Far from the city, a healer protects them."),
                contoh = Contoh.Gedung(JenisBangunan.BALAI_TABIB),
            ),
            satuan(Latihan.TABIB),
            Butir(
                dwi("Memakai tabib", "Using a healer"),
                dwi("Bawa ia bersama pasukanmu: orang sejauh ${JARI_PENGOBATAN.toInt()} petak darinya tidak mempan disihir. Saat pasukanmu menyerang, ia menunggu di belakang mereka.", "Bring a healer along with your troops: people within ${JARI_PENGOBATAN.toInt()} tiles cannot be bewitched. When your troops attack, the healer waits behind them."),
                dwi("Selama ia berhenti, yang terluka di sekitarnya pulih sesudah pertempuran reda, lebih lambat daripada di dekat candi atau balai tabib.", "While the healer stands still, the wounded nearby recover once the fighting calms down, more slowly than near a temple or healer's hall."),
                dwi("Orangmu sudah telanjur disihir? Pilih tabibmu, lalu ketuk orang itu. Sesudah ${Pengobatan.LAMA_BEBAS.toInt()} detik didampingi, ia bebas, dan selama itu kalian tidak saling menyerang.", "Is one of your people already bewitched? Select your healer, then tap that person. After ${Pengobatan.LAMA_BEBAS.toInt()} seconds side by side they are free, and meanwhile you do not attack each other."),
                dwi("Ia lambat dan tidak bersenjata, jadi incar tabib lawan lebih dulu bila kamu memakai dukun.", "Healers are slow and unarmed, so aim for the enemy's healer first if you use a shaman."),
            ),
        ),
    )

    private fun kapal() = Bab(
        dwi("Laut dan kapal", "Sea and ships"), dwi("Menyeberang, menangkap ikan, dan perang laut", "Crossing, fishing, and war at sea"),
        listOf(
            Butir(
                dwi("Dermaga", "The dock"),
                dwi("Pilih warga, pilih Dermaga, lalu letakkan di air yang menempel ke pantai. Di sinilah semua kapal dibuat.", "Select a villager, choose Dock, then place it in the water touching the shore. All ships are built here."),
                dwi("Kapal yang rusak pulih sendiri bila berlabuh di dekat dermaga.", "Damaged ships recover by themselves while moored near a dock."),
                contoh = Contoh.Gedung(JenisBangunan.DERMAGA),
            ),
            Butir(
                dwi("Menaikkan pasukan ke jung", "Boarding a jong"),
                dwi("Pilih pasukan atau warga, lalu ketuk jungmu. Jung merapat ke pantai terdekat dan mereka naik sendiri.", "Select troops or villagers, then tap your jong. It comes to the nearest shore and they climb aboard."),
                dwi("Satu jung memuat ${JenisUnit.JUNG.muat} orang; gajah perang memakan ${JenisUnit.GAJAH.tempat} tempat. Angka di atas jung menunjukkan muatannya.", "One jong holds ${JenisUnit.JUNG.muat} people; a war elephant takes ${JenisUnit.GAJAH.tempat} spaces. The number above the jong shows its load."),
                contoh = Contoh.Orang(JenisUnit.JUNG),
            ),
            Butir(
                dwi("Mendarat di pulau lain", "Landing on another island"),
                dwi("Pilih jung yang berisi, lalu ketuk daratan tujuannya. Jung merapat, lalu semua turun dan berjalan ke tempat yang kamu ketuk.", "Select a loaded jong, then tap the land you want to reach. The jong comes ashore, everyone gets off and walks to the spot you tapped."),
                dwi("Ketuk laut bila hanya ingin berlayar. Tombol Turunkan menurunkan semuanya di pantai terdekat.", "Tap the sea if you only want to sail. The Unload button puts everyone ashore at the nearest beach."),
                dwi("Kawal jung dengan kapal perang. Jung yang karam jauh dari pantai menenggelamkan isinya; di dekat pantai mereka masih bisa berenang, tetapi terluka.", "Escort your jongs with warships. A jong that sinks far from shore drowns everyone aboard; near the shore they can still swim, but are hurt."),
            ),
            Butir(
                dwi("Menangkap ikan", "Fishing"),
                dwi("Perahu nelayan yang baru jadi langsung mencari kawanan ikan. Untuk memilih tempatnya, pilih perahunya lalu ketuk ikan di laut.", "A new fishing boat looks for a shoal by itself. To choose the place, select the boat and tap the fish in the sea."),
                dwi("Sekali jalan ia membawa ${Permainan.MUATAN_PERAHU} makanan ke dermaga. Ikan berkembang lagi sesudah habis.", "Each trip brings ${Permainan.MUATAN_PERAHU} food to the dock. Fish multiply again after they run out."),
                contoh = Contoh.Orang(JenisUnit.PERAHU),
            ),
            Butir(
                dwi("Perang laut", "War at sea"),
                dwi("Lancaran cepat dan unggul atas jung perang serta kapal angkut. Jung perang menang atas bangunan di tepi pantai dan kapal yang bergerombol.", "Lancarans are fast and beat war jongs and transports. War jongs win against buildings on the shore and ships in a cluster."),
                dwi("Pemanah dan menara di pantai bisa mengenai kapal. Prajurit hanya bisa menyerang kapal yang merapat.", "Archers and towers on the shore can hit ships. Spearmen can only attack ships that have come ashore."),
            ),
            Butir(
                dwi("Cukai di selat", "Tolls in the straits"),
                dwi("Kapal saudagar dari Cina dan Teluk Persia hilir mudik lewat selat-selat Nusantara. Mereka tidak memihak siapa pun dan tidak bisa diserang.", "Merchant ships from China and the Persian Gulf sail back and forth through the straits of Nusantara. They side with no one and cannot be attacked."),
                dwi("Dermaga yang jaraknya paling jauh ${Cukai.JARI.toInt()} petak dari tengah selat memungut ${Cukai.SAUDAGAR} emas dari tiap kapal saudagar yang lewat, dan ${Cukai.KAPAL} emas dari kapal kerajaan lain.", "A dock within ${Cukai.JARI.toInt()} tiles of the middle of a strait collects ${Cukai.SAUDAGAR} gold from every passing merchant ship, and ${Cukai.KAPAL} gold from ships of other kingdoms."),
                dwi("Saat memilih letak dermaga, selat di dekatnya bergaris biru, dan kartunya menyebut nama selatnya. Di peta besar selat bertanda ≈.", "While you choose a spot for a dock, nearby straits get a blue line and the card names the strait. On the big map straits are marked ≈."),
                dwi("Kapalmu juga membayar di selat yang dijaga lawan. Robohkan dermaganya bila ingin bebas lewat.", "Your ships pay too in straits guarded by an enemy. Destroy the dock if you want free passage."),
            ),
            Butir(
                dwi("Nama selatnya", "Names of the straits"),
                Nusantara.SELAT.map { it.pendek }.distinct().chunked(10).map { "• ${it.joinToString(", ")}" },
            ),
        ) + Latihan.values().filter { it.unit.laut && !it.unit.dagang && it.unit.khas == null }.map(::satuan),
    )

    private fun zaman() = Bab(
        dwi("Zaman dan bengkel", "Ages and the smithy"), dwi("Cara menjadi lebih kuat", "How to grow stronger"),
        listOf(
            Butir(
                dwi("Naik zaman", "Advancing an age"),
                dwi("Ketuk candi, lalu gambar zaman berikutnya. Warga bekerja lebih cepat, semua orang lebih kuat, dan pilihan baru terbuka.", "Tap the temple, then the picture of the next age. Villagers work faster, everyone is stronger, and new choices unlock."),
            ),
        ) + Zaman.values().filter { it != Zaman.WANUA }.map { z ->
            val baru = Latihan.values().filter { it.zaman == z && it.unit.khas == null }.map { it.nama } +
                listOfNotNull(dwi("satuan khas kerajaanmu", "your kingdom's unique unit").takeIf { z == Zaman.KEDATUAN }) +
                JenisBangunan.values().filter { it.zaman == z && !it.gerbang }.map { it.nama.lowercase() } +
                listOfNotNull(dwi("tuah candi", "sacred powers").takeIf { z == Tuah.ZAMAN })
            Butir(
                dwi("Zaman ${z.nama}", "${z.nama} Age"),
                dwi("Biaya: ${biaya(listOf(Sumber.MAKANAN to z.makanan, Sumber.EMAS to z.emas))}, ${z.lama.roundToInt()} detik.", "Cost: ${biaya(listOf(Sumber.MAKANAN to z.makanan, Sumber.EMAS to z.emas))}, ${z.lama.roundToInt()} seconds."),
                dwi("Terbuka: ${baru.joinToString(", ")}.", "Unlocks: ${baru.joinToString(", ")}."),
            )
        } + Butir(
            dwi("Bengkel", "Smithy"),
            listOf(dwi("Menempa untuk seluruh kerajaan, satu per satu, masing-masing ${Ilmu.TINGKAT_MAKS} tingkat:", "Forges for the whole kingdom, one at a time, ${Ilmu.TINGKAT_MAKS} levels each:")) +
                Ilmu.values().map { dwi("• ${it.nama}: ${it.manfaat} tiap tingkat", "• ${it.nama}: ${it.manfaat} per level") } +
                dwi("Tingkat 2 memerlukan Zaman ${Ilmu.BILAH.zaman(2).nama}.", "Level 2 needs the ${Ilmu.BILAH.zaman(2).nama} Age."),
            Contoh.Gedung(JenisBangunan.BENGKEL),
        ),
    )

    private fun tuahCandi() = Bab(
        dwi("Tuah candi", "Sacred powers"), dwi("Kekuatan pamungkas tiap kerajaan", "Every kingdom's ultimate power"),
        listOf(
            Butir(
                dwi("Apa itu tuah", "What a sacred power is"),
                dwi("Tiap kerajaan punya satu tuah. Tuahnya terbuka di Zaman ${Tuah.ZAMAN.nama}, siap sesudah ${menit(Tuah.LAMA_ISI)} menit, lalu terisi lagi setiap kali dipakai.", "Every kingdom has one sacred power, called tuah. It unlocks in the ${Tuah.ZAMAN.nama} Age, is ready after ${menit(Tuah.LAMA_ISI)} minutes, and charges again after every use."),
                dwi("Tuah membantu memenangkan pertempuran, bukan menggantikannya: candi dan datu tidak pernah habis nyawanya karena tuah.", "A sacred power helps win a battle but does not replace it: temples and datus never lose their last health to one."),
                dwi("Bisa dimatikan di bagian Pilihan permainan sebelum mulai. Lawan juga memakainya.", "You can switch them off under Game options before you start. Enemies use them too."),
            ),
            Butir(
                dwi("Melepas tuah", "Releasing it"),
                dwi("Ketuk lambangnya di tepi kanan. Bila sudah siap, latarnya keemasan; bila belum, artinya dan sisa waktunya dijelaskan.", "Tap the emblem on the right edge. If it is ready, the background is golden; if not, you can read what it does and how long is left."),
                dwi("Ketuk atau seret ke tempat yang dituju, lalu tekan Lepaskan. Tombolnya menyebut berapa yang akan terkena.", "Tap or drag to the target, then press Release. The button tells how many will be affected."),
                dwi("Hanya tempat yang pernah didatangi yang bisa dituju.", "Only places that have been explored can be targeted."),
            ),
            Butir(
                dwi("Bersiap menghadapi tuah lawan", "Preparing for an enemy's power"),
                dwi("Hitungan mundur tuah semua kerajaan tampil di kiri atas. Yang merah bertulisan Siap! bisa dilepas kapan saja; ketuk lambangnya untuk membaca namanya.", "The countdowns of all kingdoms are shown at the top left. A red one marked Ready! can be released at any moment; tap the emblem to read its name."),
                dwi("Sesudah dilepas ada aba-aba ${Tuah.ABA_ABA.toInt()} detik: lingkaran atau jalurnya sudah tampak di tanah. Bawa pasukanmu keluar dari sana.", "After release there is a ${Tuah.ABA_ABA.toInt()}-second warning: the circle or the path is already visible on the ground. Lead your troops out of it."),
                dwi("Jangan mengumpulkan semua pasukan di satu tempat bila tuah lawan sudah siap.", "Do not gather all your troops in one place while an enemy's power is ready."),
            ),
        ) + JenisTuah.values().map { j ->
            val milik = Tuah.semua.filter { it.jenis == j }
            Butir(
                dwi("Tuah ${j.nama}", "Power: ${j.nama}"),
                listOf(besar(j.arti) + ".", when (j) {
                    JenisTuah.KUTUKAN -> dwi("Lepaskan ke pasukan yang menyerbu kotamu, atau ke pembela kota lawan sebelum kamu menyerbu. Menara lawan juga melemah.", "Release it on troops storming your city, or on the defenders of an enemy city before you attack. Enemy towers weaken too.")
                    JenisTuah.AMUK -> dwi("Kawanannya berlari menjauhi kotamu, sepanjang ${JenisTuah.PANJANG.toInt()} petak. Pakai untuk menjebol pagar dan membubarkan barisan.", "The herd runs away from your city for ${JenisTuah.PANJANG.toInt()} tiles. Use it to breach walls and scatter formations.")
                    JenisTuah.PERISAI -> dwi("Lepaskan ke kota yang sedang diserbu, atau ke pasukanmu yang sedang merobohkan bangunan lawan.", "Release it on a city under attack, or on your troops while they tear down enemy buildings.")
                    JenisTuah.PEMULIHAN -> dwi("Lepaskan di tengah pertempuran ke pasukan yang banyak terluka. Racun pada mereka juga hilang.", "Release it in the middle of a battle on troops with many wounded. It also cures poison.")
                    JenisTuah.BADAI -> dwi("Paling berguna terhadap armada yang berkumpul dan kota di tepi laut.", "Most useful against a gathered fleet and cities by the sea.")
                }) + milik.map { "• ${DaftarKerajaan.dari(it.kode)!!.nama}: ${it.nama}" },
                Contoh.Lambang(milik.first()),
            )
        },
    )

    private fun kehidupanKota() = Bab(
        dwi("Kota, siang, dan malam", "City, day, and night"), dwi("Istana, pegawai, dan kehidupan warga", "The palace, its officials, and daily life"),
        listOf(
            Butir(
                dwi("Siang dan malam", "Day and night"),
                dwi("Siang berlangsung ${menit(Permainan.DETIK_SIANG)} menit, malam ${menit(Permainan.DETIK_MALAM)} menit.", "A day lasts ${menit(Permainan.DETIK_SIANG)} minutes, a night ${menit(Permainan.DETIK_MALAM)} minutes."),
                dwi("Malam hari warga pulang dan tidur, lalu bekerja lagi saat pagi. Warga yang kamu perintah di malam hari tetap bekerja malam itu.", "At night villagers go home to sleep and return to work in the morning. Villagers you give orders at night keep working that night."),
                dwi("Pasukan tidak tidur dan tetap berjaga.", "Troops do not sleep and stay on guard."),
            ),
            Butir(
                dwi("Penduduk", "Population"),
                dwi("Candi menampung ${Permainan.KAPASITAS_AWAL} orang dan tiap rumah ${Permainan.PER_RUMAH} orang, sampai ${Permainan.KAPASITAS_MAKS}. Istana menambah sedikit lagi.", "The temple houses ${Permainan.KAPASITAS_AWAL} people and every house ${Permainan.PER_RUMAH}, up to ${Permainan.KAPASITAS_MAKS}. A palace adds a few more."),
                dwi("Tiap ${menit(Permainan.DETIK_TUMBUH)} menit seorang anak tumbuh menjadi warga, selama masih ada tempat tinggal.", "Every ${menit(Permainan.DETIK_TUMBUH)} minutes a child grows up to become a villager, as long as there is housing."),
                dwi("Perempuan dan anak-anak menghidupkan kota. Mereka tidak bisa diperintah dan tidak memakan tempat.", "Women and children bring the city to life. They take no orders and need no housing space."),
            ),
            Butir(
                dwi("Alun-alun", "The alun-alun"),
                dwi("Lapangan di dekat candi. Warga yang baru dilatih menunggu di sana, kecuali kamu mengatur tempatnya dengan tombol Kumpul.", "The town square near the temple. Newly trained villagers wait there, unless you choose a place with the Rally button."),
                dwi("Lantai dan hiasannya berganti tiap naik zaman, menurut adat kerajaannya. Alun-alun tidak bisa ditempati bangunan.", "Its floor and ornaments change with every age, following the customs of the kingdom. Nothing can be built on it."),
            ),
            Butir(
                dwi("Istana dan pegawainya", "The palace and its officials"),
                dwi("Istana mempercepat kerja dan menambah tempat tinggal. Pegawainya datang sendiri tanpa biaya: menarik pajak emas, menyalakan obor, berpatroli, dan memperbaiki bangunan.", "A palace speeds up work and adds housing. Its officials come by themselves at no cost: they collect gold taxes, light torches, patrol, and repair buildings."),
                dwi("Pegawai tukang membuat jalan, jembatan, dan sumur. Bila senggang ia memungut puing, menguras sumur yang kotor, dan menyapu alun-alun.", "The palace workmen build roads, bridges, and wells. In their spare time they pick up rubble, clean out dirty wells, and sweep the alun-alun."),
                dwi("Jalur yang sering dilewati orang dijadikan jalan, dan sungai yang sering direnangi diberi jembatan. Yang lama sepi dibongkar lagi.", "Paths that people use often become roads, and rivers that are often swum across get a bridge. Those left unused are taken up again."),
                dwi("Orang berjalan lebih cepat di jalan, dan lebih pelan saat berenang di sungai.", "People walk faster on roads, and slower when swimming across a river."),
                contoh = Contoh.Gedung(JenisBangunan.ISTANA),
            ),
        ),
    )

    private fun alam() = Bab(
        dwi("Kabut, malam, dan musim", "Fog, night, and seasons"), dwi("Yang tersembunyi di luar kotamu", "What hides outside your city"),
        listOf(
            Butir(
                dwi("Kabut perang", "Fog of war"),
                dwi("Tanah yang belum pernah didatangi gelap. Yang sudah ditinggalkan meredup: bangunan yang pernah dilihat masih tergambar, tetapi orang dan kapal lawan di sana tidak tampak.", "Unexplored land is dark. Land you have left behind is dim: buildings you have seen are still drawn, but enemy people and ships there are not."),
                dwi("Orang, kapal, dan bangunanmu membuka kabut di sekelilingnya. Candi dan menara melihat paling jauh, lalu penunggang kuda dan kapal.", "Your people, ships, and buildings clear the fog around them. Temples and towers see farthest, then riders and ships."),
                dwi("Kirim satu orang untuk melihat keadaan sebelum mengirim pasukan. Letak semua kerajaan dan kampung tetap tertulis di peta besar.", "Send one person to scout before you send troops. All kingdoms and villages are always written on the big map."),
                dwi("Kabut bisa dimatikan di layar sebelum bermain. Di room, pemilik room yang mengaturnya.", "Fog can be switched off on the screen before a game. In a room, the host decides."),
            ),
            Butir(
                dwi("Pandangan di malam hari", "Sight at night"),
                dwi("Jarak pandang orang dan bangunan menyusut sepertiganya. Pasukan yang membawa obor terlihat dari jauh oleh lawan, begitu pula sebaliknya.", "People and buildings see a third less far. Troops carrying torches are visible from afar to enemies, and the other way around."),
            ),
            Butir(
                dwi("Menyergap dari gelap", "Ambushing from the dark"),
                dwi("Sejak hari mulai gelap, pilih pasukan lalu tekan Padamkan obor. Mereka baru terlihat lawan dalam ${Kabut.JARAK_PERGOK.toInt()} petak, atau bila mendekati obor dan menara.", "Once it starts to get dark, select troops and press Douse torches. Enemies see them only within ${Kabut.JARAK_PERGOK.toInt()} tiles, or when they come near torches and towers."),
                dwi("Serangan pertama dari gelap ${persen(Sergapan.DAYA - 1f)} lebih kuat. Sesudah menyerang, mereka terlihat selama ${Sergapan.KETAHUAN.toInt()} detik.", "The first attack from the dark is ${persen(Sergapan.DAYA - 1f)} stronger. After attacking they are visible for ${Sergapan.KETAHUAN.toInt()} seconds."),
                dwi("Tanpa obor mereka berjalan ${persen(1f - Sergapan.LAJU)} lebih lambat. Obornya menyala lagi sendiri pada malam berikutnya.", "Without torches they walk ${persen(1f - Sergapan.LAJU)} slower. The torches light up again by themselves the next night."),
                dwi("Lawan bertingkat ${Kesulitan.SULIT.nama} dan ${Kesulitan.SANGAT_SULIT.nama} juga melakukannya. Obor jalan dan menara di sekitar kotamu membuat mereka ketahuan.", "${Kesulitan.SULIT.nama} and ${Kesulitan.SANGAT_SULIT.nama} opponents do this too. Street torches and towers around your city give them away."),
            ),
            Butir(
                dwi("Harimau", "Tigers"),
                dwi("Sejak malam kedua, harimau kadang keluar dari hutan dan mengincar warga, pedagang, dan pemburu yang masih di luar. Aumannya terdengar lebih dulu.", "From the second night, a tiger sometimes leaves the forest to stalk villagers, traders, and hunters who are still outside. You hear its roar first."),
                dwi("Harimau takut api dan pasukan. Warga aman di dekat obor yang menyala, di dekat pasukan, atau di dalam rumah.", "Tigers fear fire and troops. Villagers are safe near a burning torch, near troops, or inside a house."),
                dwi("Pasukan bisa memburunya. Begitu pagi tiba, harimau kembali ke hutan.", "Troops can hunt it. At dawn the tiger returns to the forest."),
                contoh = Contoh.Orang(JenisUnit.HARIMAU),
            ),
            Butir(
                dwi("Musim kemarau dan musim hujan", "Dry season and rainy season"),
                dwi("Musim berganti tiap ${Musim.HARI} hari, dimulai dari kemarau. Nama musimnya tertulis di bawah jam.", "The season changes every ${Musim.HARI} days, starting with the dry season. Its name is written below the clock."),
                dwi("Di musim hujan sawah dipanen ${persen(Musim.PANEN_SAWAH - 1f)} lebih cepat, tetapi sungai meluap: orang berenang jauh lebih pelan dan terluka oleh arusnya.", "In the rainy season rice fields are harvested ${persen(Musim.PANEN_SAWAH - 1f)} faster, but rivers flood: people swim much slower and are hurt by the current."),
                dwi("Karena itu jembatan menjadi penting. Jaga jembatanmu, atau serang selagi kemarau, saat sungai bisa direnangi di mana saja.", "That makes bridges important. Guard yours, or attack in the dry season, when rivers can be swum across anywhere."),
            ),
        ),
    )

    private fun bertahan() = Bab(
        dwi("Bertahan dari serangan", "Holding off an attack"), dwi("Supaya candimu tidak roboh", "So your temple does not fall"),
        listOf(
            Butir(
                dwi("Saat muncul \"Kita diserang!\"", "When \"We are under attack!\" appears"),
                dwi("Ketuk kentongan di tepi kanan. Warga berlindung di candi, istana, rumah, atau menara.", "Tap the alarm drum on the right edge. Villagers shelter in the temple, palace, houses, or towers."),
                dwi("Ketuk tombol Pasukan, lalu ketuk lawan yang datang.", "Tap the Troops button, then tap the approaching enemy."),
                dwi("Muncul \"Emas dicuri!\" atau \"disihir!\"? Itu ulah telik sandi atau dukun; cara menangkalnya ada di babnya sendiri.", "Did you see \"stole\" or \"bewitched\"? That is the work of a spy or a shaman; how to stop them is in their own chapter."),
                dwi("Sesudah aman, ketuk kentongan lagi supaya warga kembali bekerja.", "When it is safe, tap the alarm drum again so villagers go back to work."),
            ),
            Butir(
                dwi("Menara jaga", "Watchtowers"),
                dwi("Memanah lawan yang mendekat. Pilih orang lalu ketuk menara untuk mengisinya: panahnya bertambah dan lebih jauh.", "They shoot approaching enemies. Select people, then tap a tower to man it: it fires more arrows and reaches farther."),
                dwi("Untuk mengeluarkan mereka, ketuk menaranya, lalu Keluarkan.", "To get them out, tap the tower, then Send out."),
                contoh = Contoh.Gedung(JenisBangunan.MENARA),
            ),
            Butir(
                dwi("Pagar dan benteng", "Palisades and brick walls"),
                dwi("Pilih warga, buka Pertahanan, pilih pagarnya, lalu tarik dengan satu jari dari titik ke titik dan ketuk ceklis di sebelah kanan garisnya. Dua jari menggeser peta.", "Select a villager, open Defenses, choose a wall, then draw with one finger from point to point and tap the tick to the right of the line. Two fingers move the map."),
                dwi("Pagar yang memotong jalan menjadi gerbang. Gerbang terbuka sendiri untuk orangmu dan tertutup bagi lawan.", "A wall that crosses a road becomes a gate there. Gates open by themselves for your people and stay closed to enemies."),
                dwi("Ketuk satu petak pagar untuk menjadikannya gerbang atau membongkarnya.", "Tap one wall tile to turn it into a gate or to demolish it."),
                contoh = Contoh.Gedung(JenisBangunan.PAGAR),
            ),
            Butir(
                dwi("Memperbaiki", "Repairing"),
                dwi("Pilih warga, lalu ketuk bangunan yang rusak. Gratis, paling banyak ${Permainan.TUKANG_PERBAIKAN} warga untuk satu bangunan.", "Select villagers, then tap the damaged building. It is free, with at most ${Permainan.TUKANG_PERBAIKAN} villagers per building."),
            ),
            Butir(
                dwi("Kiat", "Tips"),
                dwi("Jangan menunggu diserang: siapkan barak dan beberapa prajurit lebih awal, dan letakkan menara di dekat candi.", "Do not wait to be attacked: have a barracks and a few spearmen early, and put a tower near the temple."),
                dwi("Simpan pasukan di sekitar candi. Pasukan yang diam menyerang sendiri lawan yang mendekat.", "Keep troops around the temple. Idle troops attack approaching enemies by themselves."),
            ),
        ),
    )

    private fun menyerang() = Bab(
        dwi("Menyerang lawan", "Attacking the enemy"), dwi("Dari kota sendiri sampai candi lawan", "From your own city to the enemy temple"),
        listOf(
            Butir(
                dwi("Berangkat", "Setting out"),
                dwi("Kumpulkan pasukan dulu, jangan mengirim satu per satu. Simpan sebagai regu supaya mudah dipanggil.", "Gather your troops first, do not send them one by one. Store them as a squad so they are easy to call."),
                dwi("Cari kota lawan dengan tombol Peta, atau lewat kotak merah di peta kecil.", "Find the enemy city with the Map button, or by the red squares on the small map."),
                dwi("Lawan sepulau didatangi dengan berjalan kaki. Untuk lawan di pulau lain, naikkan pasukan ke jung; baca bab Laut dan kapal.", "Enemies on your island are reached on foot. For enemies on other islands, put your troops on a jong; see the chapter Sea and ships."),
                dwi("Pasukan yang berjalan ke tanah kosong akan melawan musuh yang ditemui di jalan.", "Troops walking to empty ground fight any enemy they meet on the way."),
            ),
            Butir(
                dwi("Merobohkan bangunan", "Destroying buildings"),
                dwi("Ketuk bangunannya. Untuk daya serang yang sama, gajah perang merusak bangunan ${(JenisUnit.GAJAH.gempur / JenisUnit.PRAJURIT.gempur).roundToInt()} kali lebih kuat daripada prajurit, sedangkan pemanah hampir tidak berpengaruh.", "Tap the building. For the same attack value, a war elephant damages buildings ${(JenisUnit.GAJAH.gempur / JenisUnit.PRAJURIT.gempur).roundToInt()} times as hard as a spearman, while archers do almost nothing."),
                dwi("Bangunan tidak roboh dalam sekejap: seekor gajah perlu sekitar $hantamanRumah hantaman untuk sebuah rumah, jadi bawalah beberapa dan lindungi mereka.", "Buildings do not fall in an instant: one elephant needs about $hantamanRumah blows for a house, so bring several and protect them."),
                contoh = Contoh.Orang(JenisUnit.GAJAH),
            ),
            Butir(
                dwi("Mundur", "Falling back"),
                dwi("Pilih pasukan yang sedang bertempur, lalu ketuk tanah yang aman. Pulihkan di dekat candi, lalu serang lagi.", "Select the troops in battle, then tap safe ground. Let them recover near a temple, then attack again."),
            ),
            Butir(
                dwi("Penentu kemenangan", "What decides the win"),
                dwi("Arahkan pasukan ke candi lawan. Begitu candi itu roboh, kamu menang.", "Send your troops at the enemy temple. As soon as it falls, you win."),
                dwi("Dengan pilihan Lindungi Datu, mengalahkan datunya sama saja. Ia biasanya di dekat candi, atau berlindung di dalamnya.", "With the Protect the Datu option, defeating the datu does the same. The datu is usually near the temple, or sheltering inside it."),
                contoh = Contoh.Gedung(JenisBangunan.CANDI),
            ),
        ),
    )

    private fun tingkatLawan() = Bab(
        dwi("Tingkat lawan", "Opponent difficulty"), dwi("Dari Mudah sampai Sangat Sulit", "From Easy to Very Hard"),
        listOf(
            Butir(dwi("Adil di semua tingkat", "Fair at every level"), dwi("Modal dan kecepatan kerja lawan selalu sama denganmu. Yang berbeda hanya kecerdasannya.", "Opponents start with the same supplies and work at the same speed as you. Only their cleverness differs.")),
        ) + Kesulitan.values().sortedBy { -it.seranganPertama }.map { k ->
            Butir(
                k.nama,
                listOfNotNull(
                    dwi("Serangan pertama paling cepat ${menit(k.seranganPertama)} menit sesudah mulai, dengan ${k.gelombangPertama} orang.", "The first attack comes ${menit(k.seranganPertama)} minutes in at the earliest, with ${k.gelombangPertama} people."),
                    dwi("Tiap serangan membesar, sampai ${k.gelombangTerbesar} orang.", "Each attack grows, up to ${k.gelombangTerbesar} people."),
                    dwi("Pasukannya pulang membela kotanya bila diserang.", "Its troops go home to defend the city when it is attacked.").takeIf { k.membela },
                    dwi("Memagari kotanya sedikit demi sedikit, dengan gerbang di jalan-jalannya.", "It walls its city bit by bit, with gates on the roads.").takeIf { k.pagar > 0f },
                    dwi("Menyesuaikan jumlah dan jenis pasukannya dengan pasukanmu.", "It matches the size and makeup of its army to yours.").takeIf { k.imbangi },
                    dwi("Menjaga lumbungnya dengan anjing dan sesekali mengirim telik sandi.", "It guards its storehouses with dogs and sends a spy now and then.").takeIf { k.anjing > 0 && k.dukun == 0 },
                    dwi("Memakai anjing penjaga, telik sandi, dan dukun, serta memeriksa prajurit yang mencurigakan di kotanya.", "It uses guard dogs, spies, and shamans, and checks suspicious spearmen in its city.").takeIf { k.dukun > 0 },
                    dwi("Melatih tabib begitu mengenal dukun lawan.", "It trains healers once it has met an enemy shaman.").takeIf { k.tabib > 0 },
                    dwi("Langsung mengincar candimu, menyerang saat kamu lengah, dan mundur bila kalah jumlah.", "It goes straight for your temple, strikes when you are off guard, and retreats when outnumbered.").takeIf { k.cerdik },
                ),
            )
        },
    )

    private fun timDanDamai() = Bab(
        dwi("Tim, damai, dan bermusuhan", "Teams, peace, and war"), dwi("Bersekutu, berdamai, atau mengingkarinya", "Forming alliances, making peace, or breaking it"),
        listOf(
            Butir(
                dwi("Memilih tim sebelum mulai", "Choosing teams before the start"),
                dwi("Ketuk tombol tim di samping nama kerajaan, untukmu maupun untuk bot. Pilihannya Netral atau Tim ${Tim.huruf(1)} sampai Tim ${Tim.huruf(Tim.BANYAK)}. Yang netral melawan semuanya.", "Tap the team button beside a kingdom's name, for yourself or for a bot. Choose Neutral or Team ${Tim.huruf(1)} to Team ${Tim.huruf(Tim.BANYAK)}. Neutral kingdoms fight everyone."),
                dwi("Sekaligus untuk semua: Semua netral, Dua tim, atau Semua melawanku. Di room, pemiliknya yang mengatur tim, dan ada pilihan Pemain lawan bot.", "For everyone at once: All neutral, Two teams, or All against me. In a room, the host sets the teams, and there is also Players vs bots."),
            ),
            Butir(
                dwi("Yang setim atau berdamai", "Teammates and kingdoms at peace"),
                dwi("Tidak saling menyerang, saling membukakan gerbang, dan melihat apa yang dilihat sekutunya.", "They do not attack each other, open their gates to each other, and see what their allies see."),
                dwi("Tuah candi dan cukai selat tidak mengenai sekutu, dan kampung yang memihaknya tidak bisa direbut.", "Sacred powers and strait tolls do not affect allies, and villages on their side cannot be taken."),
                dwi("Sekutumu mengenali telik sandimu, dan tidak bisa disusupi atau disihir. Orang yang sedang kamu sihir kembali kepadanya begitu kalian berdamai.", "Your allies recognize your spies, and cannot be infiltrated or bewitched. Anyone you have bewitched returns to them as soon as you make peace."),
                dwi("Komputer bertingkat ${Kesulitan.values().filter { it.membela }.sortedBy { -it.seranganPertama }.joinToString { it.nama }} mengirim sebagian pasukannya membela kota sekutu yang sepulau.", "${Kesulitan.values().filter { it.membela }.sortedBy { -it.seranganPertama }.joinToString { it.nama }} bots send part of their army to defend an ally's city on the same island."),
            ),
            Butir(
                dwi("Menang bersama", "Winning together"),
                dwi("Permainan selesai begitu semua yang masih berdiri saling berdamai. Semuanya menang.", "The game ends as soon as everyone still standing is at peace. They all win."),
                dwi("Bila kerajaanmu runtuh tetapi timmu akhirnya menang, kamu ikut menang. Tekan Tonton untuk melihatnya sampai selesai.", "If your kingdom falls but your team wins in the end, you win too. Press Watch to see it through."),
            ),
            Butir(
                dwi("Pilihan \"${Pilihan.GANTI_TIM.nama}\"", "The \"${Pilihan.GANTI_TIM.nama}\" option"),
                dwi("Mati bila tidak kamu ubah: tim yang dipilih sebelum mulai berlaku sampai selesai.", "Off unless you change it: the teams chosen before the start last to the end."),
                dwi("Bila dinyalakan, setiap kerajaan bisa mengajukan damai atau menyatakan bermusuhan selama permainan, termasuk komputer.", "When it is on, every kingdom can offer peace or declare war during the game, bots included."),
            ),
            Butir(
                dwi("Mengajukan damai", "Offering peace"),
                dwi("Buka tombol statistik, lalu tekan Ajukan damai di kerajaan yang dituju. Damai baru berlaku bila kerajaan itu menyetujuinya.", "Open the statistics button, then press Offer peace beside the kingdom you want. Peace begins only when that kingdom accepts."),
                dwi("Tawaran untukmu muncul di kiri atas dengan tombol Terima dan Tolak. Tawaran yang tidak dijawab ${Hubungan.LAMA_TAWARAN.toInt()} detik dianggap ditolak.", "Offers to you appear at the top left with Accept and Decline buttons. An offer left unanswered for ${Hubungan.LAMA_TAWARAN.toInt()} seconds counts as declined."),
                dwi("Sesudah ditolak, tunggu ${Hubungan.JEDA_DITOLAK.toInt()} detik sebelum mengajukan lagi kepada kerajaan yang sama.", "After being declined, wait ${Hubungan.JEDA_DITOLAK.toInt()} seconds before asking the same kingdom again."),
                dwi("Kalian menjadi satu tim bila semua anggota kedua tim sudah saling berdamai. Bila belum, hubungannya hanya berdamai.", "You become one team once all members of both teams are at peace with each other. Until then you are only at peace."),
            ),
            Butir(
                dwi("Menyatakan bermusuhan", "Declaring war"),
                dwi("Tekan Nyatakan bermusuhan di layar statistik. Tidak perlu persetujuan siapa pun, dan kamu keluar dari tim yang sama dengannya.", "Press Declare war on the statistics screen. Nobody has to agree, and you leave the team you shared."),
                dwi("Berlaku ${Hubungan.LAMA_RETAK.toInt()} detik kemudian, supaya kedua pihak sempat menarik pasukannya.", "It takes effect ${Hubungan.LAMA_RETAK.toInt()} seconds later, so both sides have time to pull back their troops."),
            ),
            Butir(
                dwi("Kapan komputer mau berdamai", "When bots want peace"),
                dwi("Lebih mudah bila ia punya banyak lawan, sedang dikepung, atau ada kerajaan lain yang jauh lebih kuat darinya.", "It is easier when they have many enemies, are surrounded, or face another kingdom that is much stronger."),
                dwi("Ia menolak bila merasa cukup kuat, bila kamu lawan terakhirnya, atau bila kamu pernah mengingkari damai dengannya.", "They refuse when they feel strong enough, when you are their last enemy, or when you once broke a peace with them."),
                dwi("Ia juga bisa menawarkan damai lebih dulu saat terdesak. Tingkat ${Kesulitan.values().filter { it.imbangi }.sortedBy { -it.seranganPertama }.joinToString(" dan ") { it.nama }} bisa mengingkari damai bila kamu menjadi terlalu lemah.", "They may also offer peace first when hard pressed. ${Kesulitan.values().filter { it.imbangi }.sortedBy { -it.seranganPertama }.joinToString(" and ") { it.nama }} bots may break the peace when you become too weak."),
            ),
        ),
    )

    private fun petaBuatan() = Bab(
        dwi("Peta lain dan editor peta", "Other maps and the map editor"), dwi("Bermain di luar Nusantara, atau melukis petamu sendiri", "Play beyond Nusantara, or paint your own map"),
        listOf(
            Butir(
                dwi("Memilih peta", "Choosing a map"),
                dwi("Tekan \"Ganti peta\" di layar Permainan baru, atau \"Peta buatan\" di layar awal. Ada ${PetaBawaan.RESEP.size} peta bawaan selain Nusantara, peta kiriman para pemain di Komunitas, dan buatanmu sendiri.", "Press \"Change map\" on the New game screen, or \"Custom maps\" on the start screen. Besides Nusantara there are ${PetaBawaan.RESEP.size} built-in maps, maps sent by players under Community, and your own."),
                dwi("Peta bawaan tidak perlu internet. Peta komunitas diunduh sekali saat dipakai, lalu bisa dimainkan lagi tanpa internet.", "Built-in maps need no internet. Community maps are downloaded once when used, then can be played again offline."),
            ),
            Butir(
                dwi("Memilih titik muncul", "Choosing a starting point"),
                dwi("Di peta selain Nusantara, kerajaan mana pun boleh muncul di titik mana pun. Ketuk satu titik bernomor untuk tempatmu; tanpa itu permainan belum bisa dimulai.", "On maps other than Nusantara, any kingdom may start at any point. Tap a numbered point to take it; without one the game cannot begin."),
                dwi("Untuk menempatkan lawan, ketuk kerajaannya di deret bawah peta, lalu ketuk titiknya. Yang tidak ditempatkan mendapat titik sendiri.", "To place opponents, tap their kingdom in the row below the map, then tap a point. Those not placed get a point automatically."),
                contoh = Contoh.Gedung(JenisBangunan.CANDI),
            ),
            Butir(
                dwi("Melukis peta", "Painting a map"),
                dwi("Tekan \"Buat peta baru\", lalu pilih ukuran dan dasarnya: tanah kosong, laut kosong, atau salah satu dari ${GayaPeta.values().size} gaya yang disusun game.", "Press \"Create a new map\", then choose the size and the base: empty land, empty sea, or one of ${GayaPeta.values().size} styles laid out by the game."),
                dwi("Satu jari melukis dengan alat yang dipilih, dua jari menggeser dan memperbesar. \"Cermin\" melukis di sisi lain sekaligus, supaya semua pemain mendapat tanah yang sama.", "One finger paints with the chosen tool, two fingers move and zoom. \"Mirror\" paints the other sides at the same time, so every player gets the same land."),
                dwi("Taruh titik muncul dengan alat \"Titik\", ${StandarPeta.TITIK_MIN} sampai ${StandarPeta.TITIK_MAKS} buah. Kampung merdeka boleh ada, boleh tidak. Ketuk titik atau kampung yang sudah ada untuk menghapusnya.", "Place starting points with the \"Point\" tool, ${StandarPeta.TITIK_MIN} to ${StandarPeta.TITIK_MAKS} of them. Free villages are optional. Tap an existing point or village to remove it."),
            ),
            Butir(
                dwi("Syarat minimum", "Minimum requirements"),
                dwi("Tiap titik muncul perlu tanah kering, lahan membangun, paling sedikit ${StandarPeta.BAHAN.getValue(Sumber.KAYU)} petak pohon, ${StandarPeta.BAHAN.getValue(Sumber.MAKANAN)} semak makanan, ${StandarPeta.BAHAN.getValue(Sumber.EMAS)} emas, dan ${StandarPeta.BAHAN.getValue(Sumber.BATU)} batu di sekitarnya, dan semua titik harus bisa saling didatangi.", "Every starting point needs dry ground, room to build, and nearby at least ${StandarPeta.BAHAN.getValue(Sumber.KAYU)} tiles of trees, ${StandarPeta.BAHAN.getValue(Sumber.MAKANAN)} berry bushes, ${StandarPeta.BAHAN.getValue(Sumber.EMAS)} gold, and ${StandarPeta.BAHAN.getValue(Sumber.BATU)} stone, and all points must be reachable from each other."),
                dwi("Tombol di kanan atas editor menunjukkan yang masih kurang. \"Lengkapi otomatis\" menambahkannya, dan hasilnya bisa diurungkan.", "The button at the top right of the editor shows what is still missing. \"Fix automatically\" adds it, and you can undo the result."),
                contoh = Contoh.Hasil(Sumber.KAYU),
            ),
            Butir(
                dwi("Mengirim ke komunitas", "Sending to the community"),
                dwi("Buka menu editor, pilih \"Kirim ke komunitas\", lalu isi judul dan nama pembuatnya. Petanya langsung bisa dimainkan semua orang, sendiri maupun bersama.", "Open the editor menu, choose \"Send to the community\", then fill in the title and the author's name. Everyone can play the map right away, alone or together."),
                dwi("Semua orang membaca judul dan nama itu, jadi jangan menulis data pribadi. Petamu bisa diperbarui atau dihapus kapan saja lewat Buatanku.", "Everyone can read that title and name, so do not write personal data. You can update or delete your map at any time under My maps."),
            ),
        ),
    )

    private fun mainBersama() = Bab(
        dwi("Main bersama", "Multiplayer"), dwi("Bermain dengan orang lain lewat internet", "Playing with other people over the internet"),
        listOf(
            Butir(
                dwi("Masuk ke room", "Joining a room"),
                dwi("Tekan \"Main bersama\" di layar Permainan baru, lalu isi namamu. Pilih room yang tersedia, atau buat room baru dan beri nama.", "Press \"Multiplayer\" on the New game screen, then enter your name. Pick an open room, or create a new one and name it."),
                dwi("Pilih \"Ikut bermain\" atau \"Menonton\". Room yang sudah berjalan hanya bisa ditonton.", "Choose \"Join the game\" or \"Watch\". A room that is already playing can only be watched."),
                dwi("Semua pemain harus memakai versi game yang sama.", "All players must use the same version of the game."),
            ),
            Butir(
                dwi("Membuat room", "Creating a room"),
                dwi("Pembuatnya menjadi pemilik room. Ia mengatur banyaknya slot pemain, kerajaan yang boleh dipilih, kerajaan yang dimainkan komputer (bot), dan tingkat bot.", "Whoever creates the room is its host. The host sets the number of player slots, which kingdoms can be chosen, which are played by the computer (bots), and how hard the bots are."),
                dwi("Ketuk sebuah kerajaan di peta untuk mengaturnya: boleh dipilih, bot, atau tidak ikut. Pilihan permainan, seperti kabut perang, juga diatur olehnya.", "Tap a kingdom on the map to set it: open, bot, or not playing. Game options such as fog of war are also set by the host."),
                dwi("\"Ganti peta\" memindahkan room ke peta bawaan atau peta komunitas. Pemain lain mengunduhnya sendiri, dan tiap pemain memilih titik munculnya di peta.", "\"Change map\" moves the room to a built-in or community map. Other players download it automatically, and each player picks a starting point on the map."),
                dwi("Pemilik room bisa mengeluarkan orang dengan tombol ✕ di samping namanya. Bila pemiliknya pergi, orang lain di room menggantikannya.", "The host can remove someone with the ✕ button beside their name. If the host leaves, someone else in the room takes over."),
            ),
            Butir(
                dwi("Memilih kerajaan dan mulai", "Choosing a kingdom and starting"),
                dwi("Tiap pemain memilih sendiri kerajaannya di peta atau di daftar, lalu menekan \"Siap\". Sesudah semuanya siap, pemilik room menekan \"Mulai bermain\".", "Every player picks a kingdom on the map or in the list, then presses \"Ready\". Once everyone is ready, the host presses \"Start playing\"."),
                dwi("Penonton bisa mengisi slot pemain yang kosong, dan pemain bisa pindah menjadi penonton, selama permainan belum mulai.", "Spectators can take an empty player slot, and players can become spectators, as long as the game has not started."),
            ),
            Butir(
                dwi("Obrolan", "Chat"),
                dwi("Ketuk baris obrolan di room, atau tombol balon percakapan di kiri atas saat bermain. Permainan tetap berjalan selama kamu menulis, dan kalimat siap pakai cukup diketuk sekali.", "Tap the chat line in the room, or the speech bubble at the top left during play. The game keeps running while you type, and ready-made phrases need just one tap."),
                dwi("Pesan yang datang selama bermain tampil utuh di kiri atas untuk beberapa saat, jadi obrolannya tidak perlu dibuka. Ketuk pesannya untuk membalas.", "Messages that arrive during play appear in full at the top left for a while, so you do not have to open the chat. Tap a message to reply."),
                dwi("Semua orang di room membacanya, termasuk lawan dan penonton. Jangan menulis kata sandi atau data pribadi.", "Everyone in the room can read it, including opponents and spectators. Do not write passwords or personal data."),
            ),
            Butir(
                dwi("Yang berbeda dari main sendiri", "What differs from playing alone"),
                dwi("Permainan tidak bisa dijeda, dipercepat, atau disimpan. Membuka menu tidak menghentikan pemain lain.", "The game cannot be paused, sped up, or saved. Opening the menu does not stop the other players."),
                dwi("Perintahmu dijalankan sekejap kemudian, sebab harus terjadi bersamaan di semua HP.", "Your orders are carried out a moment later, because they must happen on every phone at the same time."),
                dwi("Aturan menang dan kalah tetap sama: kerajaan atau tim terakhir yang candinya berdiri menjadi pemenang.", "The rules for winning and losing are the same: the last kingdom or team whose temple stands is the winner."),
            ),
            Butir(
                dwi("Bila sambungan terputus", "If the connection drops"),
                dwi("Biarkan game terbuka, nanti menyambung lagi sendiri. Pemain lain menunggumu paling lama 20 detik.", "Leave the game open, it will reconnect by itself. The other players wait for you for up to 20 seconds."),
                dwi("Bila terlalu lama, kerajaanmu dijalankan komputer dulu dan kembali kepadamu begitu kamu tersambung.", "If it takes too long, the computer runs your kingdom for a while and hands it back once you are connected."),
                dwi("Bila kamu keluar dari permainan, kerajaanmu diteruskan komputer dan tidak bisa diambil lagi.", "If you leave the game, the computer takes over your kingdom and you cannot get it back."),
            ),
            Butir(
                dwi("Menonton", "Watching"),
                dwi("Penonton melihat seluruh peta tanpa bisa memerintah. Ketuk nama kerajaan di kiri atas untuk melihat kerajaan lain.", "Spectators see the whole map but cannot give orders. Tap the kingdom name at the top left to look at another kingdom."),
                dwi("Pemain yang sudah kalah boleh terus menonton sampai ada pemenang.", "Players who have lost may keep watching until there is a winner."),
            ),
        ),
    )

    private fun kalauBingung() = Bab(
        dwi("Kalau bingung", "If you are stuck"), dwi("Jawaban untuk masalah yang sering muncul", "Answers to common problems"),
        listOf(
            Butir(
                dwi("Tidak bisa melatih orang", "I cannot train people"),
                dwi("\"Penduduk penuh\": dirikan rumah. \"Antrean penuh\": tunggu sebentar. Selain itu, bahannya belum cukup.", "\"Population is full\": build a house. \"The queue is full\": wait a moment. Otherwise you do not have enough resources."),
            ),
            Butir(
                dwi("Bangunan tidak bisa diletakkan", "I cannot place a building"),
                dwi("Tapak merah berarti tempatnya tidak cocok: terlalu jauh dari candi, terlalu dekat bangunan lain, atau ada pohon, air, dan orang. Geser ke tanah lapang sampai hijau.", "A red footprint means the spot is not suitable: too far from the temple, too close to another building, or blocked by trees, water, or people. Move it to open ground until it turns green."),
                dwi("Dermaga sebaliknya: seluruh tapaknya harus di air laut dan menempel ke pantai.", "A dock is the opposite: its whole footprint must be in sea water and touch the shore."),
            ),
            Butir(dwi("Gambar bangunan tidak muncul", "The building pictures do not appear"), dwi("Pilih warga dulu. Pasukan tidak bisa membangun.", "Select a villager first. Troops cannot build.")),
            Butir(dwi("Warga menghilang", "My villagers have vanished"), dwi("Hari sudah malam dan mereka tidur, atau sedang berlindung karena kentongan.", "It is night and they are asleep, or they are sheltering because of the alarm.")),
            Butir(
                dwi("Makanan selalu kurang", "I never have enough food"),
                dwi("Tambah kebun, sawah, atau kandang, dan beri tiap ladang beberapa warga. Jangan hanya mengandalkan semak.", "Add gardens, rice fields, or pens, and give each one a few villagers. Do not rely on bushes alone."),
            ),
            Butir(
                dwi("Selalu kalah saat diserang", "I always lose when attacked"),
                dwi("Pilih tingkat yang lebih mudah, dirikan barak lebih awal, dan isi menara dengan orang. Baca bab Bertahan dari serangan.", "Choose an easier difficulty, build a barracks earlier, and put people in your towers. Read the chapter Holding off an attack."),
            ),
            Butir(
                dwi("Tidak tahu harus berbuat apa", "I do not know what to do"),
                dwi("Lihat tombol warga menganggur di tepi kanan dan beri mereka kerja. Lalu ikuti bab Langkah awal.", "Look at the idle villager button on the right edge and give them work. Then follow the chapter First steps."),
            ),
        ),
    )

    private fun istilah() = Bab(
        dwi("Arti istilah", "Glossary"), dwi("Kata-kata yang dipakai di game ini", "Words used in this game"),
        listOf(
            Butir(dwi("Candi", "Temple"), dwi("Bangunan utama kerajaan. Menang dan kalah ditentukan olehnya.", "The main building of a kingdom, called candi in Indonesian. It decides who wins and who loses.")),
            Butir(
                Zaman.values().joinToString(", ") { it.nama },
                dwi("Nama tiga zaman di game ini, dari permukiman kecil, pusat kekuasaan seorang datu, sampai kerajaan besar.", "The names of the three ages in this game: from a small settlement, to the seat of a datu, to a great empire."),
            ),
            Butir(dwi("Datu", "Datu"), dwi("Pemimpin sebuah kedatuan. Di game ini berarti penguasa kerajaan mana pun, walaupun gelarnya berbeda-beda, seperti Dapunta Hyang, Sultan, atau Somba.", "The leader of a kedatuan. In this game it means the ruler of any kingdom, although titles differ, such as Dapunta Hyang, Sultan, or Somba.")),
            Butir(dwi("Sekutu", "Ally"), dwi("Kerajaan yang setim atau berdamai denganmu.", "A kingdom on your team or at peace with you.")),
            Butir(dwi("Alun-alun", "Alun-alun"), dwi("Lapangan di depan pusat kota, tempat orang berkumpul.", "The open square in front of the city center, where people gather.")),
            Butir(dwi("Upeti", "Tribute"), dwi("Pemberian emas sebagai tanda persahabatan.", "A gift of gold as a sign of friendship. Upeti in Indonesian.")),
            Butir(dwi("Kentongan", "Alarm drum"), dwi("Alat bunyi dari kayu atau bambu yang dipukul sebagai tanda bahaya.", "The kentongan, a wooden or bamboo slit drum struck to warn of danger.")),
            Butir(dwi("Hulubalang dan Senapati", "Hulubalang and Senapati"), dwi("Pangkat pasukan yang sudah banyak mengalahkan lawan.", "Ranks for troops that have defeated many enemies.")),
            Butir(dwi("Telik sandi", "Spy"), dwi("Mata-mata. Sandi berarti rahasia.", "Telik sandi in Indonesian. Sandi means secret.")),
            Butir(dwi("Dukun", "Shaman"), dwi("Orang yang dipercaya menguasai mantra dan pengobatan. Di game ini kekuatannya rekaan.", "A dukun, a person believed to master spells and healing. The powers in this game are invented.")),
            Butir(dwi("Jung", "Jong"), dwi("Kapal layar besar buatan Nusantara bertiang lebih dari satu, dipakai berdagang dan mengangkut pasukan.", "A large sailing ship of Nusantara with more than one mast, used for trade and for carrying troops. Jung in Indonesian.")),
            Butir(dwi("Lancaran", "Lancaran"), dwi("Kapal dayung berlayar yang ramping dan cepat, disebut dalam banyak hikayat Melayu dan Jawa.", "A slender, fast galley with sails, mentioned in many Malay and Javanese chronicles.")),
            Butir(dwi("Cetbang", "Cetbang"), dwi("Meriam kecil dari perunggu yang dipakai kapal-kapal Majapahit.", "A small bronze cannon used on the ships of Majapahit.")),
            Butir(dwi("Petak", "Tile"), dwi("Satuan jarak di peta. Satu bangunan biasa menempati 3 × 3 petak.", "The unit of distance on the map. An ordinary building covers 3 × 3 tiles.")),
            Butir(dwi("Nyawa", "Health"), dwi("Ketahanan orang atau bangunan. Bila habis, ia gugur atau roboh.", "How much a person or building can take. When it runs out, they fall or collapse.")),
            Butir(dwi("Daya", "Attack"), dwi("Besar luka dari satu serangan.", "How much damage a single blow does.")),
            Butir(dwi("Regu", "Squad"), dwi("Kelompok pasukan yang disimpan di tombol 1, 2, atau 3.", "A group of troops stored on button 1, 2, or 3.")),
        ),
    )

    private fun sejak(z: Zaman) = if (z == Zaman.WANUA) "" else dwi(" (sejak ${z.nama})", " (from the ${z.nama} Age)")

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

    private fun ribuan(n: Int) = n.toString().reversed().chunked(3).joinToString(dwi(".", ",")).reversed()

    /** Detik sebagai menit, mis. 150 = "2,5", atau "2.5" dalam bahasa Inggris. */
    private fun menit(detik: Float): String {
        val m = (detik / 6f).roundToInt()
        return if (m % 10 == 0) "${m / 10}" else "${m / 10}${dwi(",", ".")}${m % 10}"
    }
}
