package com.collection_app.utils

import android.content.Context
import android.widget.Toast
import com.collection_app.data.model.Product
import java.text.NumberFormat
import java.util.Locale

/**
 * Extensiones útiles para la aplicación.
 */

/**
 * Muestra un Toast corto con el mensaje dado.
 *
 * @param message Mensaje a mostrar
 */
fun Context.showToast(message: String) {
    Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
}

/**
 * Formatea el precio del producto como moneda.
 *
 * @return Precio formateado (ej: "$1,234.56")
 */
fun Product.formatPrecio(): String {
    val format = NumberFormat.getCurrencyInstance(Locale.US)
    return format.format(precio)
}

/**
 * Formatea un Double como moneda (ej: "$1,234.56").
 */
fun Double.toCurrency(): String {
    return NumberFormat.getCurrencyInstance(Locale.US).format(this)
}

/**
 * Formatea un Double como moneda con espacio después del símbolo (ej: "$ 1,234.56").
 * Usado en campos de totales donde el diseño requiere separación visual.
 */
fun Double.toCurrencyWithSpace(): String = toCurrency().replace("$", "$ ")
