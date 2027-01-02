package id.aon.inti.jaringan

import id.aon.inti.Bangunan
import id.aon.inti.Ilmu
import id.aon.inti.JenisBangunan
import id.aon.inti.JenisUnit
import id.aon.inti.Kampung
import id.aon.inti.Latihan
import id.aon.inti.Permainan
import id.aon.inti.Sumber
import id.aon.inti.Warga
import id.aon.inti.alasanTidakBisaBeli
import id.aon.inti.alasanTidakBisaDamai
import id.aon.inti.alasanTidakBisaJual
import id.aon.inti.alasanTidakBisaMusuh
import id.aon.inti.alasanTidakBisaPindah
import id.aon.inti.alasanTidakBisaTuah
import id.aon.inti.alasanTidakBisaUpeti
import id.aon.inti.bermusuhan
import id.aon.inti.bisaBerdagang
import id.aon.inti.bisaMembebaskan
import id.aon.inti.bisaPadamkanObor
import id.aon.inti.butuhPekerja
import id.aon.inti.calonPekerja
import id.aon.inti.puingDekat
import id.aon.inti.tampak
import id.aon.inti.tawaranDamai

/**
 * Semua yang bisa disuruh pemain dari layar, untuk unit yang sedang dipilihnya. Saat bermain
 * sendiri perintahnya langsung dijalankan. Saat bermain bersama ([kirim] diisi) perintahnya dikirim
 * ke server dan baru terjadi pada giliran yang sama di semua HP, sehingga jumlah yang dikembalikan
 * hanya perkiraan. Penonton tidak bisa menyuruh siapa pun.
 */
class Penyuruh(private val p: Permainan, private val kirim: ((String) -> Unit)? = null) {
    private val terpilih get() = p.warga.filter { it.terpilih }
    private val wargaTerpilih get() = terpilih.filter { !it.prajurit }

    private fun suruh(jenis: Perintah.Jenis, regu: List<Warga>, vararg angka: Int, perkiraan: Int = regu.size): Int {
        if (p.penonton || p.hasil != null || p.kalah(p.sudut) || jenis.perluUnit && regu.isEmpty()) return 0
        val isi = Perintah(jenis, regu.map { it.id }, *angka)
        if (kirim == null) return isi.jalankan(p, p.sudut)
        kirim.invoke(isi.tulis())
        return perkiraan
    }

    private fun suruh(jenis: Perintah.Jenis, vararg angka: Int) = suruh(jenis, emptyList(), *angka, perkiraan = 1) > 0

    private fun milikku(b: Bangunan) = b.pihak == p.sudut && !b.runtuh

    fun jalan(x: Int, y: Int) = suruh(Perintah.Jenis.JALAN, terpilih, x, y)
    /** Yang tidak bersenjata, atau kapal yang tidak bisa mencapai sasarannya, tidak ikut. */
    fun serang(w: Warga) = if (!p.bermusuhan(w.pihak, p.sudut) || w.tidur || !p.tampak(w)) 0
    // Yang menyamar belum dikenali siapa pun: pasukannya mendatanginya dulu.
    else {
        val regu = terpilih.filter { if (w.tersamar(p.sudut)) it.tempur && !it.jenis.laut else p.bisaDisuruh(it, w) }
        // Yang bisa dibebaskan tabib jangan dilukai pasukannya sendiri.
        val pembebas = regu.filter { p.bisaMembebaskan(it, w) }
        val tabib = if (regu.any { it.tempur }) terpilih.filter { it.jenis == JenisUnit.TABIB && it !in regu } else emptyList()
        if (pembebas.isNotEmpty()) suruh(Perintah.Jenis.SERANG_UNIT, pembebas, w.id)
        else if (regu.isEmpty()) 0 else suruh(Perintah.Jenis.SERANG_UNIT, regu + tabib, w.id, perkiraan = regu.size)
    }
    /** Pasukan terpilih memadamkan obornya, atau menyalakannya lagi bila semuanya sudah padam. Mengembalikan banyaknya. */
    fun obor(padam: Boolean) = if (!p.bisaPadamkanObor) 0
    else suruh(Perintah.Jenis.OBOR, terpilih.filter { it.tempur && it.jenis != JenisUnit.ANJING && it.padam != padam }, if (padam) 1 else 0)
    /** Telik sandi menyusup ke dalamnya; anjing, dukun, dan tabib hanya ikut bila ada yang menyerang. */
    fun serang(b: Bangunan): Int {
        if (!p.bermusuhan(b.pihak, p.sudut) || b.runtuh) return 0
        val regu = terpilih.filter { p.bisaDisuruh(it, b) }
        val pengiring = if (regu.any { it.tempur }) terpilih.filter { it.jenis == JenisUnit.ANJING || it.jenis == JenisUnit.DUKUN || it.jenis == JenisUnit.TABIB } else emptyList()
        return if (regu.isEmpty()) 0 else suruh(Perintah.Jenis.SERANG_GEDUNG, regu + pengiring, b.id, perkiraan = regu.size)
    }
    fun kumpulkan(x: Int, y: Int) = when {
        p.peta.ikanDi(x, y) -> suruh(Perintah.Jenis.KUMPULKAN, terpilih.filter { it.jenis == JenisUnit.PERAHU }, x, y)
        p.peta.sumberDi(x, y) == null -> 0
        else -> suruh(Perintah.Jenis.KUMPULKAN, wargaTerpilih, x, y)
    }
    /** Tunggul, bekas semak, atau puing. */
    fun bersihkan(x: Int, y: Int) = if (p.peta.tunasDi(x, y) == null && p.puingDekat(x, y) == null) 0 else suruh(Perintah.Jenis.BERSIHKAN, wargaTerpilih, x, y)
    fun garap(b: Bangunan) =
        if (!milikku(b) || !b.selesai || b.jenis.panen <= 0f) 0 else suruh(Perintah.Jenis.GARAP, wargaTerpilih, b.id)

    fun lanjutkanBangun(b: Bangunan) =
        if (!milikku(b) || b.selesai && !b.rusak) 0 else suruh(Perintah.Jenis.LANJUTKAN, wargaTerpilih, b.id)

    fun bangun(jenis: JenisBangunan, x: Int, y: Int) =
        p.alasanTidakBisaBangun(jenis) == null && p.bisaBangun(jenis, x, y) &&
            suruh(Perintah.Jenis.BANGUN, wargaTerpilih, jenis.ordinal, x, y) > 0

    /** Pagar atau benteng dari titik ke titik. Alasannya bila tidak bisa: [Permainan.alasanTidakBisaPagar]. */
    fun pagar(jenis: JenisBangunan, x0: Int, y0: Int, x1: Int, y1: Int) =
        p.alasanTidakBisaPagar(p.rencanaPagar(jenis, x0, y0, x1, y1)) == null &&
            suruh(Perintah.Jenis.PAGAR, wargaTerpilih, jenis.ordinal, x0, y0, x1, y1) > 0

    /** Naik ke menara [b], atau datu berlindung di bangunan pusatnya. */
    fun isiMenara(b: Bangunan): Int {
        val pusat = b.jenis == JenisBangunan.CANDI
        if (!milikku(b) || !pusat && b.jenis != JenisBangunan.MENARA || !b.selesai) return 0
        val regu = terpilih.filter { it.jenis.muatMenara && (!pusat || it.jenis == JenisUnit.DATU) }
        val muat = maxOf(0, b.jenis.tampung - b.penghuni)
        return if (muat == 0) 0 else suruh(Perintah.Jenis.ISI_MENARA, regu, b.id, perkiraan = minOf(regu.size, muat))
    }

    /** Yang darat dari unit terpilih naik ke [kapal]; keduanya bertemu di pantai terdekat. */
    fun naikKapal(kapal: Warga): Int {
        if (kapal.pihak != p.sudut || kapal.jenis.muat == 0) return 0
        val regu = terpilih.filter { !it.jenis.laut }
        return if (kapal.isiKapal >= kapal.jenis.muat) 0 else suruh(Perintah.Jenis.NAIK_KAPAL, regu, kapal.id)
    }

    fun turunkanPenumpang() = suruh(Perintah.Jenis.TURUN_KAPAL, terpilih.filter { it.penumpang.isNotEmpty() })

    fun kosongkanMenara(b: Bangunan) = milikku(b) && suruh(Perintah.Jenis.KOSONGKAN_MENARA, b.id)
    fun gerbang(b: Bangunan) = p.alasanTidakBisaGerbang(b) == null && suruh(Perintah.Jenis.GERBANG, b.id)
    fun bongkar(b: Bangunan) = milikku(b) && b.jenis != JenisBangunan.CANDI && suruh(Perintah.Jenis.BONGKAR, b.id)
    /** Alasannya bila tidak bisa: [alasanTidakBisaPindah], atau letaknya tidak sah. */
    fun pindah(b: Bangunan, x: Int, y: Int) = milikku(b) && p.alasanTidakBisaPindah(b) == null &&
        p.bisaBangun(b.jenis, x, y, kecuali = b) && suruh(Perintah.Jenis.PINDAH, b.id, x, y)
    /** Kirim satu warga lagi ke [b]: yang menganggur, atau yang sudah bertugas di tempat lain. */
    fun tempatkan(b: Bangunan, menganggur: Boolean) = milikku(b) && p.butuhPekerja(b) &&
        p.calonPekerja(b, menganggur).isNotEmpty() && suruh(Perintah.Jenis.TEMPATKAN, b.id, if (menganggur) 1 else 0)
    fun jual(jenis: Sumber) = p.alasanTidakBisaJual(jenis) == null && suruh(Perintah.Jenis.JUAL, jenis.ordinal)
    fun beli(jenis: Sumber) = p.alasanTidakBisaBeli(jenis) == null && suruh(Perintah.Jenis.BELI, jenis.ordinal)
    fun upeti(k: Kampung) = p.alasanTidakBisaUpeti(k) == null && suruh(Perintah.Jenis.UPETI, k.nomor)
    /** Pedagang terpilih berdagang ke [k]; null = kampung sahabat yang paling cocok. */
    fun berdagang(k: Kampung?): Int {
        val regu = terpilih.filter { it.jenis.dagang && (k == null || p.bisaBerdagang(it, k)) }
        return if (k != null && k.pemegang != p.sudut) 0 else suruh(Perintah.Jenis.NIAGA, regu, k?.nomor ?: -1)
    }
    fun pintu(b: Bangunan) = milikku(b) && b.kawanan != null && suruh(Perintah.Jenis.PINTU, b.id)
    fun latih(b: Bangunan, l: Latihan) =
        milikku(b) && p.alasanTidakBisaLatih(b, l) == null && suruh(Perintah.Jenis.LATIH, b.id, l.ordinal)

    /** Petak bangunan itu sendiri = hapus titik kumpulnya. */
    fun titikKumpul(b: Bangunan, x: Int, y: Int) =
        milikku(b) && b.bisaKumpul && suruh(Perintah.Jenis.TITIK_KUMPUL, b.id, x, y)

    fun naikZaman() = p.alasanTidakBisaNaik() == null && suruh(Perintah.Jenis.NAIK_ZAMAN)
    fun tempa(i: Ilmu) = p.alasanTidakBisaTempa(i) == null && suruh(Perintah.Jenis.TEMPA, i.ordinal)
    fun tuah(x: Int, y: Int) = p.alasanTidakBisaTuah() == null && p.alasanTidakBisaTuah(x, y) == null && suruh(Perintah.Jenis.TUAH, x, y)
    /** Tawarkan damai kepada kerajaan [nomor], atau setujui tawarannya. */
    fun damai(nomor: Int) = p.alasanTidakBisaDamai(nomor) == null && suruh(Perintah.Jenis.DAMAI, nomor)
    fun jawabDamai(nomor: Int, terima: Boolean) = p.tawaranDamai(nomor, p.sudut) > 0f && suruh(Perintah.Jenis.JAWAB_DAMAI, nomor, if (terima) 1 else 0)
    fun musuhi(nomor: Int) = p.alasanTidakBisaMusuh(nomor) == null && suruh(Perintah.Jenis.MUSUH, nomor)
    /** Pilihan di Pengaturan, hanya untuk warga pemain ini. */
    fun cariKerja(nyala: Boolean) = suruh(Perintah.Jenis.CARI_KERJA, if (nyala) 1 else 0)
    fun kentongan() = suruh(Perintah.Jenis.KENTONGAN, if (p.berlindung) 0 else 1)

    /** Kerajaan pemain menyerah: runtuh dan kalah. */
    fun menyerah() = suruh(Perintah.Jenis.MENYERAH)
}
