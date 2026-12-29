package id.aon.inti

import kotlin.math.floor
import kotlin.math.roundToInt

/*
 * Ladang, 3 x 3 petak: tanaman yang bisa dimasuki dari sisi mana pun, dan kandang kecil berpagar di
 * baris belakang sampai ke dalam pintunya di sisi +x, supaya hewannya bisa keluar tanpa menginjak
 * tanaman. Teduhan hewannya di sudut belakang.
 */

/** Petak ([dx], [dy]) dari pusat ladang termasuk kandangnya, bukan petak tanaman. */
internal fun petakKandang(dx: Int, dy: Int) = dx in -1..1 && (dy == -1 || dy == 0 && dx == 1)

/** Hewan yang sedang diurus [w] di ladang [b]; null bila ia mengurus tanamannya. */
fun ternakDiurus(w: Warga, b: Bangunan): Ternak? =
    if (petakKandang(floor(w.x).toInt() - b.x, floor(w.y).toInt() - b.y)) b.kawanan?.jenis else null

/** Makanan sekali isi ladang [b] menurut zaman dan kelebihan kerajaannya. */
internal fun Permainan.isiLadang(b: Bangunan) =
    if (b.jenis.ladang) pihak[b.pihak].let { (it.zaman.isiLadang * it.kelebihan.isiLadang).roundToInt() } else 0

/** Naik zaman: ladang yang sudah ada langsung memuat lebih banyak. */
internal fun Permainan.sesuaikanIsi(b: Bangunan) {
    val penuh = isiLadang(b)
    if (b.isiPenuh == penuh) return
    if (!b.kosong) b.isi = maxOf(1, b.isi + penuh - b.isiPenuh)
    b.isiPenuh = penuh
}

/** Kawanan di ladang [b]. Naik zaman mengganti hewannya begitu semuanya ada di dalam; keadaan pintunya tetap. */
internal fun kawananKini(b: Bangunan, ternak: Ternak): Kawanan {
    val lama = b.kawanan
    if (lama != null && (lama.jenis == ternak || !lama.semuaDiDalam)) return lama
    return Kawanan(ternak, b.x * 31 + b.y).also { baru ->
        if (lama != null) baru.teruskanPintu(lama)
        b.kawanan = baru
    }
}

/**
 * Petak kerja [w] di dalam ladang [b]: yang belum dipakai penggarap lain, terdekat dulu. Bila
 * digarap tiga orang atau lebih, satu di antaranya mengurus hewannya. Pintunya dibiarkan lapang.
 */
internal fun Permainan.petakGarapan(w: Warga, b: Bangunan): Int {
    val dipakai = pihak[w.pihak].unit.filter { it !== w && it.ladang === b }.map { o ->
        val t = o.jalur.lastOrNull()
        if (t == null) petak(o) else t.second.toInt() * peta.lebar + t.first.toInt()
    }
    val keKandang = dipakai.size >= 2 && dipakai.none { petakKandang(it % peta.lebar - b.x, it / peta.lebar - b.y) }
    var terbaik = b.y * peta.lebar + b.x
    var nilai = Float.MAX_VALUE
    for (dy in -1..1) for (dx in -1..1) {
        if (dx < 0 && dy < 0) continue // teduhan
        val t = (b.y + dy) * peta.lebar + b.x + dx
        val enggan = dipakai.count { it == t } * 100f + (if (petakKandang(dx, dy) == keKandang) 0f else 30f) + if (dx == 1 && dy == 0) 50f else 0f
        val jarak = hypot(b.x + dx + 0.5f - w.x, b.y + dy + 0.5f - w.y) + enggan
        if (jarak < nilai) { nilai = jarak; terbaik = t }
    }
    return terbaik
}
