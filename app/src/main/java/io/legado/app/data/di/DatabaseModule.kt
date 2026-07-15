package io.legado.app.data.di

import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import io.legado.app.data.AppDatabase
import io.legado.app.data.appDb
import io.legado.app.data.dao.BookDao
import io.legado.app.data.dao.BookSourceDao
import io.legado.app.data.dao.RssSourceDao
import io.legado.app.data.dao.RuleSubDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideAppDatabase(): AppDatabase = appDb

    @Provides
    fun provideBookSourceDao(db: AppDatabase): BookSourceDao = db.bookSourceDao

    @Provides
    fun provideBookDao(db: AppDatabase): BookDao = db.bookDao

    @Provides
    fun provideRssSourceDao(db: AppDatabase): RssSourceDao = db.rssSourceDao

    @Provides
    fun provideRuleSubDao(db: AppDatabase): RuleSubDao = db.ruleSubDao
}
