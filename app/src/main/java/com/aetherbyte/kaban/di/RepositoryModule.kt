package com.aetherbyte.kaban.di

import com.aetherbyte.kaban.data.export.ReportExporterImpl
import com.aetherbyte.kaban.data.repository.BudgetRepositoryImpl
import com.aetherbyte.kaban.data.repository.CategoryRepositoryImpl
import com.aetherbyte.kaban.data.repository.JournalRepositoryImpl
import com.aetherbyte.kaban.data.repository.SavingsRepositoryImpl
import com.aetherbyte.kaban.data.repository.TransactionRepositoryImpl
import com.aetherbyte.kaban.domain.repository.BudgetRepository
import com.aetherbyte.kaban.domain.repository.CategoryRepository
import com.aetherbyte.kaban.domain.repository.JournalRepository
import com.aetherbyte.kaban.domain.repository.ReportExporter
import com.aetherbyte.kaban.domain.repository.SavingsRepository
import com.aetherbyte.kaban.domain.repository.TransactionRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        impl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindCategoryRepository(
        impl: CategoryRepositoryImpl
    ): CategoryRepository

    @Binds
    @Singleton
    abstract fun bindBudgetRepository(
        impl: BudgetRepositoryImpl
    ): BudgetRepository

    @Binds
    @Singleton
    abstract fun bindSavingsRepository(
        impl: SavingsRepositoryImpl
    ): SavingsRepository

    @Binds
    @Singleton
    abstract fun bindJournalRepository(
        impl: JournalRepositoryImpl
    ): JournalRepository

    @Binds
    @Singleton
    abstract fun bindReportExporter(
        impl: ReportExporterImpl
    ): ReportExporter

    @Binds
    @Singleton
    abstract fun bindDataManagementRepository(
        impl: com.aetherbyte.kaban.data.repository.DataManagementRepositoryImpl
    ): com.aetherbyte.kaban.domain.repository.DataManagementRepository
}
