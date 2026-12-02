package com.udistrital.market.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.udistrital.market.data.ServiceLocator
import com.udistrital.market.model.Transaction
import com.udistrital.market.model.TxStatus

class TransactionsViewModel : ViewModel() {
    var selectedTab by mutableIntStateOf(0)
        private set

    val transactions: List<Transaction>
        get() = ServiceLocator.transactions.transactions.value
            .filter { it.status == TxStatus.entries[selectedTab] }

    fun onTabChange(i: Int) { selectedTab = i }
}