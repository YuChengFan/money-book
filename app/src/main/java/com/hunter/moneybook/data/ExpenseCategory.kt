package com.hunter.moneybook.data

import androidx.annotation.StringRes
import com.hunter.moneybook.R

enum class ExpenseCategory(val emoji: String, @StringRes val nameResId: Int) {
    FOOD("\uD83C\uDF7D️", R.string.category_food),
    TRANSPORT("\uD83D\uDE97", R.string.category_transport),
    ENTERTAINMENT("\uD83C\uDFAE", R.string.category_entertainment),
    SHOPPING("\uD83D\uDECD️", R.string.category_shopping),
    MEDICAL("\uD83D\uDC8A", R.string.category_medical),
    OTHERS("\uD83D\uDCE6", R.string.category_others)
}
