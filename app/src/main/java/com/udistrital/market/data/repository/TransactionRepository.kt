package com.udistrital.market.data.repository

import com.udistrital.market.model.Article
import com.udistrital.market.model.Transaction
import com.udistrital.market.model.TxStatus
import kotlinx.coroutines.flow.StateFlow

interface TransactionRepository {
    val transactions: StateFlow<List<Transaction>>
    suspend fun createTransaction(article: Article, type: TxStatus = TxStatus.BOUGHT): Result<Unit>
}