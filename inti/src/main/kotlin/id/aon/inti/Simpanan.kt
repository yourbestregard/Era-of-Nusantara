package id.aon.inti

import java.io.EOFException

/** Bentuk berkas simpan game: posisi kamera, siapa yang bermain, dan seluruh keadaan [Permainan]. */
object Simpanan {
    private const val TANDA = 0x414F4E32 // "AON2"
    /** Mendahului [TANDA] bila permainannya di peta buatan: petanya ikut disimpan, supaya tetap bisa dibuka walau sudah dihapus. */
    private const val TANDA_PETA = 0x414F4E50 // "AONP"
    private const val PANJANG_ISI = 1 shl 18

    class Isi internal constructor(
        val kamera: FloatArray, val susunan: Susunan, val waktu: Float, val data: ByteArray,
        /** Permainannya dimulai di peta yang sudah berkampung. */
        val berkampung: Boolean,
    ) {
        /** Peta baru yang sama dengan peta tempat permainan ini dimulai. */
        fun peta() = if (susunan.petaBuatan != null) susunan.buatPeta() else Nusantara.buat(berkampung)
    }

    fun tulis(kamera: FloatArray, p: Permainan): ByteArray {
        val k = PenulisBerkas()
        p.susunan.petaBuatan?.let {
            k.bulat(TANDA_PETA)
            for (t in listOf(it.kode, it.judul, it.pembuat, it.isi)) k.teks(t)
            k.daftar(p.susunan.peserta.map { o -> p.susunan.letak.getValue(o.kerajaan) })
        }
        k.bulat(TANDA)
        k.bulat(Keadaan.VERSI)
        k.bulat(kamera.size)
        for (v in kamera) k.pecahan(v)
        k.bulat(if (p.penonton) -1 else p.susunan.saya)
        k.benar(p.susunan.bantuOtomatis)
        k.daftar(p.susunan.aturan.nyala.map { it.ordinal }.sorted())
        k.bulat(p.banyakPihak)
        for (i in 0 until p.banyakPihak) {
            k.teks(p.kerajaanDari(i).kode)
            k.bulat(p.kendali(i).ordinal)
            k.bulat(p.kesulitan(i).kode)
            // Tim saat mulai; yang sekarang ada di keadaannya.
            k.bulat(p.susunan.peserta[i].tim)
        }
        k.pecahan(p.waktu)
        val data = p.simpan()
        k.bulat(data.size)
        return k.hasil() + data
    }

    /** null bila berkasnya rusak, terpotong, atau dari versi game yang simpanannya berbeda. */
    fun baca(isi: ByteArray): Isi? = try {
        val k = Pembaca(isi)
        var tanda = k.bulat()
        var buatan: PetaBuatan? = null
        var titik = emptyList<Int>()
        if (tanda == TANDA_PETA) {
            buatan = requireNotNull(PetaBuatan.dari(k.teks(), k.teks(), k.teks(), k.teks(PANJANG_ISI)))
            titik = k.daftar()
            tanda = k.bulat()
        }
        if (tanda != TANDA) null
        else {
            val versi = k.bulat()
            require(Keadaan.terbaca(versi))
            val kamera = FloatArray(k.bulat().coerceIn(0, 8)) { k.pecahan() }
            val saya = k.bulat()
            val bantu = k.benar()
            // Permainan yang dimulai sebelum ada pilihannya diteruskan tanpa kabut.
            val aturan = if (versi >= Keadaan.KAMPUNG) Aturan(k.daftar().mapTo(LinkedHashSet()) { Pilihan.values()[it] }) else Aturan.POLOS
            val peserta = List(k.bulat().coerceIn(1, 64)) { i ->
                val kode = k.teks()
                val kendali = Kendali.values()[k.bulat()]
                val tingkat = k.bulat()
                val tim = if (versi >= Keadaan.TIM) k.bulat() else Tim.NETRAL
                Peserta(kode, kendali, Kesulitan.values().first { it.kode == tingkat }, tim, titik.getOrElse(i) { -1 })
            }
            val waktu = k.pecahan()
            val banyak = k.bulat()
            val mulai = k.letak
            if (banyak != isi.size - mulai) null
            else Isi(kamera, Susunan(peserta, saya, bantu, aturan, buatan), waktu, isi.copyOfRange(mulai, isi.size), versi >= Keadaan.KAMPUNG)
        }
    } catch (e: EOFException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    } catch (e: NoSuchElementException) {
        null
    } catch (e: IndexOutOfBoundsException) {
        null
    }
}
