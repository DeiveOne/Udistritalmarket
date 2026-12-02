package com.udistrital.market.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.udistrital.market.R
import com.udistrital.market.data.MockData
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.DealType
import com.udistrital.market.model.ItemCategory
import com.udistrital.market.model.ItemCondition
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

class PublishViewModel : ViewModel() {
    val faculties: List<String> = MockData.faculties

    var title by mutableStateOf("")
        private set
    var categoryIndex by mutableIntStateOf(0)
        private set
    var dealType by mutableStateOf(DealType.SALE)
        private set
    var condition by mutableStateOf(ItemCondition.USED)
        private set
    var price by mutableStateOf("")
        private set
    var description by mutableStateOf("")
        private set
    var facultyIndex by mutableIntStateOf(0)
        private set
    var subject by mutableStateOf("")
        private set
    var imageUri by mutableStateOf<Uri?>(null)
        private set
    var imageBase64 by mutableStateOf<String?>(null)
        private set

    var titleError by mutableStateOf<Int?>(null)
        private set
    var priceError by mutableStateOf<Int?>(null)
        private set
    var descriptionError by mutableStateOf<Int?>(null)
        private set
    var generalError by mutableStateOf<Int?>(null)
        private set
    var isLoading by mutableStateOf(false)
        private set

    /** Venta y préstamo llevan precio; intercambio no. */
    val needsPrice: Boolean get() = dealType != DealType.EXCHANGE

    fun onTitleChange(v: String) { title = v; titleError = null }
    fun onCategoryChange(i: Int) { categoryIndex = i }
    fun onDealTypeChange(t: DealType) { dealType = t; priceError = null }
    fun onConditionChange(c: ItemCondition) { condition = c }
    fun onPriceChange(v: String) { price = v.filter { it.isDigit() }.take(9); priceError = null }
    fun onDescriptionChange(v: String) { description = v; descriptionError = null }
    fun onFacultyChange(i: Int) { facultyIndex = i }
    fun onSubjectChange(v: String) { subject = v }

    fun onImageSelected(context: Context, uri: Uri?) {
        imageUri = uri
        if (uri == null) {
            imageBase64 = null
            return
        }
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val inputStream = context.contentResolver.openInputStream(uri)
                if (inputStream != null) {
                    val bitmap = BitmapFactory.decodeStream(inputStream)
                    inputStream.close()
                    if (bitmap != null) {
                        val scaled = scaleBitmap(bitmap, 800)
                        val baos = ByteArrayOutputStream()
                        scaled.compress(Bitmap.CompressFormat.JPEG, 75, baos)
                        val bytes = baos.toByteArray()
                        val encoded = "data:image/jpeg;base64," + Base64.encodeToString(bytes, Base64.NO_WRAP)
                        withContext(Dispatchers.Main) {
                            imageBase64 = encoded
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun scaleBitmap(bm: Bitmap, maxDim: Int): Bitmap {
        val w = bm.width
        val h = bm.height
        if (w <= maxDim && h <= maxDim) return bm
        val aspect = w.toFloat() / h.toFloat()
        val (targetW, targetH) = if (w > h) maxDim to (maxDim / aspect).toInt() else (maxDim * aspect).toInt() to maxDim
        return Bitmap.createScaledBitmap(bm, targetW, targetH, true)
    }

    private fun validate(): Boolean {
        titleError = FormValidators.title(title)
        priceError = if (needsPrice) FormValidators.price(price) else null
        descriptionError = FormValidators.description(description)
        generalError = null
        return titleError == null && priceError == null && descriptionError == null
    }

    /** conditionLabel es el texto traducido del estado (lo pasa la pantalla). */
    fun publish(conditionLabel: String, onSuccess: () -> Unit) {
        if (isLoading || !validate()) return

        val user = ServiceLocator.auth.currentUser.value ?: MockData.currentUser
        val uid = FirebaseAuth.getInstance().currentUser?.uid.orEmpty()

        val article = Article(
            id = System.currentTimeMillis().toString(),
            title = title.trim(),
            price = if (needsPrice) (price.toIntOrNull() ?: 0) else 0,
            dealType = dealType,
            category = ItemCategory.entries[categoryIndex],
            faculty = faculties[facultyIndex],
            subject = subject.trim(),
            condition = conditionLabel,
            sellerName = user.name,
            sellerFaculty = user.faculty,
            rating = 5.0,
            description = description.trim(),
            imageUrl = imageBase64.orEmpty(),
            sellerId = uid
        )

        viewModelScope.launch {
            isLoading = true
            val result = ServiceLocator.articles.add(article, imageUri)
            isLoading = false
            result
                .onSuccess {
                    ServiceLocator.notifications.push(
                        R.string.notif_published_title, R.string.notif_published_body, article.title
                    )
                    clearForm()
                    onSuccess()
                }
                .onFailure { generalError = R.string.error_publish_failed }
        }
    }

    private fun clearForm() {
        title = ""; price = ""; description = ""; subject = ""
        categoryIndex = 0; facultyIndex = 0
        dealType = DealType.SALE; condition = ItemCondition.USED
        imageUri = null
        imageBase64 = null
    }
}