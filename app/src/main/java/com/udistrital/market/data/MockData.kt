package com.udistrital.market.data

import com.udistrital.market.model.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/** Datos de ejemplo. En el siguiente avance se reemplazan por Firebase / REST API. */
object MockData {
    val currentUser = User("David Enciso", "Facultad Tecnológica")

    val faculties = listOf(
        "Ingeniería", "Ciencias y Educación", "Medio Ambiente",
        "Tecnológica", "ASAB"
    )

    val articles = listOf(
        Article(
            "1", "Texas Instruments TI-Nspire CX CAS", 450000, DealType.SALE,
            ItemCategory.CALCULATORS, "Ingeniería", "Cálculo", "Usado - Como nuevo",
            "Carlos Mendoza", "Facultad de Ingeniería (Ing. Sistemas)", 4.8,
            "Calculadora en excelente estado, usada por 3 semestres para materias de cálculo y álgebra lineal. " +
                "Incluye cargador original, forro protector y cable para conectar a PC. Licencia activa. " +
                "Entrega en la sede de Ingeniería (calle 40) o Macarena."
        ),
        Article(
            "2", "Libro Física Vol 1 - Serway", 65000, DealType.SALE,
            ItemCategory.BOOKS, "Educación", "Física", "Usado - Buen estado",
            "Ana Gómez", "Facultad de Ciencias y Educación", 4.9,
            "Libro de física universitaria, sin hojas rotas y con pocos subrayados."
        ),
        Article(
            "3", "Bata de Laboratorio Talla M", 0, DealType.EXCHANGE,
            ItemCategory.LAB, "Ciencias", "Química", "Usado - Buen estado",
            "Juan P.", "Facultad de Ciencias y Educación", 4.5,
            "Bata blanca limpia con logo de la facultad. La cambio por una talla L o un libro de química."
        ),
        Article(
            "4", "Tablero de Dibujo Técnico", 80000, DealType.SALE,
            ItemCategory.OTHER, "ASAB", "Dibujo técnico", "Usado",
            "Laura V.", "Facultad de Artes ASAB", 4.7,
            "Tablero de dibujo con regla paralela incluida, ideal para primeros semestres."
        ),
        Article(
            "5", "Bata de Bioquímica - Talla S", 35000, DealType.SALE,
            ItemCategory.LAB, "ASAB", "Bioquímica", "Usado - Como nuevo",
            "Natalia Restrepo", "Facultad de Ciencias y Educación", 4.9,
            "Bata usada un solo semestre, en perfecto estado."
        ),
        Article(
            "6", "Cálculo en Varias Variables", 40000, DealType.LOAN,
            ItemCategory.BOOKS, "Ingeniería", "Cálculo III", "Usado",
            "Natalia Restrepo", "Facultad de Ciencias y Educación", 4.9,
            "Préstamo por un semestre. Se devuelve en buen estado."
        ),
        Article(
            "7", "Placa Arduino UNO + cables", 55000, DealType.SALE,
            ItemCategory.ELECTRONICS, "Ingeniería", "Electrónica digital", "Usado - Buen estado",
            "Samuel R.", "Facultad de Ingeniería", 4.6,
            "Placa Arduino UNO con cables jumper y protoboard pequeña."
        )
    )

    val chats = listOf(
        ChatPreview("1", "Carlos Mendoza", "Ingeniería de Sistemas", "¡Hola! Sí, aún la tengo disponible…", "9:43 AM"),
        ChatPreview("2", "Ana Gómez", "Licenciatura en Física", "Te lo dejo en $60.000 si lo recoges hoy.", "Ayer"),
        ChatPreview("3", "Juan P.", "Química", "¿Tienes la bata en talla L?", "Lun")
    )

    val transactions = listOf(
        Transaction("Gafas de Protección UV Se…", 15000, "Oct 12, 2024", TxStatus.ON_SALE, ItemCategory.LAB),
        Transaction("Libro Álgebra Lineal - Larson", 55000, "Sep 28, 2024", TxStatus.SOLD, ItemCategory.BOOKS),
        Transaction("Portaplanos Plástico Exte…", 28000, "Sep 15, 2024", TxStatus.BOUGHT, ItemCategory.OTHER)
    )

    val notifications = listOf(
        AppNotification("Nueva solicitud", "Carlos Mendoza quiere comprar tu Bata de Bioquímica.", "Hace 5 min"),
        AppNotification("Nuevo mensaje", "Ana Gómez te respondió sobre el libro de Física.", "Hace 1 h"),
        AppNotification("Préstamo próximo a vencer", "Devuelve «Cálculo en Varias Variables» en 2 días.", "Ayer")
    )
}

/** Repositorio en memoria: permite que "Publicar" y los favoritos funcionen sin backend. */
object ArticleRepository {
    private val _articles = MutableStateFlow(MockData.articles)
    val articles: StateFlow<List<Article>> = _articles

    private val _favorites = MutableStateFlow(setOf("1"))
    val favorites: StateFlow<Set<String>> = _favorites

    fun add(article: Article) {
        _articles.value = listOf(article) + _articles.value
    }

    fun byId(id: String): Article? = _articles.value.firstOrNull { it.id == id }

    fun toggleFavorite(id: String) {
        _favorites.value = if (id in _favorites.value) _favorites.value - id else _favorites.value + id
    }
}
