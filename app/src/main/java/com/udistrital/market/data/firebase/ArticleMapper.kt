package com.udistrital.market.data.firebase

import com.google.firebase.firestore.DocumentSnapshot
import com.udistrital.market.model.Article
import com.udistrital.market.model.DealType
import com.udistrital.market.model.ItemCategory

/** Convierte un Article en un documento de Firestore. */
fun Article.toFirestoreMap(sellerId: String, createdAt: Long): Map<String, Any> = mapOf(
    "title" to title,
    "price" to price,
    "dealType" to dealType.name,
    "category" to category.name,
    "faculty" to faculty,
    "subject" to subject,
    "condition" to condition,
    "sellerId" to sellerId,
    "sellerName" to sellerName,
    "sellerFaculty" to sellerFaculty,
    "rating" to rating,
    "description" to description,
    "imageUrl" to imageUrl,
    "status" to status,
    "createdAt" to createdAt
)

/** Convierte un documento de Firestore en un Article (null si el documento está incompleto). */
fun DocumentSnapshot.toArticle(): Article? {
    val title = getString("title") ?: return null
    return Article(
        id = id,
        title = title,
        price = (getLong("price") ?: 0L).toInt(),
        dealType = enumOrDefault(getString("dealType"), DealType.SALE),
        category = enumOrDefault(getString("category"), ItemCategory.OTHER),
        faculty = getString("faculty").orEmpty(),
        subject = getString("subject").orEmpty(),
        condition = getString("condition").orEmpty(),
        sellerName = getString("sellerName").orEmpty(),
        sellerFaculty = getString("sellerFaculty").orEmpty(),
        rating = getDouble("rating") ?: 0.0,
        description = getString("description").orEmpty(),
        sellerId = getString("sellerId").orEmpty(),
        imageUrl = getString("imageUrl").orEmpty(),
        status = getString("status") ?: "ON_SALE"
    )
}

private inline fun <reified T : Enum<T>> enumOrDefault(value: String?, default: T): T =
    enumValues<T>().firstOrNull { it.name == value } ?: default