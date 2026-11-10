package com.udistrital.market.util

import java.text.NumberFormat
import java.util.Locale

fun formatPrice(price: Int): String =
    "$" + NumberFormat.getIntegerInstance(Locale.forLanguageTag("es-CO")).format(price)
