package id.aon.game

import android.app.Activity
import android.app.Dialog
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.view.Window
import android.view.WindowInsets
import android.view.WindowManager
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.ScrollView

/** Jendela dialog bergaya game; dipakai menu, pengaturan, dan pilihan permainan baru. */
class Panel(private val layar: Activity, judul: String) : Perabot(layar) {
    val isi = LinearLayout(layar).apply {
        orientation = LinearLayout.VERTICAL
        setPadding(px(18), 0, px(18), px(16))
    }
    val judul = teks(judul, 23f).apply {
        gravity = Gravity.CENTER
        typeface = Huruf.JUDUL
        setPadding(px(18), px(12), px(18), px(6))
    }
    val gulir = ScrollView(layar).apply { addView(isi) }
    /** Deret mendatar yang tetap tampak di bawah isi yang digulir; kosong bila tidak dipakai. */
    val kaki = LinearLayout(layar).apply {
        orientation = LinearLayout.HORIZONTAL
        setPadding(px(14), 0, px(14), 0)
    }
    private val kotak = LinearLayout(layar).apply {
        orientation = LinearLayout.VERTICAL
        background = latar(Gaya.PANEL)
        val lebar = ViewGroup.LayoutParams.MATCH_PARENT
        addView(this@Panel.judul, LinearLayout.LayoutParams(lebar, ViewGroup.LayoutParams.WRAP_CONTENT))
        // Hanya isinya yang menyusut dan digulir bila layarnya pendek.
        addView(gulir, LinearLayout.LayoutParams(lebar, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
        addView(kaki, LinearLayout.LayoutParams(lebar, ViewGroup.LayoutParams.WRAP_CONTENT))
    }
    /** Paling tinggi kotaknya; 0 berarti tidak dibatasi. */
    private var tinggiMaks = 0
    /** Paling lebar kotaknya dalam dp, menurut lebar ruang yang ada. */
    private var lebarMaks: (Int) -> Int = { LEBAR }
    private var setinggiLayar = false

    /**
     * Isi jendelanya, selebar layar. Ukuran kotaknya dihitung di sini dari ruang yang diberikan sistem,
     * bukan dari ukuran layar saat dibuka, supaya tetap pas saat HP diputar selagi terbuka.
     */
    private val bingkai = object : FrameLayout(layar) {
        override fun onMeasure(lebar: Int, tinggi: Int) {
            val l = maxOf(0, MeasureSpec.getSize(lebar) - paddingLeft - paddingRight - 2 * px(TEPI))
            val t = maxOf(0, MeasureSpec.getSize(tinggi) - paddingTop - paddingBottom)
            kotak.layoutParams.width = minOf(l, px(lebarMaks((l / resources.displayMetrics.density).toInt())))
            kotak.layoutParams.height = when {
                !setinggiLayar -> ViewGroup.LayoutParams.WRAP_CONTENT
                tinggiMaks > 0 -> minOf(tinggiMaks, t)
                else -> t
            }
            super.onMeasure(lebar, if (setinggiLayar) MeasureSpec.makeMeasureSpec(MeasureSpec.getSize(tinggi), MeasureSpec.EXACTLY) else tinggi)
        }

        override fun onAttachedToWindow() {
            super.onAttachedToWindow()
            TERBUKA.add(this)
        }

        override fun onDetachedFromWindow() {
            TERBUKA.remove(this)
            super.onDetachedFromWindow()
        }
    }.apply {
        addView(kotak, FrameLayout.LayoutParams(0, 0, Gravity.CENTER))
        // Tepi di luar kotaknya tetap menutup jendela, seperti dialog lain.
        setOnClickListener { dialog.cancel() }
        kotak.isClickable = true
    }
    val dialog: Dialog = Dialog(layar).apply {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(bingkai)
        // Jendela yang punya tempat menulis menyusut atau naik di atas papan ketik, bukan tertutup olehnya.
        @Suppress("DEPRECATION")
        window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE)
    }

    /** Judul bagian, mis. "Audio". */
    fun bagian(judul: String) = bagian(judul, isi)

    fun tombol(tulisan: String, utama: Boolean = false, aksi: () -> Unit) = tombol(tulisan, utama, isi, aksi)

    /** [penuh] = setinggi layar, supaya ukurannya tetap walau isinya berganti. */
    fun tampil(lebarMaks: Int = LEBAR, penuh: Boolean = false) {
        if (penuh) bingkai.setPadding(0, px(12), 0, px(12))
        setinggiLayar = penuh
        tampil { lebarMaks }
    }

    /**
     * [lebarMaks] menerima lebar ruang yang ada dan menjawab paling lebar kotaknya, keduanya dalam dp. Ditanyakan
     * lagi setiap kali ruangnya berubah, jadi isinya bisa disusun ulang di sana.
     */
    fun tampil(lebarMaks: (Int) -> Int) {
        this.lebarMaks = lebarMaks
        dialog.show()
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        // Tingginya tidak boleh ikut MATCH_PARENT: jendela yang memenuhi layar bisa memunculkan lagi bilah
        // sistem yang disembunyikan permainan. Yang setinggi layar meminta semua ruangnya lewat bingkainya.
        dialog.window?.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
    }

    /**
     * Seperti [tampil], menempel di bawah layar setinggi [tinggi] dp dan menyusut mengikuti papan
     * ketik. [pendek] dipanggil setiap kali sisa tingginya menjadi sempit atau lega lagi.
     */
    fun tampilUntukMengetik(lebarMaks: Int, tinggi: Int, pendek: (Boolean) -> Unit) {
        val tepi = px(12)
        bingkai.setPadding(0, tepi, 0, tepi)
        tinggiMaks = px(tinggi)
        (kotak.layoutParams as FrameLayout.LayoutParams).gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
        if (Build.VERSION.SDK_INT >= 30) bingkai.setOnApplyWindowInsetsListener { v, sisipan ->
            // Nol bila jendelanya sudah disusutkan sistem.
            v.setPadding(0, tepi, 0, maxOf(tepi, sisipan.getInsets(WindowInsets.Type.ime()).bottom))
            sisipan
        }
        var sempit = false
        kotak.addOnLayoutChangeListener { _, _, atas, _, bawah, _, _, _, _ ->
            val kini = bawah - atas < px(300)
            if (kini != sempit) {
                sempit = kini
                kotak.post { pendek(kini) }
            }
        }
        setinggiLayar = true
        tampil { lebarMaks }
    }

    fun tutup() = dialog.dismiss()

    companion object {
        /** Lebar biasa dan jarak paling kecil ke tepi kiri dan kanan layar, dalam dp. */
        private const val LEBAR = 380
        private const val TEPI = 16
        private val TERBUKA = LinkedHashSet<View>()

        /**
         * HP diputar. Layarnya tidak dibuat ulang, dan kabarnya ke jendela dialog tidak dijamin sampai, jadi
         * semua panel yang sedang terbuka dikabari dari sini.
         */
        fun diputar(k: Configuration) {
            for (b in TERBUKA.toList()) {
                b.dispatchConfigurationChanged(k)
                b.requestLayout()
            }
        }
    }
}
