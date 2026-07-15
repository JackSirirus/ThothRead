package io.legado.app.data.di

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.legado.app.data.repository.BookRepository
import io.legado.app.data.repository.BookSourceRepository
import io.legado.app.data.repository.RuleSubRepository
import io.legado.app.data.repository.impl.BookRepositoryImpl
import io.legado.app.data.repository.impl.BookSourceRepositoryImpl
import io.legado.app.data.repository.impl.RuleSubRepositoryImpl
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindBookSourceRepository(impl: BookSourceRepositoryImpl): BookSourceRepository

    @Binds
    @Singleton
    abstract fun bindBookRepository(impl: BookRepositoryImpl): BookRepository

    @Binds
    @Singleton
    abstract fun bindRuleSubRepository(impl: RuleSubRepositoryImpl): RuleSubRepository
}
