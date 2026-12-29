# Rancangan fitur: dari Age of Empires II, dengan rasa Nusantara

Permintaan pemilik 2026-12-26 23:39 WIB: apa saja dari Age of Empires II (AoE II) yang bisa diadaptasi dan belum ada padanannya di game, ditambah improvisasi Claude. Pemilik pribadi lebih suka Red Alert 2 dan Yuri's Revenge (RA2), jadi beberapa ide mengambil rasanya.

**Status: tahap 17 dan 18 selesai dan sudah dicoba. Pada 2026-12-27 11:45 pemilik memberi arah baru: seluruh Nusantara dengan banyak kerajaan, kapal, dan multiplayer; mode kampanye/kisah ditunda.** Tahap 19-21 di bawah adalah arah baru itu; usulan lama sesudahnya diberi nomor ulang. Tanda ★ = improvisasi, bukan dari AoE II. Angka hanya nilai awal.

## Keadaan sekarang (dicek di kode, build 202)

Sudah ada padanannya, jadi tidak diusulkan lagi: empat sumber daya, zaman, ladang, rumah dan batas penduduk, barak, perbaikan bangunan, lawan komputer bertingkat, minimap, simpan game, cheat.

Yang paling terasa kurang:
1. Satuan tempur hanya **satu jenis** (prajurit), jadi perang ditentukan jumlah, bukan pilihan.
2. Sriwijaya dan Melayu **berbeda rupa dan musik saja**; semua angkanya sama.
3. Naik zaman hanya menambah angka; tidak membuka satuan atau bangunan baru.
4. Dua ibu kota berjarak sekitar 50 petak di tenggara peta 180 x 180. **Dua pertiga Sumatera di utara tidak punya alasan untuk didatangi.**
5. Prajurit yang sedang berjalan tidak meladeni lawan, dan yang terluka **tidak pernah pulih** (kecuali sedikit saat naik zaman).
6. Seluruh peta dan lawan selalu terlihat; tidak ada pengintaian.
7. Hanya satu cara menang (merobohkan candi) dan layar akhirnya hanya menampilkan lama bermain.

## Tahap 17: pasukan dan komando
Didahulukan karena menara, gajah, pusaka, dan kisah semuanya bergantung padanya.

| Dari AoE II | Di game ini |
|---|---|
| Satuan saling mengalahkan | **Prajurit** (tombak dan perisai) mengalahkan **Pemanah**, Pemanah mengalahkan **Pendekar** (pedang, tanpa perisai), Pendekar mengalahkan Prajurit. **Gajah perang** kuat melawan kerumunan dan bangunan, tetapi lemah terhadap tombak Prajurit |
| Zaman membuka satuan baru | Kedatuan: Pemanah, Pendekar, dan Bengkel. Kemaharajaan: Gajah |
| Pandai besi | **Bengkel pandai besi**: bilah, perisai, perkakas; masing-masing dua tingkat |
| Titik kumpul | Ketuk barak atau candi, tekan **Kumpul**, lalu ketuk tanah, pohon, atau tambang: yang baru dilatih langsung ke sana dan bekerja |
| Kelompok pasukan | Tombol **Regu 1, 2, 3**: tahan untuk menyimpan, ketuk untuk memilih |
| Serang sambil jalan | Prajurit yang dikirim ke tanah kosong melawan musuh yang ditemui |
| Tombol warga menganggur | Tombol dengan jumlahnya; ketuk untuk melompat ke warga berikutnya. Tombol "Semua" dipisah: warga atau pasukan (sekarang tercampur) |

- ★ **Pangkat** (rasa RA2): prajurit yang mengalahkan 3 lawan menjadi *Hulubalang*, 7 lawan menjadi *Senapati*. Lebih kuat, bertanda emas di atas kepalanya, dan Senapati pulih sendiri. Pasukan lama jadi berharga, tidak asal dikorbankan.
- Prajurit pulih pelan di dekat candi atau istana.
- Dibagi dua: **17a** kendali, pulih, pangkat (hampir tanpa gambar baru); **17b** Pemanah, Pendekar, Gajah, bengkel.

## Tahap 18: pertahanan kota

| Dari AoE II | Di game ini |
|---|---|
| Menara | **Menara jaga** kayu yang memanah; lebih jauh bila diisi orang |
| Tembok dan gerbang | **Pagar kayu** lalu **benteng bata**, ditarik dengan jari dari titik ke titik; gerbang terbuka sendiri untuk kawan dan jalan tetap tersambung |
| Lonceng kota dan berlindung | ★ **Kentongan**: satu ketukan, semua warga, perempuan, dan anak masuk candi, istana, rumah, atau menara; ketuk lagi dan semua kembali ke pekerjaan semula |
| Biksu menyembuhkan | **Balai tabib**: menyembuhkan yang mendekat; **tabib** mengiringi pasukan (tahap 27) |

## Tahap 19: seluruh Nusantara (dipilih pemilik 2026-12-27, selesai di PR #5)
Satu peta berisi semua pulau besar dan sedang. Ukuran pulau **simbolis**: Jawa, Bali, dan pulau-pulau di Nusa Tenggara dan Maluku diperbesar supaya setiap kerajaan muat membangun kota; letak dan arahnya tetap menurut sejarah.

- Pemain memilih mode, kerajaan mana saja yang ikut, kerajaan sendiri, dan tingkat tiap bot. Tanah kerajaan yang tidak ikut dibiarkan kosong.
- Tiap kerajaan punya bangunan pusat, istana, rumah, pakaian, dan satu **kelebihan** sendiri.
- Kerajaan kalah saat bangunan pusatnya roboh; yang terakhir berdiri menang.

## Tahap 20: kapal (dipilih pemilik 2026-12-27, dibuat di cabang `claude/project-thread-5zhizx`)
Dermaga, perahu nelayan, jung pengangkut, lancaran, jung perang bercetbang, jalur laut, pendaratan, dan komputer yang berlayar. Semua kerajaan bisa saling mendatangi. Angkanya ada di README, bagian "Kapal".

Belum dibuat, untuk dipilih nanti: ★ **cukai selat** (dermaga di selat sempit memungut emas dari kapal yang lewat), dan padewakang Gowa (kora-kora Ternate sudah dibuat di tahap 21).

## Tahap 21: satuan khas (dipilih pemilik 2026-12-27)
Satu satuan khas tiap kerajaan, dilatih sejak zaman Kedatuan. Golongan menentukan untung-ruginya melawan satuan lain. Nama yang bertanda † dan **semua kemampuannya** adalah rekaan untuk permainan; yang lain dicari dasarnya lebih dulu.

| Kerajaan | Satuan | Golongan | Kemampuan | Dasar |
|---|---|---|---|---|
| Samudera Pasai | Pengawal Bandar † | prajurit | Tiap lawan bersenjata yang dikalahkan memberi 12 emas | Bandar lada dengan dirham emas |
| Melayu | Pengawal Batanghari † | prajurit | Di dekat bangunan sendiri kerusakan yang diterima berkurang 35% | Kota-kota di sepanjang Batanghari |
| Sriwijaya | Puhawang | pemanah | Melempar lembing; berenang secepat berjalan; lembingnya tidak tertahan lambung kapal | *Puhāwaŋ* (nakhoda) disebut di Prasasti Telaga Batu |
| Pajajaran | Prajurit Kujang † | pendekar | Tebasan pada lawan yang belum terluka dua kali lebih kuat | Kujang disebut di naskah Sanghyang Siksakandang Karesian |
| Mataram Kuno | Penggada | prajurit | Ayunan gadanya juga mengenai lawan di sebelah sasarannya | Arca Dwarapala bergada dan relief Prambanan |
| Majapahit | Bhayangkara | prajurit | Kawan di dekatnya menerima kerusakan 15% lebih sedikit | Pasukan pengawal raja yang dipimpin Gajah Mada muda (*Pararaton*) |
| Bali | Dulang Mangap | pendekar | Makin terluka, serangannya makin kuat, sampai 50% | Pasukan pengawal Dalem Waturenggong di Gelgel, disebut berkekuatan 1.800 orang |
| Selaparang | Pepadu | pendekar | Tiap pukulan jarak dekat yang ketiga ditangkis | Petarung peresean Sasak: rotan dan perisai kulit |
| Bima | Penunggang Jara | pendekar | Berkuda; sesudah berlari jauh, terjangan pertamanya dua kali lebih kuat | Kuda (*jara*) Bima |
| Umalulu | Penunggang Lembing | pemanah | Berkuda dan melempar lembing: penyerang jarak jauh tercepat | Kuda Sumba; adu lembing berkuda (pasola) berasal dari barat Sumba |
| Larantuka | Peledang | lancaran | Tempuling bertali: kapal yang kena melambat separuh | Perahu pemburu paus orang Lamaholot, berlayar anyaman pandan |
| Wehali | Meo | pendekar | Lawan di dekatnya menyerang 15% lebih lemah | Gelar pendekar perang di Timor |
| Tanjungpura | Penyumpit | pemanah | Damak beracun: sasarannya terus terluka beberapa saat | Sumpit Kalimantan |
| Negara Dipa | Pendobrak Ulin † | gajah | Regu pembawa balok ulin: merobohkan bangunan mulai Kedatuan, tahan panah, lemah melawan orang | Kayu ulin Kalimantan |
| Kutai | Prajurit Mandau † | prajurit | Mengalahkan lawan bersenjata memulihkan seperempat nyawanya | Mandau dan perisai kalawit; dari masa sesudah Mulawarman |
| Gowa | Tubarani | pendekar | Baju rantai: anak panah 45% lebih ringan | *Tubarani* = orang berani; sumpahnya (*angngaru*) di hadapan raja |
| Luwu | Panre Bessi | prajurit | Kawan di dekatnya menyerang 12% lebih kuat | Pandai besi Luwu dan besi berpamornya |
| Ternate | Kora-kora | lancaran | Kapal perang dayung yang juga mengangkut 6 orang | Kora-kora kesultanan di Maluku |
| Jailolo | Kapita † | pendekar | Selama terus bertarung, serangannya makin cepat, sampai 50% | Tari perang cakalele: parang dan salawaku |
| Sahulau | Pemburu Alifuru † | pendekar | Di dalam hutan kerusakan yang diterima berkurang 40% dan pulih sendiri | Orang Alifuru di pedalaman Seram |
| Onin | Pemburu Kasuari † | pemanah | Panahnya 60% lebih kuat pada lawan yang nyawanya tinggal separuh | Pemburu di Semenanjung Onin |

## Tahap 22: kampung merdeka, upeti, pedagang (dipilih pemilik 2026-12-28)
Memberi alasan keluar kota (gabungan dagang AoE II dan kilang minyak RA2 yang bisa direbut). Kampung netral memberi hasil terus-menerus kepada kerajaan yang dipihaknya: direbut dengan menempatkan pasukan, atau dirangkul dengan upeti tanpa perang. Pedagang dan kapal dagang membawa pulang emas dari sana; lawan bisa mencegatnya. Angkanya ada di README, bagian "Kampung dan pedagang".

Nama kampung diambil dari bandar, negeri, dan daerah yang dikenal dalam sejarah atau sampai sekarang, dan barangnya dari hasil daerah itu. Letaknya digeser seperlunya ke tanah lapang. **Besar hasilnya, kemudahannya, dan rupa kampungnya rekaan untuk permainan**, dan tidak semua nama itu sezaman dengan kerajaan-kerajaannya.

| Kampung | Dikenal karena | Hasil | Daerah |
|---|---|---|---|
| Haru | kemenyan | 20 emas tiap menit | Sumatera |
| Barus | kapur barus | 32 emas tiap menit | Sumatera |
| Tanah Datar | emas urai | 24 emas tiap menit | Sumatera |
| Muara Takus | bata candi | 28 batu tiap menit | Sumatera |
| Muaro Jambi | ramuan para biksu | pasukan yang terluka pulih 60% lebih cepat | Sumatera |
| Bengkulu | padi ladang | 45 makanan tiap menit | Sumatera |
| Pasemah | pawang gajah | pasukan gajah dan pendobrak 40% lebih murah | Sumatera |
| Lampung | damar | 20 emas tiap menit | Sumatera |
| Bangka | timah | 22 emas tiap menit | Sumatera |
| Kedah | tungku besi | menempa di bengkel 35% lebih murah dan lebih cepat | Sumatera |
| Tumasik | bandar singgah | 26 emas tiap menit | Sumatera |
| Banten | lada | 22 emas tiap menit | Jawa |
| Cirebon | terasi dan ikan asin | 45 makanan tiap menit | Jawa |
| Jepara | galangan kapal | semua kapal 30% lebih murah | Jawa |
| Pacitan | batu dan kapak batu | 28 batu tiap menit | Jawa |
| Madura | garam | 20 emas tiap menit | Jawa |
| Blambangan | padi | 45 makanan tiap menit | Jawa |
| Sambas | emas urai | 26 emas tiap menit | Kalimantan |
| Mentaya | rotan | 45 kayu tiap menit | Kalimantan |
| Tewah | kayu ulin | 50 kayu tiap menit | Kalimantan |
| Berau | sarang walet | 26 emas tiap menit | Kalimantan |
| Brunei | kamper | 28 emas tiap menit | Kalimantan |
| Belitung | besi | menempa di bengkel 35% lebih murah dan lebih cepat | Sumatera |
| Jembrana | kerbau | 42 makanan tiap menit | Bali |
| Bayan | padi bulu | 42 makanan tiap menit | Lombok |
| Seran | kayu sepang | 24 emas tiap menit | Sumbawa |
| Dompu | madu hutan | 42 makanan tiap menit | Sumbawa |
| Manggarai | kayu manis | 22 emas tiap menit | Flores |
| Ende | tenun dan kelapa | 40 makanan tiap menit | Flores |
| Lamalera | perahu pemburu paus | semua kapal 30% lebih murah | Flores |
| Kodi | kayu cendana | 24 emas tiap menit | Sumba |
| Amanuban | kayu cendana | 28 emas tiap menit | Timor |
| Lautem | lilin lebah | 22 emas tiap menit | Timor |
| Toraja | kerbau belang | 45 makanan tiap menit | Sulawesi |
| Kaili | kelapa | 42 makanan tiap menit | Sulawesi |
| Gorontalo | emas urai | 24 emas tiap menit | Sulawesi |
| Minahasa | beras | 45 makanan tiap menit | Maluku |
| Banggai | besi | menempa di bengkel 35% lebih murah dan lebih cepat | Sulawesi |
| Buton | pelaut dan pandai kapal | semua kapal 30% lebih murah | Sulawesi |
| Tidore | cengkih | 28 emas tiap menit | Maluku |
| Tobelo | sagu | 42 makanan tiap menit | Halmahera |
| Weda | damar | 45 kayu tiap menit | Halmahera |
| Bacan | cengkih | 26 emas tiap menit | Halmahera |
| Buru | minyak kayu putih | pasukan yang terluka pulih 60% lebih cepat | Seram |
| Ambon | cengkih | 26 emas tiap menit | Seram |
| Banda | pala | 36 emas tiap menit | Seram |
| Dore | bulu cenderawasih | 28 emas tiap menit | Papua |
| Asmat | kayu ukir | 45 kayu tiap menit | Papua |
| Baliem | ubi | 45 makanan tiap menit | Papua |
| Sentani | kapak batu | 28 batu tiap menit | Papua |
| Marind | sagu | 42 makanan tiap menit | Papua |
| Kepulauan Aru | mutiara | 30 emas tiap menit | Papua |

## Tahap 23: selat, padewakang, dan pagar komputer (dipilih pemilik 2026-12-28)
- **Cukai selat.** Sriwijaya menjadi besar karena menguasai Selat Malaka dan Selat Sunda serta memungut cukai dari kapal yang lewat. Di game, 29 selat yang dikenal namanya dilewati enam jalur dagang; 22 kapal saudagar asing (jung Cina dan dhow Teluk Persia) hilir mudik di sana. Dermaga di dalam 20 petak dari tengah selat memungut 20 emas dari tiap saudagar dan 8 emas dari kapal kerajaan lain, sekitar 20 emas tiap menit. Jalurnya, banyaknya kapal, dan besar cukainya rekaan.
- **Padewakang** (Gowa): kapal layar Makassar dan Bugis sebelum pinisi, yang berlayar sampai ke pantai utara Australia mencari teripang. Di game ia kapal dagang yang membawa 50% lebih banyak dan cetbangnya menembak sambil berlayar. Meriam di sisinya tercatat dipakai melawan perompak; angkanya rekaan.
- **Pagar komputer.** Sejak tingkat Sedang komputer memagari inti kotanya beberapa petak sekali, dengan gerbang di jalan dan tiap 11 petak; sejak Sulit pagarnya diganti benteng bata di Zaman Kedatuan.
- ~~Musik khas tiap kerajaan~~: dibatalkan 2026-12-29, game ini tanpa musik (prinsip pemilik).

## Tahap 26: tuah candi (dipilih pemilik 2026-12-28)
★ **Tuah candi** meniru senjata pamungkas RA2: terbuka di Kemaharajaan, terisi dalam 6 menit, dan **hitung mundurnya terlihat semua pemain**. Pemain memilih tempatnya di peta; sesudah dilepas ada aba-aba 4 detik supaya yang di sana sempat menyingkir. Bisa dimatikan sebelum bermain (bawaannya menyala).

Tuah membantu memenangkan pertempuran, bukan menjatuhkan kota: bangunan pusat dan datu paling parah tersisa satu nyawa.

| Jenis | Pengaruhnya | Kerajaan |
|---|---|---|
| Kutukan | lawan sejauh 7 petak menyerang 40% lebih lemah (menara juga) dan berjalan 30% lebih lambat, 30 detik | Sriwijaya *Kutukan Telaga Batu*, Wehali *Lulik Wehali*, Tanjungpura *Kabut Ipoh*, Sahulau *Bisik Nunusaku* |
| Amukan | kawanan liar menerjang jalur sepanjang 32 petak: orang kehilangan sekitar dua pertiga nyawanya, pagar jebol, bangunan lain rusak hampir separuh | Melayu *Amuk Gajah Rimba*, Bima *Derap Jara Mbojo*, Umalulu *Lari Kuda Sandel*, Kutai *Kawanan Waprakeswara* |
| Perisai | orang dan bangunan sendiri sejauh 8 petak hanya menerima 40% kerusakan, 30 detik | Gowa *Benteng Somba Opu*, Negara Dipa *Pagar Ulin Candi Agung*, Mataram *Penjaga Seribu Candi*, Pajajaran *Kabuyutan Pakuan*, Luwu *Pamor Sawerigading*, Selaparang *Tameng Rinjani* |
| Pemulihan | orang dan kapal sendiri sejauh 7 petak mendapat 72% nyawanya kembali dalam 12 detik, racun hilang | Majapahit *Sumpah Palapa*, Bali *Tirta Empul*, Jailolo *Orom Sasadu* |
| Badai | kapal lawan sejauh 7 petak kehilangan 80% nyawanya dalam 20 detik, orang 60%, bangunan 30%; semuanya melambat | Samudera Pasai *Angin Barat Samudera*, Ternate *Badai Gapi*, Larantuka *Arus Gonsalu*, Onin *Badai Teluk Berau* |

Kejadiannya rekaan, namanya punya dasar: Prasasti Telaga Batu dan ketujuh kepala naganya; Waprakeswara dan sedekah sapi di yupa Kutai; Sumpah Palapa di Pararaton; mata air Tirta Empul (abad ke-10); makan adat orom sasadu orang Sahu; Nunusaku sebagai asal-usul orang Seram; lulik (keramat) dalam bahasa Tetun; kabuyutan dalam Amanat Galunggung; dongeng seribu candi di Prambanan; pamor Luwu dan Sawerigading dari La Galigo; benteng Somba Opu; Gapi, nama lama Ternate; arus Selat Gonsalu di Larantuka; kuda sandel Sumba dan kuda Bima (*jara*). Kabut Ipoh, Pagar Ulin, Tameng Rinjani, Angin Barat, dan Badai Teluk Berau disusun dari kekayaan alam daerahnya.

**Komputer** memakai tuahnya di semua tingkat (Mudah lebih jarang menimbang dan menunggu gerombolan yang lebih besar): menyerang gerombolan atau kota yang sedang diserbunya, melindungi kota atau penyerbunya, atau memulihkan yang banyak terluka. Bila perang sudah berlarut, tuahnya disimpan untuk menembus kota lawan. Tingkat Sulit ke atas menyingkirkan pasukannya selama aba-aba.

## Tahap 27: telik sandi, anjing penjaga, dukun, dan tabib (dipilih pemilik 2026-12-28 dan 2026-12-29)
Diilhami mata-mata, anjing, dan Yuri di Red Alert 2, dengan nama dan aturan sendiri. Ketiganya saling mengunci: anjing menangkap telik sandi dan mengganggu dukun, sedangkan prajurit biasa mengalahkan anjing. Korbannya selalu diberi tahu, jadi tidak ada kerugian yang tidak jelas sebabnya.

| Satuan | Gunanya | Penangkalnya |
|---|---|---|
| ★ **Telik sandi** (barak, Kedatuan, paling banyak 3) | Tampak sebagai prajurit kerajaan yang didekatinya. Sekali pakai: mencuri 15% emas (paling banyak 250), menghentikan barak, dermaga, bengkel, balai tabib, atau menara 45 detik, atau mengintip kota 60 detik | Anjing (6 petak, seketika), menara (5 petak, 3 detik), pasukan yang disuruh memeriksanya (4 petak), pagar yang rapat |
| ★ **Anjing penjaga** (barak, Wanua, paling banyak 5) | Menerkam telik sandi, menggonggong bila ada penyergap yang obornya padam, membatalkan mantra | Semua pasukan; ia tidak mengejar lebih dari 10 petak dari posnya dan tidak bisa merusak bangunan atau kapal |
| ★ **Dukun** (balai tabib, Kemaharajaan, paling banyak 3) | Sesudah merapal 3,6 detik dari 4,5 petak, satu orang lawan berpindah pihak selama dukunnya hidup | Pemanah dan menara (jangkauannya lebih jauh), didatangi beberapa orang sekaligus, anjing, tabib, dan balai tabib: orang sejauh 6 petak dari balai tabib sendiri kebal |
| ★ **Tabib** (balai tabib, Kedatuan, paling banyak 3) | Orang sendiri sejauh 4 petak darinya kebal dari mantra; selama ia berhenti yang terluka pulih 1,5% tiap detik sesudah pertempuran reda; yang sudah dikendalikan bebas sesudah 5 detik didampingi, dan selama itu tidak saling menyerang dengan orang sekerajaannya | Diserang lebih dulu: ia lambat, tidak bersenjata, dan nyawanya sedikit. Tanpa dukun di pihak lawan, biayanya lebih baik untuk prajurit |

- Datu, sesama dukun, bangunan, kapal, dan orang yang sudah dikendalikan tidak bisa disihir. Rancangan awalnya menyebut biksu sebagai penangkal. Pemilik tidak menghendaki nama itu dan memilih **Tabib** (2026-12-29); di dalam kota tugasnya dipegang balai tabib.
- Yang membela diri dari penyamar punya satu petunjuk: prajurit yang berjalan sendirian ke lumbung dan tidak menurut saat diketuk.
- **Keseimbangan** (pertarungan percobaan antarkelompok kecil): dukun menguntungkan melawan gajah dan pemanah, seimbang di kelompok kecil, dan rugi melawan prajurit yang banyak. Anjing di garis depan merugikan pemiliknya. Tabib menghapus keuntungan dukun dengan biaya yang kira-kira sama (dua dukun dan tiga prajurit menang 14 dari 14 melawan tiga gajah, tetapi 0 dari 14 bila gajahnya didampingi tabib), sedangkan melawan pasukan tanpa dukun ia sedikit merugikan (menang 8 dari 14 melawan delapan prajurit yang ditambah tabib). Dukun yang didampingi cukup pasukan tetap menang.
- **Komputer:** Mudah tidak memakai semuanya. Sedang memelihara seekor anjing dan sesekali mengirim telik sandi. Sulit dan Sangat Sulit menambah anjing, memakai dukun, mengincar dukun lawan, dan mencurigai prajurit asing yang berlama-lama di dekat pasukannya. Begitu mengenal dukun lawan, Sulit melatih seorang tabib dan Sangat Sulit dua; tabibnya mengiringi gelombang dan mendatangi orangnya yang disihir.
- Telik sandi (juga *telik*) adalah sebutan Jawa untuk mata-mata. Angka dan kejadiannya rekaan.

## Tahap 24: kabut, malam, dan musim (dipilih pemilik 2026-12-28)
- **Kabut perang** seperti AoE II: yang belum didatangi gelap, yang sudah ditinggalkan meredup dengan bangunan yang pernah dilihat. Letak semua kerajaan dan kampung tetap tertulis di peta besar, sebab pemain memilih lawannya sendiri dari sana. Komputer memakai kabut yang sama: ia hanya menyerang yang pernah dilihatnya. Bisa dimatikan sebelum bermain.
- ★ **Malam mengubah perang**: jarak pandang menyusut menjadi 65%, dan pasukan berobor terlihat dari jauh. Pasukan bisa **memadamkan obor** untuk menyergap: baru ketahuan dalam 3 petak atau di dekat obor dan menara lawan, serangan pertamanya 50% lebih kuat, tetapi berjalan 20% lebih lambat. Komputer Sulit ke atas ikut memakainya.
- ★ **Harimau** keluar dari hutan sejak malam kedua dan mengincar warga yang masih di luar. Takut api dan pasukan. Tidak lebih dari satu untuk tiap kerajaan dalam semalam.
- **Rusa** (AoE II): dua kawanan di sekitar tiap kota, 120 makanan seekor. Lari bila diserang, dan berkembang biak selama masih tersisa sepasang.
- ★ **Musim hujan dan kemarau**, dua hari permainan masing-masing: di musim hujan sawah dipanen 35% lebih cepat, tetapi sungai meluap sehingga berenang jauh lebih pelan dan terluka. Jembatan menjadi rebutan.
- Belum dibuat: nelayan yang mencari ikan di sungai. Perahu tetap hanya berlayar di laut.

## Tahap 25: cara menang lain (dipilih pemilik 2026-12-28)
**Ditunda atas permintaan pemilik:** Kisah Nusantara (2026-12-27) dan Mahligai Agung (2026-12-28).

- ★ **Lindungi Datu** (mode raja AoE II), pilihan sebelum bermain yang bawaannya mati. Tiap kerajaan punya satu datu: 320 nyawa (+80 tiap zaman), daya 15, dan pasukan sejauh 6 petak darinya menyerang 20% lebih kuat. Bila gugur, kerajaannya runtuh. Ia bisa berlindung di bangunan pusat atau menara, tetapi dari sana tidak menyemangati siapa pun. Komputer menahannya di dekat pusat kota, menyembunyikannya saat lemah atau kalah jumlah, dan mengincar datu lawan yang terlihat.
- Sebutan penguasa mengikuti daerahnya: Sultan (Pasai), Maharaja (Melayu, Dipa, Kutai), Dapunta Hyang (Sriwijaya), Prabu (Pajajaran), Rakai (Mataram), Sri Maharaja (Majapahit), Dalem (Bali), Datu (Selaparang, Luwu), Sangaji (Bima), Maramba (Umalulu), Raja (Larantuka, Tanjungpura, Onin), Liurai (Wehali), Somba (Gowa), Kolano (Ternate, Jailolo), Latu (Sahulau). Pakaian dan mahkotanya rekaan yang diilhami arca dan pusaka daerahnya; payung kebesaran dipakai semua.
- **Layar akhir**: grafik kekuatan dari awal sampai akhir (paling banyak empat garis berwarna, selebihnya kelabu), hasil bumi, lawan yang dikalahkan, orang yang gugur, bangunan yang dirobohkan, kampung, dan gelar menurut yang paling menonjol (Senapati Agung, Penakluk Kota, Saudagar Agung, Pengayom Kampung, Pembangun Negeri, Pengisi Lumbung, Penakluk Harimau, Bayangan Malam, Pemersatu Nusantara, Cakrawartin).
- Perang komputer yang berlarut (lebih dari 25 menit, tingkat Sulit ke atas): penyerbunya berkumpul dulu di luar kota lawan, gajahnya diperbanyak, dan emas yang menumpuk dibelikan makanan dan kayu di pasar. Tanpa ini sebagian perang setara tidak pernah selesai.

- **Kisah Nusantara** (kampanye): dipilih dari peta Nusantara yang sekarang baru satu wilayahnya bisa dimainkan. Usulan babak:
  1. *Perjalanan Jaya* (abad ke-7): membawa 1.312 orang (diperkecil) lewat darat dan mendirikan kota, dari Prasasti Kedukan Bukit.
  2. *Air Sumpah*: menumpas datu yang berkhianat, dari Prasasti Telaga Batu.
  3. *Badai dari Seberang* (1025): bertahan dari serbuan Chola ke Palembang.
  4. *Pamalayu* (1275): sebagai Melayu, menghadapi atau merangkul utusan Singhasari.
- **Mahligai Agung** (keajaiban dunia AoE II): bangunan raksasa; bertahan 10 menit setelah berdiri berarti menang.

## Usulan unit baru (dipilih pemilik 2026-12-29: semuanya, berurutan)
Paket 1, 2, lalu 3; pemilik mencoba tiap paket di HP sebelum paket berikutnya. Paket 1 didahulukan karena menutup celah terbesar: tidak ada satuan darat yang menembak lebih jauh daripada menara (pemanah 5 petak, menara 6 atau 8), dan kuda hanya dimiliki Bima dan Umalulu.

| Paket | Satuan | Kelas dan serangan | Gunanya | Penangkalnya |
|---|---|---|---|---|
| 1 | **Penunggang kuda** | berkuda, jarak dekat | menyerbu ladang, pedagang, pemanah, dan cetbang, lalu pergi | prajurit, pagar |
| 1 | **Pembawa tameng** | infanteri berat, pelindung | orang di belakangnya menerima 40% lebih sedikit luka dari panah dan menara | pendekar, gajah |
| 1 | **Juru api** | perusak, api | bangunan terbakar beberapa saat; lebih ganas di kemarau, cepat padam di musim hujan | semua pasukan; bata tidak terbakar, warga memadamkan |
| 1 | **Cetbang darat** | mesin kepung, ledakan jarak jauh | menembak 9 petak; dipasang 3 detik dulu, tidak bisa menembak yang dekat | kuda, pendekar, sergapan malam |
| 2 | **Juru bedil** | jarak jauh, menembus | lambat tetapi keras, tidak tertahan perisai atau tameng; lebih lama mengisi di musim hujan | pendekar, kuda, pemanah |
| 2 | **Juru ranjau** | pendukung, jebakan | ranjau bambu yang tidak tampak lawan; terutama untuk kuda dan gajah | anjing penjaga; jumlahnya terbatas |
| 2 | **Pedati perbekalan** | logistik, tidak bersenjata | lumbung berjalan, dan pasukan di dekatnya pulih jauh dari kota | kuda, juru api |
| 2 | **Pembawa panji** | pendukung, penyemangat | pasukan di dekatnya 15% lebih cepat dan tidak bisa dilemahkan; melambat bila panjinya jatuh | pemanah, juru bedil |
| 3 | **Rakit api** | kapal sekali pakai, ledakan api | ditabrakkan ke kapal atau dermaga, membakar sekitarnya | lancaran |
| 3 | **Perahu penyergap** | kapal ringan, menaiki kapal | merebut kapal dagang, jung kosong, dan kapal perang yang luka parah | lancaran, jung yang berisi pasukan |

- **Angka yang dicoba** (salinan kode, satu pertarungan tiap pasangan, modal sekitar 1.500, Kemaharajaan): kuda nyawa 66+18, serangan 8+2, jeda 0,92, laju 1,58, seharga 130; tameng 95+28, 5+1, 1,5, 0,8, seharga 105; bedil 40+11, 22+5, 3,4, 0,86, jangkauan 5, seharga 115. Pengali: prajurit ke kuda 1,75; kuda ke pemanah, bedil, dukun, dan tabib 1,5; pemanah ke tameng 0,4; pendekar ke tameng 1,5; bedil ke prajurit dan gajah 1,25. Kuda menang atas pemanah (sisa 32%) dan kalah dari prajurit (76%); 4 tameng dan 13 pemanah menang atas 18 pemanah (63%) dan kalah dari prajurit (57%); 9 prajurit dan 7 bedil menang atas 6 gajah (28%) dan kalah dari pendekar (48%). Tujuh lainnya belum dicoba.
- Angka satuan lama tidak diubah. Bima dan Umalulu melatih kudanya langsung di barak dan lebih kuat; kerajaan lain perlu bangunan baru, **Kandang Kuda**. Cetbang darat baru ada di Kemaharajaan supaya pendobrak Negara Dipa tetap yang pertama. Barak sudah bertombol tujuh, jadi sebagian besar satuan baru dilatih di bengkel, pasar, dan dermaga.
- Kemampuan dan angkanya rekaan. Dasar namanya: gajah, kuda, dan sekitar empat ratus pedati di Nagarakretagama pupuh 18; cetbang beroda di Istana Panembahan Matan; *bedil tombak* di Jawa (1413); ranjau bambu yang dicatat Marsden di Sumatera; *tunggul* pasukan Jayakatwang di Prasasti Kudadu (1294); rakit api Palembang di masa Sultan Mahmud Badaruddin II; Orang Laut yang menjaga jalur kapal Sriwijaya. Juru api sepenuhnya rekaan.
- Cadangan: juru kubu (kubu sementara di dekat kota lawan), gajah bertandu, pawang, pemanjat pagar.

## Ditunda atas permintaan pemilik (2026-12-28)
- **Pusaka** (relik AoE II): tiga pusaka di reruntuhan candi. Dibawa ke candi sendiri, menghasilkan emas; memegang ketiganya selama 5 menit berarti menang.
- ★ **Sumpah setia** (pengganti biksu yang mengubah kubu): dari Prasasti Telaga Batu, tempat air sumpah dialirkan di atas batu lalu diminum. Prajurit lawan yang hampir gugur di dekat biksu bisa menyerah dan bersumpah setia, bukan berpindah kubu begitu saja.
- Bangunan keajaiban (Mahligai Agung). Musik khas tiap kerajaan dibatalkan 2026-12-29: game ini tanpa musik.

## Sengaja tidak diambil
- ~~Main bersama lewat internet~~: diminta pemilik 2026-12-27, dikerjakan di cabang `claude/project-thread-x0rmj8`.
- Pohon teknologi panjang: terlalu rumit di layar HP. Tiap bangunan paling banyak empat pilihan.
- Menanam ulang ladang dengan tangan: di sini sudah otomatis, lebih enak.

## Catatan teknis untuk pelaksana
- `Warga.prajurit` (Boolean, dipakai di 36 baris) diganti jenis satuan. Di `Permainan.simpan` nilainya sudah ditulis 0/1, jadi bisa diperluas menjadi kode jenis + 10 x pangkat tanpa menaikkan `VERSI_SIMPAN`. Jenis bangunan baru ditambahkan di akhir enum.
- `Komputer` harus memakai setiap fitur di tahap yang sama. Komputer sekarang melihat semua pasukan pemain; sesudah ada kabut harus diputuskan apakah ia ikut terbatas.
- Satu satuan baru untuk dua kerajaan sekitar 144 gambar jalan dan 192 gambar serang, sekitar 4 MB (ukuran prajurit sekarang), dibuat lewat `tools/buat_gambar.py`.
- Anak panah dan pemulihan dihitung di `inti/` dengan uji. Keseimbangan satuan diperiksa lewat simulasi sebelum diserahkan.

## Sumber
- AoE II: [Wikipedia](https://en.wikipedia.org/wiki/Age_of_Empires_2), [Harbor](https://ageofempires.fandom.com/wiki/Harbor_(Age_of_Empires_II)). RA2: [Wikipedia](https://en.wikipedia.org/wiki/Red_Alert_2), [bangunan yang bisa direbut](https://cncnz.com/games/yuris-revenge/new-tech-buildings/).
- Sejarah: [Kedukan Bukit](https://en.wikipedia.org/wiki/Kedukan_Bukit_inscription), [Telaga Batu](https://en.wikipedia.org/wiki/Telaga_Batu_inscription) (memuat *senāpati*, *puhāvam* atau nakhoda, pembuat senjata, dan pedagang), [Sriwijaya](https://en.wikipedia.org/wiki/Srivijaya) (kapur barus, gaharu, gading, timah, emas; cukai kapal; tambang emas Melayu; serbuan Chola 1025), [Pamalayu](https://en.wikipedia.org/wiki/Pamalayu).
- Satuan khas: [peledang Lamalera](https://en.wikipedia.org/wiki/Paledang) (layar anyaman pandan, tempuling bambu bertali), [kora-kora](https://en.wikipedia.org/wiki/Kora_kora) (cadik berpendayung, panggung prajurit), [pasola](https://en.wikipedia.org/wiki/Pasola) (lembing berkuda, Sumba Barat), [sejarah militer Indonesia](https://en.wikipedia.org/wiki/Military_history_of_Indonesia), Dulang Mangap di [jurnal IPS Mahadewa](https://ojs.mahadewa.ac.id/index.php/socialstudies/article/view/452). Rupa dan warnanya rekaan yang diilhami pakaian dan senjata daerahnya.
- Rekaan, bukan catatan sejarah: Hulubalang sebagai pangkat, gajah perang Sriwijaya, Pengawal Batanghari, amuk gajah, dan pembagian hasil tiap kampung.
