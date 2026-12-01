package com.udistrital.market.model

import androidx.annotation.StringRes
import com.udistrital.market.R

enum class ItemCondition(@StringRes val label: Int) {
    NEW(R.string.cond_new),
    LIKE_NEW(R.string.cond_like_new),
    USED(R.string.cond_used)
}