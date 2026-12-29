package id.aon.inti

/**
 * Yang bisa dinyalakan lewat menu cheat di Pengaturan, hanya untuk kerajaan pemain dan hanya saat main
 * sendiri: di room, cheat di satu HP membuat permainannya berbeda dari yang lain. Urutannya dipakai simpanan.
 */
enum class Cheat(val nama: String, val arti: String) {
    SUMBER("Sumber daya tak terbatas", "Kayu, makanan, emas, dan batu tidak pernah berkurang"),
    GRATIS("Bangun gratis", "Bangunan dan pagar didirikan tanpa biaya"),
    BANGUN("Bangun instan", "Bangunan langsung berdiri begitu diletakkan"),
    LATIH("Latih instan", "Warga dan pasukan langsung keluar begitu dilatih"),
    RISET("Zaman dan tempaan instan", "Naik zaman dan menempa di bengkel langsung selesai"),
    PENDUDUK("Batas penduduk ${Permainan.KAPASITAS_CHEAT}", "Terus melatih tanpa menambah rumah"),
    PETA("Buka seluruh peta", "Tanpa kabut: semua daerah dan lawan terlihat"),
    KEBAL("Kebal", "Orang, kapal, dan bangunanmu tidak bisa terluka atau disihir"),
    TUAH("Tuah selalu siap", "Bisa dilepas berkali-kali, sejak Zaman ${Tuah.ZAMAN.nama}"),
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
    for (b in bangunan) if (b.rusak) { b.nyawa = b.nyawaPenuh; n++ }
    return n
}
