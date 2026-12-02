package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.udistrital.market.R
import com.udistrital.market.data.MockData
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Article
import com.udistrital.market.model.DealType
import com.udistrital.market.model.ItemCategory
import com.udistrital.market.model.ItemCondition
import kotlinx.coroutines.launch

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
    var imageUri by mutableStateOf<android.net.Uri?>(null)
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
    fun onImageSelected(uri: android.net.Uri?) { imageUri = uri }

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
            description = description.trim()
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
    }
}