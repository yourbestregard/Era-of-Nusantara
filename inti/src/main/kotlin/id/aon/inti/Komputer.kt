package id.aon.inti

import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Tingkat kesulitan lawan komputer. [kode] ikut tersimpan dan dikirim antar HP.
 * [seranganPertama] = detik permainan sebelum gelombang pertama boleh berangkat.
 */
enum class Kesulitan(
    val kode: Int,
    nama: Dwi,
    val seranganPertama: Float,
    val gelombangPertama: Int,
    val gelombangTerbesar: Int,
    val warga: Int,
    val kebun: Int,
    val barak: Int,
    /** Sawah tambahan yang dibangun dari kelebihan kayu. */
    val sawah: Int,
    /** Detik antara dua keputusan komputer. */
    val jedaPikir: Float,
    val saatKedatuan: Float,
    val saatKemaharajaan: Float,
    /** Tambahan besar gelombang sesudah tiap serangan. */
    val tambahGelombang: Int = 2,
    /** Menarik pasukan untuk membela kotanya saat diserang. */
    val membela: Boolean = false,
    /** Menyesuaikan jumlah pasukan dan barak dengan pasukan lawannya. */
    val imbangi: Boolean = false,
    /** Penyerbu langsung menuju candi, menyerang saat lawannya lengah, mundur saat kalah jumlah. */
    val cerdik: Boolean = false,
    /** Menara jaga yang dibangun sesudah gelombang pertama. */
    val menara: Int = 0,
    /** Perahu nelayan, dan kapal perang yang mengawal penyeberangan. */
    val perahu: Int = 0,
    val kapalPerang: Int = 0,
    /** Kampung yang ingin dirangkulnya, dan pedagang yang dilatihnya. */
    val kampung: Int = 1,
    val pedagang: Int = 1,
    /** Kelipatan waktu serangan pertama ketika kotanya mulai dipagari; 0 = tidak pernah. */
    val pagar: Float = 0f,
    /** Anjing penjaga, dukun, dan tabib yang ingin dimilikinya; tabib hanya sesudah ia mengenal dukun lawan. */
    val anjing: Int = 0,
    val dukun: Int = 0,
    val tabib: Int = 0,
    /** Detik antara dua telik sandi yang dikirimnya; 0 = tidak pernah. */
    val telik: Float = 0f,
    /** Sekian detik seorang telik sandi di dekat pasukannya sebelum ia curiga; 0 = tidak pernah curiga sendiri. */
    val curiga: Float = 0f,
) {
    // Modal dan kecepatan kerja semua tingkat sama dengan pemain; bedanya hanya kecerdasan.
    MUDAH(1, "Mudah" en "Easy", 720f, 3, 6, 9, 2, 1, 1, 2f, 780f, 1500f),
    SEDANG(0, "Sedang" en "Medium", 420f, 5, 12, 12, 3, 1, 2, 1.5f, 480f, 900f, membela = true, menara = 1, perahu = 1, kapalPerang = 1, kampung = 2, pedagang = 2, pagar = 1.6f, anjing = 1, telik = 330f),
    SULIT(2, "Sulit" en "Hard", 330f, 5, 18, 18, 4, 2, 3, 0.5f, 360f, 720f, membela = true, imbangi = true, menara = 2, perahu = 2, kapalPerang = 3, kampung = 3, pedagang = 3, pagar = 1.5f, anjing = 2, dukun = 1, tabib = 1, telik = 240f, curiga = 14f),
    SANGAT_SULIT(
        3, "Sangat Sulit" en "Very Hard", 240f, 6, 24, 20, 5, 3, 4, 0.25f, 300f, 600f, tambahGelombang = 4,
        membela = true, imbangi = true, cerdik = true, menara = 3, perahu = 3, kapalPerang = 5, kampung = 5, pedagang = 4, pagar = 1.7f, anjing = 3, dukun = 2, tabib = 2, telik = 170f, curiga = 8f,
    );

    val nama by nama
}

/**
 * Komputer yang menjalankan kerajaan [s]. Berpikir berkala, memakai perintah yang sama dengan pemain:
 * mengumpulkan, membangun, bertani, melatih, lalu menyerang bergelombang.
 */
internal class Komputer(private val permainan: Permainan, private val s: Pihak) {
    // Giliran berpikirnya disebar supaya tidak semua komputer menghitung di langkah yang sama.
    internal var jeda = s.nomor * 0.13f
    /** Kapan kentongan terakhir dipukul, dalam detik permainan. */
    internal var saatKentongan = -JEDA_KENTONGAN
    private val tingkat get() = s.kesulitan
    /** Prajurit yang dikumpulkan dulu sebelum menyerang; membesar tiap gelombang. */
    var besarGelombang = tingkat.gelombangPertama
    /** Nomor pihak yang sedang diincar; -1 = tidak ada yang bisa didatangi. */
    internal var incaran = -1
    /** Petak tempat penyerbunya saling menunggu sebelum menyerang bersama; -1 = tidak menunggu. */
    internal var himpun = -1
    internal var sejakHimpun = 0f
    /** Perangnya sudah lama: serangannya disatukan, gajahnya diperbanyak. */
    private val berlarut get() = tingkat.membela && permainan.waktu >= SAAT_BERLARUT
    internal val armada = Armada(permainan, s)
    internal val perantau = Perantau(permainan, s)
    internal val juruPagar = JuruPagar(permainan, s)
    internal val pengawal = PengawalDatu(permainan, s)
    internal val juruTuah = JuruTuah(permainan, s)
    internal val juruSandi = JuruSandi(permainan, s)
    internal val juruDamai = JuruDamai(permainan, s)

    fun pikir(detik: Float) {
        jeda -= detik
        if (jeda > 0f) return
        jeda = tingkat.jedaPikir
        if (incaran < 0 || permainan.pihak[incaran].kalah || !permainan.bermusuhan(incaran, s.nomor)) pilihIncaran()
        kentongan()
        pengawal.pikir()
        juruTuah.pikir(lawan, berlarut)
        // Malam hari warga beristirahat: tidak diberi pekerjaan baru. Begitu pula selagi berlindung.
        if (!permainan.malam && !s.berlindung) {
            dirikan()
            garapLadang()
            alihkanPekerja()
            pekerjakan()
        }
        belanja()
        // Kapal yang hanya memakan kayu tidak mengganggu tabungan untuk naik zaman atau menempa.
        val menahan = menabung() || tempa()
        if (!armada.latih(lawan, besarGelombang, hanyaKayu = menahan) && !menahan) latih()
        armada.pikir(lawan)
        if (tingkat.imbangi && permainan.bisaPadamkanObor) mengendap()
        fun siaga() = pasukan().filter { !it.menyerbu && !it.mundur && it.incaran == null && it.incaranGedung == null && armada.diRumah(it) && it.naikKe == null }
        perantau.pikir(menahan, siaga())
        if (permainan.berpihak) juruDamai.pikir(siaga())
        serbu()
        juruSandi.pikir(lawan, menahan || pasukan().size < tingkat.gelombangPertama)
    }

    /** Penyerbu yang berjalan di malam hari memadamkan obornya, supaya lawannya terlambat bersiap. */
    private fun mengendap() {
        permainan.padamkan(s.unit.filter { it.menyerbu && !it.padam && it.incaran == null && it.incaranGedung == null }, true)
    }

    private val lawan get() = if (incaran < 0) null else permainan.pihak[incaran]

    /** Kerajaan [lain] baru berdamai dengan kerajaan ini, atau baru memusuhinya lagi: serangan ke sana ditarik pulang. */
    fun hubunganBerubah(lain: Int) {
        if (incaran != lain || permainan.bermusuhan(lain, s.nomor)) return
        incaran = -1
        himpun = -1
        for (w in s.unit) if (w.menyerbu && !w.jenis.laut && w.diKapal == null) pulangkan(w)
        armada.batalkan()
    }

    /** Lawan terdekat; yang sepulau, yang pasukannya lemah, dan yang sedang diserang sekutunya lebih menarik. */
    private fun pilihIncaran() {
        // Selagi pasukannya menyeberang, sasarannya tidak berganti.
        if (armada.tahap != Armada.Tahap.SIAGA && incaran >= 0 && !permainan.pihak[incaran].kalah && permainan.bermusuhan(incaran, s.nomor)) return
        val sekutu = permainan.pihak.filter { it !== s && !it.kalah && !permainan.bermusuhan(it.nomor, s.nomor) }
        incaran = permainan.pihak.filter { permainan.bermusuhan(it.nomor, s.nomor) && !it.kalah }.minWithOrNull(
            compareBy<Pihak> { o ->
                hypot(o.candi.x - s.candi.x + 0f, o.candi.y - s.candi.y + 0f) + 2f * o.unit.count { it.tempur } +
                    (if (permainan.sedaratan(s, o)) 0f else ENGGAN_MENYEBERANG) - if (sekutu.any { it.komputer?.incaran == o.nomor }) SEREMPAK else 0f
            }.thenBy { it.nomor },
        )?.nomor ?: -1
    }

    /** Pasukan darat yang bisa disuruh menyerang atau bertahan; datu tinggal di kotanya. */
    private fun pasukan(o: Pihak = s) = o.unit.filter { it.berbaris && it.nyawa > 0 }

    private fun menganggur(w: Warga) =
        !w.prajurit && !w.pegawai && !w.lindung && w.tugas == null && w.proyek == null && w.incaran == null && !w.berjalan

    private fun berdiri(jenis: JenisBangunan) = s.gedung.count { it.jenis == jenis && !it.runtuh }

    private fun dirikan() {
        // Fondasi yang ditinggalkan dikerjakan lagi.
        for (b in s.gedung) {
            if (b.selesai || b.runtuh || b.jenis.dinding || s.unit.any { it.proyek === b }) continue
            permainan.suruhLanjutkan(tukang(b.x, b.y), b)
        }
        for (b in s.gedung) {
            if (!b.rusak || b.jenis.dinding && s.terancam > 0f || s.unit.any { it.proyek === b }) continue
            permainan.suruhLanjutkan(tukang(b.x, b.y).take(if (tingkat.membela) 2 else 1), b)
        }
        juruPagar.lanjutkan(::tukang)
        if (s.gedung.any { !it.selesai && !it.runtuh && !it.jenis.dinding }) return
        val menungguJung = armada.menungguJung(lawan)
        val jenis = when {
            s.kapasitas - s.terisi <= 2 && s.kapasitas < Permainan.KAPASITAS_MAKS -> JenisBangunan.RUMAH
            berdiri(JenisBangunan.BARAK) < (if (menungguJung) 1 else barakPerlu()) && s.stok[Sumber.BATU.ordinal] >= JenisBangunan.BARAK.batu -> JenisBangunan.BARAK
            // Bila lawannya di seberang laut, kayunya dikumpulkan dulu untuk dermaga. Kota tanpa pantai tidak menunggunya.
            armada.perluDermaga(lawan) && (armada.butuhKayu(lawan, besarGelombang) || s.stok[Sumber.KAYU.ordinal] >= JenisBangunan.DERMAGA.kayu) &&
                permainan.letakDermaga(s.nomor) != null -> JenisBangunan.DERMAGA
            berdiri(JenisBangunan.KEBUN) < tingkat.kebun -> JenisBangunan.KEBUN
            // Kampung sudah bersahabat: pasar untuk para pedagangnya.
            berdiri(JenisBangunan.PASAR) == 0 && perantau.perluPasar() && s.stok[Sumber.KAYU.ordinal] >= JenisBangunan.PASAR.kayu &&
                s.stok[Sumber.BATU.ordinal] >= JenisBangunan.PASAR.batu + if (perluBengkel()) JenisBangunan.BENGKEL.batu else 0 -> JenisBangunan.PASAR
            // Kayu menumpuk sedangkan makanan kurang: kayunya dijadikan sawah.
            berdiri(JenisBangunan.SAWAH) < tingkat.sawah && s.stok[Sumber.KAYU.ordinal] >= KAYU_LEBIH &&
                s.stok[Sumber.MAKANAN.ordinal] < MAKANAN_CUKUP -> JenisBangunan.SAWAH
            tingkat.membela && s.zaman >= JenisBangunan.BENGKEL.zaman && permainan.waktu >= tingkat.seranganPertama &&
                berdiri(JenisBangunan.BENGKEL) == 0 && s.stok[Sumber.KAYU.ordinal] >= JenisBangunan.BENGKEL.kayu &&
                s.stok[Sumber.BATU.ordinal] >= JenisBangunan.BENGKEL.batu -> JenisBangunan.BENGKEL
            // Sesudah gelombang pertama siap, supaya istana tidak memperlambat serangan awal.
            s.zaman != Zaman.WANUA && permainan.waktu >= tingkat.seranganPertama && berdiri(JenisBangunan.ISTANA) == 0 &&
                s.stok[Sumber.KAYU.ordinal] >= JenisBangunan.ISTANA.kayu &&
                s.stok[Sumber.BATU.ordinal] >= JenisBangunan.ISTANA.batu -> JenisBangunan.ISTANA
            menaraPerlu() -> JenisBangunan.MENARA
            // Pasukan yang pulang terluka cepat pulih, dan dukunnya dilatih di sana.
            tingkat.imbangi && (berdiri(JenisBangunan.ISTANA) > 0 || s.zaman == Zaman.KEMAHARAJAAN) && s.zaman >= JenisBangunan.BALAI_TABIB.zaman &&
                berdiri(JenisBangunan.BALAI_TABIB) == 0 && s.stok[Sumber.KAYU.ordinal] >= JenisBangunan.BALAI_TABIB.kayu &&
                s.stok[Sumber.BATU.ordinal] >= JenisBangunan.BALAI_TABIB.batu -> JenisBangunan.BALAI_TABIB
            // Kerajaan yang sudah punya pasukan berkuda di baraknya tidak memerlukannya.
            tingkat.membela && !perluBengkel() && (berdiri(JenisBangunan.ISTANA) > 0 || s.zaman == Zaman.KEMAHARAJAAN) &&
                berdiri(JenisBangunan.KANDANG_KUDA) == 0 && s.satuanKhas?.berkuda != true &&
                s.stok[Sumber.KAYU.ordinal] >= JenisBangunan.KANDANG_KUDA.kayu &&
                s.stok[Sumber.BATU.ordinal] >= JenisBangunan.KANDANG_KUDA.batu -> JenisBangunan.KANDANG_KUDA
            // Hanya dari kelebihan, untuk meramaikan kotanya.
            berdiri(JenisBangunan.ISTANA) > 0 && berdiri(JenisBangunan.PASAR) == 0 && lebih(Sumber.KAYU) &&
                s.stok[Sumber.BATU.ordinal] >= BATU_UNTUK_PASAR -> JenisBangunan.PASAR
            else -> return pagari()
        }
        // Jung pertama didahulukan daripada bangunan yang bisa menunggu.
        if (menungguJung && jenis != JenisBangunan.RUMAH && jenis != JenisBangunan.BARAK && jenis != JenisBangunan.DERMAGA &&
            s.stok[Sumber.KAYU.ordinal] < jenis.kayu + Latihan.JUNG.kayu) return
        // Sisakan kayu untuk barak begitu batunya cukup.
        if (s.stok[Sumber.KAYU.ordinal] < jenis.kayu || s.stok[Sumber.BATU.ordinal] < jenis.batu) return
        val (x, y) = when (jenis) {
            JenisBangunan.MENARA -> lahanMenara()
            JenisBangunan.DERMAGA -> permainan.letakDermaga(s.nomor, diSelat = true) ?: permainan.letakDermaga(s.nomor)
            else -> lahan(jenis)
        } ?: return
        permainan.suruhBangun(s, jenis, x, y, tukang(x, y))
    }

    private fun pagari() {
        val lawan = lawan ?: return
        juruPagar.pikir(lawan, armada.menungguJung(lawan) || perantau.menungguPasar() || perluBengkel() || menungguCetbang(), ::tukang)
    }

    private fun tukang(x: Int, y: Int) = s.unit.filter { !it.prajurit && !it.pegawai && it.incaran == null && it.ladang == null }
        .sortedBy { hypot(it.x - x, it.y - y) }.take(2)

    /** Menara tidak memakai batu yang diperlukan untuk bengkel, dan yang kedua menunggu bengkelnya berdiri. */
    private fun menaraPerlu() = permainan.waktu >= tingkat.seranganPertama && berdiri(JenisBangunan.MENARA) < (if (perluBengkel()) 1 else tingkat.menara) &&
        s.stok[Sumber.KAYU.ordinal] >= JenisBangunan.MENARA.kayu &&
        s.stok[Sumber.BATU.ordinal] >= JenisBangunan.MENARA.batu + if (berdiri(JenisBangunan.BENGKEL) == 0) JenisBangunan.BENGKEL.batu else 0

    /** Menara berjajar di sisi kota yang menghadap lawan, tidak di atas jalan dan tidak berdempetan. */
    private fun lahanMenara(): Pair<Int, Int>? {
        val sasaran = (lawan ?: permainan.pihak.firstOrNull { permainan.bermusuhan(it.nomor, s.nomor) && !it.kalah } ?: return null).candi
        val jauh = hypot(sasaran.x - s.candi.x + 0f, sasaran.y - s.candi.y + 0f).coerceAtLeast(1f)
        val ux = (sasaran.x - s.candi.x) / jauh
        val uy = (sasaran.y - s.candi.y) / jauh
        val lama = s.gedung.filter { it.jenis == JenisBangunan.MENARA && !it.runtuh }
        // Tengah, lalu serong ke kedua sisinya.
        for (i in PUTAR_X.indices) {
            val cx = s.candi.x + (JARAK_MENARA * (ux * PUTAR_X[i] - uy * PUTAR_Y[i])).roundToInt()
            val cy = s.candi.y + (JARAK_MENARA * (ux * PUTAR_Y[i] + uy * PUTAR_X[i])).roundToInt()
            if (lama.any { hypot((it.x - cx).toFloat(), (it.y - cy).toFloat()) < JARAK_MENARA / 2 }) continue
            for (r in 0..3) for (dy in -r..r) for (dx in -r..r) {
                if (maxOf(abs(dx), abs(dy)) != r || (cy + dy) * permainan.peta.lebar + cx + dx in permainan.jalanTanah) continue
                // Sekelilingnya lapang, supaya tidak ada yang terkurung.
                if ((-1..1).any { b -> (-1..1).any { a -> !permainan.peta.bisaDilalui(cx + dx + a, cy + dy + b, s.nomor) } }) continue
                if (permainan.bisaBangun(JenisBangunan.MENARA, cx + dx, cy + dy, s.nomor)) return cx + dx to cy + dy
            }
        }
        return null
    }

    /**
     * Pasukan lawan sudah di dalam kota dan penjaganya kurang: warga berlindung sebentar. Tidak
     * terlalu lama, supaya pekerjaannya tidak berhenti terus.
     */
    private fun kentongan() {
        if (!tingkat.membela) return
        val lama = permainan.waktu - saatKentongan
        val penyerbu = prajuritDekat(JARI_KENTONGAN, dinding = false)
        if (s.berlindung) {
            if (penyerbu.isEmpty() || lama >= LAMA_KENTONGAN) permainan.kentongan(s, false)
            return
        }
        if (penyerbu.size < PENYERBU_KENTONGAN || lama < JEDA_KENTONGAN) return
        val penjaga = s.unit.count { w -> w.tempur && penyerbu.any { hypot(it.x - w.x, it.y - w.y) <= JARI_BELA } }
        if (penjaga >= penyerbu.size) return
        saatKentongan = permainan.waktu
        permainan.kentongan(s, true)
    }

    /** Letak sah terdekat dengan candi; sesudah tanah intinya penuh, di sekitar bangunan yang paling tepi. */
    private fun lahan(jenis: JenisBangunan): Pair<Int, Int>? {
        for (r in 4..JARI_LAHAN) for (dy in -r..r) for (dx in -r..r) {
            if (maxOf(abs(dx), abs(dy)) != r) continue
            val x = s.candi.x + dx
            val y = s.candi.y + dy
            if (permainan.bisaBangun(jenis, x, y, s.nomor) && permainan.sekota(s, x, y)) return x to y
        }
        return null
    }

    /** Ladang tanpa penggarap diberi satu warga. */
    private fun garapLadang() {
        if (tingkat.membela && lebih(Sumber.MAKANAN)) return
        for (b in s.gedung) {
            if (!b.selesai || b.runtuh || b.jenis.panen <= 0f || s.unit.any { it.ladang === b }) continue
            val w = s.unit.filter { !it.prajurit && !it.pegawai && it.ladang == null && it.proyek == null && it.incaran == null }
                .minByOrNull { hypot(it.x - b.x, it.y - b.y) } ?: return
            permainan.suruhGarap(listOf(w), b)
        }
    }

    private fun pekerjakan() {
        for (w in s.unit) {
            if (!menganggur(w)) continue
            // Sumber yang paling sedikit pekerjanya dibanding kebutuhannya didahulukan.
            val urut = Sumber.values().sortedBy { j ->
                (s.unit.count { it.tugas == j && it.ladang == null } + 1f) / butuh(j)
            }
            for (j in urut) {
                if (lebih(j)) continue
                if (j == Sumber.MAKANAN && berburu(w)) break
                val (x, y) = permainan.cariSumber(s, j) ?: continue
                if (permainan.suruhKumpul(listOf(w), x, y) > 0) break
            }
        }
    }

    /** Beberapa warga berburu selama ada rusa di dekat kotanya; dagingnya lebih cepat didapat daripada buah semak. */
    private fun berburu(w: Warga): Boolean {
        if (s.unit.count { it.berburu } >= PEMBURU) return false
        val c = s.candi
        val rusa = permainan.rimba.rusaDekat(w, c.x + 0.5f, c.y + 0.5f, JARI_BERBURU) ?: return false
        return permainan.suruhSerang(listOf(w), rusa, null) > 0
    }

    private fun lebih(j: Sumber) = s.stok[j.ordinal] >= if (j == Sumber.MAKANAN) MAKANAN_LEBIH else STOK_LEBIH

    /** Persediaan yang sudah berlebih: seorang pekerjanya dipindahkan ke yang lebih perlu. */
    private fun alihkanPekerja() {
        if (armada.menungguJung(lawan)) tambahPenebang()
        for (j in Sumber.values()) {
            if (!lebih(j)) continue
            val w = s.unit.firstOrNull { it.tugas == j && it.ladang == null && it.muatan == 0 && it.incaran == null }
                // Lumbungnya penuh: penggarap ladang ikut dipindahkan sampai persediaannya berkurang lagi.
                ?: s.unit.firstOrNull { tingkat.membela && j == Sumber.MAKANAN && it.ladang != null && it.muatan == 0 && it.incaran == null } ?: continue
            for (tujuan in Sumber.values().filter { !lebih(it) }.sortedBy { t ->
                (s.unit.count { it.tugas == t && it.ladang == null } + 1f) / butuh(t)
            }) {
                val (x, y) = permainan.cariSumber(s, tujuan) ?: continue
                if (permainan.suruhKumpul(listOf(w), x, y) > 0) break
            }
        }
    }

    /** Selagi jung pertama ditunggu, dua dari lima warga menebang kayu; diambil dari hasil yang masih ada persediaannya. */
    private fun tambahPenebang() {
        if (s.unit.count { it.tugas == Sumber.KAYU } * 5 >= s.unit.count { !it.prajurit && !it.pegawai } * 2) return
        val w = s.unit.firstOrNull {
            it.tugas != null && it.tugas != Sumber.KAYU && s.stok[it.tugas!!.ordinal] >= STOK_DIALIHKAN && it.ladang == null && it.muatan == 0 && it.incaran == null && !it.jenis.laut
        } ?: return
        val (x, y) = permainan.cariSumber(s, Sumber.KAYU) ?: return
        permainan.suruhKumpul(listOf(w), x, y)
    }

    private fun perluBengkel() = tingkat.membela && s.zaman >= JenisBangunan.BENGKEL.zaman && berdiri(JenisBangunan.BENGKEL) == 0

    /**
     * Bengkelnya sudah siap membuat cetbang, tetapi satu pun belum ada: kayunya disisihkan. Bergantian
     * tiap dua menit dengan keperluan lain, supaya pagarnya tetap jadi walau emas untuk cetbang seret.
     */
    private fun menungguCetbang() = tingkat.membela && s.zaman >= Latihan.CETBANG_DARAT.zaman && s.berbengkel &&
        s.terisi + JenisUnit.CETBANG_DARAT.tempat <= s.kapasitas && s.stok[Sumber.KAYU.ordinal] < KAYU_LEBIH &&
        (permainan.waktu / GILIRAN_KAYU).toInt() % 2 == 0 && punya(Latihan.CETBANG_DARAT) == 0

    private fun perluIstana() = s.zaman != Zaman.WANUA && berdiri(JenisBangunan.ISTANA) == 0

    private fun butuh(j: Sumber) = when (j) {
        Sumber.MAKANAN -> if (berdiri(JenisBangunan.KEBUN) < tingkat.kebun || s.stok[j.ordinal] < MAKANAN_CUKUP) 3f else 1f
        Sumber.KAYU -> if (armada.butuhKayu(lawan, besarGelombang) || armada.tanpaPengawal(lawan)) 5f else if (menungguCetbang()) 4f else 3f
        // Lumbung penuh tetapi emas seret: tambah penambang, sebab semua satuan tempur perlu emas.
        Sumber.EMAS -> if (s.stok[Sumber.MAKANAN.ordinal] >= STOK_LEBIH && s.stok[j.ordinal] < EMAS_CUKUP) 5f else if (s.zaman == Zaman.WANUA) 2f else 3f
        Sumber.BATU -> when {
            perluIstana() && s.stok[j.ordinal] < JenisBangunan.ISTANA.batu -> 2f
            berdiri(JenisBangunan.BARAK) < barakPerlu() && s.stok[j.ordinal] < 50 -> 2f
            perluBengkel() && s.stok[j.ordinal] < JenisBangunan.BENGKEL.batu -> 2f
            permainan.waktu >= tingkat.seranganPertama && berdiri(JenisBangunan.MENARA) < tingkat.menara &&
                s.stok[j.ordinal] < JenisBangunan.MENARA.batu -> 1f
            else -> 0.3f
        }
    }

    /**
     * Naik zaman begitu waktunya tiba dan uangnya cukup. true = latihan ditahan dulu supaya
     * terkumpul, hanya bila pasukan sudah cukup untuk bertahan.
     */
    private fun menabung(): Boolean {
        val saatnya = when (s.zaman) {
            Zaman.WANUA -> permainan.waktu >= tingkat.saatKedatuan
            Zaman.KEDATUAN -> permainan.waktu >= tingkat.saatKemaharajaan
            Zaman.KEMAHARAJAAN -> false
        }
        if (!saatnya || s.naik >= 0f) return false
        return !permainan.naikZaman(s) && pasukan().size >= minOf(PENJAGA_SAAT_MENABUNG, tingkat.gelombangPertama)
    }

    /** Emas yang menumpuk ditukar di pasar dengan yang hampir habis. */
    private fun belanja() {
        if (!tingkat.membela || s.stok[Sumber.EMAS.ordinal] < EMAS_BELANJA || !permainan.pasarBuka(s.nomor)) return
        for ((jenis, cukup) in arrayOf(Sumber.MAKANAN to MAKANAN_CUKUP, Sumber.KAYU to KAYU_LEBIH)) {
            if (s.stok[jenis.ordinal] < cukup && permainan.beli(s, jenis)) return
        }
    }

    private fun latih() {
        val jumlahWarga = s.unit.count { !it.prajurit && !it.pegawai } + s.candi.antrean
        // Setelah warganya cukup dan barak berdiri, gelombang pertama didahulukan daripada warga tambahan.
        val kurangPrajurit = jumlahWarga >= WARGA_CUKUP && pasukan().size < besarGelombang &&
            s.gedung.any { it.jenis == JenisBangunan.BARAK && it.selesai && !it.runtuh }
        if (!kurangPrajurit && jumlahWarga < tingkat.warga && s.candi.antrean == 0) permainan.latih(s.candi)
        val tempat = s.gedung.filter { it.jenis in TEMPAT_LATIHAN && it.selesai && !it.runtuh && it.antrean < 2 }
        // Yang melatih satuan paling diperlukan lebih dulu: tempat tinggalnya sering tinggal sedikit.
        val giliran = if (tempat.size < 2) emptyList() else urutanSatuan().map { it.tempat }
        for (b in tempat.sortedBy { b -> giliran.indexOf(b.jenis).let { if (it < 0) giliran.size else it } }) {
            // Selagi pasukannya sedikit, apa pun yang terbeli; sesudah itu sabar menunggu yang paling diperlukan.
            val cukup = pasukan().size >= PENJAGA_SAAT_MENABUNG
            val urutan = urutanSatuan()
            // Barak melatih pasukan intinya. Kandang kuda dan bengkel hanya bila memang sudah gilirannya.
            val pilihan = if (b.jenis == JenisBangunan.BARAK) urutan else if (cukup) urutan.take(GILIRAN) else emptyList()
            pilihan.firstOrNull {
                it.tempat == b.jenis && if (cukup) s.terisi + it.unit.tempat <= s.kapasitas else permainan.alasanTidakBisaLatih(b, it) == null
            }?.let { permainan.latih(b, it) }
        }
    }

    private fun punya(l: Latihan) = s.unit.count { it.jenis == l.unit } + s.gedung.sumOf { b -> b.daftarLatih.count { it == l } }

    /** Banyak juru api dan cetbang darat yang diinginkannya, masing-masing. */
    private val alatKepung get() = tingkat.gelombangTerbesar / 6

    /**
     * Satuan yang paling kurang dibanding susunan pasukan yang diinginkan, didahulukan. Tingkat yang
     * mengimbangi memperbanyak satuan yang unggul atas pasukan lawannya.
     */
    private fun urutanSatuan(): List<Latihan> {
        // Hanya pasukan yang pernah dilihatnya yang bisa ditirunya.
        val lawan = if (tingkat.imbangi) prajuritLawan().filter { it.dikenal and (1 shl s.nomor) != 0 } else emptyList()
        val penembak = lawan.count { it.jenis.golongan == JenisUnit.PEMANAH }
        fun bobot(l: Latihan): Float {
            val dasar = when {
                !tingkat.membela && l.unit in KEPUNG -> 0f
                l == Latihan.KUDA -> 2f
                // Tameng berguna melawan hujan panah; penyulut dan cetbang cukup beberapa.
                l == Latihan.TAMENG -> 0.7f + if (lawan.isEmpty()) 0f else 3f * penembak / lawan.size
                l == Latihan.JURU_API -> if (punya(l) < alatKepung) 2f else 0f
                l == Latihan.CETBANG_DARAT -> if (punya(l) < alatKepung) (if (berlarut) 4f else 2f) else 0f
                l == Latihan.PRAJURIT -> 3f
                // Satuan khas menjadi andalannya; gajah dan pendobrak cukup beberapa.
                l.unit.golongan == JenisUnit.GAJAH -> if (berlarut) 3f else if (tingkat.membela) 1f else 0f
                l.unit.khas != null -> if (tingkat.membela) 3f else 1f
                else -> if (tingkat.membela) 2f else 1f
            }
            return dasar + if (lawan.isEmpty()) 0f else 6f * lawan.count { l.unit.unggul(it.jenis) > 1f } / lawan.size
        }
        // Kayunya disisihkan untuk kapal selama pasukannya belum bisa menyeberang, untuk pasar, atau untuk bengkel.
        val hemat = armada.butuhKayu(this.lawan, besarGelombang) || perantau.menungguPasar()
        val sisih = if (perluBengkel()) JenisBangunan.BENGKEL.kayu else if (menungguCetbang()) Latihan.CETBANG_DARAT.kayu else 0
        return Latihan.values().filter { it.tempat in TEMPAT_LATIHAN && !it.unit.khusus && berdiri(it.tempat) > 0 && it.milik(s.kerajaan.kode) && s.zaman >= it.zaman && bobot(it) > 0f && !(it.kayu > 0 && (hemat || it != Latihan.CETBANG_DARAT && sisih > 0 && s.stok[Sumber.KAYU.ordinal] < sisih + it.kayu)) }
            .sortedBy { (punya(it) + 1) / bobot(it) }
    }

    /**
     * Menempa di bengkel. true = latihan ditahan dulu supaya emasnya terkumpul, hanya bila
     * pasukannya sudah banyak dan kotanya tidak sedang diserang.
     */
    private fun tempa(): Boolean {
        if (!tingkat.membela || s.tempa != null || !s.berbengkel) return false
        val ilmu = Ilmu.values().filter { s.ilmu[it.ordinal] < Ilmu.TINGKAT_MAKS && s.zaman >= it.zaman(s.ilmu[it.ordinal] + 1) }
            .sortedBy { s.ilmu[it.ordinal] }
        if (ilmu.any { permainan.tempa(s, it) }) return false
        return ilmu.any { it != Ilmu.PERKAKAS } && s.terancam <= 0f && pasukan().size >= PASUKAN_SAAT_MENEMPA
    }

    private fun prajuritLawan() = lawan?.let(::pasukan).orEmpty()

    /** Prajurit kerajaan mana pun yang sejauh paling banyak [jari] dari bangunan kota. */
    private fun prajuritDekat(jari: Float, dinding: Boolean = true): List<Warga> {
        val hasil = ArrayList<Warga>()
        permainan.lawanSekitar(s.nomor, s.candi.x + 0.5f, s.candi.y + 0.5f, permainan.tanah.jangkauan(s) + jari) { m, _ ->
            if (m.tempur && s.gedung.any { !it.runtuh && (dinding || !it.jenis.dinding) && hypot(it.x - m.x, it.y - m.y) <= jari }) hasil.add(m)
        }
        return hasil
    }

    /** Satu barak tambahan bila pasukan lawannya lebih banyak. */
    private fun barakPerlu() = tingkat.barak +
        if (tingkat.imbangi && prajuritLawan().size > pasukan().size) 1 else 0

    private fun serbu() {
        // Yang sedang menyeberang atau tertinggal di pulau lain diurus armadanya.
        val prajurit = pasukan().filter { armada.diRumah(it) && it.naikKe == null }
        if (tingkat.membela) belaLaut()
        val terkepung = tingkat.membela && bela(prajurit)
        lanjutkanSerbuan()
        if (terkepung) return
        val lawan = lawan ?: return
        val musuh = prajuritLawan()
        if (tingkat.cerdik) mundur(prajurit)
        val siaga = prajurit.filter { !it.menyerbu && !it.mundur }
        var perlu = besarGelombang
        if (tingkat.imbangi) perlu = maxOf(perlu, minOf(tingkat.gelombangTerbesar, musuh.size + 2))
        // Kotanya sudah penuh, jadi pasukannya tidak akan bertambah lagi: berangkat begitu semuanya siap.
        if (s.kapasitas >= Permainan.KAPASITAS_MAKS && s.terisi + 1 >= s.kapasitas) perlu = minOf(perlu, maxOf(tingkat.gelombangPertama, prajurit.size))
        val lengah = tingkat.cerdik && siaga.size >= SERBUAN_KECIL && siaga.size > musuh.size * 2
        if (permainan.waktu >= tingkat.seranganPertama && (siaga.size >= perlu || lengah)) {
            // Tiap gelombang memilih lagi siapa yang diserang.
            pilihIncaran()
            val sasaran = this.lawan ?: return
            val berangkat = if (permainan.sedaratan(s, sasaran)) { if (berlarut) himpunkan(siaga, sasaran); siaga.forEach { it.menyerbu = true }; true } else armada.kirim(siaga, sasaran)
            if (berangkat) besarGelombang = minOf(tingkat.gelombangTerbesar, besarGelombang + tingkat.tambahGelombang)
        }
    }

    /** [pasukan] berangkat ke satu tempat di luar kota [lawan], supaya tidak datang satu per satu. */
    private fun himpunkan(pasukan: List<Warga>, lawan: Pihak) {
        val c = lawan.candi
        val jauh = hypot(s.candi.x - c.x + 0f, s.candi.y - c.y + 0f)
        if (jauh < JARAK_HIMPUN * 1.5f) return
        val x = c.x + ((s.candi.x - c.x) * JARAK_HIMPUN / jauh).roundToInt()
        val y = c.y + ((s.candi.y - c.y) * JARAK_HIMPUN / jauh).roundToInt()
        himpun = permainan.cari(pasukan[0]).tujuanSekitar(x, y, permainan.daratan(pasukan[0]), 1).firstOrNull() ?: return
        sejakHimpun = permainan.waktu
        permainan.berangkatkan(pasukan, himpun % permainan.peta.lebar, himpun / permainan.peta.lebar)
    }

    /** true = sebagian besar penyerbunya belum sampai di tempat berkumpul. */
    private fun masihBerhimpun(): Boolean {
        if (himpun < 0) return false
        val x = himpun % permainan.peta.lebar
        val y = himpun / permainan.peta.lebar
        val penyerbu = s.unit.filter { it.menyerbu && !it.jenis.laut && it.diKapal == null && it.nyawa > 0 }
        val belum = penyerbu.filter { hypot(it.x - x, it.y - y) > JARI_HIMPUN }
        if (belum.size * 4 <= penyerbu.size || permainan.waktu - sejakHimpun > LAMA_HIMPUN) {
            himpun = -1
            return false
        }
        for (w in belum) if (!w.berjalan && w.incaran == null && w.incaranGedung == null && w.tujuanSergap < 0) permainan.berangkatkan(listOf(w), x, y)
        return true
    }

    /** Penyerbu yang sasarannya sudah roboh, atau yang baru mendarat, mencari sasaran berikutnya. */
    private fun lanjutkanSerbuan() {
        val lawan = lawan ?: return
        if (masihBerhimpun()) return
        // Semua tingkat bertujuan merobohkan candi; selain yang cerdik, bangunan terdekat dulu
        // dan baru mengarah ke candi bila perang sudah berlarut.
        val keCandi = tingkat.cerdik || permainan.waktu >= tingkat.seranganPertama * 2
        val datu = lawan.datu?.takeIf { tingkat.imbangi && it.nyawa > 0 && it.didalam == null && permainan.tampak(it, s.nomor) }
        for (w in s.unit) {
            if (!w.menyerbu || w.jenis.laut || w.jenis.khusus || w.naikKe != null || w.diKapal != null || juruTuah.sedangMenyingkir(w)) continue
            // Gugurnya datu mengakhiri perang: yang melihatnya tidak membuang waktu dengan bangunan.
            if (datu != null && w.incaran == null && hypot(datu.x - w.x, datu.y - w.y) <= JARI_DATU && permainan.bisaMelawan(w, datu)) {
                permainan.suruhSerang(listOf(w), datu, null)
                w.menyerbu = true
                continue
            }
            // Atap yang sudah menyala penuh ditinggalkan: obornya untuk bangunan lain.
            val selesaiMenyulut = tingkat.imbangi && w.jenis == JenisUnit.JURU_API && (w.incaranGedung?.api ?: 0f) >= API_CUKUP
            if (w.incaran != null || w.incaranGedung != null && !selesaiMenyulut) continue
            serbuKe(w, lawan, keCandi)
            w.menyerbu = true
        }
    }

    private fun serbuKe(w: Warga, lawan: Pihak, keCandi: Boolean) {
        when (w.jenis) {
            JenisUnit.JURU_API -> return sulutKota(w, lawan)
            JenisUnit.CETBANG_DARAT -> lawan.gedung.filter { it.jenis == JenisBangunan.MENARA && !it.runtuh && permainan.tampak(it, s.nomor) && hypot(it.x - w.x, it.y - w.y) <= JARI_MENARA }
                .sortedBy { hypot(it.x - w.x, it.y - w.y) }.firstOrNull { permainan.bisaDiserbu(w, it) }?.let { permainan.suruhSerang(listOf(w), null, it); return }
            JenisUnit.KUDA -> if (tingkat.imbangi) mangsaKuda(w)?.let { permainan.suruhSerang(listOf(w), it, null); return }
            else -> {}
        }
        val candi = lawan.candi.takeIf { keCandi && !it.runtuh && permainan.bisaDiserbu(w, it) }
        // Candi tidak terjangkau atau belum waktunya: robohkan yang terdekat dulu. Pagar hanya bila menghalangi.
        val sasaran = candi ?: lawan.gedung.filter { !it.runtuh && !it.jenis.dinding }
            // Menara hanya muat sedikit penyerang; sisanya mencari sasaran lain.
            .sortedBy { b -> hypot(b.x - w.x, b.y - w.y) + if (b.jenis.pertahanan) 2f * s.unit.count { it.incaranGedung === b || it.incaranAsal === b } else 0f }
            .firstOrNull { permainan.bisaDiserbu(w, it) } ?: return
        permainan.suruhSerang(listOf(w), null, sasaran)
    }

    /** Juru api berpencar ke bangunan terdekat yang belum menyala; bila semuanya bata, ia mengiringi yang lain. */
    private fun sulutKota(w: Warga, lawan: Pihak) {
        val sasaran = lawan.gedung.filter { !it.runtuh && !it.jenis.dinding && it.jenis.mudahTerbakar && it.api < API_CUKUP }
            .sortedBy { b -> hypot(b.x - w.x, b.y - w.y) + 5f * s.unit.count { it !== w && it.jenis == JenisUnit.JURU_API && (it.incaranGedung === b || it.incaranAsal === b) } }
            .firstOrNull { permainan.bisaDiserbu(w, it) }
        if (sasaran != null) permainan.suruhSerang(listOf(w), null, sasaran)
        else if (w.incaranGedung == null && !w.berjalan) s.unit.filter { it.menyerbu && it.jenis != JenisUnit.JURU_API && !it.jenis.laut && it.diKapal == null }
            .minWithOrNull(compareBy<Warga> { hypot(it.x - w.x, it.y - w.y) }.thenBy { it.id })?.let { permainan.berangkatkan(listOf(w), it.x.toInt(), it.y.toInt()) }
    }

    /** Yang mudah diterjang kuda dan sedang terlihat: penembak, dukun, cetbang, lalu warga yang bekerja. */
    private fun mangsaKuda(w: Warga): Warga? {
        var pilihan: Warga? = null
        var nilai = Float.MAX_VALUE
        permainan.lawanSekitar(s.nomor, w.x, w.y, JARI_MANGSA) { o, jarak ->
            if ((w.jenis.unggul(o.jenis) > 1f || !o.tempur) && !o.pegawai && permainan.tampak(o, s.nomor) && permainan.bisaMelawan(w, o)) {
                val n = jarak + if (o.tempur) 0f else JARI_MANGSA
                if (n < nilai || n == nilai && o.id < pilihan!!.id) { nilai = n; pilihan = o }
            }
        }
        return pilihan
    }

    /** Kapal perang mengusir penyerang yang bisa dijangkaunya dari laut. */
    private fun belaLaut() {
        val kapal = s.unit.filter { it.jenis.laut && it.tempur && it.incaran == null && !it.menyerbu && !juruTuah.sedangMenyingkir(it) }
        if (kapal.isEmpty()) return
        val ancaman = prajuritDekat(JARI_BELA)
        for (w in kapal) {
            val sasaran = ancaman.filter { permainan.bisaMelawan(w, it) }.minWithOrNull(compareBy<Warga> { hypot(it.x - w.x, it.y - w.y) }.thenBy { it.id }) ?: continue
            permainan.suruhSerang(listOf(w), sasaran, null)
        }
    }

    /** Prajurit lawan di dekat kota dilawan; penyerbu ditarik pulang bila penjaga kurang. true = sedang bertahan. */
    private fun bela(prajurit: List<Warga>): Boolean {
        val ancaman = prajuritDekat(JARI_BELA)
        if (ancaman.isEmpty()) return false
        val tarik = prajurit.count { !it.menyerbu } < ancaman.size
        for (w in prajurit) {
            // Obor tidak berguna melawan orang.
            if (w.jenis == JenisUnit.JURU_API || w.menyerbu && !tarik || juruTuah.sedangMenyingkir(w)) continue
            if (w.menyerbu) pulangkan(w)
            w.mundur = false
            if (w.incaran != null) continue
            val sasaran = ancaman.filter { !it.jenis.laut || permainan.bisaMelawan(w, it) }
                .minWithOrNull(compareBy<Warga> { hypot(it.x - w.x, it.y - w.y) }.thenBy { it.id }) ?: continue
            // Yang masih jauh dari posnya pulang dulu.
            if (hypot(sasaran.x - w.posX, sasaran.y - w.posY) <= JARI_BELA &&
                hypot(w.x - w.posX, w.y - w.posY) <= JARI_BELA
            ) permainan.suruhSerang(listOf(w), sasaran, null)
        }
        // Kapal yang hanya mondar-mandir di lepas pantai tidak menahan pasukan darat di kotanya.
        return ancaman.any { !it.jenis.laut }
    }

    /** Penyerbu yang jauh kalah jumlah kembali ke kotanya. */
    private fun mundur(prajurit: List<Warga>) {
        for (w in prajurit) {
            if (!w.menyerbu) continue
            var lawan = 0
            permainan.lawanSekitar(s.nomor, w.x, w.y, JARI_HITUNG) { o, _ -> if (o.tempur) lawan++ }
            if (lawan < 2) continue
            val kawan = prajurit.count { hypot(it.x - w.x, it.y - w.y) <= JARI_HITUNG }
            if (lawan * 2 > kawan * 3) {
                pulangkan(w)
                w.mundur = true
            }
        }
    }

    private fun pulangkan(w: Warga) {
        w.menyerbu = false
        w.incaran = null
        w.incaranGedung = null
        w.incaranAsal = null
        w.jalur.clear()
    }

    companion object {
        const val PENJAGA_SAAT_MENABUNG = 6
        /** Kerajaan di pulau lain dianggap sekian petak lebih jauh daripada letaknya. */
        const val ENGGAN_MENYEBERANG = 60f
        /** Yang diincar sekutunya dianggap sekian petak lebih dekat, supaya diserang bersama. */
        const val SEREMPAK = 25f
        /** Kosinus dan sinus 0; 0,9; -0,9; 1,8; dan -1,8 radian: arah menara dari garis ke lawan. */
        private val PUTAR_X = floatArrayOf(1f, 0.62161f, 0.62161f, -0.2272f, -0.2272f)
        private val PUTAR_Y = floatArrayOf(0f, 0.78333f, -0.78333f, 0.97385f, -0.97385f)
        const val PASUKAN_SAAT_MENEMPA = 12
        /** Tempat melatih pasukan darat, dan yang hanya dilatihnya sejak tingkat Sedang. */
        private val TEMPAT_LATIHAN = setOf(JenisBangunan.BARAK, JenisBangunan.KANDANG_KUDA, JenisBangunan.BENGKEL)
        private val KEPUNG = setOf(JenisUnit.KUDA, JenisUnit.TAMENG, JenisUnit.JURU_API, JenisUnit.CETBANG_DARAT)
        /** Sekian satuan yang paling diperlukan boleh dilatih di luar barak. */
        private const val GILIRAN = 3
        /** Sekian detik kayunya disisihkan untuk cetbang, lalu selama itu juga untuk yang lain. */
        private const val GILIRAN_KAYU = 120f
        /** Bangunan yang apinya sebesar ini tidak perlu obor lagi. */
        private const val API_CUKUP = 0.8f
        /** Sejauh ini cetbang mendahulukan menara, dan kuda mencari mangsa. */
        private const val JARI_MENARA = 14f
        private const val JARI_MANGSA = 12f
        const val WARGA_CUKUP = 12
        /** Persediaan sebanyak ini tidak perlu ditambah lagi. */
        const val STOK_LEBIH = 400
        const val KAYU_LEBIH = 150
        const val BATU_UNTUK_PASAR = 100
        const val STOK_DIALIHKAN = 100
        const val MAKANAN_CUKUP = 150
        const val MAKANAN_LEBIH = 800
        const val EMAS_CUKUP = 250
        const val SERBUAN_KECIL = 4
        const val EMAS_BELANJA = 500
        /** Sesudah sekian detik perangnya dianggap berlarut. */
        const val SAAT_BERLARUT = 1500f
        /** Tempat berkumpulnya sejauh ini dari candi lawan, dan paling lama ditunggu sekian detik sejak berangkat. */
        const val JARAK_HIMPUN = 28f
        const val JARI_HIMPUN = 7f
        const val LAMA_HIMPUN = 110f
        /** Sejauh ini dari candi lahan bangunan dicari. */
        const val JARI_LAHAN = 32
        /** Warga yang berburu sekaligus, dan sejauh mana dari candi. */
        private const val PEMBURU = 2
        private const val JARI_BERBURU = 18f
        const val JARI_BELA = 12f
        const val JARI_DATU = 14f
        const val JARI_HITUNG = 6f
        const val JARAK_MENARA = 7f
        const val JARI_KENTONGAN = 6f
        const val PENYERBU_KENTONGAN = 3
        const val LAMA_KENTONGAN = 40f
        const val JEDA_KENTONGAN = 100f
    }
}
