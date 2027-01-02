package id.aon.inti.jaringan

import id.aon.inti.JenisBangunan
import id.aon.inti.Ilmu
import id.aon.inti.Kendali
import id.aon.inti.Kesulitan
import id.aon.inti.Latihan
import id.aon.inti.Peta
import id.aon.inti.PetaBuatan
import id.aon.inti.Permainan
import id.aon.inti.Peserta
import id.aon.inti.Sumber
import id.aon.inti.Susunan
import id.aon.inti.Tim
import id.aon.inti.beli
import id.aon.inti.bermusuhan
import id.aon.inti.jual
import id.aon.inti.kampung
import id.aon.inti.kirimUpeti
import id.aon.inti.padamkan
import id.aon.inti.suruhNiaga
import id.aon.inti.suruhPindah
import id.aon.inti.tempatkan
import java.io.EOFException

/** [Dunia] di atas [Permainan] yang sesungguhnya. Layar hanya membaca [permainan] dan menyuruh lewat [Penyuruh]. */
class DuniaPermainan(val permainan: Permainan) : Dunia {
    override fun langkah() = permainan.perbarui(MainBersama.DETIK_LANGKAH)

    override fun perintah(pihak: Int, isi: String) {
        Perintah.baca(isi)?.jalankan(permainan, pihak)
    }

    override fun kendali(pihak: Int, bot: Boolean) {
        if (pihak !in 0 until permainan.banyakPihak || permainan.kalah(pihak)) return
        permainan.ubahKendali(pihak, if (bot) Kendali.KOMPUTER else Kendali.MANUSIA)
    }

    override fun cap() = permainan.cap().toULong().toString(16)
    override fun potret() = permainan.simpan()
    override val pemenang get() = permainan.hasil

    companion object {
        /**
         * Seperti [buat] di bawah, dengan peta yang disebut [m]. [cariPeta] mengambil isi peta buatan menurut
         * kodenya; null bila tidak bisa didapat, jadi permainannya tidak bisa dimuat.
         */
        fun buat(m: Pesan.Mulai, potret: ByteArray?, cariPeta: (String) -> PetaBuatan?): DuniaPermainan? {
            val buatan = m.peta?.let { cariPeta(it.kode) ?: return null }
            if (buatan != null && m.peserta.size > buatan.titik.size) return null
            return buat(m, potret, susunan(m, buatan).buatPeta(), buatan)
        }

        /** [buatan] = isi peta yang disebut [m], bila bukan Nusantara. */
        fun susunan(m: Pesan.Mulai, buatan: PetaBuatan? = null) = Susunan(
            m.peserta.map { o ->
                Peserta(o.kerajaan, if (o.bot) Kendali.KOMPUTER else Kendali.MANUSIA, tingkat(o.tingkat), m.tim[o.kerajaan] ?: Tim.NETRAL, o.titik)
            },
            m.saya,
            aturan = m.aturan, petaBuatan = buatan,
        )

        private fun tingkat(kode: Int) = Kesulitan.values().firstOrNull { it.kode == kode } ?: Kesulitan.SEDANG

        /**
         * Permainan baru di [peta] yang baru dibuat, atau lanjutan dari [potret] HP lain. Lama
         * dihitung, jadi jangan di utas layar. null bila potretnya rusak atau tidak cocok.
         */
        fun buat(m: Pesan.Mulai, potret: ByteArray?, peta: Peta, buatan: PetaBuatan? = null): DuniaPermainan? {
            val p = Permainan(peta, susunan(m, buatan))
            if (potret == null) return DuniaPermainan(p)
            // Isinya datang dari HP lain: yang rusak tidak boleh menutup game ini.
            val pulih = try {
                p.pulihkan(potret)
            } catch (e: EOFException) {
                false
            } catch (e: RuntimeException) {
                false
            }
            if (!pulih) return null
            // Pilihan dan regu di potret milik pemain lain.
            for (i in 0 until p.banyakPihak) for (w in p.warga(i)) { w.terpilih = false; w.regu = 0 }
            return DuniaPermainan(p)
        }
    }

    /** Sesudah dimuat ulang, pilihan dan regu pemain di HP ini diteruskan dari permainannya yang [lama]. */
    fun teruskanPilihan(lama: Permainan) {
        if (permainan.penonton || lama.susunan.saya != permainan.susunan.saya) return
        val dulu = lama.warga(lama.susunan.saya).associateBy { it.id }
        for (w in permainan.warga(permainan.susunan.saya)) dulu[w.id]?.let { w.terpilih = it.terpilih; w.regu = it.regu }
    }
}

/**
 * Jalankan perintah ini atas nama pihak [nomor]; mengembalikan banyaknya yang berangkat (0 = tidak
 * jadi). Perintah bisa datang terlambat atau dari HP orang lain, jadi semuanya diperiksa lagi di
 * sini, dan hasilnya harus sama di setiap HP.
 */
internal fun Perintah.jalankan(p: Permainan, nomor: Int): Int {
    val s = p.pihak.getOrNull(nomor) ?: return 0
    if (p.hasil != null || s.kalah) return 0
    val ikut = unit.toHashSet()
    val regu = if (ikut.isEmpty()) emptyList() else s.unit.filter { it.id in ikut && !it.pegawai && it.nyawa > 0 && it.diKapal == null }
    if (jenis.perluUnit && regu.isEmpty()) return 0
    val warga = regu.any { !it.prajurit }

    fun diPeta(i: Int) = angka[i] in 0 until p.peta.lebar && angka[i + 1] in 0 until p.peta.tinggi
    fun milik() = p.bangunanBerId(nomor, angka[0])?.takeIf { !it.runtuh }
    fun jenisBangunan() = JenisBangunan.values().getOrNull(angka[0])
    fun Boolean.angka() = if (this) 1 else 0

    return when (jenis) {
        Perintah.Jenis.JALAN -> if (diPeta(0)) p.berangkatkan(regu, angka[0], angka[1]) else 0
        Perintah.Jenis.SERANG_UNIT -> {
            val lawan = p.pihak.firstNotNullOfOrNull { l -> if (!p.bermusuhan(l.nomor, nomor)) null else p.wargaBerId(l.nomor, angka[0]) } ?: p.rimba.berId(angka[0])
            if (lawan == null || lawan.tidur || lawan.nyawa <= 0 || lawan.tersembunyi(nomor)) 0 else p.suruhSerang(regu, lawan, null)
        }
        Perintah.Jenis.SERANG_GEDUNG -> {
            val lawan = p.pihak.firstNotNullOfOrNull { l -> if (!p.bermusuhan(l.nomor, nomor)) null else p.bangunanBerId(l.nomor, angka[0]) }
            if (lawan == null || lawan.runtuh) 0 else p.suruhSerang(regu, null, lawan)
        }
        Perintah.Jenis.KUMPULKAN -> if (diPeta(0)) p.suruhKumpul(regu, angka[0], angka[1]) else 0
        Perintah.Jenis.BERSIHKAN -> if (diPeta(0)) p.suruhBersihkan(regu, angka[0], angka[1]) else 0
        Perintah.Jenis.GARAP -> milik()?.let { p.suruhGarap(regu, it) } ?: 0
        Perintah.Jenis.BANGUN -> {
            val j = jenisBangunan()
            if (j == null || !warga || !diPeta(1)) 0 else (p.suruhBangun(s, j, angka[1], angka[2], regu) != null).angka()
        }
        Perintah.Jenis.LANJUTKAN -> milik()?.let { p.suruhLanjutkan(regu, it) } ?: 0
        Perintah.Jenis.PAGAR -> {
            val j = jenisBangunan()
            if (j == null || !warga || !diPeta(1) || !diPeta(3)) 0
            else p.suruhPagar(s, j, angka[1], angka[2], angka[3], angka[4], regu).angka()
        }
        Perintah.Jenis.ISI_MENARA -> milik()?.let { p.suruhIsi(regu, it) } ?: 0
        Perintah.Jenis.KOSONGKAN_MENARA -> milik()?.takeIf { it.jenis == JenisBangunan.MENARA || it.jenis == JenisBangunan.CANDI }?.let { p.kosongkanMenara(it); 1 } ?: 0
        Perintah.Jenis.GERBANG -> milik()?.let { (p.suruhGerbang(s, it) != null).angka() } ?: 0
        Perintah.Jenis.BONGKAR -> milik()?.let { p.suruhBongkar(s, it).angka() } ?: 0
        Perintah.Jenis.PINTU -> milik()?.let { p.suruhPintu(it).angka() } ?: 0
        Perintah.Jenis.LATIH -> {
            val l = Latihan.values().getOrNull(angka[1])
            if (l == null) 0 else milik()?.let { p.latih(it, l).angka() } ?: 0
        }
        Perintah.Jenis.TITIK_KUMPUL -> milik()?.let { p.aturKumpul(it, angka[1], angka[2]).angka() } ?: 0
        Perintah.Jenis.NAIK_ZAMAN -> p.naikZaman(s).angka()
        Perintah.Jenis.TEMPA -> Ilmu.values().getOrNull(angka[0])?.let { p.tempa(s, it).angka() } ?: 0
        Perintah.Jenis.KENTONGAN -> {
            val nyala = angka[0] != 0
            if (s.berlindung == nyala) 0 else { p.kentongan(s, nyala); 1 }
        }
        Perintah.Jenis.NAIK_KAPAL -> p.wargaBerId(nomor, angka[0])?.let { p.pelayaran.naik(regu, it) } ?: 0
        Perintah.Jenis.TURUN_KAPAL -> p.suruhTurun(regu)
        Perintah.Jenis.PINDAH -> if (!diPeta(1)) 0 else milik()?.let { p.suruhPindah(s, it, angka[1], angka[2]).angka() } ?: 0
        Perintah.Jenis.TEMPATKAN -> milik()?.let { p.tempatkan(it, angka[1] != 0).angka() } ?: 0
        Perintah.Jenis.JUAL -> Sumber.values().getOrNull(angka[0])?.let { p.jual(s, it).angka() } ?: 0
        Perintah.Jenis.BELI -> Sumber.values().getOrNull(angka[0])?.let { p.beli(s, it).angka() } ?: 0
        Perintah.Jenis.UPETI -> p.kampung.getOrNull(angka[0])?.let { p.kirimUpeti(s, it).angka() } ?: 0
        Perintah.Jenis.NIAGA -> if (angka[0] < 0) p.suruhNiaga(regu, null) else p.kampung.getOrNull(angka[0])?.let { p.suruhNiaga(regu, it) } ?: 0
        Perintah.Jenis.OBOR -> p.padamkan(regu, angka[0] != 0)
        Perintah.Jenis.TUAH -> p.kesaktian.lepaskan(s, angka[0], angka[1]).angka()
        Perintah.Jenis.DAMAI -> p.hubungan.ajukan(nomor, angka[0]).angka()
        Perintah.Jenis.JAWAB_DAMAI -> if (angka[0] !in 0 until p.banyakPihak) 0 else p.hubungan.jawab(nomor, angka[0], angka[1] != 0).angka()
        Perintah.Jenis.MUSUH -> p.hubungan.musuhi(nomor, angka[0]).angka()
        Perintah.Jenis.CARI_KERJA -> { s.cariKerja = angka[0] != 0; 1 }
        Perintah.Jenis.MENYERAH -> { p.menyerah(nomor); 1 }
    }
}
