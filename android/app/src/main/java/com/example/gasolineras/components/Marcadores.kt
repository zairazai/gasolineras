package com.example.gasolineras.components

import android.content.Context
import android.graphics.*
import android.graphics.drawable.BitmapDrawable
import androidx.core.graphics.createBitmap
import androidx.core.graphics.toColorInt
import com.example.gasolineras.data.Marca
import com.example.gasolineras.presentation.iniciales

private val AMBAR = "#FFC857".toColorInt()
private val TINTA = "#1B2A33".toColorInt()

// Marcador de una gasolinera: gota con el color de la marca y, dentro, su logo o sus iniciales.
// La más cercana es más grande y lleva borde ámbar.
fun marcadorGasolinera(
    context: Context,
    marca: Marca?,
    logo: Bitmap?,
    destacada: Boolean
): BitmapDrawable {
    val color = (marca?.color ?: COLOR_SIN_MARCA).toColorInt()
    val borde = if (destacada) AMBAR else Color.WHITE
    return dibujarGota(context, if (destacada) 52 else 38, color, borde) { canvas, centro, radio ->
        if (logo != null) {
            canvas.drawCircle(centro, centro, radio, pintura(Color.WHITE))
            // Se conserva la proporción del logo
            val escala = radio * 1.35f / maxOf(logo.width, logo.height)
            val ancho = logo.width * escala / 2
            val alto = logo.height * escala / 2
            canvas.drawBitmap(
                logo, null,
                RectF(centro - ancho, centro - alto, centro + ancho, centro + alto),
                Paint(Paint.FILTER_BITMAP_FLAG)
            )
        } else {
            escribir(canvas, iniciales(marca?.nombre), centro, radio, Color.WHITE)
        }
    }
}

// Los puntos guardados llevan una estrella, para no confundirlos con gasolineras
fun marcadorGuardado(context: Context): BitmapDrawable =
    dibujarGota(context, 38, AMBAR, TINTA) { canvas, centro, radio ->
        escribir(canvas, "★", centro, radio, TINTA)
    }

// Punto que el usuario acaba de tocar
fun marcadorElegido(context: Context): BitmapDrawable =
    dibujarGota(context, 40, "#D32F2F".toColorInt(), Color.WHITE) { canvas, centro, radio ->
        canvas.drawCircle(centro, centro, radio * 0.4f, pintura(Color.WHITE))
    }

private fun pintura(color: Int) = Paint(Paint.ANTI_ALIAS_FLAG).apply { this.color = color }

private fun dibujarGota(
    context: Context,
    anchoDp: Int,
    color: Int,
    borde: Int,
    contenido: (Canvas, Float, Float) -> Unit
): BitmapDrawable {
    val ancho = anchoDp * context.resources.displayMetrics.density
    val bitmap = createBitmap(ancho.toInt(), (ancho * 1.25f).toInt())
    val canvas = Canvas(bitmap)
    val centro = ancho / 2

    // Punta y círculo exterior, del color del borde
    val punta = Path().apply {
        moveTo(ancho * 0.2f, ancho * 0.85f)
        lineTo(ancho * 0.8f, ancho * 0.85f)
        lineTo(centro, ancho * 1.25f)
        close()
    }
    canvas.drawPath(punta, pintura(borde))
    canvas.drawCircle(centro, centro, centro, pintura(borde))

    // Círculo interior, del color de la marca
    val radio = centro * 0.86f
    canvas.drawCircle(centro, centro, radio, pintura(color))
    contenido(canvas, centro, radio * 0.9f)
    return BitmapDrawable(context.resources, bitmap)
}

private fun escribir(canvas: Canvas, texto: String, centro: Float, radio: Float, color: Int) {
    val letra = pintura(color).apply {
        textAlign = Paint.Align.CENTER
        textSize = radio * 0.95f
        typeface = Typeface.DEFAULT_BOLD
    }
    canvas.drawText(texto, centro, centro - (letra.ascent() + letra.descent()) / 2, letra)
}
