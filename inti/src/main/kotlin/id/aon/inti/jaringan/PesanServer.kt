package id.aon.inti.jaringan

import id.aon.inti.Bahasa
import id.aon.inti.PetaBawaan

/**
 * Server hanya mengirim tulisan berbahasa Indonesia. Di sini tulisannya diterjemahkan di HP, jadi tiap
 * pemain di room yang sama membacanya dalam bahasanya sendiri dan modul servernya tidak perlu berubah.
 * Pesan yang belum dikenal tampil apa adanya. `{}` = bagian yang berubah-ubah
 * dan tidak diterjemahkan, mis. nama orang; `{k}` = kata di [KATA]; `{p}` = judul peta.
 */
internal object PesanServer {
    fun terjemah(pesan: String): String {
        if (Bahasa.kini != Bahasa.INGGRIS) return pesan
        for ((pola, inggris) in POLA) {
            val isi = pola.matchEntire(pesan)?.groupValues?.drop(1) ?: continue
            var n = 0
            return LUBANG.replace(inggris) { l ->
                val i = isi[n++]
                when (l.value) { "{k}" -> KATA[i] ?: i; "{p}" -> PetaBawaan.judul(i); else -> i }
            }
        }
        return pesan
    }

    /** Pasangan pesan server (`server/nusantara/`) dan terjemahannya; diperiksa `BahasaTest`. */
    internal val DAFTAR = listOf(
        // ruang.js
        "Pilih paling sedikit {} kerajaan" to "Choose at least {} kingdoms",
        "Paling banyak {} kerajaan" to "At most {} kingdoms",
        "Susunan kerajaan tidak sah" to "The kingdom setup is not valid",
        "Pilihan permainan tidak sah" to "The game options are not valid",
        "Pemilik room mengeluarkanmu dari room ini" to "The host removed you from this room",
        "Permainan sudah berjalan. Masuk sebagai penonton" to "The game has already started. Join as a spectator",
        "Slot pemain penuh. Masuk sebagai penonton" to "The player slots are full. Join as a spectator",
        "Slot pemain sudah penuh" to "The player slots are full",
        "Penonton sudah penuh" to "There is no room for more spectators",
        "Orang itu sudah tidak ada di room" to "That person is no longer in the room",
        "Permainan sedang berjalan" to "The game is running",
        "Hanya pemilik room yang bisa mengatur ini" to "Only the host can change this",
        "Penonton tidak memilih kerajaan" to "Spectators do not choose a kingdom",
        "Kerajaan itu tidak dibuka pemilik room" to "The host has not opened that kingdom",
        "Kerajaan itu sudah dipakai" to "That kingdom is already taken",
        "Di peta Nusantara tiap kerajaan muncul di tempat aslinya" to "On the Nusantara map every kingdom starts in its historical place",
        "Titik muncul itu tidak ada" to "That starting point does not exist",
        "Pemain memilih titiknya sendiri" to "Players choose their own starting point",
        "Pilih kerajaan dulu" to "Choose a kingdom first",
        "Pilih kerajaanmu dulu" to "Choose your kingdom first",
        "Titik itu sudah dipilih pemain lain" to "Another player has already chosen that point",
        "Peta itu tidak sah" to "That map is not valid",
        "Peta itu sudah tidak ada di server" to "That map is no longer on the server",
        "Banyaknya slot pemain tidak sah" to "The number of player slots is not valid",
        "Sudah ada {} pemain di room" to "There are already {} players in the room",
        "Pilih titik munculmu di peta dulu" to "Choose your starting point on the map first",
        "Belum ada pemain yang memilih kerajaan" to "No player has chosen a kingdom yet",
        "Perlu lawan: tunggu pemain lain atau tambahkan bot" to "You need an opponent: wait for another player or add a bot",
        "Peta ini hanya punya {} titik muncul. Kurangi botnya" to "This map has only {} starting points. Remove some bots",
        "Menunggu siap: {}" to "Waiting for: {}",
        "Terlalu cepat. Tunggu sebentar sebelum mengirim lagi" to "Too fast. Wait a moment before sending again",
        "{} masuk sebagai {k}" to "{} joined as {k}",
        "{} keluar" to "{} left",
        "{} dikeluarkan pemilik room" to "{} was removed by the host",
        "{} sekarang pemilik room" to "{} is now the host",
        "Peta diganti: {p}" to "Map changed: {p}",
        // index.js
        "Server sedang bermasalah" to "The server is having problems",
        "Belum berkenalan" to "Not signed in yet",
        "Sudah berkenalan" to "Already signed in",
        "Tidak sedang di room" to "You are not in a room",
        "Pesan tidak dikenal. Perbarui game kamu" to "Unknown message. Please update your game",
        "Peta itu sudah tidak ada" to "That map no longer exists",
        "Versi game ini tidak cocok dengan server. Perbarui game kamu" to "This version of the game does not match the server. Please update your game",
        "Tanda pengenal tidak sah" to "The device key is not valid",
        "Keluar dari room ini dulu" to "Leave this room first",
        "Room di server sudah penuh, coba lagi nanti" to "The server has no room left, try again later",
        "Kamu dikeluarkan pemilik room" to "The host removed you",
        "Room itu sudah tidak ada" to "That room no longer exists",
        "Versi game berbeda dengan room itu. Semua pemain perlu versi terbaru" to "Your game version differs from that room. All players need the latest version",
        "Room ini bermasalah dan ditutup" to "This room ran into a problem and was closed",
        // peta.js
        "Isi petanya rusak" to "The map data is damaged",
        "Perlu paling sedikit {} titik muncul" to "At least {} starting points are needed",
        "Titik muncul {} terlalu dekat dengan titik lain" to "Starting point {} is too close to another point",
        "Ada air di titik muncul {}" to "There is water at starting point {}",
        "Lahan di titik muncul {} terlalu sempit" to "There is too little room at starting point {}",
        "Kurang {k} di dekat titik muncul {}" to "Not enough {k} near starting point {}",
        "Ada titik muncul yang tidak bisa didatangi dari titik lain" to "Some starting points cannot be reached from the others",
        "Ada kampung yang terlalu dekat dengan titik muncul atau kampung lain" to "A village is too close to a starting point or another village",
        "Tunggu beberapa detik sebelum mengirim lagi" to "Wait a few seconds before sending again",
        "Judul peta paling sedikit 3 huruf" to "The map title needs at least 3 letters",
        "Isi nama pembuat petanya" to "Enter the name of the map's author",
        "Hanya pembuatnya yang bisa memperbarui peta itu" to "Only its author can update that map",
        "Peta yang sama sudah ada: {} oleh {}" to "The same map already exists: {} by {}",
        "Tempat peta di server sudah penuh" to "The server has no space for more maps",
        "Paling banyak {} peta per HP. Hapus yang lama dulu" to "At most {} maps per phone. Delete an old one first",
        "Server tidak bisa menyimpan peta, coba lagi nanti" to "The server could not save the map, try again later",
        "Hanya pembuatnya yang bisa menghapus peta itu" to "Only its author can delete that map",
    )

    /** Kata yang disisipkan server ke pesannya. */
    private val KATA = mapOf(
        "pemain" to "a player", "penonton" to "a spectator",
        "pohon" to "trees", "semak makanan" to "berry bushes", "emas" to "gold", "batu" to "stone",
    )

    private val LUBANG = Regex("""\{[kp]?\}""")

    // Yang seluruhnya tetap diperiksa lebih dulu, supaya tidak tertangkap pola yang longgar seperti "{} keluar".
    private val POLA by lazy {
        DAFTAR.sortedBy { LUBANG.containsMatchIn(it.first) }.map { (asli, inggris) -> Regex(asli.split(LUBANG).joinToString("(.+)") { Regex.escape(it) }) to inggris }
    }
}
