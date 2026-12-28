package id.aon.game

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import id.aon.inti.Medan

/** Alat gambar bersama semua layar yang digambar sendiri. */
class Lukis(private val dp: Float) {
    val cat = Paint(Paint.ANTI_ALIAS_FLAG)
    val tulisan = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        typeface = Huruf.ISI
    }
    private val bentuk = Path()

    fun warna(m: Medan) = when (m) {
        Medan.LAUT -> Color.rgb(66, 138, 142)
        Medan.PANTAI -> Color.rgb(230, 206, 150)
        Medan.DATARAN -> Color.rgb(146, 160, 76)
        Medan.HUTAN -> Color.rgb(92, 116, 50)
        Medan.GUNUNG -> Color.rgb(142, 124, 98)
        Medan.SUNGAI -> Color.rgb(104, 174, 168)
    }

    fun segitiga(c: Canvas, ax: Float, ay: Float, bx: Float, by: Float, cx: Float, cy: Float) {
        bentuk.rewind()
        bentuk.moveTo(ax, ay)
        bentuk.lineTo(bx, by)
        bentuk.lineTo(cx, cy)
        bentuk.close()
        c.drawPath(bentuk, cat)
    }
}
