package com.udistrital.market.viewmodel

import androidx.annotation.StringRes
import com.udistrital.market.R

/** Reglas de validación de los formularios. Devuelven el ID del mensaje de error, o null si el valor es válido. */
object FormValidators {
    const val DOMAIN = "@udistrital.edu.co"
    private val USER_PART = Regex("^[A-Za-z0-9._%+-]+$")

    @StringRes
    fun name(value: String): Int? = when {
        value.isBlank() -> R.string.error_required
        value.trim().length < 3 -> R.string.error_name_short
        else -> null
    }

    @StringRes
    fun email(value: String): Int? {
        val e = value.trim()
        if (e.isEmpty()) return R.string.error_required
        val userPart = if ('@' in e) {
            if (!e.endsWith(DOMAIN, ignoreCase = true)) return R.string.error_email_domain
            e.substringBefore('@')
        } else e
        return if (USER_PART.matches(userPart)) null else R.string.error_email_invalid
    }

    @StringRes
    fun password(value: String): Int? = when {
        value.isEmpty() -> R.string.error_required
        value.length < 6 -> R.string.error_password_short
        else -> null
    }

    @StringRes
    fun title(value: String): Int? {
        val t = value.trim()
        return when {
            t.isEmpty() -> R.string.error_required
            t.length !in 5..80 -> R.string.error_title_length
            else -> null
        }
    }

    @StringRes
    fun price(value: String): Int? {
        if (value.isBlank()) return R.string.error_required
        val p = value.toIntOrNull()
        return if (p == null || p <= 0) R.string.error_price_invalid else null
    }

    @StringRes
    fun description(value: String): Int? = when {
        value.isBlank() -> R.string.error_required
        value.trim().length < 10 -> R.string.error_description_short
        else -> null
    }
}