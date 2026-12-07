package com.aetherbyte.kaban.domain.calc

import com.aetherbyte.kaban.domain.model.TypeTotals
import javax.inject.Inject

class BalanceCalculator @Inject constructor() {

    fun availableBalance(allTime: TypeTotals): Long {
        return allTime.incomeMinor - allTime.expenseMinor - allTime.depositMinor + allTime.withdrawalMinor
    }

    fun totalSavings(allTime: TypeTotals): Long {
        return allTime.depositMinor - allTime.withdrawalMinor
    }

    fun totalFunds(allTime: TypeTotals): Long {
        return availableBalance(allTime) + totalSavings(allTime)
    }
}
