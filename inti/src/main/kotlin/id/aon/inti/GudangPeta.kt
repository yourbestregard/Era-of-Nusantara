package id.aon.inti

import java.io.File
import java.io.IOException

/**
 * Peta buatan yang tersimpan di HP ini: buatan sendiri, dan yang pernah diunduh dari komunitas supaya
 * bisa dimainkan lagi tanpa internet. Satu berkas teks per peta di [folder].
 */
class GudangPeta(private val folder: File) {
    /** Buatan sendiri. [terkirim] = kodenya di server bila sudah dikirim, [diubah] = waktu terakhir disimpan. */
    class Milik(val peta: PetaBuatan, val terkirim: String?, val diubah: Long)

    private val sendiri = File(folder, "buatanku")
    private val unduhan = File(folder, "unduhan")

    /** Buatan sendiri, yang terakhir diubah lebih dulu. */
    fun milik(): List<Milik> = isi(sendiri).mapNotNull { f -> baca(f)?.let { (p, kode) -> Milik(p, kode, f.lastModified()) } }.sortedByDescending { it.diubah }

    fun milik(kode: String): Milik? = berkas(sendiri, kode).let { f -> baca(f)?.let { (p, terkirim) -> Milik(p, terkirim, f.lastModified()) } }

    /** Simpan buatan sendiri, menimpa yang berkode sama. [PetaBuatan.LOKAL] saja berarti baru. Mengembalikan peta dengan kodenya. */
    fun simpan(peta: PetaBuatan, terkirim: String? = null): PetaBuatan {
        val kode = if (peta.lokal && peta.kode.length > PetaBuatan.LOKAL.length) peta.kode else kodeBaru()
        return peta.dengan(kode = kode).also { tulis(berkas(sendiri, kode), it, terkirim) }
    }

    fun hapus(kode: String) {
        berkas(sendiri, kode).delete()
        berkas(unduhan, kode).delete()
    }

    /** Ingat peta yang baru diunduh; yang paling lama tidak dipakai dibuang bila sudah terlalu banyak. */
    fun ingat(peta: PetaBuatan) {
        tulis(berkas(unduhan, peta.kode), peta, null)
        isi(unduhan).sortedByDescending { it.lastModified() }.drop(UNDUHAN_MAKS).forEach { it.delete() }
    }

    /** Yang pernah diunduh, yang terakhir dipakai lebih dulu. */
    fun unduhan(): List<PetaBuatan> = isi(unduhan).sortedByDescending { it.lastModified() }.mapNotNull { baca(it)?.first }

    /** Peta bawaan, buatan sendiri, atau unduhan berkode [kode]; null bila tidak ada di HP ini. */
    fun cari(kode: String): PetaBuatan? = when {
        kode.startsWith(PetaBuatan.BAWAAN) -> PetaBawaan.dari(kode)
        kode.startsWith(PetaBuatan.LOKAL) -> baca(berkas(sendiri, kode))?.first
        else -> berkas(unduhan, kode).let { f -> baca(f)?.first?.also { f.setLastModified(System.currentTimeMillis()) } }
    }

    /** Pekerjaan editor yang belum disimpan, supaya tidak hilang bila gamenya ditutup sistem. */
    var draf: PetaBuatan?
        get() = baca(File(folder, "draf$AKHIRAN"))?.first
        set(p) { File(folder, "draf$AKHIRAN").let { if (p == null) it.delete() else tulis(it, p, null) } }

    private fun kodeBaru(): String {
        var n = System.currentTimeMillis()
        while (berkas(sendiri, PetaBuatan.LOKAL + n.toString(36)).exists()) n++
        return PetaBuatan.LOKAL + n.toString(36)
    }

    private fun isi(f: File) = f.listFiles { x -> x.name.endsWith(AKHIRAN) }?.toList().orEmpty()

    /** Kode dari luar tidak boleh menunjuk ke folder lain. */
    private fun berkas(f: File, kode: String) = File(f, kode.filter { it.isLetterOrDigit() || it == '-' } + AKHIRAN)

    private fun tulis(f: File, p: PetaBuatan, terkirim: String?) {
        f.parentFile!!.mkdirs()
        // Ditulis ke samping dulu: yang lama tetap utuh bila HP mati di tengah jalan.
        val baru = File(f.path + ".baru")
        baru.writeText(listOf(p.kode, p.judul, p.pembuat, terkirim.orEmpty(), p.isi).joinToString("\n"))
        if (!baru.renameTo(f)) throw IOException("tidak bisa menyimpan ${f.name}")
    }

    private fun baca(f: File): Pair<PetaBuatan, String?>? = try {
        val baris = f.readText().split('\n')
        if (baris.size != 5) null else PetaBuatan.dari(baris[0], baris[1], baris[2], baris[4])?.let { it to baris[3].ifEmpty { null } }
    } catch (e: IOException) {
        null
    }

    private companion object {
        const val AKHIRAN = ".peta"
        const val UNDUHAN_MAKS = 100
    }
}
