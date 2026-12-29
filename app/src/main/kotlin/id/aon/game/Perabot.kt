package id.aon.game

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.Drawable
import android.graphics.drawable.GradientDrawable
import android.graphics.drawable.RippleDrawable
import android.text.InputFilter
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import id.aon.inti.Aturan
import id.aon.inti.Pilihan
import id.aon.inti.dwi

/** Tulisan dan tombol bergaya game, dipakai semua dialog dan layar persiapan. */
open class Perabot(private val konteks: Context) {
    protected val dp = konteks.resources.displayMetrics.density
    fun px(n: Int) = (n * dp).toInt()

    fun latar(isi: Int, bingkai: Int = Gaya.tepi(isi), lubang: Boolean = false): Drawable = Bilah(dp, isi, bingkai, lubang)

    /** Kotak tipis lebih muda di atas daun, untuk pengelompokan yang tidak bisa ditekan. */
    fun kartu(bingkai: Int = Gaya.BINGKAI, isi: Int = Gaya.TOMBOL) = GradientDrawable().apply {
        setColor(isi)
        cornerRadius = 4 * dp
        setStroke(px(1).coerceAtLeast(1), bingkai)
    }

    /** Latar tombol: menggelap sekejap di tempat yang ditekan. */
    private fun latarTombol(isi: Int, bingkai: Int = Gaya.tepi(isi)): Drawable = RippleDrawable(ColorStateList.valueOf(Color.argb(60, 58, 34, 18)), latar(isi, bingkai), null)

    /** Ganti warna tombol [t] beserta tulisannya. */
    fun warnai(t: TextView, isi: Int, bingkai: Int = Gaya.tepi(isi)) {
        t.background = latarTombol(isi, bingkai)
        t.setTextColor(if (isi == Gaya.MATI) Gaya.REDUP else Gaya.diAtas(isi))
    }

    fun teks(tulisan: String, ukuran: Float = 13f, warna: Int = Gaya.TEKS, tebal: Boolean = false) = TextView(konteks).apply {
        text = tulisan
        textSize = ukuran
        typeface = if (tebal) Huruf.TEBAL else Huruf.ISI
        setTextColor(warna)
    }

    /** Judul bagian, mis. "Audio". */
    fun bagian(judul: String, wadah: LinearLayout, warna: Int = Gaya.AKSEN) {
        wadah.addView(teks(judul, 15f, warna, tebal = true).apply { setPadding(0, px(10), 0, px(3)) })
    }

    fun tombol(tulisan: String, utama: Boolean = false, wadah: LinearLayout, aksi: () -> Unit): Button {
        val t = Button(konteks).apply {
            text = tulisan
            isAllCaps = false
            textSize = 14f
            typeface = Huruf.TEBAL
            warnai(this, if (utama) Gaya.UTAMA else Gaya.TOMBOL)
            stateListAnimator = null
            minHeight = px(42)
            minimumHeight = px(42)
            setOnClickListener { aksi() }
        }
        wadah.addView(
            t,
            LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
                .apply { topMargin = px(7) },
        )
        return t
    }

    /** Beberapa tombol selebar sama dalam satu deret; [nyala] = nomor yang ditonjolkan, -1 = tidak ada. */
    fun deret(wadah: LinearLayout, tulisan: List<String>, nyala: Int = -1, ukuran: Float = 13f, aksi: (Int) -> Unit): LinearLayout {
        val baris = LinearLayout(konteks).apply { orientation = LinearLayout.HORIZONTAL }
        for ((i, t) in tulisan.withIndex()) tombol(t, utama = i == nyala, wadah = baris) { aksi(i) }.apply {
            textSize = ukuran
            setPadding(px(4), 0, px(4), 0)
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT, 1f).apply {
                topMargin = px(7)
                if (i > 0) marginStart = px(6)
            }
        }
        wadah.addView(baris, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        return baris
    }

    /** Daftar [Pilihan] permainan dengan saklarnya; [ubah] null = hanya bisa dilihat. */
    fun aturan(wadah: LinearLayout, aturan: Aturan, ubah: ((Pilihan, Boolean) -> Unit)?) {
        bagian(dwi("Pilihan permainan", "Game options"), wadah)
        for (p in Pilihan.values()) saklar(wadah, p.nama, p.arti, p in aturan.nyala, ubah?.let { { v -> it(p, v) } })
    }

    /** Satu baris bernama [nama] dengan saklarnya; [ubah] null = hanya bisa dilihat. */
    fun saklar(wadah: LinearLayout, nama: String, arti: String, nyala: Boolean, ubah: ((Boolean) -> Unit)?) {
        val baris = LinearLayout(konteks).apply { gravity = Gravity.CENTER_VERTICAL }
        val tulisan = LinearLayout(konteks).apply { orientation = LinearLayout.VERTICAL }
        tulisan.addView(teks(nama, 14f, tebal = true))
        tulisan.addView(teks(arti, 11.5f, Gaya.REDUP))
        baris.addView(tulisan, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        val keadaan = if (nyala) dwi("Nyala", "On") else dwi("Mati", "Off")
        if (ubah == null) baris.addView(teks(keadaan, 13f, if (nyala) Gaya.AKSEN else Gaya.REDUP).apply { setPadding(px(10), 0, 0, 0) })
        else kecil(baris, keadaan, 72, utama = nyala) { ubah(!nyala) }.contentDescription = "$nama: $keadaan"
        wadah.addView(baris, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply { topMargin = px(6) })
    }

    /** Tombol kecil di ujung sebuah baris; [lebar] 0 = selebar tulisannya. */
    fun kecil(baris: LinearLayout, tulisan: String, lebar: Int, utama: Boolean = false, nyala: Boolean = true, aksi: () -> Unit) =
        tombol(tulisan, utama, baris, aksi).apply {
            val tepi = px(if (lebar == 0) 12 else 2)
            setPadding(tepi, 0, tepi, 0)
            textSize = 12.5f
            minWidth = 0
            minimumWidth = 0
            isEnabled = nyala
            if (!nyala) matikan(this)
            layoutParams = LinearLayout.LayoutParams(if (lebar == 0) ViewGroup.LayoutParams.WRAP_CONTENT else px(lebar), px(38)).apply { marginStart = px(6) }
        }

    /** Tombol yang belum bisa ditekan. */
    fun matikan(tombol: Button) = tombol.run {
        isEnabled = false
        warnai(this, Gaya.MATI)
    }

    /** Keterangan singkat berlatar warna, mis. "Siap". */
    fun cap(tulisan: String, warna: Int) = teks(tulisan, 11.5f, tebal = true).apply {
        setPadding(px(8), px(3), px(8), px(3))
        isiCap(this, tulisan, warna)
    }

    /** Ganti isi [t] buatan [cap]. */
    fun isiCap(t: TextView, tulisan: String, warna: Int) {
        t.text = tulisan
        t.setTextColor(Gaya.diAtas(warna))
        t.background = GradientDrawable().apply {
            setColor(warna)
            cornerRadius = 3 * dp
        }
    }

    fun bulatan(warna: Int) = View(konteks).apply {
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(warna)
            setStroke(px(1).coerceAtLeast(1), Gaya.TEKS)
        }
    }

    /** Lingkaran berisi huruf pertama [nama], berwarna kerajaannya bila sudah memilih. */
    fun lencanaHuruf(nama: String, warna: Int? = null) = teks(nama.trim().take(1).uppercase(), 17f, Color.WHITE, tebal = true).apply {
        gravity = Gravity.CENTER
        setShadowLayer(2 * dp, 0f, dp, Color.BLACK)
        background = GradientDrawable().apply {
            shape = GradientDrawable.OVAL
            setColor(warna ?: Gaya.BINGKAI)
            setStroke(px(2), Gaya.TALI)
        }
    }

    /** Kotak centang bertulisan [tulisan]. */
    fun centang(tulisan: String, nyala: Boolean, ubah: (Boolean) -> Unit) = CheckBox(konteks).apply {
        text = tulisan
        typeface = Huruf.ISI
        setTextColor(Gaya.TEKS)
        buttonTintList = ColorStateList.valueOf(Gaya.AKSEN)
        isChecked = nyala
        setOnCheckedChangeListener { _, v -> ubah(v) }
    }

    /**
     * Tempat menulis satu baris. [selesai] dipanggil saat tombol selesai di papan ketik ditekan, sebab
     * papan ketik bisa menutupi tombol di bawahnya.
     */
    fun isian(petunjuk: String, awal: String, maks: Int, tombolSelesai: Int = EditorInfo.IME_ACTION_DONE, selesai: (EditText) -> Unit) = EditText(konteks).apply {
        hint = petunjuk
        setText(awal)
        setSelection(text.length)
        filters = arrayOf(InputFilter.LengthFilter(maks))
        inputType = InputType.TYPE_CLASS_TEXT or
            if (tombolSelesai == EditorInfo.IME_ACTION_DONE) InputType.TYPE_TEXT_FLAG_CAP_WORDS else InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
        setSingleLine()
        imeOptions = tombolSelesai or EditorInfo.IME_FLAG_NO_EXTRACT_UI
        setOnEditorActionListener { _, _, _ ->
            selesai(this)
            true
        }
        textSize = 16f
        typeface = Huruf.ISI
        setTextColor(Gaya.TEKS)
        setHintTextColor(Gaya.REDUP)
        background = latar(Color.rgb(252, 242, 214))
        setPadding(px(12), px(9), px(12), px(9))
        layoutParams = ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    companion object {
        /** Tulisan kabar baik dan peringatan di atas daun. */
        val HIJAU = Color.rgb(38, 92, 48)
        val JINGGA = Color.rgb(138, 66, 12)
        val SIAP = Gaya.HIJAU
    }
}
