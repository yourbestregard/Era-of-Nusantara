package id.aon.inti.jaringan

import id.aon.inti.Dwi
import id.aon.inti.PetaBuatan
import id.aon.inti.StandarPeta
import java.io.IOException
import id.aon.inti.dwi
import id.aon.inti.en

/**
 * Peta komunitas di server: dilihat, diunduh, dikirim, dan dihapus tanpa campur tangan siapa pun. Tiap
 * permintaan memakai sambungannya sendiri, jadi tidak mengganggu room yang sedang diikuti. Semuanya
 * menunggu jaringan, jadi panggil di utas latar.
 *
 * [kunci] = tanda pengenal rahasia HP ini, untuk mengenali peta miliknya.
 */
class LayananPeta(
    private val kunci: String,
    private val alamat: AlamatServer = AlamatServer.RESMI,
    private val buka: (AlamatServer) -> Saluran = SoketWeb::buka,
) {
    /** [message] sudah berupa kalimat untuk pemain. */
    class Gagal(pesan: String) : Exception(pesan)

    enum class Urut(val kode: String, nama: Dwi) {
        BARU("baru", "Terbaru" en "Newest"),
        RAMAI("ramai", "Paling sering dimainkan" en "Most played");

        val nama by nama
    }

    /** Sebagian daftar peta; [jumlah] = banyaknya semua yang cocok. */
    class Halaman(val isi: List<RingkasPeta>, val jumlah: Int)

    fun daftar(urut: Urut = Urut.BARU, cari: String = "", lewati: Int = 0, milik: Boolean = false): Halaman {
        val p = tanya("peta_daftar", "peta_daftar", "urut" to urut.kode, "cari" to cari, "lewati" to lewati, "milik" to milik, "kunci" to kunci)
        return Halaman(p.objek("isi").map(Pesan::peta), p.angka("jumlah"))
    }

    fun ambil(kode: String): PetaBuatan {
        val p = tanya("peta_ambil", "peta_isi", "kode" to kode)
        // Isinya buatan orang lain: diperiksa lagi walau server sudah memeriksanya.
        return PetaBuatan.dari(kode, p.teks("judul"), p.teks("pembuat"), p.teks("isi"))?.takeIf(StandarPeta::lulus)
            ?: throw Gagal(dwi("Peta ini tidak cocok dengan versi game ini. Perbarui game kamu", "This map does not fit this version of the game. Please update your game"))
    }

    /** Unduh beberapa peta lewat satu sambungan, mis. untuk gambar kecil di daftarnya. Yang bermasalah dilewati. */
    fun ambilSemua(kode: List<String>, tiap: (PetaBuatan) -> Unit) = tersambung { s ->
        for (k in kode) try {
            val p = tanya(s, "peta_ambil", "peta_isi", "kode" to k)
            PetaBuatan.dari(k, p.teks("judul"), p.teks("pembuat"), p.teks("isi"))?.takeIf(StandarPeta::lulus)?.let(tiap)
        } catch (_: Gagal) { }
    }

    /** Kirim [peta]; [ganti] = kode peta milik sendiri yang digantikannya. Mengembalikan peta dengan kode dari server. */
    fun kirim(peta: PetaBuatan, ganti: String?): PetaBuatan {
        if (peta.isi.length > PetaBuatan.KIRIMAN_MAKS) throw Gagal(dwi("Petanya terlalu rumit untuk dikirim. Kurangi petak yang berselang-seling", "The map is too complex to send. Reduce the tiles that keep alternating"))
        val p = tanya("peta_kirim", "peta_terkirim", "kunci" to kunci, "judul" to peta.judul, "pembuat" to peta.pembuat, "isi" to peta.isi, "ganti" to ganti)
        return peta.dengan(p.teks("kode"), p.teks("judul"), p.teks("pembuat"))
    }

    fun hapus(kode: String) { tanya("peta_hapus", "peta_terhapus", "kunci" to kunci, "kode" to kode) }

    private fun tanya(jenis: String, jawaban: String, vararg isi: Pair<String, Any?>) = tersambung { tanya(it, jenis, jawaban, *isi) }

    private fun tanya(s: Saluran, jenis: String, jawaban: String, vararg isi: Pair<String, Any?>): Map<*, *> {
        s.kirim(Json.tulis(mapOf("t" to jenis) + isi))
        while (true) {
            val p = Json.baca(s.baca() as? String ?: throw IOException("ditutup")) as? Map<*, *> ?: continue
            when (p.teks("t")) {
                jawaban -> return p
                // Server yang belum mengenal peta menyuruh berkenalan dulu.
                "galat" -> throw Gagal(p.teks("pesan").takeIf { it != "Belum berkenalan" }?.let(PesanServer::terjemah) ?: dwi("Server belum diperbarui untuk peta komunitas", "The server has not been updated for community maps"))
            }
        }
    }

    private fun <T> tersambung(aksi: (Saluran) -> T): T {
        try {
            val s = buka(alamat)
            try { return aksi(s) } finally { s.tutup() }
        } catch (e: IOException) {
            throw Gagal(dwi("Server tidak bisa dihubungi. Periksa sambungan internetmu", "The server cannot be reached. Check your internet connection"))
        } catch (e: Json.Rusak) {
            throw Gagal(dwi("Jawaban server tidak dimengerti", "The server's answer was not understood"))
        }
    }
}
