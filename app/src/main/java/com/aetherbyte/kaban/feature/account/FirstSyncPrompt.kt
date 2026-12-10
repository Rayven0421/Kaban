package com.aetherbyte.kaban.feature.account

import com.aetherbyte.kaban.domain.model.AccountInspection

sealed interface FirstSyncPrompt {
    object None : FirstSyncPrompt
    data class CurrencyMismatch(val cloudCurrency: String, val localCurrency: String) : FirstSyncPrompt
    data class OtherAccountData(val previousUid: String) : FirstSyncPrompt
}

fun AccountInspection.toFirstSyncPrompt(currentUid: String, currentLocalCurrency: String): FirstSyncPrompt {
    return if (cloudHasData && localHasData && cloudCurrency != null && cloudCurrency != currentLocalCurrency) {
        FirstSyncPrompt.CurrencyMismatch(cloudCurrency, currentLocalCurrency)
    } else if (localHasData && lastSyncedUid != null && lastSyncedUid != currentUid) {
        FirstSyncPrompt.OtherAccountData(lastSyncedUid)
    } else {
        FirstSyncPrompt.None
    }
}
