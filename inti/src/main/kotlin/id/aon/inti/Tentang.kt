package id.aon.inti

/** Nama game dan asal-usulnya, untuk layar awal dan bagian "Tentang" di Pengaturan. */
object Tentang {
    const val NAMA = "Kedatuan"

    /** Repositori game asalnya, dibuka di browser dari bagian "Tentang". */
    const val ASAL = "https://github.com/bhinneka45/Era-of-Nusantara"

    /** Teksnya disetujui pemilik; README dan situs memuat kalimat yang sama. */
    val asalUsul = listOf(
        "$NAMA berawal sebagai fork dari Age of Nusantara karya bhinneka45. Dari fondasi itulah game ini tumbuh, dan kami berterima kasih atas karya awalnya.",
        "Seiring banyaknya ide baru, pengembangannya berjalan pesat dan perlahan menempuh arah yang berbeda. Agar keduanya mudah dibedakan dan bebas berkembang dengan ciri masing-masing, game ini kini memakai nama sendiri.",
        "$NAMA dikembangkan secara terpisah oleh Az-Har. Untuk versi aslinya, silakan kunjungi repositori bhinneka45.",
    )
}
