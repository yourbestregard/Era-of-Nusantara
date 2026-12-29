package id.aon.inti

/** Nama game dan asal-usulnya, untuk layar awal dan bagian "Tentang" di Pengaturan. */
object Tentang {
    const val NAMA = "Kedatuan"

    /** Nama lengkap dan nama panggilan pemilik, ditulis menurut permintaannya (2026-12-29). */
    const val PEMBUAT = "Az-Har Muhamad Nayif (yourbestregard)"

    /** Repositori game asalnya, dibuka di browser dari bagian "Tentang". */
    const val ASAL = "https://github.com/bhinneka45/Era-of-Nusantara"

    /** Teksnya disetujui pemilik; README dan situs memuat kalimat yang sama. */
    internal val ASAL_USUL = listOf(
        "$NAMA berawal sebagai fork dari Age of Nusantara karya bhinneka45. Dari fondasi itulah game ini tumbuh, dan kami berterima kasih atas karya awalnya."
            en "$NAMA began as a fork of Age of Nusantara by bhinneka45. This game grew from that foundation, and we are grateful for the original work.",
        "Seiring banyaknya ide baru, pengembangannya berjalan pesat dan perlahan menempuh arah yang berbeda. Agar keduanya mudah dibedakan dan bebas berkembang dengan ciri masing-masing, game ini kini memakai nama sendiri."
            en "As new ideas kept coming, development moved quickly and gradually took a different direction. So that the two are easy to tell apart and free to grow in their own way, this game now has a name of its own.",
        "$NAMA dikembangkan secara terpisah oleh $PEMBUAT. Untuk versi aslinya, silakan kunjungi repositori bhinneka45."
            en "$NAMA is developed separately by $PEMBUAT. For the original version, please visit the bhinneka45 repository.",
    )
    val asalUsul get() = ASAL_USUL.map { it.teks }
}
