package com.udistrital.market.data

import com.udistrital.market.model.*

/** Datos de ejemplo para inicialización. Se eliminan las publicaciones por defecto a solicitud. */
object MockData {
    val currentUser = User("Estudiante UD", "Facultad Tecnológica")

    val faculties = listOf(
        "Ingeniería", "Ciencias y Educación", "Medio Ambiente",
        "Tecnológica", "ASAB"
    )

    val articles = emptyList<Article>()

    val chats = listOf(
        ChatPreview(
            "1",
            "Carlos Mendoza",
            "Ingeniería de Sistemas",
            "¡Hola! Sí, aún la tengo disponible…",
            "9:43 AM"
        )
    )

    val transactions = listOf(
        Transaction(
            "Gafas de Protección UV Se…",
            15000,
            "Oct 12, 2024",
            TxStatus.ON_SALE,
            ItemCategory.LAB
        )
    )

    val notifications = listOf(
        AppNotification(
            "Bienvenido",
            "Explora y publica tus materiales académicos.",
            "Hace 1 min"
        )
    )
}