package id.aon.inti

/**
 * Yang bisa dinyalakan lewat menu cheat di Pengaturan, hanya untuk kerajaan pemain dan hanya saat main
 * sendiri: di room, cheat di satu HP membuat permainannya berbeda dari yang lain. Urutannya dipakai simpanan.
 */
enum class Cheat(nama: Dwi, arti: Dwi) {
    SUMBER("Sumber daya tak terbatas" en "Unlimited resources", "Kayu, makanan, emas, dan batu tidak pernah berkurang" en "Wood, food, gold, and stone never run out"),
    GRATIS("Bangun gratis" en "Free building", "Bangunan dan pagar didirikan tanpa biaya" en "Buildings and walls cost nothing"),
    BANGUN("Bangun instan" en "Instant building", "Bangunan langsung berdiri begitu diletakkan" en "Buildings stand as soon as they are placed"),
    LATIH("Latih instan" en "Instant training", "Warga dan pasukan langsung keluar begitu dilatih" en "Villagers and troops appear as soon as they are trained"),
    RISET("Zaman dan tempaan instan" en "Instant ages and forging", "Naik zaman dan menempa di bengkel langsung selesai" en "Advancing an age and forging at the smithy finish at once"),
    PENDUDUK("Batas penduduk ${Permainan.KAPASITAS_CHEAT}" en "Population cap ${Permainan.KAPASITAS_CHEAT}", "Terus melatih tanpa menambah rumah" en "Keep training without building more houses"),
    PETA("Buka seluruh peta" en "Reveal the whole map", "Tanpa kabut: semua daerah dan lawan terlihat" en "No fog: every region and enemy is visible"),
    KEBAL("Kebal" en "Invulnerable", "Orang, kapal, dan bangunanmu tidak bisa terluka atau disihir" en "Your people, ships, and buildings cannot be hurt or bewitched"),
    TUAH("Tuah selalu siap" en "Sacred power always ready", "Bisa dilepas berkali-kali, sejak Zaman ${Tuah.ZAMAN.nama}" en "Can be released again and again, from the ${Tuah.ZAMAN.nama} Age");

    val nama by nama
    val arti by arti
}

/** Yang ada gunanya di permainan ini: tanpa kabut tidak ada peta yang perlu dibuka. */
val Permainan.cheatTersedia: List<Cheat> get() = Cheat.values().filter {
    when (it) {
        Cheat.PETA -> susunan.aturan.kabut
        Cheat.TUAH -> tuah() != null
        else -> true
    }
}

fun Permainan.cheat(c: Cheat) = pihak[sudut].nyala(c)
fun Permainan.aturCheat(c: Cheat, nyala: Boolean) = pihak[sudut].atur(c, nyala)

/** Cheat: semua orang, kapal, dan bangunan pemain langsung pulih. Mengembalikan banyaknya yang tadinya terluka atau rusak. */
fun Permainan.pulihkanSemua(): Int {
    var n = 0
    for (w in warga) if (w.nyawa > 0) {
        w.racun = 0f
        w.racunDari = null
        if (w.nyawa < w.nyawaPenuh) { w.nyawa = w.nyawaPenuh; n++ }
    }
    for (b in bangunan) if (b.rusak) { b.nyawa = b.nyawaPenuh; b.api = 0f; n++ }
    return n
}
