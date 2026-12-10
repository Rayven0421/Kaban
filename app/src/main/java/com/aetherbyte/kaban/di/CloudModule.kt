package com.aetherbyte.kaban.di

import com.aetherbyte.kaban.data.cloud.AuthRepositoryImpl
import com.aetherbyte.kaban.data.cloud.CloudAvailability
import com.aetherbyte.kaban.data.cloud.FirestoreRemoteDataSource
import com.aetherbyte.kaban.data.cloud.RemoteDataSource
import com.aetherbyte.kaban.domain.repository.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object CloudModule {

    @Provides
    @Singleton
    fun provideFirebaseAuth(availability: CloudAvailability): FirebaseAuth {
        check(availability.isAvailable) { "FirebaseAuth requested when cloud is unavailable" }
        return FirebaseAuth.getInstance()
    }

    @Provides
    @Singleton
    fun provideFirebaseFirestore(availability: CloudAvailability): FirebaseFirestore {
        check(availability.isAvailable) { "FirebaseFirestore requested when cloud is unavailable" }
        return FirebaseFirestore.getInstance()
    }

    @Provides
    @Singleton
    fun provideAuthRepository(impl: AuthRepositoryImpl): AuthRepository = impl

    @Provides
    @Singleton
    fun provideRemoteDataSource(impl: FirestoreRemoteDataSource): RemoteDataSource = impl

    @Provides
    @Singleton
    fun provideNetworkMonitor(impl: com.aetherbyte.kaban.data.cloud.ConnectivityManagerNetworkMonitor): com.aetherbyte.kaban.data.cloud.NetworkMonitor = impl

    @Provides
    @Singleton
    fun provideSyncRepository(impl: com.aetherbyte.kaban.data.cloud.SyncManager): com.aetherbyte.kaban.domain.repository.SyncRepository = impl
}
