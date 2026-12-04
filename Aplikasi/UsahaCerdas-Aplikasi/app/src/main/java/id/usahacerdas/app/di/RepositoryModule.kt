package id.usahacerdas.app.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import id.usahacerdas.app.data.repository.AiRepositoryImpl
import id.usahacerdas.app.data.repository.AuthRepositoryImpl
import id.usahacerdas.app.data.repository.ContactRepositoryImpl
import id.usahacerdas.app.data.repository.ProductRepositoryImpl
import id.usahacerdas.app.data.repository.TransactionRepositoryImpl
import id.usahacerdas.app.domain.repository.AiRepository
import id.usahacerdas.app.domain.repository.AuthRepository
import id.usahacerdas.app.domain.repository.ContactRepository
import id.usahacerdas.app.domain.repository.ProductRepository
import id.usahacerdas.app.domain.repository.TransactionRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindProductRepository(
        productRepositoryImpl: ProductRepositoryImpl
    ): ProductRepository

    @Binds
    @Singleton
    abstract fun bindContactRepository(
        contactRepositoryImpl: ContactRepositoryImpl
    ): ContactRepository

    @Binds
    @Singleton
    abstract fun bindTransactionRepository(
        transactionRepositoryImpl: TransactionRepositoryImpl
    ): TransactionRepository

    @Binds
    @Singleton
    abstract fun bindAiRepository(
        aiRepositoryImpl: AiRepositoryImpl
    ): AiRepository
}
