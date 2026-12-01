package com.udistrital.market.viewmodel

import androidx.annotation.StringRes
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.udistrital.market.R

/** Convierte un error de Firebase en un mensaje traducido. */
@StringRes
fun authErrorMessage(e: Throwable): Int = when (e) {
    is FirebaseNetworkException -> R.string.error_network
    is FirebaseAuthUserCollisionException -> R.string.error_email_in_use
    is FirebaseAuthWeakPasswordException -> R.string.error_password_short
    is FirebaseAuthInvalidCredentialsException -> R.string.error_invalid_credentials
    is FirebaseAuthInvalidUserException -> R.string.error_invalid_credentials
    else -> R.string.error_generic
}