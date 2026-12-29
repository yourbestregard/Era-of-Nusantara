package id.aon.inti

/** Tanah berbentuk bulat di sekitar satu bangunan: petak yang tengahnya sejauh paling banyak [jari] dari petak (x, y). */
class Bulatan(val x: Int, val y: Int, val jari: Float) {
    internal fun memuat(tx: Int, ty: Int): Boolean {
        val dx = tx - x
        val dy = ty - y
        return dx * dx + dy * dy <= jari * jari
    }
}

/**
 * Kawasan bangun satu kerajaan, untuk digambar: seluruh [inti], ditambah semua [luas] kecuali bagian
 * yang masuk tanah kerajaan [lain].
 */
class Kawasan internal constructor(val inti: Bulatan, val luas: List<Bulatan>, val lain: List<Bulatan>)

/** Petak yang tampak di layar isometrik: [jumlah] = rentang x + y, [selisih] = rentang x - y. */
class Pandangan(val jumlah: IntRange, val selisih: IntRange) {
    fun memuat(x: Int, y: Int) = x + y in jumlah && x - y in selisih
    fun memuat(p: Pandangan) = p.jumlah.first >= jumlah.first && p.jumlah.last <= jumlah.last && p.selisih.first >= selisih.first && p.selisih.last <= selisih.last
}

/**
 * Tempat mendirikan satu jenis bangunan petak demi petak, untuk ditandai selama pemain memilih letak.
 * Kotaknya mulai di ([x], [y]); petak yang bukan tanah untuk bangunan itu atau tidak ditanyakan [LUAR].
 */
class LahanBangun internal constructor(val x: Int, val y: Int, val lebar: Int, val tinggi: Int, private val isi: ByteArray) {
    /** [BISA] = boleh menjadi tengah bangunan, [TIDAK] = tanah kota yang tidak bisa ditempati, atau [LUAR]. */
    fun di(px: Int, py: Int): Byte = if (px - x in 0 until lebar && py - y in 0 until tinggi) isi[(py - y) * lebar + px - x] else LUAR

    /**
     * Semua petak bernilai [nilai] sebagai persegi yang tidak bertumpuk (kiri, atas, kanan, bawah berurutan,
     * dihitung dari sudut [x], [y]), supaya yang digambar sedikit.
     */
    fun persegi(nilai: Byte): FloatArray {
        val hasil = ArrayList<Float>()
        // Deret yang sama persis dengan baris di atasnya diteruskan ke bawah: kuncinya kiri dan kanan, isinya baris awalnya.
        var buka = HashMap<Int, Int>()
        for (py in 0..tinggi) {
            val baris = HashMap<Int, Int>()
            var px = 0
            while (py < tinggi && px < lebar) {
                if (isi[py * lebar + px] != nilai) { px++; continue }
                val mulai = px
                while (px < lebar && isi[py * lebar + px] == nilai) px++
                val kunci = mulai * (lebar + 1) + px
                baris[kunci] = buka.remove(kunci) ?: py
            }
            for ((kunci, atas) in buka) { hasil.add(kunci / (lebar + 1) + 0f); hasil.add(atas + 0f); hasil.add(kunci % (lebar + 1) + 0f); hasil.add(py + 0f) }
            buka = baris
        }
        return hasil.toFloatArray()
    }

    companion object {
        const val LUAR: Byte = 0
        const val TIDAK: Byte = 1
        const val BISA: Byte = 2
        internal val KOSONG = LahanBangun(0, 0, 0, 0, ByteArray(0))
    }
}

/**
 * Aturan tempat mendirikan bangunan. Tanah inti di sekitar pusat kota selalu milik kerajaannya. Tiap
 * bangunan yang sudah jadi menambah tanah di sekelilingnya, jadi kota meluas setapak demi setapak,
 * tetapi tidak bisa masuk ke tanah kerajaan lain yang masih berdiri.
 */
internal class TanahKota(private val pihak: List<Pihak>) {
    /** Pagar dan menara tidak meluaskan kota, supaya tidak bisa dijulurkan ke arah lawan. */
    private fun meluaskan(b: Bangunan) = b.selesai && !b.runtuh && !b.jenis.pertahanan

    /** Pagar dan menara boleh mengelilingi bangunan yang paling tepi, dan dermaga boleh menjorok ke laut. */
    private fun lebih(jenis: JenisBangunan) = if (jenis.longgar) Permainan.LEBIH_PAGAR else 0f

    private fun dekat(b: Bangunan, x: Int, y: Int, jari: Float): Boolean {
        val dx = x - b.x
        val dy = y - b.y
        return dx * dx + dy * dy <= jari * jari
    }

    private fun petakMilik(s: Pihak, x: Int, y: Int, lebih: Float, kecuali: Bangunan? = null) =
        dekat(s.candi, x, y, Permainan.JARI_KAWASAN + lebih) ||
            s.gedung.any { it !== kecuali && meluaskan(it) && dekat(it, x, y, Permainan.JARI_LUAS + lebih) } && !petakLain(s, x, y)

    /** Petak (x, y) termasuk tanah kerajaan selain [s] yang belum kalah. */
    private fun petakLain(s: Pihak, x: Int, y: Int) = pihak.any { o ->
        o !== s && !o.kalah && o.gedung.isNotEmpty() &&
            (dekat(o.candi, x, y, Permainan.JARI_KAWASAN) || o.gedung.any { meluaskan(it) && dekat(it, x, y, Permainan.JARI_LUAS) })
    }

    private inline fun tapak(jenis: JenisBangunan, x: Int, y: Int, syarat: (Int, Int) -> Boolean): Boolean {
        val r = jenis.setengah
        for (ty in y - r..y + r) for (tx in x - r..x + r) if (!syarat(tx, ty)) return false
        return true
    }

    /**
     * Seluruh tapak [jenis] di (x, y) berada di tanah [s]. Yang [JenisBangunan.longgar] boleh sedikit di luarnya.
     * Tanah di sekitar bangunan [kecuali], yang hendak dipindahkan, tidak dihitung.
     */
    fun muat(s: Pihak, jenis: JenisBangunan, x: Int, y: Int, kecuali: Bangunan? = null): Boolean {
        if (s.gedung.isEmpty()) return false
        val lebih = lebih(jenis)
        return tapak(jenis, x, y) { tx, ty -> petakMilik(s, tx, ty, lebih, kecuali) }
    }

    /** null bila [muat]; selain itu alasannya untuk pemain. */
    fun alasan(s: Pihak, jenis: JenisBangunan, x: Int, y: Int, kecuali: Bangunan? = null): String? = when {
        muat(s, jenis, x, y, kecuali) -> null
        !tapak(jenis, x, y) { tx, ty -> !petakLain(s, tx, ty) } -> TANAH_LAIN
        else -> TERLALU_JAUH
    }

    fun bentuk(s: Pihak, jenis: JenisBangunan): Kawasan {
        val lebih = lebih(jenis)
        val inti = Bulatan(s.candi.x, s.candi.y, Permainan.JARI_KAWASAN + lebih)
        // Yang seluruhnya di dalam tanah inti tidak menambah apa-apa.
        val luas = s.gedung.filter { meluaskan(it) && !dekat(it, inti.x, inti.y, Permainan.JARI_KAWASAN - Permainan.JARI_LUAS) }
            .map { Bulatan(it.x, it.y, Permainan.JARI_LUAS + lebih) }
        val lain = ArrayList<Bulatan>()
        fun tambah(b: Bangunan, jari: Float) {
            if (luas.any { dekat(b, it.x, it.y, jari + it.jari + 1f) }) lain.add(Bulatan(b.x, b.y, jari))
        }
        if (luas.isNotEmpty()) for (o in pihak) if (o !== s && !o.kalah && o.gedung.isNotEmpty()) {
            tambah(o.candi, Permainan.JARI_KAWASAN)
            for (b in o.gedung) if (meluaskan(b)) tambah(b, Permainan.JARI_LUAS)
        }
        return Kawasan(inti, luas, lain)
    }

    /**
     * Tanah [s] untuk [jenis] sebagai kotak petak, sama dengan memeriksa [muat] satu per satu tetapi jauh lebih
     * cepat: tiap lingkaran cukup diwarnai sekali. Hanya di dalam ([kiri], [atas]) sampai ([kanan], [bawah]);
     * null bila di sana tidak ada tanahnya.
     */
    fun petakan(s: Pihak, jenis: JenisBangunan, kiri: Int, atas: Int, kanan: Int, bawah: Int, kecuali: Bangunan? = null): Petakan? {
        if (s.gedung.isEmpty()) return null
        val lebih = lebih(jenis)
        val luas = s.gedung.filter { it !== kecuali && meluaskan(it) }
        val jari = Permainan.JARI_LUAS + lebih
        val jariInti = Permainan.JARI_KAWASAN + lebih
        val bulatan = luas.map { Bulatan(it.x, it.y, jari) } + Bulatan(s.candi.x, s.candi.y, jariInti)
        val x0 = maxOf(kiri, bulatan.minOf { it.x - it.jari.toInt() })
        val y0 = maxOf(atas, bulatan.minOf { it.y - it.jari.toInt() })
        val x1 = minOf(kanan, bulatan.maxOf { it.x + it.jari.toInt() })
        val y1 = minOf(bawah, bulatan.maxOf { it.y + it.jari.toInt() })
        if (x1 < x0 || y1 < y0) return null
        val hasil = Petakan(x0, y0, x1 - x0 + 1, y1 - y0 + 1)
        for (b in luas) hasil.bulatan(b.x, b.y, jari, true)
        for (o in pihak) if (o !== s && !o.kalah && o.gedung.isNotEmpty()) {
            hasil.bulatan(o.candi.x, o.candi.y, Permainan.JARI_KAWASAN, false)
            for (b in o.gedung) if (meluaskan(b)) hasil.bulatan(b.x, b.y, Permainan.JARI_LUAS, false)
        }
        // Tanah inti selalu milik kerajaannya, jadi paling akhir.
        hasil.bulatan(s.candi.x, s.candi.y, jariInti, true)
        return hasil
    }

    /** Kotak petak bertanda, mulai di ([x], [y]). */
    class Petakan(val x: Int, val y: Int, val lebar: Int, val tinggi: Int) {
        private val isi = BooleanArray(lebar * tinggi)
        fun di(px: Int, py: Int) = px - x in 0 until lebar && py - y in 0 until tinggi && isi[(py - y) * lebar + px - x]

        fun bulatan(bx: Int, by: Int, jari: Float, nilai: Boolean) {
            val r = jari.toInt()
            for (py in maxOf(y, by - r)..minOf(y + tinggi - 1, by + r)) for (px in maxOf(x, bx - r)..minOf(x + lebar - 1, bx + r)) {
                val dx = px - bx
                val dy = py - by
                if (dx * dx + dy * dy <= jari * jari) isi[(py - y) * lebar + px - x] = nilai
            }
        }
    }

    /** Berubah setiap kali bentuk kawasan mungkin berubah. */
    fun cap(): Int {
        var h = 17
        for (s in pihak) {
            h = h * 31 + if (s.kalah) 1 else 0
            for (b in s.gedung) if (meluaskan(b)) h = (h * 31 + b.id) * 31 + b.y * 1024 + b.x
        }
        return h
    }

    /** Jarak dari pusat kota yang mencakup semua bangunan [s] yang masih berdiri. */
    fun jangkauan(s: Pihak): Float {
        var jauh = Permainan.JARI_KAWASAN + Permainan.LEBIH_PAGAR
        for (b in s.gedung) if (!b.runtuh) jauh = maxOf(jauh, hypot(b.x - s.candi.x + 0f, b.y - s.candi.y + 0f))
        return jauh
    }

    companion object {
        val TERLALU_JAUH get() = dwi("Terlalu jauh dari bangunanmu", "Too far from your buildings")
        val TANAH_LAIN get() = dwi("Ini tanah kerajaan lain", "This land belongs to another kingdom")
    }
}
