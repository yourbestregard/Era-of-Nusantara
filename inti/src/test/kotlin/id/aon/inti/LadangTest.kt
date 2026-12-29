package id.aon.inti

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Ladang: satu bangunan untuk tanaman dan hewan, yang hasilnya naik sendiri tiap zaman. */
class LadangTest {
    private fun baru(zaman: Zaman = Zaman.WANUA) = Permainan(Sumatera.buat(), modalKayu = 500).also { it.pihak[PEMAIN].zaman = zaman }

    private fun milik(kerajaan: String) = Permainan(Nusantara.buat(), Susunan(listOf(Peserta(kerajaan, Kendali.MANUSIA)), bantuOtomatis = false, aturan = Aturan.POLOS), modalKayu = 500)

    private fun maju(p: Permainan, detik: Float) = repeat((detik * 20).roundToInt()) { p.perbarui(0.05f) }

    /** Ladang yang langsung jadi di dekat candi, digarap [banyak] warga. */
    private fun ladang(p: Permainan, banyak: Int = 4): Bangunan {
        val warga = p.warga.filter { !it.prajurit }.take(banyak)
        val (x, y) = p.letakTerdekat(JenisBangunan.LADANG, p.candi.x + 5, p.candi.y)!!
        val b = p.suruhBangun(p.pihak[PEMAIN], JenisBangunan.LADANG, x, y, warga)!!
        b.kemajuan = b.jenis.lamaBangun
        p.suruhGarap(warga, b)
        p.perbarui(0.05f)
        return b
    }

    private fun hasil(p: Permainan, detik: Float): Int {
        val awal = p.stok(Sumber.MAKANAN)
        maju(p, detik)
        return p.stok(Sumber.MAKANAN) - awal
    }

    @Test fun hanyaAdaSatuBangunanMakanan() {
        assertEquals(listOf(JenisBangunan.LADANG), JenisBangunan.values().filter { it.ladang })
        assertEquals(listOf(Ternak.AYAM, Ternak.DOMBA, Ternak.KERBAU), Zaman.values().map { it.ternak })
    }

    @Test fun hasilNaikTiapZaman() {
        val hasil = Zaman.values().map { z -> baru(z).let { p -> ladang(p); hasil(p, 300f) } }
        assertTrue(hasil[1] > hasil[0] * 1.1f && hasil[2] > hasil[1] * 1.1f, "$hasil")
        assertEquals(Zaman.values().map { it.isiLadang }, Zaman.values().map { z -> ladang(baru(z)).isiPenuh })
    }

    @Test fun ladangLamaIkutNaikZaman() {
        val p = baru()
        val b = ladang(p)
        maju(p, 40f)
        assertEquals(Ternak.AYAM, b.kawanan!!.jenis)
        val sisa = b.isi
        val terbuka = b.kawanan!!.pintu
        for (k in b.kawanan!!.ekor) k.diLuar = false
        p.pihak[PEMAIN].zaman = Zaman.KEDATUAN
        p.perbarui(0.05f)
        assertEquals(Zaman.KEDATUAN.isiLadang, b.isiPenuh)
        assertTrue(b.isi in sisa + 190..sisa + 200, "$sisa menjadi ${b.isi}")
        assertEquals(Ternak.DOMBA, b.kawanan!!.jenis)
        assertEquals(terbuka, b.kawanan!!.pintu)
    }

    @Test fun hewanYangDiLuarPulangDuluSebelumBerganti() {
        val p = baru()
        val b = ladang(p)
        maju(p, 5f)
        b.kawanan!!.ekor[0].diLuar = true
        p.pihak[PEMAIN].zaman = Zaman.KEDATUAN
        p.perbarui(0.05f)
        assertEquals(Ternak.AYAM, b.kawanan!!.jenis)
        b.kawanan!!.ekor[0].diLuar = false
        p.perbarui(0.05f)
        assertEquals(Ternak.DOMBA, b.kawanan!!.jenis)
    }

    @Test fun ladangKosongTetapBerhewanDanDiisiLagi() {
        val p = baru()
        val b = ladang(p)
        b.isi = 1
        var kosong = false
        repeat(20 * 90) {
            p.perbarui(0.05f)
            kosong = kosong || b.kosong
            assertTrue(b.kawanan != null)
        }
        assertTrue(kosong && b.isi > 0, "tidak diisi lagi")
    }

    @Test fun satuDariTigaPenggarapMengurusHewan() {
        fun diKandang(banyak: Int): Float {
            val p = baru()
            val b = ladang(p, banyak)
            var kandang = 0
            var semua = 0
            repeat(20 * 200) {
                p.perbarui(0.05f)
                for (w in p.warga) if (w.bekerja && w.ladang === b) { semua++; if (ternakDiurus(w, b) != null) kandang++ }
            }
            return kandang.toFloat() / semua
        }
        assertEquals(0f, diKandang(1))
        assertTrue(diKandang(4) in 0.12f..0.5f, "${diKandang(4)}")
    }

    @Test fun kelebihanKerajaanBerlakuDiLadang() {
        val umalulu = DaftarKerajaan.dari("umalulu")!!.kelebihan
        assertEquals((Zaman.WANUA.isiLadang * umalulu.isiLadang).roundToInt(), ladang(milik("umalulu")).isiPenuh)
        assertTrue(umalulu.isiLadang > 1f)
        // Lama bekerja untuk sepikul penuh.
        fun detikSepikul(kerajaan: String): Float {
            val p = milik(kerajaan)
            val b = ladang(p, 1)
            val w = p.warga.first { it.ladang === b }
            var kerja = 0f
            while (w.muatan < p.pihak[PEMAIN].zaman.pikulan && p.waktu < 100f) {
                p.perbarui(0.05f)
                if (w.bekerja) kerja += 0.05f
            }
            return kerja
        }
        val biasa = detikSepikul("melayu")
        for (k in DaftarKerajaan.semua.filter { it.kelebihan.panen > 1f }) {
            assertTrue(abs(biasa / detikSepikul(k.kode) - k.kelebihan.panen) < 0.03f, "${k.nama}: ${detikSepikul(k.kode)} dari $biasa")
        }
        val ternate = milik("ternate")
        ladang(ternate)
        val emas = ternate.stok(Sumber.EMAS)
        val makanan = hasil(ternate, 120f)
        assertEquals(makanan / 5, ternate.stok(Sumber.EMAS) - emas)
    }

    /** Lima bangunan makanan di simpanan versi 16 menjadi ladang yang utuh dan sama penuhnya. */
    @Test fun simpananLamaMenjadiLadang() {
        val berkas = java.util.zip.GZIPInputStream(java.util.Base64.getDecoder().decode(VERSI_16).inputStream()).readBytes()
        val isi = Simpanan.baca(berkas)!!
        val q = Permainan(Sumatera.buat(), isi.susunan)
        assertTrue(q.pulihkan(isi.data))
        val milikku = q.bangunan.filter { it.pihak == PEMAIN && it.jenis.ladang }
        val penuh = q.pihak[PEMAIN].zaman.isiLadang
        // Kebun, sawah, peternakan, kandang ayam, kandang domba, sawah, dan kebun yang belum jadi.
        assertEquals(listOf(142 to 139, 152 to 139, 140 to 145, 145 to 151, 149 to 151, 153 to 151, 146 to 136), milikku.map { it.x to it.y })
        val bagian = listOf(120 / 200f, 190 / 350f, 650 / 750f, 190 / 300f, 440 / 540f, 350 / 350f)
        for ((b, f) in milikku.zip(bagian)) {
            assertEquals((penuh * f).roundToInt(), b.isi)
            assertTrue(b.selesai && b.nyawa == b.nyawaPenuh && b.isiPenuh == penuh, "${b.x},${b.y}: ${b.nyawa}/${b.nyawaPenuh}")
        }
        assertTrue(!milikku.last().selesai && milikku.last().kemajuan < milikku.last().jenis.lamaBangun)
        // Bangunan lain tidak tergeser nomornya.
        assertTrue(q.bangunan.any { it.jenis == JenisBangunan.RUMAH && !it.selesai && it.x == 157 && it.y == 151 })
        val penggarap = q.warga.filter { it.ladang != null }
        assertTrue(penggarap.isNotEmpty() && penggarap.all { it.ladang in milikku })
        // Hanya kandangnya yang berpagar, juga di bekas sawah.
        for (b in milikku.dropLast(1)) {
            assertTrue(!q.peta.tembusPagar(b.x, b.y, b.x, b.y - 1) && q.peta.tembusPagar(b.x, b.y + 1, b.x, b.y + 2), "${b.x},${b.y}")
        }
        // Tidak ada yang menembus pagar atau tertahan, panennya jalan terus, dan simpanan barunya sama persis.
        val sebelum = HashMap<Warga, Pair<Int, Int>>()
        val makanan = q.stok(Sumber.MAKANAN)
        repeat(20 * 120) {
            q.perbarui(0.05f)
            for (w in q.warga) {
                val kini = w.x.toInt() to w.y.toInt()
                val lalu = sebelum.put(w, kini) ?: continue
                if (abs(lalu.first - kini.first) <= 1 && abs(lalu.second - kini.second) <= 1 && lalu != kini && (lalu.first == kini.first || lalu.second == kini.second)) {
                    assertTrue(q.peta.tembusPagar(lalu.first, lalu.second, kini.first, kini.second), "menembus pagar $lalu ke $kini")
                }
            }
        }
        assertTrue(q.stok(Sumber.MAKANAN) > makanan, "tidak ada panen")
        assertTrue(milikku.dropLast(1).all { it.kawanan?.jenis == q.pihak[PEMAIN].zaman.ternak })
        val r = Permainan(Sumatera.buat(), isi.susunan)
        assertTrue(r.pulihkan(q.simpan()))
        assertEquals(q.cap(), r.cap())
    }

    private companion object {
        /** Simpanan sungguhan dari build 322 di peta Sumatera, dengan kelima bangunan makanan lama (gzip, base64). */
        const val VERSI_16 = "H4sIAAAAAAAC/8VaDXAUx5V+0zMMy7IsYiUWgbHBcuAcnACRHJ+Dbe3sbAIUxXE2dsmYUikumShOQi6+c92Vr/JzG8zpBF4LgWVAe2tJUcDRYZlSMEWIQQgrIGSxkmWQsRA64BJFUTnE" +
            "hzGWQALr3uvekXalbdmuDHUrzbw33a9ff1+/7p7umek+OFDqmKsDBH0AYOA/HhpomqdH6VZOKR/i0a40KFfwQANXp9KsdPDrDxQN4PGhj80P65S5vayXJSuSYE/GyvrIvrKgG101tjCm" +
            "4V90Ahc9LF5cFGJ/hka/HhYvzrO07ZtUbfjk4amnvkDq+YSaO1jahjBmWyfXF0jVeWrl5LQbezDBOulpG19DzTrpvFJh2spuhSk4e4Pqzk3qxrD66R618DUV+O/ijEuTIKKJ4MYfEKzH" +
            "EwWUn54xAS77RRnY5YgpLiGC9bNalVblPMZ29F+vAnE/L7zKKhkwdkcjBrxLacJ+cEQZ2ydYx33xxUBJvGBcsmoWRl+Q0Y0dpxNLtSX1dUR5UqvE3lvp/wx3lWzX53KXr38ed44I205M" +
            "4bFeTHgmzvqyksTcWRszzzmIkWmKM7/Bkpi7drIqbr7m8IS4wKBBqXOsOXv/xktvT+DqbzOPN7REV/rweIjB29EQjmW40BJ9SNMgV8sy9vzsbw1KX4lnPStLpWzo2nPBp5045bMM/rXg" +
            "VR/o4K5iezmItVfVxAZJhpl11RX1TeLq8ug7CMJFILCTMThK/W1LWVk2OGDlgonG0Ucn+TT2vYIeH2O7TqUa6/4y1dAsMFYCQPV+5gTn215fwQ8W+nTmhof9vCry6xMx1aAlGq2jNB1a" +
            "oyFKXZiV5cPp65unphptjYVH3GSBTTHs38ooKzvrw/Ipe2Ikczu0xMBc1pOQfOFXf9g3hau/zmxpqG9c7Fv20aYjTvZ0QYGPTILZOH/Ww+DJaB0Wv3vGl42Lf/ctw82+UzDfYClPZq03" +
            "IgPzjPVNf2OU1C/0pf80y3hw4uv1x6YtNhw/La3PXeM2Kp940WdhbRGUUK4kvz6XlWEZWgUtR5ZjqyKOGdjhf+7zdX/pSr0DFmU9ipF3W346v+owUmYvOlpz4JoPLlTWXfyvDKNyyT1H" +
            "Uu79F+Ph956tz33GMHb2TjtqOViFjYssnftijZY3ujdTdx079N6MmT9dqX/2uHfsYiXc+vu97F4K5rBBiZrEPI2XgeD0QOXlaQGATADdcn703yxruvGIVCWxZj4NjoEUTA3wQyQoVpYD" +
            "tKcytpsuqg2CHjy8wi44A4+0mKS89FjeTC4Zlq2J3mcmVgWXHjnoi6+aJTaIc95L3sC8l9JsI5UmIcW6r/ynqY0GT2gOR+ePBl2z7E5jHNCurgUzA10LPAI0++tBe5KCdgKbk/oL0yFa" +
            "mGxmxSIxKxaJ2zgZBW3dWQ+MJrFnYpp/HBJu4cJpG4lUAWo0Ceb8n5xfmqCkMegYekh4ZCD5jQaZ8m771MCie1Js7fOeMSBdoE9jLaYOwamYj7UF3XjgSAtO4ZJQNZbd9I9C6914crxu" +
            "4vn6y6K4nX17TAszFzhWdEepb0+JA50iA336xczxusVKap+LA17bQE8XLTqqxd2gDS76tekW/XpG3AyTGjfjTA8MdytrYMdmJYbdKbdg7ujutKXhk+xxyK0iF48O2kmuJTqGHN7FtbrU" +
            "Q9SdLFIWyWnDs44TXKMH7MSayHjd6eFH/sMr3NgGPjxz2pjIpIDju2UnqTt54+Z6AXpvmTIa9Jay6+OBXv38fG/g+flpNoIuKBgDmqUA+8q0JrppeUfdpGYERojE695hUl6A0aTKf/SK" +
            "lBSuoKByThNP+CIbjlE/3G/sY7K/eEMd2nHRzhhLj99vxG8408bfaWhijJxRLqEXmB2/NYj3gnsM7/ibgpijVqXvMxzlp38eRx4at7MA3sNWum7y/gF/df8Y9pbYqZXhG5wCn/3DLf+I" +
            "GRacDfC+rSDfvwUg78Cp3VaQp28ByLkiQIO2hnvQZpAZwm2/rSD7bQSJow++JHoRcX/Otj45aDPI+aIX9dsG8vQtaMm7Bfd+W1vSbpALBPdBW1vS1oEDUL3rnfc1xQEN7AD7dlbEhGq2" +
            "kSvsmnJV4coxZRtPudvEgl8p774zUN6NmxmaYZNwGqno860N5uI9fXYgCaeSqJcWNBmxLdNdXEo4km2i6xGzOj1ktESj2Yk1B+uJzUIIzglcPDHDNjZ3iY3eGDauLfPuNxnVRisZCQuy" +
            "kbEoMP4sZbGY6i2qvc02FndKYqKtvekxnYIl5vPYWPL2mLwjJufIWJIPGcuJSz6Sssy0/NrZ825LxvJMYLopG008T4I+4iiQor+3vYZ62ZBpF3paJ7Mk6B05P2v2O8SWA2ujNbMlgxBb" +
            "X4MsNlRWwo75wl1SdveJ9TuzLTbkTU02jiZcvV0aG54nQd+67wEp+vvzcOucNwC2ok8WG/aPf++kWYD2MoosBmQjY/HC1gtSFkuo3l2/0gK3uodpumfIzwTLCTIWZCNj8d38r0pZPEi9" +
            "857IFbvGCV8Nf5Lknqn9/Lm7ae9JUce7MJdkN2SOyP6YvB6Tg6aELfmSsNVyDz0lZZvN64a/2Ma2X8LWtazoG9Jxw/Mk6E395z4ZeuM3zddirWQf+o+ToIdX5z2I9x0eh/7YGohY3ozZ" +
            "D5kjMfxIFiPyIWO5fcYvpTHi9bTdbx/LmxKWWo/iN3WRf32k53FW0p5HZWSsFk6ukrL6Zr7juPnOjx12zRZwApE6kswW+ouz7sJ1HByP5f8O5STZrEG2Ejb6D5v3S9ksBXjLpNnILjZv" +
            "S9g4nz2bLh1HPE+C/pG3BrJl6JcDnLQdvTPZ3fPCCk2KnudJ0EcWvyxt+xUFPSdj9dmD/jjvIUlWNgPXu3FlA1ZtJCcHBFuSJ7iUsKOyMnaTGw5L2T0p1uy323ZXzZDsEPTSjZ2GLDY8" +
            "T7LqhKHFRpjeYSdBn8/v4nxGucWrzkPm61L0PE+yFlh231afDP26kbvvrb2/aOVDF6ToeZ5khh0oPiZt+wLqkf0DE2/5DOv60+42Qxf5VBuNHz0mpeszKiMbD+vOvZuU1XDQ8uI9JVw9" +
            "nfAY/PuJ7wzZmnGu1o5zlSu/+n/6Xf73w7WTKKx8XzUloH3rrckm3BzyGfQpzCBzNh0yYk3KX0umBrRFgS+b8LWsLJ6+vue3RuwFBea1rNQDrmdz/aZjR9k3KH/vNfZPTacNTTzb4e8G" +
            "UwOOs+t+YcKJ6Hru4YEf7a7TQXFa/oX0xL0GtV6LTuUHi2F1BrSTaUWmTl+fkJ/ueT8xHEzU4w68+J4n4DozbYsJx6NRXk9b28LDTlAccv8pw/5pdsCZe53xsglfz3rDR+XPFqYaLvQP" +
            "7Er1OdP9eK/pLlk2xYTW6GyckFljPRtspi9lFOzB/41j80+mkH+MyT+YuGHo7zTLHP9r6utmPm7CxehOPzAFS/740/o6bEU3wFmTVn5CfhyTn8QkjXrr8Z71VDf2TJId/P15c/ntfzTd" +
            "W38404S9Zd+zMN04VKfROyS4wLHQ47wW7lP7wT+UmHqk7Cxnd0d2kU+nKDGq63rqR6aWlvm8xU4B4oatyyxkwu7N36CfgipspfPRXG53yLWrDlvZlYj4ujnysNx69vduTL7D16Xkj3L+" +
            "bLLqDzaY+lMFS3nUfjKz3cdbnX99tOrJLNyNpWiOPTvUY6Vq11b1arGqu/BqW1gdiKjXImpfRL0aUR9LwYxQSN0cUotCamFIjWxSw5vo870cF+b0FavXitWBYrU0pNZsUtekYJGuCrWz" +
            "Qu2oUM9UqO0V6qUIfem31onJjVXq3t3q9mr67i/XhdV0V6itVeqB3Wp5NX0ImOfG04evqx21amet2lWr9r2uFr+mpmj6Yzlr1ubm5ezklSMErKuQI0JciA5rjweDdJAUksGKkc8lzqSP" +
            "s8JK2zmyDo4SQXVzXK0c2gGOrrw69mFiMUfTFwfoYF/dKxO8zBN+YjqOUf4GM/yEF1W3UD2opgo1BVWXUGeNqG5UPUKlUZ4u1Bkj6m2Wul9B6ADP+RE1XvoHSOz095GoNC5WoFjs7yIx" +
            "13+eBPg6SZQYvyfxsB/5A9zv7xCJzVUqvd1squKWjSTS/Q2l3MsZYbJvNzep3S2cbeWf0rWLvBqRuJfE0/4OynvGfynC87roqtp/Ziuvr10IDAY6M65y4f9AXPUW8wI9xdwZNjU5w7YG" +
            "WOPfT66P+m7s4eAP0NVGf2k1LxcMoWgzyqu5Jf9kdI0fOwO1S3GIixIujI2Ut9y/Mcy9bCeTo0aYyhnGhjBvrA94e/o+fYEXKKdWSvEXhjn3aBWvtnIHL1AkEqt2cGSbw7xcdwWHdIpo" +
            "XjZuiCYIk8lcY1s1FwdLebURcbUhxIu3VnFxqZiLngoujlXxaH4a4Vfbw1xcjfBy57eKUHFnvpodHMurm3heKMTFsVKeuHcHp3JQxK9UoN4c4qJIiEIhyjdxsVOYHCjk4qAQG15Rxftv" +
            "zesInmHh02xfG2tuYekuvOrtYG3nWOs5Fj3Hms8xzZvuwSw0QDOR3czz0ALtQrWGzvSsNzrMcNlVWl5lvdGJ6odCPYXqNXPsLXT/NgYerZVBhtbAYIH2JoNMbR+DJVoNg2ytmoGp7WKw" +
            "VKtksEKLMFil7WSwWttOp1IGOdo2OpUwWKsV0ynEIE/bnHgqYpCvFSae0sHDuhRUUiCDtZPiggWsjRQHZLIoKRosYU2kIBRS8lAxWSMpS9kxBXI1pi9nDQpWq+krSMlBZRU7aimYshqV" +
            "1ZQiFExZhUoOpQgFU1agspaU5egwlzwv1fKoHhMrzKOas1HJJ2UJgsondJkIM5/wLkDg+cQgA6nkEycPkstnxDLuVESeNieesK3WMmo1+qQxh1FLMmzT1fQx8GqG7byKYYuvoI+ml9Ln" +
            "yXh7oZbAyCyhTx0yGUZrAcO4ZTCMoIfVzgEabG8NDRm4ktCA/R//RKpwvS8AAA=="
    }
}
